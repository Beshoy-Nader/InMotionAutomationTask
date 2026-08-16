package com.inmotionhosting.automation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.JavascriptExecutor;
import java.time.Duration;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page Object Model for Web Hosting Page
 *
 * This class encapsulates all page elements and actions for hosting plans
 */
public class WebHostingPage {

    private static final Logger logger = LoggerFactory.getLogger(WebHostingPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private static final long WAIT_TIMEOUT = 15;

    // Page Elements
    @FindBy(xpath = "//h3[contains(text(), 'Power')]")
    private WebElement powerPlanHeader;

    @FindBy(xpath = "//h3[contains(text(), 'Launch')]")
    private WebElement launchPlanHeader;

    @FindBy(xpath = "//h3[contains(text(), 'Pro')]")
    private WebElement proPlanHeader;

    @FindBy(xpath = "//button[contains(text(), 'Buy Now') or contains(text(), 'Select')]")
    private List<WebElement> buyNowButtons;

    // Constructor
    public WebHostingPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));
        PageFactory.initElements(driver, this);
        waitForPageLoad();
        logger.info("WebHostingPage initialized");
    }

    /**
     * Wait for web hosting page to load
     */
    private void waitForPageLoad() {
        logger.info("Waiting for Web Hosting page to load...");
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//h3[contains(text(), 'Power')] | //h3[contains(text(), 'Launch')]")
            ));
            logger.info("✓ Web Hosting page loaded");
        } catch (Exception e) {
            logger.error("Timeout waiting for Web Hosting page: " + e.getMessage());
            throw new RuntimeException("Web Hosting page failed to load", e);
        }
    }

    /**
     * Get Power Plan element
     */
    public WebElement getPowerPlan() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//h3[contains(text(), 'Power')]")));
            return powerPlanHeader;
        } catch (Exception e) {
            logger.error("Failed to find Power Plan: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get Launch Plan element
     */
    public WebElement getLaunchPlan() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//h3[contains(text(), 'Launch')]")));
            return launchPlanHeader;
        } catch (Exception e) {
            logger.error("Failed to find Launch Plan: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get Pro Plan element
     */
    public WebElement getProPlan() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//h3[contains(text(), 'Pro')]")));
            return proPlanHeader;
        } catch (Exception e) {
            logger.error("Failed to find Pro Plan: " + e.getMessage());
            return null;
        }
    }

    /**
     * Check if plan is visible
     */
    public boolean isPlanVisible(String planName) {
        try {
            WebElement plan = driver.findElement(By.xpath("//h3[contains(text(), '" + planName + "')]"));
            boolean isVisible = plan.isDisplayed();
            logger.info(planName + " visibility: " + (isVisible ? "VISIBLE" : "NOT VISIBLE"));
            return isVisible;
        } catch (Exception e) {
            logger.error("Failed to check visibility for: " + planName + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Get plan price
     */
    public String getPlanPrice(String planName) {
        try {
            WebElement plan = driver.findElement(By.xpath("//h3[contains(text(), '" + planName + "')]"));
            WebElement container = plan.findElement(By.xpath("./ancestor::div[contains(@class, 'plan')]"));
            WebElement price = container.findElement(By.xpath(".//*[contains(text(), '$')]"));
            String priceText = price.getText();
            logger.info(planName + " price: " + priceText);
            return priceText;
        } catch (Exception e) {
            logger.error("Failed to get price for: " + planName + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * Scroll to plan
     */
    public void scrollToPlan(String planName) throws InterruptedException {
        logger.info("Scrolling to plan: " + planName);
        try {
            WebElement plan = driver.findElement(By.xpath("//h3[contains(text(), '" + planName + "')]"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", plan);
            Thread.sleep(1000);
            logger.info("✓ Scrolled to: " + planName);
        } catch (Exception e) {
            logger.error("Failed to scroll to plan: " + planName + " - " + e.getMessage());
            throw new RuntimeException("Failed to scroll to plan", e);
        }
    }

    /**
     * Click Buy Now for a specific plan
     */
    public void clickBuyNowForPlan(String planName) throws InterruptedException {
        logger.info("Clicking Buy Now for plan: " + planName);
        try {
            scrollToPlan(planName);

            WebElement plan = driver.findElement(By.xpath("//h3[contains(text(), '" + planName + "')]"));
            WebElement container = plan.findElement(By.xpath("./ancestor::div[contains(@class, 'plan') or contains(@class, 'pricing-card')]"));

            // Find Buy Now button within this plan container
            WebElement buyButton = container.findElement(
                    By.xpath(".//button[contains(text(), 'Buy Now') or contains(text(), 'Select')]")
            );

            buyButton.click();
            logger.info("✓ Clicked Buy Now for: " + planName);
            Thread.sleep(2000);

        } catch (Exception e) {
            logger.error("Failed to click Buy Now for: " + planName + " - " + e.getMessage());

            // Fallback: try clicking by index
            try {
                buyNowButtons = driver.findElements(By.xpath("//button[contains(text(), 'Buy Now') or contains(text(), 'Select')]"));
                if (!buyNowButtons.isEmpty()) {
                    buyNowButtons.get(0).click();
                    logger.info("✓ Clicked Buy Now (fallback method)");
                    Thread.sleep(2000);
                }
            } catch (Exception e2) {
                logger.error("Fallback also failed: " + e2.getMessage());
                throw new RuntimeException("Failed to click Buy Now for plan: " + planName, e);
            }
        }
    }

    /**
     * Click Buy Now for Power Plan
     */
    public void clickBuyNowForPowerPlan() throws InterruptedException {
        clickBuyNowForPlan("Power");
    }

    /**
     * Click Buy Now for Launch Plan
     */
    public void clickBuyNowForLaunchPlan() throws InterruptedException {
        clickBuyNowForPlan("Launch");
    }

    /**
     * Click Buy Now for Pro Plan
     */
    public void clickBuyNowForProPlan() throws InterruptedException {
        clickBuyNowForPlan("Pro");
    }

    /**
     * Get plan features
     */
    public List<String> getPlanFeatures(String planName) {
        logger.info("Getting features for plan: " + planName);
        try {
            WebElement plan = driver.findElement(By.xpath("//h3[contains(text(), '" + planName + "')]"));
            WebElement container = plan.findElement(By.xpath("./ancestor::div[contains(@class, 'plan')]"));

            List<WebElement> features = container.findElements(By.xpath(".//li | .//div[contains(@class, 'feature')]"));
            java.util.List<String> featureTexts = new java.util.ArrayList<>();

            for (WebElement feature : features) {
                String text = feature.getText();
                if (!text.isEmpty()) {
                    featureTexts.add(text);
                }
            }

            logger.info("Found " + featureTexts.size() + " features for " + planName);
            return featureTexts;

        } catch (Exception e) {
            logger.error("Failed to get features for: " + planName + " - " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Compare two plans
     */
    public void comparePlans(String plan1, String plan2) {
        logger.info("Comparing plans: " + plan1 + " vs " + plan2);
        String price1 = getPlanPrice(plan1);
        String price2 = getPlanPrice(plan2);

        List<String> features1 = getPlanFeatures(plan1);
        List<String> features2 = getPlanFeatures(plan2);

        logger.info(plan1 + " features: " + features1.size());
        logger.info(plan2 + " features: " + features2.size());
    }

    /**
     * Navigate to cart
     */
    public CartPage navigateToCart() {
        logger.info("Navigating to cart");
        try {
            WebElement cartLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(text(), 'Cart') or contains(@href, 'cart')]")
            ));
            cartLink.click();
            Thread.sleep(2000);
            return new CartPage(driver);
        } catch (Exception e) {
            logger.error("Failed to navigate to cart: " + e.getMessage());
            throw new RuntimeException("Failed to navigate to cart", e);
        }
    }
}