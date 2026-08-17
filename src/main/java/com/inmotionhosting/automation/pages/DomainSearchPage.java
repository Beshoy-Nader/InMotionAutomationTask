package com.inmotionhosting.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.util.regex.Pattern;

/** Page object for domain search results and the direct-checkout result flow. */
public class DomainSearchPage {
    private static final long WAIT_TIMEOUT = 15;
    private static final Pattern PRICE_PATTERN = Pattern.compile(".*\\$\\s*\\d.*", Pattern.DOTALL);
    private final WebDriver driver;
    private final WebDriverWait wait;
    private String lastSearchedDomain;

    public DomainSearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(WAIT_TIMEOUT));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.name("domain_search_domain")));
    }

    public void enterDomainName(String domainName) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("domain_search_domain")));
        input.clear();
        input.sendKeys(domainName);
    }

    public void clickSearchButton() {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//button[contains(normalize-space(.), 'Search') or contains(@class, 'search-btn')]"))).click();
    }

    /** Waits for a scoped result or the site's direct checkout representation. */
    public void searchForDomain(String domainName) {
        lastSearchedDomain = domainName;
        enterDomainName(domainName);
        clickSearchButton();
        wait.until(driver -> !findDomainElements(domainName).isEmpty()
                || driver.getCurrentUrl().contains("central.inmotionhosting.com/amp/checkout"));
    }

    private List<WebElement> findDomainElements(String domainName) {
        return driver.findElements(By.xpath(
                "//*[self::h1 or self::h2 or self::h3 or self::p or self::span or self::div or self::strong]"
                        + "[normalize-space(.)='" + domainName + "']"));
    }

    public String getDisplayedDomain(String domainName) {
        WebElement domain = wait.until(driver -> {
            List<WebElement> matches = findDomainElements(domainName);
            return matches.isEmpty() ? null : matches.get(0);
        });
        return domain.getText().trim();
    }

    public boolean isDomainAvailable() {
        String domain = getDisplayedDomainCandidate();
        WebElement domainElement = wait.until(driver -> {
            List<WebElement> matches = findDomainElements(domain);
            return matches.isEmpty() ? null : matches.get(0);
        });
        List<WebElement> stateScopes = domainElement.findElements(By.xpath(
                "ancestor::*[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'available') "
                        + "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'unavailable') "
                        + "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'taken')][1]"));
        if (!stateScopes.isEmpty()) {
            String text = stateScopes.get(0).getText().toLowerCase();
            return text.contains("available") && !text.contains("unavailable") && !text.contains("taken");
        }

        // The current live site may submit an available domain directly to checkout.
        // In that flow the exact domain registration row is the result representation.
        if (driver.getCurrentUrl().contains("central.inmotionhosting.com/amp/checkout")) {
            return driver.findElements(By.xpath(
                    "//*[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                            + "'abcdefghijklmnopqrstuvwxyz'), 'unavailable') "
                            + "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                            + "'abcdefghijklmnopqrstuvwxyz'), 'taken')]")).isEmpty();
        }
        return false;
    }

    private String getDisplayedDomainCandidate() {
        if (lastSearchedDomain != null && !lastSearchedDomain.isBlank()) return lastSearchedDomain;
        List<WebElement> inputs = driver.findElements(By.name("domain_search_domain"));
        if (!inputs.isEmpty()) {
            String value = inputs.get(0).getAttribute("value");
            if (value != null && !value.isBlank()) return value.trim();
        }
        return driver.findElements(By.xpath("//*[contains(@class, 'domain')]")).stream()
                .map(WebElement::getText).filter(text -> text != null && text.contains("."))
                .findFirst().orElse("");
    }

    public String getDomainPrice() {
        return getPriceAssociatedWithDomain(getDisplayedDomainCandidate());
    }

    /** Finds the price within the nearest ancestor scope containing the selected domain. */
    public String getPriceAssociatedWithDomain(String domainName) {
        WebElement domain = wait.until(driver -> {
            List<WebElement> matches = findDomainElements(domainName);
            return matches.isEmpty() ? null : matches.get(0);
        });
        List<WebElement> scopes = domain.findElements(By.xpath(
                "ancestor::*[.//*[contains(normalize-space(.), '$')]][1]"));
        for (WebElement scope : scopes) {
            for (WebElement candidate : scope.findElements(By.xpath(
                    ".//*[contains(normalize-space(.), '$')]"))) {
                String text = candidate.getText().trim();
                if (PRICE_PATTERN.matcher(text).matches()) return text;
            }
        }
        throw new IllegalStateException("No price found for domain: " + domainName);
    }

    /** Clicks the add control scoped to the selected domain result. */
    public void clickAddToCart(String domainName) {
        WebElement domain = wait.until(driver -> {
            List<WebElement> matches = findDomainElements(domainName);
            return matches.isEmpty() ? null : matches.get(0);
        });
        WebElement result = domain.findElement(By.xpath(
                "ancestor::*[.//button[contains(normalize-space(.), 'Add to Cart') "
                        + "or contains(normalize-space(.), 'Buy Now')] "
                        + "or .//a[contains(normalize-space(.), 'Add to Cart') "
                        + "or contains(normalize-space(.), 'Buy Now')]][1]"));
        result.findElement(By.xpath(
                ".//button[contains(normalize-space(.), 'Add to Cart') or contains(normalize-space(.), 'Buy Now')]"
                        + " | .//a[contains(normalize-space(.), 'Add to Cart') or contains(normalize-space(.), 'Buy Now')]")).click();
    }

    public boolean isPriceDisplayed() {
        try { return getDomainPrice() != null; }
        catch (RuntimeException e) { return false; }
    }

    public boolean isDomainUnavailable() {
        return !driver.findElements(By.xpath(
                "//*[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'unavailable') "
                        + "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'taken')]")).isEmpty();
    }

    public String getUnavailableMessage() {
        WebElement message = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                "//*[contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'unavailable') "
                        + "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', "
                        + "'abcdefghijklmnopqrstuvwxyz'), 'taken')]")));
        return message.getText().trim();
    }

    public List<WebElement> getAlternativeDomains() {
        return driver.findElements(By.xpath(
                "//*[contains(@class, 'suggestion') or contains(@class, 'alternative')][.//a or .//button]"));
    }
}
