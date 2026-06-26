package highlevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import entities.Credit;
import entities.CreditDMAB;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MasterPlan;
import entities.MutateChRecord;
import entities.MutationRecord;
import entities.OffspringRecord;
import lowlevel.LowLevelHeuristics;
import util.AppMath;
import util.AppUtil;
import util.Constants;
import util.ObjectiveValueCalculator;
import util.OutputStore;

public class GA {
	private static final int SELECT_LLH_RND = 1;
	private static final int SELECT_LLH_DMAB = 2;
	private static int SELECT_LLH = SELECT_LLH_DMAB;

	public static final int TWO_PT_CX_MIN_LN = 3;

	public static List<HeuristicSequence> generateOffspring(List<HeuristicSequence> population) {
		List<HeuristicSequence> children = new ArrayList<>();

		// Selection
		HeuristicSequence parentA = selectRndChromosome(population).copy();
		HeuristicSequence parentB = selectRndChromosome(population).copy();

		// Crossover
		double rndCx = Math.random();
		if (rndCx < BasicGAHH.CX_RATE) {
			children = crossoverSinglePoint(parentA, parentB);
		} else {
			children.add(parentA);
			children.add(parentB);
		}

		// Mutation
		double rndMx = Math.random();
		if (rndMx < BasicGAHH.MX_RATE) {
			for (HeuristicSequence seq : children) {
				mutate1RndGuided(seq);
			}
		}

		return children;
	}

	public static HeuristicSequence selectRndChromosome(List<HeuristicSequence> population) {
		int rndIdx = AppMath.getRandomNumber(0, population.size());
//		System.out.print(rndIdx + " - ");
//		LoopOutput.print(rndIdx + "/" + (rndIdx + 1) + " - ");
		return population.get(rndIdx);
	}

	public static HeuristicSequence selectByTournament(List<HeuristicSequence> population, int tournamentSize) {
		try {
			if (population.isEmpty())
				throw new Exception("Error selecting individual! Population is empty");
		} catch (Exception e) {
			System.err.println(e.getMessage());
//            System.exit(1);
		}

		if (population.size() == 1)
			return population.get(0);

		List<HeuristicSequence> populationClone = PopulationManager.clonePopulation(population);

		List<HeuristicSequence> tournamentSelectedCHs = new ArrayList<>();
		for (int j = 0; j < tournamentSize; j++) {
			int rndIdx = AppMath.getRandomNumber(0, populationClone.size());
			tournamentSelectedCHs.add(populationClone.get(rndIdx));
			populationClone.remove(rndIdx);
		}

		List<HeuristicSequence> equalFitnessCH = new ArrayList<>();
		HeuristicSequence tournamentBestCH = null;
		for (HeuristicSequence ch : tournamentSelectedCHs) {
			if (tournamentBestCH == null) {
				tournamentBestCH = ch;
				continue;
			}

			if (ch.getFitness() < tournamentBestCH.getFitness()) { // minimization
				tournamentBestCH = ch;
				equalFitnessCH.clear();
				equalFitnessCH.add(ch);
			} else if (ch.getFitness() == tournamentBestCH.getFitness()) {
				equalFitnessCH.add(ch);
			}
		}
		if (!equalFitnessCH.isEmpty()) {
			int rndIdx = AppUtil.getRandomNumber(0, equalFitnessCH.size());
			tournamentBestCH = equalFitnessCH.get(rndIdx);
		}

		return tournamentBestCH;
	}

