package recharge_client.tcp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BankTcpClient {

    private static final String HOST = "bank-simulator";

    private static final int PORT = 9090;

    private static final int CONNECT_TIMEOUT = 5000;

    private static final int READ_TIMEOUT = 10000;

    public String processRecharge(
            String rechargeMessage
    ) {

        log.info(
                "Starting TCP recharge process"
        );

        try (
                Socket socket = new Socket() //create the socket for connection
        ) {

            // Connect to bank

            log.info("Connecting to bank {}:{}",
                    HOST,
                    PORT
            );

            socket.connect(new InetSocketAddress(HOST, PORT), CONNECT_TIMEOUT);

            socket.setSoTimeout(READ_TIMEOUT);

            log.info("Connected to bank");

            try (

                    BufferedReader reader =
                            new BufferedReader(
                                    new InputStreamReader(
                                            socket.getInputStream()
                                    )
                            );

                    BufferedWriter writer =
                            new BufferedWriter(
                                    new OutputStreamWriter(
                                            socket.getOutputStream()
                                    )
                            )

            ) {

                // Send Recharge Request

                writer.write(rechargeMessage);

                writer.newLine();

                writer.flush();

                log.info("Recharge request sent: {}",
                        rechargeMessage
                );

                // Wait for ACK

                String ackResponse = reader.readLine();

                log.info("ACK response received: {}",
                        ackResponse
                );

                // Validate the response

                if (ackResponse == null) {

                    log.error("Bank returned null ACK response");

                    return "FAILED";
                }

                // DENIED

                if (ackResponse.startsWith("D")) {

                    log.error("Recharge denied by bank");

                    return "DENIED";
                }

                // INVALID ACK

                if (!ackResponse.startsWith("A")) {

                    log.error("Invalid ACK response: {}", ackResponse);

                    return "FAILED";
                }

                // Send the confirmation

                String transactionId = ackResponse.substring(1);

                String confirmMessage = "C" + transactionId; //add the C to the response

                writer.write(confirmMessage);

                writer.newLine();//changing line in buffer

                writer.flush(); //buffer to final written destination

                log.info("Confirmation sent: {}", confirmMessage);

                // Wait for confirmation response

                String confirmResponse = reader.readLine();

                log.info("Confirmation response received: {}", confirmResponse);

                // Validate confirmation

                if (confirmResponse == null) {

                    log.error("Bank returned null confirmation response");

                    return "FAILED";
                }

                if (confirmResponse.startsWith("C")) {

                    log.info("Recharge confirmed successfully");

                    return "CONFIRMED";
                }

                if (confirmResponse.startsWith("D")) {

                    log.error("Recharge confirmation denied");

                    return "DENIED";
                }

                log.error("Unexpected confirmation response: {}",confirmResponse);

                return "FAILED";
            }

        } catch (SocketTimeoutException e) {

            log.error("Bank timeout detected");

            return "TIMEOUT";

        } catch (IOException e) {
            log.error("TCP communication error", e);

            return "TIMEOUT";

        } catch (Exception e) {
            log.error("Unexpected TCP error", e);
            
            return "TIMEOUT";
        }
    }
}