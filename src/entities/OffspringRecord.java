package entities;

import java.util.ArrayList;
import java.util.List;

public class OffspringRecord {
    public HeuristicSequence parentA;
    public HeuristicSequence parentB;
    public int cxPointA;
    public int cxPointB;
    public HeuristicSequence cxA;
    public HeuristicSequence cxB;
    public List<MutateChRecord> mutation = new ArrayList<>();
    public List<ApplicationRecord> offspring = new ArrayList<>();
    
    public void setParentA(HeuristicSequence parentA) {
        this.parentA = parentA.copy();
    }
    
    public void setParentB(HeuristicSequence parentB) {
        this.parentB = parentB.copy();
    }
    
    public void setCxPointA(int point) {
        this.cxPointA = point;
    }
    
    public void setCxPointB(int point) {
        this.cxPointB = point;
    }
    
    public void setCxA(HeuristicSequence cxA) {
        this.cxA = cxA.copy();
    }
    
    public void setCxB(HeuristicSequence cxB) {
        this.cxB = cxB.copy();
    }
    
    public void addMutation(MutateChRecord rec) {
        this.mutation.add(rec);
    }
    
    public void setOffspring(List<ApplicationRecord> apprec) {
        this.offspring = apprec;
    }
    
    public void addOffspring(ApplicationRecord apprec) {
        this.offspring.add(apprec);
    }
}
