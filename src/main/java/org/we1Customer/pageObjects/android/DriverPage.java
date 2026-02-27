package org.we1Customer.pageObjects.android;

import java.util.List;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class DriverPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public DriverPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- Update Popup Elements ----------

    @AndroidFindBy(xpath = "//*[contains(@text, 'New update is available')]")
    private WebElement updatePopup;

    @AndroidFindBy(accessibility = "Skip")
    private WebElement skipButton;

    @AndroidFindBy(xpath = "//android.widget.Button[@text='Update'] | //android.widget.Button[@content-desc='Update'] | //*[contains(@text, 'Update')]")
    private WebElement updateButton;

    // ---------- ACTIONS ----------

    public void handleUpdatePopup() {
        System.out.println("DEBUG: Handling Driver App Launch Screens...");
        try {
            // 0. Dynamic: Click "Agree" button if it appears (privacy/terms consent)
            // Uses findElements() — no exception if not present, instantly skips.
            try {
                List<WebElement> agreeBtns = driver.findElements(
                        AppiumBy.xpath("//*[@content-desc='Agree' or @text='Agree']"));
                if (agreeBtns.size() > 0) {
                    agreeBtns.get(0).click();
                    System.out.println("DEBUG: [Driver] Agree button found and clicked.");
                    Thread.sleep(1000);
                } else {
                    System.out.println("DEBUG: [Driver] No Agree button — continuing.");
                }
            } catch (Exception e) {
                System.out.println("DEBUG: [Driver] Agree check skipped: " + e.getMessage());
            }

            // 1. Check for Intro Skip Button first
            if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
                System.out.println("DEBUG: Intro 'Skip' button found. Clicking it...");
                skipButton.click();
                Thread.sleep(2000);
            }

            // 2. Check for Update Popup
            if (driver.findElements(
                    AppiumBy.xpath("//*[contains(@text, 'New update is available')]")).size() > 0) {
                System.out.println("DEBUG: Update Popup detected! Dismissing with Back button...");
                driver.navigate().back();
                Thread.sleep(2000);
            } else {
                System.out.println("DEBUG: No Update Popup found.");
            }

            // 3. Handle Location Permission if it appears
            try {
                List<WebElement> allowBtns = driver.findElements(AppiumBy.xpath(
                        "//android.widget.Button[@resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button']"));
                if (allowBtns.size() > 0) {
                    allowBtns.get(0).click();
                    System.out.println("DEBUG: Location permission granted for Driver App.");
                    Thread.sleep(1000);
                }
            } catch (Exception e) {
                // Ignore
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Error handling launch screens: " + e.getMessage());
        }
    }

    public void acceptRide() {
        System.out.println("DEBUG: Looking for ride request in Driver App...");

        try {
            // Wait for the ride request to appear (generous timeout)
            WebDriverWait rideWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(30));

            // Log page source for debugging
            System.out.println("DEBUG: Driver App Page Source:\n" + driver.getPageSource());

            // Try multiple strategies to find and click the Accept button
            WebElement acceptButton = null;

            // Strategy 1: Look for "Accept" accessibility ID
            try {
                acceptButton = rideWait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Accept")));
            } catch (Exception e) {
                System.out.println("DEBUG: 'Accept' accessibilityId not found, trying other locators...");
            }

            // Strategy 2: Look for button with text "Accept"
            if (acceptButton == null) {
                try {
                    acceptButton = rideWait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//*[contains(@text, 'Accept') or contains(@content-desc, 'Accept')]")));
                } catch (Exception e) {
                    System.out.println("DEBUG: 'Accept' text/content-desc not found...");
                }
            }

            // Strategy 3: Look for a clickable button in the ride request area
            if (acceptButton == null) {
                try {
                    // Some apps use a "Tap to Accept" or slide-to-accept pattern
                    acceptButton = rideWait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath(
                                    "//*[contains(@content-desc, 'accept') or contains(@content-desc, 'Tap')]")));
                } catch (Exception e) {
                    System.out.println("DEBUG: No accept-related elements found.");
                }
            }

            if (acceptButton != null) {
                acceptButton.click();
                System.out.println("DEBUG: Ride ACCEPTED by Driver!");
                Thread.sleep(3000); // Wait for ride to be confirmed

                // Log page source after acceptance
                System.out.println("DEBUG: Page Source after acceptance:\n" + driver.getPageSource());
            } else {
                System.out.println("DEBUG: Could not find Accept button. Dumping page source:");
                System.out.println(driver.getPageSource());
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Error during ride acceptance: " + e.getMessage());
            e.printStackTrace();
            try {
                System.out.println("DEBUG: Page Source at failure:\n" + driver.getPageSource());
            } catch (Exception ex) {
                // Ignore
            }
        }
    }

    // ─── PROFILE TAB & LOGOUT FLOW ──────────────────────────────────────────────

    /**
     * Clicks the Profile tab in the Driver app bottom navigation.
     * content-desc = "Profile\nTab 5 of 5" (same structure as user app)
     */
    public void clickProfileTab() {
        System.out.println("DEBUG: [Driver] Clicking Profile tab...");
        try {
            WebElement profileTab = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.view.View[@content-desc=\"Profile\nTab 5 of 5\"]")));
            profileTab.click();
            System.out.println("DEBUG: [Driver] Profile tab clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Profile tab click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Driver Profile tab: " + e.getMessage());
        }
    }

    /**
     * Clicks 'Manage Account' from the Driver Profile Details screen.
     * content-desc = "Manage Account"
     */
    public void clickManageAccount() {
        System.out.println("DEBUG: [Driver] Clicking Manage Account...");
        try {
            WebElement el = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.view.View[@content-desc=\"Manage Account\"]")));
            el.click();
            System.out.println("DEBUG: [Driver] Manage Account clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Manage Account click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Driver Manage Account: " + e.getMessage());
        }
    }

    /**
     * Clicks the 'Logout' row from the Manage Account screen.
     * content-desc = "Logout", class = android.view.View
     */
    public void clickLogout() {
        System.out.println("DEBUG: [Driver] Clicking Logout...");
        try {
            WebElement el = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.view.View[@content-desc=\"Logout\"]")));
            el.click();
            System.out.println("DEBUG: [Driver] Logout clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Logout click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Driver Logout: " + e.getMessage());
        }
    }

    /**
     * Confirms Logout on the popup dialog.
     * android.widget.Button with content-desc = "Logout"
     */
    public void confirmLogout() {
        System.out.println("DEBUG: [Driver] Confirming Logout on dialog...");
        try {
            WebElement logoutBtn = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.widget.Button[@content-desc=\"Logout\"]")));
            logoutBtn.click();
            System.out.println("DEBUG: [Driver] Logout confirmed. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Logout confirm failed: " + e.getMessage());
            throw new RuntimeException("Could not confirm Driver Logout: " + e.getMessage());
        }
    }
}
