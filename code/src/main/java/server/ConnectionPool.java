package server;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages concurrency limits.
 * Matches Assignment 2 requirement (supports at least 5 clients).
 */
public class ConnectionPool {

    private static final int MAX_THREADS = 10;
    private static final ExecutorService executor = Executors.newFixedThreadPool(MAX_THREADS);

    private ConnectionPool() {}

    public static ExecutorService getExecutor() {
        return executor;
    }

    public static void shutdown() {
        executor.shutdown();
    }
}