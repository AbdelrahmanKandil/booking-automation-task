package pages;

import config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor js;
    protected static final Logger logger = LogManager.getLogger(BasePage.class);

    public BasePage(WebDriver driver) {
        this.driver = driver;
        int timeout = ConfigReader.getInt("timeout.explicit", 20);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        this.js = (JavascriptExecutor) driver;
    }

    public void click(WebElement element) {
        try {
            logger.debug("Attempting to click element");
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
            logger.debug("Element clicked successfully");
        } catch (Exception e) {
            logger.warn("Standard click failed, using JavaScript executor as fallback");
            js.executeScript("arguments[0].click();", element);
            logger.debug("Element clicked using JavaScript executor");
        }
    }

    public void type(WebElement element, String text) {
        logger.debug("Entering text: {}", text);
        wait.until(ExpectedConditions.visibilityOf(element)).clear();
        element.sendKeys(text);
        logger.debug("Text entered successfully");
    }

    public String getText(WebElement element) {
        logger.debug("Getting text from element");
        String text = wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
        logger.debug("Retrieved text: {}", text);
        return text;
    }

    public void scrollToElement(WebElement element) {
        logger.debug("Scrolling to element");
        js.executeScript("arguments[0].scrollIntoView(true);", element);
    }
}