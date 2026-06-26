package entities;

import util.Constants;

public class ControlTestResult {
    private double pFriedman;
    private double pAlignedFriedman;
    private double pQuade;
    private double[] rankFriedman;
    private double[] rankAlignedFriedman;
    private double[] rankQuade;

    public void setFriedmanP(double p) {
        this.pFriedman = p;
    }

    public void setAlignedFriedmanP(double p) {
        this.pAlignedFriedman = p;
    }

    public void setQuadeP(double p) {
        this.pQuade = p;
    }

    public void setFriedmanRankArr(double[] rankArr) {
        this.rankFriedman = rankArr;
    }

    public void setAlignedFriedmanRankArr(double[] rankArr) {
        this.rankAlignedFriedman = rankArr;
    }

    public void setQuadeRankArr(double[] rankArr) {
        this.rankQuade = rankArr;
    }
    
    public double[] getFriedmanRankArr() {
        return this.rankFriedman;
    }
    
    public double[] getAlignedFriedmanRankArr() {
        return this.rankAlignedFriedman;
    }
    
    public double[] getQuadeRankArr() {
        return this.rankQuade;
    }
    
    public double getFriedmanRank(int idx) {
        return this.rankFriedman[idx];
    }
    
    public double getAlignedFriedmanRank(int idx) {
        return this.rankAlignedFriedman[idx];
    }
    
    public double getQuadeRank(int idx) {
        return this.rankQuade[idx];
    }

    public boolean hasSignificantDifference() {
        return this.pFriedman < Constants.CONFIDENCE_LEVEL || this.pAlignedFriedman < Constants.CONFIDENCE_LEVEL
                || this.pQuade < Constants.CONFIDENCE_LEVEL;
    }
}
