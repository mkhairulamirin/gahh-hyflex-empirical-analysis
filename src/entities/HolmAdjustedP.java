package entities;

public class HolmAdjustedP {
    private int idxOpA;
    private int idxOpB;
    private double pVal;
    
    public HolmAdjustedP(int idxOpA, int idxOpB, double pVal) {
        this.idxOpA = idxOpA;
        this.idxOpB = idxOpB;
        this.pVal = pVal;
    }
    
    public int getIdxOpA() {
        return this.idxOpA;
    }
    
    public int getIdxOpB() {
        return this.idxOpB;
    }
    
    public double getAdjustedP() {
        return this.pVal;
    }
}
