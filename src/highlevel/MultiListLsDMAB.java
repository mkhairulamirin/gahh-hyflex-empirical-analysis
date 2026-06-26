package highlevel;

import java.util.ArrayList;
import java.util.List;

import entities.CreditDMAB;
import lowlevel.LowLevelHeuristics;
import util.Constants;

public class MultiListLsDMAB {
    public static List<DMAB> dmabList = new ArrayList<>();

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

    public static int selectLsLLH(int llh, List<Integer> pool) {
        DMAB d = getDmabList(llh);
        if (d == null)
            return -1;
        CreditDMAB crd = d.getMaxActionLLH(pool);
        return crd.getActionLLH();
    }

    public static void updateDmabReward(int stateLLH, int selectedActionLLH, double objFnValBefore,
            double objFnValAfter) {
        DMAB d = getDmabList(stateLLH);
        CreditDMAB crd = d.getLlhCredit(selectedActionLLH);
        crd.updateRewardVal(objFnValBefore, objFnValAfter, Constants.DELTA_EI_REW);
        d.updateBanditCredit(selectedActionLLH);
    }
}
