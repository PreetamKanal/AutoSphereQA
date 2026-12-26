package com.autosphere.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Framework configuration with a 12-factor precedence chain, checked in order:
 * <ol>
 *   <li>JVM system property ({@code -Durl=...}, {@code -Dusername=...}, {@code -Dpassword=...})</li>
 *   <li>Environment variable ({@code AUT_URL}, {@code AUT_USERNAME}, {@code AUT_PASSWORD})</li>
 *   <li>Default value in {@code config.properties} on the classpath</li>
 * </ol>
 * Blank or unset values fall through to the next level, so the checked-in
 * defaults keep local runs working with zero configuration.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties properties = loadProperties();

    private ConfigReader() {
        // static utility class - no instances
    }

    static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + CONFIG_FILE, e);
        }
        return props;
    }

    static String get(String key, String envVariable) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(envVariable);
        }
        if (value == null || value.isBlank()) {
            value = properties.getProperty(key);
        }
        return value;
    }

    public static String getUrl() {
        return get("url", "AUT_URL");
    }

    public static String getUsername() {
        return get("username", "AUT_USERNAME");
    }

    public static String getPassword() {
        return get("password", "AUT_PASSWORD");
    }
}
