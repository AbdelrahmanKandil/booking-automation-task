package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class HotelDetailsPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(HotelDetailsPage.class);

    // Locators
    private static final By BODY_TAG = By.tagName("body");
    private static final By ROOMS_SECTION = By.xpath("//table | //div[contains(@id,'hprt')] | //section[contains(.,'Select your room')]");
    private static final By ROOM_DROPDOWNS = By.xpath("//select[contains(@name,'hprt_id') or contains(@id,'hprt') or contains(@aria-label,'Select number of rooms')]");
    private static final By RESERVE_BUTTON = By.xpath("//button[contains(.,\"I'll reserve\")] | //span[contains(text(),\"I'll reserve\")]/ancestor::button | //button[contains(.,'Reserve')]");
    private static final By HOTEL_NAME = By.xpath("//h1 | //div[contains(@class,'hp__hotel-name')] | //span[contains(@data-testid,'title')]");

    @FindBy(xpath = "//*[contains(text(),'Check-in date')]/following::*[1]")
    WebElement checkInDateText;

    @FindBy(xpath = "//*[contains(text(),'Check-out date')]/following::*[1]")
    WebElement checkOutDateText;

    public HotelDetailsPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public String getCheckInFromURL() {
        logger.debug("Getting check-in date from URL");
        String url = driver.getCurrentUrl();

        if (!url.contains("checkin=")) {
            logger.error("Check-in date not found in URL: {}", url);
            throw new RuntimeException("Check-in date not found in URL: " + url);
        }

        String checkIn = url.split("checkin=")[1].split("&")[0];
        logger.debug("Check-in date from URL: {}", checkIn);
        return checkIn;
    }

    public String getCheckOutFromURL() {
        logger.debug("Getting check-out date from URL");
        String url = driver.getCurrentUrl();

        if (!url.contains("checkout=")) {
            logger.error("Check-out date not found in URL: {}", url);
            throw new RuntimeException("Check-out date not found in URL: " + url);
        }

        String checkOut = url.split("checkout=")[1].split("&")[0];
        logger.debug("Check-out date from URL: {}", checkOut);
        return checkOut;
    }

    public void selectRoomAndReserve() {
        logger.info("Selecting room and proceeding to reserve");
        wait.until(ExpectedConditions.presenceOfElementLocated(BODY_TAG));

        WebElement roomsSection = wait.until(ExpectedConditions.presenceOfElementLocated(ROOMS_SECTION));
        scrollToElement(roomsSection);

        boolean roomSelected = false;

        List<WebElement> roomDropdowns = driver.findElements(ROOM_DROPDOWNS);

        logger.debug("Found {} room dropdowns", roomDropdowns.size());

        for (WebElement dropdown : roomDropdowns) {
            try {
                scrollToElement(dropdown);
                Select select = new Select(dropdown);

                List<WebElement> options = select.getOptions();
                for (int i = 0; i < options.size(); i++) {
                    String txt = options.get(i).getText().trim();
                    if (!txt.equals("0") && !txt.toLowerCase().contains("select")) {
                        select.selectByIndex(i);
                        roomSelected = true;
                        logger.debug("Room selected: {}", txt);
                        break;
                    }
                }

                if (roomSelected) {
                    break;
                }
            } catch (Exception ignored) {
            }
        }

        if (!roomSelected) {
            logger.error("No available room dropdown could be selected");
            throw new RuntimeException("No available room dropdown could be selected.");
        }

        WebElement reserveBtn = wait.until(ExpectedConditions.presenceOfElementLocated(RESERVE_BUTTON));
        scrollToElement(reserveBtn);

        logger.debug("Clicking reserve button");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(reserveBtn)).click();
        } catch (Exception e) {
            logger.warn("Standard click failed for reserve button, using JavaScript executor");
            js.executeScript("arguments[0].click();", reserveBtn);
        }
        logger.info("Reserve button clicked successfully");
    }

    public String getReservationHotelName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HOTEL_NAME)).getText().trim();
    }
}