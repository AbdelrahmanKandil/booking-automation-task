package tests;

import config.DriverFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected static final Logger logger = LogManager.getLogger(BaseTest.class);

    @BeforeClass
    public void setUp() {
        logger.info("Setting up test - Initializing WebDriver from DriverFactory");
        DriverFactory.getDriver();
        logger.info("WebDriver initialized successfully");
    }

    @AfterClass
    public void tearDown() {
        logger.info("Tearing down test - Quitting WebDriver");
        DriverFactory.quitDriver();
        logger.info("WebDriver quit successfully");
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}