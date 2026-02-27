package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.DriverPage;
import org.we1Customer.pageObjects.android.HomePage;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.UserRegistrationPage;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.InteractsWithApps;

/**
 * Test 3: End-to-end ride flow.
 * 
 * Pre-requisites:
 * - UserRegistrationTest must have run (customer registered & app installed)
 * - DriverRegistrationTest must have run (driver registered & app installed)
 * 
 * Flow:
 * 1. Open Customer app → Login as existing user (if needed)
 * 2. Select Transport → Auto Ride → Enter locations → Confirm → Ride Now
 * 3. Switch to Driver app → Accept ride
 * 4. Switch back to Customer app → Verify ride accepted
 */
public class RideFlowTest extends BaseTest {

    private static final String DRIVER_APP_PACKAGE = "com.we1.driver";

    @Override
    protected boolean isNoReset() {
        return true; // Preserve customer app data (already registered)
    }

    @Test
    public void userBookRideAndDriverAccept() throws InterruptedException {

        System.out.println("===== STARTING RIDE FLOW =====");

        // Capture the customer app package for switching back later
        String customerAppPackage = driver.getCurrentPackage();
        System.out.println("Customer App Package: " + customerAppPackage);

        // --- STEP 1: Handle Customer App State ---
        // With noReset=true the app may be on home, login, or welcome screen.
        // We try to handle all scenarios gracefully.
        Thread.sleep(3000); // Let app settle

        System.out.println("DEBUG: Checking app state...");

        // Handle any permission dialog first
        try {
            if (driver.findElements(AppiumBy.xpath(
                    "//android.widget.Button[@resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button']"))
                    .size() > 0) {
                driver.findElement(AppiumBy.xpath(
                        "//android.widget.Button[@resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button']"))
                        .click();
                System.out.println("Handled location permission popup.");
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            // Ignore
        }

        // Check what screen we are on
        boolean onHomeScreen = false;

        // Check if on home screen (Transport tab visible)
        try {
            if (driver.findElements(AppiumBy.accessibilityId("Transport")).size() > 0) {
                onHomeScreen = true;
                System.out.println("Already on Home screen. No login needed.");
            }
        } catch (Exception e) {
            // Not on home screen
        }

        // If NOT on home screen, we need to go through login
        if (!onHomeScreen) {
            System.out.println("Not on Home screen. Proceeding with login...");

            try {
                // Handle Skip/Welcome screen if visible
                UserRegistrationPage regPage = new UserRegistrationPage(driver);
                if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
                    regPage.handleWelcomeScreen();
                    Thread.sleep(2000);
                }

                // Check if language selection is visible
                LoginPage loginPage = new LoginPage(driver);
                if (driver.findElements(AppiumBy.accessibilityId("English")).size() > 0) {
                    loginPage.setLanguageSelection();
                    loginPage.setCurrency();
                    loginPage.setNextpage();
                }

                // Check if Mobile Number field is visible
                if (driver.findElements(AppiumBy.accessibilityId("Mobile Number")).size() > 0) {
                    loginPage.clickMobileNumber();
                    loginPage.handlePhonePickerPopup();
                    loginPage.enterMobileNumber("9183201731"); // Same as LoginTest registered user
                    loginPage.clickContinue();

                    loginPage.verifyOtpScreenText();
                    loginPage.enterOtpUsingADB("123456");

                    Thread.sleep(3000);

                    // Existing user should skip registration
                    if (regPage.isGetStartedScreenDisplayed()) {
                        System.out.println("Registration screen appeared. Completing registration.");
                        regPage.enterName("Rafiq");
                        String dynamicEmail = "rafiq" + System.currentTimeMillis() + "@gmail.com";
                        regPage.enterEmail(dynamicEmail);
                        regPage.enterReferralCode("zLu32iR");
                        regPage.selectGender("Male");
                        regPage.selectTermsCondition();
                        regPage.clickRegister();
                    }

                    loginPage.verifyWelcomeScreen();
                    loginPage.finish();
                    loginPage.handleLocationPermission();
                }

                // Handle Finish button if visible (already logged in, just needs finish)
                if (driver.findElements(AppiumBy.accessibilityId("Finish")).size() > 0) {
                    loginPage.finish();
                    loginPage.handleLocationPermission();
                }

            } catch (Exception e) {
                System.out.println("Login flow exception: " + e.getMessage());
                e.printStackTrace();
            }

            Thread.sleep(2000);
        }

        // --- STEP 2: Book a Ride ---
        System.out.println("--- Booking a ride ---");
        HomePage homePage = new HomePage(driver);

        // Select Transport → Auto Ride
        homePage.selectTransportTab();
        homePage.selectAutoRide();

        // Enter Locations
        homePage.enterPickUpLocation("Mount Road Bilal,anna salai,chennai,tamil nadu");
        homePage.enterDropLocation("Thousand Lights,chennai,tamil nadu");

        // Confirm
        homePage.clickConfirm();

        // Select Auto from vehicle list and click Ride Now
        homePage.selectAutoFromList();
        homePage.clickRideNow();

        System.out.println("Ride request placed. Waiting before switching to Driver app...");
        Thread.sleep(5000); // Wait for ride request to reach driver

        // --- STEP 3: Switch to Driver App & Accept Ride ---
        System.out.println("--- Switching to Driver App ---");
        ((InteractsWithApps) driver).activateApp(DRIVER_APP_PACKAGE);
        Thread.sleep(8000); // Wait for driver app to open and ride request to appear

        DriverPage driverPage = new DriverPage(driver);
        driverPage.handleUpdatePopup();
        driverPage.acceptRide();

        System.out.println("--- Switching back to Customer App ---");
        ((InteractsWithApps) driver).activateApp(customerAppPackage);
        Thread.sleep(3000);

        // --- STEP 4: Verify Ride Accepted ---
        homePage.waitForRideAcceptance();

        homePage.takeScreenshot("RideFlow", "Passed");

        System.out.println("===== RIDE FLOW COMPLETED =====");
    }
}
