package pages;

import utility.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

/**
 * StudentPersonalInfoPage
 *
 * Represents Page 1 of the Add New Student flow.
 * Covers Personal Information section only.
 */
public class StudentPersonalInfoPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(StudentPersonalInfoPage.class);

    // =========================
    // Page 1 – Personal Info Locators
    // =========================

    @FindBy(xpath = "//button[normalize-space()='Add New Student']")
    private WebElement addNewStudentButton;

    @FindBy(xpath = "//div[@class='input-filed']//input[@class='form-control custom-input ']")
    private WebElement firstNameField;

    @FindBy(xpath = "//span[normalize-space()='Last Name']/following-sibling::input")
    private WebElement lastNameField;

    @FindBy(xpath = "//input[@class='custom-input__field']")
    private WebElement dobField;

    @FindBy(className = "react-datepicker__year-select")
    private WebElement yearDropdown;

    @FindBy(css = "input.PhoneInputInput")
    private WebElement phoneNumberField;

    @FindBy(xpath = "//select[@class='select-dropdown form-select custom-input']")
    private WebElement nationalityDropdown;

    @FindBy(xpath = "//button[normalize-space()='Continue']")
    private WebElement continueButton;

    // =========================
    // Constructor
    // =========================

    public StudentPersonalInfoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        PageFactory.initElements(driver, this);
    }

    // =========================
    // Actions
    // =========================

    public void clickAddNewStudent() {
        wait.until(ExpectedConditions.elementToBeClickable(addNewStudentButton)).click();
        logger.info("Clicked 'Add New Student' button.");
    }

    public void enterFirstName(String firstName) {
        wait.until(ExpectedConditions.visibilityOf(firstNameField)).sendKeys(firstName);
        logger.info("Entered first name: {}", firstName);
    }

    public void enterLastName(String lastName) {
        wait.until(ExpectedConditions.visibilityOf(lastNameField)).sendKeys(lastName);
        logger.info("Entered last name: {}", lastName);
    }

    /**
     * Date picker selection – reused safely from old page
     */
    public void selectDateOfBirth(String year, String day) {
        wait.until(ExpectedConditions.elementToBeClickable(dobField)).click();
        wait.until(ExpectedConditions.visibilityOf(yearDropdown));
        new Select(yearDropdown).selectByValue(year);

        String dayXpath = "//div[@aria-label[contains(., '" + year + "')]][contains(@aria-label, '" + day + "')]";
        WebElement dayElement = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(dayXpath)));
        dayElement.click();

        logger.info("Selected DOB: Year={}, Day={}", year, day);
    }

    public void enterPhoneNumber(String phoneNumber) {
        wait.until(ExpectedConditions.visibilityOf(phoneNumberField)).sendKeys(phoneNumber);
        logger.info("Entered phone number.");
    }

    public void selectNationality(String nationality) {
        new Select(nationalityDropdown).selectByVisibleText(nationality);
        logger.info("Selected nationality: {}", nationality);
    }

    public void clickContinue() {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", continueButton);
            wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
            logger.info("Clicked Continue button on Personal Info page.");
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueButton);
            logger.info("Clicked Continue button using JS fallback.");
        }
    }
}