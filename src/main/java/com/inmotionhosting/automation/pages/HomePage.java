package com.inmotionhosting.automation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.interactions.Actions;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page Object Model for InMotion Hosting Homepage
 *
 * This class encapsulates all page elements and actions for the homepage
 */
public class HomePage {

    private static final Logger logger = LoggerFactory.getLogger(HomePage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private static final long WAIT_TIMEOUT = 15;

    // Page Elements - Top Navigation
    @FindBy(xpath = "//a[contains(text(), 'Domains')]")
    private WebElement domainsTab;

    @FindBy(xpath = "//a[contains(text(), 'Web Hosting')]")
    private WebElement webHostingTab;

    @FindBy(xpath = "//a[contains(text(), 'Domain Name Search') or contains(text(), 'Search Domains')]")
    private WebElement domainSearchLink;

    @FindBy(tagName = "body")
    private WebElement bodyElement;

    // Constructor
    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));
        PageFactory.initElements(driver, this);
        logger.info("HomePage initialized");
    }

    /**
     * Navigate to the homepage
     */
    public void navigateToHomepage(String baseUrl) {
        logger.info("Navigating to: " + baseUrl);
        driver.navigate().to(baseUrl);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        logger.info("Homepage loaded successfully");
    }

    /**
     * Verify page title contains expected text
     */
    public boolean verifyPageTitle(String expectedText) {
        String pageTitle = driver.getTitle();
        logger.info("Current page title: " + pageTitle);
        boolean titleContainsText = pageTitle.contains(expectedText);
        logger.info("Page title verification: " + (titleContainsText ? "PASSED" : "FAILED"));
        return titleContainsText;
    }

    /**
     * Verify top menu elements exist
     */
    public boolean verifyTopMenuElements() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), 'Domains')]")));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//a[contains(text(), 'Web Hosting')]")));
            logger.info("✓ Top menu elements verified");
            return true;
        } catch (Exception e) {
            logger.error("Failed to verify top menu elements: " + e.getMessage());
            return false;
        }
    }

    /**
     * Click on Domains tab
     */
    public void clickDomainsTab() {
        logger.info("Clicking Domains tab");
        wait.until(ExpectedConditions.elementToBeClickable(domainsTab));
        domainsTab.click();
    }

    /**
     * Hover over Domains tab to reveal dropdown menu
     */
    public void hoverOverDomainsTab() {
        logger.info("Hovering over Domains tab");
        wait.until(ExpectedConditions.elementToBeClickable(domainsTab));
        Actions actions = new Actions(driver);
        actions.moveToElement(domainsTab).perform();
    }

    /**
     * Click on Domain Name Search link
     */
    public void clickDomainSearchLink() {
        logger.info("Clicking Domain Name Search link");
        wait.until(ExpectedConditions.elementToBeClickable(domainSearchLink));
        domainSearchLink.click();
    }

    /**
     * Navigate to Domain Search page
     */
    public DomainSearchPage navigateToDomainSearch() {
        logger.info("Navigating to Domain Search page");
        hoverOverDomainsTab();
        try {
            Thread.sleep(1000); // Wait for dropdown menu
        } catch (InterruptedException e) {
            logger.warn("Thread interrupted while waiting for dropdown: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
        clickDomainSearchLink();
        return new DomainSearchPage(driver);
    }

    /**
     * Click on Web Hosting tab
     */
    public void clickWebHostingTab() {
        logger.info("Clicking Web Hosting tab");
        wait.until(ExpectedConditions.elementToBeClickable(webHostingTab));
        webHostingTab.click();
    }

    /**
     * Get page title
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
}