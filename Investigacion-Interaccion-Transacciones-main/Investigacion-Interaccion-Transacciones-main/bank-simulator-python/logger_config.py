import logging
import os

# CREATE LOGS DIRECTORY

LOG_DIR = "/logs"

os.makedirs(LOG_DIR, exist_ok=True)

# LOG FORMAT

LOG_FORMAT = (
    "%(asctime)s "
    "[%(threadName)s] "
    "%(levelname)s "
    "%(name)s - "
    "%(message)s"
)

formatter = logging.Formatter(LOG_FORMAT)

# ROOT LOGGER

root_logger = logging.getLogger()

root_logger.setLevel(logging.INFO)

# CONSOLE HANDLER

console_handler = logging.StreamHandler()

console_handler.setFormatter(formatter)

root_logger.addHandler(console_handler)

# BANK LOG FILE

bank_file_handler = logging.FileHandler(
    f"{LOG_DIR}/bank.log"
)

bank_file_handler.setFormatter(formatter)

root_logger.addHandler(bank_file_handler)

# ERROR LOG FILE

error_file_handler = logging.FileHandler(
    f"{LOG_DIR}/errors.log"
)

error_file_handler.setLevel(logging.ERROR)

error_file_handler.setFormatter(formatter)

root_logger.addHandler(error_file_handler)

# TCP LOGGER

tcp_logger = logging.getLogger("tcp")

tcp_file_handler = logging.FileHandler(
    f"{LOG_DIR}/tcp.log"
)

tcp_file_handler.setFormatter(formatter)

tcp_logger.addHandler(tcp_file_handler)

tcp_logger.setLevel(logging.INFO)