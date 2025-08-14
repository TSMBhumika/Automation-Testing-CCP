package hooks;

import utils.BaseTest;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;

public class Hooks {

    @Before(order = 0)
    public void setup() {
        BaseTest.initializeDriver();
    }

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                // Add screenshot or logging for failed scenarios
                System.out.println("❌ Scenario failed: " + scenario.getName());
                
                // Take screenshot if possible
                try {
                    if (BaseTest.driver != null) {
                        // You can add screenshot logic here if needed
                        System.out.println("📸 Screenshot could be taken here for failed scenario");
                    }
                } catch (Exception e) {
                    System.out.println("⚠️ Could not take screenshot: " + e.getMessage());
                }
            } else {
                System.out.println("✅ Scenario passed: " + scenario.getName());
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error in scenario cleanup: " + e.getMessage());
        } finally {
            // Always ensure driver cleanup happens
            System.out.println("🧹 Cleaning up browser driver...");
            cleanupDriver();
        }
    }
    
    private void cleanupDriver() {
        try {
            if (BaseTest.driver != null) {
                WebDriver driver = BaseTest.driver;
                
                // Close all windows/tabs first
                try {
                    java.util.Set<String> handles = driver.getWindowHandles();
                    for (String handle : handles) {
                        try {
                            driver.switchTo().window(handle);
                            driver.close();
                        } catch (Exception e) {
                            System.out.println("⚠️ Could not close window: " + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    System.out.println("⚠️ Error closing windows: " + e.getMessage());
                }
                
                // Now quit the driver
                try {
                    driver.quit();
                    System.out.println("✅ Browser driver quit successfully");
                } catch (Exception e) {
                    System.out.println("⚠️ Error quitting driver: " + e.getMessage());
                    
                    // Force quit if normal quit fails
                    try {
                        if (driver instanceof org.openqa.selenium.chrome.ChromeDriver) {
                            org.openqa.selenium.chrome.ChromeDriver chromeDriver = (org.openqa.selenium.chrome.ChromeDriver) driver;
                            chromeDriver.quit();
                        }
                    } catch (Exception forceQuitError) {
                        System.out.println("❌ Force quit also failed: " + forceQuitError.getMessage());
                    }
                }
                
                // Clear the static reference
                BaseTest.driver = null;
            }
        } catch (Exception e) {
            System.out.println("❌ Critical error during driver cleanup: " + e.getMessage());
        }
    }
}
