package org.we1Customer.AutomationFrameWork;

import java.io.FileInputStream;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public class BaseTest {

    protected AndroidDriver driver;
    protected WebDriverWait wait;
    protected Properties prop;

    // Static: shared across test classes in the same suite run
    private static AndroidDriver sharedDriver = null;

    /**
     * Override in subclass to use a different app (e.g. "driverAppLocation").
     * Default returns "appLocation" (Customer app).
     */
    protected String getAppLocationKey() {
        return "appLocation";
    }

    /**
     * Override in subclass to preserve app data between sessions.
     * Default is false (fresh app state).
     */
    protected boolean isNoReset() {
        return false;
    }

    /**
     * Override in subclass to keep the driver session alive after the test.
     * Default is true (driver.quit() is called in @AfterClass).
     * Set to false when the app must stay open for the next test (e.g. Driver stays
     * logged in for RideFlowTest to accept rides).
     */
    protected boolean shouldQuitDriver() {
        return true;
    }

    /**
     * Override to return true if this test should reuse the previous test's session
     * instead of creating a new one (e.g. RideFlowTest reuses
     * DriverRegistrationTest session).
     */
    protected boolean reuseExistingSession() {
        return false;
    }

    @BeforeClass(alwaysRun = true)
    public void configureAppium() throws Exception {

        prop = new Properties();
        String propPath = System.getProperty("user.dir") + "/src/test/resources/global.properties";
        FileInputStream fis = new FileInputStream(propPath);
        prop.load(fis);

        // If this test wants to reuse an existing session and one is available, use it
        if (reuseExistingSession() && sharedDriver != null) {
            try {
                // Verify the session is still alive
                sharedDriver.getPageSource();
                driver = sharedDriver;
                wait = new WebDriverWait(driver, Duration.ofSeconds(15));
                System.out.println("Reusing existing Appium session.");
                return;
            } catch (Exception e) {
                System.out.println("Shared session expired. Creating new session.");
                sharedDriver = null;
            }
        }

        UiAutomator2Options options = new UiAutomator2Options();

        options.setPlatformName(prop.getProperty("platformName"));
        options.setAutomationName(prop.getProperty("automationName"));
        options.setDeviceName(prop.getProperty("deviceName"));
        options.setUdid(prop.getProperty("udid"));
        options.setDisableWindowAnimation(true);
        options.setIgnoreHiddenApiPolicyError(true);
        options.setUiautomator2ServerInstallTimeout(Duration.ofSeconds(60));
        options.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(60));
        options.setAdbExecTimeout(Duration.ofSeconds(60));

        options.setAutoGrantPermissions(true);
        options.setNoReset(isNoReset());
        options.setFullReset(false);

        // Use the app location key to select Customer or Driver APK
        String appPath = System.getProperty("user.dir") + prop.getProperty(getAppLocationKey());
        options.setApp(appPath);

        options.setAppWaitActivity("*");
        options.setNewCommandTimeout(Duration.ofSeconds(300));

        driver = new AndroidDriver(
                new URL(prop.getProperty("serverUrl")),
                options);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            if (shouldQuitDriver()) {
                driver.quit();
                sharedDriver = null;
                System.out.println("Driver session closed successfully.");
            } else {
                // Save the session for the next test to reuse
                sharedDriver = driver;
                System.out.println("Driver session kept alive (shouldQuitDriver=false).");
            }
        }
    }
}
