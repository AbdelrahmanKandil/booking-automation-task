package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class HotelSearchResultsPage extends BasePage {

    private static final Logger logger = LogManager.getLogger(HotelSearchResultsPage.class);

    // Locators
    private static final By BODY_TAG = By.tagName("body");
    private static final By HOTEL_CARDS = By.xpath("//div[@data-testid='property-card']");
    private static final By SEE_AVAILABILITY_BUTTON = By.xpath(".//a[contains(.,'See availability')] | .//button[contains(.,'See availability')]");
    private static final By NEXT_PAGE_BUTTON = By.xpath("//button[@aria-label='Next page'] | //a[@aria-label='Next page']");

    public HotelSearchResultsPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public HotelDetailsPage selectHotel(String hotelName) {
        logger.debug("Searching for hotel: {}", hotelName);
        wait.until(ExpectedConditions.presenceOfElementLocated(BODY_TAG));

        // Try to find hotel on current page
        if (clickHotelIfFound(hotelName)) {
            logger.info("Hotel found and selected: {}", hotelName);
            return new HotelDetailsPage(driver);
        }

        // Try next page if not found on first page
        logger.debug("Hotel not found on first page, checking next page");
        goToNextPage();

        if (clickHotelIfFound(hotelName)) {
            logger.info("Hotel found and selected on second page: {}", hotelName);
            return new HotelDetailsPage(driver);
        }

        // Hotel not found after checking two pages
        logger.error("Hotel '{}' was not found in first or second results page", hotelName);
        throw new RuntimeException("Hotel '" + hotelName + "' was not found in first or second results page.");
    }

    private boolean clickHotelIfFound(String hotelName) {
        List<WebElement> hotelCards = driver.findElements(HOTEL_CARDS);
        logger.debug("Found {} hotel cards on page", hotelCards.size());

        for (WebElement card : hotelCards) {
            try {
                String cardText = card.getText().toLowerCase();
                if (cardText.contains(hotelName.toLowerCase())) {
                    logger.debug("Found matching hotel card: {}", hotelName);
                    WebElement seeAvailabilityBtn = card.findElement(SEE_AVAILABILITY_BUTTON);
                    scrollToElement(seeAvailabilityBtn);
                    js.executeScript("arguments[0].click();", seeAvailabilityBtn);
                    switchToNewestTab();
                    return true;
                }
            } catch (Exception e) {
                logger.debug("Error processing hotel card, continuing to next: {}", e.getMessage());
            }
        }
        return false;
    }

    public void goToNextPage() {
        logger.debug("Navigating to next results page");
        WebElement nextPage = wait.until(ExpectedConditions.elementToBeClickable(NEXT_PAGE_BUTTON));
        scrollToElement(nextPage);
        js.executeScript("arguments[0].click();", nextPage);
    }

    private void switchToNewestTab() {
        logger.debug("Switching to newest browser tab");
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
        }
    }
}