	public static List<HeuristicSequence> crossoverSinglePoint(HeuristicSequence parentA, HeuristicSequence parentB,
			boolean isSamePoint) {
		int rndCxPointA = AppMath.getRandomNumber(1, parentA.getHeuristicSequence().size());
		int rndCxPointB = rndCxPointA;
		if (!isSamePoint)
			rndCxPointB = AppMath.getRandomNumber(1, parentB.getHeuristicSequence().size());

		List<Integer> parentA1 = parentA.getHeuristicSequence().subList(0, rndCxPointA);
		List<Integer> parentA2 = parentA.getHeuristicSequence().subList(rndCxPointA,
				parentA.getHeuristicSequence().size());

		List<Integer> parentB1 = parentB.getHeuristicSequence().subList(0, rndCxPointB);
		List<Integer> parentB2 = parentB.getHeuristicSequence().subList(rndCxPointB,
				parentB.getHeuristicSequence().size());

		System.out.println("CX");
		System.out.print(parentA1 + " ");
		System.out.println(parentA2);
		System.out.print(parentB1 + " ");
		System.out.println(parentB2);
		LoopOutput.println("CX");
		LoopOutput.print(parentA1 + " ");
		LoopOutput.println(parentA2);
		LoopOutput.print(parentB1 + " ");
		LoopOutput.println(parentB2);

		HeuristicSequence childA = new HeuristicSequence();
		for (Integer s : parentA1) {
			childA.addSequence(s);
		}
		for (Integer s : parentB2) {
			childA.addSequence(s);
		}

		HeuristicSequence childB = new HeuristicSequence();
		for (Integer s : parentB1) {
			childB.addSequence(s);
		}
		for (Integer s : parentA2) {
			childB.addSequence(s);
		}

//      // Randomly choose one offspring
//      int rndIdx = AppMath.getRandomNumber(0, 1);
//      return rndIdx != 0 ? childA : childB;

		List<HeuristicSequence> children = new ArrayList<>();
		children.add(childA);
		children.add(childB);

		PopulationManager.printChromosome(childA);
		PopulationManager.printChromosome(childB);

		return children;
	}

	public static List<HeuristicSequence> crossoverSinglePoint(HeuristicSequence parentA, HeuristicSequence parentB) {
		return crossoverSinglePoint(parentA, parentB, false);
	}

	public static List<HeuristicSequence> crossoverSinglePointV2(HeuristicSequence parentA, HeuristicSequence parentB) {
		return crossoverSinglePointV2(parentA, parentB, null);
	}

	public static List<HeuristicSequence> crossoverSinglePointV2(HeuristicSequence parentA, HeuristicSequence parentB,
			OffspringRecord offrec) {
		List<HeuristicSequence> offspring = new ArrayList<>();
		List<Integer> seqA = new ArrayList<>(parentA.getHeuristicSequence());
		List<Integer> seqB = new ArrayList<>(parentB.getHeuristicSequence());
		int cxPointA = AppUtil.getRandomNumber(1, seqA.size());
		int cxPointB = AppUtil.getRandomNumber(1, seqB.size());
		if (offrec != null && Constants.IS_PRINT_GEN_RECORD) {
			offrec.setCxPointA(cxPointA);
			offrec.setCxPointB(cxPointB);
		}
		List<Integer> subseqA1 = seqA.subList(0, cxPointA);
		List<Integer> subseqA2 = seqA.subList(cxPointA, seqA.size());
		List<Integer> subseqB1 = seqB.subList(0, cxPointB);
		List<Integer> subseqB2 = seqB.subList(cxPointB, seqB.size());
		List<Integer> newSeqA = new ArrayList<>();
		newSeqA.addAll(subseqA1);
		newSeqA.addAll(subseqB2);
		parentA.clearSequence();
		parentA.setHeuristicSequence(newSeqA);
		List<Integer> newSeqB = new ArrayList<>();
		newSeqB.addAll(subseqB1);
		newSeqB.addAll(subseqA2);
		parentB.clearSequence();
		parentB.setHeuristicSequence(newSeqB);
		if (HFHeuristicParams.IS_SELF_ADAPTIVE) {
			double dosA = parentA.getDOS();
			double imA = parentA.getIM();
			parentA.setDOS(parentB.getDOS());
			parentA.setIM(parentB.getIM());
			parentB.setDOS(dosA);
			parentB.setIM(imA);
		}
		offspring.add(parentA);
		offspring.add(parentB);
		return offspring;
	}

	public static HeuristicSequence crossoverUniform(HeuristicSequence parentA, HeuristicSequence parentB) {
		int chromosomeLength = 0;
		List<Integer> parentSeqA = parentA.getHeuristicSequence();
		List<Integer> parentSeqB = parentB.getHeuristicSequence();

		if (parentSeqA.size() == parentSeqB.size()) {
			chromosomeLength = parentSeqA.size();
		}

		HeuristicSequence child = new HeuristicSequence();
		for (int i = 0; i < chromosomeLength; i++) {
			boolean isGetFromA = new Random().nextBoolean();

			child.addSequence(isGetFromA ? parentSeqA.get(i) : parentSeqB.get(i));
		}
		return child;
	}

