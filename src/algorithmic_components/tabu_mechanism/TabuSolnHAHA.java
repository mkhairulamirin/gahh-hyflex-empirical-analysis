package algorithmic_components.tabu_mechanism;

import java.util.ArrayList;
import java.util.List;

import AbstractClasses.ProblemDomain;
import abstractclasses.TabuSoln;
import util.HashSolutionBuffer;
import util.LinearSolutionBuffer;
import util.SolutionBuffer;

public class TabuSolnHAHA extends TabuSoln {
    SolutionBuffer buffer;
    int bufferSize;
    List<Double> tabuList = new ArrayList<>();
    
    public TabuSolnHAHA(ProblemDomain problem, double curObjFnVal, int offsetPos, int size) {
        bufferSize = size;
        boolean isRealValuedFitness = false;
        if (curObjFnVal != Math.floor(curObjFnVal))
            isRealValuedFitness = true;
        if (isRealValuedFitness) {
            buffer = new HashSolutionBuffer(problem, offsetPos, size);
        } else {
            buffer = new LinearSolutionBuffer(problem, offsetPos, size);
        }
    }

    @Override
    public boolean check(int pos, double objFnVal) {
        return buffer.contains(pos, objFnVal);
    }

    @Override
    public void add(int pos, double objFnVal) {
        if (tabuList.size() >= bufferSize) {
            tabuList.remove(0);
        }
        tabuList.add(objFnVal);
        buffer.add(pos, objFnVal);
    }

    @Override
    public void remove() {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void update() {
        // TODO Auto-generated method stub
        
    }

    @Override
    public List<Double> getTabuList() {
        return tabuList;
    }
}
