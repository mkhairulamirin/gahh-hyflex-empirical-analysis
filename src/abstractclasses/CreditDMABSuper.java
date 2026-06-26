package abstractclasses;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import highlevel.DMAB;

public class CreditDMABSuper {
    private DMABSuper dmab;
    protected List<Double> changeInFitness = new ArrayList<>();
    protected int noOfTimesUsed = 0;
    protected double reward = 0;
    protected double avgReward = 0;
    protected double sumDeviation = 0;
    protected double maxDeviation = 0;
    protected double computedQty = 0;

    public CreditDMABSuper(DMABSuper d) {
        dmab = d;
    }

    public int getNoOfTimesUsed() {
        return this.noOfTimesUsed;
    }

    public double getAvgReward() {
        return this.avgReward;
    }

    public double getComputedQty() {
        return this.computedQty;
    }

    protected void updateCountChangeInFitness(double beforeObjFnVal, double afterObjFnVal) {
        int reward = 0;
        if (beforeObjFnVal != afterObjFnVal)
            reward++;
        addChangeInFitness(reward);
    }

    protected void updateFitnessImprovement(double beforeObjFnVal, double afterObjFnVal) {
        double fitnessDist = beforeObjFnVal - afterObjFnVal;
//        addChangeInFitness(Math.max(0, fitnessDist)); // @TODO: Review (possible error when reward after applying is 0 and causing it to be assigned to Integer.MAX_VALUE)
        double fitnessImprovement = (beforeObjFnVal - afterObjFnVal / beforeObjFnVal) * 100; // @sabar2015
        addChangeInFitness(fitnessDist);
    }

    protected void updateCountFitnessImprovement(double beforeObjFnVal, double afterObjFnVal) {
        int reward = 0;
        if (beforeObjFnVal < afterObjFnVal)
            reward++;
        addChangeInFitness(reward);
    }

    protected void updateFitnessToBestImprovement(double beforeObjFnVal, double afterObjFnVal, double bestObjFnVal) {
        double delta = beforeObjFnVal - afterObjFnVal;
        double reward = bestObjFnVal / Math.abs(bestObjFnVal - beforeObjFnVal) * delta;
        addChangeInFitness(reward);
    }

    private void addChangeInFitness(double newFitness) {
        if (changeInFitness.size() > DMAB.TIME_WINDOW) {
            changeInFitness.remove(0);
        }
        changeInFitness.add(newFitness);
    }

    protected void updateFitnessReward() {
        this.reward = getMaxFitness();
    }

    private double getMaxFitness() {
        return Collections.max(this.changeInFitness);
    }

    public void updateAvgReward() {
        double noOfTimesUsed = (double) getNoOfTimesUsed();
        this.avgReward = (noOfTimesUsed * this.avgReward + this.reward) / (noOfTimesUsed + 1);
    }

    protected void increaseNoOfTimesUsed() {
        this.noOfTimesUsed++;
    }

    protected void updateAvgDeviation() {
//        this.sumDeviation += (this.avgReward - this.reward + CreditAssignment.PH_TOLERANCE);
        this.sumDeviation += (this.reward - this.avgReward + DMAB.PH_TOLERANCE);
    }

    protected void updateMaxDeviation() {
        this.maxDeviation = Math.max(this.maxDeviation, Math.abs(this.sumDeviation));
    }

    protected void runPHTest() {
//      if (this.maxDeviation - this.avgDeviation > CreditAssignment.PH_THRESHOLD) {
        if (Math.abs(this.maxDeviation) - Math.abs(this.sumDeviation) > DMAB.PH_THRESHOLD) {
//            System.out.println("Bandit restarted ...");
            dmab.restartBandit();
        }
    }

    public void resetIndicators() {
        this.avgReward = 0;
        resetNoOfTimesUsed();
        this.sumDeviation = 0;
        this.maxDeviation = 0;
    }

    private void resetNoOfTimesUsed() {
        this.noOfTimesUsed = 0;
    }
}
