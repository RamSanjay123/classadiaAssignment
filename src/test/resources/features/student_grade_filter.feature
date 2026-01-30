@regression @grade_filter
Feature: Student Grade Filter

  Scenario: Verify filtering by all Grade options across paginated results
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page
    Then I should see only students matching each Grade filter option across all pages

