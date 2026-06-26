package entities;

import java.util.ArrayList;
import java.util.List;

public class ApplicationRecord {
    public HeuristicSequence ch;
    public List<HeuAppRecord> seqRecord = new ArrayList<>();
    public List<HeuAppRecord> lsRecord = new ArrayList<>();
    
    public ApplicationRecord(HeuristicSequence ch) {
        this.ch = ch.copy();
    }
    
    public void addSeqRecord(HeuAppRecord rec) {
        this.seqRecord.add(rec);
    }
    
    public void addLsRecord(HeuAppRecord rec) {
        this.lsRecord.add(rec);
    }
}
