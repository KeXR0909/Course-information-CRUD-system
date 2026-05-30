import dao.CourseDataAccess;
import dao.IDataAccess;
import util.CsvFileHandler;

public class TestQueryAll {
    public static void main(String[] args) {
        CsvFileHandler csvHandler = new CsvFileHandler("data.csv");
        IDataAccess dataAccess = new CourseDataAccess(csvHandler);
        
        System.out.println("=== Testing QUERY ALL ===");
        String result = dataAccess.query("ALL");
        System.out.println("Result:");
        System.out.println(result);
        
        System.out.println("\n=== Testing QUERY CODE COMP3003 ===");
        System.out.println(dataAccess.query("CODE COMP3003"));
    }
}
