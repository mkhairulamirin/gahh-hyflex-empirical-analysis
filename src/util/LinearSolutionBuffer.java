package util;

import AbstractClasses.ProblemDomain;

/***
 * From HAHA @lehrbaum2012
 */
public class LinearSolutionBuffer implements SolutionBuffer {
    final int bufferStart;
    final int bufferSize;
    boolean bufferFull = false;
    int bufferHead;
    ProblemDomain problem;
    
    public LinearSolutionBuffer(ProblemDomain problem, int bufferStart, int bufferSize) {
        this.bufferStart = bufferStart;
        this.bufferSize = bufferSize;
        this.bufferHead = bufferStart;
        this.problem = problem;
    }
    
    public void add(int idx, double fitness) {
        problem.copySolution(idx, bufferHead);
        bufferHead++;
        if (bufferHead == (bufferStart + bufferSize)) {
            bufferHead = bufferStart;
            bufferFull = true;
        }
    }
    
    public boolean contains(int idx, double fitness) {
        if (bufferFull) {
            for (int i = 0; i < bufferSize; i++) {
                int x = bufferHead - i - 1;
                if (x < bufferStart) {
                    x += bufferSize;
                }
            
                if (problem.compareSolutions(idx, x)) {
                    return true;
                }
            }
        } else if (bufferHead > bufferStart){
            for (int i = bufferHead - 1; i >= bufferStart; i--) {
                if (problem.compareSolutions(idx, i)) {
                    return true;
                }
            }
        }
        return false; 
    }       
}
