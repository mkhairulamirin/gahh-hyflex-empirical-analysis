package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import entities.Day;
import entities.MasterPlan;
import entities.OT;
import entities.Objective;
import entities.Output;
import entities.SurgeryGroup;
import main.MsspRun;

public class OutputPrinter {
    private static final String PATH = "./excel/";
    private static final String OUTPUT_PATH = "./excel/output/";

    public static void printOutput(Output o, String name) {
        try {
            String bIdentifier = o.getBatchIdentifier();
            String rIdentifier = o.getRunIdentifier() != null ? o.getRunIdentifier() : AppUtil.getDateIdentifier();

            if (o.getBestDomainSoln() != null && Constants.IS_PRINT_MASTER_PLAN_OUTPUT)
                printMasterPlan(o.getBestDomainSoln(), name + " - " + rIdentifier + " - MP");

            new File(PATH).mkdirs();
            String sumRunFilepath = PATH + name + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                Cell identifierCell = row.createCell(cellId++);
                identifierCell.setCellValue(rIdentifier);

                //// Final soln
                Cell cell = row.createCell(cellId++);
                cell.setCellValue(o.getBestDomainSoln() != null ? o.getBestDomainSoln().getObjectiveValue()
                        : o.getBestObjectiveValue());

                //// Execution time
                cell = row.createCell(cellId++);
                cell.setCellValue(o.getExecutionTime());
                
                if (o.getBestDomainSoln() != null && MsspRun.IS_EVAL_SIM_PERF) {
                    //// Objective vals
                    for (Objective obj : o.getBestDomainSoln().getObjectiveValues()) {
                        cell = row.createCell(cellId++);
                        cell.setCellValue(obj.value);
                    }
                }

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(name);
                XSSFRow row;

                // header
                int rowId = 0;
                row = sh.createRow(rowId++);

                int cellId = 0;

                Cell identifierHeaderCell = row.createCell(cellId++);
                identifierHeaderCell.setCellValue("Identifier");

                Cell cell = row.createCell(cellId++);
                cell.setCellValue("Final solution");

                cell = row.createCell(cellId++);
                cell.setCellValue("Execution time");

                if (o.getBestDomainSoln() != null && MsspRun.IS_EVAL_SIM_PERF) {
                    for (Objective obj : o.getBestDomainSoln().getObjectiveValues()) {
                        cell = row.createCell(cellId++);
                        cell.setCellValue(obj.description);
                    }
                }
                
                // values
                row = sh.createRow(rowId++);
                cellId = 0;

                Cell identifierValueCell = row.createCell(cellId++);
                identifierValueCell.setCellValue(rIdentifier);

                //// Final soln
                cell = row.createCell(cellId++);
                cell.setCellValue(o.getBestDomainSoln() != null ? o.getBestDomainSoln().getObjectiveValue()
                        : o.getBestObjectiveValue());

                //// Execution time
                cell = row.createCell(cellId++);
                cell.setCellValue(o.getExecutionTime());

                if (o.getBestDomainSoln() != null && MsspRun.IS_EVAL_SIM_PERF) {
                    //// Objective values
                    for (Objective obj : o.getBestDomainSoln().getObjectiveValues()) {
                        cell = row.createCell(cellId++);
                        cell.setCellValue(obj.value);
                    }
                }
                
                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }

            // Print individual run info
            if (Constants.IS_PRINT_IND_RUN_RECORD) {
	            new File(OUTPUT_PATH).mkdirs();
	            String idvRunFilepath = OUTPUT_PATH + name + " - " + rIdentifier + ".xlsx";
	            File idvFile = new File(idvRunFilepath);
	
	            XSSFWorkbook wb = new XSSFWorkbook();
	            XSSFSheet sh = wb.createSheet(name);
	            XSSFRow row;
	
	            // @TODO: Refactor into function
	            // First row
	            int rowId = 0;
	            int cellId = 0;
	            row = sh.createRow(rowId++);
	            Cell header = row.createCell(cellId);
	            header.setCellValue("Current solutions");
	            for (Double d : o.getObjVals()) {
	                row = sh.createRow(rowId++);
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(d);
	            }
	
	            // Subsequent rows
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            Cell header2 = row.createCell(++cellId);
	            header2.setCellValue("Candidate solutions");
	            for (Double d : o.getCandidateSolns()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(d);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Timestamps");
	            for (Long l : o.getTimestamps()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(l);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Search stage");
	            for (Integer i : o.getSearchStages()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Restart");
	            for (Integer i : o.getRestart()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Acceptance");
	            for (Integer i : o.getAcceptance()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Hamming distance");
	            for (Integer i : o.getHamDists()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Dispersion");
	            for (Double r : o.getDispersions()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(r);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Exploration pool");
	            for (Integer i : o.getExplorationPool()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Exploitation pool");
	            for (Integer i : o.getExploitationPool()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("LLH selection");
	            for (Integer i : o.getLlhUsages()) {
	                row = sh.getRow(rowId);
	                if (row == null)
	                    row = sh.createRow(rowId);
	                rowId++;
	                Cell cell = row.createCell(cellId);
	                cell.setCellValue(i);
	            }
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Best solution");
	            row = sh.getRow(rowId);
	            if (row == null)
	                row = sh.createRow(rowId);
	            rowId++;
	            Cell cell = row.createCell(cellId);
	            cell.setCellValue(o.getBestDomainSoln() != null ? o.getBestDomainSoln().getObjectiveValue()
	                    : o.getBestObjectiveValue());
	
	            rowId = 0;
	            row = sh.getRow(rowId++);
	            header = row.createCell(++cellId);
	            header.setCellValue("Execution time");
	            row = sh.getRow(rowId);
	            if (row == null)
	                row = sh.createRow(rowId);
	            rowId++;
	            cell = row.createCell(cellId);
	            cell.setCellValue(o.getExecutionTime());
	
	            FileOutputStream out = new FileOutputStream(idvFile);
	            wb.write(out);
	            wb.close();
	            out.close();
            }
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printMasterPlan(MasterPlan domainSoln, String name) {
        try {
            new File(OUTPUT_PATH).mkdirs();
            String filepath = OUTPUT_PATH + name + ".xlsx";
            File file = new File(filepath);

            XSSFWorkbook wb = new XSSFWorkbook();
            XSSFSheet sh = wb.createSheet(name);
            XSSFRow row;

            SurgeryGroup[][] schedule = domainSoln.getSchedule();

            int rowId = 0;
            for (int i = 0; i < schedule.length + 1; i++) {
                row = sh.createRow(rowId++);
                int cellId = 0;
                for (int j = 0; j < schedule[0].length + 1; j++) {
                    Cell cell = row.createCell(cellId++);
                    if (i < 1) {
                        if (j > 0) {
                            OT ot = Constants.getOtByIdx(j - 1);
                            cell.setCellValue(ot.name);
                        }
                    } else if (j < 1) {
                        if (i > 0) {
                            int idxDay = (i - 1) % Constants.getNoOfWeeklyDays();
                            Day day = Constants.getDayByIdx(idxDay);
                            cell.setCellValue(day.name);
                        }
                    } else {
                        SurgeryGroup sg = schedule[i - 1][j - 1];
                        if (sg != null)
                            cell.setCellValue(sg.description);
                    }
                }
            }

            FileOutputStream out = new FileOutputStream(file);
            wb.write(out);
            wb.close();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
