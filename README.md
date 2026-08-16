# InMotion Hosting - Automation Test Suite

## 📋 Project Overview

This is a **Java Selenium WebDriver** automation suite designed to test the InMotion Hosting e-commerce flow. The suite automates critical user journeys including domain search, cart management, and hosting plan selection.

### 🎯 Test Scenarios Covered

1. ✅ **Open Website & Verify Page Title** - Validates homepage loads with correct title and menu
2. ✅ **Navigate to Domain Search** - Tests navigation to domain search page
3. ✅ **Search for Domain** - Searches for available domain and verifies results
4. ✅ **Add Domain to Cart** - Adds domain to cart and verifies persistence
5. ✅ **Add Hosting Plan** - Adds hosting plan (Power Plan) to cart
6. ✅ **Cart Persistence** - Verifies cart items persist after page refresh
7. ✅ **Remove Domain** - Tests removal of domain from cart
8. ✅ **Update Hosting Plan** - Tests changing hosting plan in cart
9. ✅ **Invalid Domain Search** - Validates error handling for unavailable domains

---

## 🛠️ Technologies & Tools Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| **Java** | 11+ | Programming Language |
| **Selenium WebDriver** | 4.15.0 | Browser Automation |
| **JUnit 5** | 5.10.0 | Test Framework |
| **Maven** | 3.6+ | Build & Dependency Management |
| **SLF4J + Logback** | Latest | Logging Framework |
| **WebDriverManager** | 5.6.3 | Automatic Driver Management |
| **TestNG** | 7.8.1 | Alternative Test Runner (Optional) |
| **Allure** | 2.21.0 | Test Reporting |

---

## 📦 Project Structure

```
automation-suite/
├── src/
│   ├── main/java/
│   │   └── com/inmotionhosting/automation/
│   │       ├── InMotionHostingTest.java       (Main Test Class)
│   │       └── pages/
│   │           ├── HomePage.java              (Page Object)
│   │           ├── DomainSearchPage.java      (Page Object)
│   │           ├── CartPage.java              (Page Object)
│   │           └── WebHostingPage.java        (Page Object)
│   ├── test/resources/
│   │   └── logback.xml                        (Logging Configuration)
├── pom.xml                                     (Maven Configuration)
├── README.md                                   (This file)
└── test-screenshots/                          (Screenshot Output Directory)
    └── [test-screenshots here]
```

---

## 🚀 Getting Started

### Prerequisites

Before running the tests, ensure you have the following installed:

1. **Java Development Kit (JDK) 11 or Higher**
   ```bash
   java -version
   ```

2. **Maven 3.6.0 or Higher**
   ```bash
   mvn -version
   ```

3. **Google Chrome Browser** (Latest version)
   ```bash
   # Download from: https://www.google.com/chrome/
   ```

4. **ChromeDriver** (Automatically managed by WebDriverManager)
    - No manual installation required - WebDriverManager handles this automatically

### Installation & Setup

1. **Clone or Extract Project**
   ```bash
   cd automation-suite
   ```

2. **Install Dependencies**
   ```bash
   mvn clean install
   ```
   This command will:
    - Download all required dependencies
    - Compile the source code
    - Prepare the project for testing

3. **Verify Setup**
   ```bash
   mvn --version
   java -version
   ```

---

## 🧪 Running the Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=InMotionHostingTest
```

### Run Specific Test Method
```bash
mvn test -Dtest=InMotionHostingTest#testOpenWebsiteAndVerifyPageTitle
```

### Run with Specific Browser (if configured)
```bash
mvn test -Dbrowser=chrome
```

### Run with Detailed Logging
```bash
mvn test -X
```

### Skip Tests (Build Only)
```bash
mvn clean install -DskipTests
```

### Run Tests in Headless Mode (Optional)
Create a system property in ChromeOptions:
```java
options.addArguments("--headless");
options.addArguments("--no-sandbox");
options.addArguments("--disable-dev-shm-usage");
```

---

## 📊 Test Reports

### Logback Output
Test execution logs are automatically generated in:
```
logs/automation-test.log
logs/automation-test.[DATE].log
```

### Allure Reports (Advanced)
1. **Generate Allure Report**
   ```bash
   mvn allure:report
   ```

2. **Open Allure Report**
   ```bash
   mvn allure:serve
   ```

### Screenshots
Test screenshots are captured and stored in:
```
test-screenshots/[timestamp]_[test-name].png
```

---

## 🔧 Configuration

### WebDriver Configuration

The `InMotionHostingTest` class uses the following configurations:

```java
private static final String BASE_URL = "https://www.inmotionhosting.com/";
private static final long WAIT_TIMEOUT = 15;  // 15 seconds for explicit waits

