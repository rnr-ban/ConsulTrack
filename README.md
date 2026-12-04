# ConsulTrack

ConsulTrack is a console-based Java application designed to modernize and streamline the student-teacher consultation process. It eliminates manual scheduling errors and disorganized paperwork, improving time management, preventing double bookings, and ensuring systematic tracking of student academic concerns[cite: 3].

## Features

- **Add & Track Consultations:** Auto-generates unique consultation IDs (`CONS-001`, `CONS-002`, ...) and stores records in a singly linked list (`ConsultationManager`).
- **Schedule Conflict & Overlap Detection:** Checks both in-memory records and `consultations.txt` for exact date/time matches and overlapping time intervals (defaulting single start times to a 30-minute window).
- **Strict Date & Time Input:** Enforces strict `YYYY-MM-DD` dates (`uuuu-MM-dd` with `ResolverStyle.STRICT`) and prompts for `AM`/`PM` when not already specified.
- **Search, Update & Delete:** Search records by Student ID or Consultation ID, and update or delete specific records by Consultation ID (`CONS-XXX`).
- **Summary Reporting:** Generates a formatted summary report of scheduled consultations via `ReportGenerator`.
- **File Persistence & Reset:** Automatically saves and loads records from `consultations.txt`, with an option to clear all records and reset the file.

‎## Problem Being Addressed
‎Manual or informal consultation scheduling—such as scattered chats, notes, or unvalidated spreadsheets—can lead to double-booked time slots, inconsistent record formats, out-of-hours booking requests, mismatched student IDs and names, and lost records across sessions. **ConsulTrack** provides a structured workflow to record, search, update, delete, summarize, and persist consultation records reliably.

‎## Project Objectives
‎* Provide an interactive menu-driven console interface for managing student consultation records.
‎* Enforce strict input validation across teacher names, numeric student IDs, student names, consultation topics, `YYYY-MM-DD` dates, and `7:00 AM – 7:00 PM` time slots.
‎* Prevent conflicting consultation times for the same teacher on the same date and enforce 1-to-1 student ID and student name binding.
‎* Persist records in `consultations.txt` and support summary reporting and record resets.

‎## Target Users
‎* **Students:** Booking, viewing, updating, or canceling consultation appointments with teachers.
‎* **Teachers / Instructors:** Reviewing scheduled consultations and avoiding overlapping appointment slots.
‎* **Coordinators / Administrators:** Searching records by Student ID or Consultation ID, generating summary reports, and resetting or managing stored consultation data.

‎## Main Features
‎* **Add Record:** Prompts for teacher name, student ID, student name, topic, date (`YYYY-MM-DD`), and time (`7:00 AM – 7:00 PM`), validates rules, checks schedule overlaps and student ID/name consistency, assigns a Consultation ID (`CONS-###`), and saves to `consultations.txt`.
‎* **Display All Records:** Traverses and prints all stored consultation records along with the total record count.
‎* **Search Record:** Looks up matching records by Student ID or Consultation ID.
‎* **Update Record:** Updates the topic, date, or time of an existing Consultation ID while re-checking time bounds and schedule conflicts.
‎* **Delete Record:** Removes a consultation record by Consultation ID and updates `consultations.txt`.
‎* **Generate Summary Report:** Uses `ReportGenerator` to produce a summary overview of consultation records.
‎* **Clear All Records:** Resets the in-memory records and `consultations.txt` file.

‎## Technologies Used
‎* **Programming Language:** Java (including `java.time` APIs such as `LocalDate`, `LocalTime`, `DateTimeFormatter`, and `ResolverStyle.STRICT`)
‎* **File Persistence:** Plain-text pipe-delimited storage (`consultations.txt`) via `BufferedReader` and `BufferedWriter`
‎* **Developer & Version Control Tools:** Visual Studio Code, Git, and GitHub
‎
‎## OOP Concepts Used
‎* **Encapsulation:** Domain entities (`Consultation`, `Student`, `Teacher`) and manager state (`ConsultationManager`) keep fields private and expose controlled methods/getters.
‎* **Composition / Association:** A `Consultation` object associates `Teacher` and `Student` objects and links to the next `Consultation` node (`getNext()` / `setNext()`) in a singly linked list.
‎* **Exception Handling:** Custom `InvalidConsultationException` separates validation and conflict errors from normal execution flow, handled cleanly in `Main`.
‎* **Modular Separation of Concerns:** Responsibilities are split across `Main` (console I/O and prompt loops), `ConsultationManager` (validation, conflict/identity checks, linked list operations, and file I/O), and `ReportGenerator` (summary reporting).

## Project Structure

- `Main.java` — Console menu loop, user prompts, `AM/PM` time helper, and exception handling.
- `ConsultationManager.java` — Singly linked list management, conflict/overlap detection, strict date validation, and `consultations.txt` file I/O.
- `Consultation.java` — Consultation record node (`consultationID`, `Student`, topic, date, time, `next` pointer).
- `User.java` — Abstract base class for system users.
- `Student.java` — Student model extending `User`.
- `Teacher.java` — Teacher model extending `User`.
- `ReportGenerator.java` — Generates summary reports from `ConsultationManager`.
- `InvalidConsultationException.java` — Custom checked exception for invalid inputs, missing records, and unavailable time slots.
- `consultations.txt` — Pipe-delimited text file storing persisted consultation records (`consultationID|studentID|studentName|topic|date|time`).

## How to Compile and Run

Make sure you have a Java Development Kit (JDK 8 or higher) installed, then run from the project root directory:

```bash
javac *.java
java Main
