# Manual Test Cases - InMotion Hosting Assessment

**Generated Required Test Cases Covering Main Business Rules**

---

## 📋 Overview

This document provides **Manual Test Cases** for the InMotion Hosting domain search and hosting cart flow assessment. These test cases cover all main business rules and can be executed manually or automated (automated scripts provided).

---

## 🎯 Test Case: TC-001 - Verify Homepage Load

**Test Case ID:** TC-001
**Title:** Verify Homepage Loads Successfully
**Objective:** Validate that homepage loads with correct title and navigation elements
**Priority:** HIGH
**Test Type:** Functional

### Pre-conditions:
- Browser is installed (Chrome)
- Internet connection is active
- Website is accessible

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Open browser | Browser window opens successfully |
| 2 | Navigate to: https://www.inmotionhosting.com/ | Page loads without errors |
| 3 | Verify page title | Page title contains "InMotion Hosting" |
| 4 | Verify top menu | "Domains" tab is visible |
| 5 | Verify top menu | "Web Hosting" tab is visible |
| 6 | Verify page layout | Header, navigation, and content are properly displayed |

### Expected Results:
✅ Page loads within 15 seconds
✅ Page title is correct
✅ Navigation menu visible
✅ No JavaScript console errors
✅ Logo/branding visible

### Screenshots to Capture:
- Full page screenshot

### Pass Criteria:
- All elements visible and accessible
- No error messages
- Page fully loaded

### Automation Status:
✅ **AUTOMATED** - See TEST 1 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-002 - Navigate to Domain Search

**Test Case ID:** TC-002
**Title:** Navigate to Domain Search Page
**Objective:** Verify navigation to domain search functionality
**Priority:** HIGH
**Test Type:** Functional

### Pre-conditions:
- Homepage is loaded (from TC-001)
- Domains menu is visible

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Mouse hover over "Domains" tab | Dropdown menu appears |
| 2 | Locate "Domain Name Search" link | Link is visible in dropdown |
| 3 | Click "Domain Name Search" | Navigation to domain search page |
| 4 | Wait for page to load | Page loads within 10 seconds |
| 5 | Verify search input field | Text input field is visible and focused |
| 6 | Verify search button | Search button is visible and clickable |

### Expected Results:
✅ Dropdown menu opens on hover
✅ Domain Name Search link is visible
✅ Click navigates to domain search page
✅ Search input field is present
✅ Page title changes to reflect domain search page

### Screenshots to Capture:
- Domain search page full screenshot

### Pass Criteria:
- Domain search page loads successfully
- Search input field is accessible
- No navigation errors

### Automation Status:
✅ **AUTOMATED** - See TEST 2 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-003 - Search for Available Domain

**Test Case ID:** TC-003
**Title:** Search for Available Domain
**Objective:** Verify domain search functionality and availability check
**Priority:** HIGH
**Test Type:** Functional

### Pre-conditions:
- Domain search page is loaded (from TC-002)
- Test domain: myautomationtest123.com (available)

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Click on search input field | Input field is focused (cursor visible) |
| 2 | Type domain: "myautomationtest123.com" | Text appears in input field |
| 3 | Click "Search" button | Search request is sent |
| 4 | Wait for results | Results load within 5 seconds |
| 5 | Verify availability message | Message indicates domain is "Available" |
| 6 | Verify price display | Price is displayed (e.g., $19.99/year) |
| 7 | Verify "Add to Cart" button | Button is visible and clickable |

### Expected Results:
✅ Domain entered successfully
✅ Search executes without errors
✅ Results load in reasonable time
✅ Availability status is clear
✅ Price is displayed with currency symbol
✅ Action buttons are visible

### Screenshots to Capture:
- Domain search results page

### Pass Criteria:
- Domain availability confirmed
- Price displayed correctly
- Ready for cart action

### Automation Status:
✅ **AUTOMATED** - See TEST 3 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-004 - Add Domain to Cart

