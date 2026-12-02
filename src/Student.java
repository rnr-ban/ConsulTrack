public class Student extends User {
    private String studentID;
    private String studentName;

    public Student(String studentID, String studentName) {
        super(studentID, studentName);
        this.studentID = studentID;
        this.studentName = studentName;
    }

    public String getStudentID() {
        return studentID;
    }

    public String getStudentName() {
        return studentName;
    }

    public void updateStudentDetails(String studentName) {
        this.studentName = studentName;
        setName(studentName);
    }

    public String getStudentDetails() {
        return "Student ID: " + studentID + " | Student Name: " + studentName;
    }

    @Override
    public String getUserDetails() {
        return getStudentDetails();
    }
}
