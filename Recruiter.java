public class Recruiter extends User {
    private String companyName;

    // Constructor
    public Recruiter(int id, String name, String email, String password, String companyName) {
        super(id, name, email, password, "Recruiter");
        this.companyName = companyName;
    }

    public String getCompanyName() {
        return companyName;
    }
}