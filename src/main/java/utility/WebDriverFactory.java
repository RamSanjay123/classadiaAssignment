package utility;

import config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;

public class WebDriverFactory {

    private static final Logger logger = LoggerUtil.getLogger(WebDriverFactory.class);

    // ==============================
    // ThreadLocal WebDriver
    // ==============================
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    // ==============================
    // Get Driver (Thread-safe)
    // ==============================
    public static WebDriver getDriver() {

        if (driver.get() == null) {

            String browserType = ConfigReader.getBrowser();
            boolean headless = ConfigReader.isHeadless();

            logger.info(
                    "Initializing WebDriver for browser: {} (Headless: {})",
                    browserType,
                    headless
            );

            WebDriver webDriver;

            switch (browserType.toLowerCase()) {

                case "firefox":
                    WebDriverManager.firefoxdriver().setup();
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    if (headless) {
                        firefoxOptions.addArguments("-headless");
                    }
                    webDriver = new FirefoxDriver(firefoxOptions);
                    break;

                case "edge":
                    WebDriverManager.edgedriver().setup();
                    EdgeOptions edgeOptions = new EdgeOptions();
                    if (headless) {
                        edgeOptions.addArguments("--headless");
                    }
                    webDriver = new EdgeDriver(edgeOptions);
                    break;

                case "chrome":
                default:
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (headless) {
                        chromeOptions.addArguments("--headless=new");
                        chromeOptions.addArguments("--disable-gpu");
                        chromeOptions.addArguments("--window-size=1920,1080");
                        chromeOptions.addArguments("--no-sandbox");
                        chromeOptions.addArguments("--disable-dev-shm-usage");
                    }
                    webDriver = new ChromeDriver(chromeOptions);
                    break;
            }

            try {
                webDriver.manage().window().maximize();
            } catch (Exception e) {
                logger.warn("Could not maximize browser window: {}", e.getMessage());
            }

            webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            driver.set(webDriver);

            logger.info("WebDriver initialized successfully for current thread.");
        }

        return driver.get();
    }

    // ==============================
    // Quit Driver (Thread-safe)
    // ==============================
    public static void quitDriver() {

        WebDriver webDriver = driver.get();

        if (webDriver != null) {
            try {
                webDriver.quit();
                logger.info("WebDriver quit successfully for current thread.");
            } catch (Exception e) {
                logger.warn("Exception while quitting WebDriver: {}", e.getMessage());
            } finally {
                driver.remove(); // VERY IMPORTANT
            }
        }
    }

    // ==============================
    // Screenshot Utility
    // ==============================
    public static String takeScreenshot(WebDriver webDriver, String screenshotName) {

        if (webDriver == null) {
            logger.error("WebDriver is null, cannot take screenshot.");
            return null;
        }

        try {
            File srcFile =
                    ((TakesScreenshot) webDriver).getScreenshotAs(OutputType.FILE);

            String safeName =
                    (screenshotName != null ? screenshotName : "screenshot")
                            .replaceAll("[\\\\/:*?\"<>|]", "_")
                            .replaceAll("\\s+", "_");

            String timestamp =
                    new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

            String destDir =
                    System.getProperty("user.dir")
                            + File.separator
                            + "target"
                            + File.separator
                            + "screenshots";

            Path destPath =
                    Paths.get(destDir, safeName + "_" + timestamp + ".png");

            Files.createDirectories(destPath.getParent());
            Files.copy(srcFile.toPath(), destPath);

            logger.info("Screenshot saved to: {}", destPath.toAbsolutePath());
            return destPath.toAbsolutePath().toString();

        } catch (IOException e) {
            logger.error("Failed to take screenshot: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while taking screenshot: {}", e.getMessage());
            return null;
        }
    }
}
