package client;

import java.util.Scanner;
import util.PasswordEncryptor;

public class CommandLineClient {
    private static ClientNetwork network = new ClientNetwork();
    private static Scanner scanner = new Scanner(System.in);
    private static boolean isLoggedIn = false;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   Course Timetable Inquiry System");
        System.out.println("========================================");
        
        if (!network.connect()) {
            System.out.println("Server connection failed");
            return;
        }
        System.out.println("Connected to server successfully!\n");
        
        mainMenu();
        
        network.disconnect();
        System.out.println("\nDisconnected from server.");
    }

    private static void mainMenu() {
        while (true) {
            System.out.println("========================================");
            System.out.println("              MAIN MENU");
            System.out.println("========================================");
            System.out.println("1. Student Query");
            System.out.println("2. Admin Management");
            System.out.println("3. Exit");
            System.out.println("========================================");
            System.out.print("Enter your choice: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    studentQueryMenu();
                    break;
                case "2":
                    adminMenu();
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.\n");
            }
        }
    }

    private static void studentQueryMenu() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("           STUDENT QUERY MENU");
            System.out.println("========================================");
            System.out.println("1. Query by Course Code");
            System.out.println("2. Query by Course Title");
            System.out.println("3. Query by Instructor");
            System.out.println("4. Query by Semester");
            System.out.println("5. Query by Classroom");
            System.out.println("6. Query by Time Slot");
            System.out.println("7. Query All Courses");
            System.out.println("8. Back to Main Menu");
            System.out.println("========================================");
            System.out.print("Enter your choice: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    queryByCode();
                    break;
                case "2":
                    queryByTitle();
                    break;
                case "3":
                    queryByInstructor();
                    break;
                case "4":
                    queryBySemester();
                    break;
                case "5":
                    queryByClassroom();
                    break;
                case "6":
                    queryByTime();
                    break;
                case "7":
                    queryAll();
                    break;
                case "8":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.\n");
            }
        }
    }

    private static void adminMenu() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("           ADMIN MANAGEMENT");
            System.out.println("========================================");
            System.out.println("Status: " + (isLoggedIn ? "Logged In" : "Not Logged In"));
            System.out.println("========================================");
            if (!isLoggedIn) {
                System.out.println("1. Login");
                System.out.println("2. Back to Main Menu");
            } else {
                System.out.println("1. Add Course");
                System.out.println("2. Update Course");
                System.out.println("3. Delete Course");
                System.out.println("4. View All Courses");
                System.out.println("5. Logout");
                System.out.println("6. Back to Main Menu");
            }
            System.out.println("========================================");
            System.out.print("Enter your choice: ");
            
            String choice = scanner.nextLine().trim();
            
            if (!isLoggedIn) {
                switch (choice) {
                    case "1":
                        adminLogin();
                        break;
                    case "2":
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.\n");
                }
            } else {
                switch (choice) {
                    case "1":
                        addCourse();
                        break;
                    case "2":
                        updateCourse();
                        break;
                    case "3":
                        deleteCourse();
                        break;
                    case "4":
                        queryAll();
                        break;
                    case "5":
                        logout();
                        break;
                    case "6":
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.\n");
                }
            }
        }
    }

    private static void queryByCode() {
        System.out.print("Enter course code: ");
        String code = scanner.nextLine().trim();
        String response = network.send("QUERY CODE " + code);
        displayResult(response);
    }

    private static void queryByTitle() {
        System.out.print("Enter course title: ");
        String title = scanner.nextLine().trim();
        String response = network.send("QUERY TITLE " + title);
        displayResult(response);
    }

    private static void queryByInstructor() {
        System.out.print("Enter instructor name: ");
        String instructor = scanner.nextLine().trim();
        String response = network.send("QUERY INSTRUCTOR " + instructor);
        displayResult(response);
    }

    private static void queryBySemester() {
        System.out.print("Enter semester: ");
        String semester = scanner.nextLine().trim();
        String response = network.send("QUERY SEMESTER " + semester);
        displayResult(response);
    }

    private static void queryByClassroom() {
        System.out.print("Enter classroom: ");
        String classroom = scanner.nextLine().trim();
        String response = network.send("QUERY CLASSROOM " + classroom);
        displayResult(response);
    }

    private static void queryByTime() {
        System.out.print("Enter time slot: ");
        String time = scanner.nextLine().trim();
        String response = network.send("QUERY TIME " + time);
        displayResult(response);
    }

    private static void queryAll() {
        String response = network.send("QUERY ALL");
        displayResult(response);
    }

    private static void adminLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        
        String encryptedPwd = PasswordEncryptor.encrypt(password);
        String response = network.send("LOGIN " + username + " " + encryptedPwd);
        
        if (response != null && response.startsWith("SUCCESS")) {
            isLoggedIn = true;
            System.out.println("\nLogin successful!");
        } else {
            System.out.println("\nLogin failed. Invalid username or password.");
        }
    }

    private static void logout() {
        isLoggedIn = false;
        System.out.println("Logged out successfully.");
    }

    private static void addCourse() {
        System.out.println("\n=== Add New Course ===");
        
        System.out.print("Course Code: ");
        String code = scanner.nextLine().trim();
        System.out.print("Course Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Instructor: ");
        String instructor = scanner.nextLine().trim();
        System.out.print("Semester: ");
        String semester = scanner.nextLine().trim();
        System.out.print("Time Slot: ");
        String time = scanner.nextLine().trim();
        System.out.print("Classroom: ");
        String classroom = scanner.nextLine().trim();
        
        if (code.isEmpty() || title.isEmpty() || instructor.isEmpty() || 
            semester.isEmpty() || time.isEmpty() || classroom.isEmpty()) {
            System.out.println("Error: All fields are required!");
            return;
        }
        
        String command = "ADD code=" + code + " title=" + title + " instructor=" + instructor + 
                        " semester=" + semester + " time=" + time + " classroom=" + classroom;
        String response = network.send(command);
        
        if (response != null && response.startsWith("SUCCESS")) {
            System.out.println("Course added successfully!");
        } else {
            System.out.println("Failed to add course: " + response);
        }
    }

    private static void updateCourse() {
        System.out.println("\n=== Update Course ===");
        
        System.out.print("Course Code to update: ");
        String code = scanner.nextLine().trim();
        System.out.print("New Course Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("New Instructor: ");
        String instructor = scanner.nextLine().trim();
        System.out.print("New Semester: ");
        String semester = scanner.nextLine().trim();
        System.out.print("New Time Slot: ");
        String time = scanner.nextLine().trim();
        System.out.print("New Classroom: ");
        String classroom = scanner.nextLine().trim();
        
        if (code.isEmpty() || title.isEmpty() || instructor.isEmpty() || 
            semester.isEmpty() || time.isEmpty() || classroom.isEmpty()) {
            System.out.println("Error: All fields are required!");
            return;
        }
        
        String command = "ADD code=" + code + " title=" + title + " instructor=" + instructor + 
                        " semester=" + semester + " time=" + time + " classroom=" + classroom;
        String response = network.send(command);
        
        if (response != null && response.startsWith("SUCCESS")) {
            System.out.println("Course updated successfully!");
        } else {
            System.out.println("Failed to update course: " + response);
        }
    }

    private static void deleteCourse() {
        System.out.println("\n=== Delete Course ===");
        
        System.out.print("Enter course code to delete: ");
        String code = scanner.nextLine().trim();
        
        if (code.isEmpty()) {
            System.out.println("Error: Course code is required!");
            return;
        }
        
        System.out.print("Are you sure you want to delete course " + code + "? (Y/N): ");
        String confirm = scanner.nextLine().trim().toUpperCase();
        
        if (!confirm.equals("Y")) {
            System.out.println("Delete operation cancelled.");
            return;
        }
        
        String response = network.send("DELETE " + code);
        
        if (response != null && response.startsWith("SUCCESS")) {
            System.out.println("Course deleted successfully!");
        } else {
            System.out.println("Failed to delete course: " + response);
        }
    }

    private static void displayResult(String response) {
        System.out.println("\n--- Query Result ---");
        if (response == null || response.trim().isEmpty()) {
            System.out.println("No result returned from server");
        } else if (response.startsWith("ERROR")) {
            System.out.println("Error: " + response);
        } else {
            String[] records = response.split("\\s*\\|\\|\\s*");
            if (records.length == 0 || (records.length == 1 && records[0].trim().isEmpty())) {
                System.out.println("No courses found.");
            } else {
                for (int i = 0; i < records.length; i++) {
                    System.out.println("\nCourse " + (i + 1) + ":");
                    System.out.println("----------------------------------------");
                    String[] fields = records[i].split(";");
                    for (String field : fields) {
                        String[] keyValue = field.trim().split("=", 2);
                        if (keyValue.length == 2) {
                            System.out.printf("%-12s %s%n", keyValue[0].trim() + ":", keyValue[1].trim());
                        }
                    }
                }
            }
        }
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}