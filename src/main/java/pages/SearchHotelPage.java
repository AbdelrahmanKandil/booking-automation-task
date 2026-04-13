package pages;

import config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class SearchHotelPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(SearchHotelPage.class);

    // Locators
    private static final By POPUP_DISMISS_BUTTONS = By.xpath("//button[contains(@aria-label,'Dismiss') or contains(@aria-label,'Close') or contains(@aria-label,'close') or contains(@class,'modal-close') or contains(@class,'close')]");
    private static final By DESTINATION_SUGGESTIONS = By.xpath("//ul[@role='group']//li");
    private static final By CALENDAR_DATES = By.xpath("//*[@data-date]");
    private static final By MONTH_HEADERS = By.xpath("//h3");
    private static final By NEXT_MONTH_BUTTON = By.xpath("//button[@aria-label='Next month']");
    private static final By BODY_TAG = By.tagName("body");

    @FindBy(name = "ss")
    WebElement destinationInput;

    @FindBy(xpath = "//button[@data-testid='searchbox-dates-container']")
    WebElement dateBox;

    @FindBy(xpath = "//button[@type='submit']")
    WebElement searchButton;

    public SearchHotelPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public void openBooking() {
        String baseUrl = ConfigReader.get("base.url");
        logger.info("Opening Booking.com: {}", baseUrl);
        driver.get(baseUrl);
        
        // Wait for page to fully load
        wait.until(ExpectedConditions.presenceOfElementLocated(BODY_TAG));
        logger.debug("Page loaded, attempting to close popups");
        
        closeInitialPopups();
    }

    private void closeInitialPopups() {
        logger.debug("Attempting to close initial popups");
        try {
            // Try to find and dismiss popup buttons with a short timeout
            List<WebElement> buttons = driver.findElements(POPUP_DISMISS_BUTTONS);
            logger.debug("Found {} potential popup dismiss buttons", buttons.size());
            
            for (WebElement button : buttons) {
                try {
                    if (button.isDisplayed()) {
                        logger.debug("Dismissing popup with JavaScript click");
                        js.executeScript("arguments[0].click();", button);
                        
                        // Wait for the button to become stale (popup removed from DOM)
                        try {
                            wait.until(ExpectedConditions.stalenessOf(button));
                            logger.info("Popup dismissed successfully");
                        } catch (Exception e) {
                            logger.debug("Popup may still be present or already removed");
                        }
                        break;
                    }
                } catch (Exception e) {
                    logger.debug("Could not dismiss popup button: {}", e.getMessage());
                }
            }
            
            if (buttons.isEmpty()) {
                logger.debug("No popups found to dismiss");
            }
        } catch (Exception e) {
            logger.debug("No popups to close or error occurred: {}", e.getMessage());
        }
    }

    public HotelSearchResultsPage searchForHotel(String location, String checkInDate, String checkOutDate) {
        logger.info("Searching for hotel - Location: {}, Check-in: {}, Check-out: {}", location, checkInDate, checkOutDate);
        
        // Dismiss any popups that may have appeared after page load
        closeInitialPopups();
        
        enterDestination(location);
        openCalendar();
        selectDate(checkInDate);
        selectDate(checkOutDate);
        click(searchButton);
        logger.info("Search submitted, navigating to results page");
        return new HotelSearchResultsPage(driver);
    }

    private void enterDestination(String location) {
        logger.debug("Entering destination: {}", location);
        wait.until(ExpectedConditions.elementToBeClickable(destinationInput));
        
        // Click with fallback to JavaScript if intercepted
        try {
            destinationInput.click();
            logger.debug("Destination input clicked successfully");
        } catch (Exception e) {
            logger.warn("Standard click intercepted, using JavaScript executor");
            js.executeScript("arguments[0].click();", destinationInput);
        }
        
        destinationInput.clear();
        destinationInput.sendKeys(Keys.CONTROL + "a");
        destinationInput.sendKeys(Keys.DELETE);
        destinationInput.sendKeys(location);

        wait.until(ExpectedConditions.visibilityOfElementLocated(DESTINATION_SUGGESTIONS));

        List<WebElement> allOptions = driver.findElements(DESTINATION_SUGGESTIONS);
        boolean alexFound = false;

        for (WebElement option : allOptions) {
            String txt = option.getText().toLowerCase();
            if (txt.contains("alexandria")) {
                js.executeScript("arguments[0].click();", option);
                alexFound = true;
                break;
            }
        }

        if (!alexFound) {
            throw new RuntimeException("Alexandria option was not found in destination suggestions.");
        }
    }

    private void openCalendar() {
        closeInitialPopups();

        wait.until(ExpectedConditions.elementToBeClickable(dateBox));
        try {
            click(dateBox);
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", dateBox);
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(CALENDAR_DATES));
    }

    private void selectDate(String dateValue) {
        LocalDate targetDate = LocalDate.parse(dateValue);
        String targetMonthYear = targetDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));

        while (true) {
            List<WebElement> headers = driver.findElements(MONTH_HEADERS);

            boolean foundMonth = false;
            for (WebElement h : headers) {
                if (h.isDisplayed() && h.getText().trim().equalsIgnoreCase(targetMonthYear)) {
                    foundMonth = true;
                    break;
                }
            }

            if (foundMonth) {
                break;
            }

            WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(NEXT_MONTH_BUTTON));
            js.executeScript("arguments[0].click();", nextBtn);
        }

        WebElement dateElement = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@data-date='" + targetDate + "']")
        ));
        js.executeScript("arguments[0].click();", dateElement);
    }

    public void openTolipHotelAlexandria() {
        wait.until(ExpectedConditions.presenceOfElementLocated(BODY_TAG));

        if (clickHotelIfFound()) {
            return;
        }

        goToNextResultsPage();

        if (!clickHotelIfFound()) {
            throw new RuntimeException("Tolip Hotel Alexandria was not found in first or second results page.");
        }
    }

    private boolean clickHotelIfFound() {
        List<WebElement> hotelCards = driver.findElements(By.xpath("//div[@data-testid='property-card']"));

        for (WebElement card : hotelCards) {
            try {
                String txt = card.getText().toLowerCase();
                if (txt.contains("tolip hotel alexandria")) {
                    WebElement seeAvailabilityBtn = card.findElement(
                            By.xpath(".//a[contains(.,'See availability')] | .//button[contains(.,'See availability')]")
                    );
                    scrollToElement(seeAvailabilityBtn);
                    js.executeScript("arguments[0].click();", seeAvailabilityBtn);
                    switchToNewestTab();
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private void goToNextResultsPage() {
        WebElement nextPage = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@aria-label='Next page'] | //a[@aria-label='Next page']")
        ));
        scrollToElement(nextPage);
        js.executeScript("arguments[0].click();", nextPage);
    }

    private void switchToNewestTab() {
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
        }
    }
}