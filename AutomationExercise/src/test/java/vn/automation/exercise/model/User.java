package vn.automation.exercise.model;

import java.util.*;
import vn.automation.exercise.data.DataRow;

public record User(Map<String, String> fields) {
    public static User unique(DataRow row) {
        Map<String, String> fields = new LinkedHashMap<>(row.values());
        String unique = UUID.randomUUID().toString().replace("-", "");
        fields.replaceAll((key, value) -> value.replace("${unique}", unique));
        return new User(Map.copyOf(fields));
    }
    public String get(String key) { return fields.get(key); }
    public String email() { return get("email"); }
    public String password() { return get("password"); }
    @Override public String toString() { return get("caseId"); }
}
