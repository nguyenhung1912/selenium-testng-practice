package vn.automation.exercise.core;

import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties VALUES = new Properties();
    static {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in == null) throw new IllegalStateException("Missing config.properties");
            VALUES.load(in);
        } catch (Exception e) { throw new ExceptionInInitializerError(e); }
    }
    private Config() {}
    public static String get(String key) { return System.getProperty(key, VALUES.getProperty(key)); }
    public static int seconds(String key) { return Integer.parseInt(get(key)); }
    public static String baseUrl() { return get("base.url").replaceAll("/+$", ""); }
}
