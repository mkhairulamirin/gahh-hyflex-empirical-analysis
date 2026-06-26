package entities;

public class SinglePointRecord {
    public HeuristicSequence ogCH;
    public OffspringRecord offspringRecord;
    public ApplicationRecord appRecord;
    public HeuristicSequence mutatedCH;
    
    public SinglePointRecord(HeuristicSequence ogCH) {
        this.ogCH = ogCH;
    }
    
    public void setOffspringRecord(OffspringRecord orec) {
        this.offspringRecord = orec;
    }
    
    public void setApplicationRecord(ApplicationRecord apprec) {
        this.appRecord = apprec;
    }
    
    public void setMutatedCH(HeuristicSequence mutatedCH) {
        this.mutatedCH = mutatedCH;
    }
}