**Test Case ID:** TC-004
**Title:** Add Domain to Shopping Cart
**Objective:** Verify adding domain to cart functionality
**Priority:** HIGH
**Test Type:** Functional

### Pre-conditions:
- Domain search results displayed (from TC-003)
- Domain shows as available
- "Add to Cart" button is visible

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Click "Add to Cart" or "Buy Now" button | Button click is registered |
| 2 | Wait for cart action | Processing completes in 1-2 seconds |
| 3 | Look for cart notification | Toast/popup confirms item added |
| 4 | Click "View Cart" link | Navigation to cart page |
| 5 | Wait for cart page load | Page loads within 3 seconds |
| 6 | Verify domain in cart | Domain name is listed in cart |
| 7 | Verify price in cart | Price matches search results |
| 8 | Verify quantity shows | Quantity shows as 1 |

### Expected Results:
✅ Domain added to cart successfully
✅ Confirmation message displayed
✅ Cart updates immediately
✅ Domain name matches search
✅ Price is accurate
✅ Cart count increases

### Screenshots to Capture:
- Cart page with domain item

### Pass Criteria:
- Domain visible in cart
- Price matches
- Quantity correct
- No duplicate entries

### Automation Status:
✅ **AUTOMATED** - See TEST 4 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-005 - Add Hosting Plan to Cart

**Test Case ID:** TC-005
**Title:** Add Hosting Plan to Cart with Domain
**Objective:** Verify adding hosting plan to cart
**Priority:** HIGH
**Test Type:** Functional

### Pre-conditions:
- Domain is in cart (from TC-004)
- Cart page is displayed

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Navigate to "Web Hosting" section | Web hosting page loads |
| 2 | Wait for hosting plans to load | Plans display within 3 seconds |
| 3 | Locate "Power Plan" | Plan card is visible |
| 4 | Verify Power Plan price | Price is displayed |
| 5 | Click "Buy Now" for Power Plan | Click is registered |
| 6 | Wait for action completion | Page processes request |
| 7 | Navigate back to cart | Verify cart link/navigation |
| 8 | Verify domain still in cart | Domain item is present |
| 9 | Verify hosting plan in cart | Power Plan is listed |
| 10 | Verify total price | Total = Domain price + Plan price |

### Expected Results:
✅ Hosting page loads successfully
✅ Power Plan visible with price
✅ Buy Now action completes
✅ Both items in cart
✅ Total price calculated correctly
✅ No items removed

### Screenshots to Capture:
- Cart with both domain and hosting plan

### Pass Criteria:
- Cart contains 2 items
- Domain and plan both present
- Correct total price
- No duplicates

### Automation Status:
✅ **AUTOMATED** - See TEST 5 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-006 - Validate Cart Persistence After Refresh

**Test Case ID:** TC-006
**Title:** Validate Cart Persists After Page Refresh
**Objective:** Verify cart data is persisted after page refresh
**Priority:** HIGH
**Test Type:** Data Integrity

### Pre-conditions:
- Domain and hosting plan in cart (from TC-005)
- Cart page is displayed

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Note current cart contents | Items and prices noted |
| 2 | Note current total price | Total price recorded |
| 3 | Refresh page (F5 or Ctrl+R) | Page refreshes |
| 4 | Wait for page reload | Page fully loads within 3 seconds |
| 5 | Verify domain still in cart | Domain item is present |
| 6 | Verify hosting plan still in cart | Power Plan item is present |
| 7 | Verify domain price unchanged | Price matches original |
| 8 | Verify plan price unchanged | Price matches original |
| 9 | Verify total price | Total unchanged from before refresh |
| 10 | Verify quantity unchanged | No additional items added |

### Expected Results:
✅ Cart persists after refresh
✅ All items remain visible
✅ No items duplicated
✅ Prices unchanged
✅ Total remains the same
✅ No loss of data

### Screenshots to Capture:
- Cart page after refresh

### Pass Criteria:
- All items persisted
- Prices unchanged
- Total accurate
- No data loss

### Automation Status:
✅ **AUTOMATED** - See TEST 6 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-007 - Remove Domain from Cart

