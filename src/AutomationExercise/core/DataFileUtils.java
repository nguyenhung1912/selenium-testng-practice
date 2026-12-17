package AutomationExercise.core;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Tien ich doc du lieu Data-Driven tu file Excel (.xls / .xlsx) va file .csv.
 */
public class DataFileUtils {

    private static final DataFormatter FORMATTER = new DataFormatter();

    /** Doc du lieu tu file Excel (.xls hoac .xlsx) theo ten sheet. */
    public static Object[][] readExcelData(String filePath, String sheetName) {
        List<Map<String, String>> rows = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Khong tim thay sheet '" + sheetName + "' trong file Excel: " + filePath);
            }
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return new Object[0][0];
            }
            int totalCols = headerRow.getLastCellNum();

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                Map<String, String> rowMap = new LinkedHashMap<>();
                for (int c = 0; c < totalCols; c++) {
                    String header = getCellText(headerRow.getCell(c));
                    if (!header.isEmpty()) {
                        rowMap.put(header, getCellText(row.getCell(c)));
                    }
                }

                String tcId = rowMap.getOrDefault("TC_ID", "");
                String run = rowMap.getOrDefault("Run", "Y");
                if (!tcId.isEmpty() && !run.equalsIgnoreCase("N")) {
                    rows.add(rowMap);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi doc file Excel: " + filePath, e);
        }
        return toDataProviderArray(rows);
    }

    /** Doc du lieu tu file CSV (UTF-8), ho tro gia tri chua dau phay trong dau ngoac kep. */
    public static Object[][] readCsvData(String filePath) {
        List<Map<String, String>> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return new Object[0][0];
            }
            List<String> headers = parseCsvLine(headerLine.replace("\uFEFF", ""));

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                List<String> values = parseCsvLine(line);

                Map<String, String> rowMap = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    String key = headers.get(i).trim();
                    String val = i < values.size() ? values.get(i).trim() : "";
                    if (!key.isEmpty()) {
                        rowMap.put(key, val);
                    }
                }

                String tcId = rowMap.getOrDefault("TC_ID", "");
                String run = rowMap.getOrDefault("Run", "Y");
                if (!tcId.isEmpty() && !run.equalsIgnoreCase("N")) {
                    rows.add(rowMap);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Loi doc file CSV: " + filePath, e);
        }
        return toDataProviderArray(rows);
    }

    /** Phan tich 1 dong CSV theo chuan RFC-4180 (ho tro dau ngoac kep va dau phay ben trong). */
    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static String getCellText(Cell cell) {
        return cell == null ? "" : FORMATTER.formatCellValue(cell).trim();
    }

    private static Object[][] toDataProviderArray(List<Map<String, String>> rows) {
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            data[i][0] = rows.get(i);
        }
        return data;
    }
}
