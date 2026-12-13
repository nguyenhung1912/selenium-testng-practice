package vn.automation.exercise.data;

import java.util.Map;

public record DataRow(String source, Map<String, String> values) {
    public DataRow { values = Map.copyOf(values); }
    public String get(String key) {
        if (!values.containsKey(key)) throw new IllegalArgumentException("Missing column: " + key + " in " + source);
        return values.get(key);
    }
    // TestNG writes parameters to reports; do not expose credentials in toString().
    @Override public String toString() { return source + ":" + values.getOrDefault("caseId", "row"); }
}