	/**
	 * Exchange the middle part of a two point crossover Point 1 must be before
	 * point 2
	 * 
	 * @param parentA
	 * @param parentB
	 * @param pointA1
	 * @param pointA2
	 * @param pointB1
	 * @param pointB2
	 * @return
	 */
	public static List<HeuristicSequence> crossoverTwoPoint(HeuristicSequence parentA, HeuristicSequence parentB,
			int pointA1, int pointA2, int pointB1, int pointB2) {
		List<Integer> seqA = parentA.getHeuristicSequence();
		List<Integer> seqB = parentB.getHeuristicSequence();

		List<Integer> parentA1 = seqA.subList(0, pointA1);
		List<Integer> parentA2 = seqA.subList(pointA1, pointA2 + 1);
		List<Integer> parentA3 = seqA.subList(pointA2 + 1, seqA.size());

		List<Integer> parentB1 = seqB.subList(0, pointB1);
		List<Integer> parentB2 = seqB.subList(pointB1, pointB2 + 1);
		List<Integer> parentB3 = seqB.subList(pointB2 + 1, seqB.size());

		HeuristicSequence childA = new HeuristicSequence();
		for (Integer s : parentA1) {
			childA.addSequence(s);
		}
		for (Integer s : parentB2) {
			childA.addSequence(s);
		}
		for (Integer s : parentA3) {
			childA.addSequence(s);
		}

		HeuristicSequence childB = new HeuristicSequence();
		for (Integer s : parentB1) {
			childB.addSequence(s);
		}
		for (Integer s : parentA2) {
			childB.addSequence(s);
		}
		for (Integer s : parentB3) {
			childB.addSequence(s);
		}

		List<HeuristicSequence> children = new ArrayList<>();
		children.add(childA);
		children.add(childB);

		return children;
	}

	public static List<HeuristicSequence> crossoverBestBest(HeuristicSequence parentA, HeuristicSequence parentB,
			MasterPlan domainSoln) {
		List<Integer> bestSeqIdxA = getBestCutPoints(parentA, domainSoln);
		if (bestSeqIdxA.isEmpty())
			return new ArrayList<>();

		List<Integer> bestSeqIdxB = getBestCutPoints(parentB, domainSoln);
		if (bestSeqIdxB.isEmpty())
			return new ArrayList<>();

		int idxStartA = bestSeqIdxA.get(0);
		int idxEndA = bestSeqIdxA.get(bestSeqIdxA.size() - 1);

		int idxStartB = bestSeqIdxB.get(0);
		int idxEndB = bestSeqIdxB.get(bestSeqIdxB.size() - 1);

		return crossoverTwoPoint(parentA, parentB, idxStartA, idxEndA, idxStartB, idxEndB);
	}

	private static List<Integer> getBestCutPoints(HeuristicSequence chromosome, MasterPlan domainSoln) {
		boolean isSelectNonImproving = false;
		return getCutPoints(chromosome, domainSoln, isSelectNonImproving);
	}

	private static List<Integer> getWorstCutPoints(HeuristicSequence chromosome, MasterPlan domainSoln) {
		boolean isSelectNonImproving = true;
		return getCutPoints(chromosome, domainSoln, isSelectNonImproving);
	}

	private static List<Integer> getCutPoints(HeuristicSequence chromosome, MasterPlan domainSoln,
			boolean isSelectNonImproving) {
		List<Integer> seq = chromosome.getHeuristicSequence();
		MasterPlan mss = domainSoln.copy();

		Map<List<Integer>, Double> candidateSeq = new HashMap<>();

		List<Integer> curSeqIdx = new ArrayList<>();
		double cumulativeFitDiff = 0;
		for (int i = 0; i < seq.size(); i++) {
			MasterPlan mssBefore = mss.copy();

			mss = LowLevelHeuristics.applyLLH(mss, seq.get(i));
			double fitnessDifference = mss.getObjectiveValue() - mssBefore.getObjectiveValue();
			boolean isContinueSeq = isSelectNonImproving ? fitnessDifference >= 0 : fitnessDifference < 0;
			if (isContinueSeq) {
				curSeqIdx.add(i);
				cumulativeFitDiff += fitnessDifference;
			} else if (!curSeqIdx.isEmpty()) {
				List<Integer> seqIndices = new ArrayList<>();
				for (Integer idx : curSeqIdx) {
					seqIndices.add(idx);
				}

				candidateSeq.put(seqIndices, cumulativeFitDiff);
				curSeqIdx.clear();
				cumulativeFitDiff = 0;
			}
		}

		if (candidateSeq.isEmpty())
			return new ArrayList<>();

		Map.Entry<List<Integer>, Double> selectedEntry = null;
		for (Map.Entry<List<Integer>, Double> entry : candidateSeq.entrySet()) {
			if (selectedEntry == null)
				selectedEntry = entry;

			boolean isAcceptEntry = isSelectNonImproving ? entry.getValue() > selectedEntry.getValue()
					: entry.getValue() < selectedEntry.getValue();
			if (isAcceptEntry)
				selectedEntry = entry;
		}

		return selectedEntry.getKey();
	}

