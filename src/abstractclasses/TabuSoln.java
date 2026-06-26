package abstractclasses;

import java.util.List;

public abstract class TabuSoln {
    public abstract boolean check(int pos, double objFnVal);
    public abstract void add(int pos, double objFnVal);
    public abstract void remove();
    public abstract void update();
    public abstract List<Double> getTabuList();
}
