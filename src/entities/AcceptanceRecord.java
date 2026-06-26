package entities;

public class AcceptanceRecord {
    public int decision;
    public boolean acceptance;
    public TabuSolnRecord tabuSoln;
    public TabuHeuRecord tabuHeu;
    
    public void setDecision(int decId) {
        this.decision = decId;
    }
    
    public void setAcceptance(boolean isAccepted) {
        this.acceptance = isAccepted;
    }
    
    public void setTabuSoln(TabuSolnRecord tsrec) {
        this.tabuSoln = tsrec;
    }
    
    public void setTabuHeu(TabuHeuRecord threc) {
        this.tabuHeu = threc;
    }
}
