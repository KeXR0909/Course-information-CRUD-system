package service;

import model.Course;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConflictDetectorTest {
    private static final ConflictDetector detector = new ConflictDetector();

    private static Course createCourse(String code, String title, String instructor,
                                       String semester, String time, String classroom) {
        Course course = new Course();
        course.setCode(code);
        course.setTitle(title);
        course.setInstructor(instructor);
        course.setSemester(semester);
        course.setTime(time);
        course.setClassroom(classroom);
        course.setDeleted(false);
        return course;
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException("TEST FAILED: " + message);
        }
    }

    public static void main(String[] args) {
        Course a = createCourse("COMP3003", "Data Networks", "Smith", "2025S", "Mon 10:00", "R101");
        Course b = createCourse("COMP3004", "OS", "Lee", "2025S", "Mon 10:00", "R202");
        assertCondition(detector.checkPair(a, b) == null, "Different rooms should not conflict");

        Course c = createCourse("COMP3005", "SE", "Chen", "2025S", "Mon 10:00", "R101");
        assertCondition(detector.checkPair(a, c) != null, "Same room and same time should conflict");

        List<Course> existing = new ArrayList<>();
        existing.add(a);
        Optional<String> result = detector.validate(existing, c);
        assertCondition(result.isPresent(), "validate() should detect conflict");

        assertCondition(ConflictDetector.parseTime("Mon 10:00") != null, "parseTime valid test");
        assertCondition(ConflictDetector.parseTime("Invalid") == null, "parseTime invalid test");

        System.out.println("ConflictDetectorTest PASSED");
    }
}
