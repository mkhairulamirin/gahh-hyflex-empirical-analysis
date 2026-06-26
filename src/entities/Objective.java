package entities;

public class Objective {
	private static final int DEFAULT_WEIGHT = 1;
	
	public String description;
	public double value;
	public boolean isIncluded;
	public int weight;

	public Objective(String description, double value) {
		this.description = description;
		this.value = value;
		this.isIncluded = false;
		this.weight = DEFAULT_WEIGHT;
	}
	
    public Objective(String description, double value, boolean isIncluded) {
        this.description = description;
        this.value = value;
        this.isIncluded = isIncluded;
        this.weight = DEFAULT_WEIGHT;
    }
	
	public void setIncluded(boolean isIncluded) {
		this.isIncluded = isIncluded;
	}
	
	public void setWeight(int weight) {
		this.weight = weight;
	}
}
