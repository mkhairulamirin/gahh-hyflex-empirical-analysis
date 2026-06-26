package algorithmic_components.tabu_mechanism;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import AbstractClasses.ProblemDomain;
import abstractclasses.SelectionRecord;
import abstractclasses.TabuHeu;
import abstractclasses.TabuSoln;
import entities.HeuristicSequence;
import entities.LoopOutput;
import util.Constants;

public class TabuHeuMechanism {
    public static final int NO_TABU_HEU = 0;
    public static final int HSIAO_VNSTW_TABU_HEU = 1;
    private static int TABU_MECHANISM = NO_TABU_HEU;
    private static TabuHeu t;
    
    public static void setMethod(int id) {
        TABU_MECHANISM = id;
    }
    
    public static void reset() {
        TABU_MECHANISM = NO_TABU_HEU;
        t = null;
    }
    
    public static void init(int noOfChHeu) {
        switch (TABU_MECHANISM) {
            case HSIAO_VNSTW_TABU_HEU:
                t = new TabuHeuVNSTW(noOfChHeu);
                break;
        }
    }
    
    public static boolean check(int llh) {
        if (!isEnabled())
            return false;
        return t.check(llh);
    }
    
    public static void add(int llh) {
//        if (!isEnabled())
//            return;
//        t.add(llh);
    }
    
    public static void addAll(List<Integer> llhs, double candObjFnVal, double curObjFnVal) {
        if (!isEnabled())
            return;
        for (int i = 0; i < llhs.size(); i++) {
            t.add(llhs.get(i), candObjFnVal, curObjFnVal);
        }
    }
    
    public static void addAllHF(ProblemDomain problem, List<Integer> llhs, int candPos, int curPos) {
        if (!isEnabled())
            return;
        for (int i = 0; i < llhs.size(); i++) {
            t.addHF(problem, llhs.get(i), candPos, curPos);
        }
    }
    
    public static void remove() {
        t.remove();
    }
    
    public static void update(double candObjFnVal, double curObjFnVal) {
        t.update(candObjFnVal, curObjFnVal);
    }
    
    public static boolean isEnabled() {
        return TABU_MECHANISM != NO_TABU_HEU;
    }
    
    public static List<Integer> getTabuHeu(List<Integer> pool) {
        List<Integer> tabuPool = new ArrayList<>();
        List<Integer> nonTabuPool = new ArrayList<>(pool);
        Iterator<Integer> itr = nonTabuPool.iterator();
        while (itr.hasNext()) {
            int llh = itr.next();
            if (check(llh)) {
                tabuPool.add(llh);
                itr.remove();
                break;
            }
        }
        return tabuPool;
    }
    
    public static List<Integer> getNonTabuHeu(List<Integer> pool, SelectionRecord srec) {
        List<Integer> tabuPool = new ArrayList<>();
        List<Integer> nonTabuPool = new ArrayList<>(pool);
        Iterator<Integer> itr = nonTabuPool.iterator();
        while (itr.hasNext()) {
            int llh = itr.next();
            if (check(llh)) {
                tabuPool.add(llh);
                itr.remove();
                break;
            }
        }
        if (!tabuPool.isEmpty()) {
            printTabuHeu(tabuPool);
            if (Constants.IS_PRINT_GEN_RECORD) {
                if (srec != null) {
                    for (Integer th : tabuPool) {
                        srec.addTabuHeuristic(th);
                    }
                }
            }
        }
        return nonTabuPool;
    }
    
    private static void printTabuHeu(List<Integer> tabuHeu) {
        LoopOutput.println("\t\t\tTabu heuristics");
        for (Integer th : tabuHeu) {
            LoopOutput.println("\t\t\t" + th);
        }
    }
}
