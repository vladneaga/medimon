# File: network/rabbitmq_sender.py

import pika
import json
import yaml


class RabbitMQClient:
    """A RabbitMQ client for publishing health monitoring data.

    Handles connection management and message publishing to a RabbitMQ exchange.
    Configuration is loaded from YAML file with fallback defaults.
    """

    def __init__(self, config_path="config.yml"):
        """Initialize the RabbitMQ client with configuration.

        Args:
            config_path (str): Path to YAML configuration file
        """
        # Initialize connection and channel as None
        self.connection = None
        self.channel = None

        # Load configuration from YAML file
        with open(config_path, "r") as f:
            config = yaml.safe_load(f)

        rabbitmq_config = config.get("rabbitmq", {})
        self.host = rabbitmq_config.get("host", "localhost")
        self.port = rabbitmq_config.get("port", 5672)
        self.user = rabbitmq_config.get("user", "guest")
        self.password = rabbitmq_config.get("password", "guest")
        self.exchange = rabbitmq_config.get("exchange", "vitals.topic.measurements")

    def connect(self):
        """Establish connection to RabbitMQ server.

        Creates both connection and channel with configured parameters.
        Declares the topic exchange if it doesn't exist.

        Raises:
            Exception: If connection fails
        """
        try:
            credentials = pika.PlainCredentials(self.user, self.password)
            parameters = pika.ConnectionParameters(
                host=self.host,
                port=self.port,
                virtual_host='/',
                credentials=credentials,
                heartbeat=600,  # 10 minute heartbeat
                blocked_connection_timeout=300  # 5 minute timeout
            )
            self.connection = pika.BlockingConnection(parameters)
            self.channel = self.connection.channel()
            self.channel.exchange_declare(
                exchange=self.exchange,
                exchange_type='topic',
                durable=True  # Survive broker restarts
            )
            print(f"Successfully connected to RabbitMQ at {self.host}:{self.port}")
        except Exception as e:
            print(f"Failed to connect to RabbitMQ: {str(e)}")
            raise

    def send(self, message_dict, routing_key):
        """Publish message to RabbitMQ exchange.

        Args:
            message_dict (dict): Data to be sent as JSON
            routing_key (str): Routing key for topic exchange

        Raises:
            Exception: If channel is not connected or publish fails
        """
        if not self.channel:
            raise Exception("RabbitMQ channel is not connected.")

        try:
            message_json = json.dumps(message_dict)
            self.channel.basic_publish(
                exchange=self.exchange,
                routing_key=routing_key,
                body=message_json,
                properties=pika.BasicProperties(
                    delivery_mode=2  # Make messages persistent
                )
            )
            print(f"Message sent to exchange '{self.exchange}' with routing key '{routing_key}'")
        except Exception as e:
            print(f"Failed to send message to RabbitMQ: {str(e)}")
            raise

    def close(self):
        """Close RabbitMQ connection if open.

        Safe to call even if connection is already closed.
        """
        if self.connection and self.connection.is_open:
            self.connection.close()
            print("RabbitMQ connection closed successfully.")