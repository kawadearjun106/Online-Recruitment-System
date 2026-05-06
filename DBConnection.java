import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DBConnection {
    // 1. Database Credentials (Change these to match your local MySQL setup)
    private static final String URL = "jdbc:mysql://localhost:3306/recruitment_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Arjun@123";

    // 2. Method to establish the database connection
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Connect to the database using the credentials
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return conn;
    }

    // 3. Method to save a new User (Candidate or Recruiter) to the database
    public static void registerUser(User user) {
        // The SQL query with '?' placeholders to prevent SQL injection
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";

        // Try-with-resources ensures the connection closes automatically
        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Replace the '?' with the actual user data
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getRole());

            // Execute the SQL command
            pstmt.executeUpdate();
            System.out.println(user.getName() + " registered successfully as " + user.getRole() + "!");

        } catch (SQLException e) {
            System.out.println("Error registering user: " + e.getMessage());
        }
    }

    // 4. Method for a Candidate to apply for a job
    public static void applyForJob(int candidateId, int jobId) {
        // We insert the IDs, and MySQL automatically sets the status to 'Pending'
        String sql = "INSERT INTO applications (candidate_id, job_id) VALUES (?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, candidateId);
            pstmt.setInt(2, jobId);

            pstmt.executeUpdate();
            System.out.println("Application submitted successfully! Status: Pending.");

        } catch (SQLException e) {
            System.out.println("Error applying for job: " + e.getMessage());
        }
    }

    // 5. Method for a Recruiter to view applicants for a specific job
 // UPGRADED: Now shows the candidate's resume details!
    public static void viewApplicantsForJob(int jobId) {
        String sql = "SELECT a.application_id, u.name, u.email, u.resume_details, a.status " +
                     "FROM applications a " +
                     "JOIN users u ON a.candidate_id = u.id " +
                     "WHERE a.job_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, jobId);
            var rs = pstmt.executeQuery();
            
            System.out.println("\n--- Applicants for Job ID " + jobId + " ---");
            boolean hasApplicants = false;
            
            while (rs.next()) {
                hasApplicants = true;
                System.out.println("Application ID: " + rs.getInt("application_id"));
                System.out.println("Candidate Name: " + rs.getString("name"));
                System.out.println("Contact Email:  " + rs.getString("email"));
                
                // Fetch the resume. If it's empty, say so.
                String resume = rs.getString("resume_details");
                if (resume == null || resume.isEmpty()) {
                    System.out.println("Resume Details: [No details provided by candidate]");
                } else {
                    System.out.println("Resume Details: " + resume);
                }
                
                System.out.println("Current Status: [" + rs.getString("status") + "]");
                System.out.println("-----------------------------------");
            }
            if (!hasApplicants) System.out.println("No applicants have applied for this job yet.");
            
        } catch (SQLException e) {
            System.out.println("Error viewing applicants: " + e.getMessage());
        }
    }
    // 6. Method for a Recruiter to select or reject a candidate
    public static void updateStatus(int applicationId, String newStatus) {
        // We use UPDATE to change the existing 'Pending' status
        String sql = "UPDATE applications SET status = ? WHERE application_id = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus);
            pstmt.setInt(2, applicationId);

            int rowsUpdated = pstmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Success! Application ID " + applicationId + " is now marked as: " + newStatus);
            } else {
                System.out.println("Error: Application ID not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
        }
    }

    // 7. Method for a Candidate to check their application status
    public static void checkMyStatus(int candidateId) {
        String sql = "SELECT application_id, job_id, status FROM applications WHERE candidate_id = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, candidateId);
            var rs = pstmt.executeQuery();

            System.out.println("\n--- My Applications ---");
            boolean hasApplications = false;

            while (rs.next()) {
                hasApplications = true;
                System.out.println("Application ID: " + rs.getInt("application_id"));
                System.out.println("Applied for Job ID: " + rs.getInt("job_id"));
                System.out.println("Current Status: [" + rs.getString("status") + "]");
                System.out.println("-----------------------");
            }

            if (!hasApplications) {
                System.out.println("You have not applied for any jobs yet.");
            }

        } catch (SQLException e) {
            System.out.println("Error checking status: " + e.getMessage());
        }
    }
    // 8. Method to verify email and return the User's ID
    // UPGRADED: Now requires a password to log in!
    public static int loginUser(String email, String password, String role) {
        // We added "AND password = ?" to the security check
        String sql = "SELECT id FROM users WHERE email = ? AND password = ? AND role = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            pstmt.setString(3, role);
            var rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("id"); 
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return -1; 
    }
    // 9. Method to display all available jobs to the candidate
    public static void viewAllJobs() {
        // We use a JOIN here to show the Company Name instead of just the Recruiter's ID
        String sql = "SELECT j.job_id, j.title, j.description, r.companyName " +
                     "FROM jobs j " +
                     "JOIN users r ON j.recruiter_id = r.id";
                     
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             var rs = pstmt.executeQuery()) {
            
            System.out.println("\n=== AVAILABLE JOB POSTINGS ===");
            boolean hasJobs = false;
            
            while (rs.next()) {
                hasJobs = true;
                System.out.println("Job ID: [" + rs.getInt("job_id") + "] - " + rs.getString("title"));
                System.out.println("Company: " + rs.getString("companyName"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("------------------------------");
            }
            
            if (!hasJobs) {
                System.out.println("No jobs are currently available.");
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading jobs: " + e.getMessage());
        }
    }
    // 10. Method for a Recruiter to post a new job
    public static void postJob(int recruiterId, String title, String description) {
        String sql = "INSERT INTO jobs (recruiter_id, title, description) VALUES (?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, recruiterId);
            pstmt.setString(2, title);
            pstmt.setString(3, description);
            
            pstmt.executeUpdate();
            System.out.println("Success! Job '" + title + "' has been posted to the job board.");
            
        } catch (SQLException e) {
            System.out.println("Error posting job: " + e.getMessage());
        }
    }

    // 11. Method for a Recruiter to edit THEIR OWN job
    public static void editJob(int jobId, int recruiterId, String newTitle, String newDescription) {
        // The "AND recruiter_id = ?" is a security check! 
        // It ensures they can only edit jobs they actually created.
        String sql = "UPDATE jobs SET title = ?, description = ? WHERE job_id = ? AND recruiter_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newTitle);
            pstmt.setString(2, newDescription);
            pstmt.setInt(3, jobId);
            pstmt.setInt(4, recruiterId);
            
            int rowsUpdated = pstmt.executeUpdate();
            
            if (rowsUpdated > 0) {
                System.out.println("Success! Job ID " + jobId + " has been updated.");
            } else {
                System.out.println("Error: Job not found, or you do not have permission to edit this job.");
            }
            
        } catch (SQLException e) {
            System.out.println("Error editing job: " + e.getMessage());
        }
    }
    // 12. Method for a Recruiter to view all registered Candidates
    public static void viewAllCandidates() {
        String sql = "SELECT id, name, email FROM users WHERE role = 'Candidate'";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             var rs = pstmt.executeQuery()) {
            
            System.out.println("\n=== CANDIDATE POOL (Actively Looking) ===");
            boolean hasCandidates = false;
            
            while (rs.next()) {
                hasCandidates = true;
                System.out.println("Candidate ID: [" + rs.getInt("id") + "]");
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("-----------------------------------------");
            }
            
            if (!hasCandidates) {
                System.out.println("No candidates are currently registered on the platform.");
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading candidates: " + e.getMessage());
        }
    }
// 13. Method for a Candidate to update their resume/details
    public static void updateResume(int candidateId, String resumeText) {
        String sql = "UPDATE users SET resume_details = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, resumeText);
            pstmt.setInt(2, candidateId);
            pstmt.executeUpdate();
            System.out.println("Success! Your profile/resume details have been updated.");
            
        } catch (SQLException e) {
            System.out.println("Error updating resume: " + e.getMessage());
        }
    }

}