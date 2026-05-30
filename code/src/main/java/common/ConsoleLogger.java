package common;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ConsoleLogger implements ILogger {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void info(String clientIP, String message) {
        write("INFO", clientIP, message);
    }

    @Override
    public void warn(String clientIP, String message) {
        write("WARN", clientIP, message);
    }

    @Override
    public void error(String clientIP, String message) {
        write("ERROR", clientIP, message);
    }

    private synchronized void write(String level, String clientIP, String message) {
        System.out.printf("[%s] [%s] [IP:%s] %s%n", FORMATTER.format(LocalDateTime.now()), level, clientIP, message);
    }
}
