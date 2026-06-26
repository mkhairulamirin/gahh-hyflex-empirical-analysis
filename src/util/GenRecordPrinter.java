
package util;

import java.util.List;
import java.util.Map;

import entities.AcceptanceRecord;
import entities.ApplicationRecord;
import entities.GenRecord;
import entities.HeuAppRecord;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MutateChRecord;
import entities.MutationRecord;
import entities.OffspringRecord;
import entities.SinglePointRecord;
import entities.TabuHeuRecord;
import entities.TabuSolnRecord;
import entities.TnmtEvalRecord;

public class GenRecordPrinter {
	static final boolean IS_SIMPLE_MODE = false;

	public static void print(List<GenRecord> genRecords, String bIdentifier, String rIdentifier, String name,
			String problem, int instance, String test) {
		LoopOutput.setupBatch(bIdentifier);
		LoopOutput.setupRun(rIdentifier, "genRecord " + name);
		LoopOutput.setupExtraDir(problem + "/" + instance + "/" + test + "/" + rIdentifier + "/");
		for (GenRecord gr : genRecords) {
			printGenRecord(gr);
		}
	}

	private static void printGenRecord(GenRecord r) {
		LoopOutput.println("Run:\t" + r.run);
		if (r.searchStage != -1)
			LoopOutput.println("\tSearch stage:\t" + r.searchStage);
		LoopOutput.println("\tCur soln pop:");
		for (int i = 0; i < r.curSolnPop.length; i++) {
			LoopOutput.println("\t\t" + r.curSolnPop[i]);
		}
		LoopOutput.println("\tCur obj fn val:\t" + r.curObjFnVal);
		LoopOutput.println("\tBest obj fn val:\t" + r.bestObjFnVal);
		if (!r.pop.isEmpty()) {
			LoopOutput.println("\tPopulation:");
			for (HeuristicSequence ch : r.pop) {
				LoopOutput.println("\t\t" + ch.getHeuristicSequence() + "\t" + ch.getFitness());
			}
		}
		if (r.offspring != null) {
			LoopOutput.println("\tOffspring: ");
			printOffspringRecord(r.offspring, "\t\t");
		}
		if (!r.updatedPop.isEmpty()) {
			LoopOutput.println("\tUpdated pop: ");
			for (HeuristicSequence ch : r.updatedPop) {
				LoopOutput.println("\t\t" + ch.getHeuristicSequence() + " " + ch.getFitness());
			}
		}
		if (r.singlePoint != null) {
			printSinglePointRecord(r.singlePoint);
		}
		if (!r.appliedPop.isEmpty()) {
			LoopOutput.println("\tApplied pop:");
			for (ApplicationRecord apprec : r.appliedPop) {
				printApplicationRecord(apprec, "\t\t");
			}
		}
		if (!r.tnmtEvalRec.isEmpty()) {
			LoopOutput.println("\tTnmt eval rec:");
			for (TnmtEvalRecord tnmtrec : r.tnmtEvalRec) {
				printTnmtEvalRecord(tnmtrec);
			}
		} else {
			LoopOutput.println("\tCur obj fn val: " + r.curObjFnVal);
			LoopOutput.println("\tBest obj fn val: " + r.bestObjFnVal);
			LoopOutput.println("\tCand obj fn val: " + r.candObjFnVal);
			printAcceptanceRecord(r.accRecord, "\t");
		}
		LoopOutput.println("\tRestart: " + r.restart);
	}

	private static void printSinglePointRecord(SinglePointRecord sprec) {
		LoopOutput.println("\tSingle soln:\t" + sprec.ogCH.getHeuristicSequence() + "\t" + sprec.ogCH.getFitness());
		printOffspringRecord(sprec.offspringRecord, "\t");
		LoopOutput.println("\t\tMutated single soln:\t" + sprec.mutatedCH.getHeuristicSequence() + "\t"
				+ sprec.mutatedCH.getFitness());
		printApplicationRecord(sprec.appRecord, "\t\t");
	}

