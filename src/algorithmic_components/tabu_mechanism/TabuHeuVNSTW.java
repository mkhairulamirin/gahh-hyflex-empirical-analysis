package algorithmic_components.tabu_mechanism;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import AbstractClasses.ProblemDomain;
import abstractclasses.TabuHeu;
import lowlevel.LowLevelHeuristics;

public class TabuHeuVNSTW extends TabuHeu {
    private int minLength;
    private int maxLength;
    private int listLength;
    private List<Integer> tabuList;
    private int totalUsed = 0;
    private int totalWorsen = 0;

    public TabuHeuVNSTW(int noOfChHeu) {
        minLength = 1;
        maxLength = noOfChHeu - 1;
        listLength = noOfChHeu / 2;
        tabuList = new ArrayList<>(listLength);
    }

    @Override
    public boolean check(int llh) {
        return tabuList.contains(llh);
    }

    @Override
    public void add(int llh, double candObjFnVal, double curObjFnVal) {
        if (LowLevelHeuristics.isExploitationLLH(llh))
            return;
        if (candObjFnVal > curObjFnVal) {
            addToList(llh);
        } else if (candObjFnVal == curObjFnVal) {
            double r = new Random().nextDouble();
            if (r < 0.2)
                addToList(llh);
        }
    }

    @Override
    public void addHF(ProblemDomain problem, int llh, int candPos, int curPos) {
        if (LowLevelHeuristics.isExploitationLLH(llh))
            return;
        double candObjFnVal = problem.getFunctionValue(candPos);
        double curObjFnVal = problem.getFunctionValue(curPos);
        if (candObjFnVal > curObjFnVal || problem.compareSolutions(candPos, curPos)) {
            addToList(llh);
        } else if (candObjFnVal == curObjFnVal) {
            double r = new Random().nextDouble();
            if (r < 0.2)
                addToList(llh);
        }
    }

    @Override
    public void remove() {
        // TODO Auto-generated method stub

    }

    @Override
    public void update(double candObjFnVal, double curObjFnVal) {
        totalUsed++;
        if (candObjFnVal > curObjFnVal)
            totalWorsen++;
        if (calculateFailureRate() > 0.4)
            increaseListLength();
    }

    private void addToList(int llh) {
        if (tabuList.size() >= listLength)
            tabuList.remove(0);
        tabuList.add(llh);
    }
    
    private double calculateFailureRate() {
        return (double) totalWorsen / totalUsed;
    }
    
    private void increaseListLength() {
        if (listLength == maxLength)
            return;
        listLength++;
    }
}
