@regression @sorting
Feature: Student Table Sorting

  Scenario: Verify sorting by Student Name and Student ID across all pages
    Given I am on the Classadia login page
    When I log in with valid credentials
    And I navigate to the Students list page

    Then Student Name column should be sorted in ascending order across all pages

    When I sort by Student Name
    Then Student Name column should be sorted in descending order across all pages

    When I sort by Student ID
    Then Student ID column should be sorted in ascending order across all pages

    When I sort by Student ID again
    Then Student ID column should be sorted in descending order across all pages