	private static void printOffspringRecord(OffspringRecord orec, String indent) {
		if (orec.parentA != null)
			LoopOutput.println(
					indent + "Parent A:\t" + orec.parentA.getHeuristicSequence() + "\t" + orec.parentA.getFitness());
		if (orec.parentB != null)
			LoopOutput.println(
					indent + "Parent B:\t" + orec.parentB.getHeuristicSequence() + "\t" + orec.parentB.getFitness());
		if (orec.parentA != null)
			LoopOutput.println(indent + "Cx point A:\t" + orec.cxPointA);
		if (orec.parentB != null)
			LoopOutput.println(indent + "Cx point B:\t" + orec.cxPointB);
		if (orec.cxA != null)
			LoopOutput.println(
					indent + "Offspring A:\t" + orec.cxA.getHeuristicSequence() + "\t" + orec.cxA.getFitness());
		if (orec.cxB != null)
			LoopOutput.println(
					indent + "Offspring B:\t" + orec.cxB.getHeuristicSequence() + "\t" + orec.cxB.getFitness());
		for (MutateChRecord mxchrec : orec.mutation) {
			printMutationCH(mxchrec);
		}
		for (ApplicationRecord apprec : orec.offspring) {
			printApplicationRecord(apprec, indent);
		}
	}

	private static void printMutationCH(MutateChRecord mxchrec) {
		LoopOutput.println(
				"\t\tNon-mutated ch:\t" + mxchrec.ogCh.getHeuristicSequence() + "\t" + mxchrec.ogCh.getFitness());
		for (MutationRecord mxrec : mxchrec.mutation) {
			printMutationRecord(mxrec);
		}
		LoopOutput.println("\t\t\tMutated ch:\t" + mxchrec.mutatedCh.getHeuristicSequence() + "\t"
				+ mxchrec.mutatedCh.getFitness());
	}

	private static void printMutationRecord(MutationRecord mxrec) {
		LoopOutput.println("\t\t\tOg LLH:\t" + mxrec.ogLLH);
		LoopOutput.println("\t\t\t\tMutation occur:\t" + mxrec.isMutated);
		if (mxrec.isMutated) {
			LoopOutput.println("\t\t\t\tState LLH:\t" + mxrec.stateLLH);
			if (!mxrec.llhRewards.isEmpty()) {
				LoopOutput.println("\t\t\t\tLLH rewards:\t");
				for (Map.Entry<Integer, Double> entry : mxrec.llhRewards.entrySet()) {
					LoopOutput.println("\t\t\t\t\t" + entry.getKey() + "\t" + entry.getValue());
//                    LoopOutput.println("\t\t\t\t\tLLH:\t" + entry.getKey());
//                    LoopOutput.println("\t\t\t\t\t\tReward:\t" + entry.getValue());
				}
			}
			LoopOutput.println("\t\t\t\t\tSelected LLH:\t" + mxrec.mutatedLLH);
		}
	}

	private static void printApplicationRecord(ApplicationRecord apprec, String indent) {
		if (apprec.seqRecord.isEmpty() && apprec.lsRecord.isEmpty())
			return;
		LoopOutput.println(indent + "Chromosome:\t" + apprec.ch.getHeuristicSequence() + "\t" + apprec.ch.getFitness());

		if (IS_SIMPLE_MODE) {
			int count = 0;
			for (HeuAppRecord heuapprec : apprec.seqRecord) {
				if (count == 0)
					LoopOutput.println(indent + "\t-\t" + "-\t" + heuapprec.objFnValBefore);
				LoopOutput.println(
						indent + "\t" + heuapprec.llh + "\t" + heuapprec.param + "\t" + heuapprec.objFnValAfter);
				count++;
			}
			for (HeuAppRecord heuapprec : apprec.lsRecord) {
				if (count == 0)
					LoopOutput.println(indent + "\t-\t" + "-\t" + heuapprec.objFnValBefore);
				LoopOutput.println(
						indent + "\t" + heuapprec.llh + "\t" + heuapprec.param + "\t" + heuapprec.objFnValAfter);
				count++;
			}
		} else {
			if (!apprec.seqRecord.isEmpty()) {
				LoopOutput.println(indent + "\tSeqRecord: ");
				for (HeuAppRecord heuapprec : apprec.seqRecord) {
					printHeuAppRecord(heuapprec, indent);
				}
			}
			if (!apprec.lsRecord.isEmpty()) {
				LoopOutput.println(indent + "\tLsRecord: ");
				for (HeuAppRecord heuapprec : apprec.lsRecord) {
					printHeuAppRecord(heuapprec, indent);
				}
			}
		}
	}

