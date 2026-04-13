package tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.HotelDetailsPage;
import pages.HotelSearchResultsPage;
import pages.SearchHotelPage;
import utils.ExcelUtils;

import java.io.IOException;

public class BookingTest extends BaseTest {

    private static final Logger logger = LogManager.getLogger(BookingTest.class);

    @DataProvider(name = "bookingData")
    public Object[][] bookingData() throws IOException {
        String filePath = "src/test/resources/BookingData.xlsx";
        return ExcelUtils.getBookingData(filePath, "Sheet1");
    }

    @Test(dataProvider = "bookingData")
    public void bookingFlowTest(String location,
                                String checkInDate,
                                String checkOutDate,
                                String hotelName,
                                String expectedCheckInText,
                                String expectedCheckOutText) {
        logger.info("Test started - Location: {}, Hotel: {}", location, hotelName);
        SoftAssert softAssert = new SoftAssert();

        // Page Object flow using refactored pages
        SearchHotelPage searchHotelPage = new SearchHotelPage(getDriver());
        searchHotelPage.openBooking();

        logger.info("Searching for hotels in: {}", location);
        HotelSearchResultsPage resultsPage = searchHotelPage.searchForHotel(location, checkInDate, checkOutDate);

        logger.info("Selecting hotel: {}", hotelName);
        HotelDetailsPage detailsPage = resultsPage.selectHotel(hotelName);

        // Verify dates using DataProvider parameters
        logger.info("Verifying booking details");
        String actualCheckIn = detailsPage.getCheckInFromURL();
        String actualCheckOut = detailsPage.getCheckOutFromURL();

        softAssert.assertTrue(actualCheckIn.contains(expectedCheckInText),
                "Check-in date mismatch. Expected: " + expectedCheckInText + ", Actual: " + actualCheckIn);

        softAssert.assertTrue(actualCheckOut.contains(expectedCheckOutText),
                "Check-out date mismatch. Expected: " + expectedCheckOutText + ", Actual: " + actualCheckOut);

        detailsPage.selectRoomAndReserve();

        String actualHotelName = detailsPage.getReservationHotelName();
        softAssert.assertTrue(actualHotelName.toLowerCase().contains(hotelName.toLowerCase()),
                "Hotel name mismatch. Expected: " + hotelName + ", Actual: " + actualHotelName);

        softAssert.assertAll();
        logger.info("Test completed successfully");
    }
}