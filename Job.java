public class Job {
    private int jobId;
    private String title;
    private String description;
    private int recruiterId; // To track who posted this job

    // Constructor
    public Job(int jobId, String title, String description, int recruiterId) {
        this.jobId = jobId;
        this.title = title;
        this.description = description;
        this.recruiterId = recruiterId;
    }

    // Getters
    public int getJobId() { return jobId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getRecruiterId() { return recruiterId; }

    // A simple method to print job details beautifully
    public void displayJob() {
        System.out.println("--- Job ID: " + jobId + " ---");
        System.out.println("Title: " + title);
        System.out.println("Description: " + description);
        System.out.println("----------------------");
    }
}