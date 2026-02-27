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

/**
 * Page Object for Driver Registration - Service & Vehicle Selection and Vehicle
 * Details.
 * 
 * Flow:
 * 1. Select Service & Vehicle page: Select Auto → Check Auto Ride → Next
 * 2. Vehicle Details page: Upload image, vehicle type, manufacturer, model,
 * year, plate, seats, color → Save
 */
public class DriverVehiclePage extends AndroidActions {

    // driver is inherited from AndroidActions

    public DriverVehiclePage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ==================== SELECT SERVICE & VEHICLE PAGE ====================

    /**
     * Select "Auto" on the Select Service & Vehicle page.
     */
    public void selectAutoService() {
        System.out.println("DEBUG: Selecting Auto service...");
        try {
            WebElement autoOption = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Auto")));
            autoOption.click();
            System.out.println("Selected 'Auto' service.");
        } catch (Exception e) {
            System.out.println("DEBUG: 'Auto' accessibilityId not found, trying xpath...");
            try {
                WebElement autoOption = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Auto') or contains(@text, 'Auto')]")));
                autoOption.click();
                System.out.println("Selected 'Auto' service via xpath.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Could not find Auto service option.");
                ex.printStackTrace();
            }
        }
    }

    /**
     * Check the "Auto Ride" checkbox.
     */
    public void selectAutoRideCheckbox() {
        System.out.println("DEBUG: Selecting Auto Ride checkbox...");
        try {
            WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Auto Ride")));
            checkbox.click();
            System.out.println("Selected 'Auto Ride' checkbox.");
        } catch (Exception e) {
            System.out.println("DEBUG: 'Auto Ride' accessibilityId not found, trying xpath...");
            try {
                WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Auto Ride') or contains(@text, 'Auto Ride')]")));
                checkbox.click();
                System.out.println("Selected 'Auto Ride' checkbox via xpath.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Click the Next button to proceed to Vehicle Details.
     */
    public void clickNext() {
        System.out.println("DEBUG: Clicking Next button...");
        wait.until(ExpectedConditions.elementToBeClickable(
                AppiumBy.accessibilityId("Next"))).click();
        System.out.println("Clicked Next button.");
    }

    // ==================== VEHICLE DETAILS PAGE ====================

    /**
     * Upload vehicle image by pushing it to the emulator and selecting it.
     * Uses ADB to push the image file, then clicks the upload area and selects the
     * image.
     */
    public void uploadVehicleImage(String localImagePath) {
        System.out.println("DEBUG: Uploading vehicle image from: " + localImagePath);
        try {
            // Step 1: Push image to emulator's Downloads folder via ADB
            String udid = (String) driver.getCapabilities().getCapability("udid");
            if (udid == null || udid.isEmpty()) {
                udid = "emulator-5554";
            }

            String pushCommand = "adb -s " + udid + " push \"" + localImagePath
                    + "\" /sdcard/Download/vehicle_image.jpg";
            System.out.println("DEBUG: Executing: " + pushCommand);
            Process pushProcess = Runtime.getRuntime().exec(new String[] { "cmd", "/c", pushCommand });
            pushProcess.waitFor();
            Thread.sleep(2000);

            // Step 2: Refresh media store so the image appears in gallery
            String scanCommand = "adb -s " + udid
                    + " shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download/vehicle_image.jpg";
            Runtime.getRuntime().exec(new String[] { "cmd", "/c", scanCommand });
            Thread.sleep(2000);

            // Step 3: Click the upload/camera area to open image picker
            // Try multiple strategies to find the upload button/area
            WebElement uploadArea = null;

            try {
                uploadArea = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Upload")));
            } catch (Exception e) {
                // Try other locators
            }

            if (uploadArea == null) {
                try {
                    uploadArea = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath(
                                    "//*[contains(@content-desc, 'Upload') or contains(@content-desc, 'upload') or contains(@content-desc, 'Camera') or contains(@content-desc, 'image')]")));
                } catch (Exception e) {
                    // Try finding any clickable image/button at the top (likely the photo upload
                    // area)
                }
            }

            if (uploadArea == null) {
                try {
                    // Look for image placeholder or add photo icon
                    uploadArea = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.widget.ImageView[1]")));
                } catch (Exception e) {
                    System.out.println("DEBUG: Could not find upload area. Trying tap at coordinates...");
                    // Tap at a common upload area position (center-top of screen)
                    tapAtCoordinates(540, 400);
                    Thread.sleep(2000);
                }
            }

            if (uploadArea != null) {
                uploadArea.click();
                Thread.sleep(2000);
            }

            // Step 4: Handle image picker - select the pushed image
            // Try to find "Gallery" or "Files" option if a chooser appears
            try {
                List<WebElement> galleryOptions = driver.findElements(
                        AppiumBy.xpath(
                                "//*[contains(@text, 'Gallery') or contains(@text, 'Files') or contains(@text, 'Photos')]"));
                if (galleryOptions.size() > 0) {
                    galleryOptions.get(0).click();
                    Thread.sleep(2000);
                }
            } catch (Exception e) {
                // Chooser may not appear
            }

            // Try to select the image from the gallery/file picker
            try {
                Thread.sleep(2000);
                // Look for the image file or any selectable image
                List<WebElement> images = driver.findElements(
                        AppiumBy.xpath("//android.widget.ImageView"));
                if (images.size() > 0) {
                    // Click the first/most recent image
                    images.get(images.size() - 1).click();
                    System.out.println("Selected vehicle image from gallery.");
                    Thread.sleep(2000);
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Could not select image from picker.");
                e.printStackTrace();
            }

            System.out.println("Vehicle image upload completed.");

        } catch (Exception e) {
            System.out.println("DEBUG: Error uploading vehicle image: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Select vehicle type (e.g., "Auto").
     */
    public void selectVehicleType(String type) {
        System.out.println("DEBUG: Selecting vehicle type: " + type);
        try {
            WebElement typeOption = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId(type)));
            typeOption.click();
            System.out.println("Selected vehicle type: " + type);
        } catch (Exception e) {
            try {
                WebElement typeOption = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, '" + type + "') or contains(@text, '" + type + "')]")));
                typeOption.click();
            } catch (Exception ex) {
                System.out.println("DEBUG: Could not select vehicle type: " + type);
                ex.printStackTrace();
            }
        }
    }

    /**
     * Enter manufacturer name into the appropriate field.
     */
    public void enterManufacturer(String manufacturer) {
        System.out.println("DEBUG: Entering manufacturer: " + manufacturer);
        enterFieldByIndex(0, manufacturer);
    }

    /**
     * Enter model name into the appropriate field.
     */
    public void enterModel(String model) {
        System.out.println("DEBUG: Entering model: " + model);
        enterFieldByIndex(1, model);
    }

    /**
     * Select the manufacturing year.
     */
    public void selectYear(String year) {
        System.out.println("DEBUG: Selecting year: " + year);
        try {
            // Year might be a dropdown or a clickable field
            WebElement yearField = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId(year)));
            yearField.click();
            System.out.println("Selected year: " + year);
        } catch (Exception e) {
            try {
                // Try finding a year dropdown/picker
                WebElement yearDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Year') or contains(@content-desc, 'year')]")));
                yearDropdown.click();
                Thread.sleep(1000);
                // Select the year value
                WebElement yearValue = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, '" + year + "') or contains(@text, '" + year + "')]")));
                yearValue.click();
                System.out.println("Selected year from dropdown: " + year);
            } catch (Exception ex) {
                // Try entering in an EditText field
                enterFieldByIndex(2, year);
            }
        }
    }

    /**
     * Enter vehicle plate number.
     */
    public void enterPlateNumber(String plateNo) {
        System.out.println("DEBUG: Entering plate number: " + plateNo);
        enterFieldByIndex(3, plateNo);
    }

    /**
     * Select number of seats.
     */
    public void selectSeats(String seats) {
        System.out.println("DEBUG: Selecting number of seats: " + seats);
        try {
            WebElement seatsOption = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId(seats)));
            seatsOption.click();
            System.out.println("Selected seats: " + seats);
        } catch (Exception e) {
            try {
                // Try dropdown approach
                WebElement seatsDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Seat') or contains(@content-desc, 'seat')]")));
                seatsDropdown.click();
                Thread.sleep(1000);
                WebElement seatsValue = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, '" + seats + "') or contains(@text, '" + seats + "')]")));
                seatsValue.click();
            } catch (Exception ex) {
                // Try entering in field
                enterFieldByIndex(4, seats);
            }
        }
    }

    /**
     * Select vehicle color.
     */
    public void selectColor(String color) {
        System.out.println("DEBUG: Selecting vehicle color: " + color);
        try {
            // Color might be a selectable option
            WebElement colorOption = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId(color)));
            colorOption.click();
            System.out.println("Selected color: " + color);
        } catch (Exception e) {
            try {
                WebElement colorOption = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, '" + color + "') or contains(@text, '" + color + "')]")));
                colorOption.click();
            } catch (Exception ex) {
                // Try lowercase
                try {
                    String colorCap = color.substring(0, 1).toUpperCase() + color.substring(1).toLowerCase();
                    WebElement colorOpt = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//*[contains(@content-desc, '" + colorCap + "') or contains(@text, '"
                                    + colorCap + "')]")));
                    colorOpt.click();
                } catch (Exception e3) {
                    System.out.println("DEBUG: Could not select color: " + color);
                    e3.printStackTrace();
                }
            }
        }
    }

    /**
     * Click the Save button.
     */
    public void clickSave() {
        System.out.println("DEBUG: Clicking Save button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Save"))).click();
            System.out.println("Clicked Save button.");
        } catch (Exception e) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Save') or contains(@text, 'Save')]"))).click();
                System.out.println("Clicked Save button via xpath.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ==================== ADD DOCUMENTS PAGE ====================

    /**
     * Upload a document (RC or Driving License) by clicking the document section,
     * pushing the image via ADB, and selecting it.
     * 
     * @param documentName  The accessibility ID or text of the document (e.g.,
     *                      "RC", "Driving License")
     * @param localFilePath The local path to the document image
     * @param destFileName  The destination file name on the emulator
     */
    public void uploadDocument(String documentName, String localFilePath, String destFileName) {
        System.out.println("DEBUG: Uploading document '" + documentName + "' from: " + localFilePath);
        try {
            // Step 1: Push document to emulator
            String udid = (String) driver.getCapabilities().getCapability("udid");
            if (udid == null || udid.isEmpty()) {
                udid = "emulator-5554";
            }

            String pushCommand = "adb -s " + udid + " push \"" + localFilePath + "\" /sdcard/Download/" + destFileName;
            System.out.println("DEBUG: Executing: " + pushCommand);
            Process pushProcess = Runtime.getRuntime().exec(new String[] { "cmd", "/c", pushCommand });
            pushProcess.waitFor();
            Thread.sleep(1000);

            // Refresh media store
            String scanCommand = "adb -s " + udid
                    + " shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download/"
                    + destFileName;
            Runtime.getRuntime().exec(new String[] { "cmd", "/c", scanCommand });
            Thread.sleep(1000);

            // Step 2: Click on the document upload area
            try {
                WebElement docSection = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId(documentName)));
                docSection.click();
                System.out.println("Clicked '" + documentName + "' section.");
            } catch (Exception e) {
                try {
                    WebElement docSection = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//*[contains(@content-desc, '" + documentName + "') or contains(@text, '"
                                    + documentName + "')]")));
                    docSection.click();
                } catch (Exception ex) {
                    System.out.println("DEBUG: Could not find document section: " + documentName);
                }
            }

            Thread.sleep(2000);

            // Step 3: Look for Upload button within the document section
            try {
                List<WebElement> uploadBtns = driver.findElements(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, 'Upload') or contains(@content-desc, 'upload') or contains(@text, 'Upload')]"));
                if (uploadBtns.size() > 0) {
                    uploadBtns.get(uploadBtns.size() - 1).click(); // Click the most recent/visible upload button
                    System.out.println("Clicked Upload button for " + documentName);
                    Thread.sleep(2000);
                }
            } catch (Exception e) {
                // Upload area might already be open
            }

            // Step 4: Handle file picker - select the pushed image
            try {
                // Check if "Gallery" or "Files" chooser appears
                List<WebElement> galleryOptions = driver.findElements(
                        AppiumBy.xpath(
                                "//*[contains(@text, 'Gallery') or contains(@text, 'Files') or contains(@text, 'Photos')]"));
                if (galleryOptions.size() > 0) {
                    galleryOptions.get(0).click();
                    Thread.sleep(2000);
                }
            } catch (Exception e) {
                // Chooser may not appear
            }

            // Select the image from gallery
            try {
                Thread.sleep(2000);
                List<WebElement> images = driver.findElements(AppiumBy.xpath("//android.widget.ImageView"));
                if (images.size() > 0) {
                    images.get(images.size() - 1).click();
                    System.out.println("Selected document image for " + documentName);
                    Thread.sleep(2000);
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Could not select document image.");
            }

            System.out.println("Document '" + documentName + "' upload completed.");

        } catch (Exception e) {
            System.out.println("DEBUG: Error uploading document: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Set the expiry date for a document.
     * Tries accessibility ID first, then date picker interaction.
     * 
     * @param month e.g., "March"
     * @param day   e.g., "31"
     * @param year  e.g., "2026"
     */
    public void setExpiryDate(String month, String day, String year) {
        System.out.println("DEBUG: Setting expiry date: " + month + " " + day + " " + year);
        try {
            // Try clicking on expiry date field first
            try {
                WebElement expiryField = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, 'Expiry') or contains(@content-desc, 'expiry') or contains(@content-desc, 'Expiration') or contains(@text, 'Expiry')]")));
                expiryField.click();
                Thread.sleep(1000);
            } catch (Exception e) {
                // Try EditText fields if no specific expiry element found
                List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
                if (editTexts.size() > 0) {
                    editTexts.get(editTexts.size() - 1).click(); // Last EditText is likely the date field
                    Thread.sleep(1000);
                }
            }

            // Try to find and interact with a date picker
            // Strategy 1: Look for month/day/year as accessible text
            try {
                // If it's a Flutter date picker, try selecting the date directly
                String dateStr = month + " " + day + ", " + year;
                List<WebElement> dateOptions = driver.findElements(
                        AppiumBy.xpath("//*[contains(@content-desc, '" + dateStr + "') or contains(@text, '" + dateStr
                                + "')]"));
                if (dateOptions.size() > 0) {
                    dateOptions.get(0).click();
                    System.out.println("Selected date: " + dateStr);
                    Thread.sleep(1000);

                    // Click OK/Done if visible
                    clickDateConfirmButton();
                    return;
                }
            } catch (Exception e) {
                // Date not found as single element
            }

            // Strategy 2: Enter date in EditText directly
            try {
                // Format: MM/DD/YYYY or similar
                String monthNum = getMonthNumber(month);
                String dateFormatted = monthNum + "/" + day + "/" + year;

                List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
                for (WebElement et : editTexts) {
                    String desc = et.getAttribute("content-desc");
                    if (desc != null && (desc.toLowerCase().contains("expir") || desc.toLowerCase().contains("date"))) {
                        et.click();
                        et.clear();
                        et.sendKeys(dateFormatted);
                        driver.hideKeyboard();
                        System.out.println("Entered expiry date: " + dateFormatted);
                        return;
                    }
                }

                // If no labelled field found, try last available EditText
                if (editTexts.size() > 0) {
                    WebElement dateField = editTexts.get(editTexts.size() - 1);
                    dateField.click();
                    dateField.clear();
                    dateField.sendKeys(dateFormatted);
                    driver.hideKeyboard();
                    System.out.println("Entered expiry date in last field: " + dateFormatted);
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Could not enter date. Trying day selection...");
            }

            // Strategy 3: Navigate date picker (month/year header, then click day)
            try {
                // Click the specific day number
                WebElement dayElement = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[@content-desc='" + day + "' or @text='" + day + "']")));
                dayElement.click();
                System.out.println("Selected day: " + day);

                clickDateConfirmButton();
            } catch (Exception e) {
                System.out.println("DEBUG: Could not interact with date picker.");
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Error setting expiry date: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Click OK/Done/Confirm button on date picker.
     */
    private void clickDateConfirmButton() {
        try {
            Thread.sleep(500);
            // Try OK, Done, Confirm, or similar
            List<WebElement> confirmBtns = driver.findElements(
                    AppiumBy.xpath(
                            "//*[@content-desc='OK' or @text='OK' or @content-desc='Done' or @text='Done' or @content-desc='Confirm' or @text='Confirm']"));
            if (confirmBtns.size() > 0) {
                confirmBtns.get(confirmBtns.size() - 1).click();
                System.out.println("Clicked date confirm button.");
            }
        } catch (Exception e) {
            // Ignore - some pickers auto-close
        }
    }

    /**
     * Convert month name to number string.
     */
    private String getMonthNumber(String month) {
        switch (month.toLowerCase()) {
            case "january":
                return "01";
            case "february":
                return "02";
            case "march":
                return "03";
            case "april":
                return "04";
            case "may":
                return "05";
            case "june":
                return "06";
            case "july":
                return "07";
            case "august":
                return "08";
            case "september":
                return "09";
            case "october":
                return "10";
            case "november":
                return "11";
            case "december":
                return "12";
            default:
                return "01";
        }
    }

    /**
     * Upload RC document and set its expiry date.
     */
    public void uploadRC(String rcFilePath, String expiryMonth, String expiryDay, String expiryYear) {
        System.out.println("--- Uploading RC Document ---");
        uploadDocument("RC", rcFilePath, "rc_document.png");
        setExpiryDate(expiryMonth, expiryDay, expiryYear);
    }

    /**
     * Upload Driving License document and set its expiry date.
     */
    public void uploadDrivingLicense(String dlFilePath, String expiryMonth, String expiryDay, String expiryYear) {
        System.out.println("--- Uploading Driving License ---");
        uploadDocument("Driving License", dlFilePath, "driving_license.jpg");
        setExpiryDate(expiryMonth, expiryDay, expiryYear);
    }

    /**
     * Click the Submit button on the Add Documents page.
     */
    public void clickSubmit() {
        System.out.println("DEBUG: Clicking Submit button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Submit"))).click();
            System.out.println("Clicked Submit button.");
        } catch (Exception e) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Submit') or contains(@text, 'Submit')]"))).click();
                System.out.println("Clicked Submit button via xpath.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Enter text into an EditText field by its index on the page.
     */
    private void enterFieldByIndex(int index, String value) {
        try {
            List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
            System.out.println("DEBUG: Found " + editTexts.size() + " EditText fields. Entering at index " + index);
            if (editTexts.size() > index) {
                WebElement field = editTexts.get(index);
                field.click();
                field.clear();
                field.sendKeys(value);
                driver.hideKeyboard();
                System.out.println("Entered '" + value + "' at field index " + index);
            } else {
                System.out.println(
                        "DEBUG: Not enough EditText fields. Expected index " + index + ", found " + editTexts.size());
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Error entering field at index " + index + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
