package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {
    public static WebDriver driver;

    public static void initializeDriver() {
        try {
            System.out.println("🚀 Initializing Chrome WebDriver...");
            
            WebDriverManager.chromedriver().setup();
            
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-web-security");
            options.addArguments("--allow-running-insecure-content");
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("--disable-notifications");
            options.addArguments("--start-maximized");
            options.addArguments("--remote-allow-origins=*");
            
            // Add performance options for slow connections
            options.addArguments("--disable-background-timer-throttling");
            options.addArguments("--disable-backgrounding-occluded-windows");
            options.addArguments("--disable-renderer-backgrounding");
            options.addArguments("--disable-features=TranslateUI");
            options.addArguments("--disable-ipc-flooding-protection");
            
            // Add stability options to prevent browser crashes
            options.addArguments("--disable-background-networking");
            options.addArguments("--disable-default-apps");
            options.addArguments("--disable-sync");
            options.addArguments("--disable-translate");
            options.addArguments("--hide-scrollbars");
            options.addArguments("--mute-audio");
            options.addArguments("--no-first-run");
            options.addArguments("--safebrowsing-disable-auto-update");
            options.addArguments("--disable-component-extensions-with-background-pages");
            options.addArguments("--disable-background-mode");
            
            // Disable CDP to avoid compatibility issues
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            options.setExperimentalOption("useAutomationExtension", false);
            
            // Add page load strategy for better stability
            options.setPageLoadStrategy(org.openqa.selenium.PageLoadStrategy.NORMAL);
            
            driver = new ChromeDriver(options);
            driver.manage().window().maximize();
            
            // Increase timeouts for slow websites
            driver.manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(30));
            driver.manage().timeouts().pageLoadTimeout(java.time.Duration.ofSeconds(60));
            driver.manage().timeouts().scriptTimeout(java.time.Duration.ofSeconds(60));
            
            // Test the driver connection
            try {
                driver.getCurrentUrl(); // This will test if the driver is responsive
                System.out.println("✅ Chrome WebDriver initialized successfully");
            } catch (Exception e) {
                System.out.println("❌ Driver connection test failed: " + e.getMessage());
                throw new RuntimeException("WebDriver connection test failed", e);
            }
            
            // Add shutdown hook to ensure cleanup
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("🔄 JVM shutdown detected, cleaning up browser...");
                quitDriver();
            }));
            
        } catch (Exception e) {
            System.out.println("❌ Failed to initialize WebDriver: " + e.getMessage());
            throw new RuntimeException("WebDriver initialization failed", e);
        }
    }

    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                // Ignore exceptions during driver quit
            }
        }
    }
    
    public static boolean isWebsiteAccessible(String url) {
        try {
            System.out.println("🔍 Checking if website is accessible: " + url);
            driver.get(url);
            
            // Wait for page to load
            try {
                Thread.sleep(10000); // Wait 10 seconds
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl.contains("choruscoldchainreporting.com")) {
                System.out.println("✅ Website is accessible");
                return true;
            } else {
                System.out.println("❌ Website redirected to: " + currentUrl);
                return false;
            }
        } catch (Exception e) {
            System.out.println("❌ Website accessibility check failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isDriverResponsive() {
        if (driver == null) {
            return false;
        }
        
        try {
            // Try to get the current URL to test if driver is responsive
            driver.getCurrentUrl();
            return true;
        } catch (Exception e) {
            System.out.println("⚠️ Driver is not responsive: " + e.getMessage());
            return false;
        }
    }
    
    public static void reconnectDriverIfNeeded() {
        if (!isDriverResponsive()) {
            System.out.println("🔄 Driver is not responsive, attempting to reconnect...");
            try {
                quitDriver();
                Thread.sleep(2000); // Wait a bit before reconnecting
                initializeDriver();
                System.out.println("✅ Driver reconnected successfully");
            } catch (Exception e) {
                System.out.println("❌ Failed to reconnect driver: " + e.getMessage());
                throw new RuntimeException("Driver reconnection failed", e);
            }
        }
    }
}
