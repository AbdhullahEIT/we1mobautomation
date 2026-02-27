package org.we1Customer.pageObjects.android;

import java.util.List;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

/**
 * Page Object for Driver Registration Form.
 *
 * Driver registration flow field mapping (by EditText index):
 * Index 0 → Full Name
 * Index 1 → Email
 * Phone number is pre-filled and not an EditText.
 *
 * Additional elements:
 * - Gender: Male / Female (accessibility ID)
 * - Terms & Conditions: CheckBox
 * - Sign Up button
 * - Login link
 */
public class DriverRegistrationPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public DriverRegistrationPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- ELEMENTS ----------

    @AndroidFindBy(accessibility = "Sign Up")
    private WebElement registerButton;

    @AndroidFindBy(accessibility = "Login")
    private WebElement loginLink;

    @AndroidFindBy(accessibility = "Male")
    private WebElement maleOption;

    @AndroidFindBy(accessibility = "Female")
    private WebElement femaleOption;

    // Terms checkbox — stable locator
    @AndroidFindBy(accessibility = "Get started with")
    private WebElement termsCheckBox;

    // Driver app: CheckBox with content-desc="Get started with"
    @AndroidFindBy(xpath = "//*[contains(@content-desc, 'Get started with')]")
    private WebElement getStartedTitle;

    @AndroidFindBy(accessibility = "Skip")
    private WebElement skipButton;

    @AndroidFindBy(accessibility = "Get Started")
    private WebElement getStartedButton;

    // ---------- ACTIONS ----------

    /**
     * Handle the Welcome/Intro screen — click Skip or Get Started if visible.
     */
    public void handleWelcomeScreen() {
        if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
            skipButton.click();
        } else if (driver.findElements(AppiumBy.accessibilityId("Get Started")).size() > 0) {
            getStartedButton.click();
        }
    }

    /**
     * Verify that the "Get started with" registration screen is displayed.
     */
    public void verifyGetStartedScreen() {
        String text = getStartedTitle.getAttribute("content-desc");
        if (!text.contains("Get started with")) {
            throw new RuntimeException("Get Started screen not displayed. Found: " + text);
        }
    }

    /**
     * Check whether the "Get started with" screen is currently displayed.
     */
    public boolean isGetStartedScreenDisplayed() {
        try {
            return getStartedTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- FIELD INPUT METHODS ----------
    // Same pattern as UserRegistrationPage (proven to work in LoginTest)

    public void enterName(String name) {
        System.out.println("DEBUG: Entering name: " + name);
        try {
            WebElement field = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                    AppiumBy.androidUIAutomator(
                            "new UiSelector().className(\"android.widget.EditText\").instance(0)")));
            field.click();
            field.clear();
            field.sendKeys(name);
            System.out.println("SUCCESS: Name entered.");
            try {
                driver.hideKeyboard();
            } catch (Exception ignore) {
            }
        } catch (Exception e) {
            System.out.println("ERROR: Name entry failed: " + e.getMessage());
        }
    }

    public void enterPhoneNumber(String phone) {
        System.out.println("DEBUG: Entering phone via ADB: " + phone);
        try {
            WebElement field = driver.findElements(AppiumBy.className("android.widget.EditText")).get(1);
            field.click();
            Thread.sleep(300);
            String udid = (String) driver.getCapabilities().getCapability("udid");
            if (udid == null)
                udid = "emulator-5554";
            Runtime.getRuntime().exec("adb -s " + udid + " shell input text " + phone);
            driver.hideKeyboard();
        } catch (Exception e) {
            System.out.println("ERROR: Phone entry failed.");
        }
    }

    public void enterEmail(String email) {
        System.out.println("DEBUG: Entering email: " + email);
        try {
            // Thread.sleep(1000); // Give the form time to fully load

            WebElement field = null;
            // try {
            // // Primary: Try to find by hint text "Email Address"
            // field =
            // wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
            // AppiumBy.androidUIAutomator(
            // "new
            // UiSelector().className(\"android.widget.EditText\").textContains(\"Email\")")));
            // System.out.println("DEBUG: primary EditText fields for fallback.");

            // } catch (Exception e1) {
            try {
                // Fallback to instance(1), since phone is prefilled and Name is instance(0)
                field = wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator(
                                "new UiSelector().className(\"android.widget.EditText\").instance(1)")));
                System.out.println("DEBUG: secondary EditText fields for fallback.");

            } catch (Exception e2) {
                // Final fallback to the last visible EditText
                List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
                System.out.println("DEBUG: Found " + fields.size() + " EditText fields for fallback.");
                field = fields.get(fields.size() - 1);
            }
            // }

            field.click();
            Thread.sleep(500); // Wait for cursor focus
            field.clear();
            field.sendKeys(email);
            System.out.println("SUCCESS: Email entered: " + email);

            try {
                driver.hideKeyboard();
            } catch (Exception ignore) {
            }
        } catch (Exception e) {
            System.out.println("ERROR: Email entry failed: " + e.getMessage());
        }
    }

    public void enterReferralCode(String referralCode) {
        System.out.println("DEBUG: Entering referral code: " + referralCode);
        WebElement field = null;
        try {
            field = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").textContains(\"Referral\")"));
        } catch (Exception e) {
            try {
                field = driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiSelector().className(\"android.widget.EditText\").descriptionContains(\"Referral\")"));
            } catch (Exception e2) {
                List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
                if (fields.size() >= 3) {
                    field = fields.get(fields.size() - 1);
                }
            }
        }

        if (field != null) {
            field.click();
            field.clear();
            field.sendKeys(referralCode);
            System.out.println("SUCCESS: Referral code entered.");
        }
    }

    /**
     * Select the driver's gender — Male or Female.
     */
    public void selectGender(String gender) {
        System.out.println("DEBUG: Selecting gender: " + gender);
        try {
            if (gender.equalsIgnoreCase("male")) {
                // Primary: Accessibility ID
                try {
                    wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(maleOption))
                            .click();
                } catch (Exception e1) {
                    // Fallback 1: XPath
                    driver.findElement(AppiumBy.xpath("//*[@content-desc='Male' or @text='Male']")).click();
                }
            } else {
                try {
                    wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(femaleOption))
                            .click();
                } catch (Exception e1) {
                    // Fallback 1: XPath
                    driver.findElement(AppiumBy.xpath("//*[@content-desc='Female' or @text='Female']")).click();
                }
            }
            System.out.println("SUCCESS: Gender selected.");
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("ERROR: Could not select gender: " + e.getMessage());
        }
    }

    /**
     * Select the Terms & Conditions checkbox.
     * Uses UIAutomator to scroll T&C into view and click the checkbox directly.
     */

    public void selectTermsCondition() {
        System.out.println("DEBUG: Selecting Terms & Conditions checkbox...");

        // Strategy A: Appium Native API (Safest & most reliable)
        try {
            System.out.println("DEBUG: Executing driver.hideKeyboard().");
            driver.hideKeyboard();
            Thread.sleep(500);
        } catch (Exception ignored) {
            System.out.println("DEBUG: hideKeyboard() skipped or failed.");
        }

        // Strategy B: Click static screen element to drop focus
        try {
            System.out.println("DEBUG: Clicking title to remove focus.");
            driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Get started with\")"))
                    .click();
            Thread.sleep(500);
        } catch (Exception ignored) {
        }

        // Strategy C: ADB 'Enter' key fallback. (66 is Enter. Esc is 111. Enter usually
        // works as 'Done' or 'Next' without closing app)
        // try {
        // String udid = (String) driver.getCapabilities().getCapability("udid");
        // if (udid == null || udid.isEmpty())
        // udid = "emulator-5554";
        // Runtime.getRuntime().exec("adb -s " + udid + " shell input keyevent 66");
        // Thread.sleep(1000);
        // } catch (Exception ignored) {
        // }

        // // Scroll down
        // try {
        // scrollToText("Terms");
        // } catch (Exception ignored) {
        // }

        // Confirmed from Appium Inspector: element is android.widget.CheckBox
        // checkable=true, checked=false, xpath=//android.widget.CheckBox

        // Confirmed from Appium Inspector: element is android.widget.CheckBox
        // checkable=true, checked=false, xpath=//android.widget.CheckBox

        // PRIMARY: Wait for CheckBox and click it directly
        // try {
        // WebElement checkbox = wait.until(
        // org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
        // AppiumBy.className("android.widget.CheckBox")));
        // checkbox.click();
        // System.out.println("DEBUG: Terms checkbox clicked via
        // android.widget.CheckBox. SUCCESS.");
        // return;
        // } catch (Exception e) {
        // System.out.println("DEBUG: Primary strategy failed: " + e.getMessage());
        // }

        // // FALLBACK 1: UiAutomator selector (confirmed from Inspector)
        // try {
        // WebElement checkbox = driver.findElement(
        // AppiumBy.androidUIAutomator("new
        // UiSelector().className(\"android.widget.CheckBox\")"));
        // checkbox.click();
        // System.out.println("DEBUG: Terms checkbox clicked via UiAutomator.
        // SUCCESS.");
        // return;
        // } catch (Exception e) {
        // System.out.println("DEBUG: Fallback 1 (UiAutomator) failed: " +
        // e.getMessage());
        // }

        // // FALLBACK 2: XPath confirmed from Inspector
        // try {
        // WebElement checkbox =
        // driver.findElement(AppiumBy.xpath("//android.widget.CheckBox"));
        // checkbox.click();
        // System.out.println("DEBUG: Terms checkbox clicked via XPath. SUCCESS.");
        // return;
        // } catch (Exception e) {
        // System.out.println("DEBUG: Fallback 2 (XPath) failed: " + e.getMessage());
        // }

        // FALLBACK 3: ADB tap — x=35 (left edge), y=1900
        try {
            String udid = (String) driver.getCapabilities().getCapability("udid");
            if (udid == null || udid.isEmpty())
                udid = "emulator-5554";
            int tapX = 120;
            int tapY = 1290;
            System.out.println("DEBUG: Fallback 3 - ADB tap at (" + tapX + ", " + tapY + ").");
            Runtime.getRuntime().exec("adb -s " + udid + " shell input tap " + tapX + " " + tapY);
            Thread.sleep(1000);
            System.out.println("DEBUG: Fallback 3 ADB tap executed.");
        } catch (Exception e) {
            System.out.println("DEBUG: Fallback 3 ADB tap failed: " + e.getMessage());
        }
    }

    public void clickRegister() {
        // System.out.println("DEBUG: Attempting to click Sign Up button.");
        // try {
        // driver.hideKeyboard();
        // Thread.sleep(500);
        // } catch (Exception e) {
        // }

        // try {
        // String source = driver.getPageSource();
        // java.io.File dump = new java.io.File(
        // System.getProperty("user.dir") + "/reports/screenshots/AfterTC_UI.xml");
        // java.nio.file.Files.write(dump.toPath(), source.getBytes());
        // System.out.println("DEBUG: Dumped UI source to " + dump.getAbsolutePath());
        // } catch (Exception e) {
        // System.out.println("DEBUG: Failed to dump UI source: " + e.getMessage());
        // }

        try {
            System.out.println("DEBUG: Waiting for the Sign Up button to be clickable.");
            wait.until(ExpectedConditions.elementToBeClickable(registerButton)).click();
            System.out.println("SUCCESS: Sign Up button clicked via WebElement.");
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to click Sign Up button directly.");
            throw new RuntimeException("Cannot find Sign Up button", e);
        }
    }

    /**
     * Click the Login link to navigate to the login screen.
     */
    public void clickLoginLink() {
        loginLink.click();
    }
}
