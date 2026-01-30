package pages;

import utility.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

/**
 * StudentParentInfoPage
 *
 * Represents Page 3 of the Add New Student flow.
 * Covers Parent Information and Finish action.
 */
public class StudentParentInfoPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(StudentParentInfoPage.class);

    // =========================
    // Page 3 – Parent Info Locators
    // =========================

    @FindBy(css = "body > div:nth-child(3) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > " +
            "div:nth-child(2) > div:nth-child(2) > div:nth-child(1) > div:nth-child(2) > " +
            "div:nth-child(1) > input:nth-child(2)")
    private WebElement parentFirstNameField;

    @FindBy(css = "body > div:nth-child(3) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > " +
            "div:nth-child(2) > div:nth-child(2) > div:nth-child(1) > div:nth-child(3) > " +
            "div:nth-child(1) > input:nth-child(2)")
    private WebElement parentLastNameField;

    @FindBy(xpath = "//div[3]//div[1]//select[1]")
    private WebElement relationshipDropdown;

    @FindBy(xpath = "//div[5]//div[1]//input[1]")
    private WebElement parentEmailField;

    @FindBy(xpath = "//select[@class='select-dropdown form-select custom-input']")
    private WebElement countryDropdown;

    @FindBy(xpath = "//div[7]//div[1]//input[1]")
    private WebElement stateField;

    @FindBy(xpath = "//div[8]//div[1]//input[1]")
    private WebElement cityField;

    @FindBy(xpath = "//button[normalize-space()='Finish']")
    private WebElement finishButton;

    // =========================
    // Constructor
    // =========================

    public StudentParentInfoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    // =========================
    // Actions
    // =========================

    public void enterParentFirstName(String firstName) {
        wait.until(ExpectedConditions.visibilityOf(parentFirstNameField)).sendKeys(firstName);
        logger.info("Entered parent first name: {}", firstName);
    }

    public void enterParentLastName(String lastName) {
        wait.until(ExpectedConditions.visibilityOf(parentLastNameField)).sendKeys(lastName);
        logger.info("Entered parent last name: {}", lastName);
    }

    public void selectRelationship(String relationship) {
        new Select(relationshipDropdown).selectByVisibleText(relationship);
        logger.info("Selected relationship: {}", relationship);
    }

    public void enterParentEmail(String email) {
        wait.until(ExpectedConditions.visibilityOf(parentEmailField)).sendKeys(email);
        logger.info("Entered parent email.");
    }

    public void selectParentCountry(String country) {
        new Select(countryDropdown).selectByVisibleText(country);
        logger.info("Selected parent country: {}", country);
    }

    public void enterParentState(String state) {
        wait.until(ExpectedConditions.visibilityOf(stateField)).sendKeys(state);
        logger.info("Entered parent state: {}", state);
    }

    public void enterParentCity(String city) {
        wait.until(ExpectedConditions.visibilityOf(cityField)).sendKeys(city);
        logger.info("Entered parent city: {}", city);
    }

    public void clickFinish() {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", finishButton);
            wait.until(ExpectedConditions.elementToBeClickable(finishButton)).click();
            logger.info("Clicked Finish button on Parent Info page.");
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", finishButton);
            logger.info("Clicked Finish button using JS fallback on Parent Info page.");
        }
    }
}
