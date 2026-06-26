package highlevel;

import java.util.ArrayList;
import java.util.List;

import abstractclasses.Algorithm;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MasterPlan;
import entities.Output;
import llh.DDP;
import lowlevel.LowLevelHeuristics;
import main.MsspRun;
import util.AppMath;

public class ZhangGAHH extends Algorithm {
    public static final int ID = 2;
    private String testFilename = "ZhangGAHH";
    public static final int MAX_ITER = 200;
    private static final int POP_SIZE = 30;
    public static final double CX_RATE = 0.85;
    public static final double MX_RATE = 0.15;

    private static List<Double> objVals = new ArrayList<>();
    private static List<Integer> hamDists = new ArrayList<>();
    public static List<Integer> llhUsages = new ArrayList<>();
    private static List<Double> dispersions = new ArrayList<>();
    private static List<Double> candidateSolns = new ArrayList<>();

    public ZhangGAHH() {
        objVals.clear();
        hamDists.clear();
        llhUsages.clear();
        dispersions.clear();
        candidateSolns.clear();
    }

    @Override
    protected Output run(MasterPlan initDomainSoln) {
        MasterPlan bestDomainSoln = initDomainSoln.copy();
        DDP.prepareDDP(initDomainSoln);
        HighLevelStrategy.init(this);

        objVals.add(initDomainSoln.getObjectiveValue());

        LoopOutput.println("Initial population");
        List<HeuristicSequence> population = ZhangGAHH.getInitPop(bestDomainSoln);
        for (HeuristicSequence popSeq : population) {
            MasterPlan popDomainSoln = popSeq.getMasterPlan();

            if (popDomainSoln.getObjectiveValue() < bestDomainSoln.getObjectiveValue()) {
                bestDomainSoln = popDomainSoln.copy();
            }
        }

        int count = 1;
//        while (count <= MAX_ITER) {
        while (!hasTimeExpired(bestDomainSoln.getObjectiveValue())) {
            LoopOutput.println("##### Run " + count + " #####");
            LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
            LoopOutput.println("Population");
            for (HeuristicSequence ch : population) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }
            objVals.add(bestDomainSoln.getObjectiveValue());
            dispersions.add(DispersionCalculator.calculatePopulationDispersion(population));
            
            if (MsspRun.IS_APPLY_POP) {
                LoopOutput.println("Applied population");
                for (HeuristicSequence popSeq : population) {
                    MasterPlan popDomainSoln = popSeq.getMasterPlan();
                    popSeq.setMasterPlan(popDomainSoln);
                }
            }
            
            for (int i = 0; i < POP_SIZE; i++) {
                LoopOutput.println("Generate offspring #" + (i + 1));
                HeuristicSequence offspring = ZhangGAHH.genOffspring(population);
                MasterPlan offDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, offspring,
                        bestDomainSoln.getObjectiveValue());
                offspring.setMasterPlan(offDomainSoln);

//                System.out.println(offDomainSoln.getObjectiveValue());
                candidateSolns.add(offDomainSoln.getObjectiveValue());

                int hamDist = DistanceCalculator.calculateHammingDistance(bestDomainSoln, offDomainSoln);
                hamDists.add(hamDist);

                LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
                LoopOutput.println("Cand obj fn val: " + offDomainSoln.getObjectiveValue());
                if (offDomainSoln.getObjectiveValue() < bestDomainSoln.getObjectiveValue()) {
                    bestDomainSoln = offDomainSoln.copy();
                    LoopOutput.println("===== isImprovingBest =====");
                } else {
                    LoopOutput.println("===== isNonImproving =====");
                }

                if (hasTimeExpired(bestDomainSoln.getObjectiveValue()))
                    break;
            }

            count++;
        }

