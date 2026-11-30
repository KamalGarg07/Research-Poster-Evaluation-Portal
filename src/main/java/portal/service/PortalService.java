package portal.service;

import portal.exception.ValidationException;
import portal.model.Criterion;
import portal.model.Evaluator;
import portal.model.Submission;
import portal.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class PortalService {

    public String registerSubmission(String title, String category, String author,
                                     String email, String department) throws Exception {
        requireText(title, "Project title");
        requireText(category, "Category");
        requireText(author, "Author name");
        requireText(email, "Author email");
        requireText(department, "Department");

        String sql = "INSERT INTO submissions (submission_code, project_title, category, author_name, author_email, department) VALUES (?, ?, ?, ?, ?, ?)";
        String temporaryCode = "T" + UUID.randomUUID().toString().replace("-", "").substring(0, 19);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, temporaryCode);
            ps.setString(2, title);
            ps.setString(3, category);
            ps.setString(4, author);
            ps.setString(5, email);
            ps.setString(6, department);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    String code = String.format("RP-%04d", id);
                    try (PreparedStatement update = con.prepareStatement(
                            "UPDATE submissions SET submission_code=? WHERE id=?")) {
                        update.setString(1, code);
                        update.setInt(2, id);
                        update.executeUpdate();
                    }
                    return code;
                }
            }
        }
        throw new SQLException("Submission was saved, but its ID could not be read.");
    }

    public void addEvaluator(String name, String email, String expertise) throws Exception {
        requireText(name, "Evaluator name");
        requireText(email, "Evaluator email");
        requireText(expertise, "Expertise");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO evaluators(name, email, expertise) VALUES (?, ?, ?)")) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, expertise);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new ValidationException("An evaluator with that email already exists.");
            }
            throw ex;
        }
    }

    public List<Submission> getSubmissions() throws SQLException {
        List<Submission> list = new ArrayList<>();
        String sql = "SELECT * FROM submissions ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Submission(rs.getInt("id"), rs.getString("submission_code"),
                        rs.getString("project_title"), rs.getString("category"),
                        rs.getString("author_name"), rs.getString("author_email"),
                        rs.getString("department")));
            }
        }
        return list;
    }

    public List<Evaluator> getEvaluators() throws SQLException {
        List<Evaluator> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM evaluators ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Evaluator(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("expertise")));
            }
        }
        return list;
    }

    public List<Criterion> getCriteria() throws SQLException {
        List<Criterion> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM criteria ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Criterion(rs.getInt("id"), rs.getString("criterion_name"),
                        rs.getDouble("max_marks"), rs.getDouble("weight_percent")));
            }
        }
        return list;
    }

    public void assignSubmission(int submissionId, int evaluatorId) throws Exception {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO assignments(submission_id, evaluator_id) VALUES (?, ?)")) {
            ps.setInt(1, submissionId);
            ps.setInt(2, evaluatorId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new ValidationException("This submission is already assigned to this evaluator. Duplicate assignment blocked.");
            }
            if (ex.getErrorCode() == 1452) {
                throw new ValidationException("Submission ID or evaluator ID does not exist. Check the IDs and try again.");
            }
            throw ex;
        }
    }

    public void saveEvaluation(int submissionId, int evaluatorId, Map<Integer, Double> marks) throws Exception {
        List<Criterion> criteria = getCriteria();
        if (criteria.isEmpty()) throw new ValidationException("No scoring criteria found. Run sql/schema.sql first.");

        Map<Integer, Criterion> criterionMap = new HashMap<>();
        double weightTotal = 0;
        for (Criterion c : criteria) {
            criterionMap.put(c.getId(), c);
            weightTotal += c.getWeightPercent();
        }
        if (Math.abs(weightTotal - 100.0) > 0.01) {
            throw new ValidationException("The scoring criteria weights must add up to 100%. Current total: " + weightTotal);
        }
        if (marks.size() != criteria.size()) {
            throw new ValidationException("Enter a score for every criterion.");
        }

        double finalScore = 0;
        for (Criterion c : criteria) {
            Double mark = marks.get(c.getId());
            if (mark == null || Double.isNaN(mark) || Double.isInfinite(mark)
                    || mark < 0 || mark > c.getMaxMarks()) {
                throw new ValidationException("Invalid score for " + c.getName() + ". Allowed: 0 to " + c.getMaxMarks());
            }
            finalScore += (mark / c.getMaxMarks()) * c.getWeightPercent();
        }

        String check = "SELECT id FROM assignments WHERE submission_id=? AND evaluator_id=?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int assignmentId;
                try (PreparedStatement ps = con.prepareStatement(check)) {
                    ps.setInt(1, submissionId);
                    ps.setInt(2, evaluatorId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new ValidationException("No assignment exists for this submission/evaluator pair.");
                        assignmentId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO evaluations(assignment_id, final_score) VALUES (?, ?)")) {
                    ps.setInt(1, assignmentId);
                    ps.setDouble(2, finalScore);
                    ps.executeUpdate();
                }

                String insertScore = "INSERT INTO evaluation_scores(assignment_id, criterion_id, marks_awarded) VALUES (?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(insertScore)) {
                    for (Criterion c : criteria) {
                        ps.setInt(1, assignmentId);
                        ps.setInt(2, c.getId());
                        ps.setDouble(3, marks.get(c.getId()));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new ValidationException("This assignment has already been evaluated.");
            }
            throw ex;
        }
    }

    public void printRankedResults() throws SQLException {
        String sql = "SELECT s.submission_code, s.project_title, s.author_name, " +
                "ROUND(AVG(e.final_score),2) AS average_score, COUNT(e.id) AS evaluations " +
                "FROM submissions s JOIN assignments a ON s.id=a.submission_id " +
                "JOIN evaluations e ON a.id=e.assignment_id GROUP BY s.id, s.submission_code, s.project_title, s.author_name";
        Map<String, Double> scoreMap = new HashMap<>();
        Map<String, String> titleMap = new HashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String code = rs.getString("submission_code");
                scoreMap.put(code, rs.getDouble("average_score"));
                titleMap.put(code, rs.getString("project_title") + " | " + rs.getString("author_name")
                        + " | Evaluations: " + rs.getInt("evaluations"));
            }
        }
        List<Map.Entry<String, Double>> ranked = scoreMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toList());

        System.out.println("\n--- RANKED POSTER RESULTS (average weighted score / 100) ---");
        if (ranked.isEmpty()) { System.out.println("No completed evaluations yet."); return; }
        int rank = 1;
        for (Map.Entry<String, Double> entry : ranked) {
            System.out.printf("%d. %s | %s | Score: %.2f/100%n",
                    rank++, entry.getKey(), titleMap.get(entry.getKey()), entry.getValue());
        }
    }

    public void printEvaluatorSummary() throws SQLException {
        String sql = "SELECT ev.id, ev.name, COUNT(e.id) AS completed, " +
                "ROUND(AVG(e.final_score),2) AS avg_score " +
                "FROM evaluators ev LEFT JOIN assignments a ON ev.id=a.evaluator_id " +
                "LEFT JOIN evaluations e ON a.id=e.assignment_id GROUP BY ev.id, ev.name ORDER BY ev.name";
        System.out.println("\n--- EVALUATOR-WISE ASSESSMENT SUMMARY ---");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Object avg = rs.getObject("avg_score");
                System.out.printf("ID: %d | %s | Completed: %d | Average score: %s%n",
                        rs.getInt("id"), rs.getString("name"), rs.getInt("completed"),
                        avg == null ? "N/A" : avg.toString());
            }
        }
    }

    public void printPendingReport() throws SQLException {
        String sql = "SELECT s.submission_code, s.project_title, ev.name, a.assigned_at " +
                "FROM assignments a JOIN submissions s ON a.submission_id=s.id " +
                "JOIN evaluators ev ON a.evaluator_id=ev.id " +
                "LEFT JOIN evaluations e ON a.id=e.assignment_id WHERE e.id IS NULL ORDER BY a.assigned_at";
        System.out.println("\n--- PENDING REVIEW REPORT ---");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%s | %s | Assigned to: %s | Since: %s%n",
                        rs.getString("submission_code"), rs.getString("project_title"),
                        rs.getString("name"), rs.getTimestamp("assigned_at"));
            }
            if (!found) System.out.println("No pending assigned reviews.");
        }
    }

    public void printAssignments() throws SQLException {
        String sql = "SELECT a.id, s.id AS submission_db_id, s.submission_code, s.project_title, " +
                "ev.id AS evaluator_db_id, ev.name, IF(e.id IS NULL, 'PENDING', 'COMPLETED') AS status " +
                "FROM assignments a JOIN submissions s ON a.submission_id=s.id " +
                "JOIN evaluators ev ON a.evaluator_id=ev.id LEFT JOIN evaluations e ON a.id=e.assignment_id ORDER BY a.id";
        System.out.println("\n--- ASSIGNMENTS ---");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("Assignment %d | Submission DB ID: %d (%s) | %s | Evaluator ID: %d (%s) | %s%n",
                        rs.getInt("id"), rs.getInt("submission_db_id"), rs.getString("submission_code"),
                        rs.getString("project_title"), rs.getInt("evaluator_db_id"),
                        rs.getString("name"), rs.getString("status"));
            }
        }
    }

    private void requireText(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " cannot be empty.");
        }
    }
}
