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
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Page object for the live checkout order summary (the site's cart representation). */
public class CartPage {
    private static final By ORDER_SUMMARY = By.xpath(
            "//*[self::h1 or self::h2 or self::h3][normalize-space(.)='Order Summary']");
    private static final By DOMAIN_ENTRY = By.xpath(
            "//input[@name='domain_search_domain' or contains(translate(@placeholder, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'domain')]");
    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "(?i)^[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$");
    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(ORDER_SUMMARY));
    }

    /** Waits for a meaningful checkout state, including an explicit domain-entry reset state. */
    public void waitForCartOrCheckoutState() {
        wait.until(d -> isVisible(ORDER_SUMMARY) || isVisible(DOMAIN_ENTRY));
    }

    public boolean isOrderSummaryVisible() { return isVisible(ORDER_SUMMARY); }

    public String getDomainName() {
        for (WebElement element : summary().findElements(By.xpath(".//*"))) {
            String text = element.getText().trim();
            if (element.isDisplayed() && DOMAIN_PATTERN.matcher(text).matches()) return text;
        }
        throw new IllegalStateException("Order summary does not expose a domain name");
    }

    public String getHostingPlanPrice(String planName) { return getItemPrice(planName); }

    private WebElement summary() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//*[normalize-space(.)='Order Summary']"
                        + "/ancestor::*[.//*[normalize-space(.)='Total']][1]")));
    }

    private boolean waitForSummaryAndFind(Supplier<Boolean> condition) {
        try {
            wait.until(d -> isVisible(ORDER_SUMMARY));
            return wait.until(d -> condition.get());
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean isDomainPresent(String domainName) {
        String expected = domainName.trim().toLowerCase(Locale.ROOT);
        return waitForSummaryAndFind(() -> findExactVisibleText(expected));
    }

    public boolean isDomainInCart(String domainName) { return isDomainPresent(domainName); }

    public boolean isHostingPlanPresent(String planName) {
        return waitForSummaryAndFind(() -> findPlanItem(planName) != null);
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
