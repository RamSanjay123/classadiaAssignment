package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties properties = new Properties();
    private static final String CONFIG_CLASSPATH = "config.properties";
    private static final String CONFIG_FILE_PATH = "src/test/resources/config.properties";

    private static String browser;
    private static boolean headless;

    static {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(CONFIG_CLASSPATH)) {
            if (is != null) {
                properties.load(is);
            } else {
                // Fall back to file path (IDE / dev setup)
                try (FileInputStream fis = new FileInputStream(CONFIG_FILE_PATH)) {
                    properties.load(fis);
                } catch (IOException e) {
                    // If both fail, log stacktrace and allow defaults to be used
                    e.printStackTrace();
                    System.err.println("WARNING: Could not load config.properties from classpath or file path. Using defaults where possible.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("WARNING: Error loading config.properties. Using defaults where possible.");
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static String getUrl() {
        return getProperty("app.url");
    }

    public static String getEmail() {
        return getProperty("app.email");
    }

    public static String getPassword() {
        return getProperty("app.password");
    }

    public static void setBrowser(String br) {
        browser = br;
    }

    public static void setHeadless(boolean isHeadless) {
        headless = isHeadless;
    }

    public static String getBrowser() {
        return browser != null ? browser : properties.getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        // If headless was set explicitly, return it; otherwise read from properties (or false)
        if (browser == null && !properties.containsKey("headless")) {
            return headless; // explicit override, or default false
        }
        // parse property if present
        String prop = properties.getProperty("headless");
        if (prop != null) {
            return Boolean.parseBoolean(prop);
        }
        return headless;
    }
}
