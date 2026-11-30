package portal;

import portal.exception.ValidationException;
import portal.model.Criterion;
import portal.model.Evaluator;
import portal.model.Submission;
import portal.service.PortalService;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final PortalService service = new PortalService();

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("     RESEARCH POSTER EVALUATION PORTAL");
        System.out.println("==============================================");
        try {

            portal.util.DBConnection.getConnection().close();
            System.out.println("Database connection successful.");
        } catch (SQLException ex) {
            System.out.println("Could not connect to MySQL: " + ex.getMessage());
            System.out.println("Check MySQL is running, database is created, password is correct, and Connector/J is added.");
            return;
        }

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: registerPoster(); break;
                    case 2: listPosters(); break;
                    case 3: addEvaluator(); break;
                    case 4: listEvaluators(); break;
                    case 5: assignPoster(); break;
                    case 6: evaluatePoster(); break;
                    case 7: service.printRankedResults(); break;
                    case 8: service.printEvaluatorSummary(); break;
                    case 9: service.printPendingReport(); break;
                    case 10: service.printAssignments(); break;
                    case 11: listCriteria(); break;
                    case 0:
                        running = false;
                        System.out.println("Thank you for using the portal. Goodbye!");
                        break;
                    default: System.out.println("Invalid choice. Select 0 to 11.");
                }
            } catch (ValidationException ex) {
                System.out.println("Validation: " + ex.getMessage());
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n--------------- MAIN MENU ---------------");
        System.out.println("1. Register student research poster");
        System.out.println("2. View all poster submissions");
        System.out.println("3. Add evaluator profile");
        System.out.println("4. View evaluators");
        System.out.println("5. Assign poster to evaluator");
        System.out.println("6. Record evaluation scores");
        System.out.println("7. Generate ranked poster results");
        System.out.println("8. Evaluator-wise assessment summary");
        System.out.println("9. Pending review report");
        System.out.println("10. View all assignments");
        System.out.println("11. View scoring criteria and maximum marks");
        System.out.println("0. Exit");
        System.out.println("-----------------------------------------");
    }

    private static void registerPoster() throws Exception {
        System.out.println("\n--- REGISTER RESEARCH POSTER ---");
        String title = readText("Project title: ");
        String category = readText("Category (e.g. AI, IoT, Healthcare): ");
        String author = readText("Author/student name: ");
        String email = readText("Author email: ");
        String department = readText("Department/class: ");
        String code = service.registerSubmission(title, category, author, email, department);
        System.out.println("Poster registered successfully. Submission ID: " + code);
    }

    private static void listPosters() throws SQLException {
        List<Submission> list = service.getSubmissions();
        System.out.println("\n--- POSTER SUBMISSIONS ---");
        if (list.isEmpty()) System.out.println("No submissions found.");
        for (Submission s : list) {
            System.out.printf("DB ID: %d | %s | %s | %s | Author: %s | %s | %s%n",
                    s.getId(), s.getSubmissionCode(), s.getProjectTitle(), s.getCategory(),
                    s.getAuthorName(), s.getAuthorEmail(), s.getDepartment());
        }
    }

    private static void addEvaluator() throws Exception {
        System.out.println("\n--- ADD EVALUATOR ---");
        service.addEvaluator(readText("Evaluator name: "), readText("Email: "),
                readText("Area of expertise: "));
        System.out.println("Evaluator profile added.");
    }

    private static void listEvaluators() throws SQLException {
        List<Evaluator> list = service.getEvaluators();
        System.out.println("\n--- EVALUATORS ---");
        if (list.isEmpty()) System.out.println("No evaluators found.");
        for (Evaluator e : list) {
            System.out.printf("ID: %d | %s | %s | Expertise: %s%n",
                    e.getId(), e.getName(), e.getEmail(), e.getExpertise());
        }
    }

    private static void assignPoster() throws Exception {
        System.out.println("\n--- ASSIGN POSTER ---");
        listPosters();
        listEvaluators();
        int submissionId = readInt("Enter numeric submission database ID (not RP code): ");
        int evaluatorId = readInt("Enter evaluator ID: ");
        service.assignSubmission(submissionId, evaluatorId);
        System.out.println("Assignment created.");
    }

    private static void evaluatePoster() throws Exception {
        System.out.println("\n--- RECORD EVALUATION ---");
        service.printAssignments();
        int submissionId = readInt("Submission database ID: ");
        int evaluatorId = readInt("Evaluator ID: ");
        List<Criterion> criteria = service.getCriteria();
        if (criteria.isEmpty()) {
            System.out.println("No criteria available. Run sql/schema.sql first.");
            return;
        }
        Map<Integer, Double> marks = new HashMap<>();
        for (Criterion c : criteria) {
            System.out.printf("%s (maximum %.2f, weight %.2f%%): ",
                    c.getName(), c.getMaxMarks(), c.getWeightPercent());
            marks.put(c.getId(), readDouble());
        }
        service.saveEvaluation(submissionId, evaluatorId, marks);
        System.out.println("Evaluation saved. Weighted final score calculated out of 100.");
    }

    private static void listCriteria() throws SQLException {
        System.out.println("\n--- PREDEFINED SCORING CRITERIA ---");
        for (Criterion c : service.getCriteria()) {
            System.out.printf("%s | Maximum marks: %.2f | Weight: %.2f%%%n",
                    c.getName(), c.getMaxMarks(), c.getWeightPercent());
        }
        System.out.println("The weights should total 100%. Weighted score is calculated out of 100.");
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
