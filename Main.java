import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("  Welcome to the Online Recruitment System  ");
        System.out.println("=========================================");

        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register a New User");
            System.out.println("2. Log in as Candidate");
            System.out.println("3. Log in as Recruiter");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            // FIX: We read everything as a String first to prevent crashes
            String input = scanner.nextLine();

            try {
                // We convert the String to an Integer safely
                int choice = Integer.parseInt(input);
                switch (choice) {
                    case 1:
                        registerFlow(scanner);
                        break;
                    case 2:
                        candidateMenu(scanner);
                        break;
                    case 3:
                        recruiterMenu(scanner);
                        break;
                    case 4:
                        System.out.println("Exiting system. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please pick 1-4.");
                }
            } catch (NumberFormatException e) {
                // If they type letters by accident, it comes here instead of crashing!
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        scanner.close();
    }

    // --- CANDIDATE MENU ---
    // --- CANDIDATE MENU ---
    // --- CANDIDATE MENU ---
    private static void candidateMenu(Scanner scanner) {
        System.out.print("\nEnter your Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your Password: ");
        String password = scanner.nextLine();

        // Pass both email and password to the database
        int candidateId = DBConnection.loginUser(email, password, "Candidate");

        if (candidateId == -1) {
            System.out.println("Error: Invalid email or password, or you are not a Candidate.");
            return;
        }

        boolean inDashboard = true;
        while (inDashboard) {
            System.out.println("\n--- Candidate Dashboard ---");
            System.out.println("1. Apply for a Job");
            System.out.println("2. Check Application Status");
            System.out.println("3. Update Profile / Add Resume Link");
            System.out.println("4. Go Back to Main Menu");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                if (choice == 1) {
                    DBConnection.viewAllJobs();
                    System.out.print("\nEnter the Job ID you want to apply for (or type 0 to cancel): ");
                    int jobId = Integer.parseInt(scanner.nextLine());
                    if (jobId != 0)
                        DBConnection.applyForJob(candidateId, jobId);

                } else if (choice == 2) {
                    DBConnection.checkMyStatus(candidateId);

                } else if (choice == 3) {
                    System.out.println(
                            "Enter a summary of your skills, OR paste a Google Drive/LinkedIn link to your resume:");
                    String resumeText = scanner.nextLine();
                    DBConnection.updateResume(candidateId, resumeText);

                } else if (choice == 4) {
                    inDashboard = false;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // --- RECRUITER MENU ---
    // --- RECRUITER MENU ---
    // --- RECRUITER MENU ---
    private static void recruiterMenu(Scanner scanner) {
        System.out.print("\nEnter your Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your Password: ");
        String password = scanner.nextLine();

        int recruiterId = DBConnection.loginUser(email, password, "Recruiter");

        if (recruiterId == -1) {
            System.out.println("Error: Invalid email or password, or you are not a Recruiter.");
            return;
        }

        boolean inDashboard = true;
        while (inDashboard) {
            System.out.println("\n--- Recruiter Dashboard ---");
            System.out.println("1. Post a New Job");
            System.out.println("2. Edit an Existing Job");
            System.out.println("3. Browse Candidate Pool (View All Candidates)");
            System.out.println("4. View Applicants for a Specific Job");
            System.out.println("5. Update an Applicant's Status");
            System.out.println("6. Go Back to Main Menu");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                if (choice == 1) {
                    System.out.print("Enter Job Title (e.g., Software Engineer): ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Job Description: ");
                    String description = scanner.nextLine();
                    DBConnection.postJob(recruiterId, title, description);

                } else if (choice == 2) {
                    DBConnection.viewAllJobs();
                    System.out.print("\nEnter the Job ID you want to edit (or 0 to cancel): ");
                    int jobId = Integer.parseInt(scanner.nextLine());

                    if (jobId != 0) {
                        System.out.print("Enter NEW Job Title: ");
                        String newTitle = scanner.nextLine();
                        System.out.print("Enter NEW Job Description: ");
                        String newDesc = scanner.nextLine();
                        DBConnection.editJob(jobId, recruiterId, newTitle, newDesc);
                    }

                } else if (choice == 3) {
                    // NEW: Shows all candidates!
                    DBConnection.viewAllCandidates();

                } else if (choice == 4) {
                    System.out.print("Enter the Job ID you want to view: ");
                    int jobId = Integer.parseInt(scanner.nextLine());
                    DBConnection.viewApplicantsForJob(jobId);

                } else if (choice == 5) {
                    System.out.print("Enter the Application ID: ");
                    int appId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Type new status (e.g., Selected, Rejected): ");
                    String newStatus = scanner.nextLine();
                    DBConnection.updateStatus(appId, newStatus);

                } else if (choice == 6) {
                    inDashboard = false;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // --- REGISTRATION ---
    private static void registerFlow(Scanner scanner) {
        System.out.println("\n--- Registration ---");
        System.out.println("Are you a (1) Candidate or (2) Recruiter?");
        System.out.println("Press (3) to Go Back");
        System.out.print("Choice: ");

        try {
            int roleChoice = Integer.parseInt(scanner.nextLine());

            if (roleChoice == 3)
                return; // Go back instantly

            if (roleChoice != 1 && roleChoice != 2) {
                System.out.println("Invalid role selected.");
                return;
            }

            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Email (This will be your login): ");
            String email = scanner.nextLine();
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            if (roleChoice == 1) {
                Candidate newCandidate = new Candidate(0, name, email, password);
                DBConnection.registerUser(newCandidate);
            } else if (roleChoice == 2) {
                System.out.print("Enter Company Name: ");
                String companyName = scanner.nextLine();
                Recruiter newRecruiter = new Recruiter(0, name, email, password, companyName);
                DBConnection.registerUser(newRecruiter);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Registration cancelled.");
        }
    }
}