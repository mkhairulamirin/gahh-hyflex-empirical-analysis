package util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;

import AbstractClasses.ProblemDomain;

/***
 * From HAHA @lehrbaum2012
 */
public class HashSolutionBuffer implements SolutionBuffer {
    final int bufferStart;
    final int bufferSize;
    boolean bufferFull = false;
    int bufferHead;
    HashMap<Double, HashSet<Integer>> bufferMap;
    HashSet<Integer>[] bufferHashsets;
    ProblemDomain problem;
    
    @SuppressWarnings("unchecked")
    public HashSolutionBuffer(ProblemDomain problem, int bufferStart, int bufferSize) {
        this.bufferStart = bufferStart;
        this.bufferSize = bufferSize;
        this.bufferHead = bufferStart;
        this.bufferMap = new HashMap<Double, HashSet<Integer>>();
        this.bufferHashsets = new HashSet[bufferSize];
        this.problem = problem;
    }
    
    public void add(int idx, double fitness) {
        problem.copySolution(idx, bufferHead);

        if (bufferFull) {
            bufferHashsets[bufferHead - bufferStart].remove(bufferHead - bufferStart);
        }

        HashSet<Integer> h = null;
        if (!bufferMap.containsKey(fitness)) {
            h = new LinkedHashSet<Integer>();
            bufferMap.put(fitness, h);
        } else {
            h = bufferMap.get(fitness);
        }
        h.add(idx);
        bufferHashsets[bufferHead - bufferStart] = h;
        
        bufferHead++;
        if (bufferHead == (bufferStart + bufferSize)) {
            bufferHead = bufferStart;
        }
    }
    
    public boolean contains(int idx, double fitness) {
        if (!bufferMap.containsKey(fitness))
            return false;
        for (Iterator<Integer> i = bufferMap.get(fitness).iterator(); i.hasNext(); ) {
            if (problem.compareSolutions(idx, i.next())) {
                return true;
            }
        }
        return false;
    }
}

