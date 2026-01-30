package pages;

import utility.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LeftNavigationPanel
 *
 * Represents the persistent left-side navigation menu
 * that appears across multiple pages after login.
 *
 * Contains ONLY left navigation related locators and actions.
 */
public class LeftNavigationPanel {

    private WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(LeftNavigationPanel.class);

    // =====================
    // Left Panel Locators
    // =====================

    @FindBy(xpath = "//span[normalize-space()='My School']")
    private WebElement mySchoolLink;

    @FindBy(xpath = "//a[@href='/student']")
    private WebElement studentsLink;

    // =====================
    // Constructor
    // =====================

    public LeftNavigationPanel(org.openqa.selenium.WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // =====================
    // Actions
    // =====================

    public void clickMySchool() {
        wait.until(ExpectedConditions.elementToBeClickable(mySchoolLink)).click();
        logger.info("Clicked 'My School' in left navigation panel.");
    }

    public void clickStudents() {
        wait.until(ExpectedConditions.elementToBeClickable(studentsLink)).click();
        logger.info("Clicked 'Students' in left navigation panel.");
    }

    public boolean isMySchoolVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(mySchoolLink)).isDisplayed();
        } catch (Exception e) {
            logger.warn("'My School' link is not visible in left navigation panel.");
            return false;
        }
    }
}
