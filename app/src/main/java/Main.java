import java.util.Scanner;
import operations.*;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n================================================");
            System.out.println("|  Health & Fitness Club Management System     |");
            System.out.println("================================================");
            System.out.println("\nSelect User Role:");
            System.out.println("1. Member");
            System.out.println("2. Trainer");
            System.out.println("3. Admin");
            System.out.println("0. Exit");
            System.out.print("\nChoice: ");

            int roleChoice = Integer.parseInt(scanner.nextLine());

            if (roleChoice == 0) {
                break;
            }

            switch (roleChoice) {
                case 1:
                    memberMenu(scanner);
                    break;
                case 2:
                    trainerMenu(scanner);
                    break;
                case 3:
                    adminMenu(scanner);
                    break;
                default:
                    System.out.println("Choose a valid option");
            }
        }

        scanner.close();
    }

    private static void memberMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== MEMBER MENU ===");
            System.out.println("1. Register New Member");
            System.out.println("2. Add Health Metric");
            System.out.println("3. View Dashboard");
            System.out.println("4. Register for Class");
            System.out.println("0. Back");
            System.out.print("\nChoice: ");

            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == 0) break;

            switch (choice) {
                case 1:
                    MemberOperations.registerMember(scanner);
                    break;
                case 2:
                    MemberOperations.addHealthMetric(scanner);
                    break;
                case 3:
                    MemberOperations.viewDashboard(scanner);
                    break;
                case 4:
                    MemberOperations.registerForClass(scanner);
                    break;
                default:
                    System.out.println("Choose a valid option");
            }
        }
    }

    private static void trainerMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== TRAINER MENU ===");
            System.out.println("1. Search Member");
            System.out.println("2. View Schedule");
            System.out.println("0. Back");
            System.out.print("\nChoice: ");

            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == 0) break;

            switch (choice) {
                case 1:
                    TrainerOperations.searchMember(scanner);
                    break;
                case 2:
                    TrainerOperations.viewSchedule(scanner);
                    break;
                default:
                    System.out.println("Choose a valid option");
            }
        }
    }

    private static void adminMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Assign Room to Class");
            System.out.println("2. Class Management");
            System.out.println("0. Back");
            System.out.print("\nChoice: ");

            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == 0) break;

            switch (choice) {
                case 1:
                    AdminOperations.assignRoom(scanner);
                    break;
                case 2:
                    classManagementMenu(scanner);
                    break;
                default:
                    System.out.println("Choose a valid option");
            }
        }
    }

    private static void classManagementMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== CLASS MANAGEMENT ===");
            System.out.println("1. Define new class");
            System.out.println("2. Assign trainer to class");
            System.out.println("3. Assign room to class");
            System.out.println("4. Update class schedule");
            System.out.println("0. Back");
            System.out.print("\nChoice: ");

            int choice = Integer.parseInt(scanner.nextLine());

            if (choice == 0) break;

            switch (choice) {
                case 1:
                    AdminOperations.createClass(scanner);
                    break;
                case 2:
                    AdminOperations.assignTrainer(scanner);
                    break;
                case 3:
                    AdminOperations.assignRoom(scanner);
                    break;
                case 4:
                    AdminOperations.updateClassSchedule(scanner);
                    break;
                default:
                    System.out.println("Choose a valid option");
            }
        }
    }
}