// Test Data
private static final String DOMAIN_TO_SEARCH = "myautomationtest123.com";
private static final String UNAVAILABLE_DOMAIN = "google.com";
private static final String POWER_PLAN = "Power Plan";
private static final String LAUNCH_PLAN = "Launch Plan";
```

### Modify Test Data

Edit the test constants in `InMotionHostingTest.java`:

```java
// Line ~40-44
private static final String DOMAIN_TO_SEARCH = "myautomationtest123.com";  // Change this domain
private static final String UNAVAILABLE_DOMAIN = "google.com";              // Change unavailable domain
private static final String POWER_PLAN = "Power Plan";                      // Change plan name
```

### Adjust Waits

To change the timeout duration:

```java
// Line ~35
private static final long WAIT_TIMEOUT = 15;  // Change to desired seconds
```

---

## 📝 Test Case Details

### Test 1: Open Website & Verify Page Title
**Objective:** Verify homepage loads with correct title and navigation menu

**Steps:**
1. Navigate to InMotion Hosting homepage
2. Verify page title contains "InMotion Hosting"
3. Verify top menu contains "Domains" and "Web Hosting" links

**Expected Result:** ✅ PASS - All elements loaded and visible

---

### Test 2: Navigate to Domain Search
**Objective:** Verify navigation to domain search page works correctly

**Steps:**
1. Navigate to homepage
2. Hover over "Domains" tab
3. Click on "Domain Name Search" link
4. Wait for search page to load

**Expected Result:** ✅ PASS - Domain search page loads with input field

---

### Test 3: Search for Domain
**Objective:** Verify domain search functionality

**Steps:**
1. Navigate to domain search page
2. Enter domain: "myautomationtest123.com"
3. Click search button
4. Wait for results

**Expected Result:** ✅ PASS - Domain availability and price displayed

---

### Test 4: Add Domain to Cart
**Objective:** Verify adding domain to cart

**Steps:**
1. Search for domain
2. Click "Add to Cart" button
3. Navigate to cart view
4. Verify domain is in cart

**Expected Result:** ✅ PASS - Domain visible in cart with correct price

---

### Test 5: Add Hosting Plan to Cart
**Objective:** Verify adding hosting plan along with domain

**Steps:**
1. Add domain to cart
2. Navigate to Web Hosting
3. Select Power Plan and click "Buy Now"
4. Return to cart

**Expected Result:** ✅ PASS - Both domain and hosting plan in cart

---

### Test 6: Cart Persistence After Refresh
**Objective:** Verify cart items persist after page refresh

**Steps:**
1. Add items to cart
2. Refresh cart page using `driver.navigate().refresh()`
3. Verify items still present

**Expected Result:** ✅ PASS - All items remain in cart after refresh

---

### Test 7: Remove Domain from Cart
**Objective:** Verify removal of items from cart

**Steps:**
1. Add domain to cart
2. Click remove/delete button
3. Verify domain is no longer in cart

**Expected Result:** ✅ PASS - Domain removed successfully

---

### Test 8: Update Hosting Plan in Cart
**Objective:** Verify changing hosting plan in cart

**Steps:**
1. Add Power Plan to cart
2. Remove Power Plan
3. Add Launch Plan instead
4. Verify Launch Plan in cart

**Expected Result:** ✅ PASS - Plan updated correctly

---

### Test 9: Validate Invalid Domain Search
**Objective:** Verify error handling for unavailable domains

**Steps:**
1. Search for unavailable domain (google.com)
2. Wait for results

**Expected Result:** ✅ PASS - Unavailable message displayed

---

## 🔍 Troubleshooting

### Common Issues & Solutions

#### 1. ChromeDriver Version Mismatch
**Error:** `SessionNotCreatedException`

**Solution:**
```bash
mvn clean install -U  # Force update of dependencies
```

#### 2. Element Not Found Exception
**Error:** `NoSuchElementException`

**Cause:** Page elements changed or selectors are stale

**Solution:**
- Update XPath selectors in Page Object classes
- Check website structure using browser developer tools (F12)

#### 3. Timeout Exceptions
**Error:** `TimeoutException: Expected condition failed`

**Solution:**
- Increase wait timeout: Change `WAIT_TIMEOUT` to higher value (e.g., 30 seconds)
- Check internet connectivity
- Verify website is accessible

#### 4. Headless Mode Issues
**Error:** Elements not clickable in headless mode

**Solution:**
- Add explicit waits before clicking
- Use JavaScript executor to click if regular click fails:
```java
((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
```

#### 5. Screenshot Directory Permission Denied
**Error:** `Permission denied` when saving screenshots

**Solution:**
```bash
chmod -R 755 test-screenshots/
```

---

## 💡 Best Practices Implemented

✅ **Page Object Model (POM)**
- Separates page elements from test logic
- Makes tests more maintainable

✅ **Explicit Waits**
- Uses WebDriverWait instead of Thread.sleep()
- Improves reliability

✅ **Logging**
- Comprehensive logging with SLF4J/Logback
- Helps with debugging

✅ **Screenshot Capture**
- Captures screenshots at key test points
- Useful for reporting failures

✅ **Error Handling**
- Try-catch blocks with meaningful error messages
- Graceful handling of timeouts

✅ **Test Independence**
- Each test can run independently
- BeforeEach and AfterEach setup/cleanup

---

## 🔐 Security Considerations

⚠️ **Important Notes:**

1. **Test Credentials:** Don't hardcode credentials in tests
2. **Test Data:** Use dummy domains (myautomationtest123.com)
3. **Environment Variables:** Store sensitive data in environment variables
4. **VPN/Proxy:** Ensure website is accessible from your network

---

## 📈 Extending the Tests

### Adding New Test Cases

1. **Create new test method** in `InMotionHostingTest.java`:
```java
@Test
public void testNewScenario() {
    logger.info("--- TEST: New Scenario ---");
    try {
        // Test steps here
        logger.info("✓ Test passed");
    } catch (Exception e) {
        logger.error("Test failed: " + e.getMessage());
        takeScreenshot("test_failed");
        throw e;
    }
}
```

### Adding New Page Object

1. **Create new page class** in `pages/` package:
```java
public class NewPage {
    private WebDriver driver;
    private WebDriverWait wait;
    
    public NewPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        PageFactory.initElements(driver, this);
    }
    
    // Add page elements and methods
}
```

### Using WebDriverManager

The project automatically uses WebDriverManager for driver management. No need to set driver paths:

```java
// Automatic driver download and setup
driver = new ChromeDriver();  // WebDriverManager handles everything
```

---

## 📞 Support & Troubleshooting

### Debug Mode

Enable debug logging:

**logback.xml:**
```xml
<logger name="com.inmotionhosting.automation" level="DEBUG"/>
```

### View Logs

```bash
# Real-time log viewing
tail -f logs/automation-test.log

# Search for errors
grep ERROR logs/automation-test.log
```

### Test Execution Steps

1. **Verify setup:**
   ```bash
   mvn clean
   ```

2. **Install dependencies:**
   ```bash
   mvn install
   ```

3. **Run tests:**
   ```bash
   mvn test -Dorg.slf4j.simpleLogger.defaultLogLevel=debug
   ```

---

## 📋 Test Execution Checklist

Before running tests, verify:

- [ ] Java JDK 11+ installed
- [ ] Maven 3.6+ installed
- [ ] Google Chrome browser installed
- [ ] Internet connectivity available
- [ ] InMotion Hosting website is accessible
- [ ] Dependencies installed (`mvn install`)
- [ ] No proxy/firewall blocking website access

---

## 📊 Sample Test Output

```
[INFO] --- maven-surefire-plugin:3.1.0:test (default-test) @ automation-suite ---
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.inmotionhosting.automation.InMotionHostingTest
2024-01-15 10:30:45.123 [main] INFO  InMotionHostingTest - --- TEST 1: Open Website ---
2024-01-15 10:30:46.456 [main] INFO  InMotionHostingTest - Page Title: InMotion Hosting - Web Hosting
2024-01-15 10:30:47.789 [main] INFO  InMotionHostingTest - ✓ Domains and Web Hosting tabs found
2024-01-15 10:30:48.012 [main] INFO  InMotionHostingTest - ✓ Screenshot saved: test-screenshots/01_homepage_loaded.png
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 125.456 s

[INFO] BUILD SUCCESS
```

---

## 🎓 Learning Resources

- [Selenium Official Documentation](https://www.selenium.dev/documentation/)
- [JUnit 5 Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Page Object Model Pattern](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)
- [WebDriverWait Best Practices](https://www.selenium.dev/documentation/webdriver/waits/)

---

## 📄 License

This project is for educational and assessment purposes.

---

## ✍️ Author

**QA Automation Team**
- Automation Framework Version: 1.0
- Last Updated: January 2024

---

## 📞 Contact & Support

For issues or questions:
1. Check the Troubleshooting section
2. Review test logs in `logs/` directory
3. Check screenshots in `test-screenshots/` directory
4. Contact the QA team

---

## 🔄 Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | Jan 2024 | Initial release with 9 test cases |

---

**Happy Testing! 🚀**