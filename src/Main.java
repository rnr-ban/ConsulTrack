import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final LocalTime EARLIEST_TIME = LocalTime.of(7, 0);
    private static final LocalTime LATEST_TIME = LocalTime.of(19, 0);

    private static final DateTimeFormatter STRICT_DATE_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd", Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter[] TIME_FORMATTERS = {
        DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    };

    public static void main(String[] args) {
        start();
    }

    public static void start() {
        ConsultationManager manager = new ConsultationManager();
        ReportGenerator reportGenerator = new ReportGenerator(manager);
        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleAddRecord(scanner, manager);
                    break;
                case "2":
                    manager.displayRecords();
                    break;
                case "3":
                    handleSearchRecord(scanner, manager);
                    break;
                case "4":
                    handleUpdateRecord(scanner, manager);
                    break;
                case "5":
                    handleDeleteRecord(scanner, manager);
                    break;
                case "6":
                    reportGenerator.generateSummaryReport();
                    break;
                case "7":
                    System.out.println("Exiting ConsulTrack. Goodbye!");
                    running = false;
                    break;
                case "8":
                    manager.clearAllRecords();
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 8.");
                    break;
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n========================================");
        System.out.println("     CONSULTRACK: CONSULTATION SCHEDULER");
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
    }

    private static void handleAddRecord(Scanner scanner, ConsultationManager manager) {
        String teacherName = promptTeacherName(scanner);
        String studentID = promptStudentID(scanner);
        String studentName = promptStudentName(scanner);
        String topic = promptTopic(scanner, "Enter Consultation Topic: ");
        String date = promptStrictDate(scanner, "Enter Consultation Date (YYYY-MM-DD): ");
        String time = promptValidTime(scanner, "Enter Consultation Time (7:00 AM - 7:00 PM)");

        try {
            manager.addRecord(teacherName, studentID, studentName, topic, date, time);
        } catch (InvalidConsultationException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void handleSearchRecord(Scanner scanner, ConsultationManager manager) {
        System.out.print("Enter Student ID or Consultation ID to search: ");
        String queryID = scanner.nextLine().trim();

        try {
            manager.searchRecord(queryID);
        } catch (InvalidConsultationException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void handleUpdateRecord(Scanner scanner, ConsultationManager manager) {
        System.out.print("Enter Consultation ID to update: ");
        String consultationID = scanner.nextLine().trim();

        if (consultationID.isEmpty()) {
            System.out.println("Consultation ID cannot be empty.");
            return;
        }

        if (!manager.existsByConsultationID(consultationID)) {
            System.out.println("Record not found.");
            return;
        }

        String newTopic = promptTopic(scanner, "Enter New Consultation Topic: ");
        String newDate = promptStrictDate(scanner, "Enter New Consultation Date (YYYY-MM-DD): ");
        String newTime = promptValidTime(scanner, "Enter New Consultation Time (7:00 AM - 7:00 PM)");

        try {
            manager.updateRecord(consultationID, newTopic, newDate, newTime);
        } catch (InvalidConsultationException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void handleDeleteRecord(Scanner scanner, ConsultationManager manager) {
        System.out.print("Enter Consultation ID to delete: ");
        String consultationID = scanner.nextLine().trim();

        try {
            manager.deleteRecord(consultationID);
        } catch (InvalidConsultationException e) {
            System.out.println(e.getMessage());
        }
    }

    private static String promptTeacherName(Scanner scanner) {
        while (true) {
            System.out.print("Enter Teacher Name to have a consultation with: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Invalid input: Teacher Name cannot be empty.");
            } else if (!input.matches("[a-zA-Z .'-]+") || !input.matches(".*[a-zA-Z].*")) {
                System.out.println("Invalid input.");
            } else {
                return input;
            }
        }
    }

    private static String promptStudentID(Scanner scanner) {
        while (true) {
            System.out.print("Enter Student ID: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Invalid input: Student ID cannot be empty.");
            } else if (!input.matches("\\d+")) {
                System.out.println("Invalid input: Student ID can only contain numbers.");
            } else {
                return input;
            }
        }
    }

    private static String promptStudentName(Scanner scanner) {
        while (true) {
            System.out.print("Enter Student Name: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Invalid input: Student Name cannot be empty.");
            } else if (!input.matches("[a-zA-Z ,.'-]+") || !input.matches(".*[a-zA-Z].*")) {
                System.out.println("Invalid input.");
            } else {
                return input;
            }
        }
    }

    private static String promptTopic(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Invalid input: Consultation Topic cannot be empty.");
            } else if (!input.matches("[a-zA-Z0-9 ,.?!'/-]+") || !input.matches(".*[a-zA-Z0-9].*")) {
                System.out.println("Invalid input: Consultation Topic contains invalid symbols.");
            } else {
                return input;
            }
        }
    }

    private static String promptStrictDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Invalid input: Consultation Date cannot be empty. Use YYYY-MM-DD.");
                continue;
            }
            try {
                LocalDate.parse(input, STRICT_DATE_FORMATTER);
                return input;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid input: Use strict YYYY-MM-DD format (e.g., 2026-11-27).");
            }
        }
    }

    private static String promptValidTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty() || !isValidTimeSlot(input)) {
                System.out.println("Invalid input: Consultation Time must be between 7:00 AM and 7:00 PM.");
            } else {
                return input;
            }
        }
    }

    private static boolean isWithinAllowedHours(LocalTime time) {
        return time != null && !time.isBefore(EARLIEST_TIME) && !time.isAfter(LATEST_TIME);
    }

    private static boolean isValidTimeSlot(String timeInput) {
        String normalized = timeInput.trim().replace("–", "-").replace("—", "-");
        String[] parts = normalized.split("-");

        if (parts.length == 2) {
            LocalTime start = parseTimePoint(parts[0]);
            LocalTime end = parseTimePoint(parts[1]);
            return isWithinAllowedHours(start) && isWithinAllowedHours(end) && end.isAfter(start);
        }

        if (parts.length == 1) {
            LocalTime start = parseTimePoint(parts[0]);
            return isWithinAllowedHours(start);
        }

        return false;
    }

    private static LocalTime parseTimePoint(String raw) {
        String cleaned = raw.trim().toUpperCase(Locale.ENGLISH).replaceAll("\\s+", " ");
        for (DateTimeFormatter formatter : TIME_FORMATTERS) {
            try {
                return LocalTime.parse(cleaned, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }
}