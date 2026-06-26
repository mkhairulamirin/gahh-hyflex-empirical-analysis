package algorithmic_components.learning;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import abstractclasses.LearningMechanism;
import entities.CreditDMAB;
import highlevel.DMAB;
import lowlevel.LowLevelHeuristics;

public class MDPDMABLearning extends LearningMechanism {
    public static List<DMAB> dmabList = new ArrayList<>(LowLevelHeuristics.getLlhPool().size());
    
    public MDPDMABLearning() {
        dmabList.clear();
        for (Integer llh : LowLevelHeuristics.getLlhPool()) {
            DMAB dmab = new DMAB(llh, LowLevelHeuristics.getLlhPool());
            dmabList.add(dmab);
        }

        // To be used by no stateLLH mutation
        DMAB dmab = new DMAB(LowLevelHeuristics.getLlhPool().size(), LowLevelHeuristics.getLlhPool());
        dmabList.add(dmab);
    }

    @Override
    public void reward(int llh, int stateLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal) {
        if (dmabList.isEmpty()) {
            System.err.println("Error! DMAB list not initialized.");
            return;
        }
        DMAB d = getDmabList(stateLLH);
        CreditDMAB crd = d.getLlhCredit(llh);
        crd.updateRewardVal(objFnValBefore, objFnValAfter, bestObjFnVal);
        d.updateBanditCredit(llh);
    }

    @Override
    public Map<Integer, Double> getRewardList(int stateLLH) {
        // TODO Auto-generated method stub
        if (dmabList.isEmpty()) {
            System.err.println("Error! DMAB list not initialized.");
            return null;
        }
        Map<Integer, Double> rewardList = new HashMap<Integer, Double>();
        DMAB d = getDmabList(stateLLH);
        List<CreditDMAB> creditList = d.getCreditList();
        for (CreditDMAB cr : creditList) {
            rewardList.put(cr.getActionLLH(), cr.getComputedQty());
        }
        return rewardList;
    }
    
    public static DMAB getDmabList(int stateLLH) {
        return dmabList.stream().filter(d -> stateLLH == d.getStateLLH()).findFirst().orElse(null);
    }

    @Override
    public Map<Integer, Map<String, Double>> getOtherStats(int stateLLH) {
        if (dmabList.isEmpty()) {
            System.err.println("Error! DMAB list not initialized.");
            return null;
        }
        Map<Integer, Map<String, Double>> otherStats = new HashMap<Integer, Map<String, Double>>();
        DMAB d = getDmabList(stateLLH);
        List<CreditDMAB> creditList = d.getCreditList();
        for (CreditDMAB cr : creditList) {
            Map<String, Double> stats = new HashMap<String, Double>();
            stats.put("Max fitness", cr.getMaxFitness());
            stats.put("No. of times used", (double) cr.getNoOfTimesUsed());
            otherStats.put(cr.getActionLLH(), stats);
        }
        return otherStats;
    }
}
