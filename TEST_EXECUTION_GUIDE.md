# Test Execution Guide - InMotion Hosting Automation

## 📋 Complete Test Coverage Map

This document maps all automated tests to the assessment requirements.

---

## 🎯 Assessment Requirement Mapping

### Requirement: Domain Search & Hosting Cart Flow

**Automated Coverage:** 9 Test Cases

| # | Test Name | Assessment Step | Status | Priority |
|---|-----------|-----------------|--------|----------|
| 1 | testOpenWebsiteAndVerifyPageTitle | Step 1: Open Website | ✅ | HIGH |
| 2 | testNavigateToDomainSearch | Step 2: Navigate to Domain Search | ✅ | HIGH |
| 3 | testSearchDomain | Step 3: Search for Domain | ✅ | HIGH |
| 4 | testAddDomainToCart | Step 4: Add Domain to Cart | ✅ | HIGH |
| 5 | testAddHostingPlanToCart | Step 5: Add Hosting Plan | ✅ | HIGH |
| 6 | testCartPersistenceAfterRefresh | Step 6: Validate Cart Persistence | ✅ | HIGH |
| 7 | testRemoveDomainFromCart | Step 7: Remove Domain from Cart | ✅ | MEDIUM |
| 8 | testUpdateHostingPlanInCart | Step 8: Update Hosting Plan | ✅ | MEDIUM |
| 9 | testInvalidDomainSearch | Step 9: Validate Invalid Domain | ✅ | MEDIUM |

---

## 🔍 Detailed Test Specifications

### TEST 1: Open Website and Verify Page Title
```
Test ID: TC_001
Type: Functional
Priority: HIGH
Objective: Verify homepage loads correctly with correct title and navigation

Test Steps:
1. Navigate to https://www.inmotionhosting.com/
2. Verify page title contains "InMotion Hosting"
3. Verify top menu includes "Domains" and "Web Hosting" tabs
4. Take screenshot

Expected Results:
✓ Page loads within 15 seconds
✓ Page title verification: PASS
✓ Navigation menu elements visible
✓ No JavaScript errors

Screenshots: 01_homepage_loaded.png
```

### TEST 2: Navigate to Domain Search Page
```
Test ID: TC_002
Type: Functional
Priority: HIGH
Objective: Verify navigation to domain search page

Test Steps:
1. Open homepage
2. Hover over "Domains" tab in top menu
3. Click on "Domain Name Search" link
4. Wait for domain search page to load
5. Verify search input field is visible
6. Take screenshot

Expected Results:
✓ Dropdown menu appears on hover
✓ Domain Name Search link clickable
✓ Search page loads within 10 seconds
✓ Search input field present

Screenshots: 02_domain_search_page_loaded.png
```

### TEST 3: Search for a Domain
```
Test ID: TC_003
Type: Functional
Priority: HIGH
Objective: Verify domain search functionality

Test Steps:
1. Navigate to domain search page
2. Enter domain name: "myautomationtest123.com"
3. Click Search button
4. Wait for results to load (2-5 seconds)
5. Verify domain availability message
6. Verify price is displayed
7. Take screenshot

Expected Results:
✓ Domain entered in search field
✓ Search button clickable
✓ Results load within 5 seconds
✓ Availability message displays
✓ Price is visible (e.g., $19.99/year)
✓ No error messages

Screenshots: 03_domain_search_result.png
Assertions:
- Domain availability contains "Available"
- Price pattern matches "$XX.XX/year"
```

### TEST 4: Add Domain to Cart
```
Test ID: TC_004
Type: Functional
Priority: HIGH
Objective: Verify adding domain to shopping cart

Test Steps:
1. Search for domain (from TEST 3)
2. Click "Add to Cart" or "Buy Now" button
3. Wait for cart action to complete (1-2 seconds)
4. Click "View Cart" link
5. Verify domain is listed in cart
6. Take screenshot

Expected Results:
✓ "Add to Cart" button clickable
✓ Cart action completes without errors
✓ "View Cart" link appears
✓ Domain name visible in cart
✓ Price matches search result
✓ Cart updates immediately

Screenshots: 04_domain_added_to_cart.png
Assertions:
- Domain name matches search term
- Price matches previous display
- Cart item count increases by 1
```

### TEST 5: Add Hosting Plan to Cart
```
Test ID: TC_005
Type: Functional
Priority: HIGH
Objective: Verify adding hosting plan to cart with domain

Test Steps:
1. Add domain to cart (from TEST 4)
2. Navigate to "Web Hosting" section
3. Locate "Power Plan"
4. Click "Buy Now" for Power Plan
5. Return to cart
6. Verify both domain and hosting plan in cart
7. Verify total price is sum of both items
8. Take screenshot

Expected Results:
✓ Web Hosting section loads
✓ Power Plan visible with price
✓ "Buy Now" button clickable
✓ Hosting plan added to cart
✓ Cart contains 2 items (domain + plan)
✓ Total price updates correctly
✓ No duplicate items

Screenshots: 05_hosting_plan_added_to_cart.png
Assertions:
- Cart item count = 2
- Domain present in cart
- Power Plan present in cart
- Total = Domain price + Plan price
```

