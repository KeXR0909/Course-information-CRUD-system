import dao.CourseDataAccess;
import dao.IDataAccess;
import protocol.ProtocolHandler;
import util.CsvFileHandler;
import common.ConsoleLogger;
import common.ILogger;

public class TestProtocolHandler {
    public static void main(String[] args) {
        CsvFileHandler csvHandler = new CsvFileHandler("data.csv");
        IDataAccess dataAccess = new CourseDataAccess(csvHandler);
        ILogger logger = new ConsoleLogger();
        ProtocolHandler handler = new ProtocolHandler(dataAccess, logger);
        
        System.out.println("=== Testing QUERY ALL ===");
        String result = handler.handleInput("QUERY ALL", "127.0.0.1");
        System.out.println("Result:");
        System.out.println(result);
    }
}
