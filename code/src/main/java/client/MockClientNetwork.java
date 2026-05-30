package client;
public class MockClientNetwork {
    public String send(String req) {
        if (req.startsWith("LOGIN admin admin123")) return "SUCCESS";
        if (req.contains("COMP3003")) {
            return "=== Course Info ===\nCode: COMP3003\nName: Data Networks\nInstructor: Smith\nTime: Mon 10:00\nClassroom: R101";
        }
        if (req.startsWith("ADD")) return "SUCCESS: Course added";
        if (req.startsWith("UPDATE")) return "SUCCESS: Course updated";
        if (req.startsWith("DELETE")) return "SUCCESS: Course deleted";
        return "ERROR: Invalid operation";
    }
}
