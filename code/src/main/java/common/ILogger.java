package common;
public interface ILogger {
    void info(String clientIP, String message);
    void warn(String clientIP, String message);
    void error(String clientIP, String message);
}