	private static void printHeuAppRecord(HeuAppRecord heuapprec, String indent) {
		LoopOutput.println(indent + "\t\tLLH:\t" + heuapprec.llh);
		LoopOutput.println(indent + "\t\tParam:\t" + heuapprec.param);
		if (heuapprec.isTabuHeu) {
			LoopOutput.println(indent + "\t\t\tHeuristic is Tabu.");
		} else {
			LoopOutput.println(indent + "\t\t\tState LLH: " + heuapprec.stateLLH);
			if (!heuapprec.paramRewards.entrySet().isEmpty()) {
				LoopOutput.println(indent + "\t\t\tParam val rewards:");
				for (Map.Entry<Double, Double> entry : heuapprec.paramRewards.entrySet()) {
					LoopOutput.println(indent + "\t\t\t\t" + entry.getKey() + "\t" + entry.getValue());
//                LoopOutput.println(indent + "\t\t\tParam val: " + entry.getKey());
//                LoopOutput.println(indent + "\t\t\t\tReward: " + entry.getValue());
				}
			}
			if (heuapprec.cxSolnPop != null) {
				LoopOutput.println(indent + "\t\t\tCx soln pop: ");
				for (int i = 0; i < heuapprec.cxSolnPop.length; i++) {
					LoopOutput.println(indent + "\t\t\t\t" + heuapprec.cxSolnPop[i]);
				}
				LoopOutput.println(indent + "\t\t\t\tSelected cx LLH:\t" + heuapprec.selectedCxSoln);
			}
			LoopOutput.println(indent + "\t\t\tObj fn val (before):\t" + heuapprec.objFnValBefore);
			LoopOutput.println(indent + "\t\t\tObj fn val (after):\t" + heuapprec.objFnValAfter);
		}
	}

	private static void printTnmtEvalRecord(TnmtEvalRecord tnmtrec) {
		LoopOutput.println("\t\tTnmt no.:\t" + tnmtrec.no);
		printTabuHeuRecord(tnmtrec.accRecord.tabuHeu, "\t\t\t\t");
		for (ApplicationRecord apprec : tnmtrec.participants) {
			printApplicationRecord(apprec, "\t\t\t");
		}
		LoopOutput.println(
				"\t\t\tWinner:\t" + tnmtrec.winner.getHeuristicSequence() + "\t" + tnmtrec.winner.getFitness());
		LoopOutput.println("\t\t\tCur obj fn val:\t" + tnmtrec.curObjFnVal);
		LoopOutput.println("\t\t\tCand obj fn val:\t" + tnmtrec.winner.getFitness());
		printAcceptanceRecord(tnmtrec.accRecord, "\t\t\t");
	}

	private static void printAcceptanceRecord(AcceptanceRecord accrec, String indent) {
		LoopOutput.println(indent + "Decision:\t" + accrec.decision);
		LoopOutput.println(indent + "Acceptance:\t" + accrec.acceptance);
		printTabuHeuRecord(accrec.tabuHeu, indent);
		printTabuSolnRecord(accrec.tabuSoln, indent);
	}

	private static void printTabuSolnRecord(TabuSolnRecord tsrec, String indent) {
		if (!tsrec.tabuSolnList.isEmpty()) {
			LoopOutput.println(indent + "Tabu solutions: ");
			for (Double fitness : tsrec.tabuSolnList) {
				LoopOutput.println(indent + "\t" + fitness);
			}
		}
	}

	private static void printTabuHeuRecord(TabuHeuRecord threc, String indent) {
		if (!threc.tabuHeuList.isEmpty()) {
			LoopOutput.println(indent + "Tabu heuristics: ");
			for (Integer llh : threc.tabuHeuList) {
				LoopOutput.println(indent + "\t" + llh);
			}
		}
	}
}