**Test Case ID:** TC-007
**Title:** Remove Item from Cart
**Objective:** Verify removing domain from cart
**Priority:** MEDIUM
**Test Type:** Functional

### Pre-conditions:
- Domain in cart (from TC-004)
- Cart page is displayed
- Remove/delete button visible

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Locate domain item in cart | Domain is visible |
| 2 | Find remove/delete button | Remove button is visible (X, trash icon, etc.) |
| 3 | Click remove button | Click is registered |
| 4 | Wait for update | Cart updates in 1-2 seconds |
| 5 | Verify domain removed | Domain no longer visible |
| 6 | Verify total price updated | Total reflects only remaining items |
| 7 | Verify quantity updated | Cart shows correct count |
| 8 | If other items exist, verify they remain | Other items still in cart |

### Expected Results:
✅ Domain removed from cart
✅ Cart updates immediately
✅ Total price recalculated
✅ No error messages
✅ Other items unaffected

### Screenshots to Capture:
- Cart after domain removal

### Pass Criteria:
- Domain not visible
- Total price updated
- No duplicate removals
- Other items intact

### Automation Status:
✅ **AUTOMATED** - See TEST 7 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-008 - Update Hosting Plan in Cart

**Test Case ID:** TC-008
**Title:** Update Hosting Plan in Cart
**Objective:** Verify changing hosting plan
**Priority:** MEDIUM
**Test Type:** Functional

### Pre-conditions:
- Domain and hosting plan in cart (from TC-005)
- Cart page is displayed

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Identify current plan in cart | Power Plan is visible |
| 2 | Find remove button for plan | Remove option visible |
| 3 | Click remove button for plan | Plan is removed from cart |
| 4 | Navigate to Web Hosting section | Web hosting page loads |
| 5 | Locate "Launch Plan" | Plan card is visible |
| 6 | Click "Buy Now" for Launch Plan | Click is registered |
| 7 | Return to cart | Navigate back to cart |
| 8 | Verify domain still in cart | Domain is present |
| 9 | Verify Launch Plan in cart | New plan is listed |
| 10 | Verify Power Plan not in cart | Old plan is removed |
| 11 | Verify total price updated | Total reflects new plan price |

### Expected Results:
✅ Original plan removed successfully
✅ New plan added to cart
✅ Domain remains unchanged
✅ Total price updates to new plan rate
✅ No duplicate plans
✅ Cart quantity correct

### Screenshots to Capture:
- Cart with new hosting plan

### Pass Criteria:
- Only new plan in cart
- Domain still present
- Correct total price
- No duplicates

### Automation Status:
✅ **AUTOMATED** - See TEST 8 in InMotionHostingTest.java

---

## 🎯 Test Case: TC-009 - Validate Unavailable Domain Handling

**Test Case ID:** TC-009
**Title:** Validate Error Handling for Unavailable Domain
**Objective:** Verify proper handling of already-taken domains
**Priority:** MEDIUM
**Test Type:** Negative Testing

### Pre-conditions:
- Domain search page is loaded (from TC-002)
- Test domain: google.com (known to be taken)

### Test Steps:

| # | Step | Expected Result |
|---|------|-----------------|
| 1 | Click search input field | Input field is focused |
| 2 | Type domain: "google.com" | Text appears in field |
| 3 | Click "Search" button | Search request sent |
| 4 | Wait for results | Results load within 5 seconds |
| 5 | Verify unavailable message | Message indicates domain is unavailable |
| 6 | Verify "Add to Cart" not available | Add/Buy button is NOT present |
| 7 | Check for alternatives | System may suggest alternatives |
| 8 | Verify clear error messaging | Message is user-friendly |

### Expected Results:
✅ Search completes successfully
✅ Unavailable message is clear
✅ No "Add to Cart" button shown
✅ No JavaScript errors
✅ User can search for another domain

### Screenshots to Capture:
- Unavailable domain search results

### Pass Criteria:
- Unavailable message displayed
- No purchase option available
- Clear feedback to user
- No system errors

