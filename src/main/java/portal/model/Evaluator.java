package portal.model;

public class Evaluator {
    private final int id;
    private final String name;
    private final String email;
    private final String expertise;

    public Evaluator(int id, String name, String email, String expertise) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.expertise = expertise;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getExpertise() { return expertise; }
}
