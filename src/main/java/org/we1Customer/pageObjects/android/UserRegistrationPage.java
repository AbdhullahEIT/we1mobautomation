package org.we1Customer.pageObjects.android;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class UserRegistrationPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public UserRegistrationPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- ELEMENTS ----------

    // The input fields do not have unique accessibility IDs, so we identify them by
    // index. Phone is pre-filled (not an EditText).
    // 0: Name, 1: Email, 2: Referral Code

    @AndroidFindBy(accessibility = "Sign Up")
    private WebElement registerButton;

    @AndroidFindBy(accessibility = "Login")
    private WebElement loginLink;

    @AndroidFindBy(accessibility = "Male")
    private WebElement maleOption;

    @AndroidFindBy(accessibility = "Female")
    private WebElement femaleOption;

    // Terms checkbox - using xpath to find the clickable checkbox area
    @AndroidFindBy(xpath = "//android.widget.CheckBox | //android.view.View[@checkable='true'] | //android.view.View[contains(@content-desc,'Terms')]")
    private WebElement termsCheckBox;

    // Driver app: CheckBox with content-desc="Get started with" (confirmed via
    // Appium Inspector)
    // Customer app: ImageView with content-desc="Get started with"
    @AndroidFindBy(xpath = "//*[contains(@content-desc, 'Get started with')]")
    private WebElement getStartedTitle;

    @AndroidFindBy(accessibility = "Skip")
    private WebElement skipButton;

    @AndroidFindBy(accessibility = "Get Started")
    private WebElement getStartedButton;

    // ---------- ACTIONS ----------

    public void handleWelcomeScreen() {
        if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
            skipButton.click();
        } else if (driver.findElements(AppiumBy.accessibilityId("Get Started")).size() > 0) {
            getStartedButton.click();
        }
    }

    public void verifyGetStartedScreen() {
        String text = getStartedTitle.getAttribute("content-desc");
        if (!text.contains("Get started with")) {
            throw new RuntimeException("Get Started screen not displayed. Found: " + text);
        }
    }

    public boolean isGetStartedScreenDisplayed() {
        try {
            // Check if element is displayed without waiting too long
            return getStartedTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void enterName(String name) {
        // Index 0 is Name
        WebElement field = driver.findElements(AppiumBy.className("android.widget.EditText")).get(0);
        field.click();
        field.clear();
        field.sendKeys(name);
        driver.hideKeyboard();
    }

    public void enterPhoneNumber(String phone) {
        // Index 1 is Phone
        WebElement field = driver.findElements(AppiumBy.className("android.widget.EditText")).get(1);
        field.click();
        field.clear();
        field.sendKeys(phone);
        driver.hideKeyboard();
    }

    public void enterEmail(String email) {
        // Index 1 is Email (Phone is pre-filled, not an EditText)
        WebElement field = driver.findElements(AppiumBy.className("android.widget.EditText")).get(1);
        field.click();
        field.clear();
        field.sendKeys(email);
        driver.hideKeyboard();
    }

    public void enterReferralCode(String referralCode) {
        // Index 2 is Referral Code (Phone is pre-filled, not an EditText)
        WebElement field = driver.findElements(AppiumBy.className("android.widget.EditText")).get(2);
        field.click();
        field.clear();
        field.sendKeys(referralCode);
        driver.hideKeyboard();
    }

    public void selectGender(String gender) {
        // scrollToText(gender); // Removing scroll as it may cause stability issues and
        // element is visible
        if (gender.equalsIgnoreCase("male")) {
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(maleOption)).click();
        } else {
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(femaleOption)).click();
        }
    }

    public void clickRegister() {
        registerButton.click();
    }

    public void selectTermsCondition() {
        System.out.println("DEBUG: Selecting Terms & Conditions checkbox...");

        // Confirmed from Appium Inspector: element is android.widget.CheckBox
        // checkable=true, checked=false, xpath=//android.widget.CheckBox

        // PRIMARY: Wait for CheckBox and click it directly
        try {
            WebElement checkbox = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.className("android.widget.CheckBox")));
            checkbox.click();
            System.out.println("DEBUG: Terms checkbox clicked via android.widget.CheckBox. SUCCESS.");
            return;
        } catch (Exception e) {
            System.out.println("DEBUG: Primary strategy failed: " + e.getMessage());
        }

        // FALLBACK 1: UiAutomator selector (confirmed from Inspector)
        try {
            WebElement checkbox = driver.findElement(
                    AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.CheckBox\")"));
            checkbox.click();
            System.out.println("DEBUG: Terms checkbox clicked via UiAutomator. SUCCESS.");
            return;
        } catch (Exception e) {
            System.out.println("DEBUG: Fallback 1 (UiAutomator) failed: " + e.getMessage());
        }

        // FALLBACK 2: XPath confirmed from Inspector
        try {
            WebElement checkbox = driver.findElement(AppiumBy.xpath("//android.widget.CheckBox"));
            checkbox.click();
            System.out.println("DEBUG: Terms checkbox clicked via XPath. SUCCESS.");
            return;
        } catch (Exception e) {
            System.out.println("DEBUG: Fallback 2 (XPath) failed: " + e.getMessage());
        }

        // FALLBACK 3: ADB tap — x=35 (left edge), Y calculated from screen
        // Device screen: 1080x2280, status bar=83px, checkbox near bottom of form
        try {
            String udid = (String) driver.getCapabilities().getCapability("udid");
            if (udid == null || udid.isEmpty())
                udid = "emulator-5554";
            int tapX = 35;
            int tapY = 1900;
            System.out.println("DEBUG: Fallback 3 - ADB tap at (" + tapX + ", " + tapY + ").");
            Runtime.getRuntime().exec("adb -s " + udid + " shell input tap " + tapX + " " + tapY);
            Thread.sleep(1000);
            System.out.println("DEBUG: Fallback 3 ADB tap executed.");
        } catch (Exception e) {
            System.out.println("DEBUG: Fallback 3 ADB tap failed: " + e.getMessage());
        }
    }

    public void clickLoginLink() {
        loginLink.click();
    }
}
