package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utility.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentBulkUploadPage
 *
 * Represents the "Add Student in Bulk" page.
 * Handles file upload, document check, reading uploaded data,
 * and save actions.
 */
public class StudentBulkUploadPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(StudentBulkUploadPage.class);

    // =========================
    // Locators
    // =========================

    private final By addStudentInBulkButton =
            By.xpath("//button[normalize-space()='Add Student in Bulk']");

    // IMPORTANT: Selenium uploads file ONLY via input[type='file']
    private final By fileUploadInput =
            By.cssSelector("input[type='file']");

    private final By checkDocumentButton =
            By.xpath("//button[normalize-space()='Check Document']");

    private final By uploadedStudentsTable =
            By.cssSelector("table.table-bulk-student");

    private final By uploadedTableRows =
            By.cssSelector("table.table-bulk-student tbody tr");

    private final By saveStudentButton =
            By.xpath("//button[normalize-space()='Save Student']");

    // =========================
    // Constructor
    // =========================

    public StudentBulkUploadPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    // =========================
    // Actions
    // =========================

    public void clickAddStudentInBulk() {
        wait.until(ExpectedConditions.elementToBeClickable(addStudentInBulkButton)).click();
        logger.info("Clicked 'Add Student in Bulk' button.");
    }

    /**
     * Uploads the bulk student Excel file.
     * File must exist under src/test/resources/testdata
     */
    public void uploadBulkStudentFile(String fileName) {
        try {
            Path path = Paths.get("src/test/resources/testdata", fileName);
            String absolutePath = path.toAbsolutePath().toString();

            WebElement uploadInput =
                    wait.until(ExpectedConditions.presenceOfElementLocated(fileUploadInput));

            uploadInput.sendKeys(absolutePath);
            logger.info("Uploaded bulk student file: {}", absolutePath);

        } catch (Exception e) {
            logger.error("Failed to upload bulk student file.", e);
            throw e;
        }
    }

    public void clickCheckDocument() {
        wait.until(ExpectedConditions.elementToBeClickable(checkDocumentButton)).click();
        logger.info("Clicked 'Check Document' button.");

        // Wait until table with uploaded data is visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(uploadedStudentsTable));
        logger.info("Bulk student data table is visible.");
    }

    /**
     * Reads uploaded student names from the bulk upload table.
     * This must be called AFTER clicking "Check Document"
     * and BEFORE clicking "Save Student".
     */
    public List<String> getUploadedStudentNames() {

        List<String> studentNames = new ArrayList<>();

        List<WebElement> rows =
                wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(uploadedTableRows));

        for (WebElement row : rows) {

            List<WebElement> cells = row.findElements(By.tagName("td"));

            if (cells.size() >= 2) {
                String firstName = cells.get(0).getText().trim();
                String lastName  = cells.get(1).getText().trim();

                String fullName = firstName + " " + lastName;
                studentNames.add(fullName);

                logger.info("Captured uploaded student from bulk table: {}", fullName);
            }
        }

        logger.info("Total uploaded students captured from table: {}", studentNames.size());
        return studentNames;
    }

    public void clickSaveStudents() {
        wait.until(ExpectedConditions.elementToBeClickable(saveStudentButton)).click();
        logger.info("Clicked 'Save Student' button.");
    }
}
