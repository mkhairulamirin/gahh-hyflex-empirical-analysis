package highlevel;

import java.util.ArrayList;
import java.util.List;

import AbstractClasses.ProblemDomain;
import entities.CreditDMAB;
import entities.MasterPlan;
import lowlevel.LowLevelHeuristics;

public class MultiListDMAB {
    public static List<DMAB> dmabList = new ArrayList<>(LowLevelHeuristics.getLlhPool().size());

    public static void init() {
        dmabList.clear();
        for (Integer llh : LowLevelHeuristics.getLlhPool()) {
            DMAB dmab = new DMAB(llh, LowLevelHeuristics.getLlhPool());
            dmabList.add(dmab);
        }

        // To be used by no stateLLH mutation
        DMAB dmab = new DMAB(LowLevelHeuristics.getLlhPool().size(), LowLevelHeuristics.getLlhPool());
        dmabList.add(dmab);
    }

    public static DMAB getDmabList(int stateLLH) {
        return dmabList.stream().filter(d -> stateLLH == d.getStateLLH()).findFirst().orElse(null);
    }
    
    public static int selectMinCreditLLH(int llh, List<Integer> pool) {
        DMAB d = getDmabList(llh);
        CreditDMAB crd = d.getMinActionLLH(pool);
        int selectedLLH = crd.getActionLLH();
        return selectedLLH;
    }

    public static void updateDmabReward(int stateLLH, int selectedActionLLH, MasterPlan solnBefore,
            MasterPlan solnAfter) {
        DMAB d = getDmabList(stateLLH);
        CreditDMAB crd = d.getLlhCredit(selectedActionLLH);
        crd.updateRewardVal(solnBefore, solnAfter);
        d.updateBanditCredit(selectedActionLLH);
    }

    public static void updateDmabReward(int stateLLH, int selectedActionLLH, double objFnValBefore,
            double objFnValAfter, double bestObjFnVal) {
        DMAB d = getDmabList(stateLLH);
        CreditDMAB crd = d.getLlhCredit(selectedActionLLH);
        crd.updateRewardVal(objFnValBefore, objFnValAfter, bestObjFnVal);
        d.updateBanditCredit(selectedActionLLH);
    }

    public static void updateHyFlexDmabReward(int stateLLH, int selectedActionLLH, ProblemDomain problem, int posBefore, int posAfter, double objFnValBefore,
            double objFnValAfter) {
        DMAB d = getDmabList(stateLLH);
        CreditDMAB crd = d.getLlhCredit(selectedActionLLH);
        crd.updateHyFlexRewardVal(problem, posBefore, posAfter, objFnValBefore, objFnValAfter);
        d.updateBanditCredit(selectedActionLLH);
    }

    public static void printDMAB() {
        System.out.println("--------------- DMAB ---------------");
        for (DMAB d : dmabList) {
            printDMAB(d.getStateLLH());
        }
        System.out.println("-----------------------------------");
    }

    public static void printDMAB(int stateLLH) {
        DMAB d = getDmabList(stateLLH);
        System.out.println("StateLLH: " + d.getStateLLH());
        System.out.println("\t DMAB usage: " + d.getTotalNoOfTimesUsed(LowLevelHeuristics.getExplorationPool().get(0)));
        System.out.println("\t Exploration LLHs");
        for (CreditDMAB crd : d.getCreditList()) {
            if (LowLevelHeuristics.getExplorationPool().contains(crd.getActionLLH())) {
                System.out.println("\t \t ActionLLH: " + crd.getActionLLH());
                System.out.println("\t \t \t Computed qty: " + crd.getComputedQty());
                System.out.println("\t \t \t ActionLLH usage: " + crd.getNoOfTimesUsed());
                System.out.println("\t \t \t Avg reward: " + crd.getAvgReward());
            }
        }
        System.out
                .println("\t DMAB usage: " + d.getTotalNoOfTimesUsed(LowLevelHeuristics.getExploitationPool().get(0)));
        System.out.println("\t Exploitation LLHs");
        for (CreditDMAB crd : d.getCreditList()) {
            if (LowLevelHeuristics.getExploitationPool().contains(crd.getActionLLH())) {
                System.out.println("\t \t ActionLLH: " + crd.getActionLLH());
                System.out.println("\t \t \t Computed qty: " + crd.getComputedQty());
                System.out.println("\t \t \t ActionLLH usage: " + crd.getNoOfTimesUsed());
                System.out.println("\t \t \t Avg reward: " + crd.getAvgReward());
            }
        }
    }
}
