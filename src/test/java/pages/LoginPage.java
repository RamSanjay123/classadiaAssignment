package pages; 
import utility.LoggerUtil; 
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private WebDriver driver; 
    private WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(LoginPage.class);

    // Locators
    @FindBy(xpath = "//input[@placeholder='Email address']")
    private WebElement emailAddressField;

    @FindBy(xpath = "//input[@id='signin-password']")
    private WebElement passwordField;

    @FindBy(xpath = "//button[normalize-space()='Login']")
    private WebElement loginButton;

    // what is the use of this function
    // Author: Sanjay
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20)); // Increased wait time
        PageFactory.initElements(driver, this);
    }

    public void enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOf(emailAddressField));
        emailAddressField.sendKeys(email);
        logger.info("Entered email: {}", email);
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOf(passwordField));
        passwordField.sendKeys(password);
        logger.info("Entered password.");
    }

    public void clickLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginButton.click();
        logger.info("Clicked Login button.");
    }
    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        logger.info("Login attempt completed.");
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}