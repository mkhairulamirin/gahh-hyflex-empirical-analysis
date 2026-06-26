package abstractclasses;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;

public abstract class MyHyperHeuristic extends HyperHeuristic {

    public MyHyperHeuristic(long seed) {
        super(seed);
    }
    
    @Override
    protected abstract void solve(ProblemDomain arg0);

    @Override
    public abstract String toString();
    
    public boolean checkTimeExpired() {
        return hasTimeExpired();
    }
}
