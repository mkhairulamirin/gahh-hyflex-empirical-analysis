package algorithmic_components.tabu_mechanism;

import java.util.List;

import AbstractClasses.ProblemDomain;
import abstractclasses.TabuSoln;

public class TabuSolnMechanism {
    public static final int NO_TABU_SOLN = 0;
    public static final int LEHRBAUM_HAHA_TABU_SOLN = 1;
    private static int TABU_SOLN_MECHANISM = NO_TABU_SOLN;
    private static TabuSoln t;
    
    public static void setMethod(int id) {
        TABU_SOLN_MECHANISM = id;
    }
    
    public static void reset() {
        TABU_SOLN_MECHANISM = NO_TABU_SOLN;
        t = null;
    }
    
    public static void init(ProblemDomain problem, double curObjFnVal, int offsetPos, int size) {
        switch (TABU_SOLN_MECHANISM) {
            case LEHRBAUM_HAHA_TABU_SOLN:
                t = new TabuSolnHAHA(problem, curObjFnVal, offsetPos, size);
                break;
        }
    }
    
    public static boolean check(int pos, double objFnVal) {
        if (!isEnabled())
            return false;
        return t.check(pos, objFnVal);
    }
    
    public static void add(int pos, double objFnVal) {
        if (!isEnabled())
            return;
        t.add(pos, objFnVal);
    }
    
    public static void remove() {
        // TODO: Implement
        t.remove();
    }
    
    public static void update() {
        // TODO: Implement
        t.update();
    }
    
    public static List<Double> getTabuList() {
        if (!isEnabled())
            return null;
        return t.getTabuList();
    }
    
    public static boolean isEnabled() {
        return TABU_SOLN_MECHANISM != NO_TABU_SOLN;
    }
}
