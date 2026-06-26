package algorithms_hyperheuristics;

import java.util.ArrayList;
import java.util.List;

import AbstractClasses.ProblemDomain;
import AbstractClasses.ProblemDomain.HeuristicType;
import abstractclasses.MyHyperHeuristic;
import entities.AcceptanceRecord;
import entities.ApplicationRecord;
import entities.GenRecord;
import entities.HeuristicSequence;
import entities.LoopOutput;
import highlevel.HFHeuristicParams;
import highlevel.HFUtil;
import highlevel.Learning;
import highlevel.MoveAcceptance;
import lowlevel.LowLevelHeuristics;
import main.MeasureHeuQuality;
import util.Constants;
import util.OutputStore;
import util.OutputStoreNonStatic;

public class MeasureHeuQualityBaseGAHH extends MyHyperHeuristic {
    final int SOLN_OFFSET = 4;
    final int CUR_SOLN_POS = 0;
    final int BEST_SOLN_POS = 1;
    final int LS_TEMP_SOLN_POS = 2;
    final int UNIFORM_INIT_SOLN_POS = 3;

    int popSize = 1;
    int chLn = 1;

    int cxSolnPopSize = 5;
    int curSolnPopSize;

    int POP_OFFSET;
    int POP_EVAL_OFFSET;
    int CX_SOLN_POP_OFFSET;
    int CUR_SOLN_POP_OFFSET;

    ProblemDomain problem;
    String testFilename = "MeasureHeuQualityBaseGAHH";
//    String uniformTestFilename = "";
    String bIdentifier;
    String problemID;
    int instanceID;
    int noOfHeuristics;
    int memSize;
    int gen = 0;
    double curObjFnVal;
    double bestObjFnVal = Double.POSITIVE_INFINITY;
    boolean isAccepted = false;
    GenRecord grec;
    int[] cxLLH;

    List<HeuristicSequence> population = new ArrayList<>();

    public MeasureHeuQualityBaseGAHH(long seed, String bIdentifier, String problemID, int instanceID) {
        super(seed);
        this.bIdentifier = bIdentifier;
        this.problemID = problemID;
        this.instanceID = instanceID;
    }

