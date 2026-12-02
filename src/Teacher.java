public class Teacher extends User {
    private String teacherId;

    public Teacher(String teacherId, String name) {
        super(teacherId, name);
        this.teacherId = teacherId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    @Override
    public String getUserDetails() {
        return "Teacher ID: " + teacherId + " | Name: " + getName();
    }

    public void manageConsultations(ConsultationManager manager) {
        if (manager != null) {
            manager.displayRecords();
        }
    }

    public void viewConsultationRecords(ConsultationManager manager) {
        if (manager != null) {
            manager.displayRecords();
        }
    }
}
