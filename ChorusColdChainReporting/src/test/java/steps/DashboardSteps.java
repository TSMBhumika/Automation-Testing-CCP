package steps;

import io.cucumber.java.en.*;
import org.openqa.selenium.WebDriver;
import pages.DashboardPage;
import pages.LoginPage;
import utils.BaseTest;

public class DashboardSteps {

    WebDriver driver = BaseTest.driver;
    DashboardPage dashboardPage;

    @Given("User is on the dashboard page")
    public void user_is_on_dashboard_page() {
        try {
            System.out.println("🔍 Step: User is on the dashboard page");
            
            // Check website accessibility first
            if (!BaseTest.isWebsiteAccessible("https://choruscoldchainreporting.com/login")) {
                throw new RuntimeException("Website is not accessible. Please check your internet connection or try again later.");
            }
            
            // First login, then navigate to dashboard
            int maxRetries = 3;
            int retryCount = 0;
            
            while (retryCount < maxRetries) {
                try {
                    System.out.println("🔄 Attempt " + (retryCount + 1) + " to load login page...");
                    
                    driver.get("https://choruscoldchainreporting.com/login");
                    
                    // Wait for page to load
                    try {
                        Thread.sleep(5000); // Wait 5 seconds for page to load
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    // Check if page loaded successfully
                    if (driver.getCurrentUrl().contains("choruscoldchainreporting.com")) {
                        System.out.println("✅ Login page loaded successfully");
                        break;
                    } else {
                        throw new RuntimeException("Page did not load to expected URL");
                    }
                    
                } catch (Exception e) {
                    retryCount++;
                    System.out.println("❌ Attempt " + retryCount + " failed: " + e.getMessage());
                    
                    if (retryCount >= maxRetries) {
                        System.out.println("❌ Failed to load login page after " + maxRetries + " attempts");
                        throw new RuntimeException("Could not load login page: " + e.getMessage(), e);
                    }
                    
                    // Wait before retry
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }

            // Login with valid credentials
            LoginPage loginPage = new LoginPage(driver);
            loginPage.enterEmail("shandy.avadhanam@ylconsulting.com");
            loginPage.enterPassword("Shandy@1234");
            loginPage.clickLogin();

            // Wait for dashboard to load
            try {
                Thread.sleep(5000); // Increased wait time
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            dashboardPage = new DashboardPage(driver);
            
            // Ensure we're on the dashboard page
            try {
                dashboardPage.isOnDashboard();
                System.out.println("✅ Successfully on dashboard page");
            } catch (Exception e) {
                System.out.println("⚠️ Dashboard verification failed: " + e.getMessage());
            }
            
            // Ensure page is fully loaded
            dashboardPage.ensurePageLoaded();
            
        } catch (Exception e) {
            System.out.println("❌ Failed to load dashboard page: " + e.getMessage());
            throw e;
        }
    }

    @When("User selects {string} from the Delivery dropdown")
    public void select_delivery_id(String deliveryId) {
        try {
            System.out.println("🔍 Step: Selecting Delivery ID: " + deliveryId);
            
            // Ensure page is loaded before proceeding
            dashboardPage.ensurePageLoaded();
            
            dashboardPage.selectDeliveryId(deliveryId);
            
            // Verify that the filter was applied successfully
            dashboardPage.verifyDeliveryIdFilterApplied();
            
            System.out.println("✅ Delivery ID selection completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Failed to select Delivery ID: " + e.getMessage());
            throw e;
        }
    }

    // @When("User selects {string} from the Tracker dropdown")
    // public void select_tracker_id(String trackerId) {
    //     dashboardPage.selectTrackerId(trackerId);
    // }

    @When("User selects {string} from the Date Range dropdown")
    public void select_date_range(String dateRange) {
        try {
            System.out.println("🔍 Step: Selecting Date Range: " + dateRange);
            
            // Ensure page is loaded before proceeding
            dashboardPage.ensurePageLoaded();
            
            dashboardPage.selectDateRange(dateRange);
            
            // Ensure page is stable after date selection
            dashboardPage.ensurePageLoaded();
            
            System.out.println("✅ Date range selection completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Failed to select Date Range: " + e.getMessage());
            throw e;
        }
    }
    

    // Commenting this out since selectCategory is not implemented
    /*
    @When("User selects {string} from the Category dropdown")
    public void select_category(String category) {
        dashboardPage.selectCategory(category);
    }
    */

    // @When("User selects {string} from the Temperature Alarms dropdown")
    // public void select_temperature_alarm(String alarmType) {
    //     dashboardPage.selectTemperatureAlarm(alarmType);
    // }

    @Then("Filtered data should be displayed successfully")
    public void verify_filtered_data() {
        try {
            System.out.println("🔍 Step: Verifying filtered data");
            
            // Ensure page is loaded before verification
            dashboardPage.ensurePageLoaded();
            
            dashboardPage.verifyDataIsDisplayed();
            
            System.out.println("✅ Data verification completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Failed to verify filtered data: " + e.getMessage());
            throw e;
        }
    }

    @And("User views the delivery details")
    public void user_views_delivery_details() {
        try {
            System.out.println("🔍 Step: User views the delivery details");
            
            // Ensure page is loaded before proceeding
            dashboardPage.ensurePageLoaded();
            
            dashboardPage.deliveryDetails();
            System.out.println("✅ Delivery details viewed successfully");
            
            // Wait a moment for the UI to stabilize
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
        } catch (Exception e) {
            System.out.println("❌ Failed to view delivery details: " + e.getMessage());
            throw e;
        }
    }

    @And("User downloads the report")
    public void user_downloads_report() {
        try {
            System.out.println("🔍 Step: User downloads the report");
            
            // Ensure page is loaded before proceeding
            dashboardPage.ensurePageLoaded();
            
            dashboardPage.downloadReport();
            System.out.println("✅ Report download completed successfully");
            
            // Wait a moment for any cleanup
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
        } catch (Exception e) {
            System.out.println("❌ Failed to download report: " + e.getMessage());
            throw e;
        }
    }

    @And("User checks the summary report")
    public void user_checks_summary_report() {
        try {
            System.out.println("🔍 Step: User checks the summary report");
            
            // Ensure page is loaded before proceeding
            dashboardPage.ensurePageLoaded();
            
            dashboardPage.summaryReport();
            System.out.println("✅ Summary report action completed successfully");
            
            // Wait a moment for any cleanup
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
        } catch (Exception e) {
            System.out.println("❌ Failed to check summary report: " + e.getMessage());
            throw e;
        }
    }
}
