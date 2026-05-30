package server;

import common.AuditLogger;
import common.ILogger;
import dao.CourseDataAccess;
import dao.IDataAccess;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import protocol.ProtocolHandler;
import service.ConflictDetector;
import util.ConfigReader;
import util.CsvFileHandler;

public class MultiThreadedServer {
    private static final int PORT = ConfigReader.getPort();
    private final IDataAccess dataAccess;
    private final ILogger logger;
    private final ProtocolHandler protocolHandler;

    public MultiThreadedServer(IDataAccess dataAccess, ILogger logger) {
        this.dataAccess = dataAccess;
        this.logger = logger;
        this.protocolHandler = new ProtocolHandler(dataAccess, logger);
    }

    public void start() {
        // Load data before starting
        if (dataAccess instanceof CourseDataAccess courseDataAccess) {
            courseDataAccess.reload();
        }

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            logger.info("SERVER", "Server started on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String clientIP = clientSocket.getInetAddress().getHostAddress();
                logger.info("SERVER", "New client connected: " + clientIP);

                // Give each client to a thread
                ConnectionPool.getExecutor().execute(
                        new SocketRequest(clientSocket, protocolHandler, logger, clientIP)
                );
            }
        } catch (IOException e) {
            logger.error("SERVER", "Server crashed: " + e.getMessage());
            ConnectionPool.shutdown();
        }
    }

    public static void main(String[] args) {
        // Create all the parts we need
        CsvFileHandler csvHandler = new CsvFileHandler("data.csv");
        @SuppressWarnings("unused")
        ConflictDetector conflictDetector = new ConflictDetector();
        IDataAccess dataAccess = new CourseDataAccess(csvHandler);
        ILogger logger = AuditLogger.getInstance();

        MultiThreadedServer server = new MultiThreadedServer(dataAccess, logger);
        server.start();
    }
}