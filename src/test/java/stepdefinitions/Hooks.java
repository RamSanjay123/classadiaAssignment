package stepdefinitions;

import config.ConfigReader;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import utility.ExtentReporter;
import utility.LoggerUtil;
import utility.WebDriverFactory;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

public class Hooks {

    // ==============================
    // Shared Scenario-Level Objects
    // ==============================
    public static WebDriver driver;
    public static ExtentReports extent;
    public static ExtentTest test;
    public static Logger logger;

    private Logger localLogger;

    // ==============================
    // Before Scenario
    // ==============================
    @Before
    public void beforeScenario(Scenario scenario) {

        // Initialize logger
        localLogger = LoggerUtil.getLogger(this.getClass());
        logger = localLogger;

        logger.info("==================================================");
        logger.info("Starting Cucumber Scenario: {}", scenario.getName());
        logger.info("==================================================");

        // Initialize ExtentReports (suite-safe)
        extent = ExtentReporter.getReportObject();
        if (extent == null) {
            logger.fatal("FATAL: ExtentReports instance is null. Aborting execution.");
            throw new RuntimeException("ExtentReports instance is null.");
        }

        // Read browser overrides from system properties (CLI / CI)
        ConfigReader.setBrowser(
                System.getProperty("browser", ConfigReader.getBrowser())
        );
        ConfigReader.setHeadless(
                Boolean.parseBoolean(
                        System.getProperty(
                                "headless",
                                Boolean.toString(ConfigReader.isHeadless())
                        )
                )
        );

        // Initialize WebDriver (ThreadLocal-safe)
        driver = WebDriverFactory.getDriver();
        logger.info(
                "WebDriver initialized. Browser: {}, Headless: {}",
                ConfigReader.getBrowser(),
                ConfigReader.isHeadless()
        );

        // Create Extent test for this scenario
        test = extent.createTest(scenario.getName());
        test.log(Status.INFO, "Scenario started: " + scenario.getName());

        logger.info("ExtentTest created for scenario: {}", scenario.getName());
    }

    // ==============================
    // After Scenario
    // ==============================
    @After
    public void afterScenario(Scenario scenario) {

        Logger log = (logger != null)
                ? logger
                : LoggerUtil.getLogger(this.getClass());

        if (test == null) {
            log.error(
                    "ExtentTest is NULL in afterScenario for scenario: {}",
                    scenario.getName()
            );
        }

        // ==============================
        // Scenario Failed
        // ==============================
        if (scenario.isFailed()) {

            if (test != null) {
                test.log(Status.FAIL, "Scenario Failed: " + scenario.getName());
                test.fail(
                        scenario.getStatus().name() +
                        ": " + scenario.getName() +
                        " - " + scenario.getSourceTagNames()
                );
            }

            String screenshotPath = null;

            try {
                if (driver != null) {
                    String rawName =
                            scenario.getName() != null ? scenario.getName() : "scenario";

                    String safeName = rawName
                            .replaceAll("[\\\\/:*?\"<>|]", "_")
                            .replaceAll("\\s+", "_");

                    screenshotPath =
                            WebDriverFactory.takeScreenshot(driver, safeName);
                } else {
                    log.warn(
                            "Driver is null while taking screenshot for scenario: {}",
                            scenario.getName()
                    );
                }
            } catch (Exception e) {
                log.error(
                        "Error taking screenshot for failed scenario {}: {}",
                        scenario.getName(),
                        e.getMessage()
                );
            }

            if (screenshotPath != null && test != null) {
                try {
                    test.addScreenCaptureFromPath(
                            screenshotPath,
                            "Screenshot on Failure"
                    );
                } catch (Exception e) {
                    log.warn(
                            "Unable to attach screenshot to Extent report: {}",
                            e.getMessage()
                    );
                }
                log.error(
                        "Scenario FAILED: {} | Screenshot: {}",
                        scenario.getName(),
                        screenshotPath
                );
            } else {
                log.error(
                        "Scenario FAILED: {} | Screenshot NOT available",
                        scenario.getName()
                );
            }

        }
        // ==============================
        // Scenario Passed
        // ==============================
        else {
            if (test != null) {
                test.log(Status.PASS, "Scenario Passed: " + scenario.getName());
            }
            log.info("Scenario PASSED: {}", scenario.getName());
        }

        // ==============================
        // Quit WebDriver (ThreadLocal-safe)
        // ==============================
        try {
            WebDriverFactory.quitDriver();
            log.info("WebDriver quit successfully for scenario: {}", scenario.getName());
        } catch (Exception e) {
            log.warn(
                    "Exception while quitting WebDriver for scenario {}: {}",
                    scenario.getName(),
                    e.getMessage()
            );
        } finally {
            driver = null;
        }
    }
}
