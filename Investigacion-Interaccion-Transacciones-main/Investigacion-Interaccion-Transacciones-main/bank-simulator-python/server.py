import socket
import threading
import logger_config
import logging
from client_handler import handle_client

#Define HOST and PORT variables
HOST = "0.0.0.0"
PORT = 9090

server = socket.socket(
    socket.AF_INET,
    socket.SOCK_STREAM,
)

logger = logging.getLogger(__name__)

#Assign a TCP socket to port and host
server.bind((HOST, PORT))

server.listen()

print("Bank Simulator Running .......")
logger.info("Bank Simulator Running .......")

while True:
    #Python server accepting connection with spring boot
    client, addr = server.accept()

    logger.info(
        f"Active Threads: "
        f"{threading.active_count()}"
    )
    
    #Assign thread to request and socket
    threading.Thread(
        target=handle_client,
        args=(client, addr)
    ).start()