package algorithms_hyperheuristics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import AbstractClasses.ProblemDomain;
import abstractclasses.MyHyperHeuristic;
import algorithmic_components.mutation.MxDiversity;
import algorithmic_components.tabu_mechanism.TabuHeuMechanism;
import algorithmic_components.tabu_mechanism.TabuSolnMechanism;
import entities.AcceptanceRecord;
import entities.ApplicationRecord;
import entities.GenRecord;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.OffspringRecord;
import entities.SinglePointRecord;
import entities.TabuHeuRecord;
import entities.TabuSolnRecord;
import entities.TnmtEvalRecord;
import highlevel.DMAB;
import highlevel.GA;
import highlevel.HFHeuristicParams;
import highlevel.HFUtil;
import highlevel.HeuristicSelection;
import highlevel.Learning;
import highlevel.MoveAcceptance;
import highlevel.MutationHeuristicSelection;
import highlevel.PopulationManager;
import highlevel.RestartMechanism;
import highlevel.SuperHeuristicSelection;
import lowlevel.LowLevelHeuristics;
import util.Constants;
import util.OutputStore;

public class BasicGA_HH extends MyHyperHeuristic {
    final int INIT_SEARCH_STAGE = Constants.EXPLORATION_STAGE;
    final int SOLN_OFFSET = 4;
    final int CUR_SOLN_POS = 0;
    final int BEST_SOLN_POS = 1;
    final int SINGLE_SOLN_POS = 2;
    final int LS_TEMP_SOLN_POS = 3;

    int popSize = 4;
    int chLn = 2;
    int noOfOffspring = 2;
    double cxRate = 1;
    double mxRate = 0.5;
    public static int tnmtSize = 2;

    int popEvalSize;
    int bufferSize = 50;
    int cxSolnPopSize = 5;
    int curSolnPopSize;

    int POP_OFFSET;
    int OFFSPRING_OFFSET;
    int POP_EVAL_OFFSET;
    int BUFFER_OFFSET;
    int CX_SOLN_POP_OFFSET;
    int CUR_SOLN_POP_OFFSET;

    BasicGA_HHParams tp;
    ProblemDomain problem;
    long seed;
    String testId;
    String testFilename = "BasicGA_HH";
    double[] paramConfig;
    int noOfHeuristics;
    int memSize;
    int gen = 0;
    double curObjFnVal;
    int curSolnIdx;
    double bestObjFnVal = Double.POSITIVE_INFINITY;
    boolean isAccepted = false;
    int nonImprovingIter = 0;
    int maxNonImprovIter = 120;
    long lastImprovingTime;
    int sameStageCount = 0;
    int maxNonImprovOnSameStage = 6;
    double solutions[];
    GenRecord grec;

    HeuristicSequence singleSoln;
    List<HeuristicSequence> population = new ArrayList<>();
    List<HeuristicSequence> offspring = new ArrayList<>();

    public BasicGA_HH(long seed, String testId) {
        super(seed);
        this.seed = seed;
        this.testId = testId;
        resetStatic();
    }

    public BasicGA_HH(long seed, String testId, double[] paramConfig) {
        super(seed);
        this.seed = seed;
        this.testId = testId;
        this.paramConfig = paramConfig;
        resetStatic();
    }

    public void resetStatic() {
        Learning.reset();
        HeuristicSelection.reset();
        MutationHeuristicSelection.reset();
        TabuHeuMechanism.reset();
        TabuSolnMechanism.reset();
        RestartMechanism.reset();
        HFHeuristicParams.reset();
    }

