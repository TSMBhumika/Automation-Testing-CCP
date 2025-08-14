package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginPage {
    WebDriver driver;

    private By emailField = By.xpath("//input[@type='email'] | //input[@name='email'] | //input[contains(@placeholder,'email') or contains(@placeholder,'Email')]");
    private By passwordField = By.xpath("//input[@type='password'] | //input[@name='password'] | //input[contains(@placeholder,'password') or contains(@placeholder,'Password')]");
    private By loginButton = By.xpath("//button[contains(text(),'Login') or contains(text(),'Sign In')] | //button[.//span[contains(text(),'Login')]] | //input[@type='submit']");
    private By errorMessage = By.xpath("//div[contains(@class, 'error-message') or contains(text(),'Invalid') or contains(text(),'Error')]");
    private By emailValidation = By.xpath("//p[contains(text(),'email') and contains(@class,'text-red')] | //div[contains(text(),'email')]");
    private By passwordValidation = By.xpath("//p[contains(text(),'password') and contains(@class,'text-red')] | //div[contains(text(),'password')]");
    //private By forgotPasswordLink = By.xpath("//a[contains(text(),'Forgot') or contains(text(),'forgot')]");
    private By lockMessage = By.xpath("//*[contains(text(),'locked') or contains(text(),'try again later') or contains(text(),'too many attempts')]");
    private By captchaFrame = By.xpath("//iframe[contains(@src, 'captcha')] | //div[contains(@class,'captcha')]");
    private By logoutButton = By.xpath("//button[contains(text(),'Logout')] | //a[contains(text(),'Logout')] | //span[contains(text(),'Logout')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void enterEmail(String email) {
        try {
            WebElement emailElement = driver.findElement(emailField);
            emailElement.clear();
            emailElement.sendKeys(email);
            System.out.println("Email entered successfully: " + email);
        } catch (Exception e) {
            System.out.println("Could not enter email: " + e.getMessage());
            throw e;
        }
    }

    public void enterPassword(String password) {
        try {
            WebElement passwordElement = driver.findElement(passwordField);
            passwordElement.clear();
            passwordElement.sendKeys(password);
            System.out.println("Password entered successfully");
        } catch (Exception e) {
            System.out.println("Could not enter password: " + e.getMessage());
            throw e;
        }
    }

    public void clickLogin() {
        try {
            WebElement loginElement = driver.findElement(loginButton);
            loginElement.click();
            System.out.println("Login button clicked successfully");
        } catch (Exception e) {
            System.out.println("Could not click login button: " + e.getMessage());
            throw e;
        }
    }

    public boolean isOnDashboard() {
        return driver.getCurrentUrl().contains("/dashboard");
    }

    public String getErrorMessage() {
        try {
            return driver.findElement(errorMessage).getText();
        } catch (Exception e) {
            return "Error message not displayed";
        }
    }

    public boolean isValidationMessageDisplayed(String field) {
        try {
            if (field.equalsIgnoreCase("email")) {
                return driver.findElement(emailValidation).isDisplayed();
            } else if (field.equalsIgnoreCase("password")) {
                return driver.findElement(passwordValidation).isDisplayed();
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public String getPasswordInputType() {
        return driver.findElement(passwordField).getAttribute("type");
    }

    public void clickLinkByText(String linkText) {
        try {
            driver.findElement(By.linkText(linkText)).click();
        } catch (Exception e) {
            // Try alternative selectors
            try {
                driver.findElement(By.xpath("//a[contains(text(),'" + linkText + "')]")).click();
            } catch (Exception e2) {
                try {
                    driver.findElement(By.xpath("//*[contains(text(),'" + linkText + "')]")).click();
                } catch (Exception e3) {
                    System.out.println("Could not find link: " + linkText);
                    throw e3;
                }
            }
        }
    }

    public boolean isLoginButtonEnabled() {
        return driver.findElement(loginButton).isEnabled();
    }

    public String getEmailValue() {
        return driver.findElement(emailField).getAttribute("value");
    }

    public void pasteEmail(String email) {
        enterEmail(email); // Simulating paste as normal input
    }

    public void pastePassword(String password) {
        enterPassword(password); // Simulating paste as normal input
    }

    public boolean isLockMessageDisplayed() {
        try {
            return driver.findElement(lockMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isCaptchaVisible() {
        try {
            return driver.findElement(captchaFrame).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void logout() {
        try {
            driver.findElement(logoutButton).click();
        } catch (Exception e) {
            System.out.println("Logout button not found or already logged out.");
        }
    }
}