	public static List<HeuristicSequence> crossoverTwoPointRnd(HeuristicSequence parentA, HeuristicSequence parentB) {
		if (parentA.getChromosomeLength() < TWO_PT_CX_MIN_LN || parentB.getChromosomeLength() < TWO_PT_CX_MIN_LN) {
			return new ArrayList<>();
		}

		List<Integer> numbersA = new ArrayList<>();
		for (int i = 0; i < parentA.getHeuristicSequence().size(); i++) {
			numbersA.add(i);
		}
		int idxA1 = AppMath.getRandomNumber(0, numbersA.size());
		int rndPointA1 = numbersA.get(idxA1);
		numbersA.remove(idxA1);
		int rndPointA2 = numbersA.get(AppMath.getRandomNumber(0, numbersA.size()));

//        int rndPointA1 = AppMath.getRandomNumber(0, parentA.getHeuristicSequence().size());
//        int rndPointA2 = rndPointA1;
//        while (rndPointA2 == rndPointA1 && parentA.getHeuristicSequence().size() > 1) {
//            rndPointA2 = AppMath.getRandomNumber(0, parentA.getHeuristicSequence().size());
//        }

		int pointA1 = rndPointA1 < rndPointA2 ? rndPointA1 : rndPointA2;
		int pointA2 = rndPointA1 < rndPointA2 ? rndPointA2 : rndPointA1;

		List<Integer> numbersB = new ArrayList<>();
		for (int i = 0; i < parentB.getHeuristicSequence().size(); i++) {
			numbersB.add(i);
		}
		int idxB1 = AppMath.getRandomNumber(0, numbersB.size());
		int rndPointB1 = numbersB.get(idxB1);
		numbersB.remove(idxB1);
		int rndPointB2 = numbersB.get(AppMath.getRandomNumber(0, numbersB.size()));

//        int rndPointB1 = AppMath.getRandomNumber(0, parentB.getHeuristicSequence().size());
//        int rndPointB2 = rndPointB1;
//        while (rndPointB2 == rndPointB1 && parentB.getHeuristicSequence().size() > 1) {
//            rndPointB2 = AppMath.getRandomNumber(0, parentB.getHeuristicSequence().size());
//        }

		int pointB1 = rndPointB1 < rndPointB2 ? rndPointB1 : rndPointB2;
		int pointB2 = rndPointB1 < rndPointB2 ? rndPointB2 : rndPointB1;

		return crossoverTwoPoint(parentA, parentB, pointA1, pointA2, pointB1, pointB2);
	}

	public static void mutate1RndGuided(HeuristicSequence chromosome) {
		// @TODO: GMX
		int rndIdx = AppMath.getRandomNumber(0, chromosome.getHeuristicSequence().size());
		chromosome.replaceSequence(getLLH(true), rndIdx);
	}

	public static void mutateNRndGuided(HeuristicSequence chromosome, int n) {
		for (int i = 0; i < n; i++) {
			int rndIdx = AppMath.getRandomNumber(0, chromosome.getHeuristicSequence().size()); // @TODO: Handle to not
																								// select the same index
			chromosome.replaceSequence(getLLH(true), rndIdx);
		}
	}

	public static void mutateNRnd(HeuristicSequence chromosome, int n) {
	    LoopOutput.println("\t\t" + chromosome.getHeuristicSequence() + " " + chromosome.getFitness());
	    List<Integer> indices = new ArrayList<>();
		for (int i = 0; i < chromosome.getChromosomeLength(); i++) {
			indices.add(i);
		}

		for (int i = 0; i < n; i++) {
			int rndIdx = AppMath.getRandomNumber(0, indices.size());
			int llh = getLLH(false);
			LoopOutput.println("\t\t\t" + chromosome.getHeuristicSequence().get(rndIdx) + " -> " + llh);
			chromosome.replaceSequence(llh, rndIdx);

			indices.remove(rndIdx);
		}
	}