### TEST 6: Validate Cart Persistence After Page Refresh
```
Test ID: TC_006
Type: Functional (Data Integrity)
Priority: HIGH
Objective: Verify cart items persist after page refresh

Test Steps:
1. Add domain and hosting plan to cart (from TEST 5)
2. Note current cart contents and prices
3. Execute driver.navigate().refresh()
4. Wait for page to fully reload (2-3 seconds)
5. Verify domain still in cart
6. Verify hosting plan still in cart
7. Verify prices unchanged
8. Take screenshot

Expected Results:
✓ Page refreshes successfully
✓ Cart page reloads within 3 seconds
✓ All items still present
✓ No items removed
✓ No price changes
✓ Total price same as before refresh
✓ No duplicate items created

Screenshots: 06_cart_persisted_after_refresh.png
Assertions:
- Cart item count unchanged
- Item names identical
- Prices match exactly
- Total price unchanged
```

### TEST 7: Remove Domain from Cart
```
Test ID: TC_007
Type: Functional
Priority: MEDIUM
Objective: Verify item removal from cart

Test Steps:
1. Add domain to cart (from TEST 4)
2. Locate remove/delete button for domain
3. Click remove button
4. Wait for update (1-2 seconds)
5. Verify domain no longer in cart
6. Verify cart updates (if hosting plan present, it remains)
7. Take screenshot

Expected Results:
✓ Remove button located and clickable
✓ Item removal completes without errors
✓ Domain no longer visible in cart
✓ Total price updates accordingly
✓ Other items remain in cart
✓ No error messages displayed

Screenshots: 07_domain_removed_from_cart.png
Assertions:
- Domain not found in cart
- Cart item count decreases by 1
- Remaining items still present
- Price updates correctly
```

### TEST 8: Update Hosting Plan in Cart
```
Test ID: TC_008
Type: Functional (Cart Modification)
Priority: MEDIUM
Objective: Verify updating hosting plan in cart

Test Steps:
1. Add domain + Power Plan to cart
2. Remove current Power Plan from cart
3. Navigate back to Web Hosting
4. Select Launch Plan (different plan)
5. Add Launch Plan to cart
6. Return to cart
7. Verify Launch Plan in cart (not Power Plan)
8. Verify domain still in cart
9. Verify total price updated
10. Take screenshot

Expected Results:
✓ Original plan removed successfully
✓ Web Hosting section loads
✓ Launch Plan visible and clickable
✓ New plan added to cart
✓ Old plan not in cart
✓ New plan in cart
✓ Domain remains unchanged
✓ Total price recalculated correctly
✓ No duplicate plans

Screenshots: 08_hosting_plan_updated.png
Assertions:
- Power Plan NOT in cart
- Launch Plan IS in cart
- Domain still present
- Price reflects Launch Plan rate
```

### TEST 9: Validate Invalid Domain Search
```
Test ID: TC_009
Type: Negative Testing
Priority: MEDIUM
Objective: Verify error handling for unavailable domains

Test Steps:
1. Navigate to domain search
2. Enter unavailable domain: "google.com"
3. Click Search button
4. Wait for results (2-5 seconds)
5. Verify unavailable message appears
6. Check for alternative suggestions (if available)
7. Take screenshot

Expected Results:
✓ Search completes successfully
✓ Unavailable message displays clearly
✓ Message contains "Unavailable" or "Not available"
✓ "Buy Now" button NOT shown
✓ "Add to Cart" option NOT available
✓ Alternative domain suggestions (if applicable)
✓ No JavaScript errors

Screenshots: 09_unavailable_domain_result.png
Assertions:
- Message contains "unavailable" or "taken"
- No "Add to Cart" button
- Clear indication domain not available
- User can search for different domain
```

---

## 🛠️ Automation Framework Details

### Architecture

```
├── Test Layer
│   └── InMotionHostingTest.java (9 test methods)
│
├── Page Object Layer
│   ├── HomePage.java
│   ├── DomainSearchPage.java
│   ├── CartPage.java
│   └── WebHostingPage.java
│
├── Utility Layer
│   └── TestUtils.java
│
├── Configuration Layer
│   ├── pom.xml
│   └── logback.xml
│
└── Data Layer
    └── Test data (hardcoded in test class)
```

### Test Execution Flow

```
@BeforeEach: setUp()
├── Initialize WebDriver
├── Create WebDriverWait with 15s timeout
├── Maximize browser window
└── Create screenshot directory

Test Execution:
├── Navigate to page
├── Wait for elements
├── Perform actions
├── Verify expectations
└── Capture screenshots

@AfterEach: tearDown()
├── Close browser
└── Log completion
```