    @Override
    protected void solve(ProblemDomain problem) {
        tp = new BasicGA_HHParams(testId, paramConfig);
        if (tp.explorationstage)
            Constants.IS_CH_EXPLORE_LLH_ONLY = true;
        this.problem = problem;
        noOfHeuristics = problem.getNumberOfHeuristics();
        if (Constants.IS_PRINT_IND_RUN_RECORD || Constants.IS_PRINT_GEN_RECORD) // TODO: Separate condition for genRecord and OutputStore
        	OutputStore.init();
        HFUtil.init(this, problem);
        if (tp.nocxsoln) {
            List<Integer> llhPool = new ArrayList<>();
            for (int llh = 0; llh < noOfHeuristics; llh++) {
                if (!HFUtil.isCxLLH(problem, llh))
                    llhPool.add(llh);
            }
            LowLevelHeuristics.init(llhPool);
        } else {
            LowLevelHeuristics.init(noOfHeuristics);
        }
        MoveAcceptance.init();
        HFUtil.groupHeuHF(problem);
        setParams();

        POP_OFFSET = SOLN_OFFSET;
        OFFSPRING_OFFSET = POP_OFFSET + popSize;
        POP_EVAL_OFFSET = OFFSPRING_OFFSET + noOfOffspring;
        BUFFER_OFFSET = POP_EVAL_OFFSET + popEvalSize;
        CX_SOLN_POP_OFFSET = BUFFER_OFFSET + bufferSize;
        CUR_SOLN_POP_OFFSET = CX_SOLN_POP_OFFSET + cxSolnPopSize;
        memSize = SOLN_OFFSET + popSize + noOfOffspring + popEvalSize + bufferSize + cxSolnPopSize + curSolnPopSize;
        problem.setMemorySize(memSize);
        solutions = new double[memSize];
        HFUtil.initCurSolnPop(problem, CUR_SOLN_POP_OFFSET, curSolnPopSize);
        if (hasTimeExpired())
            return;
        curSolnIdx = HFUtil.getCurSoln(problem, tnmtSize);
        problem.copySolution(curSolnIdx, CUR_SOLN_POS);
        curObjFnVal = solutions[CUR_SOLN_POS] = problem.getFunctionValue(CUR_SOLN_POS);
        problem.copySolution(CUR_SOLN_POS, BEST_SOLN_POS);
        bestObjFnVal = solutions[BEST_SOLN_POS] = curObjFnVal;

        if (!tp.nocxsoln) {
            HFUtil.initCxSolnPop(problem, CX_SOLN_POP_OFFSET, cxSolnPopSize);
            if (hasTimeExpired())
                return;
        }
        if (tp.tabusoln) {
            TabuSolnMechanism.setMethod(TabuSolnMechanism.LEHRBAUM_HAHA_TABU_SOLN);
            TabuSolnMechanism.init(problem, curObjFnVal, BUFFER_OFFSET, bufferSize);
        }
        if (tp.singlepoint)
            singleSoln = HFUtil.generateChromosome(chLn, LowLevelHeuristics.getChromosomeLlhPool());
        else
            population = HFUtil.generateSequencePop(popSize, chLn, LowLevelHeuristics.getChromosomeLlhPool());
//        if (tp.tnmtpopeval) {
//            LoopOutput.println("Population");
//            for (HeuristicSequence ch : population) {
//                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
//            }
//            for (int i = 0; i < population.size(); i++) {
//                HeuristicSequence ch = population.get(i);
//                ApplicationRecord apprec = new ApplicationRecord(ch);
//                apply(ch, CUR_SOLN_POS, POP_OFFSET + i, apprec);
//                
//            }
//        }
        lastImprovingTime = System.currentTimeMillis();

        while (!hasTimeExpired()) {
            gen++;
            if (Constants.IS_PRINT_GEN_RECORD) {
            	grec = new GenRecord(gen);
                grec.setSearchStage(Constants.getSearchStage());
	            grec.setCurObjFnVal(curObjFnVal);
	            grec.setBestObjFnVal(bestObjFnVal);
	            grec.setPopulation(population);
	            OutputStore.addSearchStage(Constants.getSearchStage());
	            OutputStore.addObjVal(curObjFnVal);
            }
            LoopOutput.println("##### Run " + gen + " #####");
            selectCurSoln(grec);
            LoopOutput.println("Cur obj fn val: " + curObjFnVal);
            LoopOutput.println("Best obj fn val: " + bestObjFnVal);
            LoopOutput.println("Population");
            for (HeuristicSequence ch : population) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            HeuristicSequence candSoln;
            if (tp.singlepoint) {
                MxDiversity.updateTabuMxList(singleSoln);
                singlepoint(CUR_SOLN_POS);
                if (hasTimeExpired()) {
//                    OutputStore.addGenRecord(grec);
                    break;
                }
                candSoln = singleSoln;
            } else {
                MxDiversity.updateTabuMxList(population);
                if (tp.tnmtpopeval) {
                    tnmtpopeval();
                    if (hasTimeExpired()) {
//                        OutputStore.addGenRecord(grec);
                        break;
                    }
                } else {
                    allpopeval();
                    if (hasTimeExpired()) {
//                        OutputStore.addGenRecord(grec);
                        break;
                    }
                }
                HeuristicSequence bestCh = population.get(0);
                for (HeuristicSequence ch : population) {
                    if (ch.getFitness() < bestCh.getFitness()) {
                        bestCh = ch;
                    }
                }
                candSoln = bestCh;
            }

            if (tp.mixpoint) {
                LoopOutput.println(
                        "Mix point pop best: " + candSoln.getHeuristicSequence() + " " + candSoln.getFitness());
                singleSoln = candSoln.copy();
                problem.copySolution(candSoln.getPos(), SINGLE_SOLN_POS);
                singlepoint(SINGLE_SOLN_POS);
                if (hasTimeExpired()) {
//                    OutputStore.addGenRecord(grec);
                    break;
                }
                problem.copySolution(singleSoln.getPos(), candSoln.getPos());
                population.set(candSoln.getPos() - POP_OFFSET, singleSoln);
                solutions[candSoln.getPos()] = solutions[singleSoln.getPos()];
                candSoln = singleSoln;
            }

            HFHeuristicParams.update(candSoln.getFitness(), curObjFnVal, bestObjFnVal);
            if (!tp.tnmtpopeval) {
                AcceptanceRecord accred = acceptance(candSoln);
                if (Constants.IS_PRINT_GEN_RECORD) {
                    grec.setCandObjFnVal(candSoln.getFitness());
                    grec.setAcceptance(accred);
                }
            }

            switchStage();
            HFUtil.updateCurSolnPop(problem, curSolnIdx, candSoln.getPos(), tnmtSize, isAccepted);
            restart();
            if (hasTimeExpired()) {
//              OutputStore.addGenRecord(grec);
                break;
            }

            if (Constants.IS_PRINT_GEN_RECORD)
                OutputStore.addGenRecord(grec);
        }

        OutputStore.setElapsedTimeBefTerminate(getElapsedTime());
    }

