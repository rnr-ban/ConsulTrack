public class Consultation {
    private String consultationID;
    private Teacher teacher;
    private Student student;
    private String consultationTopic;
    private String consultationDate;
    private String consultationTime;
    private Consultation next;

    public Consultation(
            String consultationID,
            Teacher teacher,
            Student student,
            String consultationTopic,
            String consultationDate,
            String consultationTime) {
        this.consultationID = consultationID;
        this.teacher = teacher;
        this.student = student;
        this.consultationTopic = consultationTopic;
        this.consultationDate = consultationDate;
        this.consultationTime = consultationTime;
        this.next = null;
    }

    public String getConsultationID() {
        return consultationID;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public Student getStudent() {
        return student;
    }

    public String getConsultationTopic() {
        return consultationTopic;
    }

    public String getConsultationDate() {
        return consultationDate;
    }

    public String getConsultationTime() {
        return consultationTime;
    }

    public Consultation getNext() {
        return next;
    }

    public void setNext(Consultation next) {
        this.next = next;
    }

    public void updateConsultationDetails(String newTopic, String newDate, String newTime) {
        this.consultationTopic = newTopic;
        this.consultationDate = newDate;
        this.consultationTime = newTime;
    }

    public String getConsultationDetails() {
        String teacherName = (teacher != null) ? teacher.getName() : "N/A";
        return "Consultation ID : " + consultationID + "\n"
                + "Teacher Name    : " + teacherName + "\n"
                + "Student ID      : " + student.getStudentID() + "\n"
                + "Student Name    : " + student.getStudentName() + "\n"
                + "Topic           : " + consultationTopic + "\n"
                + "Date            : " + consultationDate + "\n"
                + "Time            : " + consultationTime;
    }
}