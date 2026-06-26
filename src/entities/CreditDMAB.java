package entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import AbstractClasses.ProblemDomain;
import highlevel.DMAB;
import highlevel.DistanceCalculator;
import highlevel.Learning;
import lowlevel.LowLevelHeuristics;
import main.GAHHGMXV4;
import util.Constants;

public class CreditDMAB {
    private DMAB dmab;
    private int actionLLH;
    private List<Double> changeInFitness = new ArrayList<>();
    private List<Integer> changeInHamDist = new ArrayList<>();
    private int neutralNoOfTimesUsed = 0; // l_{i,t}/n_i
    private int explorationNoOfTimesUsed = 0;
    private int exploitationNoOfTimesUsed = 0;
    private double reward = 0; // r_t
    private double avgReward = 0; // \hat{p_i}
    private double sumDeviation = 0; // m_t
    private double maxDeviation = 0; // M_t
    private double computedQty = 0;

    public CreditDMAB(DMAB d, int actionLLH) {
        dmab = d;
        this.actionLLH = actionLLH;
    }

    public int getActionLLH() {
        return this.actionLLH;
    }

    public int getNeutralNoOfTimesUsed() {
        return this.neutralNoOfTimesUsed;
    }

    public int getExplorationNoOfTimesUsed() {
        return this.explorationNoOfTimesUsed;
    }

    public int getExploitationNoOfTimesUsed() {
        return this.exploitationNoOfTimesUsed;
    }

    public double getAvgReward() {
        return this.avgReward;
    }

    public double getComputedQty() {
        return this.computedQty;
    }

    public int getMaxHamDist() {
        return Collections.max(this.changeInHamDist);
    }

    public double getMaxFitness() {
        if (this.changeInFitness.isEmpty())
            return 0;
        return Collections.max(this.changeInFitness);
    }

    public void addChangeInFitness(double newFitness) {
        if (changeInFitness.size() > DMAB.TIME_WINDOW) {
            changeInFitness.remove(0);
        }
        changeInFitness.add(Learning.applyUpdScheme(newFitness));
    }

    public void addChangeInHamDist(int newHamDist) {
        if (changeInHamDist.size() > DMAB.TIME_WINDOW) {
            changeInHamDist.remove(0);
        }
        changeInHamDist.add(newHamDist);
    }

    public void updateRewardVal(MasterPlan mssBefore, MasterPlan mssAfter) {
        dmab.increaseUsageFrequency(this.actionLLH);

        // Exploration LLHs use Hamming reward, exploitation LLHs use fitness reward
        if (LowLevelHeuristics.isExplorationLLH(this.actionLLH)) {
            updateChangeInHamDist(mssBefore, mssAfter);
            updateHamDistReward();
        } else {
            updateChangeInFitness(mssBefore.getObjectiveValue(), mssAfter.getObjectiveValue());
            updateFitnessReward();
        }

        // TODO: ILSHH - Safely remove
//        Integer searchStage = Constants.getSearchStage();
//        if (searchStage == null) {
//            updateChangeInFitness(mssBefore.getObjectiveValue(), mssAfter.getObjectiveValue());
//            updateFitnessReward();
//        } else {
//            switch (searchStage) {
//                case Constants.EXPLORATION_STAGE:
//                    updateChangeInHamDist(mssBefore, mssAfter);
//                    updateHamDistReward();
//                    break;
//                case Constants.EXPLOITATION_STAGE:
//                    updateChangeInFitness(mssBefore.getObjectiveValue(), mssAfter.getObjectiveValue());
//                    updateFitnessReward();
//                    break;
//                default:
//            }
//        }

        updateAvgReward();
        increaseNoOfTimesUsed();
        updateAvgDeviation();
        updateMaxDeviation();

        runPHTest();
    }

    public void updateRewardVal(double objFnValBefore, double objFnValAfter, double bestFnValAfter) {
        updateRewardVal(objFnValBefore, objFnValAfter, bestFnValAfter, Constants.EI_REW);
    }

    public void updateRewardVal(double objFnValBefore, double objFnValAfter, double bestFnValAfter, int eiReward) {
        dmab.increaseUsageFrequency(this.actionLLH);

        if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExplorationLLH(this.actionLLH)) {
            // TODO: Consider Hamming distance for exploration LLHs once can be calculated
            // for HF
            switch (Constants.EX_REW) {
                case Constants.FITNESS_CHANGE_EX_REW:
                    updateCountChangeInFitness(objFnValBefore, objFnValAfter);
                    break;
                case Constants.IMP_COUNT_EX_REW:
                    updateCountFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
                case Constants.DELTA_EX_REW:
                    updateChangeInFitness(objFnValBefore, objFnValAfter);
                    break;
                case Constants.FOUND_BEST_EX_REW:
                    updateFoundBest(objFnValAfter, bestFnValAfter);
                    break;
                default:
                    updateCountChangeInFitness(objFnValBefore, objFnValAfter);

            }
            updateFitnessReward();
        } else {
            switch (eiReward) {
                case Constants.DELTA_EI_REW:
                    updateChangeInFitness(objFnValBefore, objFnValAfter);
                    break;
                case Constants.IMP_COUNT_EI_REW:
                    updateCountFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
                case Constants.DELTA_TO_BEST_EI_REW:
                    updateFitnessToBestImprovement(objFnValBefore, objFnValAfter, GAHHGMXV4.bestObjFnVal);
                    break;
                case Constants.FOUND_BEST_EI_REW:
                    updateFoundBest(objFnValAfter, bestFnValAfter);
                    break;
                default:
                    updateChangeInFitness(objFnValBefore, objFnValAfter);
                    break;
            }
            updateFitnessReward();
        }

