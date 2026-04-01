package com.cyber.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {
    private static final Properties FILE_PROPERTIES = loadFileProperties();

    private AppConfig() {
    }

    public static String getRequired(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvKey(key));
        }
        if (isBlank(value)) {
            value = FILE_PROPERTIES.getProperty(key);
        }
        if (isBlank(value)) {
            throw new IllegalStateException("Thieu cau hinh bat buoc: " + key);
        }
        return value.trim();
    }

    private static Properties loadFileProperties() {
        Properties properties = new Properties();
        Path path = Path.of("config.properties");
        if (!Files.exists(path)) {
            return properties;
        }

        try (InputStream inputStream = Files.newInputStream(path)) {
            properties.load(inputStream);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Khong the doc file config.properties.", e);
        }
    }

    private static String toEnvKey(String key) {
        return key.toUpperCase().replace('.', '_');
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
