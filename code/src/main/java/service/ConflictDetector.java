package service;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import model.Course;

public class ConflictDetector {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Checks if adding/updating a course causes any time/classroom conflict.
     *
     * @param courses all existing courses (non-deleted)
     * @param newCourse the course being added or updated
     * @return Optional containing an error message if conflict detected, empty otherwise
     */
    public Optional<String> validate(List<Course> courses, Course newCourse) {
        for (Course existing : courses) {
            if (existing.getCode().equalsIgnoreCase(newCourse.getCode())) {
                continue; // skip self when updating
            }
            String conflict = checkPair(existing, newCourse);
            if (conflict != null) {
                return Optional.of(conflict);
            }
        }
        return Optional.empty();
    }

    /**
     * Checks whether two courses conflict on time and classroom.
     * Two courses conflict if they share the same classroom AND their time slots overlap.
     */
    public String checkPair(Course a, Course b) {
        if (a == null || b == null) return null;
        if (a.isDeleted() || b.isDeleted()) return null;

        String aRoom = a.getClassroom();
        String bRoom = b.getClassroom();
        if (aRoom == null || bRoom == null) return null;
        if (!aRoom.equalsIgnoreCase(bRoom.trim())) return null;

        TimeSlot aSlot = parseTime(a.getTime());
        TimeSlot bSlot = parseTime(b.getTime());
        if (aSlot == null || bSlot == null) return null;

        if (aSlot.day != bSlot.day) return null;

        if (aSlot.start.isBefore(bSlot.end) && bSlot.start.isBefore(aSlot.end)) {
            return String.format("Conflict: '%s' (%s %s-%s) and '%s' (%s %s-%s) overlap in %s",
                    a.getCode(), aSlot.day, aSlot.start, aSlot.end,
                    b.getCode(), bSlot.day, bSlot.start, bSlot.end,
                    aRoom);
        }
        return null;
    }

    /**
     * Parses a time string like "Mon 10:00" into a structured TimeSlot.
     * Assumes each slot is 2 hours long by default.
     */
    public static TimeSlot parseTime(String time) {
        if (time == null || time.trim().isEmpty()) return null;
        String[] parts = time.trim().split("\\s+");
        if (parts.length < 2) return null;

        DayOfWeek day = parseDay(parts[0]);
        if (day == null) return null;

        try {
            LocalTime start = LocalTime.parse(parts[1], TIME_FORMAT);
            // Default duration: 2 hours
            LocalTime end = start.plusHours(2);
            return new TimeSlot(day, start, end);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static DayOfWeek parseDay(String day) {
        String d = day.toLowerCase(Locale.ROOT);
        switch (d) {
            case "mon": case "monday": return DayOfWeek.MONDAY;
            case "tue": case "tues": case "tuesday": return DayOfWeek.TUESDAY;
            case "wed": case "wednesday": return DayOfWeek.WEDNESDAY;
            case "thu": case "thur": case "thurs": case "thursday": return DayOfWeek.THURSDAY;
            case "fri": case "friday": return DayOfWeek.FRIDAY;
            case "sat": case "saturday": return DayOfWeek.SATURDAY;
            case "sun": case "sunday": return DayOfWeek.SUNDAY;
            default: return null;
        }
    }

    public static class TimeSlot {
        public final DayOfWeek day;
        public final LocalTime start;
        public final LocalTime end;

        public TimeSlot(DayOfWeek day, LocalTime start, LocalTime end) {
            this.day = day;
            this.start = start;
            this.end = end;
        }

        @Override
        public String toString() {
            return day + " " + start + "-" + end;
        }
    }
}
