package utility;

import org.testng.IExecutionListener;
import org.apache.logging.log4j.Logger;

public class ExtentSuiteListener implements IExecutionListener {

    private static final Logger logger = LoggerUtil.getLogger(ExtentSuiteListener.class);

    @Override
    public void onExecutionStart() {
        logger.info("=== Test Suite Starting — Initializing ExtentReports ===");
        ExtentReporter.getReportObject();
    }

    @Override
    public void onExecutionFinish() {
        logger.info("=== Test Suite Finished — Flushing ExtentReports ===");
        ExtentReporter.flushReport();
    }
}