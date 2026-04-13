# Booking Automation Task

## 📌 Overview
This project is an enterprise-grade automation framework for end-to-end booking flow testing on Booking.com using Selenium WebDriver, TestNG, and Maven.

The framework features:
- **Thread-safe driver management** for parallel test execution
- **Configuration management** via external config.properties
- **Comprehensive logging** with Log4j2
- **Allure Reports** with automatic screenshot capture on failures
- **Generic, reusable Page Objects** following industry best practices
- **Data-driven testing** with Excel integration

The test reads input data from an Excel file and performs:
- Open Booking.com
- Search for a location (configurable)
- Select check-in and check-out dates from Excel
- Navigate through search results
- Select any hotel by name (generic implementation)
- Validate selected dates
- Select an available room
- Complete reservation step
- Validate hotel name on reservation page

---

## 🛠️ Tech Stack
- **Java 17**
- **Selenium WebDriver 4.21.0**
- **TestNG 7.10.2** with parallel execution support
- **Maven** for build and dependency management
- **Apache POI 5.2.5** (Excel handling)
- **Allure Reports 2.24.0** (Visual HTML reports)
- **Log4j2 2.20.0** (Structured logging)
- **WebDriverManager 5.8.0** (Automatic driver management)
- **Page Object Model (POM)** design pattern

---

## 📂 Project Structure
```
src/
├── main/java/
│   ├── config/           # Configuration management
│   │   ├── ConfigReader.java  # Properties reader
│   │   └── DriverFactory.java # Thread-safe WebDriver factory
│   ├── pages/            # Page Object classes (locators at top)
│   │   ├── BasePage.java
│   │   ├── SearchHotelPage.java
│   │   ├── HotelSearchResultsPage.java
│   │   └── HotelDetailsPage.java
│   └── utils/            # Utility classes
│       └── ExcelUtils.java
└── test/
    ├── java/
    │   ├── tests/        # Test classes
    │   │   ├── BaseTest.java
    │   │   └── BookingTest.java
    │   └── listeners/    # TestNG listeners
    │       └── TestListener.java
    └── resources/
        ├── config.properties    # Configuration file
        ├── log4j2.xml          # Logging configuration
        ├── allure.properties   # Allure configuration
        └── BookingData.xlsx    # Test data
```

---

## ⚙️ Configuration

Edit `src/test/resources/config.properties` to customize:

```properties
# Browser Settings
browser=chrome          # Options: chrome, firefox, edge
headless=false         # true for headless mode
window.size=1920x1080

# Application URL
base.url=https://www.booking.com/

# Timeouts (seconds)
timeout.explicit=20
timeout.page.load=30

# Parallel Execution
parallel.execution=false
thread.count=3
```

---

## 📊 Test Data
Data is read from: `src/test/resources/BookingData.xlsx`

**Excel Structure**:
| Location | CheckInDate | CheckOutDate | HotelName | ExpectedCheckIn | ExpectedCheckOut |
|----------|-------------|--------------|-----------|-----------------|------------------|
| Alexandria | 2026-10-01 | 2026-10-14 | Tolip Hotel Alexandria | 2026-10-01 | 2026-10-14 |

Simply add more rows to test different scenarios - no code changes needed!

---

## ▶️ How to Run

### Prerequisites

**Maven Setup**: Ensure Maven is in your system PATH.

**Quick Check**:
```powershell
mvn -version
```

**If Maven not found**:
1. Press `Windows + R`, type `sysdm.cpl`, press Enter
2. Click **Advanced** tab → **Environment Variables**
3. Edit **Path** variable → Click **New**
4. Add Maven bin path, e.g.:
   ```
   C:\Program Files\JetBrains\IntelliJ IDEA 2026.1\plugins\maven\lib\maven3\bin
   ```
5. Click **OK** on all windows
6. **Restart** your terminal/IDE

### Option 1: Maven Command Line (Recommended)
```powershell
# Run all tests
mvn clean test

# Run with parallel execution
mvn clean test -Dparallel.execution=true

# Run in headless mode
mvn clean test -Dheadless=true
```

### Option 2: TestNG XML
```powershell
mvn clean test -DsuiteXmlFile=testng.xml
```

### Option 3: IDE (IntelliJ/Eclipse)
1. Right-click on `testng.xml`
2. Select **Run**

---

## 📊 View Reports

