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
 * Page Object Model for Cart Page
 *
 * This class encapsulates all page elements and actions for cart functionality
 */
public class CartPage {

    private static final Logger logger = LoggerFactory.getLogger(CartPage.class);
    private WebDriver driver;
    private WebDriverWait wait;
    private static final long WAIT_TIMEOUT = 15;

    // Page Elements
    @FindBy(xpath = "//div[contains(@class, 'cart-item') or contains(@class, 'product')]")
    private List<WebElement> cartItems;

    @FindBy(xpath = "//button[contains(@class, 'remove') or contains(text(), 'Remove') or contains(text(), 'Delete')]")
    private List<WebElement> removeButtons;

    @FindBy(xpath = "//*[contains(@class, 'total') or contains(text(), 'Total')]")
    private WebElement totalPrice;

    @FindBy(xpath = "//a[contains(text(), 'Domains')]")
    private WebElement domainsTab;

    @FindBy(xpath = "//a[contains(text(), 'Web Hosting')]")
    private WebElement webHostingTab;

    // Constructor
    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));
        PageFactory.initElements(driver, this);
        waitForPageLoad();
        logger.info("CartPage initialized");
    }

    /**
     * Wait for cart page to load
     */
    private void waitForPageLoad() {
        logger.info("Waiting for Cart page to load...");
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[contains(@class, 'cart')]")
            ));
            logger.info("✓ Cart page loaded");
        } catch (Exception e) {
            logger.warn("Timeout waiting for cart page: " + e.getMessage());
        }
    }

    /**
     * Check if cart is empty
     */
    public boolean isCartEmpty() {
        try {
            cartItems = driver.findElements(By.xpath("//div[contains(@class, 'cart-item')]"));
            boolean isEmpty = cartItems.isEmpty();
            logger.info("Cart empty check: " + (isEmpty ? "EMPTY" : "NOT EMPTY"));
            return isEmpty;
        } catch (Exception e) {
            logger.error("Error checking if cart is empty: " + e.getMessage());
            return true;
        }
    }

    /**
     * Get number of items in cart
     */
    public int getCartItemCount() {
        try {
            cartItems = driver.findElements(By.xpath("//div[contains(@class, 'cart-item') or contains(@class, 'product')]"));
            int count = cartItems.size();
            logger.info("Cart item count: " + count);
            return count;
        } catch (Exception e) {
            logger.error("Error getting cart item count: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Verify domain is in cart
     */
    public boolean isDomainInCart(String domainName) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), '" + domainName + "')]")
            ));
            logger.info("✓ Domain found in cart: " + domainName);
            return true;
        } catch (Exception e) {
            logger.error("Domain not found in cart: " + domainName + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Verify hosting plan is in cart
     */
    public boolean isHostingPlanInCart(String planName) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(), '" + planName + "')]")
            ));
            logger.info("✓ Hosting plan found in cart: " + planName);
            return true;
        } catch (Exception e) {
            logger.error("Hosting plan not found in cart: " + planName + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Get item price from cart
     */
    public String getItemPrice(String itemName) {
        try {
            WebElement item = driver.findElement(By.xpath("//*[contains(text(), '" + itemName + "')]"));
            WebElement priceElement = item.findElement(By.xpath(".//*[contains(text(), '$')]"));
            String price = priceElement.getText();
            logger.info("Price for " + itemName + ": " + price);
            return price;
        } catch (Exception e) {
            logger.error("Failed to get price for item: " + itemName + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * Get total cart price
     */
    public String getTotalPrice() {
        try {
            wait.until(ExpectedConditions.visibilityOf(totalPrice));
            String total = totalPrice.getText();
            logger.info("Total price: " + total);
            return total;
        } catch (Exception e) {
            logger.warn("Failed to get total price: " + e.getMessage());
            return null;
        }
    }

    /**
     * Remove item from cart
     */
    public void removeItemFromCart(String itemName) throws InterruptedException {
        logger.info("Attempting to remove item from cart: " + itemName);
        try {
            WebElement item = driver.findElement(By.xpath("//*[contains(text(), '" + itemName + "')]"));

            // Scroll to item
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", item);
            Thread.sleep(500);

            // Find remove button for this item
            WebElement removeButton = item.findElement(
                    By.xpath(".//button[contains(@class, 'remove') or contains(text(), 'Remove') or contains(text(), 'Delete') or contains(text(), 'X')]")
            );

            removeButton.click();
            logger.info("Clicked remove button for: " + itemName);
            Thread.sleep(1500);
            logger.info("✓ Item removed: " + itemName);

        } catch (Exception e) {
            logger.error("Failed to remove item: " + itemName + " - " + e.getMessage());
            throw new RuntimeException("Failed to remove item from cart", e);
        }
    }

    /**
     * Remove item by index
     */
    public void removeItemByIndex(int index) throws InterruptedException {
        logger.info("Attempting to remove item at index: " + index);
        try {
            removeButtons = driver.findElements(
                    By.xpath("//button[contains(@class, 'remove') or contains(text(), 'Remove') or contains(text(), 'Delete')]")
            );

            if (index < removeButtons.size()) {
                removeButtons.get(index).click();
                logger.info("Clicked remove button at index: " + index);
                Thread.sleep(1500);
                logger.info("✓ Item removed at index: " + index);
            } else {
                logger.warn("Remove button index out of range: " + index);
            }
        } catch (Exception e) {
            logger.error("Failed to remove item at index: " + index + " - " + e.getMessage());
            throw new RuntimeException("Failed to remove item from cart", e);
        }
    }

    /**
     * Refresh cart page
     */
    public void refreshCart() throws InterruptedException {
        logger.info("Refreshing cart page");
        driver.navigate().refresh();
        Thread.sleep(2000);
        logger.info("✓ Cart page refreshed");
    }

    /**
     * Navigate to Web Hosting page
     */
    public WebHostingPage navigateToWebHosting() {
        logger.info("Navigating to Web Hosting page");
        wait.until(ExpectedConditions.elementToBeClickable(webHostingTab));
        webHostingTab.click();
        return new WebHostingPage(driver);
    }

    /**
     * Navigate to Domains page
     */
    public void navigateToDomains() {
        logger.info("Navigating to Domains page");
        wait.until(ExpectedConditions.elementToBeClickable(domainsTab));
        domainsTab.click();
    }

    /**
     * Get all cart item text content
     */
    public List<String> getAllCartItemTexts() {
        logger.info("Getting all cart item texts");
        try {
            cartItems = driver.findElements(By.xpath("//div[contains(@class, 'cart-item') or contains(@class, 'product')]"));
            java.util.List<String> itemTexts = new java.util.ArrayList<>();
            for (WebElement item : cartItems) {
                itemTexts.add(item.getText());
            }
            logger.info("Cart items: " + itemTexts.size());
            return itemTexts;
        } catch (Exception e) {
            logger.error("Failed to get cart item texts: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Update quantity of an item (if supported)
     */
    public void updateItemQuantity(String itemName, int quantity) throws InterruptedException {
        logger.info("Updating quantity for item: " + itemName + " to: " + quantity);
        try {
            WebElement item = driver.findElement(By.xpath("//*[contains(text(), '" + itemName + "')]"));
            WebElement quantityInput = item.findElement(By.xpath(".//input[@type='number' or @class='quantity']"));

            quantityInput.clear();
            quantityInput.sendKeys(String.valueOf(quantity));
            Thread.sleep(1000);
            logger.info("✓ Quantity updated");

        } catch (Exception e) {
            logger.warn("Failed to update quantity: " + e.getMessage());
        }
    }
}