        updateAvgReward();
        increaseNoOfTimesUsed();
        updateAvgDeviation();
        updateMaxDeviation();

        runPHTest();
    }

    // TODO: WIP
    public void updateHyFlexRewardVal(ProblemDomain problem, int posBefore, int posAfter, double objFnValBefore,
            double objFnValAfter) {
        dmab.increaseUsageFrequency(this.actionLLH);

        if (LowLevelHeuristics.isExplorationLLH(this.actionLLH)) {
            // TODO: Consider Hamming distance for exploration LLHs once can be calculated
            // for HF
            System.out.println(problem.getFunctionValue(posBefore));
            System.out.println(problem.getFunctionValue(posAfter));
//            updateChangeInHyFlexHamDist(problem, posBefore, posAfter);
//            updateHamDistReward();
//            updateAbsoluteChangeInFitness(objFnValBefore, objFnValAfter);
//            updateFitnessReward();
            updateCountChangeInFitness(objFnValBefore, objFnValAfter);
            updateFitnessReward();
//            updateChangeInFitness(objFnValBefore, objFnValAfter);
//            updateFitnessReward();
        } else {
            updateChangeInFitness(objFnValBefore, objFnValAfter);
            updateFitnessReward();
        }

        updateAvgReward();
        increaseNoOfTimesUsed();
        updateAvgDeviation();
        updateMaxDeviation();

        runPHTest();
    }

    private void updateChangeInHamDist(MasterPlan mssBefore, MasterPlan mssAfter) {
        int hammingDist = DistanceCalculator.calculateHammingDistance(mssBefore, mssAfter);
        addChangeInHamDist(hammingDist);
    }

    private void updateChangeInHyFlexHamDist(ProblemDomain problem, int posBefore, int posAfter) {
        int hammingDist = DistanceCalculator.calculateHyflexHammingDistance(problem, posBefore, posAfter);
        addChangeInHamDist(hammingDist);
    }

    private void updateChangeInFitness(double beforeObjFnVal, double afterObjFnVal) {
        double fitnessDist = beforeObjFnVal - afterObjFnVal;
//        addChangeInFitness(Math.max(0, fitnessDist)); // @TODO: Review (possible error when reward after applying is 0 and causing it to be assigned to Integer.MAX_VALUE)
        double fitnessImprovement = (beforeObjFnVal - afterObjFnVal / beforeObjFnVal) * 100; // @sabar2015
        addChangeInFitness(fitnessDist);
    }

    private void updateAbsoluteChangeInFitness(double beforeObjFnVal, double afterObjFnVal) {
        double fitnessDist = Math.abs(beforeObjFnVal - afterObjFnVal);
        addChangeInFitness(fitnessDist);
    }

    private void updateCountChangeInFitness(double beforeObjFnVal, double afterObjFnVal) {
        int reward = 0;
        if (beforeObjFnVal != afterObjFnVal)
            reward++;
        addChangeInFitness(reward);
    }

    private void updateCountFitnessImprovement(double beforeObjFnVal, double afterObjFnVal) {
        int reward = 0;
        if (beforeObjFnVal < afterObjFnVal)
            reward++;
        addChangeInFitness(reward);
    }

    // TODO: WIP
    private void updateFitnessToBestImprovement(double beforeObjFnVal, double afterObjFnVal, double bestObjFnVal) {
        double delta = beforeObjFnVal - afterObjFnVal;
        double deltaToBest = bestObjFnVal - afterObjFnVal;
        double distFromBest = Math.abs(beforeObjFnVal - bestObjFnVal);
        double ratioOfBeforeToBest = beforeObjFnVal / bestObjFnVal;
        double reward;
        reward = bestObjFnVal / Math.abs(bestObjFnVal - beforeObjFnVal) * delta;
        addChangeInFitness(reward);
    }
    
    private void updateFoundBest(double afterObjFnVal, double bestObjFnVal) {
        addChangeInFitness(afterObjFnVal < bestObjFnVal ? 1 : 0);
    }

    private void updateHamDistReward() {
        this.reward = getMaxHamDist();
    }

    private void updateFitnessReward() {
        this.reward = getMaxFitness();
    }

    private void updateAvgReward() {
        double noOfTimesUsed = (double) getNoOfTimesUsed();
        this.avgReward = (noOfTimesUsed * this.avgReward + this.reward) / (noOfTimesUsed + 1);

    }

    private void updateAvgDeviation() {
//        this.sumDeviation += (this.avgReward - this.reward + CreditAssignment.PH_TOLERANCE);
        this.sumDeviation += (this.reward - this.avgReward + DMAB.PH_TOLERANCE);
    }

    private void updateMaxDeviation() {
        this.maxDeviation = Math.max(this.maxDeviation, Math.abs(this.sumDeviation));
    }

    private void runPHTest() {
//      if (this.maxDeviation - this.avgDeviation > CreditAssignment.PH_THRESHOLD) {
        if (Math.abs(this.maxDeviation) - Math.abs(this.sumDeviation) > DMAB.PH_THRESHOLD) {
//            System.out.println("Bandit restarted ...");
            dmab.restartBandit();
        }
    }

    public void updateComputedQty() {
        double exploitationTerm = this.avgReward;
        double explorationTerm = 0;

        if (getNoOfTimesUsed() < 1)
            explorationTerm = Double.MAX_VALUE;
        else {
            double scalingFactor = (double) (LowLevelHeuristics.isExplorationLLH(this.actionLLH)
                    ? DMAB.EX_SCALING_FACTOR
                    : LowLevelHeuristics.isExploitationLLH(this.actionLLH) ? DMAB.EI_SCALING_FACTOR
                            : DMAB.SCALING_FACTOR);
            explorationTerm = scalingFactor * Math
                    .sqrt((2 * Math.log10((double) dmab.getTotalNoOfTimesUsed(this.actionLLH))) / (double) getNoOfTimesUsed());
        }

        this.computedQty = exploitationTerm + explorationTerm;
    }

    public void resetIndicators() {
        this.avgReward = 0;
        resetNoOfTimesUsed();
        this.sumDeviation = 0;
        this.maxDeviation = 0;
    }

    public int getNoOfTimesUsed() {
        if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExplorationLLH(this.actionLLH)) {
            return this.explorationNoOfTimesUsed;
        } else if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExploitationLLH(this.actionLLH)) {
            return this.exploitationNoOfTimesUsed;
        } else {
            return this.neutralNoOfTimesUsed;
        }

        // TODO: ILSHH - Safely remove