	public static void mutateAllProbAllRnd(HeuristicSequence chromosome, double mxRate, List<Integer> llhUsages) {
	    LoopOutput.println("\t\t" + chromosome.getHeuristicSequence() + " " + chromosome.getFitness());
        List<Integer> sequence = chromosome.getHeuristicSequence();
		for (int i = 0; i < sequence.size(); i++) {
			double rndMx = Math.random();
			if (rndMx < mxRate) {
				int llhSelected = getLLH(false);
                LoopOutput.println("\t\t\t" + sequence.get(i) + " -> " + llhSelected);
				chromosome.replaceSequence(llhSelected, i);
				llhUsages.add(llhSelected);
			} else {
                LoopOutput.println("\t\t\t-");
            }
		}
	}

	public static void mutateNoDMAB(HeuristicSequence chromosome, double mxRate, MasterPlan domainSoln,
			boolean isUseClassifiedLLHs, List<Integer> llhUsages) {
		MasterPlan domainSolnClone = domainSoln.copy();
		List<Integer> sequence = chromosome.getHeuristicSequence();

		System.out.print(domainSolnClone.getObjectiveValue() + " .. ");
		LoopOutput.print(domainSolnClone.getObjectiveValue() + " .. ");
		for (int i = 0; i < sequence.size(); i++) {
			double rndMx = Math.random();
			boolean isMutationOccur = rndMx < mxRate;
			if (isMutationOccur) {
				int llhSelected = getLLH(isUseClassifiedLLHs);
				chromosome.replaceSequence(llhSelected, i);
				llhUsages.add(llhSelected);
			}

			// Apply the operator
			int llhId = sequence.get(i);
			domainSolnClone = LowLevelHeuristics.applyLLH(domainSolnClone, llhId);

			System.out.print(ObjectiveValueCalculator.calculateObjVal(domainSolnClone) + " (" + llhId + ") .. ");
			LoopOutput.print(ObjectiveValueCalculator.calculateObjVal(domainSolnClone) + " (" + llhId + ") .. ");
		}
		System.out.println();
		LoopOutput.println("");

		double mssObjVal = ObjectiveValueCalculator.calculateObjVal(domainSolnClone);
		domainSolnClone.setObjectiveValue(mssObjVal);

		chromosome.setMasterPlan(domainSolnClone);
		chromosome.setFitness(mssObjVal);
	}

	public static void mutateSingleListDMAB(HeuristicSequence chromosome, double mxRate, MasterPlan domainSoln,
			boolean isUseClassifiedLLHs, List<Integer> llhUsages) {
		MasterPlan domainSolnClone = domainSoln.copy();
		List<Integer> sequence = chromosome.getHeuristicSequence();

		List<Integer> llhPool = isUseClassifiedLLHs
				? Constants.getSearchStage() == Constants.EXPLORATION_STAGE ? LowLevelHeuristics.getExplorationPool()
						: LowLevelHeuristics.getExploitationPool()
				: LowLevelHeuristics.getLlhPool();

		System.out.print(domainSolnClone.getObjectiveValue() + " .. ");
		LoopOutput.print(domainSolnClone.getObjectiveValue() + " .. ");
		for (int i = 0; i < sequence.size(); i++) {
			MasterPlan solnBefore = domainSolnClone.copy();

			double rndMx = Math.random();
			boolean isMutationOccur = rndMx < mxRate;
			if (isMutationOccur) {
				int llhSelected = selectLlhByMaxSingleDMAB(llhPool);
				chromosome.replaceSequence(llhSelected, i);
				llhUsages.add(llhSelected);
			}

			// Apply the operator
			int actionLLH = sequence.get(i);
			domainSolnClone = LowLevelHeuristics.applyLLH(domainSolnClone, actionLLH);

			System.out.print(ObjectiveValueCalculator.calculateObjVal(domainSolnClone) + " (" + actionLLH + ") .. ");
			LoopOutput.print(ObjectiveValueCalculator.calculateObjVal(domainSolnClone) + " (" + actionLLH + ") .. ");

			if (isMutationOccur) {
				SingleListDMAB.updateDmabReward(actionLLH, solnBefore, domainSolnClone);
			}
		}
		System.out.println();
		LoopOutput.println("");

		double mssObjVal = ObjectiveValueCalculator.calculateObjVal(domainSolnClone);
		domainSolnClone.setObjectiveValue(mssObjVal);

		chromosome.setMasterPlan(domainSolnClone);
		chromosome.setFitness(mssObjVal);
	}

