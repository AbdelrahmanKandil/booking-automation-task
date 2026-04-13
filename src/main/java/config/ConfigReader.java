package config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Logger logger = LogManager.getLogger(ConfigReader.class);
    private static Properties properties;
    private static final String CONFIG_FILE = "config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new RuntimeException(
                    "Configuration file not found: " + CONFIG_FILE +
                    ". Expected location: src/test/resources/" + CONFIG_FILE
                );
            }

            properties = new Properties();
            properties.load(input);
            logger.info("Configuration loaded successfully from {}", CONFIG_FILE);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration file: " + CONFIG_FILE, e);
        }
    }

    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.error("Property '{}' not found in config.properties", key);
            throw new RuntimeException("Missing required property: " + key);
        }
        return value.trim();
    }

    public static String get(String key, String defaultValue) {
        String value = properties.getProperty(key, defaultValue);
        if (value.equals(defaultValue)) {
            logger.debug("Property '{}' not found, using default: {}", key, defaultValue);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.error("Property '{}' value '{}' is not a valid integer", key, value);
            throw new RuntimeException("Invalid integer property: " + key);
        }
    }

    public static int getInt(String key, int defaultValue) {
        try {
            String value = properties.getProperty(key);
            if (value == null) {
                logger.debug("Property '{}' not found, using default: {}", key, defaultValue);
                return defaultValue;
            }
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            logger.warn("Property '{}' has invalid integer, using default: {}", key, defaultValue);
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key) {
        String value = get(key);
        return Boolean.parseBoolean(value);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) {
            logger.debug("Property '{}' not found, using default: {}", key, defaultValue);
            return defaultValue;
        }
        return Boolean.parseBoolean(value.trim());
    }
}
