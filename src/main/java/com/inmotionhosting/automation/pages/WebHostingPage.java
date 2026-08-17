package com.inmotionhosting.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;

/** Page object for the hosting catalogue. */
public class WebHostingPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public WebHostingPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        PageFactory.initElements(driver, this);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//*[self::h2 or self::h3][contains(normalize-space(.), 'Power')]")));
    }

    public WebElement getPowerPlan() { return findPlanHeading("Power"); }
    public WebElement getLaunchPlan() { return findPlanHeading("Launch"); }
    public WebElement getProPlan() { return findPlanHeading("Pro"); }

    public boolean isPlanVisible(String planName) {
        return !driver.findElements(By.xpath("//*[self::h2 or self::h3][contains(normalize-space(.), '"
                + planName + "')]")).isEmpty();
    }

    public String getPlanPrice(String planName) {
        WebElement heading = findPlanHeading(planName);
        WebElement card = planCard(heading);
        return card.findElement(By.xpath(".//*[contains(normalize-space(.), '$')]")).getText();
    }

    public void scrollToPlan(String planName) {
        WebElement heading = findPlanHeading(planName);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", heading);
    }

    /** Selects only the control belonging to the requested pricing card. */
    public void clickBuyNowForPlan(String planName) {
        scrollToPlan(planName);
        WebElement card = planCard(findPlanHeading(planName));
        WebElement control = card.findElement(By.xpath(
                ".//a[contains(normalize-space(.), 'Buy Now') or contains(normalize-space(.), 'Select Plan') or normalize-space(.)='Select']"
                        + " | .//button[contains(normalize-space(.), 'Buy Now') or contains(normalize-space(.), 'Select Plan') or normalize-space(.)='Select']"));
        wait.until(ExpectedConditions.elementToBeClickable(control)).click();
        wait.until(d -> d.getCurrentUrl().contains("/shared-hosting")
                || d.getCurrentUrl().contains("central.inmotionhosting.com/amp/checkout"));
    }

    public void clickBuyNowForPowerPlan() { clickBuyNowForPlan("Power"); }
    public void clickBuyNowForLaunchPlan() { clickBuyNowForPlan("Launch"); }
    public void clickBuyNowForProPlan() { clickBuyNowForPlan("Pro"); }

    private WebElement findPlanHeading(String planName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//*[self::h2 or self::h3][contains(normalize-space(.), '" + planName + "')]")));
    }

    private WebElement planCard(WebElement heading) {
        return heading.findElement(By.xpath(
                "ancestor::*[.//a[contains(normalize-space(.), 'Select Plan') or contains(normalize-space(.), 'Buy Now') or normalize-space(.)='Select']"
                        + " or .//button[contains(normalize-space(.), 'Select Plan') or contains(normalize-space(.), 'Buy Now') or normalize-space(.)='Select']][1]"));
    }

    public List<String> getPlanFeatures(String planName) { return List.of(); }
    public void comparePlans(String plan1, String plan2) { getPlanPrice(plan1); getPlanPrice(plan2); }
    public CartPage navigateToCart() { return new CartPage(driver); }
}
