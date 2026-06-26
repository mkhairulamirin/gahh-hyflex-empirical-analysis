package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import abstractclasses.DMABSuper;
import entities.CreditDMAB;
import entities.LoopOutput;
import util.AppUtil;

public class HeuDMAB extends DMABSuper {
    private int llh;
    private int usageFrequency;
    
    private List<HeuCreditDMAB> paramValsCrdList = new ArrayList<>();

    public HeuDMAB(int llh, double[] paramVals) {
        this.llh = llh;
        for (double val : paramVals) {
            paramValsCrdList.add(new HeuCreditDMAB(this, val));
        }
    }

    public HeuCreditDMAB getParamValCredit(double paramVal) {
        return paramValsCrdList.stream().filter(c -> paramVal == c.getParamVal()).findFirst().orElse(null);
    }
    
    public int getLLH() {
        return this.llh;
    }

    public HeuCreditDMAB getMaxParamVal(double[] paramVals) {
        LoopOutput.println("\t\t\t\t\tParam reward list: LLH " + llh);
        List<HeuCreditDMAB> equalCredits = new ArrayList<>();
        HeuCreditDMAB maxCredit = null;
        for (HeuCreditDMAB crd : this.paramValsCrdList) {
            if (!hasParamVal(crd.getParamVal(), paramVals))
                continue;

//            System.out.print("Val: " + crd.getParamVal() + ", ");
//            System.out.print("Usage: " + crd.getNoOfTimesUsed() + ", ");
//            System.out.print("Avg reward: " + crd.getAvgReward() + ", ");
//            System.out.println("Computed qty: " + crd.getComputedQty());
            LoopOutput.println("\t\t\t\t\t" + crd.getParamVal() + " " + crd.getComputedQty());
            
            if (maxCredit == null) {
                maxCredit = crd;
                continue;
            }

            if (crd.getComputedQty() > maxCredit.getComputedQty()) {
                maxCredit = crd;
                equalCredits.clear();
                equalCredits.add(crd);
            } else if (crd.getComputedQty() == maxCredit.getComputedQty()) {
                equalCredits.add(crd);
            }
        }
        if (!equalCredits.isEmpty()) {
            int rndIdx = AppUtil.getRandomNumber(0, equalCredits.size());
            maxCredit = equalCredits.get(rndIdx);
        }
//        System.out.println("Selected -> " + maxCredit.getParamVal() + " = " + maxCredit.getComputedQty());
        LoopOutput.println("\t\t\t\t\tSelected: " + maxCredit.getParamVal());
        return maxCredit;
    }

    public void updateHeuParamBanditCredit(double paramVal) {
        for (HeuCreditDMAB crd : paramValsCrdList) {
            crd.updateHeuParamComputedQty();
        }
    }

    public void increaseHeuParamUsageFrequency(double paramVal) {
        this.usageFrequency++;
    }

    public int getHeuParamTotalNoOfTimesUsed(double paramVal) {
        int total = 0;
        for (HeuCreditDMAB crd : paramValsCrdList) {
            total += crd.getNoOfTimesUsed();
        }
        return total;
    }

    private boolean hasParamVal(double v, double[] vals) {
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] == v)
                return true;
        }
        return false;
    }
}
