@regression @smoke @status_filter
Feature: Student Status Filter

  Scenario: Verify filtering by status (Inactive -> Active) across paginated results
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page
    And I filter students by status "Inactive"
    Then I should see only students with status "Inactive" across all pages
    When I filter students by status "Active"
    Then I should see only students with status "Active" across all pages

