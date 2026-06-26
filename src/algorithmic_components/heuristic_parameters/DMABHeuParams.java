package algorithmic_components.heuristic_parameters;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import AbstractClasses.ProblemDomain;
import abstractclasses.HeuParams;
import highlevel.HeuCreditDMAB;
import highlevel.HeuDMAB;

public class DMABHeuParams extends HeuParams {
    public static List<HeuDMAB> imDmabList = new ArrayList<>();
    public static List<HeuDMAB> dosDmabList = new ArrayList<>();

    public DMABHeuParams(ProblemDomain problem) {
        super(problem);
        imDmabList.clear();
        for (int i = 0; i < imLLH.length; i++) {
            HeuDMAB dmab = new HeuDMAB(imLLH[i], IM_VALUES);
            imDmabList.add(dmab);
        }
        dosDmabList.clear();
        for (int i = 0; i < dosLLH.length; i++) {
            HeuDMAB dmab = new HeuDMAB(dosLLH[i], DOS_VALUES);
            dosDmabList.add(dmab);
        }
    }

    @Override
    public void updateReward(int llh, double paramVal, double objFnValBefore, double objFnValAfter) {
        if (paramVal < 0)
            return;
        HeuDMAB d = getDmabList(llh);
        if (d == null)
            return;
        HeuCreditDMAB crd = d.getParamValCredit(paramVal);
        crd.updateHeuParamRewardVal(objFnValBefore, objFnValAfter, isUseIM(llh));
        d.updateHeuParamBanditCredit(paramVal);
    }

    @Override
    public double getParamVal(int llh) {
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
        return crd.getParamVal();
    }

    private static HeuDMAB getDmabList(int llh) {
        List<HeuDMAB> dmabList;
        if (isUseIM(llh))
            dmabList = imDmabList;
        else if (isUseDOS(llh))
            dmabList = dosDmabList;
        else
            return null;
        return dmabList.stream().filter(d -> llh == d.getLLH()).findFirst().orElse(null);
    }

    @Override
    public Map<Double, Double> getParamRewardList(int llh) {
        HeuDMAB d = getDmabList(llh);
        double[] paramVals;
        if (isUseIM(llh))
            paramVals = IM_VALUES;
        else if (isUseDOS(llh))
            paramVals = DOS_VALUES;
        else
            return null;

        Map<Double, Double> paramRewardList = new HashMap<>();
        for (int i = 0; i < paramVals.length; i++) {
            paramRewardList.put(paramVals[i], d.getParamValCredit(paramVals[i]).getComputedQty());
        }
        return paramRewardList;
    }
}