    @Override
    protected void solve(ProblemDomain problem) {
        this.problem = problem;
        this.noOfHeuristics = problem.getNumberOfHeuristics();
//        this.uniformTestFilename = testFilename;

        Constants.setUseOnlineLearning(false);
        Constants.IS_CH_EXPLORE_LLH_ONLY = true;

        HFUtil.init(this, problem);
        LowLevelHeuristics.init(noOfHeuristics);
        MoveAcceptance.init();
        MoveAcceptance.setMethod(MoveAcceptance.IMPROVING_EQUAL_MA);
        HFHeuristicParams.setMethod(HFHeuristicParams.ADAPTIVE_PARAMS);
        HFUtil.groupHeuHF(problem);

        POP_OFFSET = SOLN_OFFSET;
        POP_EVAL_OFFSET = POP_OFFSET + popSize;
        CX_SOLN_POP_OFFSET = POP_EVAL_OFFSET + popSize;
        CUR_SOLN_POP_OFFSET = CX_SOLN_POP_OFFSET + cxSolnPopSize;
        memSize = SOLN_OFFSET + popSize + popSize + cxSolnPopSize + curSolnPopSize;
        problem.setMemorySize(memSize);

        problem.initialiseSolution(UNIFORM_INIT_SOLN_POS);
        if (hasTimeExpired()) {
            OutputStore.setElapsedTimeBefTerminate(getElapsedTime());
            System.out.println("\t" + getElapsedTime());
            System.out.println("\t-----");
            return;
        }

        int[] rrLLH = problem.getHeuristicsOfType(HeuristicType.RUIN_RECREATE);
        int[] mxLLH = problem.getHeuristicsOfType(HeuristicType.MUTATION);
        cxLLH = problem.getHeuristicsOfType(HeuristicType.CROSSOVER);
        int[] oLLH = problem.getHeuristicsOfType(HeuristicType.OTHER);

        int noOfPertHeuristics = 0;
        if (rrLLH != null)
            noOfPertHeuristics += rrLLH.length;
        if (mxLLH != null)
            noOfPertHeuristics += mxLLH.length;
        if (cxLLH != null)
            noOfPertHeuristics += cxLLH.length;
        if (oLLH != null)
            noOfPertHeuristics += oLLH.length;
        int[] pertHeu = new int[noOfPertHeuristics];
        int heuCount = 0;
        if (rrLLH != null) {
            for (int i = 0; i < rrLLH.length; i++) {
                pertHeu[heuCount] = rrLLH[i];
                heuCount++;
            }
        }
        if (mxLLH != null) {
            for (int i = 0; i < mxLLH.length; i++) {
                pertHeu[heuCount] = mxLLH[i];
                heuCount++;
            }
        }
        if (cxLLH != null) {
            for (int i = 0; i < cxLLH.length; i++) {
                pertHeu[heuCount] = cxLLH[i];
                heuCount++;
            }
        }
        if (oLLH != null) {
            for (int i = 0; i < oLLH.length; i++) {
                pertHeu[heuCount] = oLLH[i];
                heuCount++;
            }
        }

        long elapsedTime = getElapsedTime();
        long timeLimitPerHeu = (getTimeLimit() - elapsedTime) / (long) noOfPertHeuristics;
        long timeLimitInterval = 0;
        System.out.println(elapsedTime);
        System.out.println(timeLimitPerHeu);
        for (int i = 0; i < pertHeu.length; i++) {
            int heu = pertHeu[i];
            long heuElapsedTime = getElapsedTime();
            timeLimitInterval = heuElapsedTime + timeLimitPerHeu;
            System.out.println("\t" + heuElapsedTime);
            System.out.println("\t" + timeLimitInterval);

            gen = 0;
            isAccepted = false;
            if (Constants.IS_PRINT_IND_RUN_RECORD || Constants.IS_PRINT_GEN_RECORD)
                OutputStore.init();

            problem.copySolution(UNIFORM_INIT_SOLN_POS, CUR_SOLN_POS);
            problem.copySolution(CUR_SOLN_POS, BEST_SOLN_POS);
            curObjFnVal = problem.getFunctionValue(CUR_SOLN_POS);
            bestObjFnVal = curObjFnVal;

            if (isCxLLH(heu)) {
                HFUtil.initCxSolnPop(problem, CX_SOLN_POP_OFFSET, cxSolnPopSize);
                if (hasTimeExpired()) {
                    OutputStore.setElapsedTimeBefTerminate(getElapsedTime());
                    MeasureHeuQuality.outputStoreList.put(heu, new OutputStoreNonStatic());
                    System.out.println("\t" + getElapsedTime());
                    System.out.println("\t-----");
                    return;
                }
            }
            HFHeuristicParams.init(problem);

            HeuristicSequence initCh = new HeuristicSequence();
            initCh.addSequence(heu);
            population.clear();
            population.add(initCh);

            while (getElapsedTime() < timeLimitInterval) {
                gen++;
                if (Constants.IS_PRINT_GEN_RECORD) {
                    grec = new GenRecord(gen);
                    grec.setCurObjFnVal(curObjFnVal);
                    grec.setBestObjFnVal(bestObjFnVal);
                    OutputStore.addObjVal(curObjFnVal);
                }
                LoopOutput.println("##### Run " + gen + " #####");
                LoopOutput.println("Cur obj fn val: " + curObjFnVal);
                LoopOutput.println("Best obj fn val: " + bestObjFnVal);

                for (int j = 0; j < population.size(); j++) {
                    HeuristicSequence ch = population.get(j);
                    ApplicationRecord apprec = new ApplicationRecord(ch);
                    apply(ch, CUR_SOLN_POS, POP_EVAL_OFFSET + j, apprec);
                    if (Constants.IS_PRINT_GEN_RECORD)
                        grec.addAppliedPopulation(apprec);
                    if (hasTimeExpired()) {
                        OutputStore.setElapsedTimeBefTerminate(getElapsedTime());
                        MeasureHeuQuality.outputStoreList.put(heu, new OutputStoreNonStatic());
                        System.out.println("\t" + getElapsedTime());
                        System.out.println("\t-----");
                        return;
                    }
                }
                LoopOutput.println("Applied population");
                for (HeuristicSequence ch : population) {
                    LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
                }

                for (int j = 0; j < popSize; j++) {
                    HeuristicSequence ch = population.get(j);

                    problem.copySolution(ch.getPos(), POP_OFFSET + j);
                    ch.setPos(POP_OFFSET + j);
                    population.set(j, ch);
                }
                LoopOutput.println("Updated population");
                for (HeuristicSequence ch : population) {
                    LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
                }
                if (Constants.IS_PRINT_GEN_RECORD)
                    grec.setUpdatedPopulation(population);

                HeuristicSequence candSoln = population.get(0);
                HFHeuristicParams.update(candSoln.getFitness(), curObjFnVal, bestObjFnVal);

                AcceptanceRecord accred = acceptance(candSoln);
                if (Constants.IS_PRINT_GEN_RECORD) {
                    grec.setCandObjFnVal(candSoln.getFitness());
                    grec.setAcceptance(accred);
                }

                if (Constants.IS_PRINT_GEN_RECORD)
                    OutputStore.addGenRecord(grec);
            }

            OutputStore.setElapsedTimeBefTerminate(getElapsedTime());
            MeasureHeuQuality.outputStoreList.put(heu, new OutputStoreNonStatic());
            System.out.println("\t" + getElapsedTime());
            System.out.println("\t-----");
//            setTestFilename(uniformTestFilename + " LLH" + heu);
//
//            if (Constants.IS_PRINT_GEN_RECORD) {
//                GenRecordExFormatPrinter.print(OutputStore.genRecord, bIdentifier, rIdentifier, toString(), problemID,
//                        instanceID, "MeasureHeuQualityBaseGAHH");
//            }
//
//            Output o = new Output();
//            o.setBatchIdentifier(bIdentifier);
//            o.setRunIdentifier(rIdentifier);
//            o.setBestObjectiveValue(getBestSolutionValue());
//            o.setExecutionTime(OutputStore.elapsedTimeBefTerminate);
//            if (Constants.IS_PRINT_IND_RUN_RECORD) {
//                o.setSearchStages(OutputStore.searchStages);
//                o.setObjVals(OutputStore.objVals);
//                o.setCandidateSolns(OutputStore.candidateSolns);
//                o.setLlhUsages(OutputStore.mxLLH);
//                o.setRestart(OutputStore.restart);
//                o.setAcceptance(OutputStore.acceptance);
//            }
//            OutputPrinter.printOutput(o, toString());
        }
        System.out.println("-----");
    }

