import random
import time
import logger_config
import logging

#Define logs variables 
logger = logging.getLogger(__name__)

tcp_logger = logging.getLogger("tcp")

#Function to generate a random transactionId
def generate_transaction_id():
    return str(
        random.randint(
            1000000000000,
            9999999999999
        )
    )

#Function to handle the request in bank
def handle_client(client, addr):

    try:
        
        #Transform the plain text request to information    
        recharge_request = (
            client.recv(1024)
            .decode()
            .strip()
        )

        operation = recharge_request[0]

        service_id = recharge_request[1:5]

        user_id = recharge_request[5:37]

        phone_number = recharge_request[37:62]

        amount = recharge_request[62:73]

        user_id = str(
            int(user_id)
        )

        phone_number = str(
            int(phone_number)
        )

        amount = str(
            int(amount) / 100
        )

        print(
            f"[{addr}] Recharge request: "
            f"[{addr}] "
            f"Operation={operation} | "
            f"ServiceId={service_id} | "
            f"User={user_id} | "
            f"Phone={phone_number} | "
            f"Amount={amount}"
        )

        tcp_logger.info(
            f"[{addr}] "
            f"Operation={operation} | "
            f"ServiceId={service_id} | "
            f"User={user_id} | "
            f"Phone={phone_number} | "
            f"Amount={amount}"
        )

        #Create the random scenarios used as business logic events
        scenario = random.randint(0, 9)

        # TIMEOUT scenario
        if scenario < 2:

            print(
                f"[{addr}] Simulating TIMEOUT"
            )

            logger.warning(
                f"[{addr}] Simulating TIMEOUT"
            )

            time.sleep(15)

            return

        # DENIED scenario
        if scenario < 4:

            denied_transaction_id = (
                generate_transaction_id()
            )

            denied_response = (
                f"D{denied_transaction_id}\n"
            )

            client.sendall(
                denied_response.encode()
            )

            print(
                f"[{addr}] Transaction Denied: "
                f"{denied_transaction_id}"
            )

            tcp_logger.info(
                f"[{addr}] Transaction Denied: "
                f"{denied_transaction_id}"
            )

            return

        # ACK

        transaction_id = (
            generate_transaction_id()
        )

        ack_response = (
            f"A{transaction_id}\n"
        )

        client.sendall(
            ack_response.encode()
        )

        print(
            f"[{addr}] ACK Sent: "
            f"{transaction_id}"
        )

        tcp_logger.info(
            f"[{addr}] ACK Sent: "
            f"{transaction_id}"
        )

        # Confirmation Request

        confirm_request = (
            client.recv(1024)
            .decode()
            .strip()
        )

        print(
            f"[{addr}] Confirmation Request: "
            f"{confirm_request}"
        )

        tcp_logger.info(
            f"[{addr}] Confirmation Request: "
            f"{confirm_request}"
        )

        # Confirmation Response

        confirm_response = (
            f"C{transaction_id}\n"
        )

        client.sendall(
            confirm_response.encode()
        )

        print(
            f"[{addr}] Transaction Confirmed: "
            f"{transaction_id}"
        )

        tcp_logger.info(
            f"[{addr}] Transaction Confirmed: "
            f"{transaction_id}"
        )

    except Exception as e:

        print(
            f"[{addr}] Error: {e}"
        )

        logger.error(
            f"[{addr}] Error: {e}"
        )

    finally:

        client.close()