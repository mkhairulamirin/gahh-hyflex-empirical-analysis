package algorithmic_components.mutation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import entities.HeuristicSequence;

public class MxDiversity {
    static boolean isEnableMxDiversity = false;
    static Map<Integer, List<Integer>> tabuMxList = new HashMap<>();
    static int noOfHeuristics;
    
    public static void enable() {
        isEnableMxDiversity = true;
    }
    
    public static void disable() {
        isEnableMxDiversity = false;
    }
    
    public static void init(int noOfHeu) {
        noOfHeuristics = noOfHeu;
        tabuMxList.clear();
        for (int i = 0; i <= noOfHeu; i++) {
            tabuMxList.put(i, new ArrayList<>());
        }
    }
    
    public static void addTabuMxList(HeuristicSequence ch) {
        if (!isEnableMxDiversity)
            return;
        
        List<Integer> seq = ch.getHeuristicSequence();
        for (int i = 0; i < seq.size(); i++) {
            if (i == 0) {
                if (!tabuMxList.get(noOfHeuristics).contains(seq.get(i)))
                    tabuMxList.get(noOfHeuristics).add(seq.get(i));
            } else {
                if (!tabuMxList.get(seq.get(i - 1)).contains(seq.get(i)))
                    tabuMxList.get(seq.get(i - 1)).add(seq.get(i));
            }
        }
    }
    
    public static void updateTabuMxList(List<HeuristicSequence> population) {
        if (!isEnableMxDiversity)
            return;
        
        init(noOfHeuristics);
        for (HeuristicSequence ch : population) {
            addTabuMxList(ch);
        }
    }
    
    public static void updateTabuMxList(HeuristicSequence singleSoln) {
        if (!isEnableMxDiversity)
            return;
        
        init(noOfHeuristics);
        addTabuMxList(singleSoln);
    }
    
    public static boolean isTabuMx(int stateLLH, int llh) {
        if (!isEnableMxDiversity)
            return false;
        
        List<Integer> stateTabuMxList = tabuMxList.get(stateLLH);
        if (stateTabuMxList.contains(llh))
            return true;
        return false;
    }
    
    public static boolean isDuplicateCh(HeuristicSequence ch) {
        if (!isEnableMxDiversity)
            return false;
        
        List<Integer> seq = ch.getHeuristicSequence();
        for (int i = 0; i < seq.size(); i++) {
            if (i == 0) {
                if (!isTabuMx(noOfHeuristics, seq.get(i))) {
                    addTabuMxList(ch);
                    return false;
                }
            } else {
                if (!isTabuMx(seq.get(i - 1), seq.get(i))) {
                    addTabuMxList(ch);
                    return false;
                }
            }
        }
        
        return true;
    }
}
