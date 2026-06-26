package abstractclasses;

import AbstractClasses.ProblemDomain;

public abstract class TabuHeu {
    public abstract boolean check(int llh);
    public abstract void add(int llh, double candObjFnVal, double curObjFnVal);
    public abstract void addHF(ProblemDomain problem, int llh, int candObjFnVal, int curObjFnVal);
    public abstract void remove();
    public abstract void update(double candObjFnVal, double curObjFnVal);
}