### Allure Reports (Visual HTML)
```powershell
# Generate and open report in browser (auto-opens)
mvn allure:serve

# Generate report only (manual open required)
mvn allure:report
# Then open: target/site/allure-maven-plugin/index.html
```

**Configuration**: `pom.xml` is configured to read results from `allure-results/` directory.

**Report Features**:
- Test execution timeline
- Screenshots on failure (automatic)
- Detailed test steps
- Trend graphs

### Logs
View detailed logs in `logs/automation.log`

```powershell
# View latest log entries
Get-Content logs\automation.log -Tail 50
```

---

## 🔥 Key Features

### 1. Thread-Safe Parallel Execution
Tests can run in parallel without conflicts using `ThreadLocal<WebDriver>`:
```xml
<suite name="Suite" parallel="methods" thread-count="3">
```

### 2. Configuration Management
All settings externalized - switch environments without code changes:
```java
String baseUrl = ConfigReader.get("base.url");
int timeout = ConfigReader.getInt("timeout.explicit");
```

### 3. Generic Page Objects
Hotel selection accepts any hotel name as parameter:
```java
HotelSearchResultsPage resultsPage = searchPage.searchForHotel(location, checkIn, checkOut);
HotelDetailsPage detailsPage = resultsPage.selectHotel("Any Hotel Name");
```

**POM Best Practice**: All locators declared at the top of page classes:
```java
private static final By POPUP_DISMISS_BUTTONS = By.xpath("...");
private static final By DESTINATION_SUGGESTIONS = By.xpath("...");
```

### 4. Structured Logging
All actions logged with appropriate levels (DEBUG, INFO, ERROR):
```
08:45:12.123 [main] INFO  tests.BookingTest - Test started - Location: Alexandria
08:45:15.789 [main] DEBUG pages.SearchHotelPage - Entering destination: Alexandria
```

### 5. Automatic Screenshot Capture
Failed tests automatically capture screenshots attached to Allure reports via TestNG Listener

### 6. Explicit Waits Only
No `Thread.sleep()` or implicit waits - all synchronization uses `WebDriverWait`:
```java
wait.until(ExpectedConditions.elementToBeClickable(element));
wait.until(ExpectedConditions.stalenessOf(element)); // Wait for popup removal
```

---

## 🚀 Parallel Execution

Enable parallel execution in `config.properties`:
```properties
parallel.execution=true
thread.count=3
```

Or run via command line:
```powershell
mvn clean test -Dparallel.execution=true -Dthread.count=3
```

**Benefits**: Reduces execution time by 50-60%

---

## 🐛 Troubleshooting

### Maven Not Recognized
```powershell
# Add Maven to PATH (see Prerequisites section above)
# Then restart terminal/IDE completely
```

### ElementClickInterceptedException (Popup Overlay)
The framework handles this automatically:
- Calls `closeInitialPopups()` after page load and before search
- Uses JavaScript click fallback when standard click is intercepted
- Waits for popup staleness using `ExpectedConditions.stalenessOf()`

### ChromeDriver Issues
WebDriverManager auto-downloads the correct version. If issues occur:
```powershell
# Clear cache
Remove-Item -Recurse -Force ~/.m2/repository/webdriver
mvn clean test
```

### Compilation Errors
```powershell
# Clean and rebuild
mvn clean compile
```

### View Debug Logs
Set log level to DEBUG in `src/test/resources/log4j2.xml`:
```xml
<Root level="DEBUG">
```

---

## 📚 Documentation

For detailed setup and usage instructions, see:
- `specs/master/quickstart.md` - Complete setup guide
- `specs/master/plan.md` - Implementation plan
- `specs/master/contracts/` - API contracts for framework components

---

## ⚠️ Best Practices

- ✅ All configurations in `config.properties` (no hardcoded values)
- ✅ Tests use DataProvider parameters (no hardcoded assertions)
- ✅ **Explicit waits only** (zero `Thread.sleep()` or implicit waits)
- ✅ **All locators at top of page classes** as `private static final By`
- ✅ Page objects are generic and reusable
- ✅ Tests are independent (can run in any order)
- ✅ JavaScript executor used only as fallback with proper logging
- ✅ TestListener in test scope (`src/test/java/listeners/`)
- ✅ Logs reviewed after each run

---

## 👩‍💻 Author
Farah (Froha)