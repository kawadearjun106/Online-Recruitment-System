public class User {
    // 1. Private variables (Encapsulation)
    private int id;
    private String name;
    private String email;
    private String password;
    private String role; // This will store either "Candidate" or "Recruiter"

    // 2. Constructor to create a new User
    public User(int id, String name, String email, String password, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // 3. Getters (to read the data later)
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}