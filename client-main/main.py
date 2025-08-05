import asyncio
from network.rabbitmq_sender import RabbitMQClient
from ble.decoder import DataProcessor, DecodingBLEReader
from ble.scanner import BLEConnection


async def main():
    """Main application loop for BLE health monitoring system.

    Handles device connection, data streaming, and error recovery.
    """
    print("Initializing health monitoring system...")

    # Initialize RabbitMQ client
    rabbitmq = RabbitMQClient(config_path="config.yml")
    rabbitmq.connect()

    # Set up data processing pipeline
    processor = DataProcessor()
    data_reader = DecodingBLEReader(
        data_callback=processor.update_data,
        rabbitmq=rabbitmq
    )

    # Initialize BLE connection manager
    connection = BLEConnection(config_path="config.yml")

    while True:
        try:
            print("Scanning for BLE devices...")
            await connection.scan_and_select_device()

            if connection.device is None:
                print("No device available, retrying in 5 seconds...")
                await asyncio.sleep(5)
                continue

            print("Target BLE device found")

            if not await connection.connect():
                print("Failed to connect to BLE device, retrying in 5 seconds...")
                await asyncio.sleep(5)
                continue

            print("Successfully connected to BLE device")
            await connection.subscribe_to_characteristics(connection.client, data_reader)
            print("Subscribed to all BLE characteristics")

            print("Starting data streaming...")
            disconnect_counter = 0

            while True:
                await asyncio.sleep(1.0)
                # Verify connection status
                if not connection.client or not connection.client.is_connected:
                    disconnect_counter += 1
                    print(f"BLE connection check failed ({disconnect_counter}/3)")
                    if disconnect_counter >= 3:
                        raise ConnectionError("BLE connection lost (confirmed)")
                else:
                    disconnect_counter = 0

        except KeyboardInterrupt:
            print("\nApplication stopped by user")
            break

        except Exception as e:
            print(f"Error occurred: {str(e)}")
            print("Attempting to reconnect in 1 second...")

            try:
                await connection.disconnect()
                print("BLE connection terminated")
            except Exception as e:
                print(f"Error during disconnection: {e}")

            await asyncio.sleep(1)

    # Cleanup resources
    print("Initiating shutdown sequence...")
    try:
        rabbitmq.close()
        print("RabbitMQ connection closed successfully")
    except Exception as e:
        print(f"Error closing RabbitMQ: {e}")

    print("Application shutdown complete")


if __name__ == "__main__":
    asyncio.run(main())