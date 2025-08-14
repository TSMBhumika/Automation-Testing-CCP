@login
Feature: Login Functionality

  # ✅ TC01: Valid login using Scenario Outline
  Scenario Outline: TC01 - Login with valid credentials
    Given user clicks on url
    When user enters "<email_id>" and "<password>"
    Then user must be logged in

    Examples:
      | email_id                          | password     |
      | shandy.avadhanam@ylconsulting.com | Shandy@1234  |

  # ✅ TC02: Invalid email
  Scenario: TC02 - Login with invalid email
    Given user clicks on url
    When user enters "invalid@yl.com" and "Shandy@1234"
    Then error message "Invalid email or password" should be displayed

  # ✅ TC03: Invalid password
  Scenario: TC03 - Login with invalid password
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and "wrongPass"
    Then error message "Invalid email or password" should be displayed

  # ✅ TC04: Empty email
  Scenario: TC04 - Login with empty email
    Given user clicks on url
    When user enters "" and "Shandy@1234"
    Then validation message for "email" should be displayed

  # ✅ TC05: Empty password
  Scenario: TC05 - Login with empty password
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and ""
    Then validation message for "password" should be displayed

  # ✅ TC06: Both fields empty
  Scenario: TC06 - Login with both fields empty
    Given user clicks on url
    When user enters "" and ""
    Then validation message for "email" should be displayed
    And validation message for "password" should be displayed

  # ✅ TC07: Invalid email format
  Scenario: TC07 - Check email field accepts only valid format
    Given user clicks on url
    When user enters "testemail" and "Shandy@1234"
    Then error message "Enter a valid email" should be displayed

  # ✅ TC08: Password should be masked
  Scenario: TC08 - Password input should be masked
    Given user clicks on url
    Then password field should be masked

  # ✅ TC09: Forgot password link
  Scenario: TC09 - Check "Forgot Password" link navigation
    Given user clicks on url
    When user clicks on "Forgot Password" link
    Then user should be navigated to forgot password page

  # ✅ TC10: Login button disabled if fields incomplete
  Scenario: TC10 - Check login button disabled until required fields filled
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and ""
    Then login button should be disabled

  # ✅ TC11: Email retains value after failed login
  Scenario: TC11 - Input retains value after failed login
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and "wrongPass"
    Then email field should retain value "shandy.avadhanam@ylconsulting.com"

  # ✅ TC12: Password case sensitivity
  Scenario: TC12 - Case sensitivity in password
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and "shandy@1234"
    Then error message "Invalid email or password" should be displayed

  # ✅ TC13: Copy-paste allowed
  Scenario: TC13 - Copy-paste allowed in email/password
    Given user clicks on url
    When user pastes email "shandy.avadhanam@ylconsulting.com" and password "Shandy@1234"
    Then user must be logged in

  # ✅ TC14: Leading/trailing spaces trimmed
  Scenario: TC14 - Login with leading/trailing spaces
    Given user clicks on url
    When user enters "  shandy.avadhanam@ylconsulting.com  " and "Shandy@1234"
    Then user must be logged in

  # ✅ TC15: Multiple failed login attempts lock account
  Scenario: TC15 - Multiple failed attempts lock account
    Given user clicks on url
    When user attempts login with wrong password 5 times
    Then account should be locked or captcha shown

  # ✅ TC16: Redirect after successful login
  Scenario: TC16 - Redirect after successful login
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and "Shandy@1234"
    Then user must be redirected to "/dashboard"

  # ✅ TC17: Secure HTTPS URL
  Scenario: TC17 - URL should be secure (HTTPS)
    Given user clicks on url
    Then URL should start with "https://"

  # ✅ TC18: Page title check
  Scenario: TC18 - Page title correctness
    Given user clicks on url
    Then page title should be "Login | Chorus"

  # ✅ TC19: Browser back after login
  Scenario: TC19 - Browser back after login
    Given user clicks on url
    When user enters "shandy.avadhanam@ylconsulting.com" and "Shandy@1234"
    Then user must be logged in
    When user presses browser back
    Then user should stay on dashboard

  # ✅ TC20: Session expires on logout
  Scenario: TC20 - Session expires on logout
    Given user clicks on url
    When user logs in and logs out
    Then accessing "/dashboard" redirects to login page
