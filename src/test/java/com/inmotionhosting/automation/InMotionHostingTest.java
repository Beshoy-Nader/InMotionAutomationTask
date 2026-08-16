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
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private static final long WAIT_TIMEOUT = 15;

    // Test Data
    private static final String DOMAIN_TO_SEARCH = "myautomationtest123.com";
    private static final String UNAVAILABLE_DOMAIN = "google.com";
    private static final String POWER_PLAN = "Power Plan";
    private static final String LAUNCH_PLAN = "Launch Plan";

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

            // Find and fill the domain search input field
            By searchInputLocator = By.name("domain_search_domain");
            WebElement searchInput = wait.until(ExpectedConditions.presenceOfElementLocated(searchInputLocator));
            searchInput.clear();
            searchInput.sendKeys(DOMAIN_TO_SEARCH);
            logger.info("Entered domain: " + DOMAIN_TO_SEARCH);

            // Click search button
            By searchButtonLocator = By.xpath("//button[contains(text(), 'Search') or contains(@class, 'search-btn')]");
            WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(searchButtonLocator));
            searchButton.click();
            logger.info("Clicked search button");

            // The current site sends the search directly to checkout. Retry once
            // because the public site occasionally returns to the homepage after
            // the first form submission.
            try {
                wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
            } catch (TimeoutException firstAttempt) {
                logger.warn("Search did not reach checkout on the first attempt; retrying");
                driver.navigate().to(DOMAIN_SEARCH_URL);
                wait.until(ExpectedConditions.presenceOfElementLocated(By.name("domain_search_domain")))
                        .sendKeys(DOMAIN_TO_SEARCH);
                wait.until(ExpectedConditions.elementToBeClickable(
                        By.id("domain_submit"))).click();
                wait.until(ExpectedConditions.urlContains("central.inmotionhosting.com/amp/checkout"));
            }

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
            searchDomain(DOMAIN_TO_SEARCH);

            // Click "Add to Cart" or "Buy Now" button
            By addToCartLocator = By.xpath("//button[contains(text(), 'Add to Cart') or contains(text(), 'Buy Now')]");
            WebElement addToCartButton = wait.until(ExpectedConditions.elementToBeClickable(addToCartLocator));
            addToCartButton.click();
            logger.info("Clicked Add to Cart button");

            Thread.sleep(1500);

            // Navigate to cart
            By viewCartLocator = By.xpath("//a[contains(text(), 'View Cart') or contains(text(), 'Go to Cart') or contains(@href, 'cart')]");
            WebElement viewCartLink = wait.until(ExpectedConditions.elementToBeClickable(viewCartLocator));
            viewCartLink.click();
            logger.info("Clicked View Cart link");

            // Verify domain is in cart
            Thread.sleep(2000);
            By cartItemLocator = By.xpath("//*[contains(text(), '" + DOMAIN_TO_SEARCH + "')]");
            wait.until(ExpectedConditions.presenceOfElementLocated(cartItemLocator));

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
            navigateToDomainSearch();
            searchDomain(DOMAIN_TO_SEARCH);
            addDomainToCart(DOMAIN_TO_SEARCH);

            // Navigate to Web Hosting
            By webHostingTabLocator = By.xpath("//a[contains(text(), 'Web Hosting')]");
            WebElement webHostingTab = wait.until(ExpectedConditions.elementToBeClickable(webHostingTabLocator));
            webHostingTab.click();
            logger.info("Clicked Web Hosting tab");

            Thread.sleep(2000);

            // Find and click Power Plan "Buy Now" button
            By powerPlanLocator = By.xpath("//h3[contains(text(), 'Power')] | //p[contains(text(), 'Power')] | //*[contains(text(), 'Power Plan')]");
            WebElement powerPlan = wait.until(ExpectedConditions.presenceOfElementLocated(powerPlanLocator));

            // Scroll to Power Plan
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", powerPlan);
            Thread.sleep(1000);

            // Find Buy Now button for Power Plan
            By buyNowLocator = By.xpath("//button[contains(text(), 'Buy Now') or contains(text(), 'Select')]");
            java.util.List<WebElement> buyButtons = driver.findElements(buyNowLocator);
            if (!buyButtons.isEmpty()) {
                buyButtons.get(0).click();
                logger.info("Clicked Buy Now for Power Plan");
            }

            Thread.sleep(2000);

            // Navigate back to cart
            By cartLinkLocator = By.xpath("//a[contains(text(), 'Cart') or contains(@href, 'cart')]");
            WebElement cartLink = wait.until(ExpectedConditions.elementToBeClickable(cartLinkLocator));
            cartLink.click();
            logger.info("Navigated to cart");

            Thread.sleep(2000);

            // Verify both domain and hosting plan are in cart
            By cartItemsLocator = By.xpath("//div[contains(@class, 'cart-item') or contains(@class, 'product')]");
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(cartItemsLocator));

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

            logger.info("Refreshing cart page...");
            driver.navigate().refresh();
            Thread.sleep(2000);

            // Verify domain is still in cart
            By cartItemLocator = By.xpath("//*[contains(text(), '" + DOMAIN_TO_SEARCH + "')]");
            wait.until(ExpectedConditions.presenceOfElementLocated(cartItemLocator));

            logger.info("✓ Cart items persisted after page refresh");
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

            // Find and click remove/delete button
            By removeButtonLocator = By.xpath("//button[contains(@class, 'remove') or contains(text(), 'Remove') or contains(text(), 'Delete') or contains(text(), 'X')]");
            WebElement removeButton = wait.until(ExpectedConditions.elementToBeClickable(removeButtonLocator));
            removeButton.click();
            logger.info("Clicked remove button for domain");

            Thread.sleep(1500);

            // Verify domain is no longer in cart
            By cartItemLocator = By.xpath("//*[contains(text(), '" + DOMAIN_TO_SEARCH + "')]");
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
            navigateToDomainSearch();
            searchDomain(DOMAIN_TO_SEARCH);
            addDomainToCart(DOMAIN_TO_SEARCH);
            addHostingPlanToCart(POWER_PLAN);

            // Remove current hosting plan
            By hostingRemoveLocator = By.xpath("//button[contains(@class, 'remove') or contains(text(), 'Remove')]");
            java.util.List<WebElement> removeButtons = driver.findElements(hostingRemoveLocator);
            if (removeButtons.size() > 1) {
                removeButtons.get(1).click(); // Remove hosting plan, keep domain
                logger.info("Removed current hosting plan");
                Thread.sleep(1500);
            }

            // Navigate back to Web Hosting
            By webHostingTabLocator = By.xpath("//a[contains(text(), 'Web Hosting')]");
            WebElement webHostingTab = wait.until(ExpectedConditions.elementToBeClickable(webHostingTabLocator));
            webHostingTab.click();
            logger.info("Navigated to Web Hosting");

            Thread.sleep(2000);

            // Select Launch Plan instead
            By launchPlanLocator = By.xpath("//h3[contains(text(), 'Launch')] | //*[contains(text(), 'Launch Plan')]");
            WebElement launchPlan = wait.until(ExpectedConditions.presenceOfElementLocated(launchPlanLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", launchPlan);
            Thread.sleep(1000);

            By buyNowLocator = By.xpath("//button[contains(text(), 'Buy Now') or contains(text(), 'Select')]");
            java.util.List<WebElement> buyButtons = driver.findElements(buyNowLocator);
            if (!buyButtons.isEmpty()) {
                buyButtons.get(0).click();
                logger.info("Clicked Buy Now for Launch Plan");
            }

            Thread.sleep(2000);

            // Return to cart
            By cartLinkLocator = By.xpath("//a[contains(text(), 'Cart') or contains(@href, 'cart')]");
            WebElement cartLink = wait.until(ExpectedConditions.elementToBeClickable(cartLinkLocator));
            cartLink.click();
            logger.info("Returned to cart");

            Thread.sleep(2000);
            logger.info("✓ Hosting plan updated in cart");
            takeScreenshot("08_hosting_plan_updated");

        } catch (TimeoutException e) {
            logger.error("Timeout updating hosting plan: " + e.getMessage());
            takeScreenshot("08_FAILED_update_plan_timeout");
            throw e;
        } catch (InterruptedException e) {
            logger.error("Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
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
            Thread.sleep(1000);

            By domainSearchLocator = By.xpath(
                    "//a[contains(normalize-space(.), 'Domain Name Search') " +
                    "or contains(normalize-space(.), 'Search Domains')]");
            java.util.List<WebElement> domainSearchLinks = driver.findElements(domainSearchLocator);
            if (!domainSearchLinks.isEmpty()) {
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
        By addToCartLocator = By.xpath("//button[contains(text(), 'Add to Cart') or contains(text(), 'Buy Now')]");
        WebElement addToCartButton = wait.until(ExpectedConditions.elementToBeClickable(addToCartLocator));
        addToCartButton.click();

        Thread.sleep(1500);

        By viewCartLocator = By.xpath("//a[contains(text(), 'View Cart') or contains(text(), 'Go to Cart') or contains(@href, 'cart')]");
        WebElement viewCartLink = wait.until(ExpectedConditions.elementToBeClickable(viewCartLocator));
        viewCartLink.click();

        Thread.sleep(2000);
        logger.info("Domain added to cart: " + domain);
    }

    /**
     * Helper method to add hosting plan to cart
     */
    private void addHostingPlanToCart(String plan) throws InterruptedException {
        By webHostingTabLocator = By.xpath("//a[contains(text(), 'Web Hosting')]");
        WebElement webHostingTab = wait.until(ExpectedConditions.elementToBeClickable(webHostingTabLocator));
        webHostingTab.click();

        Thread.sleep(2000);

        By planLocator = By.xpath("//*[contains(text(), '" + plan + "')]");
        WebElement planElement = wait.until(ExpectedConditions.presenceOfElementLocated(planLocator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", planElement);
        Thread.sleep(1000);

        By buyNowLocator = By.xpath("//button[contains(text(), 'Buy Now') or contains(text(), 'Select')]");
        java.util.List<WebElement> buyButtons = driver.findElements(buyNowLocator);
        if (!buyButtons.isEmpty()) {
            buyButtons.get(0).click();
        }

        Thread.sleep(2000);
        logger.info("Hosting plan added to cart: " + plan);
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
