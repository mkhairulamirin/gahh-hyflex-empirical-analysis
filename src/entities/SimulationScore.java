package entities;

public class SimulationScore {
	public SurgeryGroup sg;
	public int throughput;
	public int totalWT;
	public double avgWT;
	
	public SimulationScore(SurgeryGroup sg) {
		this.sg = sg;
		this.throughput = 0;
		this.totalWT = 0;
		this.avgWT = 0;
	}
	
	public void updateInfo(int wt) {
		this.totalWT += wt;
		this.throughput++;
		this.avgWT = (double) this.totalWT / (double) this.throughput;
	}
}
