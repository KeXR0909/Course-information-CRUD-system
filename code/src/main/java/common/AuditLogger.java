package common;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AuditLogger implements ILogger {
    private static AuditLogger instance;
    private static final String LOG_FILE = "system.log";
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private AuditLogger() {}

    public static synchronized AuditLogger getInstance() {
        if (instance == null) {
            instance = new AuditLogger();
        }
        return instance;
    }

    @Override
    public synchronized void info(String ip, String msg) {
        write("INFO", ip, msg);
    }

    @Override
    public synchronized void warn(String ip, String msg) {
        write("WARN", ip, msg);
    }

    @Override
    public synchronized void error(String ip, String msg) {
        write("ERROR", ip, msg);
    }

    private void write(String level, String ip, String msg) {
        String log = String.format("[%s] [%s] [IP:%s] %s\n", 
            sdf.format(new Date()), level, ip, msg);
        
        try (FileWriter fw = new FileWriter(LOG_FILE, true)) {
            fw.write(log);
        } catch (IOException e) {
            System.err.println("Log failed: " + e.getMessage());
        }
        System.out.print(log);
    }
}