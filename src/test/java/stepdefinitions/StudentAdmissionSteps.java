package stepdefinitions;

import config.ConfigReader;
import io.cucumber.java.en.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import pages.*;
import utility.LoggerUtil;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentAdmissionSteps {

    private LoginPage loginPage;
    private LeftNavigationPanel leftNavigationPanel;

    private StudentPersonalInfoPage personalInfoPage;
    private StudentAcademicInfoPage academicInfoPage;
    private StudentParentInfoPage parentInfoPage;
    private StudentListPage studentListPage;
    private StudentBulkUploadPage studentBulkUploadPage;

    private String studentFirstName;
    private String studentLastName;
    private String studentPhoneNumber;

    private List<String> bulkUploadedStudentNames = new ArrayList<>();

    // =============================
    // Login
    // =============================

    @Given("I am on the Classadia login page")
    public void iAmOnTheClassadiaLoginPage() {

        if (Hooks.driver == null) {
            Hooks.logger = LoggerUtil.getLogger(this.getClass());
            throw new IllegalStateException("WebDriver not initialized by Hooks.");
        }

        Hooks.driver.get(ConfigReader.getUrl());
        loginPage = new LoginPage(Hooks.driver);
        Hooks.logger.info("Navigated to login page.");
    }

    @When("I log in with valid credentials")
    public void iLogInWithValidCredentials() {

        loginPage.login(ConfigReader.getEmail(), ConfigReader.getPassword());
        leftNavigationPanel = new LeftNavigationPanel(Hooks.driver);

        boolean visible;
        try {
            WebDriverWait wait =
                    new WebDriverWait(Hooks.driver, Duration.ofSeconds(20));
            visible = wait.until(d -> leftNavigationPanel.isMySchoolVisible());
        } catch (Exception e) {
            visible = false;
        }

        Assert.assertTrue(visible, "Login failed.");
        Hooks.logger.info("Login successful.");
    }

    // =============================
    // Scenario 1: Add Student
    // =============================

    @And("I add a new student with the following details:")
    public void iAddANewStudentWithTheFollowingDetails(List<Map<String, String>> dataTable) {

        Map<String, String> data = dataTable.get(0);

        studentFirstName = data.get("firstName");
        studentLastName = data.get("lastName");
        studentPhoneNumber = data.get("phoneNumber");

        leftNavigationPanel.clickMySchool();
        leftNavigationPanel.clickStudents();

        personalInfoPage = new StudentPersonalInfoPage(Hooks.driver);
        academicInfoPage = new StudentAcademicInfoPage(Hooks.driver);
        parentInfoPage = new StudentParentInfoPage(Hooks.driver);
        studentListPage = new StudentListPage(Hooks.driver);

        personalInfoPage.clickAddNewStudent();
        personalInfoPage.enterFirstName(studentFirstName);
        personalInfoPage.enterLastName(studentLastName);
        personalInfoPage.selectDateOfBirth(data.get("dobYear"), data.get("dobDay"));
        personalInfoPage.enterPhoneNumber(studentPhoneNumber);
        personalInfoPage.selectNationality(data.get("nationality"));
        personalInfoPage.clickContinue();

        academicInfoPage.selectLevel(data.get("level"));
        academicInfoPage.selectGrade(data.get("grade"));
        academicInfoPage.selectClassroom(data.get("classroom"));
        academicInfoPage.selectTiming(data.get("timing"));
        academicInfoPage.selectDaysPerWeek(data.get("daysPerWeek").split(","));
        academicInfoPage.selectTerms(data.get("term"));
        academicInfoPage.clickContinue();

        parentInfoPage.enterParentFirstName(data.get("parentFirstName"));
        parentInfoPage.enterParentLastName(data.get("parentLastName"));
        parentInfoPage.selectRelationship(data.get("relationship"));
        parentInfoPage.enterParentEmail(data.get("parentEmail"));
        parentInfoPage.selectParentCountry(data.get("parentCountry"));
        parentInfoPage.enterParentState(data.get("parentState"));
        parentInfoPage.enterParentCity(data.get("parentCity"));
        parentInfoPage.clickFinish();
    }

    @Then("I should see a success message {string}")
    public void iShouldSeeASuccessMessage(String ignored) {
        Assert.assertEquals(
                studentListPage.getSuccessMessage(),
                studentFirstName + " " + studentLastName + " registered successfully"
        );
    }

    @And("the student {string} should be added to the students list with {string} status")
    public void theStudentShouldBeAddedToTheStudentsListWithStatus(String studentName, String status) {
        String[] parts = studentName.split(" ");
        Assert.assertTrue(
                studentListPage.isStudentAddedAndActive(parts[0], parts.length > 1 ? parts[1] : "")
        );
    }

    // =============================
    // Shared Navigation
    // =============================

    @And("I navigate to the Students list page")
    public void iNavigateToTheStudentsListPage() {
        leftNavigationPanel.clickMySchool();
        leftNavigationPanel.clickStudents();
        studentListPage = new StudentListPage(Hooks.driver);
    }

    // =============================
    // Scenario 2–6: Filters & Pagination
    // =============================

    @And("I filter students by status {string}")
    public void iFilterStudentsByStatus(String status) {
        studentListPage.selectStatusFilter(status);
    }

    @Then("I should see only students with status {string} across all pages")
    public void iShouldSeeOnlyStudentsWithStatusAcrossAllPages(String status) {
        Assert.assertTrue(studentListPage.verifyAllRowsHaveStatusAcrossPages(status));
    }

    @Then("I should see only students matching each Grade filter option across all pages")
    public void iShouldSeeOnlyStudentsMatchingEachGradeFilterOptionAcrossAllPages() {
        Assert.assertTrue(studentListPage.verifyAllGradeFiltersAcrossPages());
    }

    @And("I filter students by Grade {string}")
    public void iFilterStudentsByGrade(String grade) {
        studentListPage.selectGradeFilter(grade);
    }

    @When("I filter students by Room {string}")
    public void iFilterStudentsByRoom(String room) {
        studentListPage.selectRoomFilter(room);
    }

    @Then("I should see only students with Room {string} across all pages")
    public void iShouldSeeOnlyStudentsWithRoomAcrossAllPages(String room) {
        Assert.assertTrue(studentListPage.verifyAllRowsHaveRoomAcrossPages(room));
    }

    @And("I filter students by Day Per Week {string}")
    public void iFilterStudentsByDayPerWeek(String day) {
        studentListPage.selectSingleDayPerWeek(day);
    }

    @Then("I should see only students with Day Per Week {string} across all pages")
    public void iShouldSeeOnlyStudentsWithDayPerWeekAcrossAllPages(String day) {
        Assert.assertTrue(studentListPage.verifyAllRowsHaveDayAcrossPages(day));
    }

    @Then("I should see correct number of rows for each Students Per Page option across all pages")
    public void iShouldSeeCorrectNumberOfRowsForEachStudentsPerPageOptionAcrossAllPages() {
        Assert.assertTrue(studentListPage.verifyStudentsPerPageOptions(new int[]{10, 25, 50, 100}));
    }

    // =============================
    // Scenario 7: Sorting
    // =============================

    @Then("Student Name column should be sorted in ascending order across all pages")
    public void verifyStudentNameAscending() {
        Assert.assertTrue(studentListPage.verifyStudentNameSortingAcrossPages(true));
    }

    @When("I sort by Student Name")
    public void sortByStudentName() {
        studentListPage.clickStudentNameSort();
    }

    @Then("Student Name column should be sorted in descending order across all pages")
    public void verifyStudentNameDescending() {
        Assert.assertTrue(studentListPage.verifyStudentNameSortingAcrossPages(false));
    }

    @When("I sort by Student ID")
    public void sortByStudentId() {
        studentListPage.clickStudentIdSort();
    }

    @When("I sort by Student ID again")
    public void sortByStudentIdAgain() {
        studentListPage.clickStudentIdSort();
    }

    @Then("Student ID column should be sorted in ascending order across all pages")
    public void verifyStudentIdAscending() {
        Assert.assertTrue(studentListPage.verifyStudentIdSortingAcrossPages(true));
    }

    @Then("Student ID column should be sorted in descending order across all pages")
    public void verifyStudentIdDescending() {
        Assert.assertTrue(studentListPage.verifyStudentIdSortingAcrossPages(false));
    }

    // =============================
    // Scenario 8: Bulk Upload
    // =============================

    @And("I upload students in bulk using file {string}")
    public void iUploadStudentsInBulkUsingFile(String fileName) {

        studentBulkUploadPage = new StudentBulkUploadPage(Hooks.driver);
        studentBulkUploadPage.clickAddStudentInBulk();
        studentBulkUploadPage.uploadBulkStudentFile(fileName);
        studentBulkUploadPage.clickCheckDocument();

        bulkUploadedStudentNames =
                studentBulkUploadPage.getUploadedStudentNames();

        studentBulkUploadPage.clickSaveStudents();
        studentListPage = new StudentListPage(Hooks.driver);
    }

    @Then("all uploaded students should be added with Active status")
    public void allUploadedStudentsShouldBeAddedWithActiveStatus() {

        for (String studentName : bulkUploadedStudentNames) {
            String[] parts = studentName.split(" ", 2);
            Assert.assertTrue(
                    studentListPage.isStudentAddedAndActive(parts[0], parts.length > 1 ? parts[1] : "")
            );
        }
    }
}
