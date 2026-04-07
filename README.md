# Booking Automation Task

## 📌 Overview
This project automates an end-to-end booking flow on Booking.com using Selenium WebDriver, TestNG, and Maven.

The test reads input data from an Excel file and performs the following steps:
- Open Booking.com
- Search for a location (Alexandria)
- Select check-in and check-out dates from Excel
- Navigate through search results
- Open "Tolip Hotel Alexandria"
- Validate selected dates
- Select an available room
- Complete reservation step
- Validate hotel name on reservation page

---

## 🛠️ Tech Stack
- Java
- Selenium WebDriver
- TestNG
- Maven
- Apache POI (Excel handling)
- Page Object Model (POM)

---

## 📂 Project Structure
- `pages/` → Page classes
- `tests/` → Test classes
- `utils/` → Excel utility
- `resources/` → Test data (Excel)

---

## 📊 Test Data
Data is read from: `src/test/resources/testdata.xlsx`


---

## ▶️ How to Run
1. Open project in IntelliJ
2. Install Maven dependencies
3. Run `testng.xml`

---

## ⚠️ Notes
- The project handles dynamic UI elements and popups
- Date validation is done using URL parameters for stability
- JavaScript click is used as fallback for unstable elements

---

## 👩‍💻 Author
Farah (Froha)