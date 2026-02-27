package org.we1Customer.pageObjects.android;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class HomePage extends AndroidActions {

    // driver is inherited from AndroidActions

    public HomePage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ===== Header =====
    private WebElement locationHeader() {
        return driver.findElement(AppiumBy.accessibilityId("Your Location"));
    }

    private WebElement searchServices() {
        return driver.findElement(AppiumBy.accessibilityId("Find Services"));
    }

    // ===== Category Tabs =====
    private WebElement transportTab() {
        return driver.findElement(AppiumBy.accessibilityId("Transport"));
    }

    private WebElement deliveryTab() {
        return driver.findElement(AppiumBy.accessibilityId("Delivery"));
    }

    private WebElement providerTab() {
        return driver.findElement(AppiumBy.accessibilityId("Provider"));
    }

    // ===== Services =====
    private WebElement bikeRide() {
        return driver.findElement(AppiumBy.accessibilityId("Bike Ride"));
    }

    private WebElement taxiRide() {
        return driver.findElement(AppiumBy.accessibilityId("Taxi Ride"));
    }

    private WebElement courierService() {
        return driver.findElement(AppiumBy.accessibilityId("Courier Service"));
    }

    private WebElement autoRide() {
        return driver.findElement(AppiumBy.accessibilityId("Auto Ride"));
    }

    private WebElement banner() {
        return driver.findElement(
                AppiumBy.xpath("//*[contains(@text, 'Fast & Tasty') or contains(@content-desc, 'Fast & Tasty')]"));
    }

    public void swipeBanner() {
        WebElement element = waitForVisibility(banner());
        swipeAction((org.openqa.selenium.remote.RemoteWebElement) element, "left");
    }

    private By homeIcon = AppiumBy.xpath(
            "//android.view.View[@content-desc='Home']/android.widget.Button");

    // ===== Wallet =====
    private WebElement walletBalance() {
        return driver.findElement(
                AppiumBy.xpath("//android.view.View[contains(@content-desc,'Wallet Balance')]"));
    }

    private WebElement topUpButton() {
        return driver.findElement(AppiumBy.accessibilityId("TopUp"));
    }

    private WebElement historyButton() {
        return driver.findElement(AppiumBy.accessibilityId("History"));
    }

    private WebElement payButton() {
        return driver.findElement(AppiumBy.accessibilityId("Pay"));
    }

    // ===== Actions (WITH WAITS) =====

    public void clickSearch() {
        waitForClickable(searchServices()).click();
    }

    public void selectTransportTab() {
        waitForClickable(transportTab()).click();
    }

    public void selectDeliveryTab() {
        waitForClickable(deliveryTab()).click();
    }

    public void selectProviderTab() {
        waitForClickable(providerTab()).click();
    }

    public void selectBikeRide() {
        waitForClickable(bikeRide()).click();
    }

    public void selectTaxiRide() {
        waitForClickable(taxiRide()).click();
    }

    public void selectCourierService() {
        waitForClickable(courierService()).click();
    }

    public void selectAutoRide() {
        waitForClickable(autoRide()).click();
    }

    public void clickHomeIcon() {
        try {
            waitForClickable(driver.findElement(homeIcon)).click();
            System.out.println("Clicked Home Icon successfully.");
        } catch (Exception e) {
            System.out.println("Failed to click Home Icon. Exception: " + e.getMessage());
            System.out.println("DEBUG: Page Source at Home Icon failure:\n" + driver.getPageSource());
            throw e;
        }
    }

    public void clickTopUp() {
        waitForClickable(topUpButton()).click();
    }

    public void clickHistory() {
        waitForClickable(historyButton()).click();
    }

    public void clickPay() {
        waitForClickable(payButton()).click();
    }

    public ProfilePage clickProfileTab() {
        // Accessibility ID from user screenshot: "Profile\nTab 5 of 5"
        try {
            driver.findElement(AppiumBy.accessibilityId("Profile\nTab 5 of 5")).click();
            System.out.println("Clicked 'Profile' tab.");
        } catch (Exception e) {
            System.out.println("Could not find Profile tab with exact string, trying partial match...");
            driver.findElement(AppiumBy.xpath("//*[contains(@content-desc, 'Profile')]")).click();
            System.out.println("Clicked 'Profile' tab via XPath.");
        }
        return new ProfilePage(driver);
    }

    public boolean isWalletDisplayed() {
        return waitForVisibility(walletBalance()).isDisplayed();
    }

    public void enterPickUpLocation(String location) {
        waitForVisibility(driver.findElement(AppiumBy.className("android.widget.EditText")));
        java.util.List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
        if (editTexts.size() > 0) {
            editTexts.get(0).click();
            editTexts.get(0).clear();
            editTexts.get(0).sendKeys(location);
            try {
                // Wait for suggestions to load
                Thread.sleep(3000);
                String firstWord = location.split(" ")[0];
                // Suggestion is a Button with content-desc containing the text
                java.util.List<WebElement> suggestions = driver.findElements(
                        AppiumBy.xpath("//android.widget.Button[contains(@content-desc, '" + firstWord + "')]"));
                if (suggestions.size() > 0) {
                    suggestions.get(0).click();
                    System.out.println("Clicked PickUp Suggestion: " + suggestions.get(0).getAttribute("content-desc"));
                } else {
                    System.out.println("No suggestions found for: " + location);
                }
                driver.hideKeyboard();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void enterDropLocation(String location) {
        try {
            Thread.sleep(2000); // Wait for UI to settle
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        java.util.List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
        System.out.println("Drop Location Debug: Found " + editTexts.size() + " EditText elements.");

        WebElement dropInput = null;
        if (editTexts.size() > 1) {
            dropInput = editTexts.get(1);
        } else if (editTexts.size() == 1) {
            dropInput = editTexts.get(0);
        }

        if (dropInput != null) {
            dropInput.click();
            dropInput.clear();
            dropInput.sendKeys(location);
            try {
                // Wait for suggestions to load
                Thread.sleep(3000);
                String firstWord = location.split(" ")[0];
                // Suggestion is a Button with content-desc containing the text
                java.util.List<WebElement> suggestions = driver.findElements(
                        AppiumBy.xpath("//android.widget.Button[contains(@content-desc, '" + firstWord + "')]"));
                if (suggestions.size() > 0) {
                    suggestions.get(0).click();
                    System.out
                            .println("Clicked DropOff Suggestion: " + suggestions.get(0).getAttribute("content-desc"));
                } else {
                    System.out.println("No suggestions found for: " + location);
                }
                driver.hideKeyboard();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Drop Location Debug: No EditText found!");
        }
    }

    public void clickConfirm() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        WebElement confirmBtn = waitForClickable(driver.findElement(AppiumBy.accessibilityId("Confirm")));
        System.out.println("Confirm Button found. Enabled: " + confirmBtn.isEnabled());
        confirmBtn.click();
        System.out.println("Confirm Button clicked.");
    }

    public void selectAutoFromList() {
        try {
            Thread.sleep(3000); // Wait for vehicle list to load
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        // Locate 'Auto' specifically, avoiding 'Auto EV Max' if possible, or just the
        // first 'Auto' that isn't the tab
        // Based on screenshot, "Auto" is a TextView or similar.
        // Using xpath to find text 'Auto' and maybe checks it's not the tab.
        // Simplified: Find element with text "Auto" that is likely in the list.
        // Strategies:
        // 1. //android.widget.TextView[@text='Auto']
        // 2. //*[contains(@text, 'Auto') and not(contains(@text, 'Auto Ride'))]

        try {
            // Try to find the specific "Auto" entry.
            // On the screen there is "Auto EV Max" and "Auto".
            // "Auto" has price next to it.

            // Let's try finding by exact text "Auto" if it's a TextView
            WebElement autoOption = driver.findElement(AppiumBy.xpath("//android.widget.TextView[@text='Auto']"));
            autoOption.click();
            System.out.println("Selected 'Auto' from list.");
        } catch (Exception e) {
            System.out.println("Could not find exact 'Auto' text, trying contains...");
            try {
                java.util.List<WebElement> autos = driver
                        .findElements(AppiumBy.xpath("//android.widget.TextView[contains(@text, 'Auto')]"));
                // Filter out "Auto Ride" tab if visible, or just click the one with a price?
                // For now, let's assume the list is below.
                if (autos.size() > 0) {
                    // Click the last one as it's likely the list item, not the top tab
                    autos.get(autos.size() - 1).click();
                    System.out.println("Clicked last 'Auto' found.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public void clickRideNow() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        waitForClickable(driver.findElement(AppiumBy.accessibilityId("Ride Now"))).click();
        System.out.println("Clicked 'Ride Now' button.");
    }

    public void waitForRideAcceptance() {
        System.out.println("Waiting for driver to accept the ride (Manual Action required)...");
        try {
            // Wait for OTP text to appear, indicating acceptance
            // XPath based on screenshot: //android.view.View[contains(@content-desc, 'OTP
            // :')] or similar
            // Using a generous timeout for manual interaction
            WebDriverWait longWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(120));
            WebElement otpElement = longWait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.xpath("//*[contains(@content-desc, 'OTP') or contains(@text, 'OTP')]")));

            System.out.println("Ride Accepted! OTP details found.");
            System.out.println("OTP Element Text/Desc: " + otpElement.getAttribute("content-desc"));

        } catch (Exception e) {
            System.out.println("Ride was not accepted within the timeout or OTP not found.");
            System.out.println("DEBUG: Page Source at failure:\n" + driver.getPageSource());
            e.printStackTrace();
        }
    }
}
