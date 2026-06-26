package entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import highlevel.CreditAssignment;
import highlevel.DistanceCalculator;
import util.AppMath;
import util.Constants;

// @TODO: Safely remove, duplicate of CreditDMAB
public class Credit {
    private int llhId;
    private int noOfTimesUsed = 0; // l_{i,t}/n_i
    private List<Double> changeInFitness = new ArrayList<>();
    private List<Integer> changeInHamDist = new ArrayList<>();
    private double reward = 0; // r_t
    private double avgReward = 0; // \hat{p_i}
    private double sumDeviation = 0; // m_t
    private double maxDeviation = 0; // M_t
    private double computedQty = 0;

    public Credit(int llhId) {
        this.llhId = llhId;
    }

    public void addChangeInFitness(double newFitness) {
        if (changeInFitness.size() > CreditAssignment.TIME_WINDOW) {
            changeInFitness.remove(0);
        }
        changeInFitness.add(newFitness);
    }

    public void addChangeInHamDist(int newHamDist) {
        if (changeInHamDist.size() > CreditAssignment.TIME_WINDOW) {
            changeInHamDist.remove(0);
        }
        changeInHamDist.add(newHamDist);
    }

    public int getMaxHamDist() {
        return Collections.max(this.changeInHamDist);
    }

    public double getMaxFitness() {
        return Collections.max(this.changeInFitness);
    }

    public double getAvgHamDist() {
        return AppMath.getAverage(this.changeInHamDist);
    }

    public double getAvgFitness() {
        return AppMath.getAverage(this.changeInFitness);
    }

    public int getLlhID() {
        return this.llhId;
    }

    public int getNoOfTimesUsed() {
        return this.noOfTimesUsed;
    }

    public double getComputedQty() {
        return this.computedQty;
    }

    public void updateRewardVal(MasterPlan mssBefore, MasterPlan mssAfter) {
        CreditAssignment.increaseTimeStep();

        updateChangeInDist(mssBefore, mssAfter);

        // Update four indicators based on @dacosta2008
        updateReward();
        updateIndicators();

//        System.out.println("Reward : " + this.reward);
//        System.out.println("Avg reward : " + this.avgReward);
//        System.out.println("No. of times used : " + this.noOfTimesUsed);
//        System.out.println("Sum deviation : " + this.sumDeviation);
//        System.out.println("Max deviation : " + this.maxDeviation);

        runPHTest();
    }

    public void updateRewardValByFitness(double beforeObjFnVal, double afterObjFnVal) {
        CreditAssignment.increaseTimeStep();

//        System.out.println(beforeObjFnVal - afterObjFnVal);
        updateChangeInFitness(beforeObjFnVal, afterObjFnVal);
        updateFitnessReward();
        updateIndicators();
        
        runPHTest();
    }
    
    private void updateIndicators() {
        updateAvgReward();
        addNoOfTimesUsed();
        updateAvgDeviation();
        updateMaxDeviation();
    }

    private void runPHTest() {
//      if (this.maxDeviation - this.avgDeviation > CreditAssignment.PH_THRESHOLD) {
        if (Math.abs(this.maxDeviation) - Math.abs(this.sumDeviation) > CreditAssignment.PH_THRESHOLD) {
//            System.out.println("Bandit restarted ...");
            CreditAssignment.restartBandit();
        }
    }

    private void addNoOfTimesUsed() {
        this.noOfTimesUsed++;
    }

    private void updateChangeInDist(MasterPlan mssBefore, MasterPlan mssAfter) {
        int hammingDist = DistanceCalculator.calculateHammingDistance(mssBefore, mssAfter);
        addChangeInHamDist(hammingDist);

//        double fitnessDist = DistanceCalculator.calculateFitnessDistance(mssBefore, mssAfter);
        double fitnessDist = mssBefore.getObjectiveValue() - mssAfter.getObjectiveValue();
        addChangeInFitness(fitnessDist);
    }

    private void updateChangeInFitness(double beforeObjFnVal, double afterObjFnVal) {
//        double fitnessDist = Math.abs(afterObjFnVal - beforeObjFnVal);
        double fitnessDist = beforeObjFnVal - afterObjFnVal;
        addChangeInFitness(fitnessDist);
    }

    private void updateReward() {
        Integer searchStage = Constants.getSearchStage();
        if (searchStage == null) {
            this.reward = getMaxFitness();
            return;
        }

        switch (searchStage) {
            case Constants.EXPLORATION_STAGE:
                this.reward = getMaxHamDist();
                break;
            case Constants.EXPLOITATION_STAGE:
                this.reward = getMaxFitness();
                break;
            default:
        }
    }

    private void updateFitnessReward() {
        this.reward = getMaxFitness();
    }

    private void updateAvgReward() {
        this.avgReward = (this.noOfTimesUsed * this.avgReward + this.reward) / (this.noOfTimesUsed + 1);
    }

    private void updateAvgDeviation() {
//        this.sumDeviation += (this.avgReward - this.reward + CreditAssignment.PH_TOLERANCE);
        this.sumDeviation += (this.reward - this.avgReward + CreditAssignment.PH_TOLERANCE);
    }

    private void updateMaxDeviation() {
        this.maxDeviation = Math.max(this.maxDeviation, Math.abs(this.sumDeviation));
    }

    public void resetIndicators() {
        this.avgReward = 0;
        this.noOfTimesUsed = 0;
        this.sumDeviation = 0;
        this.maxDeviation = 0;
    }

    public void updateComputedQty() {
        double exploitationTerm = this.avgReward;
        double explorationTerm = 0;

        if (this.noOfTimesUsed < 1)
            explorationTerm = Double.MAX_VALUE;
        else
            explorationTerm = (double) CreditAssignment.SCALING_FACTOR
                    * Math.sqrt(
                            (2 * Math.log10((double) CreditAssignment.getTotalNoOfTimesUsed())) / this.noOfTimesUsed);

        this.computedQty = exploitationTerm + explorationTerm;
    }
}
