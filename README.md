# ConsulTrack

ConsulTrack is a console-based Java application designed to modernize and streamline the student-teacher consultation process. It eliminates manual scheduling errors and disorganized paperwork, improving time management, preventing double bookings, and ensuring systematic tracking of student academic concerns[cite: 3].

## Features

- **Add & Track Consultations:** Auto-generates unique consultation IDs (`CONS-001`, `CONS-002`, ...) and stores records in a singly linked list (`ConsultationManager`).
- **Schedule Conflict & Overlap Detection:** Checks both in-memory records and `consultations.txt` for exact date/time matches and overlapping time intervals (defaulting single start times to a 30-minute window).
- **Strict Date & Time Input:** Enforces strict `YYYY-MM-DD` dates (`uuuu-MM-dd` with `ResolverStyle.STRICT`) and prompts for `AM`/`PM` when not already specified.
- **Search, Update & Delete:** Search records by Student ID or Consultation ID, and update or delete specific records by Consultation ID (`CONS-XXX`).
- **Summary Reporting:** Generates a formatted summary report of scheduled consultations via `ReportGenerator`.
- **File Persistence & Reset:** Automatically saves and loads records from `consultations.txt`, with an option to clear all records and reset the file.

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
