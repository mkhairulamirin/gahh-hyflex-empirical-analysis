package highlevel;

import abstractclasses.Algorithm;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MasterPlan;
import lowlevel.LowLevelHeuristics;
import util.ObjectiveValueCalculator;

public class HighLevelStrategy {
    private static Algorithm algorithm;

    public static void init(Algorithm alg) {
        algorithm = alg;
    }

    public static MasterPlan applyHeuristics(MasterPlan initMss, HeuristicSequence seq, double bestObjFnVal) {
        MasterPlan mss = initMss.copy();

        LoopOutput.println("\t" + seq.getHeuristicSequence());
        double objFnVal = mss.getObjectiveValue();
//        LoopOutput.print(mss.getObjectiveValue() + " .. ");
        for (int llhId : seq.getHeuristicSequence()) {
            double objFnValBefore = objFnVal;
            mss = LowLevelHeuristics.applyLLH(mss, llhId);
            objFnVal = ObjectiveValueCalculator.calculateObjVal(mss);
            LoopOutput.println(
                    "\t\t\t" + llhId + " " + objFnValBefore + " " + objFnVal + " " + (objFnValBefore - objFnVal));
//            LoopOutput.print(ObjectiveValueCalculator.calculateObjVal(mss) + " (" + llhId + ") .. ");
            if (algorithm.checkTimeExpired(bestObjFnVal))
                break;
        }
//        LoopOutput.println("");

//        for (int i = 0; i < seq.getHeuristicSequence().size(); i++) {
//            int llhId = seq.getHeuristicSequence().get(i);
//
//            MasterPlan mssBefore = mss.copy();
//            mss = LowLevelHeuristics.applyLLH(mss, llhId);
//
//            boolean isMutatedGene = seq.getMutatedIndices().contains(i);
//            if (isMutatedGene) {
//                Credit cr = CreditAssignment.getCreditById(llhId);
//                System.out.println("Indicators for " + llhId);
//                cr.updateRewardVal(mssBefore, mss);
//                
//                int mutatedIdx = seq.getMutatedIndices().indexOf(i);
//                seq.getMutatedIndices().remove(mutatedIdx);
//            }
//        }

        mss.setObjectiveValue(objFnVal);
        seq.setFitness(objFnVal);

        return mss;
    }
}
