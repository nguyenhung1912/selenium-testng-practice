package common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtils {

    private static final DataFormatter FORMATTER = new DataFormatter();

    public static Object[][] getTestData(String filePath, String sheetName) {
        List<Map<String, String>> dataList = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
                XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet(sheetName);
            Row headerRow = sheet.getRow(0);
            int totalCols = headerRow.getLastCellNum();

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                Map<String, String> rowMap = new HashMap<>();
                for (int c = 0; c < totalCols; c++) {
                    String colName = getCellText(headerRow.getCell(c));
                    if (!colName.isEmpty()) {
                        rowMap.put(colName, getCellText(row.getCell(c)));
                    }
                }

                String tcId = rowMap.getOrDefault("TC_ID", "");
                String run = rowMap.getOrDefault("Run", "Y");
                if (!tcId.isEmpty() && !run.equalsIgnoreCase("N")) {
                    dataList.add(rowMap);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi doc Excel: " + filePath, e);
        }

        Object[][] result = new Object[dataList.size()][1];
        for (int i = 0; i < dataList.size(); i++) {
            result[i][0] = dataList.get(i);
        }
        return result;
    }

    public static void initializeResults(String sourcePath, String resultPath) {
        try {
            File dest = new File(resultPath);
            if (dest.getParentFile() != null) dest.getParentFile().mkdirs();
            Files.copy(new File(sourcePath).toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Loi copy file ket qua Excel: " + resultPath, e);
        }
    }

    public static void writeResults(String sourcePath, String resultPath,
            String sheetName, Map<String, String[]> results) {
        if (results == null || results.isEmpty()) return;

        try {
            if (!new File(resultPath).exists()) {
                initializeResults(sourcePath, resultPath);
            }
            try (FileInputStream fis = new FileInputStream(resultPath);
                    XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    sheet = workbook.createSheet(sheetName);
                    sheet.createRow(0).createCell(0).setCellValue("TC_ID");
                }

                Row header = sheet.getRow(0);
                int idCol = getOrCreateCol(header, "TC_ID");
                int resultCol = getOrCreateCol(header, "Result");
                int actualCol = getOrCreateCol(header, "ActualResult");
                int timeCol = getOrCreateCol(header, "ExecutedAt");
                String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                for (Map.Entry<String, String[]> entry : results.entrySet()) {
                    Row row = findRow(sheet, idCol, entry.getKey());
                    if (row == null) {
                        row = sheet.createRow(sheet.getLastRowNum() + 1);
                        row.createCell(idCol).setCellValue(entry.getKey());
                    }
                    row.createCell(resultCol).setCellValue(entry.getValue()[0]);
                    row.createCell(actualCol).setCellValue(entry.getValue()[1]);
                    row.createCell(timeCol).setCellValue(now);
                }

                try (FileOutputStream fos = new FileOutputStream(resultPath)) {
                    workbook.write(fos);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi ghi Excel ket qua: " + resultPath, e);
        }
    }

    private static String getCellText(Cell cell) {
        return cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
    }

    private static int getOrCreateCol(Row header, String colName) {
        for (int c = 0; c < header.getLastCellNum(); c++) {
            if (colName.equals(getCellText(header.getCell(c)))) return c;
        }
        int newCol = header.getLastCellNum();
        header.createCell(newCol).setCellValue(colName);
        return newCol;
    }

    private static Row findRow(Sheet sheet, int idCol, String tcId) {
        for (int r = 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row != null && tcId.equals(getCellText(row.getCell(idCol)))) return row;
        }
        return null;
    }
}
