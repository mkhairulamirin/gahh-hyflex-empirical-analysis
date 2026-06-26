package highlevel;

import java.util.ArrayList;
import java.util.List;

import AbstractClasses.ProblemDomain;

public class MultiListHeuDMAB {
    public static double[] IM_VALUES = { 0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6 }; // @adubi2022
    public static double[] DOS_VALUES = { 0.5, 0.6, 0.7 }; // @adubi2022
//    public static double[] IM_VALUES = { 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0 }; // @adaphh
//    public static double[] DOS_VALUES = { 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0 }; // @adaphh

    public static List<HeuDMAB> imDmabList = new ArrayList<>();
    public static List<HeuDMAB> dosDmabList = new ArrayList<>();

    private static int[] imLLH;
    private static int[] dosLLH;
    
    public static void init(ProblemDomain problem) {
        imDmabList.clear();
        imLLH = problem.getHeuristicsThatUseIntensityOfMutation();
        for (int i = 0; i < imLLH.length; i++) {
            HeuDMAB dmab = new HeuDMAB(imLLH[i], IM_VALUES);
            imDmabList.add(dmab);
        }

        dosDmabList.clear();
        dosLLH = problem.getHeuristicsThatUseDepthOfSearch();
        for (int i = 0; i < dosLLH.length; i++) {
            HeuDMAB dmab = new HeuDMAB(dosLLH[i], DOS_VALUES);
            dosDmabList.add(dmab);
        }
    }

    public static HeuDMAB getDmabList(int llh) {
        List<HeuDMAB> dmabList;
        if (isUseIM(llh))
            dmabList = imDmabList;
        else if (isUseDOS(llh))
            dmabList = dosDmabList;
        else
            return null;
        return dmabList.stream().filter(d -> llh == d.getLLH()).findFirst().orElse(null);
    }
    
    public static double selectParamVal(int llh) {
        HeuDMAB d = getDmabList(llh);
        if (d == null)
            return -1;
        double[] paramVals;
        if (isUseIM(llh))
            paramVals = IM_VALUES;
        else if (isUseDOS(llh))
            paramVals = DOS_VALUES;
        else
            return -1;
        HeuCreditDMAB crd = d.getMaxParamVal(paramVals);
        double selectedParamVal = crd.getParamVal();
        return selectedParamVal;
    }

    public static void updateDmabReward(int llh, double paramVal, double objFnValBefore,
            double objFnValAfter) {
        if (paramVal < 0)
            return;
        HeuDMAB d = getDmabList(llh);
        if (d == null)
            return;
        HeuCreditDMAB crd = d.getParamValCredit(paramVal);
        crd.updateHeuParamRewardVal(objFnValBefore, objFnValAfter);
        d.updateHeuParamBanditCredit(paramVal);
    }
    
    public static boolean isUseIM(int llh) {
        for (int i = 0; i < imLLH.length; i++) {
            if (imLLH[i] == llh)
                return true;
        }
        return false;
    }
    
    public static boolean isUseDOS(int llh) {
        for (int i = 0; i < dosLLH.length; i++) {
            if (dosLLH[i] == llh)
                return true;
        }
        return false;
    }
}
