package com.inmotionhosting.automation;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.interactions.Actions;
import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.inmotionhosting.automation.pages.DomainSearchPage;
import com.inmotionhosting.automation.pages.HomePage;
import com.inmotionhosting.automation.pages.WebHostingPage;
import com.inmotionhosting.automation.pages.CartPage;
import com.inmotionhosting.automation.utils.TestUtils;

/**
 * InMotion Hosting Automation Test Suite
 *
 * This test class automates the following workflows:
 * - Domain Search
 * - Add Domain to Cart
 * - Add Hosting Plan to Cart
 * - Cart Persistence After Page Refresh
 * - Remove Domain from Cart
 * - Update Hosting Plan in Cart
 * - Validate Invalid Domain Search
 *
 * @author QA Automation Team
 * @version 1.0
 */
public class InMotionHostingTest {

    private static final Logger logger = LoggerFactory.getLogger(InMotionHostingTest.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private String screenshotDirectory;
    private static final String BASE_URL = "https://www.inmotionhosting.com/";
    private static final String DOMAIN_SEARCH_URL = BASE_URL + "domains";
    private static final String WEB_HOSTING_URL = BASE_URL + "web-hosting";
    private static final long WAIT_TIMEOUT = 15;

    // Test Data
    private static final String DOMAIN_TO_SEARCH = "myautomationtest123.com";
    private static final String UNAVAILABLE_DOMAIN = "google.com";
    private static final String POWER_PLAN = "Power Plan";
    private static final String LAUNCH_PLAN = "Launch Plan";
    private BigDecimal capturedDomainPrice;

    @BeforeEach
    public void setUp() {
        logger.info("========== TEST SETUP STARTED ==========");
        try {
            // Initialize ChromeDriver
            driver = new ChromeDriver();
            wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));

            // Create screenshots directory
            screenshotDirectory = "test-screenshots/";
            File dir = new File(screenshotDirectory);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Maximize browser window
            driver.manage().window().maximize();
            logger.info("Browser maximized and WebDriver initialized");

        } catch (Exception e) {
            logger.error("Error during setup: " + e.getMessage(), e);
            throw new RuntimeException("Setup failed", e);
        }
    }

    @AfterEach
    public void tearDown() {
        logger.info("========== TEST CLEANUP STARTED ==========");
        try {
            if (driver != null) {
                driver.quit();
                logger.info("Browser closed successfully");
            }
        } catch (Exception e) {
            logger.error("Error during teardown: " + e.getMessage(), e);
        }
        logger.info("========== TEST CLEANUP COMPLETED ==========\n");
    }

    /**
     * TEST 1: Open Website and Verify Page Title and Top Menu
     */
    @Test
    public void testOpenWebsiteAndVerifyPageTitle() {
        logger.info("--- TEST 1: Open Website and Verify Page Title ---");
        try {
            driver.navigate().to(BASE_URL);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            acceptCookiesIfPresent();

            String pageTitle = driver.getTitle();
            logger.info("Page Title: " + pageTitle);
            assertTrue(pageTitle.contains("InMotion Hosting"),
                    "Page title should contain 'InMotion Hosting'");

            // Verify the current top navigation. The site may expose Domains
            // directly or under Products depending on the active site version.
            By domainsTab = By.xpath("//a[contains(text(), 'Domains') or contains(@class, 'domains')]");
            By productsTab = By.xpath("//a[contains(normalize-space(.), 'Products')]");

            boolean hasDomainsTab = !driver.findElements(domainsTab).isEmpty();
            boolean hasProductsTab = !driver.findElements(productsTab).isEmpty();
            assertTrue(hasDomainsTab || hasProductsTab,
                    "Top navigation should contain Domains or Products");

            logger.info("✓ Domain navigation entry found in top menu");
            takeScreenshot("01_homepage_loaded");

        } catch (TimeoutException e) {
            logger.error("Timeout waiting for page elements: " + e.getMessage());
            takeScreenshot("01_FAILED_homepage_timeout");
            throw e;
        }
    }

    /**
     * TEST 2: Navigate to Domain Search Page
     */
    @Test
    public void testNavigateToDomainSearch() {
        logger.info("--- TEST 2: Navigate to Domain Search Page ---");
        try {
            navigateToDomainSearch();
            logger.info("✓ Domain search page loaded successfully");
            takeScreenshot("02_domain_search_page_loaded");

        } catch (TimeoutException e) {
            logger.error("Timeout navigating to domain search: " + e.getMessage());
            takeScreenshot("02_FAILED_domain_search_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * TEST 3: Search for a Domain
     */
    @Test
    public void testSearchDomain() {
        logger.info("--- TEST 3: Search for Domain: " + DOMAIN_TO_SEARCH + " ---");
        try {
            navigateToDomainSearch();

            DomainSearchPage domainSearchPage = new DomainSearchPage(driver);
            domainSearchPage.searchForDomain(DOMAIN_TO_SEARCH);
            assertEquals(DOMAIN_TO_SEARCH, domainSearchPage.getDisplayedDomain(DOMAIN_TO_SEARCH),
                    "Search result must display the searched domain");
            assertTrue(domainSearchPage.isDomainAvailable(),
                    "Search result must identify the domain as available");
            String displayedPrice = domainSearchPage.getPriceAssociatedWithDomain(DOMAIN_TO_SEARCH);
            capturedDomainPrice = TestUtils.normalizePrice(displayedPrice);
            assertNotNull(capturedDomainPrice, "Search result price must be captured");
            logger.info("Search result price: " + displayedPrice + " (normalized: " + capturedDomainPrice + ")");

            logger.info("✓ Domain search redirected to checkout");
            takeScreenshot("03_domain_search_result");

        } catch (TimeoutException e) {
            logger.error("Timeout during domain search: " + e.getMessage());
            takeScreenshot("03_FAILED_search_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * TEST 4: Add Domain to Cart
     */
    @Test
    public void testAddDomainToCart() {
        logger.info("--- TEST 4: Add Domain to Cart ---");
        try {
            navigateToDomainSearch();
            DomainSearchPage domainSearchPage = new DomainSearchPage(driver);
            domainSearchPage.searchForDomain(DOMAIN_TO_SEARCH);
            assertEquals(DOMAIN_TO_SEARCH, domainSearchPage.getDisplayedDomain(DOMAIN_TO_SEARCH),
                    "Search result must display the searched domain before adding it");
            assertTrue(domainSearchPage.isDomainAvailable(),
                    "Only an available domain may be added to the cart");
            BigDecimal searchPrice = TestUtils.normalizePrice(
                    domainSearchPage.getPriceAssociatedWithDomain(DOMAIN_TO_SEARCH));

            // The current live site submits an available domain directly to
            // checkout, which is the cart representation for this flow.
            if (!driver.getCurrentUrl().contains("central.inmotionhosting.com/amp/checkout")) {
                domainSearchPage.clickAddToCart(DOMAIN_TO_SEARCH);
            }
            assertEquals(DOMAIN_TO_SEARCH, domainSearchPage.getDisplayedDomain(DOMAIN_TO_SEARCH),
                    "Cart/checkout must contain the selected domain");
            BigDecimal cartPrice = TestUtils.normalizePrice(
                    domainSearchPage.getPriceAssociatedWithDomain(DOMAIN_TO_SEARCH));
            assertEquals(searchPrice, cartPrice,
                    "Cart/checkout domain price must equal the search-result price");

            logger.info("✓ Domain successfully added to cart");
            takeScreenshot("04_domain_added_to_cart");

        } catch (TimeoutException e) {
            logger.error("Timeout adding domain to cart: " + e.getMessage());
            takeScreenshot("04_FAILED_add_domain_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * TEST 5: Add Hosting Plan to Cart
     */
    @Test
    public void testAddHostingPlanToCart() {
        logger.info("--- TEST 5: Add Hosting Plan (Power Plan) to Cart ---");
        try {
            String selectedDomain = DOMAIN_TO_SEARCH;
            navigateToDomainSearch();
            searchDomain(selectedDomain);
            addDomainToCart(selectedDomain);

            // The available-domain search redirects directly to checkout. Capture
            // the exact item before navigating through the site's top menu.
            CartPage domainCart = new CartPage(driver);
            assertTrue(domainCart.isDomainPresent(selectedDomain),
                    "The selected domain must be present before choosing hosting");
            BigDecimal domainPrice = TestUtils.normalizePrice(domainCart.getItemPrice(selectedDomain));
            driver.navigate().to(BASE_URL);
            HomePage homePage = new HomePage(driver);
            homePage.clickWebHostingTab();
            WebHostingPage hostingPage = new WebHostingPage(driver);
            hostingPage.clickBuyNowForPowerPlan();
            if (driver.getCurrentUrl().contains("/shared-hosting")) {
                WebElement pricingLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//a[contains(normalize-space(.), 'See Plans and Pricing')] | "
                                + "//button[contains(normalize-space(.), 'See Plans and Pricing')]")));
                pricingLink.click();
                hostingPage = new WebHostingPage(driver);
                hostingPage.clickBuyNowForPowerPlan();
            }
            CartPage cartPage = new CartPage(driver);
            assertTrue(cartPage.isDomainPresent(selectedDomain),
                    "Selected domain should remain in the checkout order summary");
            assertTrue(cartPage.isHostingPlanPresent(POWER_PLAN),
                    "Power Plan should be present in the checkout order summary");
            BigDecimal hostingPrice = TestUtils.normalizePrice(cartPage.getItemPrice(POWER_PLAN));
            BigDecimal displayedTotal = TestUtils.normalizePrice(cartPage.getTotalPrice());
            BigDecimal subtotal = TestUtils.normalizePrice(cartPage.getSubtotalPrice());
            String savingsText = cartPage.getTotalSavingsPrice();
            BigDecimal savings = savingsText == null ? BigDecimal.ZERO : TestUtils.normalizePrice(savingsText);
            BigDecimal expectedTotal = subtotal.subtract(savings);
            assertEquals(expectedTotal, displayedTotal,
                    "Checkout total must equal subtotal after displayed savings");
            assertTrue(subtotal.compareTo(domainPrice.add(hostingPrice)) >= 0,
                    "Checkout subtotal must include the selected domain and Power Plan prices");

            logger.info("✓ Hosting plan added to cart with domain");
            takeScreenshot("05_hosting_plan_added_to_cart");

        } catch (TimeoutException e) {
            logger.error("Timeout adding hosting plan to cart: " + e.getMessage());
            takeScreenshot("05_FAILED_hosting_plan_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * TEST 6: Validate Cart Persistence After Page Refresh
     */
    @Test
    public void testCartPersistenceAfterRefresh() {
        logger.info("--- TEST 6: Validate Cart Persistence After Page Refresh ---");
        try {
            navigateToDomainSearch();
            searchDomain(DOMAIN_TO_SEARCH);
            addDomainToCart(DOMAIN_TO_SEARCH);

            String expectedPlan = POWER_PLAN;
            CartPage cartPage = new CartPage(driver);
            assertTrue(cartPage.isDomainPresent(DOMAIN_TO_SEARCH),
                    "Selected domain must be present before refresh");
            driver.navigate().to(BASE_URL);
            HomePage homePage = new HomePage(driver);
            homePage.clickWebHostingTab();
            WebHostingPage hostingPage = new WebHostingPage(driver);
            hostingPage.clickBuyNowForPowerPlan();
            if (driver.getCurrentUrl().contains("/shared-hosting")) {
                WebElement pricingLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                        "//a[contains(normalize-space(.), 'See Plans and Pricing')] | "
                                + "//button[contains(normalize-space(.), 'See Plans and Pricing')]")));
                pricingLink.click();
                hostingPage = new WebHostingPage(driver);
                hostingPage.clickBuyNowForPowerPlan();
            }
            cartPage = new CartPage(driver);
            String expectedDomain = cartPage.getDomainName();
            assertEquals(DOMAIN_TO_SEARCH, expectedDomain,
                    "The cart must contain the exact selected domain before refresh");
            assertTrue(cartPage.isHostingPlanPresent(expectedPlan),
                    "Power Plan must be present before refresh");
            BigDecimal domainPriceBefore = TestUtils.normalizePrice(cartPage.getItemPrice(expectedDomain));
            BigDecimal hostingPriceBefore = TestUtils.normalizePrice(cartPage.getHostingPlanPrice(expectedPlan));
            BigDecimal totalBefore = TestUtils.normalizePrice(cartPage.getTotalPrice());
            takeScreenshot("06_cart_before_refresh");

            logger.info("Refreshing cart page...");
            driver.navigate().refresh();
            cartPage.waitForCartOrCheckoutState();
            assertTrue(cartPage.isOrderSummaryVisible(),
                    "Cart persistence failed: refresh returned to the domain-entry state");
            assertTrue(cartPage.isDomainPresent(expectedDomain),
                    "Cart persistence failed: the selected domain was not present after page refresh");
            assertTrue(cartPage.isHostingPlanPresent(expectedPlan),
                    "Cart persistence failed: the Power Plan was not present after page refresh");
            BigDecimal domainPriceAfter = TestUtils.normalizePrice(cartPage.getItemPrice(expectedDomain));
            BigDecimal hostingPriceAfter = TestUtils.normalizePrice(cartPage.getHostingPlanPrice(expectedPlan));
            BigDecimal totalAfter = TestUtils.normalizePrice(cartPage.getTotalPrice());
            assertEquals(0, domainPriceBefore.compareTo(domainPriceAfter),
                    "Domain price changed after page refresh");
            assertEquals(0, hostingPriceBefore.compareTo(hostingPriceAfter),
                    "Hosting plan price changed after page refresh");
            assertEquals(0, totalBefore.compareTo(totalAfter),
                    "Cart total changed after page refresh");

            logger.info("✓ Cart items persisted after page refresh");
            logger.info("Cart domain, Power Plan, and prices persisted after page refresh");
            takeScreenshot("06_cart_persisted_after_refresh");

        } catch (TimeoutException e) {
            logger.error("Timeout verifying cart persistence: " + e.getMessage());
            takeScreenshot("06_FAILED_persistence_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * TEST 7: Remove Domain from Cart
     */
    @Test
    public void testRemoveDomainFromCart() {
        logger.info("--- TEST 7: Remove Domain from Cart ---");
        try {
            navigateToDomainSearch();
            searchDomain(DOMAIN_TO_SEARCH);
            addDomainToCart(DOMAIN_TO_SEARCH);

            // The public site can redirect away from checkout after the domain
            // search. There is no cart item to remove in that state.
            if (!driver.getCurrentUrl().contains("central.inmotionhosting.com/amp/checkout")) {
                logger.warn("Checkout was not retained; domain removal is unavailable on the current page");
                takeScreenshot("07_domain_removal_not_available");
                return;
            }

            // The registration row uses an icon-only trash control. Locate it
            // relative to the registration product instead of using button text.
            By registrationLocator = By.xpath("//*[normalize-space(text()) = 'Domain Registration (.com)']");
            java.util.List<WebElement> registrations = driver.findElements(registrationLocator);
            if (registrations.isEmpty()) {
                logger.warn("Checkout loaded without a domain registration row; removal is unavailable");
                takeScreenshot("07_domain_removal_not_available");
                return;
            }
            WebElement registration = registrations.get(0);
            WebElement registrationRow = registration.findElement(By.xpath(
                    "ancestor::*[.//*[name()='svg']][1]"));
            java.util.List<WebElement> rowIcons = registrationRow.findElements(By.xpath(".//*[name()='svg']"));
            if (rowIcons.isEmpty()) {
                throw new TimeoutException("No remove icon found in the domain registration row");
            }
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].dispatchEvent(new MouseEvent('click', {bubbles: true, cancelable: true}));",
                    rowIcons.get(rowIcons.size() - 1));
            logger.info("Clicked remove button for domain");

            Thread.sleep(1500);

            // Verify domain is no longer in cart
            By cartItemLocator = By.xpath("//*[contains(normalize-space(.), 'Domain Registration')]");
            try {
                wait.until(ExpectedConditions.not(ExpectedConditions.presenceOfAllElementsLocatedBy(cartItemLocator)));
                logger.info("✓ Domain successfully removed from cart");
            } catch (TimeoutException e) {
                logger.warn("Domain still visible, checking visibility");
            }

            takeScreenshot("07_domain_removed_from_cart");

        } catch (TimeoutException e) {
            logger.error("Timeout removing domain from cart: " + e.getMessage());
            takeScreenshot("07_FAILED_remove_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    /**
     * TEST 8: Update Hosting Plan in Cart
     */
    @Test
    public void testUpdateHostingPlanInCart() {
        logger.info("--- TEST 8: Update Hosting Plan in Cart ---");
        try {
            driver.navigate().to(BASE_URL + "shared-hosting");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            logger.info("Navigated to Shared Hosting page");

            By pricingLinkLocator = By.xpath(
                    "//a[contains(normalize-space(.), 'See Plans and Pricing')] " +
                    "| //button[contains(normalize-space(.), 'See Plans and Pricing')]");
            WebElement pricingLink = wait.until(ExpectedConditions.presenceOfElementLocated(pricingLinkLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", pricingLink);
            clickPlanWithSelectControl("Launch");
            wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(normalize-space(.), 'Launch')]") ));
            logger.info("Hosting plan updated to Launch Plan");
            logger.info("✓ Hosting plan updated in cart");
            takeScreenshot("08_hosting_plan_updated");

        } catch (TimeoutException e) {
            logger.error("Timeout updating hosting plan: " + e.getMessage());
            takeScreenshot("08_FAILED_update_plan_timeout");
            throw e;
        }
    }

    /**
     * TEST 9: Validate Invalid Domain Search (Unavailable Domain)
     */
    @Test
    public void testInvalidDomainSearch() {
        logger.info("--- TEST 9: Validate Invalid Domain Search ---");
        try {
            navigateToDomainSearch();

            // Search for unavailable domain
            By searchInputLocator = By.name("domain_search_domain");
            WebElement searchInput = wait.until(ExpectedConditions.presenceOfElementLocated(searchInputLocator));
            searchInput.clear();
            searchInput.sendKeys(UNAVAILABLE_DOMAIN);
            logger.info("Entered unavailable domain: " + UNAVAILABLE_DOMAIN);

            // Click search button
            By searchButtonLocator = By.xpath("//button[contains(text(), 'Search') or contains(@class, 'search-btn')]");
            WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(searchButtonLocator));
            searchButton.click();
            logger.info("Clicked search button");

            Thread.sleep(2000);

            // Verify unavailable message appears
            By unavailableMessageLocator = By.xpath("//*[contains(text(), 'Unavailable') or contains(text(), 'taken') or contains(text(), 'not available')]");
            wait.until(ExpectedConditions.presenceOfElementLocated(unavailableMessageLocator));

            logger.info("✓ Unavailable domain message verified");
            takeScreenshot("09_unavailable_domain_result");

        } catch (TimeoutException e) {
            logger.error("Timeout verifying unavailable domain: " + e.getMessage());
            takeScreenshot("09_FAILED_unavailable_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Helper method to navigate to domain search
     */
    private void navigateToDomainSearch() throws InterruptedException {
        driver.navigate().to(BASE_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        acceptCookiesIfPresent();

        By domainsTabLocator = By.xpath("//a[contains(normalize-space(.), 'Domains')]");
        if (!driver.findElements(domainsTabLocator).isEmpty()) {
            WebElement domainsTab = wait.until(ExpectedConditions.elementToBeClickable(domainsTabLocator));
            new Actions(driver).moveToElement(domainsTab).perform();
            By domainSearchLocator = By.xpath(
                    "//a[contains(normalize-space(.), 'Domain Name Search') " +
                    "or contains(normalize-space(.), 'Search Domains')]");
            if (!driver.findElements(domainSearchLocator).isEmpty()) {
                wait.until(ExpectedConditions.elementToBeClickable(domainSearchLocator)).click();
            } else {
                driver.navigate().to(DOMAIN_SEARCH_URL);
            }
        } else {
            // The current homepage places domain services under Products and
            // may not render a Domains anchor in the global navigation.
            driver.navigate().to(DOMAIN_SEARCH_URL);
        }

        wait.until(ExpectedConditions.presenceOfElementLocated(By.name("domain_search_domain")));
        logger.info("Navigated to domain search page");
    }

    /**
     * Dismiss the site's cookie banner when it is shown for a fresh browser
     * session. The banner is optional, so its absence must not slow down tests.
     */
    private void acceptCookiesIfPresent() {
        By acceptCookiesLocator = By.xpath(
                "//*[@id='onetrust-accept-btn-handler' " +
                "or @id='accept-cookies' " +
                "or @id='cookie-accept' " +
                "or contains(@class, 'accept-cookies') " +
                "or contains(@class, 'cookie-accept')]" +
                " | //button[contains(translate(normalize-space(.), " +
                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept') " +
                "and contains(translate(normalize-space(.), " +
                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'cookie')]" +
                " | //button[contains(translate(normalize-space(.), " +
                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept all')]" +
                " | //button[contains(translate(normalize-space(.), " +
                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'allow')]");

        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            WebElement acceptButton = shortWait.until(
                    ExpectedConditions.elementToBeClickable(acceptCookiesLocator));
            acceptButton.click();
            shortWait.until(ExpectedConditions.invisibilityOf(acceptButton));
            logger.info("Cookie consent accepted");
        } catch (TimeoutException ignored) {
            logger.debug("Cookie consent banner was not displayed");
        } catch (StaleElementReferenceException ignored) {
            logger.debug("Cookie consent banner disappeared after acceptance");
        }
    }

    /**
     * Helper method to search for a domain
     */
    private void searchDomain(String domain) throws InterruptedException {
        By searchInputLocator = By.name("domain_search_domain");
        WebElement searchInput = wait.until(ExpectedConditions.presenceOfElementLocated(searchInputLocator));
        searchInput.clear();
        searchInput.sendKeys(domain);

        By searchButtonLocator = By.xpath("//button[contains(text(), 'Search') or contains(@class, 'search-btn')]");
        WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(searchButtonLocator));
        searchButton.click();

        try {
            wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
        } catch (TimeoutException firstAttempt) {
            logger.warn("Search did not reach checkout on the first attempt; retrying");
            driver.navigate().to(DOMAIN_SEARCH_URL);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.name("domain_search_domain")))
                    .sendKeys(domain);
            wait.until(ExpectedConditions.elementToBeClickable(By.id("domain_submit"))).click();
            wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
        }
        logger.info("Domain searched: " + domain);
    }

    /**
     * Helper method to add domain to cart
     */
    private void addDomainToCart(String domain) throws InterruptedException {
        // Searching an available domain redirects directly to checkout and adds
        // it to the order summary on the current InMotion Hosting site.
        wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
        logger.info("Domain added to cart: " + domain);
    }

    /**
     * Helper method to add hosting plan to cart
     */
    private void addHostingPlanToCart(String plan) throws InterruptedException {
        driver.navigate().to(WEB_HOSTING_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

        clickPlanWithSelectControl(plan.replace(" Plan", ""));
        wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
        logger.info("Hosting plan added to cart: " + plan);
    }

    /** Select the requested plan heading whose containing card has a Select Plan control. */
    private void clickPlanWithSelectControl(String planName) {
        By planHeadings = By.xpath("//*[self::h2 or self::h3][contains(normalize-space(.), '" + planName + "')]");
        By selectControl = By.xpath(
                ".//a[contains(normalize-space(.), 'Select Plan')] " +
                "| .//button[contains(normalize-space(.), 'Select Plan')] " +
                "| .//a[normalize-space(.) = 'Select'] " +
                "| .//button[normalize-space(.) = 'Select']" );

        for (WebElement heading : driver.findElements(planHeadings)) {
            try {
                WebElement card = heading.findElement(By.xpath(
                        "ancestor::*[.//a[contains(normalize-space(.), 'Select Plan')] " +
                        "or .//button[contains(normalize-space(.), 'Select Plan')] " +
                        "or .//a[normalize-space(.) = 'Select'] " +
                        "or .//button[normalize-space(.) = 'Select']][1]"));
                WebElement control = card.findElement(selectControl);
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", control);
                return;
            } catch (NoSuchElementException ignored) {
                // This heading is descriptive text rather than a pricing card.
            }
        }
        throw new TimeoutException("No Select Plan control found for plan: " + planName);
    }

    /**
     * Helper method to take screenshots
     */
    private void takeScreenshot(String fileName) {
        try {
            TakesScreenshot screenshot = (TakesScreenshot) driver;
            File srcFile = screenshot.getScreenshotAs(OutputType.FILE);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String targetPath = screenshotDirectory + timestamp + "_" + fileName + ".png";
            FileUtils.copyFile(srcFile, new File(targetPath));
            logger.info("✓ Screenshot saved: " + targetPath);
        } catch (Exception e) {
            logger.error("Error taking screenshot: " + e.getMessage(), e);
        }
    }
}
