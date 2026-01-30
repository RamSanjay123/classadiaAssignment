package utility;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentReporter {

    private static ExtentReports extent;

    public static ExtentReports getReportObject() {
        if (extent == null) {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String reportPath = System.getProperty("user.dir") + File.separator + "target" + File.separator + "ExtentReports" + File.separator + "TestReport_" + timestamp + ".html";

            File reportDir = new File(System.getProperty("user.dir") + File.separator + "target" + File.separator + "ExtentReports" + File.separator);
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }

            ExtentSparkReporter reporter = new ExtentSparkReporter(reportPath);
            reporter.config().setReportName("Classadia Automation Results");
            reporter.config().setDocumentTitle("Test Results");
            reporter.config().setTheme(Theme.STANDARD);
            reporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(reporter);
            extent.setSystemInfo("Tester", "Your Name");
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            // Add logging for initialization
            LoggerUtil.getLogger(ExtentReporter.class).info("ExtentReports initialized at: {}", reportPath);
        }
        return extent;
    }

    public static void flushReport() {
        if (extent != null) {
            extent.flush();
            LoggerUtil.getLogger(ExtentReporter.class).info("ExtentReports flushed.");
        }
    }
}
