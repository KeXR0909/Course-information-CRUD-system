package dao;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import model.Course;
import service.ConflictDetector;
import util.CsvFileHandler;

public class CourseDataAccess implements IDataAccess {
    private final Map<String, Course> index = new ConcurrentHashMap<>();
    private final List<Course> allCourses = new CopyOnWriteArrayList<>();
    private final CsvFileHandler csvHandler;
    private final ConflictDetector conflictDetector;

    public CourseDataAccess(CsvFileHandler csvHandler) {
        this.csvHandler = csvHandler;
        this.conflictDetector = new ConflictDetector();
        loadFromCsv();
    }

    private void loadFromCsv() {
        index.clear();
        allCourses.clear();
        List<Course> loaded = csvHandler.readAll();
        if (loaded != null) {
            allCourses.addAll(loaded);
            for (Course course : loaded) {
                if (course != null && course.getCode() != null) {
                    index.put(course.getCode().toUpperCase(Locale.ROOT), course);
                }
            }
        }
    }

    private void saveToCsv() {
        List<Course> activeCourses = allCourses.stream()
            .filter(c -> c != null && !c.isDeleted())
            .collect(Collectors.toList());
        csvHandler.writeAll(new ArrayList<>(activeCourses));
    }

    @Override
    public synchronized String query(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return "ERROR: Missing query identifier";
        }
        
        String[] parts = identifier.trim().split("\\s+", 2);
        String field = parts[0].toLowerCase(Locale.ROOT);
        String value = parts.length > 1 ? parts[1] : "";

        if ("code".equals(field) && !value.isEmpty()) {
            Course course = index.get(value.toUpperCase(Locale.ROOT));
            if (course != null && !course.isDeleted()) {
                return course.toString();
            } else {
                return "ERROR: No matching course found";
            }
        }

        StringJoiner joiner = new StringJoiner(" || ");
        for (Course course : allCourses) {
            if (course == null || course.isDeleted()) continue;
            if ("all".equals(field) || matches(course, field, value)) {
                joiner.add(course.toString());
            }
        }
        
        String result = joiner.toString();
        return result.isEmpty() ? "ERROR: No matching course found" : result;
    }

    @Override
    public synchronized boolean update(String identifier, Map<String, String> updates) {
        if (identifier == null || identifier.trim().isEmpty() || updates == null || updates.isEmpty()) {
            return false;
        }
        
        String code = identifier.trim().toUpperCase(Locale.ROOT);
        
        if (!index.containsKey(code)) {
            return addNewCourse(code, updates);
        }
        
        return updateExistingCourse(code, updates);
    }

    private boolean addNewCourse(String code, Map<String, String> updates) {
        Course newCourse = new Course();
        newCourse.setCode(code);
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            newCourse.setField(entry.getKey(), entry.getValue());
        }
        
        Optional<String> conflict = conflictDetector.validate(getActiveCourses(), newCourse);
        if (conflict.isPresent()) {
            System.err.println("Add rejected: " + conflict.get());
            return false;
        }
        
        allCourses.add(newCourse);
        index.put(code, newCourse);
        saveToCsv();
        return true;
    }

    private boolean updateExistingCourse(String code, Map<String, String> updates) {
        Course existing = index.get(code);
        if (existing == null) return false;

        if ("true".equalsIgnoreCase(updates.get("deleted"))) {
            existing.setDeleted(true);
            saveToCsv();
            return true;
        }

        Course backup = existing.copy();
        String oldCode = existing.getCode();
        
        String newCode = null;
        for (Map.Entry<String, String> entry : updates.entrySet()) {
            if ("code".equalsIgnoreCase(entry.getKey())) {
                newCode = entry.getValue().toUpperCase(Locale.ROOT);
            } else {
                existing.setField(entry.getKey(), entry.getValue());
            }
        }

        if (newCode != null && !newCode.equals(oldCode)) {
            if (index.containsKey(newCode)) {
                rollback(existing, backup, oldCode);
                return false;
            }
            index.remove(oldCode);
            index.put(newCode, existing);
        }

        Optional<String> conflict = conflictDetector.validate(getActiveCourses(), existing);
        if (conflict.isPresent()) {
            rollback(existing, backup, oldCode);
            System.err.println("Update rejected: " + conflict.get());
            return false;
        }

        saveToCsv();
        return true;
    }

    private void rollback(Course target, Course backup, String originalCode) {
        target.setCode(backup.getCode());
        target.setTitle(backup.getTitle());
        target.setInstructor(backup.getInstructor());
        target.setSemester(backup.getSemester());
        target.setTime(backup.getTime());
        target.setClassroom(backup.getClassroom());
        target.setDeleted(backup.isDeleted());
        
        index.remove(target.getCode());
        index.put(originalCode, target);
    }

    private boolean matches(Course course, String field, String value) {
        if (course == null || value == null || value.isEmpty()) return false;
        String lowerVal = value.toLowerCase(Locale.ROOT);
        
        return switch (field) {
            case "code" -> course.getCode() != null && course.getCode().equalsIgnoreCase(value);
            case "instructor" -> course.getInstructor() != null && 
                course.getInstructor().toLowerCase(Locale.ROOT).contains(lowerVal);
            case "semester" -> course.getSemester() != null && 
                course.getSemester().toLowerCase(Locale.ROOT).contains(lowerVal);
            case "classroom" -> course.getClassroom() != null && 
                course.getClassroom().toLowerCase(Locale.ROOT).contains(lowerVal);
            case "time" -> course.getTime() != null && 
                course.getTime().toLowerCase(Locale.ROOT).contains(lowerVal);
            case "title" -> course.getTitle() != null && 
                course.getTitle().toLowerCase(Locale.ROOT).contains(lowerVal);
            default -> false;
        };
    }

    public List<Course> getActiveCourses() {
        return allCourses.stream()
                .filter(c -> c != null && !c.isDeleted())
                .collect(Collectors.toList());
    }

    public synchronized void reload() {
        loadFromCsv();
    }
}