### Automation Status:
✅ **AUTOMATED** - See TEST 9 in InMotionHostingTest.java

---

## 📊 Test Case Summary Table

| TC ID | Title | Priority | Type | Status |
|-------|-------|----------|------|--------|
| TC-001 | Homepage Load | HIGH | Functional | ✅ Automated |
| TC-002 | Navigate to Domain Search | HIGH | Functional | ✅ Automated |
| TC-003 | Search Available Domain | HIGH | Functional | ✅ Automated |
| TC-004 | Add Domain to Cart | HIGH | Functional | ✅ Automated |
| TC-005 | Add Hosting Plan | HIGH | Functional | ✅ Automated |
| TC-006 | Cart Persistence | HIGH | Data Integrity | ✅ Automated |
| TC-007 | Remove Domain | MEDIUM | Functional | ✅ Automated |
| TC-008 | Update Hosting Plan | MEDIUM | Functional | ✅ Automated |
| TC-009 | Invalid Domain | MEDIUM | Negative | ✅ Automated |

---

## 🎓 Business Rules Coverage

### Business Rule 1: Domain Availability Verification
**Test Cases:** TC-003, TC-009
**Verification:** Domain status (available/unavailable) correctly displayed

### Business Rule 2: Shopping Cart Functionality
**Test Cases:** TC-004, TC-005, TC-007, TC-008
**Verification:** Items can be added, removed, and modified

### Business Rule 3: Price Accuracy
**Test Cases:** TC-003, TC-004, TC-005, TC-006, TC-008
**Verification:** Prices correct and totals calculated accurately

### Business Rule 4: Cart Persistence
**Test Cases:** TC-006
**Verification:** Cart data persists across page refreshes

### Business Rule 5: User Navigation
**Test Cases:** TC-001, TC-002
**Verification:** Navigation menus and links work correctly

---

## 🔍 Test Execution Instructions

### Manual Test Execution

1. Print this document
2. Follow each test case step-by-step
3. Compare actual results with expected results
4. Mark each step as PASS or FAIL
5. Capture screenshots for documentation
6. Record any deviations

### Automated Test Execution

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=InMotionHostingTest#testSearchDomain
```

### Test Report Creation

After execution, create report showing:
- Test case ID
- Execution date/time
- Pass/fail status
- Screenshots
- Any issues found
- Recommendations

---

## 📋 Test Execution Report Template

```
Test Execution Report
Date: [DATE]
Tester: [NAME]
Environment: [URL]

Summary:
Total Test Cases: 9
Passed: [#]
Failed: [#]
Skipped: [#]

Test Results:
[TC-001] Homepage Load: ✅ PASS / ❌ FAIL
[TC-002] Navigate Search: ✅ PASS / ❌ FAIL
[TC-003] Search Domain: ✅ PASS / ❌ FAIL
[TC-004] Add Domain: ✅ PASS / ❌ FAIL
[TC-005] Add Hosting: ✅ PASS / ❌ FAIL
[TC-006] Cart Persist: ✅ PASS / ❌ FAIL
[TC-007] Remove Item: ✅ PASS / ❌ FAIL
[TC-008] Update Plan: ✅ PASS / ❌ FAIL
[TC-009] Invalid Domain: ✅ PASS / ❌ FAIL

Issues Found:
[List any failures or issues]

Recommendations:
[Any improvements needed]
```

---

## ✅ Quality Assurance Checklist

- [ ] All 9 test cases executed
- [ ] Screenshots captured for each test
- [ ] All expected results verified
- [ ] No critical issues found
- [ ] Test report completed
- [ ] Results documented
- [ ] Assessment requirements met

---

## 📞 Notes & Issues

Use this section to document:
- Any issues encountered
- Browser/environment specific issues
- Suggestions for improvement
- Test case modifications needed

---

**Test Cases Complete!** ✅

For automation scripts, refer to InMotionHostingTest.java
For setup instructions, refer to README.md and QUICK_START.md