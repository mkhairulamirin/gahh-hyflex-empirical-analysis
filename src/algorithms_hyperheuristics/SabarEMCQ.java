package algorithms_hyperheuristics;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import AbstractClasses.ProblemDomain.HeuristicType;

/** 
 * 
 * Based on @sabar2014
 * 
 */
public class SabarEMCQ extends HyperHeuristic {

    private final int MEM_SIZE = 4;
    private final int CUR_SOLN_POS = 0;
    private final int BEST_SOLN_POS = 1;
    private final int CAND_SOLN_POS = 2;
    private final int CX_SOLN_POS = 3;
    
    private int MAX_NO_IMPROVEMENT = 1000;
    private int MAX_NO_ITERATION = 1000000;
    
    private String TEST_NAME = "SabarEMCQ";

    ProblemDomain problem;
    int[] cxLLH;
    
    double curObjFnVal;
    double bestObjFnVal;
    int noImprovementCounter;
    int q;
    int t;
    
    public SabarEMCQ(long seed) {
        super(seed);
    }
    
    @Override
    protected void solve(ProblemDomain problem) {
        this.problem = problem;
        int noOfHeuristics = problem.getNumberOfHeuristics();
        cxLLH = problem.getHeuristicsOfType(HeuristicType.CROSSOVER);

        problem.setMemorySize(MEM_SIZE);
        problem.initialiseSolution(CUR_SOLN_POS);
        problem.initialiseSolution(CX_SOLN_POS);
        curObjFnVal = bestObjFnVal = problem.getFunctionValue(CUR_SOLN_POS);
        noImprovementCounter = 0;
        q = 1;
        t = 0;
        while (t < MAX_NO_ITERATION) {
//            System.out.println("Cur: " + curObjFnVal);
            int llh = getRandomNumber(0, noOfHeuristics);
            double candidateObjFnVal;
            if (isCxLLH(llh)) {
                candidateObjFnVal = problem.applyHeuristic(llh, CUR_SOLN_POS, CX_SOLN_POS, CAND_SOLN_POS);
            } else {
                candidateObjFnVal = problem.applyHeuristic(llh, CUR_SOLN_POS, CAND_SOLN_POS);
            }
//            System.out.println(curObjFnVal + " - " + candidateObjFnVal);
            if (candidateObjFnVal < curObjFnVal) {
                problem.copySolution(CAND_SOLN_POS, CUR_SOLN_POS);
                curObjFnVal = candidateObjFnVal;
                q = 1;
                noImprovementCounter = 0;
                System.out.println(curObjFnVal + " - " + candidateObjFnVal + " - " + "Improve");
                if (candidateObjFnVal < bestObjFnVal) {
                    problem.copySolution(CAND_SOLN_POS, BEST_SOLN_POS);
                    bestObjFnVal = candidateObjFnVal;
                }
            } else {
                double delta = candidateObjFnVal - curObjFnVal;
                double r = Math.random();
                double p = Math.exp(-delta * t / q);
                if (r <= p) {
                    problem.copySolution(CAND_SOLN_POS, CUR_SOLN_POS);
                    curObjFnVal = candidateObjFnVal;
                    q = 1;
                    noImprovementCounter = 0;
                    System.out.println(curObjFnVal + " - " + candidateObjFnVal + " - " + "Accept");
                    if (delta > 0)
                        System.out.println("JP");
                } else {
                    noImprovementCounter++;
                    if (noImprovementCounter == MAX_NO_IMPROVEMENT) {
                        q++;
                        noImprovementCounter = 0;
                    }
                    System.out.println(curObjFnVal + " - " + candidateObjFnVal + " - " + "Reject");
                }
            }
            t++;
        }
        
        hasTimeExpired();
        
        System.out.println("Best: " + bestObjFnVal);
    }

    @Override
    public String toString() {
        return TEST_NAME;
    }
    
    private boolean isCxLLH(int llh) {
        for (int i = 0; i < cxLLH.length; i++) {
            if (cxLLH[i] == llh)
                return true;
        }
        return false;
    }
    
    private int getRandomNumber(int min, int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }
}
