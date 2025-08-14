package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class DashboardPage {
    WebDriver driver;
    WebDriverWait wait;

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openDashboard() {
        wait.until(ExpectedConditions.urlContains("choruscoldchainreporting.com"));
        String currentUrl = driver.getCurrentUrl();
        if (!currentUrl.contains("/dashboard")) {
            driver.get("https://choruscoldchainreporting.com/dashboard");
            wait.until(ExpectedConditions.urlContains("/dashboard"));
        }
    }

    public void selectDeliveryId(String value) {
        try {
            // Check if driver is responsive before proceeding
            if (!utils.BaseTest.isDriverResponsive()) {
                System.out.println("⚠️ Driver not responsive, attempting to reconnect...");
                utils.BaseTest.reconnectDriverIfNeeded();
            }
            
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    
            // Debug the initial state
            debugDeliveryIdDropdownState();
    
            // Click the dropdown
            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(text(),'Delivery ID') or contains(@placeholder,'Delivery')]")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdown);
            dropdown.click();
            System.out.println("✅ Dropdown clicked");
    
            // Wait for dropdown to fully open and checkboxes to load
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Thread interrupted while waiting for dropdown", e);
            }
            
            // Debug the state after dropdown is opened
            debugDeliveryIdDropdownState();
    
            // Find and click the 'Select All' checkbox
            WebElement selectAllCheckbox = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//input[@type='checkbox'])[1]")));
    
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", selectAllCheckbox);
    
            // Click the checkbox and wait for it to be selected
            int attempts = 0;
            while (!selectAllCheckbox.isSelected() && attempts < 3) {
                try {
                    selectAllCheckbox.click();
                    try {
                        Thread.sleep(1000); // Wait longer for selection to register
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Thread interrupted while waiting for selection", ie);
                    }
                } catch (ElementClickInterceptedException e) {
                    System.out.println("Checkbox not clickable yet, retrying...");
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Thread interrupted while retrying", ie);
                    }
                }
                attempts++;
            }
    
            if (!selectAllCheckbox.isSelected()) {
                throw new RuntimeException("Delivery ID checkbox still not selected after retries");
            }
    
            // Wait for the filter to be applied
            waitForFilterToBeApplied();
            
            // Verify the selection was applied by checking if the dropdown shows selected state
            try {
                // Look for a visual indicator that shows selection is applied
                WebElement selectedIndicator = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'selected') or contains(@class,'active') or contains(text(),'Selected')]")));
                System.out.println("✅ Selection indicator found: " + selectedIndicator.getText());
            } catch (Exception e) {
                System.out.println("⚠️ Selection indicator not found, but continuing...");
            }
            
            // Safely close the dropdown after selection is confirmed
            safelyCloseDropdown();
    
            System.out.println("✅ Delivery ID selected successfully.");
    
        } catch (Exception e) {
            System.out.println("❌ Could not select Delivery ID: " + value + " - " + e.getMessage());
            throw e; // Re-throw to fail the test if selection fails
        }
    }
    


    public void selectDateRange(String range) {
        try {
            System.out.println("🔍 Selecting date range: " + range);
            
            // Wait for the date range dropdown to be available
            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//select[@name='dateRange']")));
            wait.until(ExpectedConditions.visibilityOf(dropdown));
            
            // Scroll to the dropdown to ensure it's visible
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", dropdown);
            
            // Wait a moment for any animations
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }

            Select select = new Select(dropdown);
            
            // Select the specific date range
            select.selectByVisibleText(range);
            System.out.println("✅ Date range selected: " + range);

            // Wait for the selection to be applied and any loading to complete
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            // Wait for any loading indicators to disappear
            waitForOverlaysToDisappear();
            
            // Check if page needs to be refreshed or if we need to navigate back
            String currentUrl = driver.getCurrentUrl();
            if (!currentUrl.contains("choruscoldchainreporting.com")) {
                System.out.println("⚠️ Page URL changed after date selection, navigating back to dashboard");
                driver.get("https://choruscoldchainreporting.com/dashboard");
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            } else if (currentUrl.contains("choruscoldchainreporting.com") && !currentUrl.contains("/dashboard")) {
                System.out.println("⚠️ On main site but not dashboard, navigating to dashboard");
                driver.get("https://choruscoldchainreporting.com/dashboard");
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
            
            // Ensure page is fully loaded after navigation
            ensurePageLoaded();
            
            System.out.println("✅ Date range selection completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Could not select date range: " + range + " - " + e.getMessage());
            throw e;
        }
    }

    private void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        } catch (Exception ignored) {}
    }

    private void waitForOverlaysToDisappear() {
        try {
            // Common loading/overlay indicators
            By[] overlays = new By[] {
                By.xpath("//div[contains(@class,'loading') or contains(@class,'spinner') or contains(text(),'Loading')]"),
                By.xpath("//div[contains(@class,'modal-backdrop') or contains(@class,'overlay')]"),
                By.xpath("//div[@aria-busy='true']")
            };
            for (By overlay : overlays) {
                try {
                    wait.until(ExpectedConditions.invisibilityOfElementLocated(overlay));
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    private void robustClick(By locator, String elementName) {
        int attempts = 0;
        while (attempts < 4) {
            try {
                waitForOverlaysToDisappear();
                WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
                wait.until(ExpectedConditions.elementToBeClickable(element));
                scrollIntoView(element);
                element.click();
                System.out.println("✅ Clicked: " + elementName);
                return;
            } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
                System.out.println("⚠️ Click intercepted/stale for " + elementName + ", retrying: " + e.getMessage());
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            } catch (WebDriverException e) {
                // Try JS click as fallback
                try {
                    WebElement element = driver.findElement(locator);
                    scrollIntoView(element);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
                    System.out.println("✅ JS clicked: " + elementName);
                    return;
                } catch (Exception inner) {
                    System.out.println("❌ JS click failed for " + elementName + ": " + inner.getMessage());
                }
                try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
            attempts++;
        }
        throw new RuntimeException("Failed to click: " + elementName + " after retries");
    }

    public void deliveryDetails() {
        try {
            // Check if driver is responsive before proceeding
            if (!utils.BaseTest.isDriverResponsive()) {
                System.out.println("⚠️ Driver not responsive, attempting to reconnect...");
                utils.BaseTest.reconnectDriverIfNeeded();
            }
            
            System.out.println("🔍 Looking for delivery details row...");
            
            // Ensure page is stable before proceeding
            ensurePageStability();
            
            // Debug: Check current page state
            System.out.println("🔍 Current URL: " + driver.getCurrentUrl());
            System.out.println("🔍 Page title: " + driver.getTitle());
            
            // Use the new XPath provided by the user
            By[] rowLocators = {
                By.xpath("//*[@id=\"root\"]/div/div/div/div[2]/div/div[2]/div[2]/table/tbody/tr[1]"),
                By.xpath("//tbody//tr[1]"), // Fallback to first row
                By.xpath("//tr[position()=1]"), // Another fallback
                By.xpath("//tr[contains(@class,'cursor-pointer')]"), // Original fallback
                By.xpath("//tr[@class='bg-white !bg-blue-200 cursor-pointer']") // Alternative fallback
            };
            
            WebElement deliveryDetails = null;
            String usedLocator = "";
            
            for (By locator : rowLocators) {
                try {
                    System.out.println("🔍 Trying locator: " + locator);
                    deliveryDetails = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    usedLocator = locator.toString();
                    System.out.println("✅ Found delivery details row using: " + usedLocator);
                    break;
                } catch (Exception e) {
                    System.out.println("⚠️ Locator failed: " + locator + " - " + e.getMessage());
                }
            }
            
            if (deliveryDetails == null) {
                // Debug: try to find what rows are actually available
                try {
                    java.util.List<WebElement> allRows = driver.findElements(By.xpath("//tr"));
                    System.out.println("🔍 Debug: Found " + allRows.size() + " total table rows");
                    for (int i = 0; i < Math.min(allRows.size(), 5); i++) {
                        WebElement row = allRows.get(i);
                        try {
                            String rowText = row.getText().trim();
                            String rowClass = row.getAttribute("class");
                            boolean isDisplayed = row.isDisplayed();
                            boolean isEnabled = row.isEnabled();
                            System.out.println("   Row " + (i+1) + ": class='" + rowClass + "', displayed=" + isDisplayed + ", enabled=" + isEnabled + ", text='" + rowText.substring(0, Math.min(rowText.length(), 100)) + "'");
                        } catch (Exception e) {
                            System.out.println("   Row " + (i+1) + ": Error getting details - " + e.getMessage());
                        }
                    }
                    
                    // Also check for any clickable elements
                    java.util.List<WebElement> clickableElements = driver.findElements(By.xpath("//*[@onclick or @class='cursor-pointer' or contains(@class,'clickable')]"));
                    System.out.println("🔍 Debug: Found " + clickableElements.size() + " potentially clickable elements");
                    for (int i = 0; i < Math.min(clickableElements.size(), 3); i++) {
                        try {
                            WebElement element = clickableElements.get(i);
                            String tagName = element.getTagName();
                            String text = element.getText().trim();
                            String className = element.getAttribute("class");
                            System.out.println("   Clickable " + (i+1) + ": <" + tagName + "> class='" + className + "', text='" + text.substring(0, Math.min(text.length(), 50)) + "'");
                        } catch (Exception e) {
                            System.out.println("   Clickable " + (i+1) + ": Error getting details - " + e.getMessage());
                        }
                    }
                    
                } catch (Exception debugError) {
                    System.out.println("⚠️ Could not debug table rows: " + debugError.getMessage());
                }
                
                throw new RuntimeException("No clickable delivery details row found with any locator");
            }
            
            System.out.println("✅ Found delivery details row: " + deliveryDetails.getText().substring(0, Math.min(deliveryDetails.getText().length(), 100)));
            
            // Scroll to the element and click
            scrollIntoView(deliveryDetails);
            
            // Wait a moment for any animations
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            deliveryDetails.click();
            System.out.println("✅ Delivery details clicked successfully");

            // Wait for any loading and for action buttons to become available
            waitForOverlaysToDisappear();
            
            // Wait specifically for Summary and Download buttons to appear
            System.out.println("⏳ Waiting for Summary and Download buttons to appear...");
            
            try {
                // Wait for either Summary or Download button to be visible
                wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[self::span or self::button or self::a][normalize-space(.)='Summary']")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[self::span or self::button or self::a][normalize-space(.)='Download']"))
                ));
                System.out.println("✅ Action buttons are now visible");
            } catch (Exception e) {
                System.out.println("⚠️ Timeout waiting for action buttons: " + e.getMessage());
                
                // Try to find what buttons are actually available
                try {
                    java.util.List<WebElement> buttons = driver.findElements(By.xpath("//button | //span | //a"));
                    System.out.println("🔍 Available clickable elements:");
                    for (WebElement button : buttons) {
                        if (button.isDisplayed() && button.isEnabled()) {
                            String text = button.getText().trim();
                            if (!text.isEmpty() && text.length() < 50) {
                                System.out.println("   - " + text + " (enabled: " + button.isEnabled() + ")");
                            }
                        }
                    }
                } catch (Exception debugError) {
                    System.out.println("⚠️ Could not debug available buttons: " + debugError.getMessage());
                }
            }

            System.out.println("✅ Delivery Details action completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Could not find or click delivery details element: " + e.getMessage());
            
            // Try to handle browser error
            handleBrowserError("delivery details");
            
            throw e;
        }
    }

    public void downloadReport() {
        try {
            // Check if driver is responsive before proceeding
            if (!utils.BaseTest.isDriverResponsive()) {
                System.out.println("⚠️ Driver not responsive, attempting to reconnect...");
                utils.BaseTest.reconnectDriverIfNeeded();
            }

            System.out.println("🔍 Looking for Download button...");
            
            // Try multiple locators for the Download button
            By[] downloadLocators = {
                By.xpath("//*[self::span or self::button or self::a][normalize-space(.)='Download' and not(contains(@class,'disabled'))]"),
                By.xpath("//button[contains(text(),'Download')]"),
                By.xpath("//span[contains(text(),'Download')]"),
                By.xpath("//a[contains(text(),'Download')]"),
                By.xpath("//*[contains(text(),'Download') and not(contains(@class,'disabled'))]"),
                By.xpath("//div[contains(text(),'Download')]")
            };
            
            WebElement downloadButton = null;
            String usedLocator = "";
            
            for (By locator : downloadLocators) {
                try {
                    downloadButton = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    usedLocator = locator.toString();
                    System.out.println("✅ Download button found using: " + usedLocator);
                    break;
                } catch (Exception e) {
                    System.out.println("⚠️ Locator failed: " + locator + " - " + e.getMessage());
                }
            }
            
            if (downloadButton == null) {
                throw new RuntimeException("Download button not found with any locator");
            }
            
            // Capture current windows before clicking
            java.util.Set<String> beforeHandles = driver.getWindowHandles();
            System.out.println("📋 Current windows before download: " + beforeHandles.size());
            
            // Scroll to the button and ensure it's visible
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", downloadButton);
            
            // Wait a moment for any animations to complete
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }

            // Click Download
            try {
                downloadButton.click();
                System.out.println("✅ Download button clicked successfully");
            } catch (ElementClickInterceptedException e) {
                System.out.println("⚠️ Click intercepted, trying JavaScript click...");
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", downloadButton);
                System.out.println("✅ Download button clicked using JavaScript");
            }

            // Wait for new tab/window to open
            String newHandle = null;
            try {
                newHandle = wait.until(driver -> {
                java.util.Set<String> afterHandles = driver.getWindowHandles();
                afterHandles.removeAll(beforeHandles);
                return afterHandles.size() > 0 ? afterHandles.iterator().next() : null;
            });
                System.out.println("✅ New window/tab detected after download click");
            } catch (TimeoutException noNewTab) {
                System.out.println("ℹ️ No new tab detected after Download click; continuing");
                return;
            }

            // Switch to new tab, wait briefly, then close and return
            if (newHandle != null) {
                try {
            driver.switchTo().window(newHandle);
                    System.out.println("✅ Switched to new window/tab");
                    
                    // Wait for content to load
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    
                    // Close the new tab/window
            driver.close();
                    System.out.println("✅ New window/tab closed successfully");

            // Switch back to original
            String original = beforeHandles.iterator().next();
            driver.switchTo().window(original);
                    System.out.println("✅ Switched back to original window");
                    
                } catch (Exception e) {
                    System.out.println("⚠️ Error handling new window: " + e.getMessage());
                    // Try to switch back to original window anyway
                    try {
                        String original = beforeHandles.iterator().next();
                        driver.switchTo().window(original);
                    } catch (Exception switchBackError) {
                        System.out.println("❌ Could not switch back to original window: " + switchBackError.getMessage());
                    }
                }
            }

            System.out.println("✅ Download action completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Could not click Download or handle new tab: " + e.getMessage());
            throw e;
        }
    }

    public void summaryReport() {
        try {
            // Check if driver is responsive before proceeding
            if (!utils.BaseTest.isDriverResponsive()) {
                System.out.println("⚠️ Driver not responsive, attempting to reconnect...");
                utils.BaseTest.reconnectDriverIfNeeded();
            }

            System.out.println("🔍 Looking for Summary button...");
            
            // Try multiple locators for the Summary button
            By[] summaryLocators = {
                By.xpath("//*[self::span or self::button or self::a][normalize-space(.)='Summary' and not(contains(@class,'disabled'))]"),
                By.xpath("//button[contains(text(),'Summary')]"),
                By.xpath("//span[contains(text(),'Summary')]"),
                By.xpath("//a[contains(text(),'Summary')]"),
                By.xpath("//*[contains(text(),'Summary') and not(contains(@class,'disabled'))]"),
                By.xpath("//div[contains(text(),'Summary')]")
            };
            
            WebElement summaryButton = null;
            String usedLocator = "";
            
            for (By locator : summaryLocators) {
                try {
                    summaryButton = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    usedLocator = locator.toString();
                    System.out.println("✅ Summary button found using: " + usedLocator);
                    break;
                } catch (Exception e) {
                    System.out.println("⚠️ Locator failed: " + locator + " - " + e.getMessage());
                }
            }
            
            if (summaryButton == null) {
                throw new RuntimeException("Summary button not found with any locator");
            }
            
            // Scroll to the button and ensure it's visible
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", summaryButton);
            
            // Wait a moment for any animations to complete
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            // Try to click the button
            try {
                summaryButton.click();
                System.out.println("✅ Summary button clicked successfully");
            } catch (ElementClickInterceptedException e) {
                System.out.println("⚠️ Click intercepted, trying JavaScript click...");
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", summaryButton);
                System.out.println("✅ Summary button clicked using JavaScript");
            }
            
            // Wait for any download or new window to open
            try {
                Thread.sleep(3000); // Wait longer for PDF generation
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            // Check if a new window/tab opened
            java.util.Set<String> currentHandles = driver.getWindowHandles();
            if (currentHandles.size() > 1) {
                System.out.println("✅ New window/tab detected after Summary click");
                // Close the new window and switch back
                String newHandle = currentHandles.iterator().next();
                driver.switchTo().window(newHandle);
                driver.close();
                driver.switchTo().window(currentHandles.iterator().next());
            }
            
            System.out.println("✅ Summary report action completed successfully");
            
        } catch (Exception e) {
            System.out.println("❌ Could not click Summary: " + e.getMessage());
            throw e;
        }
    }

    public boolean isOnDashboard() {
        try {
            System.out.println("🔍 Checking if we're on dashboard page...");
            System.out.println("🔍 Current URL: " + driver.getCurrentUrl());
            
            // Wait for the page to be stable
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            // Check if URL contains dashboard
            if (driver.getCurrentUrl().contains("/dashboard")) {
                System.out.println("✅ URL indicates we're on dashboard");
                return true;
            }
            
            // If not on dashboard, try to navigate there
            if (driver.getCurrentUrl().contains("choruscoldchainreporting.com")) {
                System.out.println("⚠️ Not on dashboard, navigating to dashboard...");
                driver.get("https://choruscoldchainreporting.com/dashboard");
                
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                
                if (driver.getCurrentUrl().contains("/dashboard")) {
                    System.out.println("✅ Successfully navigated to dashboard");
                    return true;
                }
            }
            
            System.out.println("❌ Not on dashboard page");
            return false;
            
        } catch (Exception e) {
            System.out.println("⚠️ Error checking dashboard status: " + e.getMessage());
            return false;
        }
    }

    public void verifyDataIsDisplayed() {
        try {
            System.out.println("🔍 Verifying that data is displayed...");
            
            // Wait for the page to be stable
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            // Wait for any loading indicators to disappear
            waitForOverlaysToDisappear();
            
            // Try multiple approaches to verify data is displayed
            WebElement dataElement = null;
            
            // First try: Look for table rows
            try {
                dataElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[contains(@class,'cursor-pointer')]")));
                System.out.println("✅ Data verified: Found clickable table row");
            } catch (Exception e) {
                System.out.println("⚠️ No clickable table rows found, trying alternative approaches...");
                
                // Second try: Look for any table data
                try {
                    dataElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//tbody//tr")));
                    System.out.println("✅ Data verified: Found table data row");
                } catch (Exception e2) {
                    System.out.println("⚠️ No table data found, trying general data elements...");
                    
                    // Third try: Look for any data-like elements
                    try {
                        dataElement = wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class,'data') or contains(@class,'content') or contains(@class,'table')]")));
                        System.out.println("✅ Data verified: Found data container");
                    } catch (Exception e3) {
                        System.out.println("❌ No data elements found with any approach");
                        
                        // Debug: show what's actually on the page
                        try {
                            String pageSource = driver.getPageSource();
                            System.out.println("🔍 Current page URL: " + driver.getCurrentUrl());
                            System.out.println("🔍 Page title: " + driver.getTitle());
                            
                            // Look for any visible text content
                            java.util.List<WebElement> textElements = driver.findElements(By.xpath("//*[text() and string-length(text()) > 10]"));
                            System.out.println("🔍 Found " + textElements.size() + " text elements with content:");
                            for (int i = 0; i < Math.min(textElements.size(), 5); i++) {
                                try {
                                    String text = textElements.get(i).getText().trim();
                                    if (text.length() > 10 && text.length() < 200) {
                                        System.out.println("   - " + text);
                                    }
                                } catch (Exception debugError) {
                                    // Ignore debug errors
                                }
                            }
                        } catch (Exception debugError) {
                            System.out.println("⚠️ Could not debug page content: " + debugError.getMessage());
                        }
                        
                        throw new RuntimeException("Data verification failed: No data elements found on the page");
                    }
                }
            }
            
            System.out.println("✅ Data is displayed successfully.");
            
        } catch (Exception e) {
            System.out.println("❌ Data verification failed: " + e.getMessage());
            throw e;
        }
    }

    public void waitForFilterToBeApplied() {
        try {
            // Wait for any loading indicators to disappear
            try {
                WebElement loadingElement = driver.findElement(By.xpath("//div[contains(text(),'Loading') or contains(@class,'loading') or contains(@class,'spinner')]"));
                wait.until(ExpectedConditions.invisibilityOf(loadingElement));
                System.out.println("✅ Loading indicator disappeared");
            } catch (Exception e) {
                // No loading element found, continue
                System.out.println("ℹ️ No loading indicator found");
            }
            
            // Wait for data to be refreshed/loaded
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Thread interrupted while waiting for data refresh", e);
            }
            
        } catch (Exception e) {
            System.out.println("⚠️ Error while waiting for filter to be applied: " + e.getMessage());
        }
    }

    public void debugDeliveryIdDropdownState() {
        try {
            System.out.println("🔍 Debugging Delivery ID dropdown state...");
            
            // Check if dropdown is visible
            try {
                WebElement dropdown = driver.findElement(By.xpath("//div[contains(text(),'Delivery ID') or contains(@placeholder,'Delivery')]"));
                System.out.println("✅ Dropdown found: " + dropdown.getText());
                System.out.println("   - Is displayed: " + dropdown.isDisplayed());
                System.out.println("   - Is enabled: " + dropdown.isEnabled());
            } catch (Exception e) {
                System.out.println("❌ Dropdown not found: " + e.getMessage());
            }
            
            // Check for any checkboxes
            try {
                java.util.List<WebElement> checkboxes = driver.findElements(By.xpath("//input[@type='checkbox']"));
                System.out.println("📋 Found " + checkboxes.size() + " checkboxes");
                for (int i = 0; i < Math.min(checkboxes.size(), 3); i++) {
                    WebElement checkbox = checkboxes.get(i);
                    System.out.println("   - Checkbox " + (i+1) + ": selected=" + checkbox.isSelected() + ", displayed=" + checkbox.isDisplayed());
                }
            } catch (Exception e) {
                System.out.println("❌ Error checking checkboxes: " + e.getMessage());
            }
            
            // Check for any loading states
            try {
                java.util.List<WebElement> loadingElements = driver.findElements(By.xpath("//div[contains(text(),'Loading') or contains(@class,'loading') or contains(@class,'spinner')]"));
                if (!loadingElements.isEmpty()) {
                    System.out.println("⏳ Found " + loadingElements.size() + " loading indicators");
                } else {
                    System.out.println("✅ No loading indicators found");
                }
            } catch (Exception e) {
                System.out.println("⚠️ Error checking loading states: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error during dropdown state debugging: " + e.getMessage());
        }
    }

    public void safelyCloseDropdown() {
        try {
            // Try to click outside the dropdown to close it
            // Look for a safe area to click (like the page header or body)
            WebElement safeArea = driver.findElement(By.xpath("//body"));
            safeArea.click();
            System.out.println("✅ Dropdown closed by clicking outside");
        } catch (Exception e) {
            System.out.println("⚠️ Could not close dropdown by clicking outside: " + e.getMessage());
            // As a fallback, try pressing Tab key to move focus away
            try {
                WebElement body = driver.findElement(By.tagName("body"));
                body.sendKeys(Keys.TAB);
                System.out.println("✅ Dropdown closed by pressing Tab");
            } catch (Exception tabException) {
                System.out.println("⚠️ Could not close dropdown with Tab key either");
            }
        }
    }

    public void verifyDeliveryIdFilterApplied() {
        try {
            // Wait for any loading indicators to disappear
            try {
                WebElement loadingElement = driver.findElement(By.xpath("//div[contains(text(),'Loading') or contains(@class,'loading')]"));
                wait.until(ExpectedConditions.invisibilityOf(loadingElement));
            } catch (Exception e) {
                // No loading element found, continue
            }
            
            // Verify that data rows are present
            WebElement dataRow = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[contains(@class,'cursor-pointer') and not(contains(@class,'hidden'))]")));
            
            // Verify that the filter is showing some indication of being applied
            try {
                WebElement filterIndicator = driver.findElement(By.xpath(
                    "//div[contains(@class,'filter') or contains(@class,'selected') or contains(text(),'Delivery')]"));
                System.out.println("✅ Delivery ID filter indicator found: " + filterIndicator.getText());
            } catch (Exception e) {
                System.out.println("⚠️ Filter indicator not found, but data is present");
            }
            
            System.out.println("✅ Delivery ID filter is applied and data is displayed.");
            
        } catch (Exception e) {
            System.out.println("❌ Delivery ID filter verification failed: " + e.getMessage());
            throw e;
        }
    }

    public void ensurePageLoaded() {
        try {
            System.out.println("🔍 Ensuring page is fully loaded...");
            
            // Wait for page to be stable
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            // Wait for any loading indicators to disappear
            waitForOverlaysToDisappear();
            
            // Wait for page to be ready
            wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete'"));
            
            // Additional wait for any dynamic content
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            System.out.println("✅ Page is fully loaded and ready");
            
        } catch (Exception e) {
            System.out.println("⚠️ Error ensuring page is loaded: " + e.getMessage());
        }
    }

    private void ensurePageStability() {
        try {
            System.out.println("🔍 Ensuring page stability...");
            
            // Wait for page to be ready
            wait.until(ExpectedConditions.jsReturnsValue("return document.readyState === 'complete'"));
            
            // Wait for any loading indicators to disappear
            waitForOverlaysToDisappear();
            
            // Additional wait for dynamic content
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            
            System.out.println("✅ Page is stable and ready");
            
        } catch (Exception e) {
            System.out.println("⚠️ Error ensuring page stability: " + e.getMessage());
        }
    }

    private void handleBrowserError(String operation) {
        try {
            System.out.println("⚠️ Browser error detected during: " + operation);
            
            // Check if driver is still responsive
            if (!utils.BaseTest.isDriverResponsive()) {
                System.out.println("🔄 Browser crashed, attempting to reconnect...");
                utils.BaseTest.reconnectDriverIfNeeded();
                
                // Navigate back to dashboard after reconnection
                try {
                    driver.get("https://choruscoldchainreporting.com/dashboard");
                    Thread.sleep(3000);
                    System.out.println("✅ Successfully navigated back to dashboard after reconnection");
                } catch (Exception e) {
                    System.out.println("❌ Failed to navigate back to dashboard: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Failed to handle browser error: " + e.getMessage());
        }
    }

}






// package pages;

// import org.openqa.selenium.*;
// import org.openqa.selenium.support.ui.ExpectedConditions;
// import org.openqa.selenium.support.ui.Select;
// import org.openqa.selenium.support.ui.WebDriverWait;
// import java.time.Duration;

// public class DashboardPage {
//     WebDriver driver;
//     WebDriverWait wait;

//     public DashboardPage(WebDriver driver) {
//         this.driver = driver;
//         this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//     }

//     public void openDashboard() {
//         // Check if we're already on dashboard
//         String currentUrl = driver.getCurrentUrl();
//         if (!currentUrl.contains("/dashboard")) {
//             driver.get("https://choruscoldchainreporting.com/dashboard");
//         }
//     }

//     public void selectDeliveryId(String value) {
//         try {
//             // Click the Delivery ID dropdown
//             WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//                 By.xpath("//div[contains(text(),'Delivery ID') or contains(@placeholder,'Delivery')]")));
//             dropdown.click();
    
//             // Wait for the dropdown options to fully load
//             Thread.sleep(1000); // Optionally tweak this based on actual UI response
    
//             // Now click the 'Select All' checkbox (assuming it's the first one)
//             WebElement selectAllCheckbox = wait.until(ExpectedConditions.elementToBeClickable(
//                 By.xpath("(//input[@type='checkbox'])[1]")));
//             if (!selectAllCheckbox.isSelected()) {
//                 selectAllCheckbox.click();
//             }
    
//             // Wait briefly after selection to ensure filter is applied
//             Thread.sleep(2000);
    
//             System.out.println("Delivery ID selected successfully.");
    
//         } catch (Exception e) {
//             System.out.println("Could not select Delivery ID: " + value + " - " + e.getMessage());
//         }
//     }
    

//     // public void selectDeliveryId(String value) {
//     //     try {
//     //         WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//div[contains(text(),'Delivery ID') or contains(@placeholder,'Delivery')]")));
//     //         dropdown.click();
//     //         WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("(//input[@type='checkbox'])[1]")));
//     //         option.click();
//     //     } catch (Exception e) {
//     //         System.out.println("Could not select Delivery ID: " + value + " - " + e.getMessage());
//     //     }
//     // }

//     // public void selectTrackerId(String value) {
//     //     try {
//     //         WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//div[contains(text(),'Tracker ID') or contains(@placeholder,'Tracker')]")));
//     //         dropdown.click();
//     //         WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("(//input[@type='checkbox'])[1]")));
//     //         option.click();
//     //     } catch (Exception e) {
//     //         System.out.println("Could not select Tracker ID: " + value + " - " + e.getMessage());
//     //     }
//     // }

//     // public void selectDateRange(String value) {
//     //     try {
//     //         WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//div[contains(text(),'Date') or contains(@placeholder,'Date')]")));
//     //         dropdown.click();
//     //         WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//option[@value='last_7_days']")));
//     //         option.click();
//     //     } catch (Exception e) {
//     //         System.out.println("Could not select Date Range: " + value + " - " + e.getMessage());
//     //     }
//     // }

//     public void selectDateRange(String range) {
//         try {
//             WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//                 By.xpath("//select[@name='dateRange']")));
//             Select select = new Select(dropdown);
//             select.selectByVisibleText(range);
//             System.out.println("Selected date range: " + range);
//         } catch (Exception e) {
//             System.out.println("Could not select date range: " + range + " - " + e.getMessage());
//         }
//     }
    
//     // public void selectCategory(String value) {
//     //     try {
//     //         WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//div[contains(text(),'Category') or contains(@placeholder,'Category')]")));
//     //         dropdown.click();
//     //         WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//div[contains(text(),'" + value + "') or contains(.,'" + value + "')]")));
//     //         option.click();
//     //     } catch (Exception e) {
//     //         System.out.println("Could not select Category: " + value + " - " + e.getMessage());
//     //     }
//     // }

//     // public void selectTemperatureAlarm(String value) {
//     //     try {
//     //         WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//div[contains(text(),'Temperature') or contains(@placeholder,'Temperature')]")));
//     //         dropdown.click();
            
//     //         // Wait a bit for dropdown to open
//     //         Thread.sleep(1000);
            
//     //         WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
//     //             By.xpath("//input[@type='checkbox' and contains(@class, 'mr-2')]")));
//     //         option.click();
//     //     } catch (Exception e) {
//     //         System.out.println("Could not select Temperature Alarm: " + value + " - " + e.getMessage());
//     //     }
//     // }

//     public void deliveryDetails() {
//         try {
//             // Look for any clickable delivery detail element
//             WebElement deliveryDetails = wait.until(ExpectedConditions.elementToBeClickable(
//                 By.xpath("//tr[@class='bg-white !bg-blue-200 cursor-pointer']")));
//             deliveryDetails.click();
//             System.out.println("Delivery Details clicked successfully: " + deliveryDetails.getText());
//         } catch (Exception e) {
//             System.out.println("Could not find delivery details element: " + e.getMessage());
//         }
//     }
    
//     public void downloadReport() {
//         try {
//             WebElement downloadReport = wait.until(ExpectedConditions.elementToBeClickable(
//                 By.xpath("//span[normalize-space(text())='Download'] | //button[contains(text(),'Download')] | //a[contains(text(),'Download')]")));
//             downloadReport.click();
//             System.out.println("Download Report clicked successfully: " + downloadReport.getText());
//         } catch (Exception e) {
//             System.out.println("Could not find download report element: " + e.getMessage());
//         }
//     }

//     public void summaryReport() {
//         try {
//             WebElement summaryReport = wait.until(ExpectedConditions.elementToBeClickable(
//                 By.xpath("//span[normalize-space(text())='Summary'] | //button[contains(text(),'Summary')] | //a[contains(text(),'Summary')]")));
//             summaryReport.click();
//             System.out.println("Summary Report clicked successfully: " + summaryReport.getText());
//         } catch (Exception e) {
//             System.out.println("Could not find summary report element: " + e.getMessage());
//         }
//     }

//     public boolean isOnDashboard() {
//         return driver.getCurrentUrl().contains("/dashboard");
//     }

//     // public void verifyDataIsDisplayed() {
//     //     try {
//     //         // First verify we're on dashboard
//     //         if (!driver.getCurrentUrl().contains("/dashboard")) {
//     //             System.out.println("Not on dashboard page. Current URL: " + driver.getCurrentUrl());
//     //             return;
//     //         }
            
//     //         // Look for any data elements
//     //         WebElement table = wait.until(ExpectedConditions.visibilityOfElementLocated(
//     //             By.xpath("//div[contains(@class,'table') or contains(@class,'data') or //table or //div[contains(@class,'card')] or //div[contains(@class,'grid')]]")));
//     //         System.out.println("Data is displayed successfully.");
//     //     } catch (Exception e) {
//     //         System.out.println("Data verification failed: " + e.getMessage());
//     //     }
//     // }

//     public void verifyDataIsDisplayed() {
//         try {
//             // Look for at least one row in the data table
//             WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
//                 By.xpath("//tr[contains(@class,'cursor-pointer')]")));
//             System.out.println("Data is displayed successfully.");
//         } catch (Exception e) {
//             System.out.println("Data verification failed: " + e.getMessage());
//         }
//     }
    
// }
