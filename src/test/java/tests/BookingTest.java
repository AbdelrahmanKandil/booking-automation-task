package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.HotelDetailsPage;
import pages.SearchHotelPage;
import utils.ExcelUtils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BookingTest extends BaseTest {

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
        SoftAssert softAssert = new SoftAssert();
        SearchHotelPage searchHotelPage = new SearchHotelPage(driver);
        HotelDetailsPage hotelDetailsPage = new HotelDetailsPage(driver);

        searchHotelPage.openBooking();
        searchHotelPage.searchForHotel(location, checkInDate, checkOutDate);
        searchHotelPage.openTolipHotelAlexandria();

        String actualCheckIn = hotelDetailsPage.getCheckInFromURL();
        String actualCheckOut = hotelDetailsPage.getCheckOutFromURL();

        softAssert.assertTrue(actualCheckIn.contains("2026-10-01"),
                "Wrong check-in date: " + actualCheckIn);

        softAssert.assertTrue(actualCheckOut.contains("2026-10-14"),
                "Wrong check-out date: " + actualCheckOut);

        hotelDetailsPage.selectRoomAndReserve();

        String actualHotelName = hotelDetailsPage.getReservationHotelName();
        softAssert.assertTrue(actualHotelName.toLowerCase().contains(hotelName.toLowerCase()),
                "Hotel name is not shown correctly on reservation page. Actual: " + actualHotelName);
    }
}