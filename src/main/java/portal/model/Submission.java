package portal.model;

public class Submission {
    private final int id;
    private final String submissionCode;
    private final String projectTitle;
    private final String category;
    private final String authorName;
    private final String authorEmail;
    private final String department;

    public Submission(int id, String submissionCode, String projectTitle, String category,
                      String authorName, String authorEmail, String department) {
        this.id = id;
        this.submissionCode = submissionCode;
        this.projectTitle = projectTitle;
        this.category = category;
        this.authorName = authorName;
        this.authorEmail = authorEmail;
        this.department = department;
    }

    public int getId() { return id; }
    public String getSubmissionCode() { return submissionCode; }
    public String getProjectTitle() { return projectTitle; }
    public String getCategory() { return category; }
    public String getAuthorName() { return authorName; }
    public String getAuthorEmail() { return authorEmail; }
    public String getDepartment() { return department; }
}
