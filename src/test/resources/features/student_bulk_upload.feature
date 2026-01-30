@regression @bulk_upload
Feature: Student Bulk Upload

  Scenario: Upload students in bulk and verify status is Active
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page
    And I upload students in bulk using file "students_bulk_upload.xlsx"
    Then all uploaded students should be added with Active status