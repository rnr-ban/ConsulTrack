public class ReportGenerator {
    private ConsultationManager consultationManager;

    public ReportGenerator(ConsultationManager consultationManager) {
        this.consultationManager = consultationManager;
    }

    public void generateSummaryReport() {
        System.out.println("\n========================================");
        System.out.println("     CONSULTATION SUMMARY REPORT        ");
        System.out.println("========================================");
        System.out.println("Total Scheduled Consultations: " + consultationManager.getTotalRecords());

        Consultation current = consultationManager.getHead();
        if (current == null) {
            System.out.println("No records available to summarize.");
        } else {
            int count = 1;
            while (current != null) {
                System.out.printf("%d. [%s] %s (%s) - %s @ %s%n",
                        count++,
                        current.getConsultationID(),
                        current.getStudent().getStudentName(),
                        current.getStudent().getStudentID(),
                        current.getConsultationTopic(),
                        current.getConsultationDate() + " " + current.getConsultationTime());
                current = current.getNext();
            }
        }
        System.out.println("========================================");
    }
}