    @Override
    public String toString() {
        return testFilename;
    }

    public void setTestFilename(String filename) {
        testFilename = filename;
    }

    private void setParams() {
        // Learning
        if (tp.offlearn) {
            Learning.setMethod(Learning.OFFLINE_LEARNING);
        } else if (tp.onlearn) {
            Learning.setMethod(Learning.ONLINE_LEARNING);
        } else if (tp.mixlearn) {
            Learning.setMethod(Learning.MIXED_LEARNING);
        } else if (tp.nolearn) {
            Learning.setMethod(Learning.NO_LEARNING);
        }
        if (tp.dmabmx) {
            Learning.setMethod(Learning.DMAB_LEARNING);
        } else if (tp.mdpdmabmx) {
            Learning.setMethod(Learning.MDP_DMAB_LEARNING);
        } else if (tp.mdprlmx) {
            Learning.setMethod(Learning.MDP_RL_LEARNING);  
        }
        if (tp.offlearn || tp.mixlearn) {
            Constants.setInstanceDiff(HFUtil.profileInstance(problem));
            if (hasTimeExpired())
                return;
            setAlgParams();
        }
        if (tp.offlearngmxthree) {
            Constants.setInstanceDiff(HFUtil.profileInstance(problem));
            if (hasTimeExpired())
                return;
            setGmxThreeProfileParams();
        }
        if (tp.onlearn || tp.mixlearn || tp.dmabmx || tp.mdpdmabmx || tp.mdprlmx) {
            // DMAB parameters
            if (tp.dmabmx || tp.mdpdmabmx) {
            	DMAB.resetConstants();
                if (tp.scalingFactor != -1) {
                    DMAB.setScalingFactor((int) tp.scalingFactor);
                    DMAB.setExplorationScalingFactor((int) tp.scalingFactor);
                    DMAB.setExploitationScalingFactor((int) tp.scalingFactor);
                }
                if (tp.phThreshold != -1)
                    DMAB.setPhThreshold(tp.phThreshold);
                if (tp.timeWindowSize != -1)
                    DMAB.setTimeWindow((int) tp.timeWindowSize);
                if (tp.phTolerance != -1)
                    DMAB.setPhTolerance(tp.phTolerance);
            }
            // Update scheme
            if (tp.rewardpenaltyupdscheme) {
                Learning.setUpdScheme(Learning.REWARD_PENALTY_UPD);
            } else if (tp.rewardinactionupdscheme) {
                Learning.setUpdScheme(Learning.REWARD_INACTION_UPD);
            } else if (tp.rewardepsilonpenaltyupdscheme) {
                Learning.setUpdScheme(Learning.REWARD_EPSILON_PENALTY_UPD);
            }
            Learning.setIsUseUpdAlpha(tp.isUseUpdAlpha);
            Learning.init();
            Constants.setUseOnlineLearning(true);
            // Learning measure
            if (tp.fitnessmeasure) {
                Learning.setMeasure(Learning.FITNESS_MEASURE);
                Constants.EX_REW = Constants.DELTA_EX_REW;
                Constants.EI_REW = Constants.DELTA_EI_REW;
            } else if (tp.improvemeasure) {
                Learning.setMeasure(Learning.IMPROVEMENT_MEASURE);
                Constants.EX_REW = Constants.IMP_COUNT_EX_REW;
                Constants.EI_REW = Constants.IMP_COUNT_EI_REW;
            } else if (tp.foundbestmeasure) {
//                Learning.setMeasure(Learning.FOUND_BEST_MEASURE); // TODO: Implement (for onlearn, mixlearn)
                Constants.EX_REW = Constants.FOUND_BEST_EX_REW;
                Constants.EI_REW = Constants.FOUND_BEST_EI_REW;
            }
            // Reward method
            if (tp.immediatereward)
                Learning.setDelayedReward(false);
            else if (tp.delayedreward)
                Learning.setDelayedReward(true);
        } else {
            Constants.setUseOnlineLearning(false);
        }
        // Population evaluation
        if (tp.tnmtpopeval) {
            popEvalSize = tnmtSize;
        } else {
            popEvalSize = popSize;
        }
        // Tabu mechanism
        if (tp.tabuheu) {
            TabuHeuMechanism.setMethod(TabuHeuMechanism.HSIAO_VNSTW_TABU_HEU);
            TabuHeuMechanism.init(LowLevelHeuristics.getChromosomeLlhPool().size());
        } else if (tp.notabu) {
            TabuHeuMechanism.setMethod(TabuHeuMechanism.NO_TABU_HEU);
            TabuSolnMechanism.setMethod(TabuSolnMechanism.NO_TABU_SOLN);
        }
        // Heuristic selection
        if (tp.rwsheu) {
            Learning.init();
            HeuristicSelection.setMethod(HeuristicSelection.RWS_HEU_SEL);
        } else if (tp.tnmtheu) {
            Learning.init();
            HeuristicSelection.setMethod(HeuristicSelection.TNMT_HEU_SEL);
            Constants.setTnmtSize(tnmtSize);
        } else if (tp.rndheu) {
            HeuristicSelection.setMethod(HeuristicSelection.RND_HEU_SEL);
        }
        // Mutation heuristic selection
        if (tp.dmabmx || tp.mdpdmabmx) {
            MutationHeuristicSelection.setMethod(SuperHeuristicSelection.GREEDY_HEU_SEL);
        } else if (tp.mdprlmx) {
            MutationHeuristicSelection.setMethod(SuperHeuristicSelection.RWS_HEU_SEL);
        } else if (tp.rndmx) {
            MutationHeuristicSelection.setMethod(SuperHeuristicSelection.RND_HEU_SEL);
        }
        // Mx diversity
        if (tp.mxdiversity) {
            MxDiversity.enable();
            MxDiversity.init(noOfHeuristics);
        } else {
            MxDiversity.disable();
        }
        // Search stage
        if (tp.adaptstage) {
            Constants.setSearchStage(INIT_SEARCH_STAGE);
        } else if (tp.explorationstage) {
            Constants.setSearchStage(Constants.EXPLORATION_STAGE);
        } else if (tp.nostage) {
            Constants.resetSearchStage();
        } else {
            Constants.resetSearchStage();
        }
        // Move acceptance
        if (tp.stochasticaccept) {
            MoveAcceptance.setMethod(MoveAcceptance.KSATS_SA_MA);
        } else if (tp.thresholdaccept) {
            MoveAcceptance.setMethod(MoveAcceptance.OI_THRESHOLD_MA);
            MoveAcceptance.setIterThreshold(maxNonImprovIter);
        } else if (tp.basicaccept) {
            MoveAcceptance.setMethod(MoveAcceptance.IMPROVING_EQUAL_MA);
        } else if (tp.allaccept) {
            MoveAcceptance.setMethod(MoveAcceptance.ALL_MOVES_MA);
        }
        // Restart mechanism
        if (tp.thresholdrestart) {
            RestartMechanism.setMethod(RestartMechanism.THRESHOLD_RESTART);
            RestartMechanism.setTrigger(RestartMechanism.PERT_BEST_TRIGGER);
        } else if (tp.stochasticrestart) {
            RestartMechanism.setMethod(RestartMechanism.STOCHASTIC_RESTART);
            RestartMechanism.setTrigger(RestartMechanism.PERT_BEST_TRIGGER);
        }
        // Restart condition
        if (tp.restartbytime) {
            RestartMechanism.setMethod(RestartMechanism.TIME_RESTART);
        } else if (tp.restartbyiter) {
            RestartMechanism.setMethod(RestartMechanism.ITER_RESTART);
        } else if (tp.restartbyfitness) {
            RestartMechanism.setMethod(RestartMechanism.FITNESS_RESTART);
        }
        // Restart method
        if (tp.reinittorestart) {
            RestartMechanism.setTrigger(RestartMechanism.REINIT_TRIGGER);
        } else if (tp.pertbesttorestart) {
            RestartMechanism.setTrigger(RestartMechanism.PERT_BEST_TRIGGER);
        } else if (tp.pertcurtorestart) {
            RestartMechanism.setTrigger(RestartMechanism.PERT_CUR_TRIGGER);
        }
        // Heuristic parameters
        if (tp.dynparams) {
            HFHeuristicParams.setMethod(HFHeuristicParams.DYNAMIC_PARAMS);
        } else if (tp.adaptparams) {
            HFHeuristicParams.setMethod(HFHeuristicParams.ADAPTIVE_PARAMS);
        } else if (tp.staticparams) {
            HFHeuristicParams.setMethod(HFHeuristicParams.STATIC_PARAMS);
        } else if (tp.selfadaptparams) {
            HFHeuristicParams.setMethod(HFHeuristicParams.SELF_ADAPT_PARAMS);
        } else if (tp.dmabparams) {
            HFHeuristicParams.setMethod(HFHeuristicParams.DMAB_PARAMS);
            // DMAB parameters
            DMAB.resetConstants();
            if (tp.scalingFactor != -1) {
                DMAB.setScalingFactor((int) tp.scalingFactor);
                DMAB.setExplorationScalingFactor((int) tp.scalingFactor);
                DMAB.setExploitationScalingFactor((int) tp.scalingFactor);
            }
            if (tp.phThreshold != -1)
                DMAB.setPhThreshold(tp.phThreshold);
            if (tp.timeWindowSize != -1)
                DMAB.setTimeWindow((int) tp.timeWindowSize);
            if (tp.phTolerance != -1)
                DMAB.setPhTolerance(tp.phTolerance);
        }
        HFHeuristicParams.init(problem);
        // Current solutions
        if (tp.multicursoln || tp.mixcursoln) {
            curSolnPopSize = 6;
        } else {
            curSolnPopSize = 1;
        }
        // Crossover solutions
        if (tp.singlecxsoln) {
            cxSolnPopSize = 1;
        } else if (tp.multicxsoln) {
            cxSolnPopSize = 5;
        }
        if (tp.hillclimbls) {
            HFUtil.setHillClimbLS(true);
        }
        if (tp.nolocalsearchphase)
            chLn = LowLevelHeuristics.getChromosomeLlhPool().size();
    }

