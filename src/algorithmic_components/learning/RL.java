package algorithmic_components.learning;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lowlevel.LowLevelHeuristics;
import util.Constants;

public class RL {
    private int stateLLH;
    public Map<Integer, Double> rewardsList = new HashMap<>();

    public RL(int stateLLH, List<Integer> llhPool) {
        this.stateLLH = stateLLH;
        for (Integer actionLLH : llhPool) {
            rewardsList.put(actionLLH, 1.0);
        }
    }

    public void reward(int actionLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal) {
        double ogReward = rewardsList.get(actionLLH);

        double reward = 0;
        if (LowLevelHeuristics.isExplorationLLH(actionLLH)) {
            switch (Constants.EX_REW) {
                case Constants.FITNESS_CHANGE_EX_REW:
                    if (objFnValBefore != objFnValAfter)
                        reward++;
                    break;
                case Constants.IMP_COUNT_EX_REW:
                    if (objFnValBefore < objFnValAfter)
                        reward++;
                    break;
                case Constants.DELTA_EX_REW:
                    reward = objFnValBefore - objFnValAfter;
                    break;
                case Constants.FOUND_BEST_EX_REW:
                    reward = objFnValAfter < bestObjFnVal ? 1 : 0;
                    break;
                default:
                    if (objFnValBefore != objFnValAfter)
                        reward++;
                    break;
            }
        } else {
            switch (Constants.EI_REW) {
                case Constants.DELTA_EI_REW:
                    reward = objFnValBefore - objFnValAfter;
                    break;
                case Constants.IMP_COUNT_EI_REW:
                    if (objFnValBefore < objFnValAfter)
                        reward++;
                    break;
                case Constants.DELTA_TO_BEST_EI_REW:
                    double delta = objFnValBefore - objFnValAfter;
                    reward = bestObjFnVal / Math.abs(bestObjFnVal - objFnValBefore) * delta;
                    break;
                case Constants.FOUND_BEST_EI_REW:
                    reward = objFnValAfter < bestObjFnVal ? 1 : 0;
                    break;
                default:
                    reward = objFnValBefore - objFnValAfter;
                    break;
            }
        }

        rewardsList.put(actionLLH, ogReward + reward);
    }
}
