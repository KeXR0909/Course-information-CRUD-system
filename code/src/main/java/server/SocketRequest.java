package server;

import common.ILogger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import protocol.ProtocolHandler;

public class SocketRequest implements Runnable {
    private final Socket socket;
    private final ProtocolHandler protocolHandler;
    private final ILogger logger;
    private final String clientIP;

    public SocketRequest(Socket socket, ProtocolHandler protocolHandler, ILogger logger, String clientIP) {
        this.socket = socket;
        this.protocolHandler = protocolHandler;
        this.logger = logger;
        this.clientIP = clientIP;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String request;
            while ((request = in.readLine()) != null) {
                logger.info(clientIP, "Got request: " + request);
                
                // Let ProtocolHandler do the work
                String response = protocolHandler.handleInput(request, clientIP);
                
                out.println(response);
                logger.info(clientIP, "Sent response: " + response);
            }
        } catch (IOException e) {
            logger.warn(clientIP, "Connection lost: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                logger.error(clientIP, "Could not close socket: " + e.getMessage());
            }
            logger.info(clientIP, "Client disconnected");
        }
    }
}