    private void selectCurSoln(GenRecord grec) {
        if (tp.mixcursoln) {
            if (getElapsedTime() > (getTimeLimit() / 50)) {
                HFUtil.reduceCurSolnPop(problem);
            }
        }
//        if (tp.multicursoln || tp.mixcursoln) {
        curSolnIdx = HFUtil.getCurSoln(problem, tnmtSize, grec);
        problem.copySolution(curSolnIdx, CUR_SOLN_POS);
        curObjFnVal = solutions[CUR_SOLN_POS] = problem.getFunctionValue(CUR_SOLN_POS);
        if (curObjFnVal < bestObjFnVal) {
            problem.copySolution(CUR_SOLN_POS, BEST_SOLN_POS);
            bestObjFnVal = solutions[BEST_SOLN_POS] = curObjFnVal;
        }
        if (!TabuSolnMechanism.check(CUR_SOLN_POS, curObjFnVal)) {
            TabuSolnMechanism.add(CUR_SOLN_POS, curObjFnVal);
        }
//        }
    }

    private void singlepoint(int origin) {
        LoopOutput.println("Mutation");
        SinglePointRecord sprec = new SinglePointRecord(singleSoln.copy());
        OffspringRecord orec = new OffspringRecord();
        GA.mutateUniform(singleSoln, mxRate, orec);
        MxDiversity.isDuplicateCh(singleSoln);
        ApplicationRecord apprec = new ApplicationRecord(singleSoln);
        apply(singleSoln, origin, SINGLE_SOLN_POS, apprec);
        sprec.setOffspringRecord(orec);
        sprec.setApplicationRecord(apprec);
        if (hasTimeExpired())
            return;
        sprec.setMutatedCH(singleSoln.copy());
        grec.setSinglePoint(sprec);
    }