//        Integer searchStage = Constants.getSearchStage();
//        if (searchStage == null) {
//            return this.neutralNoOfTimesUsed;
//        }
//
//        switch (searchStage) {
//            case Constants.EXPLORATION_STAGE:
//                return this.explorationNoOfTimesUsed;
//            case Constants.EXPLOITATION_STAGE:
//                return this.exploitationNoOfTimesUsed;
//            default:
//                return this.neutralNoOfTimesUsed;
//        }
    }

    private void increaseDmabUsageFrequency() {
        Integer searchStage = Constants.getSearchStage();
        if (searchStage == null) {
            dmab.increaseNeutralUsageFrequency();
            return;
        }

        switch (searchStage) {
            case Constants.EXPLORATION_STAGE:
                dmab.increaseExplorationUsageFrequency();
                break;
            case Constants.EXPLOITATION_STAGE:
                dmab.increaseExploitationUsageFrequency();
                break;
            default:
                dmab.increaseNeutralUsageFrequency();
                break;
        }
    }

    private void increaseNoOfTimesUsed() {
        if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExplorationLLH(this.actionLLH)) {
            this.explorationNoOfTimesUsed++;
        } else if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExploitationLLH(this.actionLLH)) {
            this.exploitationNoOfTimesUsed++;
        } else {
            this.neutralNoOfTimesUsed++;
        }

        // TODO: ILSHH - Safely remove
//        Integer searchStage = Constants.getSearchStage();
//        if (searchStage == null) {
//            this.neutralNoOfTimesUsed++;
//            return;
//        }
//
//        switch (searchStage) {
//            case Constants.EXPLORATION_STAGE:
//                this.explorationNoOfTimesUsed++;
//                break;
//            case Constants.EXPLOITATION_STAGE:
//                this.exploitationNoOfTimesUsed++;
//                break;
//            default:
//                this.neutralNoOfTimesUsed++;
//                break;
//        }
    }

    private void resetNoOfTimesUsed() {
        if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExplorationLLH(this.actionLLH)) {
            this.explorationNoOfTimesUsed = 0;
        } else if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExploitationLLH(this.actionLLH)) {
            this.exploitationNoOfTimesUsed = 0;
        } else {
            this.neutralNoOfTimesUsed = 0;
        }

        // TODO: ILSHH - Safely remove
//        Integer searchStage = Constants.getSearchStage();
//        if (searchStage == null) {
//            this.neutralNoOfTimesUsed = 0;
//            return;
//        }
//
//        switch (searchStage) {
//            case Constants.EXPLORATION_STAGE:
//                this.explorationNoOfTimesUsed = 0;
//                break;
//            case Constants.EXPLOITATION_STAGE:
//                this.exploitationNoOfTimesUsed = 0;
//                break;
//            default:
//                this.neutralNoOfTimesUsed = 0;
//                break;
//        }
    }
}
