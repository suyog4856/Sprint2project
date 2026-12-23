package com.orangehrm.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is == null) {
                throw new IllegalStateException("config.properties not found on classpath");
            }
            PROPS.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    private ConfigManager() {}

    public static String get(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        String val = PROPS.getProperty(key);
        return val == null ? "" : val.trim();
    }

    public static String get(String key, String defaultValue) {
        String val = get(key);
        return val.isEmpty() ? defaultValue : val;
    }

    public static int getInt(String key, int defaultValue) {
        String val = get(key);
        if (val.isEmpty()) {
            return defaultValue;
        }
        return Integer.parseInt(val);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key);
        if (val.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(val);
    }

    public static String getBaseUrl() {
        String url = get("base.url");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