    private void tnmtpopeval() {
        OffspringRecord offrec = new OffspringRecord();
        offspring = generateOffspring(population, offrec);
        for (int i = 0; i < offspring.size(); i++) {
            HeuristicSequence ch = offspring.get(i);
            ApplicationRecord apprec = new ApplicationRecord(ch);
//            apply(ch, CUR_SOLN_POS, OFFSPRING_OFFSET + i, apprec);
            offrec.addOffspring(apprec);
        }
        LoopOutput.println("Offspring");
        for (HeuristicSequence ch : offspring) {
            LoopOutput.println("\t" + ch.getHeuristicSequence() + " " + ch.getFitness());
        }
        grec.setOffspring(offrec);

        List<HeuristicSequence> combinedPop = PopulationManager.clonePopulation(population);
        combinedPop.addAll(offspring);
        for (int i = 0; i < combinedPop.size(); i++) {
            combinedPop.get(i).setId(i + 1);
        }

        for (int i = 0; i < popSize; i++) {
            TnmtEvalRecord tnmtrec = new TnmtEvalRecord(i + 1);
            tnmtrec.setCurObjFnVal(curObjFnVal);
            List<HeuristicSequence> tournamentCHs = new ArrayList<>();
            List<HeuristicSequence> popClone = new ArrayList<>(combinedPop);
            for (int j = 0; j < popClone.size(); j++) {
                popClone.get(j).setId(j + 1);
            }
            HeuristicSequence candidateCH = null;
            int candidatePos = -1;
            double candidateFitness = Double.POSITIVE_INFINITY; // minimization
            for (int j = 0; j < tnmtSize; j++) {
                HeuristicSequence ch = GA.selectRndChromosome(popClone);

                Iterator<HeuristicSequence> itr = popClone.iterator();
                while (itr.hasNext()) {
                    HeuristicSequence c = itr.next();
                    if (c.id == ch.id) {
                        itr.remove();
                        break;
                    }
                }

                tournamentCHs.add(ch);

                int tnmtPos = POP_EVAL_OFFSET + j;
                int ogPos = ch.getPos();
                ApplicationRecord apprec = new ApplicationRecord(ch);
                apply(ch, CUR_SOLN_POS, tnmtPos, apprec);
                ch.setPos(ogPos);
                tnmtrec.addParticipant(apprec);
                if (hasTimeExpired()) {
                    grec.addTnmtEvalRecord(tnmtrec);
                    return;
                }

                if (ch.getFitness() < candidateFitness) {
                    candidateFitness = ch.getFitness();
                    candidateCH = ch;
                    candidatePos = tnmtPos;
                }
            }

            Iterator<HeuristicSequence> itr = combinedPop.iterator();
            while (itr.hasNext()) {
                HeuristicSequence c = itr.next();
                if (c.id == candidateCH.id) {
                    itr.remove();
                    break;
                }
            }

            int popPos = POP_OFFSET + i;
            candidateCH.setIndex(i);
            candidateCH.setPos(popPos);
            population.set(i, candidateCH);
            problem.copySolution(candidatePos, popPos);
            solutions[popPos] = solutions[candidatePos];
            tnmtrec.setWinner(candidateCH);

            HFHeuristicParams.update(candidateFitness, curObjFnVal, bestObjFnVal);
            AcceptanceRecord accrec = acceptance(candidateCH);
            tnmtrec.setAcceptance(accrec);
            grec.addTnmtEvalRecord(tnmtrec);

        }
        LoopOutput.println("Updated population");
        for (HeuristicSequence ch : population) {
            LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
        }
    }

