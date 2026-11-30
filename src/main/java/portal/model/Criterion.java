package portal.model;

public class Criterion {
    private final int id;
    private final String name;
    private final double maxMarks;
    private final double weightPercent;

    public Criterion(int id, String name, double maxMarks, double weightPercent) {
        this.id = id;
        this.name = name;
        this.maxMarks = maxMarks;
        this.weightPercent = weightPercent;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getMaxMarks() { return maxMarks; }
    public double getWeightPercent() { return weightPercent; }
}
