# Client

## Getting Started

## Prerequisites

### Conditions
- Raspberry Pi and your PC must be in the same Wi-Fi network
- BLE-compatible device (e.g., HealthyPi 5)
- RabbitMQ (Docker) must be running on the backend
- Laptop (Linux/Windows/macOS) with Docker and Python installed

### Required Tools
- Raspberry Pi Imager: https://www.raspberrypi.com/software/
- PyCharm (recommended)
- Git
- Python 3
- Docker

## Configuration of the Raspberry Pi

### Prepare Raspberry Pi
- Download and install Raspberry Pi Imager: https://www.raspberrypi.com/software/
- Flash Raspberry Pi OS onto the SD card
- Insert the SD card into the Raspberry Pi
- Power on the Raspberry Pi

### Connect to Raspberry Pi
- On your PC terminal:
- ssh pi@raspberrypi.local
- Enter the default password (raspberry) unless changed

## Wi-Fi Setup

### Connect to Wi-Fi
- Open terminal on Raspberry Pi:
- sudo nano /etc/wpa_supplicant/wpa_supplicant.conf
- Add the following:
- network={
    ssid="YOUR_WIFI_NAME"
    psk="YOUR_PASSWORD"
    priority=5
  }
- Save and reboot:
- sudo reboot

### Check Wi-Fi Connection
- Check the current Wi-Fi:
- iwconfig
- Check the current IP address:
- ip a
- Ping the RabbitMQ address to test communication:
- ping <RabbitMQ-IP-ADDRESS>
- Note: the RabbitMQ address must not be localhost

## System Update

- Update system packages:
- sudo apt update && sudo apt upgrade -y

## Git Setup

- Clone the project:
- git clone SSH git@git.it.hs-heilbronn.de:it/courses/mib/swlab2/swlab2-sose25/team-03/client.git
- or https://git.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/client.git
- cd client
- Pull latest changes:
- git pull

## Python Environment Setup

- Create a virtual environment:
- python3 -m venv venv
- Activate the virtual environment:
- source venv/bin/activate
- Install required packages:
- pip install pika
- pip install -r requirements.txt

## Running the Program

- Start the application:
- python main.py

## Without Raspberry Pi (Running Locally)

### Conditions
- BLE support available on the laptop
- Docker and Python installed
- HealthyPi 5 device is available and nearby

### Setup
- Install PyCharm or any preferred IDE
- Clone the same repository to your local machine
- Open and edit the config.yml file
- Set the host IP to the IP address of your laptop (not localhost)
- Run the application with:
- python main.py

### BLE Configuration
- If the HealthyPi device changes, update the `config.yml` section accordingly:
- ble:
  - device_name: "healthypi 5"
  - mac_address: "68:B6:B3:A6:26:16"
  - uuids:
    - heart_rate: "00002a37-0000-1000-8000-00805f9b34fb"
    - temperature: "00002a6e-0000-1000-8000-00805f9b34fb"
    - spo2: "00002a5e-0000-1000-8000-00805f9b34fb"
    - ecg: "00001424-0000-1000-8000-00805f9b34fb"

### RabbitMQ Configuration
- Also ensure the RabbitMQ section in `config.yml` is correct:
- rabbitmq:
  - host: localhost
  - port: 5672
  - user: "guest"
  - password: "guest"
  - exchange: "vitals.topic.measurements"
  
- If you are running the backend on another machine (e.g., your laptop), you must replace `localhost` with the **IP address of that machine**.

- You can find your laptop’s IP address in the network with:
- On Linux/macOS:
  - ip a
- On Windows:
  - ipconfig

- Use the IP address shown under your active network adapter and replace the `host` entry:
  - Example:
    - host: "192.168.1.123"

### Device ID
- You can specify the device ID used by the client:
- device:
  - id: "1"

## Frontend Scaling Notice

- If you are **not using mockup data** and are instead working with real measurements (e.g., from HealthyPi 5),
  you may need to **adjust the scaling of graphs or display ranges** in the frontend.

- The default settings might be based on demo values or fixed test ranges.

- To adjust the scaling:
  - Open the frontend project directory
  - change row 135 and 136 to
  const minVal = -32768;
  const maxVal = 32767;
  - 
- If the UI looks distorted or values exceed chart limits, scaling is likely the issue.