    private void allpopeval() {
        for (int i = 0; i < population.size(); i++) {
            HeuristicSequence ch = population.get(i);
            ApplicationRecord apprec = new ApplicationRecord(ch);
            apply(ch, CUR_SOLN_POS, POP_EVAL_OFFSET + i, apprec);
            if (Constants.IS_PRINT_GEN_RECORD)
                grec.addAppliedPopulation(apprec);
            if (hasTimeExpired())
                return;
        }
        LoopOutput.println("Applied population");
        for (HeuristicSequence ch : population) {
            LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
        }

        OffspringRecord offrec = new OffspringRecord();
        List<HeuristicSequence> offspring = generateOffspring(population, offrec);
        for (int i = 0; i < offspring.size(); i++) {
            HeuristicSequence ch = offspring.get(i);
//        problem.copySolution(ch.getPos(), OFFSPRING_OFFSET + i);
            ApplicationRecord apprec = new ApplicationRecord(ch);
            apply(ch, CUR_SOLN_POS, OFFSPRING_OFFSET + i, apprec);
            if (Constants.IS_PRINT_GEN_RECORD)
                offrec.addOffspring(apprec);
            if (hasTimeExpired())
                return;
        }
        LoopOutput.println("Offspring");
        for (HeuristicSequence ch : offspring) {
            LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
        }
        if (Constants.IS_PRINT_GEN_RECORD)
            grec.setOffspring(offrec);

        List<HeuristicSequence> combinedPop = new ArrayList<>();
        combinedPop.addAll(population);
        combinedPop.addAll(offspring);
        for (int i = 0; i < combinedPop.size(); i++) {
            combinedPop.get(i).setId(i + 1);
        }
        
//        population.clear();
        for (int i = 0; i < popSize; i++) {
            HeuristicSequence ch = GA.selectByTournament(combinedPop, tnmtSize);

            Iterator<HeuristicSequence> itr = combinedPop.iterator();
            while (itr.hasNext()) {
                HeuristicSequence c = itr.next();
                if (c.id == ch.id) {
                    itr.remove();
                    break;
                }
            }

            problem.copySolution(ch.getPos(), POP_OFFSET + i);
            ch.setPos(POP_OFFSET + i);
            population.set(i, ch);
            solutions[POP_OFFSET + i] = ch.getFitness();
        }
        LoopOutput.println("Updated population");
        for (HeuristicSequence ch : population) {
            LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
        }
        if (Constants.IS_PRINT_GEN_RECORD)
            grec.setUpdatedPopulation(population);
    }

    private double apply(HeuristicSequence ch, int origin, int dest, ApplicationRecord apprec) {
        return apply(ch, origin, dest, dest, apprec);
    }

