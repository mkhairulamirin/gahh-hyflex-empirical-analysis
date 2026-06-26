package highlevel;

import java.util.ArrayList;
import java.util.List;

import abstractclasses.Algorithm;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MasterPlan;
import lowlevel.LowLevelHeuristics;
import util.Constants;
import util.ObjectiveValueCalculator;

public class MSSPUtil {
    private static final long LS_TIME_LIMIT = 600000;

    public static Algorithm algorithm;
    
    private static boolean isHillClimbLS = false;

    public static void init(Algorithm alg) {
        algorithm = alg;
        isHillClimbLS = false;
    }
    
    public static void setHillClimbLS(boolean isHC) {
        isHillClimbLS = isHC;
    }

    public static MasterPlan applySequence(HeuristicSequence ch, MasterPlan initMss, double bestObjFnVal) {
        List<Integer> seq = ch.getHeuristicSequence();
        MasterPlan mss = initMss.copy();
        double objFnVal = mss.getObjectiveValue();
        int stateLLH = LowLevelHeuristics.getLlhPool().size();
        for (int i = 0; i < seq.size(); i++) {
            int llh = seq.get(i);
            double objFnValBefore = objFnVal;
            mss = LowLevelHeuristics.applyLLH(mss, llh);
            objFnVal = ObjectiveValueCalculator.calculateObjVal(mss);
            LoopOutput.println("\t\t\t" + llh + " " + objFnValBefore + " " + objFnVal + " "
                    + (objFnValBefore - objFnVal) + " " + stateLLH);
            if (Constants.IS_USE_ONLINE_LEARNING && Learning.IS_DELAYED_REWARD) {
                Learning.addDelayedRewardHeu(llh, stateLLH);
                if (i == 0)
                    Learning.setDelayedRewardObjFnValBef(objFnValBefore);
            } else if (Constants.IS_USE_ONLINE_LEARNING) {
                Learning.reward(llh, stateLLH, objFnValBefore, objFnVal, bestObjFnVal);
            }
            if (algorithm.checkTimeExpired(bestObjFnVal))
                break;
            stateLLH = llh;
        }

        mss.setObjectiveValue(objFnVal);
        ch.setFitness(objFnVal);

        return mss;
    }

    public static MasterPlan applyLS(MasterPlan initMss, int lastHeu, double bestObjFnVal) {
        int stateLLH = lastHeu;
        MasterPlan mss = initMss.copy();
        double objFnVal = mss.getObjectiveValue();
        List<Integer> enabledPool = new ArrayList<>(LowLevelHeuristics.getExploitationPool());
        List<Integer> disabledPool = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        long intervalTime = System.currentTimeMillis();
        long spentTime = intervalTime - startTime;
        while (!enabledPool.isEmpty() && spentTime < LS_TIME_LIMIT) {
            int llh = HeuristicSelection.select(enabledPool, stateLLH);
            int llhIdx = enabledPool.indexOf(llh);
            double objFnValBefore = objFnVal;
            MasterPlan appliedMss = LowLevelHeuristics.applyLLH(mss, llh);
            double appliedObjFnVal = ObjectiveValueCalculator.calculateObjVal(appliedMss);
            LoopOutput.println("\t\t\t\t" + llh + " " + objFnValBefore + " "
                    + appliedObjFnVal + " " + (objFnValBefore - appliedObjFnVal) + " " + stateLLH);
            Learning.reward(llh, stateLLH, objFnValBefore, appliedObjFnVal, bestObjFnVal);
            if (algorithm.checkTimeExpired(bestObjFnVal))
                break;
            if (appliedObjFnVal >= objFnValBefore) {
                if (!isHillClimbLS) {
                    mss = appliedMss.copy();
                    objFnVal = appliedObjFnVal;
                }
                enabledPool.remove(llhIdx);
                disabledPool.add(llh);
            } else {
                mss = appliedMss.copy();
                objFnVal = appliedObjFnVal;
                if (!disabledPool.isEmpty()) {
                    enabledPool.addAll(disabledPool);
                    disabledPool.clear();
                }
            }
            stateLLH = llh;
            intervalTime = System.currentTimeMillis();
            spentTime = intervalTime - startTime;
        }

        return mss;
    }

    public static MasterPlan getRestartDomainSoln(MasterPlan bestDomainSoln) {
        switch (RestartMechanism.RESTART_TRIGGER) {
            case RestartMechanism.REINIT_TRIGGER:
                return null; // TODO: Implement
            case RestartMechanism.PERT_BEST_TRIGGER:
                int llh = HeuristicSelection.select(LowLevelHeuristics.getExplorationPool(),
                        LowLevelHeuristics.getLlhPool().size());
                return LowLevelHeuristics.applyLLH(bestDomainSoln, llh);
            case RestartMechanism.PERT_CUR_TRIGGER:
                return null; // TODO: Implement
            default:
                System.out.println("Error! No restart trigger.");
                return null;
        }
    }
}
