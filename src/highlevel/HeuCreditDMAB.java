package highlevel;

import abstractclasses.CreditDMABSuper;
import main.GAHHGMXV4;
import util.Constants;

public class HeuCreditDMAB extends CreditDMABSuper {
    private HeuDMAB dmab;
    private double paramVal;

    public HeuCreditDMAB(HeuDMAB d, double paramVal) {
        super(d);
        dmab = d;
        this.paramVal = paramVal;
    }

    public double getParamVal() {
        return this.paramVal;
    }

    public void updateHeuParamRewardVal(double objFnValBefore, double objFnValAfter) {
        dmab.increaseHeuParamUsageFrequency(this.paramVal);

        if (MultiListHeuDMAB.isUseIM(this.dmab.getLLH())) {
            switch (Constants.EX_REW) {
                case Constants.IMP_COUNT_EX_REW:
                    updateCountFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
                default:
                    updateCountChangeInFitness(objFnValBefore, objFnValAfter);
            }
            updateFitnessReward();
        } else {
            switch (Constants.EI_REW) {
                case Constants.IMP_COUNT_EI_REW:
                    updateCountFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
                case Constants.DELTA_TO_BEST_EI_REW:
                    updateFitnessToBestImprovement(objFnValBefore, objFnValAfter, GAHHGMXV4.bestObjFnVal);
                    break;
                default:
                    updateFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
            }
            updateFitnessReward();
        }

        updateAvgReward();
        increaseNoOfTimesUsed();
        updateAvgDeviation();
        updateMaxDeviation();

//        System.out.print("Obj fn val (before): " + objFnValBefore + ", ");
//        System.out.print("Obj fn val (after): " + objFnValAfter + ", ");
//        System.out.print("Change in fitness" + this.changeInFitness + ", ");
//        System.out.print("Reward (imd)" + this.reward + ", ");
//        System.out.print("Reward (avg)" + this.avgReward + ", ");
//        System.out.print("Frequency (val)" + getNoOfTimesUsed() + ", ");
//        System.out.println("Frequency (total)" + dmab.getHeuParamTotalNoOfTimesUsed(this.paramVal));

        runPHTest();
    }

    public void updateHeuParamRewardVal(double objFnValBefore, double objFnValAfter, boolean isUseIM) {
        dmab.increaseHeuParamUsageFrequency(this.paramVal);

        if (isUseIM) {
            switch (Constants.EX_REW) {
                case Constants.IMP_COUNT_EX_REW:
                    updateCountFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
                default:
                    updateCountChangeInFitness(objFnValBefore, objFnValAfter);
            }
            updateFitnessReward();
        } else {
            switch (Constants.EI_REW) {
                case Constants.IMP_COUNT_EI_REW:
                    updateCountFitnessImprovement(objFnValBefore, objFnValAfter);
                    break;
                case Constants.DELTA_TO_BEST_EI_REW:
                    updateFitnessToBestImprovement(objFnValBefore, objFnValAfter, GAHHGMXV4.bestObjFnVal);
                    break;
                default:
                    updateFitnessImprovement(objFnValBefore, objFnValAfter);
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
    
    public void updateHeuParamComputedQty() {
        double exploitationTerm = this.avgReward;
        double explorationTerm = 0;

        if (getNoOfTimesUsed() < 1)
            explorationTerm = Double.MAX_VALUE;
        else {
            double scalingFactor = (double) DMAB.SCALING_FACTOR;
            explorationTerm = scalingFactor * Math
                    .sqrt((2 * Math.log10((double) dmab.getHeuParamTotalNoOfTimesUsed(this.paramVal)))
                            / (double) getNoOfTimesUsed());
        }

        this.computedQty = exploitationTerm + explorationTerm;
    }
}
