package entities;

import java.util.ArrayList;
import java.util.List;

public class TnmtEvalRecord {
    public int no;
    public List<ApplicationRecord> participants = new ArrayList<>();
    public HeuristicSequence winner;
    public double curObjFnVal;
    public AcceptanceRecord accRecord;
    
    public TnmtEvalRecord(int no) {
        this.no = no;
    }
    
    public void setParticipants(List<ApplicationRecord> apprec) {
        this.participants = apprec;
    }
    
    public void addParticipant(ApplicationRecord apprec) {
        this.participants.add(apprec);
    }
    
    public void setWinner(HeuristicSequence ch) {
        this.winner = ch.copy();
    }
    
    public void setCurObjFnVal(double curObjFnVal) {
        this.curObjFnVal = curObjFnVal;
    }
    
    public void setAcceptance(AcceptanceRecord accrec) {
        this.accRecord = accrec;
    }
}
