package operations;

import java.sql.*;
import java.util.Scanner;
import connection.DatabaseConnection;

public class AdminOperations {

    public static final DatabaseConnection database = new DatabaseConnection();

    // Operation 7: Room Booking (assign room to class)
    public static void assignRoom(Scanner scanner) {
        System.out.println("\n=== Assign Room to Class ===");
        System.out.print("Enter class ID: ");
        int classId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter room ID: ");
        int roomId = Integer.parseInt(scanner.nextLine());

        try (Connection conn = database.getConnection()) {
            // Trigger handles conflict checking
            String query = "UPDATE Class SET room_id = ? WHERE class_id = ?";

            try (PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setInt(1, roomId);
                statement.setInt(2, classId);
                int rows = statement.executeUpdate();

                if (rows > 0) {
                    System.out.println("Room assigned successfully");
                } else {
                    System.out.println("Class not found");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error assigning room: " + e.getMessage());
        }
    }

    // Operation 8: Class Management (create new class)
    public static void createClass(Scanner scanner) {
        System.out.println("\n=== Create New Class ===");
        System.out.print("Enter class name: ");
        String className = scanner.nextLine();
        System.out.print("Enter class time (YYYY-MM-DD HH:MM:SS): ");
        String classTime = scanner.nextLine();
        System.out.print("Enter capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter trainer ID: ");
        int trainerId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter room ID: ");
        int roomId = Integer.parseInt(scanner.nextLine());

        String query = "INSERT INTO Class (class_name, class_time, capacity, trainer_id, room_id) " + "VALUES (?, ?::timestamp, ?, ?, ?)";

        try (Connection conn = database.getConnection();
             PreparedStatement statement = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, className);
            statement.setString(2, classTime);
            statement.setInt(3, capacity);
            statement.setInt(4, trainerId);
            if (roomId == 0) {
                statement.setNull(5, Types.INTEGER);
            } else {
                statement.setInt(5, roomId);
            }

            statement.executeUpdate();

            ResultSet rs = statement.getGeneratedKeys();
            if (rs.next()) {
                System.out.println("Class created successfully with class ID: " + rs.getInt(1));
            }

        } catch (SQLException e) {
            System.out.println("Error creating class: " + e.getMessage());
        }
    }

    // Operation 8: Class Management (assign trainer to class)
    public static void assignTrainer(Scanner scanner) {
        System.out.println("\n=== Assign Trainer to Class ===");
        System.out.print("Enter class ID: ");
        int classId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter trainer ID: ");
        int trainerId = Integer.parseInt(scanner.nextLine());

        String query = "UPDATE Class SET trainer_id = ? WHERE class_id = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, trainerId);
            statement.setInt(2, classId);
            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Trainer assigned successfully");
            } else {
                System.out.println("Class not found");
            }

        } catch (SQLException e) {
            System.out.println("Error assigning trainer to class: " + e.getMessage());
        }
    }

    // Operation 8: Class Management (Update class schedule)
    public static void updateClassSchedule(Scanner scanner) {
        System.out.println("\n=== Update Class Schedule ===");
        System.out.print("Enter class ID: ");
        int classId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter new time (YYYY-MM-DD HH:MM:SS): ");
        String newTime = scanner.nextLine();

        String query = "UPDATE Class SET class_time = ?::timestamp WHERE class_id = ?";
        try (Connection conn = database.getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, newTime);
            statement.setInt(2, classId);
            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Class schedule updated");
            } else {
                System.out.println("Class not found");
            }

        } catch (SQLException e) {
            System.out.println("Error updating class schedule: " + e.getMessage());
        }
    }
}
