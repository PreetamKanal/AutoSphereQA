package com.autosphere.utils;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/**
 * Unit tests for the configuration precedence chain. These run without a
 * browser, so they execute anywhere (including CI) in milliseconds.
 */
public class ConfigReaderTest {

    /** Must match the checked-in default in src/main/resources/config.properties. */
    private static final String DEFAULT_URL = "https://www.saucedemo.com";

    @AfterMethod
    public void clearOverrides() {
        System.clearProperty("url");
        System.clearProperty("username");
    }

    @Test
    public void defaultsComeFromClasspath() {
        assertNotNull(ConfigReader.getUrl(), "url should resolve from config.properties");
        assertEquals(ConfigReader.getUrl(), DEFAULT_URL);
        assertNotNull(ConfigReader.getUsername(), "username should resolve from config.properties");
        assertNotNull(ConfigReader.getPassword(), "password should resolve from config.properties");
    }

    @Test
    public void systemPropertyOverridesFile() {
        System.setProperty("url", "https://example.com");
        assertEquals(ConfigReader.getUrl(), "https://example.com",
                "a system property must win over the file default");
    }

    @Test
    public void blankSystemPropertyFallsBackToFile() {
        System.setProperty("url", "   ");
        assertEquals(ConfigReader.getUrl(), DEFAULT_URL,
                "a blank system property must be treated as unset");
    }
}
