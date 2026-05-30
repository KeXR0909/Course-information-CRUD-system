package dao;
import java.util.Map;

public interface IDataAccess {
    String query(String identifier);
    boolean update(String identifier, Map<String, String> updates);
}
