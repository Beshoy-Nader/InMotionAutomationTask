package com.inmotionhosting.automation.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.interactions.Actions;
import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for common test operations
 *
 * Provides helper methods for:
 * - Screenshot capture
 * - Element interactions
 * - Wait operations
 * - JavaScript execution
 * - Browser operations
 */
public class TestUtils {

    private static final Logger logger = LoggerFactory.getLogger(TestUtils.class);
    private static final String SCREENSHOT_DIR = "test-screenshots/";
    private static final Pattern MONEY_PATTERN = Pattern.compile(
            "(?<!\\d)(\\d{1,3}(?:,\\d{3})*(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)(?!\\d)");

    /** Converts displayed currency text such as "$19.99/year" to 19.99. */
    public static BigDecimal normalizePrice(String displayedPrice) {
        if (displayedPrice == null || displayedPrice.isBlank()) {
            throw new IllegalArgumentException("Price text must not be empty");
        }
        Matcher matcher = MONEY_PATTERN.matcher(displayedPrice);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No monetary value found in: " + displayedPrice);
        }
        return new BigDecimal(matcher.group(1).replace(",", ""));
    }

    /**
     * Take screenshot and save with timestamp
     */
    public static String takeScreenshot(WebDriver driver, String testName) {
        try {
            TakesScreenshot screenshot = (TakesScreenshot) driver;
            File srcFile = screenshot.getScreenshotAs(OutputType.FILE);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS"));
            String fileName = timestamp + "_" + testName + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            File screenshotDir = new File(SCREENSHOT_DIR);
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }

            FileUtils.copyFile(srcFile, new File(filePath));
            logger.info("✓ Screenshot saved: " + filePath);
            return filePath;

        } catch (Exception e) {
            logger.error("Failed to capture screenshot: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Wait for element to be clickable and click it
     */
    public static void waitAndClick(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            element.click();
            logger.info("✓ Clicked element: " + locator);
        } catch (Exception e) {
            logger.error("Failed to click element: " + e.getMessage());
            throw new RuntimeException("Unable to click element: " + locator, e);
        }
    }

    /**
     * Wait for element to be visible and return it
     */
    public static WebElement waitForElement(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            logger.error("Timeout waiting for element: " + e.getMessage());
            throw new RuntimeException("Element not found: " + locator, e);
        }
    }

    /**
     * Wait for element to be present in DOM
     */
    public static WebElement waitForElementPresence(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            logger.error("Timeout waiting for element presence: " + e.getMessage());
            throw new RuntimeException("Element not found: " + locator, e);
        }
    }

    /**
     * Type text in input field
     */
    public static void typeText(WebDriver driver, By locator, String text) {
        try {
            WebElement element = waitForElement(driver, locator, 10);
            element.clear();
            element.sendKeys(text);
            logger.info("✓ Entered text: " + text);
        } catch (Exception e) {
            logger.error("Failed to type text: " + e.getMessage());
            throw new RuntimeException("Failed to type text in element", e);
        }
    }

    /**
     * Get text from element
     */
    public static String getText(WebDriver driver, By locator) {
        try {
            WebElement element = waitForElement(driver, locator, 10);
            String text = element.getText();
            logger.info("✓ Retrieved text: " + text);
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text: " + e.getMessage());
            return null;
        }
    }

    /**
     * Hover over element
     */
    public static void hoverOverElement(WebDriver driver, By locator) {
        try {
            WebElement element = waitForElement(driver, locator, 10);
            Actions actions = new Actions(driver);
            actions.moveToElement(element).perform();
            logger.info("✓ Hovered over element");
        } catch (Exception e) {
            logger.error("Failed to hover: " + e.getMessage());
        }
    }

    /**
     * Scroll to element
     */
    public static void scrollToElement(WebDriver driver, WebElement element) {
        try {
            JavascriptExecutor executor = (JavascriptExecutor) driver;
            executor.executeScript("arguments[0].scrollIntoView(true);", element);
            logger.info("✓ Scrolled to element");
        } catch (Exception e) {
            logger.error("Failed to scroll to element: " + e.getMessage());
        }
    }

    /**
     * Scroll to element by locator
     */
    public static void scrollToElement(WebDriver driver, By locator) {
        try {
            WebElement element = waitForElement(driver, locator, 10);
            scrollToElement(driver, element);
        } catch (Exception e) {
            logger.error("Failed to scroll to element: " + e.getMessage());
        }
    }

    /**
     * Click element using JavaScript
     */
    public static void jsClick(WebDriver driver, WebElement element) {
        try {
            JavascriptExecutor executor = (JavascriptExecutor) driver;
            executor.executeScript("arguments[0].click();", element);
            logger.info("✓ Clicked element using JavaScript");
        } catch (Exception e) {
            logger.error("Failed to JS click: " + e.getMessage());
        }
    }

    /**
     * Execute JavaScript and return result
     */
    public static Object executeJavaScript(WebDriver driver, String script, Object... args) {
        try {
            JavascriptExecutor executor = (JavascriptExecutor) driver;
            Object result = executor.executeScript(script, args);
            logger.info("✓ Executed JavaScript");
            return result;
        } catch (Exception e) {
            logger.error("Failed to execute JavaScript: " + e.getMessage());
            return null;
        }
    }

    /**
     * Wait for page to load (document ready state)
     */
    public static void waitForPageLoad(WebDriver driver) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(driver1 -> {
                JavascriptExecutor executor = (JavascriptExecutor) driver1;
                String state = (String) executor.executeScript("return document.readyState");
                return "complete".equals(state);
            });
            logger.info("✓ Page loaded completely");
        } catch (Exception e) {
            logger.warn("Timeout waiting for page load: " + e.getMessage());
        }
    }

    /**
     * Check if element is displayed
     */
    public static boolean isElementDisplayed(WebDriver driver, By locator) {
        try {
            WebElement element = driver.findElement(locator);
            boolean isDisplayed = element.isDisplayed();
            logger.info("Element display status: " + isDisplayed);
            return isDisplayed;
        } catch (Exception e) {
            logger.warn("Element not found or not displayed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Wait for element visibility to change
     */
    public static void waitForElementInvisibility(WebDriver driver, By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
            logger.info("✓ Element became invisible");
        } catch (Exception e) {
            logger.warn("Timeout waiting for element invisibility: " + e.getMessage());
        }
    }

    /**
     * Get attribute value
     */
    public static String getAttribute(WebDriver driver, By locator, String attributeName) {
        try {
            WebElement element = waitForElement(driver, locator, 10);
            String attributeValue = element.getAttribute(attributeName);
            logger.info("✓ Retrieved attribute: " + attributeName + " = " + attributeValue);
            return attributeValue;
        } catch (Exception e) {
            logger.error("Failed to get attribute: " + e.getMessage());
            return null;
        }
    }

    /**
     * Navigate to URL
     */
    public static void navigateToURL(WebDriver driver, String url) {
        try {
            driver.navigate().to(url);
            waitForPageLoad(driver);
            logger.info("✓ Navigated to: " + url);
        } catch (Exception e) {
            logger.error("Failed to navigate to URL: " + e.getMessage());
            throw new RuntimeException("Navigation failed", e);
        }
    }

    /**
     * Refresh current page
     */
    public static void refreshPage(WebDriver driver) {
        try {
            driver.navigate().refresh();
            logger.info("✓ Page refreshed");
        } catch (Exception e) {
            logger.error("Failed to refresh page: " + e.getMessage());
        }
    }

    /**
     * Get current URL
     */
    public static String getCurrentURL(WebDriver driver) {
        String url = driver.getCurrentUrl();
        logger.info("✓ Current URL: " + url);
        return url;
    }

    /**
     * Get page title
     */
    public static String getPageTitle(WebDriver driver) {
        String title = driver.getTitle();
        logger.info("✓ Page title: " + title);
        return title;
    }

    /**
     * Switch to alert and get text
     */
    public static String getAlertText(WebDriver driver) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            String alertText = wait.until(ExpectedConditions.alertIsPresent()).getText();
            logger.info("✓ Alert text: " + alertText);
            return alertText;
        } catch (Exception e) {
            logger.error("Failed to get alert text: " + e.getMessage());
            return null;
        }
    }

    /**
     * Accept alert
     */
    public static void acceptAlert(WebDriver driver) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.alertIsPresent()).accept();
            logger.info("✓ Alert accepted");
        } catch (Exception e) {
            logger.error("Failed to accept alert: " + e.getMessage());
        }
    }

    /**
     * Dismiss alert
     */
    public static void dismissAlert(WebDriver driver) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.alertIsPresent()).dismiss();
            logger.info("✓ Alert dismissed");
        } catch (Exception e) {
            logger.error("Failed to dismiss alert: " + e.getMessage());
        }
    }

    /**
     * Get element count
     */
    public static int getElementCount(WebDriver driver, By locator) {
        try {
            int count = driver.findElements(locator).size();
            logger.info("✓ Element count: " + count);
            return count;
        } catch (Exception e) {
            logger.error("Failed to get element count: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Wait for specific time (use carefully, prefer explicit waits)
     */
    public static void hardWait(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
            logger.info("✓ Waited for: " + milliseconds + " ms");
        } catch (InterruptedException e) {
            logger.error("Thread interrupted during wait: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