//        System.out.println("Final solution");
//        System.out.println(bestDomainSoln.getObjectiveValue());

        Output o = new Output();
        o.setObjVals(objVals);
        o.setHamDists(hamDists);
        o.setLlhUsages(llhUsages);
        o.setDispersions(dispersions);
        o.setCandidateSolns(candidateSolns);
        o.setBestDomainSoln(bestDomainSoln);

        return o;
    }

    @Override
    public String toString() {
        return testFilename;
    }
    
    public void setTestFilename(String filename) {
        this.testFilename = filename;
    }

    public static List<HeuristicSequence> getInitPop(MasterPlan domainSoln) {
        List<HeuristicSequence> pop = new ArrayList<>();
        List<Integer> globalPool = LowLevelHeuristics.getLlhPool();
        for (int i = 0; i < POP_SIZE; i++) {
            List<Integer> localPool = new ArrayList<>();
            for (int j = 0; j < globalPool.size(); j++) {
                localPool.add(globalPool.get(j));
            }

            HeuristicSequence chromosome = new HeuristicSequence();

            while (!localPool.isEmpty()) {
                int rndIdx = AppMath.getRandomNumber(0, localPool.size());
                chromosome.addSequence(localPool.get(rndIdx));
                localPool.remove(rndIdx);
            }

            MasterPlan appliedDomainSoln = HighLevelStrategy.applyHeuristics(domainSoln, chromosome,
                    domainSoln.getObjectiveValue());
//            System.out.println(appliedDomainSoln.getObjectiveValue());
            chromosome.setMasterPlan(appliedDomainSoln);
            pop.add(chromosome);
        }
        return pop;
    }

    public static HeuristicSequence genOffspring(List<HeuristicSequence> population) {
        List<HeuristicSequence> parent = ZhangGAHH.select(population);

        HeuristicSequence hsA = parent.get(0);
        HeuristicSequence hsB = parent.get(1);
        LoopOutput.println("\tSelection");
        LoopOutput.println("\t\t" + hsA.getHeuristicSequence() + " " + hsA.getFitness());
        LoopOutput.println("\t\t" + hsB.getHeuristicSequence() + " " + hsB.getFitness());

        LoopOutput.println("\tCrossover");
        double rndCx = Math.random();
        if (rndCx < CX_RATE) {
            hsA = ZhangGAHH.crossover(hsA, hsB);
            LoopOutput.println("\t\t" + hsA.getHeuristicSequence() + " " + hsA.getFitness());
        } else {
            LoopOutput.println("-");
        }

        LoopOutput.println("\tMutation");
        double rndMx = Math.random();
        if (rndMx < MX_RATE)
            hsA = ZhangGAHH.mutate(hsA);
        else
            LoopOutput.println("\t\t\t-");

        return hsA;
    }

    // Extended roulette wheel, cannot choose the same parent
    public static List<HeuristicSequence> select(List<HeuristicSequence> population) {
        List<HeuristicSequence> popClone = new ArrayList<>();
        for (HeuristicSequence ch : population) {
//            popClone.add(ch.copy());
            popClone.add(ch);
        }

        List<HeuristicSequence> parent = new ArrayList<>();
        int noOfParentCh = 2;

        for (int i = 0; i < noOfParentCh; i++) {
            assignSelectProb(popClone);

            double rnd = Math.random();
            double prob = 0;
            int idxToRemove = -1;
            for (HeuristicSequence ch : popClone) {
                prob += ch.getSelectProb();
                if (rnd < prob) {
//                    parent.add(ch.copy());
                    parent.add(ch);
                    idxToRemove = popClone.indexOf(ch);
                    break;
                }
            }
            if (idxToRemove >= 0)
                popClone.remove(idxToRemove);

        }
        return parent;
    }

    public static HeuristicSequence crossover(HeuristicSequence parentA, HeuristicSequence parentB) {
//        HeuristicSequence cxOffspring = new HeuristicSequence();

        List<Integer> seqA = new ArrayList<>();
        for (Integer llh : parentA.getHeuristicSequence()) {
            seqA.add(llh);
        }
        List<Integer> seqB = parentB.getHeuristicSequence();

        int rndCxPoint = AppMath.getRandomNumber(0, seqA.size());

        parentA.clearSequence();
        List<Integer> partA = seqA.subList(0, rndCxPoint);
        for (Integer s : partA) {
            parentA.addSequence(s);
        }

        List<Integer> partB = seqB.subList(rndCxPoint, seqA.size());
        for (Integer s : partB) {
            parentA.addSequence(s);
        }
        return parentA;
    }

    public static HeuristicSequence mutate(HeuristicSequence nonmutated) {
        int rndPosIdx = AppMath.getRandomNumber(0, nonmutated.getHeuristicSequence().size());
        int rndLlhIdx = AppMath.getRandomNumber(0, LowLevelHeuristics.getLlhPool().size());

        Integer llh = LowLevelHeuristics.getLlhByIdx(rndLlhIdx);
        ZhangGAHH.llhUsages.add(llh);
        LoopOutput.println("\t\t\t" + nonmutated.getHeuristicSequence().get(rndPosIdx) + " -> " + llh);
        nonmutated.replaceSequence(llh, rndPosIdx);
        return nonmutated;
    }
//    
//    public static List<HeuristicSequence> genPop(List<HeuristicSequence> oldPop, List<HeuristicSequence> offspring) {
//        
//    }

    private static void assignSelectProb(List<HeuristicSequence> population) {
        double minFitness = findMinFitness(population);

        double sumFitnessDiff = 0;
        for (HeuristicSequence ch : population) {
            sumFitnessDiff += (ch.getMasterPlanFitness() - minFitness);
        }

        for (HeuristicSequence ch : population) {
            double selectProb = calculateSelectProb(ch, minFitness, sumFitnessDiff);
            ch.setSelectProb(selectProb);
        }
    }

    private static double findMinFitness(List<HeuristicSequence> population) { // highest obj val
        double minFitness = -Double.MAX_VALUE;
        for (HeuristicSequence ch : population) {
            if (ch.getMasterPlanFitness() > minFitness)
                minFitness = ch.getMasterPlanFitness();
        }
        return minFitness;
    }

    private static double calculateSelectProb(HeuristicSequence chromosome, double minFitness, double sumFitnessDiff) {
        double selectProb = (chromosome.getMasterPlanFitness() - minFitness) / sumFitnessDiff;
        return selectProb;
    }
}
