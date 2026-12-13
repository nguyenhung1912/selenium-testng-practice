package vn.automation.exercise.data;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import vn.automation.exercise.core.Config;

public final class TestData {
    private TestData() {}
    public static List<DataRow> load(String table) {
        String format = Config.get("data.format").toLowerCase(Locale.ROOT);
        List<DataRow> rows = new ArrayList<>();
        if (format.equals("csv") || format.equals("both")) rows.addAll(csv(table));
        if (format.equals("xls") || format.equals("both")) rows.addAll(xls(table));
        if (!Set.of("csv", "xls", "both").contains(format))
            throw new IllegalArgumentException("data.format must be csv, xls or both");
        if (rows.isEmpty()) throw new IllegalArgumentException("No data for " + table);
        return rows;
    }
    public static Object[][] provider(String table) {
        return load(table).stream().map(row -> new Object[]{row}).toArray(Object[][]::new);
    }
    public static List<DataRow> csv(String table) {
        try (Reader in = new InputStreamReader(resource("/data/" + table + ".csv"), StandardCharsets.UTF_8)) {
            return rows("csv/" + table, parseCsv(in));
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    public static List<DataRow> xls(String table) {
        try (InputStream in = resource("/data/accounts.xls"); Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = book.getSheet(table);
            if (sheet == null) throw new IllegalArgumentException("Missing XLS sheet: " + table);
            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            int columns = sheet.getRow(0).getLastCellNum();
            List<List<String>> cells = new ArrayList<>();
            for (Row row : sheet) {
                List<String> record = new ArrayList<>();
                for (int i = 0; i < columns; i++) record.add(formatter.formatCellValue(row.getCell(i)));
                cells.add(record);
            }
            return rows("xls/" + table, cells);
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    private static InputStream resource(String path) {
        InputStream in = TestData.class.getResourceAsStream(path);
        if (in == null) throw new IllegalArgumentException("Missing resource: " + path);
        return in;
    }
    private static List<DataRow> rows(String source, List<List<String>> records) {
        if (records.size() < 2) throw new IllegalArgumentException("Empty data: " + source);
        List<String> headers = records.get(0);
        if (headers.stream().anyMatch(String::isBlank) || new HashSet<>(headers).size() != headers.size())
            throw new IllegalArgumentException("Invalid/duplicate headers: " + source);
        List<DataRow> rows = new ArrayList<>();
        for (int i = 1; i < records.size(); i++) {
            List<String> cells = records.get(i);
            if (cells.stream().allMatch(String::isBlank)) continue;
            if (cells.size() != headers.size()) throw new IllegalArgumentException("Wrong column count: " + source + " row " + (i + 1));
            Map<String, String> values = new LinkedHashMap<>();
            for (int j = 0; j < headers.size(); j++) values.put(headers.get(j), cells.get(j));
            rows.add(new DataRow(source, values));
        }
        return rows;
    }
    public static List<List<String>> parseCsv(Reader reader) throws IOException {
        PushbackReader in = new PushbackReader(reader, 1);
        List<List<String>> records = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false, closedQuote = false, first = true;
        int ch;
        while ((ch = in.read()) != -1) {
            char c = (char) ch;
            if (first && c == '\uFEFF') { first = false; continue; }
            first = false;
            if (quoted) {
                if (c == '"') {
                    int next = in.read();
                    if (next == '"') field.append('"');
                    else { quoted = false; closedQuote = true; if (next != -1) in.unread(next); }
                } else field.append(c);
            } else if (c == ',' || c == '\n' || c == '\r') {
                row.add(field.toString()); field.setLength(0); closedQuote = false;
                if (c != ',') {
                    records.add(row); row = new ArrayList<>();
                    if (c == '\r') { int next = in.read(); if (next != '\n' && next != -1) in.unread(next); }
                }
            } else if (c == '"' && field.length() == 0 && !closedQuote) quoted = true;
            else {
                if (closedQuote || c == '"') throw new IllegalArgumentException("Malformed CSV quote");
                field.append(c);
            }
        }
        if (quoted) throw new IllegalArgumentException("Unclosed CSV quote");
        if (field.length() > 0 || !row.isEmpty() || closedQuote) { row.add(field.toString()); records.add(row); }
        return records;
    }
}
