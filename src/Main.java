import java.util.Scanner;

public class Main {
    private ConsultationManager consultationManager;
    private ReportGenerator reportGenerator;
    private Scanner scanner;

    public Main() {
        this.consultationManager = new ConsultationManager();
        this.reportGenerator = new ReportGenerator(consultationManager);
        this.scanner = new Scanner(System.in);
    }

    public void displayMenu() {
        System.out.println("\n========================================");
        System.out.println("  CONSULTRACK: CONSULTATION SCHEDULER   ");
        System.out.println("========================================");
        System.out.println("1. Add Record");
        System.out.println("2. Display All Records");
        System.out.println("3. Search Record");
        System.out.println("4. Update Record");
        System.out.println("5. Delete Record");
        System.out.println("6. Generate Summary Report");
        System.out.println("7. Exit");
        System.out.println("8. Clear All Records (Reset File)");
        System.out.println("========================================");
        System.out.print("Enter choice: ");
    }

    private String promptTimeWithPeriod(String promptLabel) throws InvalidConsultationException {
        System.out.print(promptLabel);
        String rawTime = scanner.nextLine().trim();

        if (rawTime.isEmpty()) {
            throw new InvalidConsultationException("Consultation Time cannot be empty.");
        }

        String upper = rawTime.toUpperCase();
        if (upper.contains("AM") || upper.contains("PM")) {
            return rawTime;
        }

        System.out.print("Is that AM or PM? (AM/PM): ");
        String period = scanner.nextLine().trim().toUpperCase();

        if (!period.equals("AM") && !period.equals("PM")) {
            throw new InvalidConsultationException("Please specify either AM or PM.");
        }

        if (rawTime.contains("-")) {
            String[] parts = rawTime.split("-", 2);
            return parts[0].trim() + " " + period + " - " + parts[1].trim() + " " + period;
        }

        return rawTime + " " + period;
    }

    public void start() {
        int choice = 0;

        while (choice != 7) {
            displayMenu();
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());

                switch (choice) {
                    case 1:
                        System.out.print("Enter Teacher Name to have a consultation with: ");
                        String teacherName = scanner.nextLine();

                        System.out.print("Enter Student ID: ");
                        String studentID = scanner.nextLine();

                        System.out.print("Enter Student Name: ");
                        String studentName = scanner.nextLine();

                        System.out.print("Enter Consultation Topic: ");
                        String topic = scanner.nextLine();

                        System.out.print("Enter Consultation Date (strict YYYY-MM-DD, e.g., 2026-11-27): ");
                        String date = scanner.nextLine();

                        String time = promptTimeWithPeriod("Enter Consultation Time: ");

                        consultationManager.addRecord(
                                teacherName, studentID, studentName, topic, date, time);
                        break;

                    case 2:
                        consultationManager.displayRecords();
                        break;

                    case 3:
                        System.out.print("Enter Student ID or Consultation ID to search: ");
                        String searchID = scanner.nextLine();
                        consultationManager.searchRecord(searchID);
                        break;

                    case 4:
                        System.out.print("Enter Consultation ID to update (e.g., CONS-001): ");
                        String updateID = scanner.nextLine();

                        if (consultationManager.existsByConsultationID(updateID)) {
                            System.out.print("Enter New Consultation Topic: ");
                            String newTopic = scanner.nextLine();

                            System.out.print("Enter New Consultation Date (strict YYYY-MM-DD, e.g., 2026-11-27): ");
                            String newDate = scanner.nextLine();

                            String newTime = promptTimeWithPeriod("Enter New Consultation Time: ");

                            consultationManager.updateRecord(updateID, newTopic, newDate, newTime);
                        } else {
                            System.out.println("Record not found.");
                        }
                        break;

                    case 5:
                        System.out.print("Enter Consultation ID to delete (e.g., CONS-001): ");
                        String deleteID = scanner.nextLine();
                        consultationManager.deleteRecord(deleteID);
                        break;

                    case 6:
                        reportGenerator.generateSummaryReport();
                        break;

                    case 7:
                        consultationManager.saveToFile();
                        System.out.println("Records saved to consultations.txt. Exiting program...");
                        break;

                    case 8:
                        System.out.print("Are you sure you want to delete all records and reset the file? (y/n): ");
                        String confirm = scanner.nextLine().trim().toLowerCase();
                        if (confirm.equals("y") || confirm.equals("yes")) {
                            consultationManager.clearAllRecords();
                        } else {
                            System.out.println("Reset cancelled.");
                        }
                        break;

                    default:
                        System.out.println("Invalid choice. Please enter 1-8.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 8.");
            } catch (InvalidConsultationException e) {
                System.out.println(e.getMessage());
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
        scanner.close();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.start();
    }
}
