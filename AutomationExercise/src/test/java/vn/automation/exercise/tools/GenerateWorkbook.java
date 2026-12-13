package vn.automation.exercise.tools;

import java.nio.file.*;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import vn.automation.exercise.data.TestData;

/** Regenerate the real Excel 97-2003 binary workbook after editing the CSV fixtures. */
public final class GenerateWorkbook {
    public static void main(String[] args) throws Exception {
        Path destination = Path.of("src/test/resources/data/accounts.xls");
        try (Workbook book = new HSSFWorkbook()) {
            CellStyle header = book.createCellStyle();
            Font bold = book.createFont(); bold.setBold(true); header.setFont(bold);
            for (String table : new String[]{"users", "login", "validation"}) {
                Sheet sheet = book.createSheet(table);
                try (var reader = Files.newBufferedReader(Path.of("src/test/resources/data/" + table + ".csv"))) {
                    var records = TestData.parseCsv(reader);
                    for (int i = 0; i < records.size(); i++) {
                        Row row = sheet.createRow(i);
                        for (int j = 0; j < records.get(i).size(); j++) {
                            Cell cell = row.createCell(j, CellType.STRING);
                            cell.setCellValue(records.get(i).get(j));
                            if (i == 0) cell.setCellStyle(header);
                        }
                    }
                    sheet.createFreezePane(0, 1);
                    for (int j = 0; j < records.get(0).size(); j++) sheet.autoSizeColumn(j);
                }
            }
            try (var out = Files.newOutputStream(destination)) { book.write(out); }
        }
        System.out.println("Created " + destination.toAbsolutePath());
    }
}
