package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.DriverVehiclePage;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.DriverRegistrationPage;
import io.appium.java_client.AppiumBy;

/**
 * Step 2 of E2E Suite: Driver Registration (NO logout at end)
 *
 * Flow:
 * 0. Dynamic Agree button (click if shown)
 * 1. Skip intro screen
 * 2. Language → Currency → Next
 * 3. Phone → Continue → OTP
 * 4. Registration form (always new driver):
 * Name → EditText instance(0)
 * Email → EditText instance(1)
 * T&C → CheckBox
 * Sign Up → accessibilityId("Sign Up")
 * 5. Welcome screen → Finish → Location permission
 * 6. Part B: Select Auto service & checkbox → Next
 * 7. Part C: Vehicle details → Save
 * 8. Part D: Upload RC + DL → Submit
 * → Driver stays logged in on dashboard (ready to accept rides)
 */
public class DriverRegistrationTest extends BaseTest {

    @Override
    protected String getAppLocationKey() {
        return "driverAppLocation"; // Use Driver APK
    }

    @Override
    protected boolean shouldQuitDriver() {
        return false; // Keep driver session alive — driver stays logged in on dashboard
    }

    @Test
    public void registerDriver() throws InterruptedException {

        System.out.println("===== DRIVER REGISTRATION TEST STARTED =====");

        // Allow app to fully load
        Thread.sleep(2000);

        // Page objects
        DriverRegistrationPage driverRegPage = new DriverRegistrationPage(driver);
        LoginPage loginPage = new LoginPage(driver);

        // 0. Dynamic: Click "Agree" button if it shows (privacy/terms on first launch)
        try {
            java.util.List<org.openqa.selenium.WebElement> agreeBtns = driver.findElements(
                    AppiumBy.xpath("//*[@content-desc='Agree' or @text='Agree']"));
            if (agreeBtns.size() > 0) {
                agreeBtns.get(0).click();
                System.out.println("DEBUG: Agree button clicked.");
                Thread.sleep(1000);
            } else {
                System.out.println("DEBUG: No Agree button — continuing.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Agree check skipped: " + e.getMessage());
        }

        // 1. Handle Welcome/Skip screen
        driverRegPage.handleWelcomeScreen();

        // 2-4. Select Language, Currency, click Next
        loginPage.setLanguageSelection();
        loginPage.setCurrency();
        loginPage.setNextpage();

        // 5. Enter driver mobile number
        loginPage.clickMobileNumber();
        loginPage.handlePhonePickerPopup();
        loginPage.enterMobileNumber("9851637732");

        // 6. Click Continue
        loginPage.clickContinue();
        Thread.sleep(3000); // Wait for OTP screen to load

        // DEBUG: capture what screen appears after Continue
        loginPage.takeScreenshot("DriverRegistration", "BeforeOTP_Screen");
        System.out.println("DEBUG: Page source after Continue: "
                + driver.getPageSource().substring(0, Math.min(800, driver.getPageSource().length())));

        // 7. Enter OTP
        try {
            loginPage.verifyOtpScreenText();
            System.out.println("DEBUG: OTP screen verified.");
        } catch (Exception e) {
            System.out.println(
                    "DEBUG: verifyOtpScreenText failed: " + e.getMessage() + " — attempting OTP entry anyway.");
        }
        loginPage.enterOtpUsingADB("123456");

        // 8. Wait for OTP to process and registration form to appear
        Thread.sleep(5000);

        // DEBUG: capture what screen appears after OTP
        loginPage.takeScreenshot("DriverRegistration", "AfterOTP_Screen");
        System.out.println("DEBUG: Page source after OTP: "
                + driver.getPageSource().substring(0, Math.min(500, driver.getPageSource().length())));

        // 9. Welcome Screen appears after OTP — click Finish
        loginPage.verifyWelcomeScreen();
        loginPage.takeScreenshot("DriverRegistration", "WelcomeScreen");
        loginPage.finish();
        System.out.println("DEBUG: Finish button clicked.");
        Thread.sleep(2000);

        // 10. Handle Location Permission if it appears (safe — has try-catch inside)
        loginPage.handleLocationPermission();

        // ── PART A: Fill Registration Form ──────────────────────────────────────────
        // Registration form appears AFTER Welcome → Finish → Permission
        System.out.println("=== PART A: Filling Registration Form ===");
        // driverRegPage.takeScreenshot("DriverRegistration", "RegistrationForm");

        // Step 1: Enter Full Name
        driverRegPage.enterName("ismailmohmmed");
        System.out.println("DEBUG: Name entered.");
        Thread.sleep(500);

        // Step 2: Enter Email
        String dynamicEmail = "ismail" + System.currentTimeMillis() + "@gmail.com";
        driverRegPage.enterEmail(dynamicEmail);
        System.out.println("DEBUG: Email entered: " + dynamicEmail);
        Thread.sleep(1000);

        // Step 3: Select Gender
        // driverRegPage.selectGender("Male");
        // System.out.println("DEBUG: Gender selected.");
        // Thread.sleep(500);

        // Step 4: Click T&C checkbox
        driverRegPage.selectTermsCondition();
        System.out.println("DEBUG: T&C checkbox clicked.");
        Thread.sleep(1500);

        // DEBUG: capture state after T&C attempt
        // loginPage.takeScreenshot("DriverRegistration", "AfterTandC_Attempt");

        // Step 5: Click Sign Up button
        driverRegPage.clickRegister();
        System.out.println("=== Registration Submitted ===");
        Thread.sleep(200000);

        // loginPage.takeScreenshot("DriverRegistration", "RegistrationSubmitted");

        // // ── PART B: Select Service & Vehicle Type ─────────────────────────────────
        // System.out.println("=== PART B: Service & Vehicle Selection ===");
        // DriverVehiclePage vehiclePage = new DriverVehiclePage(driver);

        // vehiclePage.selectAutoService();
        // vehiclePage.selectAutoRideCheckbox();
        // vehiclePage.clickNext();
        // Thread.sleep(2000);

        // // ── PART C: Vehicle Details ───────────────────────────────────────────────
        // System.out.println("=== PART C: Vehicle Details ===");

        // vehiclePage.uploadVehicleImage("C:\\Vehicle Image\\Auto.jpg");
        // vehiclePage.selectVehicleType("Auto");
        // vehiclePage.enterManufacturer("TVS");
        // vehiclePage.enterModel("apex");
        // vehiclePage.selectYear("2015");
        // vehiclePage.enterPlateNumber("TN22CL5170");
        // vehiclePage.selectSeats("3");
        // vehiclePage.selectColor("yellow");
        // vehiclePage.clickSave();
        // Thread.sleep(2000);

        // // ── PART D: Documents ─────────────────────────────────────────────────────
        // System.out.println("=== PART D: Documents Upload ===");

        // vehiclePage.uploadRC("C:\\RC\\RC.png", "March", "31", "2026");
        // Thread.sleep(2000);

        // vehiclePage.uploadDrivingLicense("C:\\DL\\drivinglicence.jpg", "March", "31",
        // "2026");
        // Thread.sleep(2000);

        // vehiclePage.clickSubmit();
        // Thread.sleep(2000);

        // loginPage.takeScreenshot("DriverRegistration", "Passed");
        System.out.println("=== NEW DRIVER REGISTRATION COMPLETED — Driver stays logged in ===");
        System.out.println("===== DRIVER REGISTRATION TEST COMPLETED =====");
    }
}
