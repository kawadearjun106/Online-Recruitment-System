public class Candidate extends User {
    private String resumeContent;

    // Constructor
    public Candidate(int id, String name, String email, String password) {
        // 'super' calls the parent (User) constructor and sets the role automatically
        super(id, name, email, password, "Candidate"); 
        this.resumeContent = "No resume uploaded yet.";
    }

    // Methods to handle the resume (Fulfills FR3)
    public void addResume(String content) {
        this.resumeContent = content;
        System.out.println("Resume updated successfully!");
    }

    public String getResumeContent() {
        return resumeContent;
    }
}