	public static void mutateMultiListDMAB(HeuristicSequence chromosome, double mxRate, MasterPlan domainSoln,
			boolean isUseClassifiedLLHs, List<Integer> llhUsages) {
		MasterPlan domainSolnClone = domainSoln.copy();
		List<Integer> sequence = chromosome.getHeuristicSequence();

		List<Integer> llhPool = isUseClassifiedLLHs
				? Constants.getSearchStage() == Constants.EXPLORATION_STAGE ? LowLevelHeuristics.getExplorationPool()
						: LowLevelHeuristics.getExploitationPool()
				: LowLevelHeuristics.getLlhPool();

		System.out.print(domainSolnClone.getObjectiveValue() + " .. ");
		LoopOutput.print(domainSolnClone.getObjectiveValue() + " .. ");
		for (int i = 0; i < sequence.size(); i++) {
			MasterPlan solnBefore = domainSolnClone.copy();

			int stateLLH = -1;
			double rndMx = Math.random();
			boolean isMutationOccur = rndMx < mxRate;
			if (isMutationOccur) {
				if (i == 0)
//                    stateLLH = llhPool.get(AppMath.getRandomNumber(0, llhPool.size()));
					stateLLH = LowLevelHeuristics.getLlhPool().size();
				else
					stateLLH = sequence.get(i - 1);

				// System.out.println("----------------------- Select ---------------------");
				// MultiListDMAB.printDMAB(stateLLH);
				// System.out.println("---------------------------------------------");

				int llhSelected = selectLlhByMaxMultiDMAB(stateLLH, llhPool);
				chromosome.replaceSequence(llhSelected, i);
				llhUsages.add(llhSelected);
			}

			// Apply the operator
			int actionLLH = sequence.get(i);
			domainSolnClone = LowLevelHeuristics.applyLLH(domainSolnClone, actionLLH);

			double objFnVal = ObjectiveValueCalculator.calculateObjVal(domainSolnClone);
			System.out.print(objFnVal + " (" + actionLLH + ") .. ");
			LoopOutput.print(objFnVal + " (" + actionLLH + ") .. ");

			if (isMutationOccur) {
				MultiListDMAB.updateDmabReward(stateLLH, actionLLH, solnBefore, domainSolnClone);
				// System.out.println("----------------------- Update ---------------------");
				// MultiListDMAB.printDMAB(stateLLH);
				// System.out.println("---------------------------------------------");
			}
		}
		System.out.println();
		LoopOutput.println("");

		double mssObjVal = ObjectiveValueCalculator.calculateObjVal(domainSolnClone);
		domainSolnClone.setObjectiveValue(mssObjVal);

		chromosome.setMasterPlan(domainSolnClone);
		chromosome.setFitness(mssObjVal);
	}

	public static void mutateRemoveWorst(HeuristicSequence chromosome, int minLength, MasterPlan domainSoln) {
		List<Integer> worstSeqIdx = getWorstCutPoints(chromosome, domainSoln);

		if (!worstSeqIdx.isEmpty()) {
			Collections.sort(worstSeqIdx, Collections.reverseOrder());

			int chLength = chromosome.getChromosomeLength();
			int noOfGenesOverMinLength = chLength - minLength;
			int maxNoOfGenesToRemove = Math.min(worstSeqIdx.size(), noOfGenesOverMinLength);

			for (int i = 0; i < maxNoOfGenesToRemove; i++) {
				chromosome.removeSequence(worstSeqIdx.get(i));
			}
		}
	}

	public static void mutateRandomAdd(HeuristicSequence chromosome, int maxLength, int maxNoOfGenesToAdd) {
		int rndNoOfGenesToAdd = AppMath.getRandomNumber(0, maxNoOfGenesToAdd);
		int noOfGenesToMaxLength = maxLength - chromosome.getChromosomeLength();
		int noOfGenesToAdd = rndNoOfGenesToAdd > noOfGenesToMaxLength ? noOfGenesToMaxLength : rndNoOfGenesToAdd;

		for (int i = 0; i < noOfGenesToAdd; i++) {
			int llhId = getLLH(false);
			int idxToAddGene = AppMath.getRandomNumber(0, chromosome.getChromosomeLength());

			chromosome.addSequence(idxToAddGene, llhId);
		}
	}

