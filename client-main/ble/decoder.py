import statistics
import struct
import threading
import time
import yaml
from utils import logger

class DataProcessor:
    """Processes and manages health monitoring data with thread-safe operations.

    Handles storage and aggregation of vital signs including:
    - Pulse (BPM)
    - Blood Oxygen (SpO2)
    - Temperature (°C)
    - EKG waveforms

    Provides per-second statistics with timestamps.
    """

    def __init__(self):
        """Initialize the data processor with empty data structures.

        Attributes:
            lock (threading.Lock): Thread synchronization lock
            latest_data (dict): Stores current vital signs
            ekg_samples (list): Complete EKG history
            ekg_samples_this_second (list): EKG samples for current second
        """
        self.lock = threading.Lock()
        self.latest_data = {
            "pulse": None,
            "spo2": None,
            "temperature": None,
            "timestamp": None
        }
        self.ekg_samples = []
        self.ekg_samples_this_second = []

    def update_data(self, data_type, value):
        """Update stored data with new measurements.

        Args:
            data_type (str): One of ['pulse', 'spo2', 'temperature', 'respiration', 'ekg']
            value: Measurement value (single value or list for EKG)
        """
        with self.lock:
            if data_type == "ekg":
                self.ekg_samples.extend(value)
                self.ekg_samples_this_second.extend(value)
            else:
                self.latest_data[data_type] = value
                self.latest_data["timestamp"] = int(time.time())

    def get_second_stats(self):
        """Get aggregated statistics for the last second.

        Returns:
            dict: Contains:
                - pulse (int): Current heart rate
                - spo2 (int): Current blood oxygen
                - temperature (float): Current temperature
                - ekg_count (int): Number of EKG samples
                - ekg_samples (list): Raw EKG samples
                - timestamp (int): Unix timestamp
        """
        with self.lock:
            stats = {
                "pulse": self.latest_data["pulse"],
                "spo2": self.latest_data["spo2"],
                "temperature": self.latest_data["temperature"],
                "ekg_count": len(self.ekg_samples_this_second),
                "ekg_samples": self.ekg_samples_this_second.copy(),
                "timestamp": int(time.time())
            }
            self.ekg_samples_this_second.clear()
            return stats


class DecodingBLEReader:
    """Decodes BLE health data and manages data distribution.

    Features:
    - Handles real and simulated EKG data
    - Processes multiple vital sign characteristics
    - Publishes data to RabbitMQ
    - Thread-safe operations
    """

    def __init__(self, data_callback, rabbitmq):
        """Initialize the BLE data decoder.

        Args:
            data_callback: Function to receive processed data
            rabbitmq: RabbitMQ client for data publishing
        """
        self.data_callback = data_callback
        self.rabbitmq = rabbitmq
        self.lock = threading.Lock()
        self._pulse = None
        self._spo2 = None
        self._temperature = None
        self._ekg_buffer = []
        self._last_ekg_send_time = 0
        self.ekg_byte_buffer = bytearray()
        self._ekg_smooth_last = 50.0

        # Load device config
        with open("config.yml", "r") as f:
            config = yaml.safe_load(f)
            self.device_id = config.get("device", {}).get("id", "client001")
            self.mock_ekg_enabled = config.get("device", {}).get("mock_ekg", False)
            self.mock_vitals_enabled = config.get("device", {}).get("mock_vitals", False)

    def handle_ekg(self, sender, data: bytearray):
        """Process EKG data (24-bit samples in 4-byte blocks: padding + 3 byte payload).

        Args:
            sender: BLE characteristic UUID
            data: Raw EKG data bytes
        """
        ecg_values = []
        for i in range(0, len(data), 4):
            try:
                raw_3bytes = data[i + 1:i + 4]
                sample = int.from_bytes(raw_3bytes, byteorder='little', signed=True)
                ecg_values.append(sample)
            except Exception as e:
                logger.error(f"Error parsing EKG sample at byte {i}: {e}")

        if ecg_values:
            message = {
                "clientId": int(self.device_id),
                "ecgValues": ecg_values,
                "unixTime": int(time.time() * 1000)
            }
            self.rabbitmq.send(message, routing_key="topic.ecg")

    def handle_pulse(self, sender, data):
        """Process heart rate data according to BLE spec.

        Args:
            sender: BLE characteristic UUID
            data (bytes): Raw pulse data

        Handles both 8-bit and 16-bit heart rate formats.
        Publishes to RabbitMQ queue: topic.pulse
        """
        try:
            flags = data[0]
            hr_format_uint16 = flags & 0x01
            pulse = struct.unpack_from("<H", data, 1)[0] if hr_format_uint16 else data[1]
            self.data_callback("pulse", pulse)

            message = {
                "clientId": int(self.device_id),
                "value": pulse,
                "unixTime": int(time.time() * 1000)
            }
            self.rabbitmq.send(message, routing_key="topic.pulse")
        except Exception as e:
            logger.error(f"Pulse decoding error: {e} | Data: {list(data)}")

    def handle_oxygen(self, sender, data):
        """Process blood oxygen (SpO2) data from BLE stream.

        Args:
            sender: BLE characteristic UUID
            data (bytes): Raw SpO2 data
        """
        try:
            if len(data) < 2:
                logger.error(f"Invalid SpO2 data length: {len(data)} | Data: {list(data)}")
                return

            # Flags are in byte 0, SpO2 likely in byte 1 (possibly also byte 2 if 16-bit)
            spo2 = data[1]

            # Optional: read 16-bit value if needed
            if len(data) >= 3:
                spo2 |= data[2] << 8  # Combine for 16-bit integer

            if 0 <= spo2 <= 100:
                self.data_callback("spo2", spo2)
                message = {
                    "clientId": int(self.device_id),
                    "value": spo2,
                    "unixTime": int(time.time() * 1000)
                }
                self.rabbitmq.send(message, routing_key="topic.spo")
            else:
                logger.warning(f"Ignoring out-of-range SpO2 value: {spo2}")

        except Exception as e:
            logger.error(f"SpO2 decoding error: {e} | Raw data: {list(data)}")

    def handle_temperature(self, sender, data):
        """Process body temperature data.

        Args:
            sender: BLE characteristic UUID
            data (bytes): Raw temperature (little-endian int16, 0.01°C units)

        Publishes to RabbitMQ queue: topic.temperature
        """
        try:
            if len(data) >= 2:
                raw = struct.unpack("<h", data[:2])[0]
                temp = round(raw * 0.01, 1)
                self.data_callback("temperature", temp)

                message = {
                    "clientId": int(self.device_id),
                    "value": temp,
                    "unixTime": int(time.time() * 1000)
                }
                self.rabbitmq.send(message, routing_key="topic.temperature")
            else:
                logger.warning("Insufficient temperature data received")
        except Exception as e:
            logger.error(f"Temperature decoding error: {e}")

    def process_and_store(self):
        """Process buffered EKG data and forward complete batches."""
        with self.lock:
            if self._ekg_buffer:
                self.data_callback("ekg_batch", self._ekg_buffer.copy())
                self._ekg_buffer.clear()

    def decode_data(self, raw_data):
        """Placeholder for generic BLE data decoding.

        Args:
            raw_data: Raw bytes from BLE device
        """
        try:
            logger.info("Decoding raw BLE data...")
        except ValueError as e:
            logger.error(f"Decoding error: {str(e)}")