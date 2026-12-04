import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public class ConsultationManager {
    private static final String DEFAULT_FILE_PATH = "consultations.txt";
    private static final LocalTime EARLIEST_TIME = LocalTime.of(7, 0);
    private static final LocalTime LATEST_TIME = LocalTime.of(19, 0);

    private Consultation head;
    private int totalRecords;
    private int idCounter;
    private int teacherCounter;
    private final String filePath;

    private static final DateTimeFormatter STRICT_DATE_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd", Locale.ENGLISH)
            .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter[] TIME_FORMATTERS = {
        DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
    };

    public ConsultationManager() {
        this(DEFAULT_FILE_PATH);
    }

    public ConsultationManager(String filePath) {
        this.head = null;
        this.totalRecords = 0;
        this.idCounter = 1;
        this.teacherCounter = 1;
        this.filePath = filePath;
        loadFromFile();
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public Consultation getHead() {
        return head;
    }

    private LocalDate parseStrictDate(String dateStr) throws InvalidConsultationException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new InvalidConsultationException(
                    "Consultation Date cannot be empty. Use strict YYYY-MM-DD format.");
        }
        try {
            return LocalDate.parse(dateStr.trim(), STRICT_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidConsultationException(
                    "Invalid date format. Please use strict YYYY-MM-DD format (e.g., 2026-11-27)");
        }
    }

    private void validateTeacherName(String teacherName) throws InvalidConsultationException {
        if (teacherName == null || teacherName.trim().isEmpty()) {
            throw new InvalidConsultationException("Teacher Name cannot be empty.");
        }
        String trimmed = teacherName.trim();
        if (!trimmed.matches("[a-zA-Z .'-]+") || !trimmed.matches(".*[a-zA-Z].*")) {
            throw new InvalidConsultationException("Invalid Teacher Name: symbols and numbers are not allowed.");
        }
    }

    private void validateStudentID(String studentID) throws InvalidConsultationException {
        if (studentID == null || studentID.trim().isEmpty()) {
            throw new InvalidConsultationException("Student ID cannot be empty.");
        }
        if (!studentID.trim().matches("\\d+")) {
            throw new InvalidConsultationException("Invalid Student ID: only numbers are allowed.");
        }
    }

    private void validateStudentName(String studentName) throws InvalidConsultationException {
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new InvalidConsultationException("Student Name cannot be empty.");
        }
        String trimmed = studentName.trim();
        if (!trimmed.matches("[a-zA-Z ,.'-]+") || !trimmed.matches(".*[a-zA-Z].*")) {
            throw new InvalidConsultationException("Invalid Student Name: numbers and unnecessary symbols are not allowed.");
        }
    }

    private void validateTopic(String topic) throws InvalidConsultationException {
        if (topic == null || topic.trim().isEmpty()) {
            throw new InvalidConsultationException("Consultation Topic cannot be empty.");
        }
        String trimmed = topic.trim();
        if (!trimmed.matches("[a-zA-Z0-9 ,.?!'/-]+") || !trimmed.matches(".*[a-zA-Z0-9].*")) {
            throw new InvalidConsultationException("Invalid Consultation Topic: unnecessary symbols are not allowed.");
        }
    }

    private void validateInputFields(
            String teacherName, String studentID, String studentName, String topic, String date, String time)
            throws InvalidConsultationException {
        validateTeacherName(teacherName);
        validateStudentID(studentID);
        validateStudentName(studentName);
        validateTopic(topic);
        parseStrictDate(date);

        if (time == null || time.trim().isEmpty() || parseTimeSlot(time) == null) {
            throw new InvalidConsultationException(
                    "Invalid Consultation Time. Consultation Time must be between 7:00 AM and 7:00 PM.");
        }
    }

    private void checkStudentIdentityMapping(String studentID, String studentName)
            throws InvalidConsultationException {
        String targetID = studentID.trim();
        String targetName = studentName.trim();

        Consultation current = head;
        while (current != null) {
            if (current.getStudent() != null) {
                String existingID = current.getStudent().getStudentID().trim();
                String existingName = current.getStudent().getStudentName().trim();

                boolean sameID = existingID.equalsIgnoreCase(targetID);
                boolean sameName = existingName.equalsIgnoreCase(targetName);

                if (sameID && !sameName) {
                    throw new InvalidConsultationException(
                            "Student ID " + targetID + " is already strictly assigned to \"" + existingName + "\".");
                }
                if (sameName && !sameID) {
                    throw new InvalidConsultationException(
                            "Student Name \"" + existingName + "\" is already strictly registered under ID " + existingID + ".");
                }
            }
            current = current.getNext();
        }

        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length != 7) {
                    continue;
                }

                String savedID = parts[2].trim();
                String savedName = parts[3].trim();

                boolean sameID = savedID.equalsIgnoreCase(targetID);
                boolean sameName = savedName.equalsIgnoreCase(targetName);

                if (sameID && !sameName) {
                    throw new InvalidConsultationException(
                            "Student ID " + targetID + " is already strictly assigned to \"" + savedName + "\".");
                }
                if (sameName && !sameID) {
                    throw new InvalidConsultationException(
                            "Student Name \"" + savedName + "\" is already strictly registered under ID " + savedID + ".");
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not read " + filePath + " (" + e.getMessage() + ")");
        }
    }

    private void appendNodeInternal(Consultation newNode) {
        if (head == null) {
            head = newNode;
        } else {
            Consultation current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }
            current.setNext(newNode);
        }
        totalRecords++;
    }

    public void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }

        head = null;
        totalRecords = 0;
        idCounter = 1;
        teacherCounter = 1;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Format: consultationID|teacherName|studentID|studentName|topic|date|time
                String[] parts = line.split("\\|", -1);
                if (parts.length != 7) {
                    System.out.println("Skipping malformed line in " + filePath + ": " + line);
                    continue;
                }

                String consultationID = parts[0].trim();
                String teacherName = parts[1].trim();
                String studentID = parts[2].trim();
                String studentName = parts[3].trim();
                String topic = parts[4].trim();
                String date = parts[5].trim();
                String time = parts[6].trim();

                Teacher teacher = new Teacher(String.format("TCH-%03d", teacherCounter++), teacherName);
                Student student = new Student(studentID, studentName);
                Consultation node = new Consultation(consultationID, teacher, student, topic, date, time);
                appendNodeInternal(node);

                if (consultationID.toUpperCase(Locale.ENGLISH).startsWith("CONS-")) {
                    try {
                        int num = Integer.parseInt(consultationID.substring(5).trim());
                        if (num >= idCounter) {
                            idCounter = num + 1;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not read " + filePath + " (" + e.getMessage() + ")");
        }
    }

    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            Consultation current = head;
            while (current != null) {
                String teacherName = (current.getTeacher() != null) ? current.getTeacher().getName() : "";
                String line = String.join("|",
                        sanitizeField(current.getConsultationID()),
                        sanitizeField(teacherName),
                        sanitizeField(current.getStudent().getStudentID()),
                        sanitizeField(current.getStudent().getStudentName()),
                        sanitizeField(current.getConsultationTopic()),
                        sanitizeField(current.getConsultationDate()),
                        sanitizeField(current.getConsultationTime()));
                writer.write(line);
                writer.newLine();
                current = current.getNext();
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not save records to " + filePath + " (" + e.getMessage() + ")");
        }
    }

    private String sanitizeField(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }

    private LocalDate parseDateSafe(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr.trim(), STRICT_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private LocalTime parseTimePoint(String raw) {
        String cleaned = raw.trim().toUpperCase(Locale.ENGLISH).replaceAll("\\s+", " ");
        for (DateTimeFormatter formatter : TIME_FORMATTERS) {
            try {
                return LocalTime.parse(cleaned, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    private boolean isWithinAllowedHours(LocalTime time) {
        return time != null && !time.isBefore(EARLIEST_TIME) && !time.isAfter(LATEST_TIME);
    }

    private static class TimeSlot {
        final LocalTime start;
        final LocalTime end;

        TimeSlot(LocalTime start, LocalTime end) {
            this.start = start;
            this.end = end;
        }

        boolean overlaps(TimeSlot other) {
            return this.start.isBefore(other.end) && other.start.isBefore(this.end);
        }
    }

    private TimeSlot parseTimeSlot(String timeInput) {
        if (timeInput == null || timeInput.trim().isEmpty()) {
            return null;
        }
        String normalized = timeInput.trim().replace("–", "-").replace("—", "-");
        String[] parts = normalized.split("-");

        if (parts.length == 2) {
            LocalTime start = parseTimePoint(parts[0]);
            LocalTime end = parseTimePoint(parts[1]);
            if (isWithinAllowedHours(start) && isWithinAllowedHours(end) && end.isAfter(start)) {
                return new TimeSlot(start, end);
            }
            return null;
        }

        if (parts.length == 1) {
            LocalTime start = parseTimePoint(parts[0]);
            if (isWithinAllowedHours(start)) {
                LocalTime end = start.plusMinutes(30);
                if (end.isAfter(LATEST_TIME)) {
                    end = LATEST_TIME;
                }
                return new TimeSlot(start, end);
            }
        }
        return null;
    }

    private boolean isSameDate(String dateA, String dateB) {
        LocalDate parsedA = parseDateSafe(dateA);
        LocalDate parsedB = parseDateSafe(dateB);
        if (parsedA != null && parsedB != null) {
            return parsedA.equals(parsedB);
        }
        return dateA.trim().equalsIgnoreCase(dateB.trim());
    }

    private boolean isSameTeacher(String teacherA, String teacherB) {
        if (teacherA == null || teacherB == null) {
            return false;
        }
        return teacherA.trim().equalsIgnoreCase(teacherB.trim());
    }

    private boolean hasConflictInList(
            String teacherName, String date, String time, Consultation excludeNode) {
        TimeSlot newSlot = parseTimeSlot(time);
        Consultation current = head;

        while (current != null) {
            String currentTeacherName = (current.getTeacher() != null) ? current.getTeacher().getName() : "";
            if (current != excludeNode
                    && isSameTeacher(currentTeacherName, teacherName)
                    && isSameDate(current.getConsultationDate(), date)) {
                if (current.getConsultationTime().trim().equalsIgnoreCase(time.trim())) {
                    return true;
                }

                TimeSlot existingSlot = parseTimeSlot(current.getConsultationTime());
                if (newSlot != null && existingSlot != null && newSlot.overlaps(existingSlot)) {
                    return true;
                }
            }
            current = current.getNext();
        }
        return false;
    }

    public boolean isDateTimeTakenInFile(
            String teacherName, String date, String time, String excludeConsultationID) {
        File file = new File(filePath);
        if (!file.exists()) {
            return false;
        }

        TimeSlot requestedSlot = parseTimeSlot(time);

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Format: consultationID|teacherName|studentID|studentName|topic|date|time
                String[] parts = line.split("\\|", -1);
                if (parts.length != 7) {
                    continue;
                }

                String savedConsultationID = parts[0].trim();
                String savedTeacherName = parts[1].trim();
                String savedDate = parts[5].trim();
                String savedTime = parts[6].trim();

                if (excludeConsultationID != null
                        && savedConsultationID.equalsIgnoreCase(excludeConsultationID.trim())) {
                    continue;
                }

                if (isSameTeacher(savedTeacherName, teacherName) && isSameDate(savedDate, date)) {
                    if (savedTime.equalsIgnoreCase(time.trim())) {
                        return true;
                    }

                    TimeSlot savedSlot = parseTimeSlot(savedTime);
                    if (requestedSlot != null && savedSlot != null && requestedSlot.overlaps(savedSlot)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Could not read " + filePath + " (" + e.getMessage() + ")");
        }

        return false;
    }

    private boolean isSlotUnavailable(
            String teacherName, String date, String time, Consultation excludeNode, String excludeConsultationID) {
        return hasConflictInList(teacherName, date, time, excludeNode)
                || isDateTimeTakenInFile(teacherName, date, time, excludeConsultationID);
    }

    // 1. Insertion
    public void addRecord(
            String teacherName, String studentID, String studentName, String topic, String date, String time)
            throws InvalidConsultationException {
        validateInputFields(teacherName, studentID, studentName, topic, date, time);
        checkStudentIdentityMapping(studentID, studentName);

        if (isSlotUnavailable(teacherName, date, time, null, null)) {
            throw new InvalidConsultationException("That teacher is not available at that date and time.");
        }

        String consultationID = String.format("CONS-%03d", idCounter++);
        Teacher teacher = new Teacher(String.format("TCH-%03d", teacherCounter++), teacherName.trim());
        Student student = new Student(studentID.trim(), studentName.trim());
        Consultation newNode = new Consultation(
                consultationID, teacher, student, topic.trim(), date.trim(), time.trim());
        appendNodeInternal(newNode);
        saveToFile();
        System.out.println("Record added. Consultation ID: " + consultationID);
    }

    // 2. Traversal
    public void displayRecords() {
        if (head == null) {
            System.out.println("No consultation records found.");
            return;
        }

        System.out.println("\n--- ALL CONSULTATION RECORDS ---");
        Consultation current = head;
        while (current != null) {
            System.out.println("----------------------------------------");
            System.out.println(current.getConsultationDetails());
            current = current.getNext();
        }
        System.out.println("----------------------------------------");
        System.out.println("Total records: " + totalRecords);
    }

    // 3. Search by Student ID or Consultation ID
    public void searchRecord(String queryID) throws InvalidConsultationException {
        if (queryID == null || queryID.trim().isEmpty()) {
            throw new InvalidConsultationException("ID cannot be empty.");
        }

        String trimmedQuery = queryID.trim();
        Consultation current = head;
        int foundCount = 0;

        while (current != null) {
            boolean matchesStudent = current.getStudent().getStudentID().equalsIgnoreCase(trimmedQuery);
            boolean matchesConsultation = current.getConsultationID().equalsIgnoreCase(trimmedQuery);

            if (matchesStudent || matchesConsultation) {
                if (foundCount == 0) {
                    System.out.println("\n--- MATCHING RECORD(S) ---");
                }
                System.out.println("----------------------------------------");
                System.out.println(current.getConsultationDetails());
                foundCount++;
            }
            current = current.getNext();
        }

        if (foundCount > 0) {
            System.out.println("----------------------------------------");
        }
        System.out.println("Total records found: " + foundCount);
    }

    public boolean existsByConsultationID(String consultationID) {
        if (consultationID == null || consultationID.trim().isEmpty()) {
            return false;
        }
        Consultation current = head;
        while (current != null) {
            if (current.getConsultationID().equalsIgnoreCase(consultationID.trim())) {
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    // 4. Update by Consultation ID
    public void updateRecord(String consultationID, String newTopic, String newDate, String newTime)
            throws InvalidConsultationException {
        if (consultationID == null || consultationID.trim().isEmpty()) {
            throw new InvalidConsultationException("Consultation ID cannot be empty.");
        }
        validateTopic(newTopic);
        parseStrictDate(newDate);
        if (newTime == null || newTime.trim().isEmpty() || parseTimeSlot(newTime) == null) {
            throw new InvalidConsultationException(
                    "Invalid Consultation Time. Consultation Time must be between 7:00 AM and 7:00 PM.");
        }

        Consultation current = head;

        while (current != null) {
            if (current.getConsultationID().equalsIgnoreCase(consultationID.trim())) {
                String existingTeacherName = (current.getTeacher() != null) ? current.getTeacher().getName() : "";
                if (isSlotUnavailable(existingTeacherName, newDate, newTime, current, consultationID)) {
                    throw new InvalidConsultationException("That teacher is not available at that date and time.");
                }
                current.updateConsultationDetails(newTopic.trim(), newDate.trim(), newTime.trim());
                saveToFile();
                System.out.println("Record updated.");
                return;
            }
            current = current.getNext();
        }

        throw new InvalidConsultationException("Record not found.");
    }

    // 5. Delete by Consultation ID
    public void deleteRecord(String consultationID) throws InvalidConsultationException {
        if (consultationID == null || consultationID.trim().isEmpty()) {
            throw new InvalidConsultationException("Consultation ID cannot be empty.");
        }
        if (head == null) {
            throw new InvalidConsultationException("Record not found.");
        }

        if (head.getConsultationID().equalsIgnoreCase(consultationID.trim())) {
            head = head.getNext();
            totalRecords--;
            saveToFile();
            System.out.println("Record deleted.");
            return;
        }

        Consultation current = head;
        while (current.getNext() != null) {
            if (current.getNext().getConsultationID().equalsIgnoreCase(consultationID.trim())) {
                current.setNext(current.getNext().getNext());
                totalRecords--;
                saveToFile();
                System.out.println("Record deleted.");
                return;
            }
            current = current.getNext();
        }

        throw new InvalidConsultationException("Record not found.");
    }

    // 8. Clear All Records & Reset Text File
    public void clearAllRecords() {
        head = null;
        totalRecords = 0;
        idCounter = 1;
        teacherCounter = 1;
        saveToFile();
        System.out.println("All records cleared.");
    }
}