package operations;

import java.sql.*;
import java.util.Scanner;
import connection.DatabaseConnection;


public class TrainerOperations {

    public static final DatabaseConnection database = new DatabaseConnection();

    // Operation 5: Member Lookup
    public static void searchMember(Scanner scanner) {
        System.out.println("\n=== Member Lookup ===");
        System.out.print("Enter member name: ");
        String searchName = scanner.nextLine();

        String query = "SELECT m.member_id, m.name, m.email, " +
                "hm.weight, hm.heart_rate, hm.recorded_at " +
                "FROM Member m " +
                "LEFT JOIN LATERAL (" +
                "    SELECT weight, heart_rate, recorded_at " +
                "    FROM HealthMetric " +
                "    WHERE member_id = m.member_id " +
                "    ORDER BY recorded_at DESC LIMIT 1" +
                ") hm ON true " +
                "WHERE LOWER(m.name) LIKE LOWER(?) " +
                "ORDER BY m.name";
        try (Connection conn = database.getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, "%" + searchName + "%");
            ResultSet rs = statement.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("\n--- Member Information ---");
                System.out.println("ID: " + rs.getInt("member_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));

                double weight = rs.getDouble("weight");
                if (!rs.wasNull()) {
                    System.out.println("\nLatest Metrics:");
                    System.out.println("  Weight: " + weight + " kg");
                    System.out.println("  Heart Rate: " + rs.getInt("heart_rate") + " bpm");
                    System.out.println("  Recorded: " + rs.getTimestamp("recorded_at"));
                } else {
                    System.out.println("\nNo health metrics recorded");
                }
                System.out.println("-------------------------");
            }

            if (!found) {
                System.out.println("No members found matching: " + searchName);
            }

        } catch (SQLException e) {
            System.out.println("Error finding member: " + e.getMessage());
        }
    }

    // Operation 6: Schedule View
    public static void viewSchedule(Scanner scanner) {
        System.out.println("\n=== Trainer Schedule ===");
        System.out.print("Enter trainer ID: ");
        int trainerId = Integer.parseInt(scanner.nextLine());

        try (Connection conn = database.getConnection()) {

            // Check if trainer exists
            String checkQuery = "SELECT name FROM Trainer WHERE trainer_id = ?";
            try (PreparedStatement statement = conn.prepareStatement(checkQuery)) {
                statement.setInt(1, trainerId);
                ResultSet rs = statement.executeQuery();
                if (!rs.next()) {
                    System.out.println("Error: Trainer not found");
                    return;
                }
                System.out.println("\nTrainer: " + rs.getString("name"));
            }

            // Get assigned classes
            String classQuery = "SELECT c.class_id, c.class_name, c.class_time, c.capacity, r.room_name, " +
                    "(SELECT COUNT(*) FROM MemberClassRegistration WHERE class_id = c.class_id) as enrolled " +
                    "FROM Class c " +
                    "LEFT JOIN Room r ON c.room_id = r.room_id " +
                    "WHERE c.trainer_id = ? " +
                    "ORDER BY c.class_time";

            try (PreparedStatement statement = conn.prepareStatement(classQuery)) {
                statement.setInt(1, trainerId);
                ResultSet rs = statement.executeQuery();

                System.out.println("\n--- Assigned Classes ---");
                boolean hasClasses = false;
                while (rs.next()) {
                    hasClasses = true;
                    System.out.println("\nClass ID: " + rs.getInt("class_id"));
                    System.out.println("Name: " + rs.getString("class_name"));
                    System.out.println("Time: " + rs.getTimestamp("class_time"));
                    System.out.println("Room: " + (rs.getString("room_name") != null ?
                            rs.getString("room_name") : "Not assigned"));
                    System.out.println("Capacity: " + rs.getInt("enrolled") + "/" + rs.getInt("capacity"));
                }

                if (!hasClasses) {
                    System.out.println("No classes assigned");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing schedule: " + e.getMessage());
        }
    }
}