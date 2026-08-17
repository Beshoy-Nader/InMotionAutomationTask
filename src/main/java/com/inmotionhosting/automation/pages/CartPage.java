package com.inmotionhosting.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Page object for the live checkout order summary (the site's cart representation). */
public class CartPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//*[self::h1 or self::h2 or self::h3][normalize-space(.)='Order Summary']")));
    }

    private WebElement summary() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//*[normalize-space(.)='Order Summary']"
                        + "/ancestor::*[.//*[normalize-space(.)='Total']][1]")));
    }

    public boolean isDomainPresent(String domainName) {
        String expected = domainName.trim().toLowerCase(Locale.ROOT);
        wait.until(d -> findExactVisibleText(expected));
        return true;
    }

    public boolean isDomainInCart(String domainName) { return isDomainPresent(domainName); }

    public boolean isHostingPlanPresent(String planName) {
        wait.until(d -> findPlanItem(planName) != null);
        return true;
    }

    public boolean isHostingPlanInCart(String planName) { return isHostingPlanPresent(planName); }

    public String getItemPrice(String itemName) {
        WebElement item = findPlanItem(itemName);
        if (item == null) {
            String expected = itemName.trim().toLowerCase(Locale.ROOT);
            item = wait.until(d -> findExactVisibleElement(expected));
        }
        WebElement row = item.findElement(By.xpath(
                "ancestor::*[.//*[contains(normalize-space(.), '$')]][1]"));
        List<WebElement> prices = row.findElements(By.xpath(
                ".//*[contains(normalize-space(.), '$') and not(ancestor::del) and not(ancestor::s)]"));
        if (prices.isEmpty()) {
            throw new IllegalStateException("No current price found for order item: " + itemName);
        }
        return prices.get(prices.size() - 1).getText().trim();
    }

    public String getTotalPrice() {
        return getSummaryPrice("Total", true);
    }

    public String getSubtotalPrice() {
        return getSummaryPrice("Subtotal", true);
    }

    /** Returns the displayed savings value, or null when the checkout has no savings row. */
    public String getTotalSavingsPrice() {
        return getSummaryPrice("Total Savings", false);
    }

    private String getSummaryPrice(String label, boolean required) {
        List<WebElement> labels = summary().findElements(By.xpath(".//*[normalize-space(.)='" + label + "']"));
        if (labels.isEmpty()) {
            if (required) throw new IllegalStateException("Order summary does not expose a " + label + " value");
            return null;
        }
        List<WebElement> prices = labels.get(0).findElements(By.xpath(
                "following::*[contains(normalize-space(.), '$')][1]"));
        if (prices.isEmpty()) {
            if (required) throw new IllegalStateException("Order summary does not expose a price for " + label);
            return null;
        }
        return prices.get(0).getText().trim();
    }

    private boolean findExactVisibleText(String expected) {
        return findExactVisibleElement(expected) != null;
    }

    private WebElement findExactVisibleElement(String expected) {
        for (WebElement element : summary().findElements(By.xpath(".//*"))) {
            if (element.isDisplayed() && element.getText().trim().toLowerCase(Locale.ROOT).equals(expected)) {
                return element;
            }
        }
        return null;
    }

    /** Finds the intended Power item, allowing only the site's Power/Power Plan/Power Hosting wording. */
    private WebElement findPlanItem(String planName) {
        String expected = planName.toLowerCase(Locale.ROOT).replace(" plan", "").trim();
        for (WebElement element : summary().findElements(By.xpath(".//*"))) {
            String text = element.getText().trim().toLowerCase(Locale.ROOT);
            boolean intendedPower = expected.equals("power")
                    && (text.equals("power") || text.equals("power plan") || text.equals("power hosting"));
            if (element.isDisplayed() && (intendedPower || text.equals(planName.toLowerCase(Locale.ROOT)))) {
                return element;
            }
        }
        return null;
    }

    // Compatibility methods used by the older assessment flows.
    public boolean isCartEmpty() { return getCartItemCount() == 0; }
    public int getCartItemCount() { return summary().findElements(By.xpath(".//*[contains(normalize-space(.), '$')]")).size(); }
    public void removeItemFromCart(String itemName) { throw new UnsupportedOperationException("Removal is not exposed in the live checkout summary"); }
    public void removeItemByIndex(int index) { throw new UnsupportedOperationException("Removal is not exposed in the live checkout summary"); }
    public void refreshCart() { driver.navigate().refresh(); new CartPage(driver); }
    public WebHostingPage navigateToWebHosting() { return new WebHostingPage(driver); }
    public void navigateToDomains() { driver.navigate().to("https://www.inmotionhosting.com/domains"); }
    public List<String> getAllCartItemTexts() {
        List<String> values = new ArrayList<>();
        for (WebElement e : summary().findElements(By.xpath(".//*[contains(normalize-space(.), '$')]"))) values.add(e.getText());
        return values;
    }
    public void updateItemQuantity(String itemName, int quantity) { throw new UnsupportedOperationException("Quantity is not exposed in the live checkout summary"); }
}
