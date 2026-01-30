@regression @grade_room_filter
Feature: Student Grade and Room Filter

  Scenario: Verify filtering by Grade 'Daycare - Full Day' and Room options
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page
    And I filter students by Grade "Daycare - Full Day"
    When I filter students by Room "Daycare 2"
    Then I should see only students with Room "Daycare 2" across all pages
    When I filter students by Room "Daycare 3"
    Then I should see only students with Room "Daycare 3" across all pages

