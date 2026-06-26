package highlevel;

import java.util.ArrayList;
import java.util.List;

import entities.MasterPlan;
import entities.Output;

public class AlmasHAGA {
    public static final int ID = 4;
    
    private static List<Double> objVals = new ArrayList<>();
    private static List<Integer> hamDists = new ArrayList<>();
    public static List<Integer> llhUsages = new ArrayList<>();
    private static List<Double> dispersions = new ArrayList<>();
    private static List<Double> candidateSolns = new ArrayList<>();
    
    public static Output run(MasterPlan initDomainSoln) {
        MasterPlan bestDomainSoln = initDomainSoln.copy();
        
        // @TODO: Implement
        
        
        Output o = new Output();
        o.setObjVals(objVals);
        o.setHamDists(hamDists);
        o.setLlhUsages(llhUsages);
        o.setDispersions(dispersions);
        o.setCandidateSolns(candidateSolns);
        o.setBestDomainSoln(bestDomainSoln);

        return o;
    }
}
