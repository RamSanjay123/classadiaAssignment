@smoke @regression @student_admission
Feature: Student Admission Process

	@student_admission
  Scenario: Successfully add a new student through the admission form
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I add a new student with the following details:
      | firstName | lastName | dobYear | dobDay | phoneNumber | nationality | level                         | grade              | classroom | timing      | daysPerWeek | term   | parentFirstName | parentLastName | relationship | parentEmail       | parentCountry | parentState   | parentCity   |
      | Sa        | L        | 2003    | 2      | 9490742344  | India       | Foundation Classes (3+ years) | Foundation Stage 2 | FS2 A     | 10am to 4pm | M,T         | Term 1 | Divya           | L              | Guardian     | divya@yopmail.com | India         | Andhrapradesh | Vijayawada   |
    Then I should see a success message "Sa L registered successfully"
    And the student "Sa L" should be added to the students list with "Active" status