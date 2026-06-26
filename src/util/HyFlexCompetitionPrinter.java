package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class HyFlexCompetitionPrinter {
    private static final String PATH = "./hyflex_results/";

    public static void printResult(long id, long time, int run, String alg, String prob, String instance, double objFnVal) {
        try {
            new File(PATH).mkdirs();
            String name = prob + "-" + instance + "-" + alg; // timestamp
            File sumFile = new File(PATH + name + ".xlsx");
            
            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                Cell vCell = row.createCell(cellId++);
                vCell.setCellValue(id);
                
                Cell cell = row.createCell(cellId++);
                cell.setCellValue(time);
                
                cell = row.createCell(cellId++);
                cell.setCellValue(run);

                cell = row.createCell(cellId++);
                cell.setCellValue(alg);

                cell = row.createCell(cellId++);
                cell.setCellValue(prob);

                cell = row.createCell(cellId++);
                cell.setCellValue(instance);

                cell = row.createCell(cellId++);
                cell.setCellValue(objFnVal);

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

                Cell hCell = row.createCell(cellId++);
                hCell.setCellValue("Identifier");

                Cell cell = row.createCell(cellId++);
                cell.setCellValue("Time limit");
                
                cell = row.createCell(cellId++);
                cell.setCellValue("Run");

                cell = row.createCell(cellId++);
                cell.setCellValue("Algorithm");

                cell = row.createCell(cellId++);
                cell.setCellValue("Problem");

                cell = row.createCell(cellId++);
                cell.setCellValue("Instance");

                cell = row.createCell(cellId++);
                cell.setCellValue("Best Obj Fn Val");

                // values
                row = sh.createRow(rowId++);
                cellId = 0;

                Cell vCell = row.createCell(cellId++);
                vCell.setCellValue(id);

                cell = row.createCell(cellId++);
                cell.setCellValue(time);
                
                cell = row.createCell(cellId++);
                cell.setCellValue(run);

                cell = row.createCell(cellId++);
                cell.setCellValue(alg);

                cell = row.createCell(cellId++);
                cell.setCellValue(prob);

                cell = row.createCell(cellId++);
                cell.setCellValue(instance);

                cell = row.createCell(cellId++);
                cell.setCellValue(objFnVal);
                
                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
