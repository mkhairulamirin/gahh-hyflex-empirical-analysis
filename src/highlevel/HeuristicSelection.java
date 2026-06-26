package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import abstractclasses.SelectionRecord;
import algorithmic_components.tabu_mechanism.TabuHeuMechanism;
import entities.LoopOutput;
import util.Constants;

public class HeuristicSelection extends SuperHeuristicSelection {
    private static int HEU_SEL = RND_HEU_SEL;

    public static void setMethod(int hs) {
        HEU_SEL = hs;
    }
    
    public static void reset() {
        HEU_SEL = RND_HEU_SEL;
    }
    
    public static int select(List<Integer> pool, int stateLLH) {
        return select(pool, Learning.getRewardList(stateLLH), Constants.TNMT_SIZE, null);
    }

    public static int select(List<Integer> pool, int stateLLH, SelectionRecord srec) {
        return select(pool, Learning.getRewardList(stateLLH), Constants.TNMT_SIZE, srec);
    }

    public static int select(List<Integer> pool, Map<Integer, Double> rewardList, int tnmtSize, SelectionRecord srec) {
        List<Integer> availablePool = new ArrayList<>(pool);
        if (TabuHeuMechanism.isEnabled())
            availablePool = TabuHeuMechanism.getNonTabuHeu(availablePool, srec);

        switch (HEU_SEL) {
            case RND_HEU_SEL:
                return HeuristicSelection.selectRandom(availablePool);
            case RWS_HEU_SEL:
                return HeuristicSelection.selectRWS(availablePool, rewardList);
            case TNMT_HEU_SEL:
                return HeuristicSelection.selectTournament(availablePool, rewardList, tnmtSize);
            case GREEDY_HEU_SEL:
                return HeuristicSelection.selectGreedy(availablePool, rewardList);
            default:
                return HeuristicSelection.selectRandom(availablePool);
        }
    }
}
