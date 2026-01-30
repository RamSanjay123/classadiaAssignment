@regression @pagination
Feature: Students Per Page Pagination

  Scenario: Verify Students Per Page options 10, 25, 50 and 100 across paginated results
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page
    Then I should see correct number of rows for each Students Per Page option across all pages