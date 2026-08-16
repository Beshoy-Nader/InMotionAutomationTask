package com.inmotionhosting.automation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page Object Model for Domain Search Page
 *
 * This class encapsulates all page elements and actions for domain search functionality
 */
public class DomainSearchPage {

    private static final Logger logger = LoggerFactory.getLogger(DomainSearchPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private static final long WAIT_TIMEOUT = 15;

    // Page Elements
    @FindBy(name = "domain_search_domain")
    private WebElement domainSearchInput;

    @FindBy(xpath = "//button[contains(text(), 'Search') or contains(@class, 'search-btn')]")
    private WebElement searchButton;

    @FindBy(xpath = "//*[contains(text(), 'Available')]")
    private WebElement availabilityMessage;

    @FindBy(xpath = "//button[contains(text(), 'Add to Cart') or contains(text(), 'Buy Now')]")
    private WebElement addToCartButton;

    @FindBy(xpath = "//*[contains(text(), '$')]")
    private WebElement priceElement;

    @FindBy(xpath = "//*[contains(text(), 'Unavailable') or contains(text(), 'taken')]")
    private WebElement unavailableMessage;

    @FindBy(xpath = "//a[contains(text(), 'View Cart') or contains(text(), 'Go to Cart')]")
    private WebElement viewCartLink;

    // Constructor
    public DomainSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));
        PageFactory.initElements(driver, this);
        waitForPageLoad();
        logger.info("DomainSearchPage initialized");
    }

    /**
     * Wait for domain search page to load
     */
    private void waitForPageLoad() {
        logger.info("Waiting for Domain Search page to load...");
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.name("domain_search_domain")));
            logger.info("✓ Domain Search page loaded");
        } catch (Exception e) {
            logger.error("Timeout waiting for Domain Search page: " + e.getMessage());
            throw new RuntimeException("Domain Search page failed to load", e);
        }
    }

    /**
     * Enter domain name in search input
     */
    public void enterDomainName(String domainName) {
        logger.info("Entering domain name: " + domainName);
        wait.until(ExpectedConditions.visibilityOf(domainSearchInput));
        domainSearchInput.clear();
        domainSearchInput.sendKeys(domainName);
        logger.info("Domain name entered successfully");
    }

    /**
     * Click search button
     */
    public void clickSearchButton() {
        logger.info("Clicking search button");
        wait.until(ExpectedConditions.elementToBeClickable(searchButton));
        searchButton.click();
        logger.info("Search button clicked");
    }

    /**
     * Search for a domain
     */
    public void searchForDomain(String domainName) throws InterruptedException {
        logger.info("Searching for domain: " + domainName);
        enterDomainName(domainName);
        clickSearchButton();
        Thread.sleep(2000); // Wait for results to load
        logger.info("Domain search initiated");
    }

    /**
     * Verify domain is available
     */
    public boolean isDomainAvailable() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Available') or contains(@class, 'available')]")
            ));
            logger.info("✓ Domain is available");
            return true;
        } catch (Exception e) {
            logger.error("Domain availability verification failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Verify domain is unavailable
     */
    public boolean isDomainUnavailable() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), 'Unavailable') or contains(text(), 'taken') or contains(text(), 'not available')]")
            ));
            logger.info("✓ Domain is unavailable");
            return true;
        } catch (Exception e) {
            logger.error("Domain unavailability verification failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get domain price
     */
    public String getDomainPrice() {
        try {
            wait.until(ExpectedConditions.visibilityOf(priceElement));
            String price = priceElement.getText();
            logger.info("Domain price: " + price);
            return price;
        } catch (Exception e) {
            logger.error("Failed to get domain price: " + e.getMessage());
            return null;
        }
    }

    /**
     * Verify price is displayed
     */
    public boolean isPriceDisplayed() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), '$')]")));
            logger.info("✓ Price is displayed");
            return true;
        } catch (Exception e) {
            logger.error("Price verification failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Click Add to Cart button
     */
    public void clickAddToCart() {
        logger.info("Clicking Add to Cart button");
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton));
        addToCartButton.click();
        logger.info("Added to cart");
    }

    /**
     * Click View Cart link
     */
    public CartPage clickViewCart() throws InterruptedException {
        logger.info("Clicking View Cart link");
        Thread.sleep(1500);
        wait.until(ExpectedConditions.elementToBeClickable(viewCartLink));
        viewCartLink.click();
        Thread.sleep(2000);
        logger.info("Navigated to cart");
        return new CartPage(driver);
    }

    /**
     * Get unavailable domain message
     */
    public String getUnavailableMessage() {
        try {
            wait.until(ExpectedConditions.visibilityOf(unavailableMessage));
            String message = unavailableMessage.getText();
            logger.info("Unavailable message: " + message);
            return message;
        } catch (Exception e) {
            logger.error("Failed to get unavailable message: " + e.getMessage());
            return null;
        }
    }

    /**
     * Check if alternative domains are suggested
     */
    public List<WebElement> getAlternativeDomains() {
        try {
            List<WebElement> alternatives = driver.findElements(
                    By.xpath("//div[contains(@class, 'suggestion') or contains(@class, 'alternative')]")
            );
            logger.info("Found " + alternatives.size() + " alternative domain suggestions");
            return alternatives;
        } catch (Exception e) {
            logger.error("Failed to get alternative domains: " + e.getMessage());
            return null;
        }
    }
}
