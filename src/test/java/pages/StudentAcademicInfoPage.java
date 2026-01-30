package pages;

import utility.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

/**
 * StudentAcademicInfoPage
 *
 * Represents Page 2 of the Add New Student flow.
 * Covers School / Academic Information only.
 */
public class StudentAcademicInfoPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(StudentAcademicInfoPage.class);

    // =========================
    // Page 2 – Academic Info Locators
    // =========================

    @FindBy(xpath = "//div[@class='input-filed']//select[@class='select-dropdown form-select custom-input ']")
    private WebElement levelDropdown;

    @FindBy(css = "body > div:nth-child(3) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > " +
            "div:nth-child(2) > div:nth-child(2) > div:nth-child(1) > div:nth-child(3) > " +
            "div:nth-child(1) > select:nth-child(2)")
    private WebElement gradeDropdown;

    @FindBy(xpath = "//div[3]//div[1]//select[1]")
    private WebElement classroomDropdown;

    @FindBy(xpath = "//select[@class='select-dropdown form-select custom-input']")
    private WebElement timingDropdown;

    @FindBy(xpath = "//span[normalize-space()='M']")
    private WebElement mondayCheckbox;

    @FindBy(css = "body > div:nth-child(3) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > " +
            "div:nth-child(2) > div:nth-child(2) > div:nth-child(1) > div:nth-child(6) > " +
            "div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > label:nth-child(1) > span:nth-child(2)")
    private WebElement tuesdayCheckbox;

    @FindBy(xpath = "//div[6]//div[1]//select[1]")
    private WebElement termsDropdown;

    @FindBy(xpath = "//button[normalize-space()='Continue']")
    private WebElement continueButton;

    // =========================
    // Constructor
    // =========================

    public StudentAcademicInfoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    // =========================
    // Actions
    // =========================

    public void selectLevel(String level) {
        new Select(levelDropdown).selectByVisibleText(level);
        logger.info("Selected level: {}", level);
    }

    public void selectGrade(String grade) {
        new Select(gradeDropdown).selectByVisibleText(grade);
        logger.info("Selected grade: {}", grade);
    }

    public void selectClassroom(String classroom) {
        new Select(classroomDropdown).selectByVisibleText(classroom);
        logger.info("Selected classroom: {}", classroom);
    }

    public void selectTiming(String timing) {
        new Select(timingDropdown).selectByVisibleText(timing);
        logger.info("Selected timing: {}", timing);
    }

    public void selectDaysPerWeek(String... days) {
        for (String day : days) {
            if (day.equalsIgnoreCase("M")) {
                mondayCheckbox.click();
                logger.info("Selected Monday.");
            }
            if (day.equalsIgnoreCase("T")) {
                tuesdayCheckbox.click();
                logger.info("Selected Tuesday.");
            }
        }
    }

    public void selectTerms(String term) {
        new Select(termsDropdown).selectByVisibleText(term);
        logger.info("Selected term: {}", term);
    }

    public void clickContinue() {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", continueButton);
            wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
            logger.info("Clicked Continue button on Academic Info page.");
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueButton);
            logger.info("Clicked Continue button using JS fallback on Academic Info page.");
        }
    }
}