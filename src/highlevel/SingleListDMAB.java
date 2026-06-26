package highlevel;

import AbstractClasses.ProblemDomain;
import entities.CreditDMAB;
import entities.MasterPlan;
import lowlevel.LowLevelHeuristics;

public class SingleListDMAB {
    private static DMAB dmab;
    
    public static void init() {
        dmab = new DMAB(0, LowLevelHeuristics.getLlhPool());
    }
    
    public static DMAB getDMAB() {
        return dmab;
    }
    
    public static void updateDmabReward(int selectedActionLLH, MasterPlan solnBefore, MasterPlan solnAfter) {
        CreditDMAB crd = dmab.getLlhCredit(selectedActionLLH);
        crd.updateRewardVal(solnBefore, solnAfter);
        dmab.updateBanditCredit(selectedActionLLH);
    }
    
    public static void updateDmabReward(int selectedActionLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal) {
        CreditDMAB crd = dmab.getLlhCredit(selectedActionLLH);
        crd.updateRewardVal(objFnValBefore, objFnValAfter, bestObjFnVal);
        dmab.updateBanditCredit(selectedActionLLH);
    }
    
    public static void updateHyFlexDmabReward(int selectedActionLLH, ProblemDomain problem, int posBefore, int posAfter, double objFnValBefore, double objFnValAfter) {
        CreditDMAB crd = dmab.getLlhCredit(selectedActionLLH);
        crd.updateHyFlexRewardVal(problem, posBefore, posAfter, objFnValBefore, objFnValAfter);
        dmab.updateBanditCredit(selectedActionLLH);
    }
}
