@dashboard
Feature: Dashboard Filters Functionality

  Background:
    Given User is on the dashboard page

  Scenario: User applies filters and views report on dashboard page
    When User selects "Delivery ID" from the Delivery dropdown
    And User selects "Last 7 Days" from the Date Range dropdown
    Then Filtered data should be displayed successfully
    And User views the delivery details
    And User checks the summary report
    And User downloads the report


  # @SmokeTest
  # Scenario: Filter data by 'This Week'
  #   When User selects "This Week" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully

  # Scenario: Filter data by 'Last 7 Days'
  #   When User selects "Last 7 Days" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully

  # Scenario: Filter data by 'Last 14 days'
  #   When User selects "Last 14 days" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully

  # Scenario: Filter data by 'Last 28 days'
  #   When User selects "Last 28 days" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully

  # Scenario: Filter data by 'Last 30 days'
  #   When User selects "Last 30 days" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully

  # Scenario: Filter data by 'Today'
  #   When User selects "Today" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully

  # Scenario: Filter data by 'Yesterday'
  #   When User selects "Yesterday" from the Date Range dropdown
  #   Then Filtered data should be displayed successfully
