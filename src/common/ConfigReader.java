package common;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ConfigReader {

    private final Properties props = new Properties();

    public ConfigReader(String filePath) {
        try (Reader reader = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new RuntimeException("Khong doc duoc file: " + filePath, e);
        }
    }

    public String get(String key) {
        String value = System.getProperty(key, props.getProperty(key));
        if (value == null) throw new IllegalArgumentException("Thieu key cau hinh: " + key);
        return value.trim();
    }

    public String get(String key, String defaultValue) {
        String value = System.getProperty(key, props.getProperty(key));
        return value == null ? defaultValue : value.trim();
    }

    public int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }
}
