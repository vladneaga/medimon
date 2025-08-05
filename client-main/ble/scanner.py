import asyncio
import yaml
from bleak import BleakScanner, BleakClient
from utils import logger


class BLEConnection:
    """Manages Bluetooth Low Energy (BLE) connections with health monitoring devices.

    Handles device discovery, connection, and characteristic subscription.
    Configuration is loaded from YAML file with fallback defaults.
    """

    def __init__(self, config_path="config.yml"):
        """Initialize BLE connection manager with configuration.

        Args:
            config_path (str): Path to YAML configuration file
        """
        with open(config_path, "r") as f:
            config = yaml.safe_load(f)

        ble_config = config.get("ble", {})
        self.device_name = ble_config.get("device_name", "healthypi 5")
        self.mac_address = ble_config.get("mac_address")
        uuids = ble_config.get("uuids", {})

        self.heart_rate_uuid = uuids.get("heart_rate")
        self.temperature_uuid = uuids.get("temperature")
        self.spo2_uuid = uuids.get("spo2")
        self.ecg_uuid = uuids.get("ecg")

        self.device = None
        self.client = None

    async def scan_and_select_device(self):
        """Scan for BLE device via MAC (if specified) or name.

        Returns:
            BLEDevice: The found device or None if not found
        """
        if self.mac_address:
            print(f"Searching for device with MAC address: {self.mac_address}")
            self.device = await BleakScanner.find_device_by_address(self.mac_address, timeout=5.0)
            if self.device:
                print(f"Found: {self.device.name} ({self.device.address})")
            else:
                print("No device found with this MAC address.")
            return self.device

        print(f"Scanning for devices with name: {self.device_name}")
        devices = await BleakScanner.discover(timeout=5.0)
        for d in devices:
            print(f"- {d.name} ({d.address})")
        matching = [d for d in devices if d.name and self.device_name.lower() in d.name.lower()]

        if matching:
            self.device = matching[0]
            print(f"Found: {self.device.name} ({self.device.address})")
            return self.device

        print("No matching device found.")
        self.device = None
        return None

    async def connect(self):
        """Establish connection to the selected BLE device.

        Returns:
            bool: True if connection successful, False otherwise
        """
        if not self.device:
            print("No device selected.")
            return False

        try:
            print(f"Attempting to connect to {self.device.name} ({self.device.address})...")
            self.client = BleakClient(self.device, timeout=7.0)
            await self.client.connect()

            if self.client.is_connected:
                print(f"Connected to {self.device.name} ({self.device.address})")
                return True
            else:
                print("Connection failed - device not connected.")
        except Exception as e:
            print(f"Connection error: {e}")
            self.device = None  # Reset for next attempt

        return False

    async def disconnect(self):
        """Disconnect from current BLE device if connected."""
        if self.client and self.client.is_connected:
            await self.client.disconnect()
            print("Disconnected from device.")

    async def subscribe_to_characteristics(self, client: BleakClient, decoder):
        """Subscribe to relevant health monitoring characteristics.

        Args:
            client: Connected BLE client
            decoder: Data decoder instance with handler methods
        """
        await asyncio.sleep(1.0)  # Connection stabilization
        print("Starting notifications...")

        try:
            if self.heart_rate_uuid:
                try:
                    await client.start_notify(self.heart_rate_uuid, decoder.handle_pulse)
                    print("Heart rate monitoring activated.")
                except Exception as e:
                    print(f"Heart rate error: {e}")

            if self.spo2_uuid:
                try:
                    await client.start_notify(self.spo2_uuid, decoder.handle_oxygen)
                    print("SPO2 monitoring activated.")
                except Exception as e:
                    print(f"SPO2 error: {e}")

            if self.temperature_uuid:
                try:
                    await client.start_notify(self.temperature_uuid, decoder.handle_temperature)
                    print("Temperature monitoring activated.")
                except Exception as e:
                    print(f"Temperature error: {e}")

            if self.ecg_uuid:
                try:
                    await client.start_notify(self.ecg_uuid, decoder.handle_ekg)
                    print("ECG monitoring activated.")
                except Exception as e:
                    print(f"ECG error: {e}")

            print("All available notifications subscribed.")
        except Exception as e:
            print(f"Error starting notifications: {e}")