    private double apply(HeuristicSequence ch, int origin, int dest, int pos, ApplicationRecord apprec) {
        LoopOutput.println("\t" + ch.getHeuristicSequence());
        solutions[pos] = HFUtil.applySequence(problem, ch, origin, dest, this, curObjFnVal, bestObjFnVal, apprec);
        if (tp.nolocalsearchphase)
            return solutions[pos];
        if (hasTimeExpired())
            return solutions[pos];
        if (tp.iterphase) {
            List<Integer> seq = ch.getHeuristicSequence();
            applyLS(dest, dest, pos, seq.get(seq.size() - 1), apprec);
            if (hasTimeExpired())
                return solutions[pos];
            ch.setFitness(solutions[pos]);
            ch.setPos(dest);
        }
        if (tp.delayedreward)
            Learning.updateDelayedReward(problem, ch.getFitness(), bestObjFnVal, apprec);
        return solutions[pos];
    }

    private double applyLS(int origin, int dest, int pos, int stateLLH, ApplicationRecord apprec) {
        if (tp.singlels)
            return solutions[pos] = HFUtil.applySingleLS(problem, origin, dest, stateLLH, this, curObjFnVal,
                    bestObjFnVal, apprec);
        else
            return solutions[pos] = HFUtil.applyMultiLS(problem, origin, dest, LS_TEMP_SOLN_POS, stateLLH, this, curObjFnVal,
                    bestObjFnVal, apprec);
    }

