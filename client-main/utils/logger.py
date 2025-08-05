import logging
from logging.handlers import RotatingFileHandler
import os
from datetime import datetime
import sys

class BLELogger:
    """A configurable logger for Bluetooth Low Energy (BLE) applications.

    Provides both console and file logging with different log levels.
    File logging uses rotating files (max 1MB each, 3 backups).
    """

    def __init__(self, name="BLE_Logger", log_to_file=True):
        """Initialize the BLE logger with console and optional file output.

        Args:
            name (str): Name for the logger instance
            log_to_file (bool): Whether to enable file logging
        """
        self.logger = logging.getLogger(name)
        self.logger.setLevel(logging.DEBUG)  # Base logging level

        # Log message formatting
        formatter = logging.Formatter(
            '%(asctime)s - %(name)s - %(levelname)s - %(message)s',
            datefmt='%Y-%m-%d %H:%M:%S'
        )

        # Console Handler (always active)
        console_handler = logging.StreamHandler(sys.stdout)
        console_handler.setFormatter(formatter)
        console_handler.setLevel(logging.INFO)  # Only important messages to console
        self.logger.addHandler(console_handler)

        # File Handler (optional)
        if log_to_file:
            self._setup_file_handler(formatter)

    def _setup_file_handler(self, formatter):
        """Configure rotating file handler for logging.

        Creates log file in the current directory with timestamp in filename.
        """
        log_dir = os.path.dirname(os.path.abspath(__file__))
        log_file = os.path.join(log_dir, f"ble_log_{datetime.now().strftime('%Y%m%d_%H%M%S')}.log")

        file_handler = RotatingFileHandler(
            log_file,
            maxBytes=1_000_000,  # 1MB per file
            backupCount=3  # Max 3 log files
        )
        file_handler.setFormatter(formatter)
        file_handler.setLevel(logging.DEBUG)  # Log all levels to file
        self.logger.addHandler(file_handler)

    # Log level methods
    def debug(self, message):
        """Log a debug-level message.

        Args:
            message (str): Message to log
        """
        self.logger.debug(message)

    def info(self, message):
        """Log an info-level message.

        Args:
            message (str): Message to log
        """
        self.logger.info(message)

    def warning(self, message):
        """Log a warning-level message.

        Args:
            message (str): Message to log
        """
        self.logger.warning(message)

    def error(self, message):
        """Log an error-level message.

        Args:
            message (str): Message to log
        """
        self.logger.error(message)

    def critical(self, message):
        """Log a critical-level message.

        Args:
            message (str): Message to log
        """
        self.logger.critical(message)

# Global instance for easy access
logger = BLELogger()