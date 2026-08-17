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
import org.openqa.selenium.StaleElementReferenceException;

/** Page object for the live checkout order summary (the site's cart representation). */
public class CartPage {
    // The live checkout renders this label as a non-heading element.
    private static final By ORDER_SUMMARY = By.xpath(
            "//*[normalize-space(.)='Order Summary']");
    private static final By DOMAIN_ENTRY = By.xpath(
            "//input[@name='domain_search_domain' or contains(translate(@placeholder, 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'domain')]");
    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "(?i)^[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$");
    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        waitForCartOrCheckoutState();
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

    /**
     * Finds the order-summary item for exactly the requested domain.  The item
     * is deliberately required to contain its own remove control; this keeps a
     * caller from accidentally operating on the hosting-plan row.
     */
    public WebElement findDomainItem(String domainName) {
        String expected = domainName.trim().toLowerCase(Locale.ROOT);
        for (WebElement textMatch : summary().findElements(By.xpath(".//*"))) {
            if (!textMatch.isDisplayed()
                    || !textMatch.getText().trim().toLowerCase(Locale.ROOT).equals(expected)) {
                continue;
            }
            WebElement candidate = textMatch;
            for (int level = 0; level < 8 && candidate != null; level++) {
                if (containsExactDomain(candidate, expected) && findRemoveControl(candidate) != null) {
                    return candidate;
                }
                candidate = parentOf(candidate);
            }
        }
        throw new IllegalStateException("No removable order-summary item found for domain: " + domainName);
    }

    /** Clicks only the remove/delete control belonging to the requested domain item. */
    public void removeDomain(String domainName) {
        WebElement item = findDomainItem(domainName);
        WebElement removeControl = findRemoveControl(item);
        if (removeControl == null) {
            throw new IllegalStateException("No domain-specific remove control found for domain: " + domainName);
        }
        wait.until(ExpectedConditions.elementToBeClickable(removeControl)).click();
    }

    /** Waits for the exact domain text to disappear from the order summary. */
    public void waitForDomainRemoval(String domainName) {
        String expected = domainName.trim().toLowerCase(Locale.ROOT);
        wait.until(d -> !isExactDomainVisible(expected));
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

    private boolean isExactDomainVisible(String expected) {
        try {
            return findExactVisibleElement(expected) != null;
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    private boolean containsExactDomain(WebElement scope, String expected) {
        for (WebElement element : scope.findElements(By.xpath(".//*"))) {
            if (element.isDisplayed()
                    && element.getText().trim().toLowerCase(Locale.ROOT).equals(expected)) {
                return true;
            }
        }
        return scope.getText().trim().toLowerCase(Locale.ROOT).equals(expected);
    }

    private WebElement parentOf(WebElement element) {
        List<WebElement> parents = element.findElements(By.xpath(".."));
        return parents.isEmpty() ? null : parents.get(0);
    }

    /** Finds a semantic remove control, or an icon button, within one item only. */
    private WebElement findRemoveControl(WebElement item) {
        List<WebElement> controls = item.findElements(By.xpath(
                ".//*[self::button or self::a or @role='button']"));
        for (WebElement control : controls) {
            if (hasRemovalMetadata(control)) {
                return control;
            }
        }
        return null;
    }

    /** Reads semantic metadata from the clickable control and its icon. */
    private boolean hasRemovalMetadata(WebElement control) {
        StringBuilder metadata = new StringBuilder();
        List<WebElement> nodes = new ArrayList<>();
        nodes.add(control);
        nodes.addAll(control.findElements(By.xpath(".//*")));
        for (WebElement node : nodes) {
            metadata.append(' ').append(node.getAttribute("aria-label"))
                    .append(' ').append(node.getAttribute("title"))
                    .append(' ').append(node.getAttribute("data-testid"))
                    .append(' ').append(node.getAttribute("data-action"))
                    .append(' ').append(node.getAttribute("name"))
                    .append(' ').append(node.getAttribute("class"))
                    .append(' ').append(node.getText());
        }
        String value = metadata.toString().toLowerCase(Locale.ROOT);
        return value.contains("remove") || value.contains("delete") || value.contains("trash");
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
