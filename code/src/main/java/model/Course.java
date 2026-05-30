package model;
import java.util.Objects;

public class Course {
    private String code;
    private String title;
    private String instructor;
    private String semester;
    private String time;
    private String classroom;
    private boolean deleted;

    public Course() {}

    public Course(String code, String title, String instructor, String semester, String time, String classroom) {
        this.code = code;
        this.title = title;
        this.instructor = instructor;
        this.semester = semester;
        this.time = time;
        this.classroom = classroom;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public void setField(String field, String value) {
        switch (field.toLowerCase()) {
            case "code" -> this.code = value;
            case "title", "name" -> this.title = value;
            case "instructor" -> this.instructor = value;
            case "semester" -> this.semester = value;
            case "time" -> this.time = value;
            case "classroom", "room" -> this.classroom = value;
            case "deleted" -> this.deleted = "true".equalsIgnoreCase(value);
        }
    }

    public String getField(String field) {
        return switch (field.toLowerCase()) {
            case "code" -> code;
            case "title", "name" -> title;
            case "instructor" -> instructor;
            case "semester" -> semester;
            case "time" -> time;
            case "classroom", "room" -> classroom;
            default -> "";
        };
    }

    public String toCsvRow() {
        return String.join(",",
                csvEscape(code),
                csvEscape(title),
                csvEscape(instructor),
                csvEscape(semester),
                csvEscape(time),
                csvEscape(classroom),
                String.valueOf(deleted));
    }

    public static Course fromCsvRow(String line) {
        String[] parts = parseCsvLine(line);
        Course c = new Course();
        c.code = parts.length > 0 ? parts[0].trim() : "";
        c.title = parts.length > 1 ? parts[1].trim() : "";
        c.instructor = parts.length > 2 ? parts[2].trim() : "";
        c.semester = parts.length > 3 ? parts[3].trim() : "";
        c.time = parts.length > 4 ? parts[4].trim() : "";
        c.classroom = parts.length > 5 ? parts[5].trim() : "";
        c.deleted = parts.length > 6 && "true".equalsIgnoreCase(parts[6].trim());
        return c;
    }

    private static String csvEscape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String[] parseCsvLine(String line) {
        if (line == null || line.trim().isEmpty()) return new String[0];
        java.util.List<String> result = new java.util.ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(field.toString());
                    field.setLength(0);
                } else {
                    field.append(c);
                }
            }
        }
        result.add(field.toString());
        return result.toArray(new String[0]);
    }

    public Course copy() {
        Course c = new Course(code, title, instructor, semester, time, classroom);
        c.deleted = this.deleted;
        return c;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return Objects.equals(code, course.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return String.format("Code=%s; Title=%s; Instructor=%s; Semester=%s; Time=%s; Classroom=%s%s",
                code, title, instructor, semester, time, classroom,
                deleted ? "; Deleted=true" : "");
    }
}
