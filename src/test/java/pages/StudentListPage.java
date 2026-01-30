package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchSessionException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utility.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Page Object for the "My Students" list page.
 *
 * Supports:
 *  - Success message after registration.
 *  - Verifying student exists and is Active.
 *  - Selecting status filter (Inactive / Active) via the status dropdown.
 *  - Verifying all rows across pages have the expected status.
 *  - Selecting Grade filter options and verifying Grade column across all pages.
 *  - Selecting Room filter options and verifying Room column across all pages.
 *  - Selecting Day Per Week options and verifying Days column across all pages.
 *  - Verifying "Students Per Page" options (10, 25, 50, 100).
 */
public class StudentListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final Logger logger = LoggerUtil.getLogger(StudentListPage.class);

    // Locators for table
    private final By tableWrapperLocator = By.cssSelector("div.table-wrapper");
    private final By tableBodyLocator = By.cssSelector("div.table-wrapper table.table tbody");
    private final By tableRowsLocator = By.cssSelector("div.table-wrapper table.table tbody tr");
    private final By statusButtonInRowLocator = By.cssSelector("td:last-child button");

    // Locators for pagination
    private final By nextButtonLocator = By.xpath(
            "//div[contains(@class,'link-button')][.//span[contains(normalize-space(.),'Next')]]"
    );

    // Page 1 button in pagination when we reset after changing Students Per Page
    private final By firstPageButtonLocator = By.xpath(
            "//nav[contains(@class,'MuiPagination-root')]//button[" +
                    "contains(@aria-label,'page 1') or @aria-label='Go to page 1'" +
                    "]"
    );

    // Status dropdown
    private final By statusDropdownCandidatesLocator =
            By.xpath("//div[@class='mr-2 ']//div//div[@aria-label='Dropdown select']");

    // Grade & Rooms dropdowns share similar structure
    private final By gradeDropdownCandidatesLocator =
            By.xpath("//div[@class='mr-2']//div//div[@aria-label='Dropdown select']");
    private final By roomsDropdownCandidatesLocator =
            By.xpath("//div[@class='mr-2']//div//div[@aria-label='Dropdown select']");

    // Day Per Week (multi-select) dropdown
    private final By dayPerWeekDropdownLocator =
            By.cssSelector("div.table-div div.table-sort-bar div.mr-2 div div[aria-label='Dropdown select'].selected-weekDays");

    // React dropdown menu container (used by Status, Grade, Rooms, Day Per Week)
    private final By reactDropdownMenuLocator =
            By.cssSelector("div.react-dropdown-select-dropdown");

    // Dropdown item elements inside the react-dropdown-select menu
    private final By dropdownItemLocator =
            By.cssSelector("div.react-dropdown-select-dropdown .react-dropdown-select-item");

    // Students Per Page dropdown in footer
    private final By studentsPerPageDropdownLocator =
            By.cssSelector("div.table-footer select.select-dropdown.custom-input");

    // Debug info for failing verifications
    private String lastVerificationDebugInfo = "";
    
 // ==============================
 // Sorting locators
 // ==============================
 private final By studentNameSortIcon =
         By.xpath("//th[normalize-space()='Students Name']//img[@class='ml-1 fa-sort']");

 private final By studentIdSortIcon =
         By.xpath("//th[normalize-space()='Student ID']//img[@class='ml-1 fa-sort']");


    public StudentListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        PageFactory.initElements(driver, this);
    }

    public String getLastVerificationDebugInfo() {
        return lastVerificationDebugInfo;
    }

    // -----------------------------
    // Helpers for status matching
    // -----------------------------

    private boolean rowStatusMatches(String expectedStatus, String cellText) {
        if (cellText == null) cellText = "";
        String exp = expectedStatus.toLowerCase().trim();
        String act = cellText.toLowerCase().trim();

        if (exp.contains("inactive")) {
            return act.contains("inactive");
        } else if (exp.contains("active")) {
            return act.contains("active") && !act.contains("inactive");
        } else {
            return act.contains(exp);
        }
    }

    private void waitForTableBody(long timeoutMs) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofMillis(timeoutMs));
        w.until(ExpectedConditions.presenceOfElementLocated(tableBodyLocator));
    }

    // -----------------------------
    // Status dropdown
    // -----------------------------

    private WebElement findStatusDropdown() {
        List<WebElement> candidates = driver.findElements(statusDropdownCandidatesLocator);
        if (candidates.isEmpty()) {
            logger.warn("No status dropdown candidates found with locator: {}", statusDropdownCandidatesLocator);
            return null;
        }

        for (WebElement el : candidates) {
            try {
                WebElement labelSpan = el.findElement(
                        By.cssSelector(".react-dropdown-select-content span, .react-dropdown-select-content div"));
                String txt = labelSpan.getText().trim();
                if (txt.equalsIgnoreCase("Status")
                        || txt.equalsIgnoreCase("Inactive")
                        || txt.equalsIgnoreCase("Active")
                        || txt.equalsIgnoreCase("All")) {
                    logger.debug("Selected this element as status dropdown with label: {}", txt);
                    return el;
                }
            } catch (Exception ignore) {}
        }

        logger.debug("Using first candidate as status dropdown (no explicit label match).");
        return candidates.get(0);
    }

    // -----------------------------
    // Grade & Rooms dropdown finders
    // -----------------------------

    private WebElement findGradeDropdown() {
        List<WebElement> candidates = driver.findElements(gradeDropdownCandidatesLocator);
        if (candidates.isEmpty()) {
            logger.warn("No grade dropdown candidates found with locator: {}", gradeDropdownCandidatesLocator);
            return null;
        }

        for (WebElement el : candidates) {
            try {
                WebElement labelSpan = el.findElement(
                        By.cssSelector(".react-dropdown-select-content span, .react-dropdown-select-content div"));
                String txt = labelSpan.getText().trim();
                if (txt.equalsIgnoreCase("Grade")) {
                    logger.debug("Selected this element as grade dropdown with label: {}", txt);
                    return el;
                }
            } catch (Exception ignore) {}
        }

        logger.warn("No explicit 'Grade' label found among grade dropdown candidates. Using first candidate as fallback.");
        return candidates.get(0);
    }

    private WebElement findRoomsDropdown() {
        // 1) Try via sort-bar indexing: Status(0), Grade(1), Rooms(2), DayPerWeek(3)
        try {
            WebElement sortBar = driver.findElement(By.cssSelector("div.table-div div.table-sort-bar"));
            List<WebElement> dropdownsInBar = sortBar.findElements(
                    By.xpath(".//div[contains(@class,'mr-2')]//div[@aria-label='Dropdown select']")
            );

            if (dropdownsInBar.size() >= 3) {
                WebElement rooms = dropdownsInBar.get(2);
                logger.debug("Rooms dropdown selected by index (3rd filter in sort bar). Total dropdowns found: {}",
                        dropdownsInBar.size());
                return rooms;
            } else {
                logger.warn("Expected at least 3 dropdowns in sort bar, found {}", dropdownsInBar.size());
            }
        } catch (Exception e) {
            logger.warn("Indexed Rooms dropdown locate failed: {}", e.getMessage());
        }

        // 2) Fallback to label-based old logic
        List<WebElement> candidates = driver.findElements(roomsDropdownCandidatesLocator);
        if (candidates.isEmpty()) {
            logger.warn("No rooms dropdown candidates found with locator: {}", roomsDropdownCandidatesLocator);
            return null;
        }

        for (WebElement el : candidates) {
            try {
                WebElement labelSpan = el.findElement(
                        By.cssSelector(".react-dropdown-select-content span, .react-dropdown-select-content div"));
                String txt = labelSpan.getText().trim();
                String lower = txt.toLowerCase();

                if (lower.equals("rooms")) {
                    logger.debug("Selected this element as rooms dropdown with label 'Rooms'.");
                    return el;
                }

                if (lower.equals("status") || lower.equals("grade") || lower.contains("day per week")) {
                    continue;
                }

                logger.debug("Selected this element as rooms dropdown by exclusion heuristic. Label text now: '{}'", txt);
                return el;

            } catch (Exception ignore) {}
        }

        logger.debug("Using first candidate as rooms dropdown (fallback).");
        return candidates.get(0);
    }

    // -----------------------------
    // Status filter select
    // -----------------------------

    public void selectStatusFilter(String status) {
        lastVerificationDebugInfo = "";
        String desired = status.trim();
        logger.info("Selecting status filter: '{}'", desired);

        try {
            WebElement dropdown = null;
            for (int i = 0; i < 3 && dropdown == null; i++) {
                dropdown = findStatusDropdown();
                if (dropdown == null) {
                    Thread.sleep(300);
                }
            }
            if (dropdown == null) {
                lastVerificationDebugInfo = "Status dropdown not found.";
                logger.error(lastVerificationDebugInfo);
                return;
            }

            wait.until(ExpectedConditions.elementToBeClickable(dropdown));
            dropdown.click();
            logger.debug("Clicked status dropdown.");

            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));

            By optionLocator = By.xpath(".//*[normalize-space(text())='" + desired + "']");
            WebElement option = menu.findElement(optionLocator);
            wait.until(ExpectedConditions.elementToBeClickable(option));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
            option.click();
            logger.info("Clicked status option '{}' inside dropdown.", desired);

            wait.until(ExpectedConditions.invisibilityOf(menu));

            boolean stable = waitUntilTableShowsStatusOnCurrentPage(desired, 10000);
            if (!stable) {
                logger.warn("After selecting status '{}', current page did not fully stabilise. Debug: {}",
                        desired, lastVerificationDebugInfo);
            } else {
                logger.info("Current page appears filtered by status '{}'.", desired);
            }

        } catch (NoSuchSessionException nss) {
            lastVerificationDebugInfo = "Session invalid while selecting status '" + status + "'";
            logger.error(lastVerificationDebugInfo);
        } catch (Exception e) {
            lastVerificationDebugInfo = "Exception in selectStatusFilter('" + status + "'): " + e.getMessage();
            logger.error(lastVerificationDebugInfo, e);
        }
    }

    public boolean waitUntilTableShowsStatusOnCurrentPage(String expectedStatus, long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        String exp = expectedStatus;

        while (System.currentTimeMillis() < end) {
            try {
                waitForTableBody(3000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    Thread.sleep(400);
                    continue;
                }

                boolean allMatch = true;
                int index = 0;
                List<String> firstFew = new ArrayList<>();

                for (WebElement row : rows) {
                    index++;
                    String statusText = "";
                    try {
                        WebElement statusBtn = row.findElement(statusButtonInRowLocator);
                        statusText = statusBtn.getText().trim();
                    } catch (NoSuchElementException ne) {
                        try {
                            WebElement lastTd = row.findElement(By.xpath("./td[last()]"));
                            statusText = lastTd.getText().trim();
                        } catch (NoSuchElementException ignore) {
                            statusText = "";
                        }
                    }

                    if (firstFew.size() < 5) {
                        firstFew.add("ROW#" + index + " => '" + statusText + "'");
                    }

                    if (!rowStatusMatches(exp, statusText)) {
                        allMatch = false;
                        break;
                    }
                }

                if (allMatch) {
                    logger.debug("Current page rows all show status '{}'. Sample: {}", exp, firstFew);
                    return true;
                }

                Thread.sleep(400);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while waiting for table to show '" + expectedStatus + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (TimeoutException te) {
                // retry
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception while waiting for table status '" + expectedStatus + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }
        }

        lastVerificationDebugInfo =
                "Timed out waiting for current page rows to show status '" + expectedStatus + "'";
        logger.warn(lastVerificationDebugInfo);
        return false;
    }

    public boolean verifyAllRowsHaveStatusAcrossPages(String expectedStatus) {
        lastVerificationDebugInfo = "";
        logger.info("Verifying all rows across pages have status '{}'", expectedStatus);

        int pageIndex = 0;
        final int MAX_PAGES = 100;

        while (true) {
            pageIndex++;

            try {
                waitForTableBody(5000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    lastVerificationDebugInfo = "Page " + pageIndex + " has 0 rows after filter '" + expectedStatus + "'";
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }

                List<String> firstFew = new ArrayList<>();
                int idx = 0;
                for (WebElement row : rows) {
                    idx++;
                    String statusText = "";
                    try {
                        WebElement statusBtn = row.findElement(statusButtonInRowLocator);
                        statusText = statusBtn.getText().trim();
                    } catch (NoSuchElementException ne) {
                        try {
                            WebElement lastTd = row.findElement(By.xpath("./td[last()]"));
                            statusText = lastTd.getText().trim();
                        } catch (NoSuchElementException ignore) {
                            statusText = "";
                        }
                    }

                    if (firstFew.size() < 10) {
                        firstFew.add("ROW#" + idx + " => '" + statusText + "'");
                    }

                    if (!rowStatusMatches(expectedStatus, statusText)) {
                        String url;
                        try {
                            url = driver.getCurrentUrl();
                        } catch (Exception e) {
                            url = "UNAVAILABLE (session invalid)";
                        }
                        lastVerificationDebugInfo =
                                "Page=" + pageIndex +
                                        " FirstRows=" + firstFew +
                                        " MismatchRow#" + idx + " statusText='" + statusText + "'" +
                                        " CurrentURL=" + url;
                        logger.warn("verifyAllRowsHaveStatusAcrossPages mismatch: {}", lastVerificationDebugInfo);
                        return false;
                    }
                }

                logger.debug("Page {} OK for status '{}'. Sample rows: {}", pageIndex, expectedStatus, firstFew);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while verifying rows for status '" + expectedStatus + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception verifying page " + pageIndex + ": " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }

            WebElement nextBtn = findNextButton();
            if (nextBtn != null && isNextEnabled(nextBtn) && pageIndex < MAX_PAGES) {
                logger.debug("Moving to next page from page {}", pageIndex);
                try {
                    WebElement oldBody = driver.findElement(tableBodyLocator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                    clickUsingJS(nextButtonLocator);
                    wait.until(ExpectedConditions.stalenessOf(oldBody));
                    waitForTableBody(5000);
                } catch (Exception e) {
                    lastVerificationDebugInfo = "Failed to paginate to next page: " + e.getMessage();
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }
            } else {
                break; // no more pages
            }
        }

        lastVerificationDebugInfo = "All scanned rows across " + pageIndex + " page(s) matched status '" + expectedStatus + "'";
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    private WebElement findNextButton() {
        try {
            List<WebElement> elems = driver.findElements(nextButtonLocator);
            for (WebElement el : elems) {
                if (el.isDisplayed()) return el;
            }
        } catch (Exception e) {
            logger.debug("findNextButton exception: {}", e.getMessage());
        }
        return null;
    }

    private boolean isNextEnabled(WebElement nextBtn) {
        try {
            String cls = nextBtn.getAttribute("class");
            if (cls != null && cls.toLowerCase().contains("disabled")) return false;
            String aria = nextBtn.getAttribute("aria-disabled");
            if (aria != null && (aria.equalsIgnoreCase("true") || aria.equalsIgnoreCase("disabled"))) return false;
            return nextBtn.isEnabled();
        } catch (Exception e) {
            logger.debug("isNextEnabled exception: {}", e.getMessage());
            return false;
        }
    }

    // -----------------------------
    // Grade helpers & verification
    // -----------------------------

    public boolean waitUntilTableShowsGradeOnCurrentPage(String expectedGrade, long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        String exp = expectedGrade != null ? expectedGrade.trim() : "";

        while (System.currentTimeMillis() < end) {
            try {
                waitForTableBody(3000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    Thread.sleep(400);
                    continue;
                }

                boolean allMatch = true;
                int index = 0;
                List<String> firstFew = new ArrayList<>();

                for (WebElement row : rows) {
                    index++;
                    String gradeText = "";
                    try {
                        WebElement gradeCell = row.findElement(By.xpath("./td[5]"));
                        gradeText = gradeCell.getText().trim();
                    } catch (NoSuchElementException ignore) {
                        gradeText = "";
                    }

                    if (firstFew.size() < 5) {
                        firstFew.add("ROW#" + index + " => '" + gradeText + "'");
                    }

                    if (!gradeText.equalsIgnoreCase(exp)) {
                        allMatch = false;
                        break;
                    }
                }

                if (allMatch) {
                    logger.debug("Current page rows all show grade '{}'. Sample: {}", exp, firstFew);
                    return true;
                }

                Thread.sleep(400);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while waiting for table to show grade '" + expectedGrade + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (TimeoutException te) {
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception while waiting for table grade '" + expectedGrade + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }
        }

        lastVerificationDebugInfo =
                "Timed out waiting for current page rows to show grade '" + expectedGrade + "'";
        logger.warn(lastVerificationDebugInfo);
        return false;
    }

    public boolean verifyAllRowsHaveGradeAcrossPages(String expectedGrade) {
        lastVerificationDebugInfo = "";
        String exp = expectedGrade != null ? expectedGrade.trim() : "";
        logger.info("Verifying all rows across pages have grade '{}'", exp);

        int pageIndex = 0;
        final int MAX_PAGES = 100;

        while (true) {
            pageIndex++;

            try {
                waitForTableBody(5000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    lastVerificationDebugInfo = "Page " + pageIndex + " has 0 rows after grade filter '" + exp + "'";
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }

                List<String> firstFew = new ArrayList<>();
                int idx = 0;
                for (WebElement row : rows) {
                    idx++;
                    String gradeText = "";
                    try {
                        WebElement gradeCell = row.findElement(By.xpath("./td[5]"));
                        gradeText = gradeCell.getText().trim();
                    } catch (NoSuchElementException ignore) {
                        gradeText = "";
                    }

                    if (firstFew.size() < 10) {
                        firstFew.add("ROW#" + idx + " => '" + gradeText + "'");
                    }

                    if (!gradeText.equalsIgnoreCase(exp)) {
                        String url;
                        try {
                            url = driver.getCurrentUrl();
                        } catch (Exception e) {
                            url = "UNAVAILABLE (session invalid)";
                        }
                        lastVerificationDebugInfo =
                                "Page=" + pageIndex +
                                        " FirstRows=" + firstFew +
                                        " MismatchRow#" + idx + " gradeText='" + gradeText + "'" +
                                        " ExpectedGrade='" + exp + "'" +
                                        " CurrentURL=" + url;
                        logger.warn("verifyAllRowsHaveGradeAcrossPages mismatch: {}", lastVerificationDebugInfo);
                        return false;
                    }
                }

                logger.debug("Page {} OK for grade '{}'. Sample rows: {}", pageIndex, exp, firstFew);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while verifying rows for grade '" + exp + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception verifying page " + pageIndex + " for grade '" + exp + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }

            WebElement nextBtn = findNextButton();
            if (nextBtn != null && isNextEnabled(nextBtn) && pageIndex < MAX_PAGES) {
                logger.debug("Moving to next page from page {} for grade '{}'", pageIndex, exp);
                try {
                    WebElement oldBody = driver.findElement(tableBodyLocator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                    clickUsingJS(nextButtonLocator);
                    wait.until(ExpectedConditions.stalenessOf(oldBody));
                    waitForTableBody(5000);
                } catch (Exception e) {
                    lastVerificationDebugInfo = "Failed to paginate to next page while verifying grade '" + exp + "': " + e.getMessage();
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }
            } else {
                break; // no more pages
            }
        }

        lastVerificationDebugInfo = "All scanned rows across " + pageIndex + " page(s) matched grade '" + exp + "'";
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    private List<String> collectAllGradeOptionsExcludingPlaceholder() {
        lastVerificationDebugInfo = "";
        List<String> grades = new ArrayList<>();

        try {
            WebElement dropdown = null;
            for (int i = 0; i < 3 && dropdown == null; i++) {
                dropdown = findGradeDropdown();
                if (dropdown == null) {
                    Thread.sleep(300);
                }
            }
            if (dropdown == null) {
                lastVerificationDebugInfo = "Grade dropdown not found for collecting options.";
                logger.error(lastVerificationDebugInfo);
                return grades;
            }

            wait.until(ExpectedConditions.elementToBeClickable(dropdown));
            dropdown.click();
            logger.debug("Clicked grade dropdown to collect options.");

            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));

            long end = System.currentTimeMillis() + 5000;
            while (System.currentTimeMillis() < end && grades.isEmpty()) {
                List<WebElement> optionElements = menu.findElements(By.xpath(".//span[@role='option']"));
                if (optionElements.isEmpty()) {
                    optionElements = menu.findElements(dropdownItemLocator);
                }

                List<String> found = new ArrayList<>();
                for (WebElement opt : optionElements) {
                    String txt = opt.getText().trim();
                    if (txt.isEmpty()) continue;
                    found.add(txt);
                }

                if (!found.isEmpty()) {
                    for (String g : found) {
                        if (g.equalsIgnoreCase("Grade")) {
                            logger.debug("Skipping placeholder 'Grade' in Grade dropdown.");
                            continue;
                        }
                        if (!grades.contains(g)) {
                            grades.add(g);
                        }
                    }
                }

                if (grades.isEmpty()) {
                    Thread.sleep(200);
                }
            }

            try {
                dropdown.click();
                wait.until(ExpectedConditions.invisibilityOf(menu));
            } catch (Exception ignore) {}

            if (grades.isEmpty()) {
                lastVerificationDebugInfo = "No real Grade options found; only placeholder 'Grade' or none.";
                logger.warn(lastVerificationDebugInfo);
            } else {
                logger.info("Collected Grade options (excluding 'Grade'): {}", grades);
            }

        } catch (Exception e) {
            lastVerificationDebugInfo = "Exception collecting Grade options: " + e.getMessage();
            logger.error(lastVerificationDebugInfo, e);
        }

        return grades;
    }

    public boolean verifyAllGradeFiltersAcrossPages() {
        lastVerificationDebugInfo = "";
        logger.info("Verifying all Grade filter options against Grade column across all pages.");

        List<String> gradeOptions = collectAllGradeOptionsExcludingPlaceholder();
        if (gradeOptions.isEmpty()) {
            if (lastVerificationDebugInfo == null || lastVerificationDebugInfo.isEmpty()) {
                lastVerificationDebugInfo = "No Grade options could be processed from dropdown.";
            }
            logger.error(lastVerificationDebugInfo);
            return false;
        }

        for (String grade : gradeOptions) {
            String label = grade.trim();
            logger.info("Verifying table for Grade filter option: '{}'", label);

            selectGradeFilter(label);

            boolean stable = waitUntilTableShowsGradeOnCurrentPage(label, 10000);
            if (!stable) {
                lastVerificationDebugInfo =
                        "Table did not stabilise for grade '" + label + "'. Previous: " + lastVerificationDebugInfo;
                logger.warn(lastVerificationDebugInfo);
                return false;
            }

            boolean allMatch = verifyAllRowsHaveGradeAcrossPages(label);
            if (!allMatch) {
                lastVerificationDebugInfo =
                        "Grade verification failed for grade '" + label + "'. Details: " + lastVerificationDebugInfo;
                logger.warn(lastVerificationDebugInfo);
                return false;
            }

            logger.info("Grade '{}' verified successfully across all pages.", label);
        }

        lastVerificationDebugInfo = "All Grade filters validated successfully: " + gradeOptions;
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    public void selectGradeFilter(String grade) {
        lastVerificationDebugInfo = "";
        String desired = grade != null ? grade.trim() : "";
        logger.info("Selecting Grade filter: '{}'", desired);

        try {
            WebElement dropdown = null;
            for (int i = 0; i < 3 && dropdown == null; i++) {
                dropdown = findGradeDropdown();
                if (dropdown == null) {
                    Thread.sleep(300);
                }
            }
            if (dropdown == null) {
                lastVerificationDebugInfo = "Grade dropdown not found.";
                logger.error(lastVerificationDebugInfo);
                return;
            }

            wait.until(ExpectedConditions.elementToBeClickable(dropdown));
            dropdown.click();
            logger.debug("Clicked grade dropdown for specific grade selection.");

            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));

            WebElement option;
            try {
                By optionLocator = By.xpath(".//*[normalize-space(text())='" + desired + "']");
                option = menu.findElement(optionLocator);
            } catch (NoSuchElementException ex) {
                List<WebElement> optionElements = menu.findElements(dropdownItemLocator);
                option = null;
                for (WebElement item : optionElements) {
                    String txt = item.getText().trim();
                    if (txt.equalsIgnoreCase("Grade")) {
                        continue;
                    }
                    String normalizedTxt = txt.replaceAll("\\s+", " ").trim();
                    String normalizedDesired = desired.replaceAll("\\s+", " ").trim();
                    if (normalizedTxt.equalsIgnoreCase(normalizedDesired)) {
                        option = item;
                        break;
                    }
                }
                if (option == null) {
                    lastVerificationDebugInfo = "Could not find grade option '" + desired + "' in dropdown.";
                    logger.error(lastVerificationDebugInfo);
                    try {
                        dropdown.click();
                        wait.until(ExpectedConditions.invisibilityOf(menu));
                    } catch (Exception ignore) {}
                    return;
                }
            }

            wait.until(ExpectedConditions.elementToBeClickable(option));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
            option.click();

            wait.until(ExpectedConditions.invisibilityOf(menu));
            logger.info("Selected Grade filter option: '{}'", desired);

            boolean stable = waitUntilTableShowsGradeOnCurrentPage(desired, 10000);
            if (!stable) {
                logger.warn("Current page did not fully stabilise for Grade '{}'. Debug: {}", desired, lastVerificationDebugInfo);
            }

        } catch (NoSuchSessionException nss) {
            lastVerificationDebugInfo = "Session invalid while selecting Grade '" + grade + "': " + nss.getMessage();
            logger.error(lastVerificationDebugInfo);
        } catch (Exception e) {
            lastVerificationDebugInfo = "Exception in selectGradeFilter('" + grade + "'): " + e.getMessage();
            logger.error(lastVerificationDebugInfo, e);
        }
    }

    // -----------------------------
    // Room helpers & verification
    // -----------------------------

    public boolean waitUntilTableShowsRoomOnCurrentPage(String expectedRoom, long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        String exp = expectedRoom != null ? expectedRoom.trim() : "";

        while (System.currentTimeMillis() < end) {
            try {
                waitForTableBody(3000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    Thread.sleep(400);
                    continue;
                }

                boolean allMatch = true;
                int index = 0;
                List<String> firstFew = new ArrayList<>();

                for (WebElement row : rows) {
                    index++;
                    String roomText = "";
                    try {
                        WebElement roomCell = row.findElement(By.xpath("./td[6]"));
                        roomText = roomCell.getText().trim();
                    } catch (NoSuchElementException ignore) {
                        roomText = "";
                    }

                    if (firstFew.size() < 5) {
                        firstFew.add("ROW#" + index + " => '" + roomText + "'");
                    }

                    if (!roomText.equalsIgnoreCase(exp)) {
                        allMatch = false;
                        break;
                    }
                }

                if (allMatch) {
                    logger.debug("Current page rows all show room '{}'. Sample: {}", exp, firstFew);
                    return true;
                }

                Thread.sleep(400);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while waiting for table to show room '" + expectedRoom + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (TimeoutException te) {
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception while waiting for table room '" + expectedRoom + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }
        }

        lastVerificationDebugInfo =
                "Timed out waiting for current page rows to show room '" + expectedRoom + "'";
        logger.warn(lastVerificationDebugInfo);
        return false;
    }

    public boolean verifyAllRowsHaveRoomAcrossPages(String expectedRoom) {
        lastVerificationDebugInfo = "";
        String exp = expectedRoom != null ? expectedRoom.trim() : "";
        logger.info("Verifying all rows across pages have room '{}'", exp);

        int pageIndex = 0;
        final int MAX_PAGES = 100;

        while (true) {
            pageIndex++;

            try {
                waitForTableBody(5000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    lastVerificationDebugInfo = "Page " + pageIndex + " has 0 rows after room filter '" + exp + "'";
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }

                List<String> firstFew = new ArrayList<>();
                int idx = 0;
                for (WebElement row : rows) {
                    idx++;
                    String roomText = "";
                    try {
                        WebElement roomCell = row.findElement(By.xpath("./td[6]"));
                        roomText = roomCell.getText().trim();
                    } catch (NoSuchElementException ignore) {
                        roomText = "";
                    }

                    if (firstFew.size() < 10) {
                        firstFew.add("ROW#" + idx + " => '" + roomText + "'");
                    }

                    if (!roomText.equalsIgnoreCase(exp)) {
                        String url;
                        try {
                            url = driver.getCurrentUrl();
                        } catch (Exception e) {
                            url = "UNAVAILABLE (session invalid)";
                        }
                        lastVerificationDebugInfo =
                                "Page=" + pageIndex +
                                        " FirstRows=" + firstFew +
                                        " MismatchRow#" + idx + " roomText='" + roomText + "'" +
                                        " ExpectedRoom='" + exp + "'" +
                                        " CurrentURL=" + url;
                        logger.warn("verifyAllRowsHaveRoomAcrossPages mismatch: {}", lastVerificationDebugInfo);
                        return false;
                    }
                }

                logger.debug("Page {} OK for room '{}'. Sample rows: {}", pageIndex, exp, firstFew);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while verifying rows for room '" + exp + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception verifying page " + pageIndex + " for room '" + exp + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }

            WebElement nextBtn = findNextButton();
            if (nextBtn != null && isNextEnabled(nextBtn) && pageIndex < MAX_PAGES) {
                logger.debug("Moving to next page from page {} for room '{}'", pageIndex, exp);
                try {
                    WebElement oldBody = driver.findElement(tableBodyLocator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                    clickUsingJS(nextButtonLocator);
                    wait.until(ExpectedConditions.stalenessOf(oldBody));
                    waitForTableBody(5000);
                } catch (Exception e) {
                    lastVerificationDebugInfo = "Failed to paginate to next page while verifying room '" + exp + "': " + e.getMessage();
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }
            } else {
                break; // no more pages
            }
        }

        lastVerificationDebugInfo = "All scanned rows across " + pageIndex + " page(s) matched room '" + exp + "'";
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    public void selectRoomFilter(String room) {
        lastVerificationDebugInfo = "";
        String desired = room != null ? room.trim() : "";
        logger.info("Selecting Room filter: '{}'", desired);

        try {
            WebElement dropdown = null;
            for (int i = 0; i < 3 && dropdown == null; i++) {
                dropdown = findRoomsDropdown();
                if (dropdown == null) {
                    Thread.sleep(300);
                }
            }
            if (dropdown == null) {
                lastVerificationDebugInfo = "Rooms dropdown not found.";
                logger.error(lastVerificationDebugInfo);
                return;
            }

            wait.until(ExpectedConditions.elementToBeClickable(dropdown));
            dropdown.click();
            logger.debug("Clicked rooms dropdown for specific room selection.");

            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));

            WebElement option;
            try {
                By optionLocator = By.xpath(".//*[normalize-space(text())='" + desired + "']");
                option = menu.findElement(optionLocator);
            } catch (NoSuchElementException ex) {
                List<WebElement> optionElements = menu.findElements(dropdownItemLocator);
                option = null;
                for (WebElement item : optionElements) {
                    String txt = item.getText().trim();
                    String normalizedTxt = txt.replaceAll("\\s+", " ").trim();
                    String normalizedDesired = desired.replaceAll("\\s+", " ").trim();
                    if (normalizedTxt.equalsIgnoreCase(normalizedDesired)) {
                        option = item;
                        break;
                    }
                }
                if (option == null) {
                    lastVerificationDebugInfo = "Could not find room option '" + desired + "' in dropdown.";
                    logger.error(lastVerificationDebugInfo);
                    try {
                        dropdown.click();
                        wait.until(ExpectedConditions.invisibilityOf(menu));
                    } catch (Exception ignore) {}
                    return;
                }
            }

            wait.until(ExpectedConditions.elementToBeClickable(option));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
            option.click();

            wait.until(ExpectedConditions.invisibilityOf(menu));
            logger.info("Selected Room filter option: '{}'", desired);

            boolean stable = waitUntilTableShowsRoomOnCurrentPage(desired, 10000);
            if (!stable) {
                logger.warn("Current page did not fully stabilise for Room '{}'. Debug: {}", desired, lastVerificationDebugInfo);
            }

        } catch (NoSuchSessionException nss) {
            lastVerificationDebugInfo = "Session invalid while selecting Room '" + room + "': " + nss.getMessage();
            logger.error(lastVerificationDebugInfo);
        } catch (Exception e) {
            lastVerificationDebugInfo = "Exception in selectRoomFilter('" + room + "'): " + e.getMessage();
            logger.error(lastVerificationDebugInfo, e);
        }
    }

    // -----------------------------
    // Day Per Week helpers & verification
    // -----------------------------

    public void selectSingleDayPerWeek(String dayName) {
        lastVerificationDebugInfo = "";
        String desired = dayName != null ? dayName.trim() : "";
        logger.info("Selecting single Day Per Week: '{}'", desired);

        try {
            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dayPerWeekDropdownLocator));
            dropdown.click();
            logger.debug("Clicked Day Per Week dropdown.");

            WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));

            // Clear existing selected tags
            try {
                List<WebElement> closeIcons = dropdown.findElements(
                        By.cssSelector(".react-dropdown-select-option-remove")
                );
                for (WebElement close : closeIcons) {
                    try {
                        close.click();
                        logger.debug("Clicked close icon to deselect previously selected day.");
                    } catch (Exception ignore) {}
                }
            } catch (Exception ignore) {}

            // Ensure menu visible
            try {
                if (!menu.isDisplayed()) {
                    dropdown.click();
                    menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));
                }
            } catch (Exception e) {
                dropdown.click();
                menu = wait.until(ExpectedConditions.visibilityOfElementLocated(reactDropdownMenuLocator));
            }

            WebElement option = null;
            String targetLower = desired.toLowerCase();

            List<WebElement> items = menu.findElements(dropdownItemLocator);
            for (WebElement item : items) {
                String txt = item.getText().trim();
                String lower = txt.toLowerCase();

                if (targetLower.startsWith("mon") && lower.contains("mon")) {
                    option = item;
                    break;
                } else if (targetLower.startsWith("tue") && lower.contains("tue")) {
                    option = item;
                    break;
                } else if (targetLower.startsWith("wed") && lower.contains("wed")) {
                    option = item;
                    break;
                } else if (targetLower.startsWith("thu") && lower.contains("thu")) {
                    option = item;
                    break;
                } else if (targetLower.startsWith("fri") && lower.contains("fri")) {
                    option = item;
                    break;
                }
            }

            if (option == null) {
                lastVerificationDebugInfo = "Could not find Day Per Week option for '" + desired + "'";
                logger.error(lastVerificationDebugInfo);
                return;
            }

            wait.until(ExpectedConditions.elementToBeClickable(option));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
            option.click();
            logger.info("Selected Day Per Week option '{}'.", desired);

            waitForTableBody(5000);

        } catch (NoSuchSessionException nss) {
            lastVerificationDebugInfo = "Session invalid while selecting Day Per Week '" + dayName + "': " + nss.getMessage();
            logger.error(lastVerificationDebugInfo);
        } catch (Exception e) {
            lastVerificationDebugInfo = "Exception in selectSingleDayPerWeek('" + dayName + "'): " + e.getMessage();
            logger.error(lastVerificationDebugInfo, e);
        }
    }

    private boolean rowHasDay(String expectedDay, WebElement row) {
        String exp = expectedDay.toLowerCase().trim();

        try {
            WebElement dayCell = row.findElement(By.xpath("./td[7]"));
            List<WebElement> letters = dayCell.findElements(By.cssSelector(".circle-container .letter"));
            for (WebElement letterObj : letters) {
                String txt = letterObj.getText().trim().toLowerCase();
                if (exp.startsWith("mon") && "m".equals(txt)) return true;
                if (exp.startsWith("tue") && "t".equals(txt)) return true;
                if (exp.startsWith("wed") && "w".equals(txt)) return true;
                if (exp.startsWith("thu") && "t".equals(txt)) return true;
                if (exp.startsWith("fri") && "f".equals(txt)) return true;
            }
            return false;
        } catch (NoSuchElementException ignore) {
            return false;
        }
    }

    public boolean waitUntilTableShowsDayOnCurrentPage(String expectedDay, long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        String exp = expectedDay != null ? expectedDay.trim().toLowerCase() : "";

        while (System.currentTimeMillis() < end) {
            try {
                waitForTableBody(3000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    Thread.sleep(400);
                    continue;
                }

                boolean allMatch = true;
                int index = 0;
                List<String> firstFew = new ArrayList<>();

                for (WebElement row : rows) {
                    index++;
                    boolean hasDay = rowHasDay(exp, row);

                    if (firstFew.size() < 5) {
                        firstFew.add("ROW#" + index + " => Has '" + exp + "'? " + hasDay);
                    }

                    if (!hasDay) {
                        allMatch = false;
                        break;
                    }
                }

                if (allMatch) {
                    logger.debug("Current page rows all show Day Per Week '{}'. Sample: {}", exp, firstFew);
                    return true;
                }

                Thread.sleep(400);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while waiting for table to show day '" + expectedDay + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (TimeoutException te) {
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception while waiting for table day '" + expectedDay + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }
        }

        lastVerificationDebugInfo =
                "Timed out waiting for current page rows to show Day Per Week '" + expectedDay + "'";
        logger.warn(lastVerificationDebugInfo);
        return false;
    }

    public boolean verifyAllRowsHaveDayAcrossPages(String expectedDay) {
        lastVerificationDebugInfo = "";
        String exp = expectedDay != null ? expectedDay.trim().toLowerCase() : "";
        logger.info("Verifying all rows across pages have Day Per Week '{}'", exp);

        int pageIndex = 0;
        final int MAX_PAGES = 100;

        while (true) {
            pageIndex++;

            try {
                waitForTableBody(5000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                if (rows.isEmpty()) {
                    lastVerificationDebugInfo = "Page " + pageIndex + " has 0 rows after Day Per Week filter '" + exp + "'";
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }

                List<String> firstFew = new ArrayList<>();
                int idx = 0;
                for (WebElement row : rows) {
                    idx++;
                    boolean hasDay = rowHasDay(exp, row);

                    if (firstFew.size() < 10) {
                        firstFew.add("ROW#" + idx + " => Has '" + exp + "'? " + hasDay);
                    }

                    if (!hasDay) {
                        String url;
                        try {
                            url = driver.getCurrentUrl();
                        } catch (Exception e) {
                            url = "UNAVAILABLE (session invalid)";
                        }
                        lastVerificationDebugInfo =
                                "Page=" + pageIndex +
                                        " FirstRows=" + firstFew +
                                        " MismatchRow#" + idx + " HasDay='" + hasDay + "'" +
                                        " ExpectedDay='" + exp + "'" +
                                        " CurrentURL=" + url;
                        logger.warn("verifyAllRowsHaveDayAcrossPages mismatch: {}", lastVerificationDebugInfo);
                        return false;
                    }
                }

                logger.debug("Page {} OK for Day Per Week '{}'. Sample rows: {}", pageIndex, exp, firstFew);

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while verifying rows for Day Per Week '" + exp + "'";
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception verifying page " + pageIndex + " for Day Per Week '" + exp + "': " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }

            WebElement nextBtn = findNextButton();
            if (nextBtn != null && isNextEnabled(nextBtn) && pageIndex < MAX_PAGES) {
                logger.debug("Moving to next page from page {} for Day Per Week '{}'", pageIndex, exp);
                try {
                    WebElement oldBody = driver.findElement(tableBodyLocator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                    clickUsingJS(nextButtonLocator);
                    wait.until(ExpectedConditions.stalenessOf(oldBody));
                    waitForTableBody(5000);
                } catch (Exception e) {
                    lastVerificationDebugInfo = "Failed to paginate to next page while verifying Day Per Week '" + exp + "': " + e.getMessage();
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }
            } else {
                break; // no more pages
            }
        }

        lastVerificationDebugInfo = "All scanned rows across " + pageIndex + " page(s) matched Day Per Week '" + exp + "'";
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    // -----------------------------
    // Students Per Page helpers & verification (Scenario 6)
    // -----------------------------

    /**
     * Select a page size (10 / 25 / 50 / 100) from the "Students Per Page" dropdown.
     * IMPORTANT: After changing the value, always go back to **page 1** so that
     * the combination (page index, page size) is valid and table has rows.
     */
    public void selectStudentsPerPage(int pageSize) {
        lastVerificationDebugInfo = "";
        logger.info("Selecting Students Per Page: {}", pageSize);

        try {
            WebElement dropdown = wait.until(
                    ExpectedConditions.elementToBeClickable(studentsPerPageDropdownLocator));

            Select select = new Select(dropdown);
            select.selectByValue(String.valueOf(pageSize));
            logger.debug("Students Per Page dropdown changed to {}", pageSize);

            // After changing per-page value explicitly click **page 1** in pagination.
            try {
                WebElement firstPageBtn = wait.until(
                        ExpectedConditions.elementToBeClickable(firstPageButtonLocator));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", firstPageBtn);
                clickUsingJS(firstPageButtonLocator);
                logger.debug("Clicked pagination 'page 1' after changing Students Per Page={}", pageSize);
            } catch (Exception e) {
                logger.warn("Could not click page 1 after changing Students Per Page={}. Reason: {}", pageSize, e.getMessage());
            }

            // Now wait for table body to appear with the new configuration.
            waitForTableBody(5000);
            logger.info("Students Per Page set to {} and table is visible on page 1.", pageSize);

        } catch (NoSuchSessionException nss) {
            lastVerificationDebugInfo = "Session invalid while selecting Students Per Page '" + pageSize + "': " + nss.getMessage();
            logger.error(lastVerificationDebugInfo);
        } catch (Exception e) {
            lastVerificationDebugInfo = "Exception in selectStudentsPerPage(" + pageSize + "): " + e.getMessage();
            logger.error(lastVerificationDebugInfo, e);
        }
    }

    /**
     * Verify that for a given Students Per Page value:
     *  - All intermediate pages (where "Next" is enabled) have exactly 'pageSize' rows.
     *  - The last page has between 1 and 'pageSize' rows (inclusive).
     */
    public boolean verifyStudentsPerPageAcrossPages(int pageSize) {
        lastVerificationDebugInfo = "";
        logger.info("Verifying Students Per Page='{}' across paginated results", pageSize);

        int pageIndex = 0;
        final int MAX_PAGES = 100;

        while (true) {
            pageIndex++;

            try {
                waitForTableBody(5000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);
                int rowCount = rows.size();

                if (rowCount == 0) {
                    lastVerificationDebugInfo = "Page " + pageIndex + " has 0 rows after selecting Students Per Page=" + pageSize;
                    logger.warn(lastVerificationDebugInfo);
                    return false;
                }

                WebElement nextBtn = findNextButton();
                boolean hasNext = nextBtn != null && isNextEnabled(nextBtn) && pageIndex < MAX_PAGES;

                if (hasNext) {
                    if (rowCount != pageSize) {
                        lastVerificationDebugInfo =
                                "Page " + pageIndex + " expected " + pageSize + " rows but found " + rowCount;
                        logger.warn(lastVerificationDebugInfo);
                        return false;
                    }
                } else {
                    if (rowCount > pageSize) {
                        lastVerificationDebugInfo =
                                "Last page " + pageIndex + " has " + rowCount + " rows which exceeds pageSize=" + pageSize;
                        logger.warn(lastVerificationDebugInfo);
                        return false;
                    }
                }

                logger.debug("Page {} OK for Students Per Page {} (rows={}).", pageIndex, pageSize, rowCount);

                if (hasNext) {
                    try {
                        WebElement oldBody = driver.findElement(tableBodyLocator);
                        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                        nextBtn.click();
                        wait.until(ExpectedConditions.stalenessOf(oldBody));
                        waitForTableBody(5000);
                    } catch (Exception e) {
                        lastVerificationDebugInfo = "Failed to paginate to next page while verifying Students Per Page="
                                + pageSize + ": " + e.getMessage();
                        logger.warn(lastVerificationDebugInfo);
                        return false;
                    }
                } else {
                    break;
                }

            } catch (NoSuchSessionException nss) {
                lastVerificationDebugInfo = "Session invalid while verifying Students Per Page=" + pageSize + ": " + nss.getMessage();
                logger.error(lastVerificationDebugInfo);
                return false;
            } catch (Exception e) {
                lastVerificationDebugInfo = "Exception verifying Students Per Page=" + pageSize + " on page "
                        + pageIndex + ": " + e.getMessage();
                logger.warn(lastVerificationDebugInfo);
                return false;
            }
        }

        lastVerificationDebugInfo =
                "Students Per Page=" + pageSize + " verified successfully across " + pageIndex + " page(s).";
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    public boolean verifyStudentsPerPageOptions(int... pageSizes) {
        lastVerificationDebugInfo = "";
        logger.info("Verifying Students Per Page options: {}", Arrays.toString(pageSizes));

        for (int size : pageSizes) {
            logger.info("=== Verifying Students Per Page option: {} ===", size);
            selectStudentsPerPage(size);

            boolean ok = verifyStudentsPerPageAcrossPages(size);
            if (!ok) {
                lastVerificationDebugInfo =
                        "Students Per Page verification failed for value " + size + ". Details: " + lastVerificationDebugInfo;
                logger.warn(lastVerificationDebugInfo);
                return false;
            }
        }

        lastVerificationDebugInfo =
                "All Students Per Page options verified successfully: " + Arrays.toString(pageSizes);
        logger.info(lastVerificationDebugInfo);
        return true;
    }

    // -----------------------------
    // Existing methods for Scenario 1
    // -----------------------------

    public String getSuccessMessage() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement msg = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//*[contains(normalize-space(text()), 'registered successfully')]")
            ));
            String txt = msg.getText().trim();
            logger.info("Success message found: {}", txt);
            return txt;
        } catch (Exception e) {
            logger.warn("Could not find success message: {}", e.getMessage());
            return "";
        }
    }

    public boolean isStudentAddedAndActive(String firstName, String lastName) {
        String targetName = (firstName + " " + lastName).trim();
        logger.info("Checking if student '{}' is present and Active in the students list.", targetName);

        // 🔴 CRITICAL FIX: Always reset to page 1 before searching
        try {
            WebElement firstPageBtn = driver.findElement(firstPageButtonLocator);
            if (firstPageBtn.isDisplayed() && firstPageBtn.isEnabled()) {
            	clickUsingJS(firstPageButtonLocator);
                waitForTableBody(5000);
                logger.debug("Reset pagination to page 1 before student search.");
            }
        } catch (Exception e) {
            logger.debug("Could not reset to page 1 (may already be on page 1): {}", e.getMessage());
        }

        int pageIndex = 0;
        final int MAX_PAGES = 100;

        while (true) {
            pageIndex++;

            try {
                waitForTableBody(5000);
                List<WebElement> rows = driver.findElements(tableRowsLocator);

                if (rows.isEmpty()) {
                    logger.warn("Page {} has 0 rows while searching for student '{}'", pageIndex, targetName);
                    return false;
                }

                for (WebElement row : rows) {
                    String nameText;
                    try {
                        nameText = row.findElement(By.xpath("./td[2]//a")).getText().trim();
                    } catch (NoSuchElementException e) {
                        continue;
                    }

                    if (!nameText.equalsIgnoreCase(targetName)) {
                        continue;
                    }

                    String statusText;
                    try {
                        statusText = row.findElement(statusButtonInRowLocator).getText().trim();
                    } catch (NoSuchElementException e) {
                        statusText = row.findElement(By.xpath("./td[last()]")).getText().trim();
                    }

                    boolean active = rowStatusMatches("Active", statusText);
                    logger.info(
                            "Student '{}' found on page {} with status '{}'. IsActive? {}",
                            targetName, pageIndex, statusText, active
                    );
                    return active;
                }

            } catch (NoSuchSessionException e) {
                logger.error("Session invalid while searching for student '{}'", targetName);
                return false;
            } catch (Exception e) {
                logger.warn("Exception while searching for student '{}': {}", targetName, e.getMessage());
                return false;
            }

            WebElement nextBtn = findNextButton();
            if (nextBtn != null && isNextEnabled(nextBtn) && pageIndex < MAX_PAGES) {
                try {
                    WebElement oldBody = driver.findElement(tableBodyLocator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", nextBtn);
                    nextBtn.click();
                    wait.until(ExpectedConditions.stalenessOf(oldBody));
                    waitForTableBody(5000);
                } catch (Exception e) {
                    logger.warn("Failed to paginate while searching for student '{}'", targetName);
                    return false;
                }
            } else {
                break;
            }
        }

        logger.info("Student '{}' not found after scanning all pages.", targetName);
        return false;
    }
    
 // ==================================================
 // Scenario 7 – Sorting helpers
 // ==================================================

    private List<String> getStudentFirstNamesFromCurrentPage() {
        List<String> firstNames = new ArrayList<>();
        List<WebElement> rows = driver.findElements(tableRowsLocator);

        for (WebElement row : rows) {
            try {
                String fullName = row.findElement(By.xpath("./td[2]//a")).getText().trim();
                String firstName = fullName.split("\\s+")[0]; // ONLY FIRST NAME
                firstNames.add(firstName.toLowerCase());
            } catch (Exception ignore) {}
        }
        return firstNames;
    }


 private List<Integer> getStudentIdsFromCurrentPage() {
     List<Integer> ids = new ArrayList<>();
     List<WebElement> rows = driver.findElements(tableRowsLocator);

     for (WebElement row : rows) {
         try {
             String idText = row.findElement(By.xpath("./td[3]/span")).getText().trim();
             ids.add(Integer.parseInt(idText));
         } catch (Exception ignore) {}
     }
     return ids;
 }

 private boolean isSortedAscendingStrings(List<String> list) {
	    for (int i = 0; i < list.size() - 1; i++) {
	        String current = list.get(i).toLowerCase().trim();
	        String next = list.get(i + 1).toLowerCase().trim();

	        if (current.compareTo(next) > 0) {
	            return false;
	        }
	    }
	    return true;
	}

	private boolean isSortedDescendingStrings(List<String> list) {
	    for (int i = 0; i < list.size() - 1; i++) {
	        String current = list.get(i).toLowerCase().trim();
	        String next = list.get(i + 1).toLowerCase().trim();

	        if (current.compareTo(next) < 0) {
	            return false;
	        }
	    }
	    return true;
	}
	
	// ==============================
	// Numeric sorting (Student ID)
	// ==============================

	private boolean isSortedAscendingNumbers(List<Integer> list) {
	    for (int i = 0; i < list.size() - 1; i++) {
	        if (list.get(i) > list.get(i + 1)) {
	            return false;
	        }
	    }
	    return true;
	}

	private boolean isSortedDescendingNumbers(List<Integer> list) {
	    for (int i = 0; i < list.size() - 1; i++) {
	        if (list.get(i) < list.get(i + 1)) {
	            return false;
	        }
	    }
	    return true;
	}



 private void resetToFirstPage() {
     try {
         WebElement firstPageBtn = driver.findElement(firstPageButtonLocator);
         if (firstPageBtn.isDisplayed() && firstPageBtn.isEnabled()) {
             firstPageBtn.click();
             waitForTableBody(5000);
         }
     } catch (Exception ignore) {}
 }

 public void clickStudentNameSort() {
	    resetToFirstPage();
	    clickUsingJS(studentNameSortIcon);
	    waitForTableBody(5000);
	}

	public void clickStudentIdSort() {
	    resetToFirstPage();
	    clickUsingJS(studentIdSortIcon);
	    waitForTableBody(5000);
	}


 public boolean verifyStudentNameSortingAcrossPages(boolean ascending) {
     resetToFirstPage();
     int page = 0;

     while (true) {
         page++;
         List<String> names = getStudentFirstNamesFromCurrentPage();


         if (names.isEmpty()) return false;

         boolean sorted = ascending
        	        ? isSortedAscendingStrings(names)
        	        : isSortedDescendingStrings(names);

         if (!sorted) {
        	 lastVerificationDebugInfo =
        		        "Student FIRST NAME sorting failed on page " + page + " Data=" + names;

             return false;
         }

         WebElement nextBtn = findNextButton();
         if (nextBtn != null && isNextEnabled(nextBtn)) {
             WebElement oldBody = driver.findElement(tableBodyLocator);
             nextBtn.click();
             wait.until(ExpectedConditions.stalenessOf(oldBody));
             waitForTableBody(5000);
         } else {
             break;
         }
     }
     return true;
 }

 public boolean verifyStudentIdSortingAcrossPages(boolean ascending) {
     resetToFirstPage();
     int page = 0;

     while (true) {
         page++;
         List<Integer> ids = getStudentIdsFromCurrentPage();

         if (ids.isEmpty()) return false;

         boolean sorted = ascending
        	        ? isSortedAscendingNumbers(ids)
        	        : isSortedDescendingNumbers(ids);

         if (!sorted) {
             lastVerificationDebugInfo = "Student ID sorting failed on page " + page + " Data=" + ids;
             return false;
         }

         WebElement nextBtn = findNextButton();
         if (nextBtn != null && isNextEnabled(nextBtn)) {
             WebElement oldBody = driver.findElement(tableBodyLocator);
             nextBtn.click();
             wait.until(ExpectedConditions.stalenessOf(oldBody));
             waitForTableBody(5000);
         } else {
             break;
         }
     }
     return true;
 }
//==============================
//Safe click helper (fixes ElementClickInterceptedException)
//==============================
private void clickUsingJS(By locator) {
  WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

  // Scroll into view
  ((JavascriptExecutor) driver).executeScript(
          "arguments[0].scrollIntoView({block:'center'});", element
  );

  // Small pause for UI stabilization
  try { Thread.sleep(300); } catch (InterruptedException ignored) {}

  // JavaScript click (bypasses overlays)
  ((JavascriptExecutor) driver).executeScript(
          "arguments[0].click();", element
  );
}

}
