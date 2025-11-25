package operations;

import java.sql.*;
import java.util.Scanner;
import connection.DatabaseConnection;

public class MemberOperations {

    public static final DatabaseConnection database = new DatabaseConnection();

    // Operation 1: User Registration
    public static void registerMember(Scanner scanner) {
        System.out.println("\n=== User Registration ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter date of birth (YYYY-MM-DD): ");
        String dob = scanner.nextLine();
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        System.out.print("Enter gender: ");
        String gender = scanner.nextLine();

        String query = "INSERT INTO Member (name, email, dob, phone, gender) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = database.getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setDate(3, Date.valueOf(dob));
            statement.setString(4, phone);
            statement.setString(5, gender);

            statement.executeUpdate();
            System.out.println("Member registered successfully");

        } catch (SQLException e) {
            System.out.println("Error registering member: " + e.getMessage());
        }
    }

    // Operation 2: Health History (Log metric)
    public static void addHealthMetric(Scanner scanner) {
        System.out.println("\n=== Add Health Metric ===");
        System.out.print("Enter member ID: ");
        int memberId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter weight (kg): ");
        double weight = Double.parseDouble(scanner.nextLine());
        System.out.print("Enter heart rate (bpm): ");
        int heartRate = Integer.parseInt(scanner.nextLine());

        String query = "INSERT INTO HealthMetric (member_id, weight, heart_rate) VALUES (?, ?, ?)";
        try (Connection conn = database.getConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, memberId);
            statement.setDouble(2, weight);
            statement.setInt(3, heartRate);

            statement.executeUpdate();
            System.out.println("Health metric recorded successfully");

        } catch (SQLException e) {
            System.out.println("Error recording health metric: " + e.getMessage());
        }
    }

    // Operation 3: Dashboard
    public static void viewDashboard(Scanner scanner) {
        System.out.println("\n=== Member Dashboard ===");
        System.out.print("Enter member ID: ");
        int memberId = Integer.parseInt(scanner.nextLine());

        try (Connection conn = database.getConnection()) {
            // Utilizing the view here for a simple query
            String dashboardQuery = "SELECT * FROM MemberDashboardView WHERE member_id = ?";
            try (PreparedStatement statement = conn.prepareStatement(dashboardQuery)) {
                statement.setInt(1, memberId);
                ResultSet rs = statement.executeQuery();

                if (!rs.next()) {
                    System.out.println("Error: Member not found");
                    return;
                }

                System.out.println("\nMember: " + rs.getString("name"));

                System.out.println("\n--- Latest Health Stats ---");
                double weight = rs.getDouble("weight");
                if (!rs.wasNull()) {
                    System.out.println("Weight: " + weight + " kg");
                    System.out.println("Heart Rate: " + rs.getInt("heart_rate") + " bpm");
                    System.out.println("Recorded: " + rs.getTimestamp("recorded_at"));
                } else {
                    System.out.println("No health metrics recorded yet");
                }

                System.out.println("\n--- Class Participation ---");
                System.out.println("Total Classes Registered: " + rs.getInt("total_classes"));
            }

            // Upcoming classes query
            String upcomingQuery = "SELECT c.class_name, c.class_time " +
                    "FROM Class c " +
                    "JOIN MemberClassRegistration mcr ON c.class_id = mcr.class_id " +
                    "WHERE mcr.member_id = ? AND c.class_time > CURRENT_TIMESTAMP " +
                    "ORDER BY c.class_time";

            try (PreparedStatement statement = conn.prepareStatement(upcomingQuery)) {
                statement.setInt(1, memberId);
                ResultSet rs = statement.executeQuery();

                System.out.println("\n--- Upcoming Classes ---");
                boolean hasUpcoming = false;
                while (rs.next()) {
                    hasUpcoming = true;
                    System.out.println("- " + rs.getString("class_name") +
                            " at " + rs.getTimestamp("class_time"));
                }
                if (!hasUpcoming) {
                    System.out.println("No upcoming classes");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error viewing dashboard: " + e.getMessage());
        }
    }

    // Operation 4: Group Class Registration
    public static void registerForClass(Scanner scanner) {
        System.out.println("\n=== Register for Group Class ===");
        System.out.print("Enter member ID: ");
        int memberId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter class ID: ");
        int classId = Integer.parseInt(scanner.nextLine());

        try (Connection conn = database.getConnection()) {

            // Check if class exists and get capacity
            String checkClassQuery = "SELECT capacity, " +
                    "(SELECT COUNT(*) FROM MemberClassRegistration WHERE class_id = ?) as enrolled " +
                    "FROM Class WHERE class_id = ?";

            try (PreparedStatement statement = conn.prepareStatement(checkClassQuery)) {
                statement.setInt(1, classId);
                statement.setInt(2, classId);
                ResultSet rs = statement.executeQuery();

                if (!rs.next()) {
                    System.out.println("Error: Class does not exist");
                    return;
                }

                int capacity = rs.getInt("capacity");
                int enrolled = rs.getInt("enrolled");

                if (enrolled >= capacity) {
                    System.out.println("Error: Class is full (capacity: " + capacity + ")");
                    return;
                }
            }

            // Check if already enrolled
            String checkDupQuery = "SELECT 1 FROM MemberClassRegistration WHERE member_id = ? AND class_id = ?";

            try (PreparedStatement statement = conn.prepareStatement(checkDupQuery)) {
                statement.setInt(1, memberId);
                statement.setInt(2, classId);
                ResultSet rs = statement.executeQuery();

                if (rs.next()) {
                    System.out.println("Error: Already registered for this class");
                    return;
                }
            }

            String insertQuery = "INSERT INTO MemberClassRegistration (member_id, class_id) VALUES (?, ?)";
            try (PreparedStatement statement = conn.prepareStatement(insertQuery)) {
                statement.setInt(1, memberId);
                statement.setInt(2, classId);
                statement.executeUpdate();
                System.out.println("Successfully registered for class");
            }

        } catch (SQLException e) {
            System.out.println("Error registering for class: " + e.getMessage());
        }
    }
}
