package entities;

import java.util.ArrayList;
import java.util.List;

public class DistanceMetric {
    private int llhId;
    private List<Integer> hammingDistances = new ArrayList<>();
    private List<Integer> leeDistances = new ArrayList<>();
    private List<Double> fitnessDistances = new ArrayList<>();

    public DistanceMetric(int llhId) {
        this.llhId = llhId;
    }

    public void addHammingDistance(int dist) {
        this.hammingDistances.add(dist);
    }

    public void addLeeDistance(int dist) {
        this.leeDistances.add(dist);
    }

    public void addFitnessDistance(double dist) {
        this.fitnessDistances.add(dist);
    }
    
    public int getLlhId() {
        return this.llhId;
    }
    
    public int getNoOfSamples() {
        if (!this.hammingDistances.isEmpty())
            return this.hammingDistances.size();
        if (!this.leeDistances.isEmpty())
            return this.leeDistances.size();
        if (!this.fitnessDistances.isEmpty())
            return this.fitnessDistances.size();
        return 0;
    }
    
    public List<Integer> getHammingDistanceList() {
        return this.hammingDistances;
    }
    
    public List<Integer> getLeeDistanceList() {
        return this.leeDistances;
    }
    
    public List<Double> getFitnessDistanceList() {
        return this.fitnessDistances;
    }

    public double getAvgHammingDistance() {
        int size = this.hammingDistances.size();

        int totalDist = 0;
        for (Integer dist : this.hammingDistances) {
            totalDist += dist;
        }
        
        return totalDist / size;
    }

    public double getAvgLeeDistance() {
        int size = this.leeDistances.size();

        int totalDist = 0;
        for (Integer dist : this.leeDistances) {
            totalDist += dist;
        }
        
        return totalDist / size;
    }

    public double getAvgFitnessDistance() {
        int size = this.fitnessDistances.size();

        double totalDist = 0;
        for (Double dist : this.fitnessDistances) {
            totalDist += dist;
        }
        
        return totalDist / (double) size;
    }
}
