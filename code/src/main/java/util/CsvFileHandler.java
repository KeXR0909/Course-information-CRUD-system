package util;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import model.Course;

public class CsvFileHandler {

    private final Path filePath;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private static final String CSV_HEADER = "code,title,instructor,semester,time,classroom,deleted";

    public CsvFileHandler(String filePath) {
        this.filePath = Paths.get(filePath).toAbsolutePath();
    }

    /**
     * Reads all courses from the CSV file (read lock).
     */
    public List<Course> readAll() {
        lock.readLock().lock();
        try {
            if (!Files.exists(filePath)) {
                return new ArrayList<>();
            }
            List<Course> courses = new ArrayList<>();
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                if (i == 0 && lines.get(i).startsWith("code,")) {
                    continue; // skip header
                }
                String line = lines.get(i).trim();
                if (!line.isEmpty()) {
                    courses.add(Course.fromCsvRow(line));
                }
            }
            return courses;
        } catch (IOException e) {
            System.err.println("CSV read error: " + e.getMessage());
            return new ArrayList<>();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Writes all courses to the CSV file (write lock).
     * Uses atomic write: writes to a temp file then renames.
     */
    public void writeAll(List<Course> courses) {
        lock.writeLock().lock();
        try {
            Path tempFile = filePath.resolveSibling(filePath.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                writer.write(CSV_HEADER);
                writer.newLine();
                for (Course course : courses) {
                    writer.write(course.toCsvRow());
                    writer.newLine();
                }
                writer.flush();
            }
            Files.move(tempFile, filePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("CSV write error: " + e.getMessage());
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Creates the CSV file with initial sample data if it doesn't exist.
     */
    public void initializeWithSampleData() {
        lock.writeLock().lock();
        try {
            if (Files.exists(filePath)) {
                return;
            }
            List<Course> sample = new ArrayList<>();
            sample.add(new Course("COMP3003", "Data Networks", "Smith", "2025S", "Mon 10:00", "R101"));
            sample.add(new Course("COMP3004", "Operating Systems", "Lee", "2025S", "Tue 14:00", "R202"));
            sample.add(new Course("COMP3005", "Software Engineering", "Chen", "2025F", "Wed 09:00", "R303"));
            sample.add(new Course("COMP3006", "Database Systems", "Wang", "2025S", "Thu 10:00", "R101"));
            sample.add(new Course("COMP3007", "Algorithms", "Kim", "2025F", "Fri 14:00", "R202"));
            writeAll(sample);
            System.out.println("Initialized " + filePath + " with " + sample.size() + " sample courses.");
        } finally {
            lock.writeLock().unlock();
        }
    }
}