---

## 📊 Test Data

| Data Item | Value | Usage |
|-----------|-------|-------|
| Base URL | https://www.inmotionhosting.com/ | All tests |
| Domain to Search | myautomationtest123.com | TC_003, TC_004, TC_005 |
| Unavailable Domain | google.com | TC_009 |
| Power Plan | Power Plan | TC_005, TC_008 |
| Launch Plan | Launch Plan | TC_008 |
| Wait Timeout | 15 seconds | All waits |

---

## ⏱️ Expected Execution Times

| Test | Duration | Notes |
|------|----------|-------|
| TEST 1 | 15-20s | Includes screenshot |
| TEST 2 | 20-25s | Includes navigation |
| TEST 3 | 25-30s | Includes search wait |
| TEST 4 | 30-40s | Includes cart action |
| TEST 5 | 45-60s | Longest - multiple pages |
| TEST 6 | 25-35s | Includes page refresh |
| TEST 7 | 25-35s | Item removal |
| TEST 8 | 50-65s | Plan change |
| TEST 9 | 20-30s | Negative test |
| **TOTAL** | **6-8 mins** | All tests |

---

## 🎬 Running Specific Test Scenario

### Run only domain search tests:
```bash
mvn test -Dtest=InMotionHostingTest#testSearchDomain
mvn test -Dtest=InMotionHostingTest#testAddDomainToCart
```

### Run only cart tests:
```bash
mvn test -Dtest=InMotionHostingTest#testAddDomainToCart
mvn test -Dtest=InMotionHostingTest#testRemoveDomainFromCart
mvn test -Dtest=InMotionHostingTest#testCartPersistenceAfterRefresh
```

### Run only negative tests:
```bash
mvn test -Dtest=InMotionHostingTest#testInvalidDomainSearch
```

---

## 📈 Success Criteria

### Build Success
```
[INFO] BUILD SUCCESS
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
```

### Individual Test Pass
```
✓ Test execution completes
✓ All assertions pass
✓ Screenshot captured
✓ No TimeoutException
✓ No NoSuchElementException
```

### Quality Metrics
- **Pass Rate:** 100% (9/9 tests)
- **Execution Time:** < 10 minutes
- **Coverage:** All 9 assessment steps
- **Screenshots:** 9+ images captured

---

## 🐛 Common Test Failures & Solutions

### Timeout Exceptions
**Cause:** Element not found within 15 seconds
**Solution:**
- Verify website is accessible
- Increase timeout value
- Update XPath selectors

### NoSuchElementException
**Cause:** Element selectors changed
**Solution:**
- Update XPath in Page Object classes
- Use browser DevTools to inspect elements
- Verify element is visible in DOM

### StaleElementReferenceException
**Cause:** Element reference expired
**Solution:**
- Re-find element after page navigation
- Use fresh WebElement reference
- Implement retry mechanism

### Connection Errors
**Cause:** Website unreachable
**Solution:**
- Check internet connectivity
- Verify website is up
- Check firewall/proxy settings

---

## 📝 Reporting Checklist

After test execution, deliver:

- [ ] ✅ Automation script file (InMotionHostingTest.java)
- [ ] ✅ Page Object files (4 files)
- [ ] ✅ Test Utils (TestUtils.java)
- [ ] ✅ Configuration (pom.xml, logback.xml)
- [ ] ✅ 9+ Screenshots (test-screenshots/)
- [ ] ✅ README.md (full documentation)
- [ ] ✅ QUICK_START.md (quick guide)
- [ ] ✅ TEST_EXECUTION_GUIDE.md (this file)
- [ ] ✅ Test logs (logs/automation-test.log)

---

## 🎓 Assessment Submission

### Files to Submit

**Primary Files:**
1. `InMotionHostingTest.java` - Main automation script
2. Screenshots folder (9+ images)
3. `README.md` - Setup and execution instructions

**Supporting Files:**
4. `HomePage.java` - Page object
5. `DomainSearchPage.java` - Page object
6. `CartPage.java` - Page object
7. `WebHostingPage.java` - Page object
8. `TestUtils.java` - Utilities
9. `pom.xml` - Dependencies
10. `logback.xml` - Logging config

### Optional Enhancements

- ✨ Additional test scenarios
- 📊 HTML test report
- 🎥 Test execution video
- 📋 Test case documentation
- 🔧 Advanced configurations

---

## ✅ Final Verification

Before submission, run:

```bash
# Clean build
mvn clean

# Install dependencies
mvn install

# Run all tests
mvn test

# Check results
echo "Tests completed"
ls -la test-screenshots/
cat logs/automation-test.log
```

Expected output:
```
BUILD SUCCESS
Tests run: 9, Failures: 0, Errors: 0
[All 9 tests passed]
```

---

**Test Execution Complete! ✨**

For any issues, refer to README.md or QUICK_START.md