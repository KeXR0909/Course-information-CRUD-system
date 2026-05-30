package util;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties prop = new Properties();

    static {
        try {
            InputStream in;
            try {
                in = new FileInputStream("Config.properties");
            } catch (Exception e) {
                in = ConfigReader.class.getClassLoader().getResourceAsStream("Config.properties");
            }

            if (in != null) {
                prop.load(in);
                in.close();
            } else {
                loadDefaults();
            }
        } catch (Exception e) {
            loadDefaults();
        }
    }

    private static void loadDefaults() {
        prop.setProperty("server.ip", "127.0.0.1");
        prop.setProperty("server.port", "8082");
    }

    public static String getIP() {
        return prop.getProperty("server.ip", "127.0.0.1");
    }

    public static int getPort() {
        return Integer.parseInt(prop.getProperty("server.port", "8082"));
    }
}
