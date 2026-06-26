package algorithmic_components.learning;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abstractclasses.LearningMechanism;
import entities.CreditDMAB;
import highlevel.DMAB;
import lowlevel.LowLevelHeuristics;

public class DMABLearning extends LearningMechanism {
    private static DMAB dmab;

    public DMABLearning() {
        dmab = new DMAB(0, LowLevelHeuristics.getLlhPool());
    }

    @Override
    public void reward(int llh, int stateLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal) {
        if (dmab == null) {
            System.err.println("Error! DMAB list not initialized.");
            return;
        }
        CreditDMAB crd = dmab.getLlhCredit(llh);
        crd.updateRewardVal(objFnValBefore, objFnValAfter, bestObjFnVal);
        dmab.updateBanditCredit(llh);
    }

    @Override
    public Map<Integer, Double> getRewardList(int stateLLH) {
        if (dmab == null) {
            System.err.println("Error! DMAB list not initialized.");
            return null;
        }
        Map<Integer, Double> rewardList = new HashMap<Integer, Double>();
        List<CreditDMAB> creditList = dmab.getCreditList();
        for (CreditDMAB cr : creditList) {
            rewardList.put(cr.getActionLLH(), cr.getComputedQty());
        }
        return rewardList;
    }

    @Override
    public Map<Integer, Map<String, Double>> getOtherStats(int stateLLH) {
        if (dmab == null) {
            System.err.println("Error! DMAB list not initialized.");
            return null;
        }
        Map<Integer, Map<String, Double>> otherStats = new HashMap<Integer, Map<String, Double>>();
        List<CreditDMAB> creditList = dmab.getCreditList();
        for (CreditDMAB cr : creditList) {
            Map<String, Double> stats = new HashMap<String, Double>();
            stats.put("Max fitness", cr.getMaxFitness());
            stats.put("No. of times used", (double) cr.getNoOfTimesUsed());
            otherStats.put(cr.getActionLLH(), stats);
        }
        return otherStats;
    }

}
