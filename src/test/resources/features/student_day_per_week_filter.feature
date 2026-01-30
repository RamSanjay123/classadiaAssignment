@regression @day_filter
Feature: Student Day Per Week Filter

  Scenario: Verify filtering by Days Per Week Monday to Friday across paginated results
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page
    And I filter students by Day Per Week "Monday"
    Then I should see only students with Day Per Week "Monday" across all pages
    And I navigate to the Students list page
    And I filter students by Day Per Week "Tuesday"
    Then I should see only students with Day Per Week "Tuesday" across all pages
    And I navigate to the Students list page
    And I filter students by Day Per Week "Wednesday"
    Then I should see only students with Day Per Week "Wednesday" across all pages
    And I navigate to the Students list page
    And I filter students by Day Per Week "Thursday"
    Then I should see only students with Day Per Week "Thursday" across all pages
    And I navigate to the Students list page
    And I filter students by Day Per Week "Friday"
    Then I should see only students with Day Per Week "Friday" across all pages