    private List<HeuristicSequence> generateOffspring(List<HeuristicSequence> population, OffspringRecord offrec) {
        LoopOutput.println("Generate offspring");
        List<HeuristicSequence> offspring = new ArrayList<>();

        if (noOfOffspring < 1)
            return offspring;

        // Selection
        List<HeuristicSequence> populationClone = PopulationManager.clonePopulation(population);
        HeuristicSequence parentA = GA.selectByTournament(populationClone, tnmtSize).copy();
        populationClone.remove(parentA);
        HeuristicSequence parentB = GA.selectByTournament(populationClone, tnmtSize).copy();
        parentA.resetIndex();
        parentB.resetIndex();
        LoopOutput.println("\tSelection");
        LoopOutput.println("\t\t" + parentA.getHeuristicSequence() + " " + parentA.getFitness());
        LoopOutput.println("\t\t" + parentB.getHeuristicSequence() + " " + parentB.getFitness());
        if (Constants.IS_PRINT_GEN_RECORD) {
            offrec.setParentA(parentA);
            offrec.setParentB(parentB);
        }

        // Crossover
        LoopOutput.println("\tCrossover");
        double rndCx = new Random().nextDouble();
        if (rndCx < cxRate) {
            offspring = GA.crossoverSinglePointV2(parentA, parentB, offrec);
            HeuristicSequence offspringA = offspring.get(0);
            HeuristicSequence offspringB = offspring.get(1);
            if (Constants.IS_PRINT_GEN_RECORD) {
                offrec.setCxA(offspringA);
                offrec.setCxB(offspringB);
            }
            LoopOutput.println("\t\t" + offspringA.getHeuristicSequence() + " " + offspringA.getFitness());
            LoopOutput.println("\t\t" + offspringB.getHeuristicSequence() + " " + offspringB.getFitness());
        } else {
            LoopOutput.println("-");
            offspring.add(parentA);
            offspring.add(parentB);
        }

        // Mutation
        LoopOutput.println("\tMutation");
        for (HeuristicSequence ch : offspring) {
            do {
                GA.mutateUniform(ch, mxRate, offrec);
            } while (MxDiversity.isDuplicateCh(ch));
        }

        return offspring;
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
        if (candObjFnVal < curObjFnVal && !TabuSolnMechanism.check(candSolnPos, candObjFnVal)) {
            nonImprovingIter = 0;
            lastImprovingTime = System.currentTimeMillis();
        } else {
            nonImprovingIter++;
        }
        TabuHeuMechanism.addAllHF(problem, candidateCH.getHeuristicSequence(), candSolnPos, CUR_SOLN_POS);
        if (Constants.IS_PRINT_GEN_RECORD)
            addTabuHeuRecord(accrec);
        if (TabuSolnMechanism.check(candSolnPos, candObjFnVal)) {
            LoopOutput.println("===== isTabu =====");
            if (Constants.IS_PRINT_GEN_RECORD) {
                OutputStore.addAcceptance(OutputStore.isTabu);
                addTabuSolnRecord(accrec);
                accrec.setDecision(OutputStore.isTabu);
                accrec.setAcceptance(false);
            }
                return accrec;
        }
        double normElapsedTime = (double) getElapsedTime() / (double) getTimeLimit();
        double ksatsDenominator = 1 * (int) getElapsedTime();
        if (ksatsDenominator == 0)
            ksatsDenominator = 1;
        int ksatsNonImproveIterLimit = (int) (getTimeLimit() / ksatsDenominator);
        isAccepted = MoveAcceptance.check(curObjFnVal, candObjFnVal, bestObjFnVal, nonImprovingIter,
                normElapsedTime, ksatsNonImproveIterLimit);
        if (isAccepted) {
            problem.copySolution(candSolnPos, CUR_SOLN_POS);
            curObjFnVal = solutions[CUR_SOLN_POS] = candObjFnVal;
            if (candObjFnVal < bestObjFnVal) {
                problem.copySolution(candSolnPos, BEST_SOLN_POS);
                bestObjFnVal = solutions[BEST_SOLN_POS] = candObjFnVal; 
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
        TabuSolnMechanism.add(candSolnPos, candObjFnVal);
        if (Constants.IS_PRINT_GEN_RECORD) {
            addTabuSolnRecord(accrec);
            accrec.setDecision(acceptanceId);
            accrec.setAcceptance(isAccepted);
        }
        return accrec;
    }

    private void addTabuSolnRecord(AcceptanceRecord accrec) {
        TabuSolnRecord tsrec = new TabuSolnRecord();
        List<Double> tabuSolnList = TabuSolnMechanism.getTabuList();
        if (tabuSolnList != null)
            tsrec.setTabuSoln(tabuSolnList);
        accrec.setTabuSoln(tsrec);
    }

    private void addTabuHeuRecord(AcceptanceRecord accrec) {
        TabuHeuRecord threc = new TabuHeuRecord();
        List<Integer> tabuPool = TabuHeuMechanism.getTabuHeu(LowLevelHeuristics.getLlhPool());
        threc.setTabuHeu(tabuPool);
        accrec.setTabuHeu(threc);
    }

    private void switchStage() {
        if (!tp.adaptstage)
            return;
        int prevStage = Constants.getSearchStage();
        sameStageCount++;
        int nextStage;
        if (prevStage == Constants.EXPLOITATION_STAGE && nonImprovingIter > maxNonImprovOnSameStage
                && sameStageCount > maxNonImprovOnSameStage) {
            nextStage = Constants.EXPLORATION_STAGE;
            sameStageCount = 0;
        } else if (prevStage == Constants.EXPLORATION_STAGE && nonImprovingIter > maxNonImprovOnSameStage
                && sameStageCount > maxNonImprovOnSameStage) {
            nextStage = Constants.EXPLOITATION_STAGE;
            sameStageCount = 0;
        } else
            nextStage = prevStage;
        Constants.setSearchStage(nextStage);
    }

    private void restart() {
        if (!tp.norestart) {
            long nonImprovingTime = System.currentTimeMillis() - lastImprovingTime;
            boolean isRestart = RestartMechanism.check(nonImprovingIter, nonImprovingTime, curObjFnVal, bestObjFnVal);
            if (Constants.IS_PRINT_GEN_RECORD) {
                OutputStore.addRestart(isRestart ? 1 : 0);
                grec.setRestart(isRestart);
            }
            if (isRestart) {
                LoopOutput.println("Restart triggered!");
                HFUtil.triggerRestart(problem, CUR_SOLN_POS, BEST_SOLN_POS);
                if (hasTimeExpired())
                    return;
                curObjFnVal = solutions[CUR_SOLN_POS] = problem.getFunctionValue(CUR_SOLN_POS);
                nonImprovingIter = 0;
                lastImprovingTime = System.currentTimeMillis();
                if (!tp.nocxsoln) {
                    HFUtil.restartCxSolnPop(problem, BEST_SOLN_POS);
                }
                if (tp.multicursoln || tp.mixcursoln) {
                    HFUtil.restartCurSolnPop(problem, BEST_SOLN_POS);
                } else {
                	HFUtil.updateCurSolnPop(problem, curSolnIdx, CUR_SOLN_POS, tnmtSize, true);
                }
            }
        }
    }

    private void setAlgParams() {
        switch (Constants.PROFILE_INSTANCE) {
            case Constants.PROFILE_EASY_INSTANCE:
                popSize = 15;
                chLn = 3;
                break;
            case Constants.PROFILE_HARD_INSTANCE:
                popSize = 2;
                chLn = 2;
                break;
        }
    }
    
    // Inspired by EPH
    private void setGmxThreeProfileParams() {
        switch (Constants.PROFILE_INSTANCE) {
            case Constants.PROFILE_EASY_INSTANCE:
                popSize = 4;
                tp.tnmtpopeval = false;
                tp.singlels = false;
                break;
            case Constants.PROFILE_HARD_INSTANCE:
                popSize = 2;
                tp.tnmtpopeval = true;
                tp.singlels = true;
                break;
        }
    }
}