    @Override
    public String toString() {
        return testFilename;
    }

    public void setTestFilename(String filename) {
        testFilename = filename;
    }

    private double apply(HeuristicSequence ch, int origin, int dest, ApplicationRecord apprec) {
        return apply(ch, origin, dest, dest, apprec);
    }

    private double apply(HeuristicSequence ch, int origin, int dest, int pos, ApplicationRecord apprec) {
        LoopOutput.println("\t" + ch.getHeuristicSequence());
        double objFnVal = HFUtil.applySequence(problem, ch, origin, dest, this, curObjFnVal, bestObjFnVal, apprec);
        if (hasTimeExpired())
            return objFnVal;
        List<Integer> seq = ch.getHeuristicSequence();
        objFnVal = applyLS(dest, dest, pos, seq.get(seq.size() - 1), apprec);
        if (hasTimeExpired())
            return objFnVal;
        ch.setFitness(objFnVal);
        ch.setPos(dest);

        Learning.updateDelayedReward(problem, ch.getFitness(), bestObjFnVal, apprec);
        return objFnVal;
    }

    private double applyLS(int origin, int dest, int pos, int stateLLH, ApplicationRecord apprec) {
        return HFUtil.applyMultiLS(problem, origin, dest, LS_TEMP_SOLN_POS, stateLLH, this, curObjFnVal, bestObjFnVal,
                apprec);
    }

    private AcceptanceRecord acceptance(HeuristicSequence candidateCH) {
        AcceptanceRecord accrec = new AcceptanceRecord();
        int acceptanceId = -1;
        int candSolnPos = candidateCH.getPos();
        double candObjFnVal = candidateCH.getFitness();
        if (Constants.IS_PRINT_GEN_RECORD)
            OutputStore.addCandSoln(candObjFnVal);
        LoopOutput.println("Cur obj fn val: " + curObjFnVal);
        LoopOutput.println("Best obj fn val: " + bestObjFnVal);
        LoopOutput.println("Cand obj fn val: " + candObjFnVal);
        isAccepted = MoveAcceptance.check(curObjFnVal, candObjFnVal, bestObjFnVal, 0, 0, 0);
        if (isAccepted) {
            problem.copySolution(candSolnPos, CUR_SOLN_POS);
            curObjFnVal = candObjFnVal;
            if (candObjFnVal < bestObjFnVal) {
                problem.copySolution(candSolnPos, BEST_SOLN_POS);
                bestObjFnVal = candObjFnVal;
                HFUtil.updateCxSoln(problem, BEST_SOLN_POS);
                LoopOutput.println("===== isImprovingBest =====");
                if (Constants.IS_PRINT_GEN_RECORD) {
                    OutputStore.addAcceptance(OutputStore.isImprovingBest);
                    acceptanceId = OutputStore.isImprovingBest;
                }
            } else if (candObjFnVal < curObjFnVal) {
                LoopOutput.println("===== isImprovingCur =====");
                if (Constants.IS_PRINT_GEN_RECORD) {
                    OutputStore.addAcceptance(OutputStore.isImprovingCur);
                    acceptanceId = OutputStore.isImprovingCur;
                }
            } else {
                LoopOutput.println("===== isAccepted =====");
                if (Constants.IS_PRINT_GEN_RECORD) {
                    OutputStore.addAcceptance(OutputStore.isAccepted);
                    acceptanceId = OutputStore.isAccepted;
                }
            }
        } else {
            LoopOutput.println("===== isWorsening =====");
            if (Constants.IS_PRINT_GEN_RECORD) {
                OutputStore.addAcceptance(OutputStore.isWorsening);
                acceptanceId = OutputStore.isWorsening;
            }
        }
        if (Constants.IS_PRINT_GEN_RECORD) {
            accrec.setDecision(acceptanceId);
            accrec.setAcceptance(isAccepted);
        }
        return accrec;
    }

    private boolean isCxLLH(int heu) {
        for (int i = 0; i < cxLLH.length; i++) {
            if (cxLLH[i] == heu)
                return true;
        }
        return false;
    }
}
