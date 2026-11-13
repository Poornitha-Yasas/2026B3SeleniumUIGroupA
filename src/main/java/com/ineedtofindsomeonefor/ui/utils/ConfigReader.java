package com.ineedtofindsomeonefor.ui.utils;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream(
                        "TestData/Authentication/config.properties"
                )) {

            if (input == null) {
                throw new RuntimeException(
                        "config.properties not found. Check resource path."
                );
            }

            properties.load(input);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to load configuration", e
            );
        }
    }

    public static String getProperty(String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new RuntimeException(
                    "Missing configuration property: " + key
            );
        }

        return value.trim();
    }
}