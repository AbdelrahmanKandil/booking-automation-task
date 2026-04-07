package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class SearchHotelPage extends basePage {

    public SearchHotelPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    @FindBy(name = "ss")
    WebElement destinationInput;

    @FindBy(xpath = "//button[@data-testid='searchbox-dates-container']")
    WebElement dateBox;

    @FindBy(xpath = "//button[@type='submit']")
    WebElement searchButton;

    public void openBooking() {
        driver.get("https://www.booking.com/");
        closeInitialPopups();
    }

    private void closeInitialPopups() {
        try {
            List<WebElement> buttons = driver.findElements(
                    By.xpath("//button[contains(@aria-label,'Dismiss') or contains(@aria-label,'Close')]")
            );
            for (WebElement button : buttons) {
                try {
                    if (button.isDisplayed()) {
                        js.executeScript("arguments[0].click();", button);
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }

    public void searchForHotel(String location, String checkInDate, String checkOutDate) {
        enterDestination(location);
        openCalendar();
        selectDate(checkInDate);
        selectDate(checkOutDate);
        click(searchButton);
    }

    private void enterDestination(String location) {
        wait.until(ExpectedConditions.elementToBeClickable(destinationInput));
        destinationInput.click();
        destinationInput.clear();
        destinationInput.sendKeys(Keys.CONTROL + "a");
        destinationInput.sendKeys(Keys.DELETE);
        destinationInput.sendKeys(location);

        By suggestions = By.xpath("//ul[@role='group']//li");
        wait.until(ExpectedConditions.visibilityOfElementLocated(suggestions));

        List<WebElement> allOptions = driver.findElements(suggestions);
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

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@data-date]")
        ));
    }

    private void selectDate(String dateValue) {
        LocalDate targetDate = LocalDate.parse(dateValue);
        String targetMonthYear = targetDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH));

        while (true) {
            List<WebElement> headers = driver.findElements(By.xpath("//h3"));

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

            WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@aria-label='Next month']")
            ));
            js.executeScript("arguments[0].click();", nextBtn);
        }

        WebElement dateElement = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[@data-date='" + targetDate + "']")
        ));
        js.executeScript("arguments[0].click();", dateElement);
    }

    public void openTolipHotelAlexandria() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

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