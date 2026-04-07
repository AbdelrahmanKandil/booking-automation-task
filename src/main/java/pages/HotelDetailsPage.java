package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class HotelDetailsPage extends basePage {

    public HotelDetailsPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//*[contains(text(),'Check-in date')]/following::*[1]")
    WebElement checkInDateText;

    @FindBy(xpath = "//*[contains(text(),'Check-out date')]/following::*[1]")
    WebElement checkOutDateText;

    public String getCheckInFromURL() {
        String url = driver.getCurrentUrl();

        if (!url.contains("checkin=")) {
            throw new RuntimeException("Check-in date not found in URL: " + url);
        }

        return url.split("checkin=")[1].split("&")[0];
    }

    public String getCheckOutFromURL() {
        String url = driver.getCurrentUrl();

        if (!url.contains("checkout=")) {
            throw new RuntimeException("Check-out date not found in URL: " + url);
        }

        return url.split("checkout=")[1].split("&")[0];
    }

    public void selectRoomAndReserve() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));


        WebElement roomsSection = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//table | //div[contains(@id,'hprt')] | //section[contains(.,'Select your room')]")
        ));
        scrollToElement(roomsSection);

        boolean roomSelected = false;

        List<WebElement> roomDropdowns = driver.findElements(
                By.xpath("//select[contains(@name,'hprt_id') or contains(@id,'hprt') or contains(@aria-label,'Select number of rooms')]")
        );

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
            throw new RuntimeException("No available room dropdown could be selected.");
        }


        By reserveBtnLocator = By.xpath(
                "//button[contains(.,\"I'll reserve\")] " +
                        "| //span[contains(text(),\"I'll reserve\")]/ancestor::button " +
                        "| //button[contains(.,'Reserve')]"
        );

        WebElement reserveBtn = wait.until(ExpectedConditions.presenceOfElementLocated(reserveBtnLocator));
        scrollToElement(reserveBtn);

        try {
            wait.until(ExpectedConditions.elementToBeClickable(reserveBtn)).click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", reserveBtn);
        }
    }

    public String getReservationHotelName() {
        By hotelName = By.xpath(
                "//h1 " +
                        "| //div[contains(@class,'hp__hotel-name')] " +
                        "| //span[contains(@data-testid,'title')]"
        );
        return wait.until(ExpectedConditions.visibilityOfElementLocated(hotelName)).getText().trim();
    }
}