	public static void mutateUniform(HeuristicSequence chromosome, double mxRate) {
		mutateUniform(chromosome, mxRate, null);
	}

	public static void mutateUniform(HeuristicSequence chromosome, double mxRate, OffspringRecord offrec) {
		LoopOutput.println("\t\t" + chromosome.getHeuristicSequence() + " " + chromosome.getFitness());
		List<Integer> pool = LowLevelHeuristics.getChromosomeLlhPool();
		List<Integer> sequence = chromosome.getHeuristicSequence();
		int stateLLH = LowLevelHeuristics.getLlhPool().size();
		MutateChRecord chrec = null;
		if (Constants.IS_PRINT_GEN_RECORD) 
			chrec = new MutateChRecord(chromosome);
		for (int i = 0; i < sequence.size(); i++) {
			double rndMx = new Random().nextDouble();
			boolean isMutated = rndMx < mxRate;
			MutationRecord mxrec = new MutationRecord(sequence.get(i));
			if (isMutated) {
				int llhSelected = MutationHeuristicSelection.select(pool, stateLLH, mxrec);
				if (Constants.IS_PRINT_GEN_RECORD) {
					mxrec.updateLlhRewards(Learning.getRewardList(stateLLH), pool);
					mxrec.setMutatedLLH(llhSelected);
					mxrec.updateUpdatedLlhRewards(Learning.getRewardList(stateLLH), Learning.getOtherStats(stateLLH), pool);
					OutputStore.addMxLLH(llhSelected);
				}
				LoopOutput.println("\t\t\t" + sequence.get(i) + " -> " + llhSelected);
				chromosome.replaceSequence(llhSelected, i);
				if (HFHeuristicParams.IS_SELF_ADAPTIVE)
					HFHeuristicParams.updateChParams(chromosome);
			} else {
				LoopOutput.println("\t\t\t-");
			}
			if (Constants.IS_PRINT_GEN_RECORD) {
				mxrec.setStateLLH(stateLLH);
				mxrec.setIsMutated(isMutated);
				chrec.addMxRecord(mxrec);
			}
			stateLLH = sequence.get(i);
		}
		if (offrec != null && Constants.IS_PRINT_GEN_RECORD) {
			chrec.setMutatedCH(chromosome);
			offrec.addMutation(chrec);
		}
	}

	public static int getLLH(boolean isUseClPool) {
		int llhID = -1;

		if (isUseClPool) {
			switch (Constants.getSearchStage()) {
			case Constants.EXPLORATION_STAGE:
				llhID = selectLlhByRand(LowLevelHeuristics.getExplorationPool());
				break;
			case Constants.EXPLOITATION_STAGE:
				llhID = selectLlhByRand(LowLevelHeuristics.getExploitationPool());
				break;
			default:
			}
		} else {
			llhID = selectLlhByRand(LowLevelHeuristics.getLlhPool());
		}

		if (llhID < 0) {
			System.err.println("Error! Failed to select LLH.");
			System.exit(1);
		}

		return llhID;
	}

//    private static int selectLLH(boolean isUseDMAB, List<Integer> pool) {
//        int llhID = -1;
//
//        if (isUseDMAB)
//            llhID = selectLlhByMaxSingleDMAB(pool);
//        else
//            llhID = selectLlhByRand(pool);
//
//        return llhID;
//    }

	// TODO: Refactor
	public static int selectLlhByRand(List<Integer> pool) {
		int rndIdxFromPool = AppMath.getRandomNumber(0, pool.size());
		return pool.get(rndIdxFromPool);
	}

	public static int selectLlhByMaxMultiDMAB(int stateLLH, List<Integer> pool) {
		DMAB d = MultiListDMAB.getDmabList(stateLLH);
		CreditDMAB crd = d.getMaxActionLLH(pool);
		int selectedActionLLH = crd.getActionLLH();
		return selectedActionLLH;
	}

	public static int selectLlhByMaxSingleDMAB(List<Integer> pool) {
		DMAB d = SingleListDMAB.getDMAB();
		CreditDMAB crd = d.getMaxActionLLH(pool);
		int selectedActionLLH = crd.getActionLLH();
		return selectedActionLLH;
	}
}
