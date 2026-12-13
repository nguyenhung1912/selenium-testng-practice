package common;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lop co so cho tat ca Page Objects trong project, dong goi thao tac Selenium voi Explicit Wait.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final int timeout;

    protected BasePage(WebDriver driver) {
        this(driver, 15);
    }

    protected BasePage(WebDriver driver, int timeoutSeconds) {
        this.driver = driver;
        this.timeout = timeoutSeconds;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected void waitInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void waitForPageLoaded() {
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(browser ->
                "complete".equals(((JavascriptExecutor) browser).executeScript("return document.readyState")));
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void jsClick(By locator) {
        WebElement el = waitPresent(locator);
        scrollIntoView(el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        el.clear();
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    /** Danh cho input SPA (Vue/React nhu OrangeHRM) khi clear() thong thuong khong xoa het gia tri. */
    protected void setInputValue(By locator, String value) {
        WebElement el = waitClickable(locator);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
        wait.until(ExpectedConditions.domPropertyToBe(el, "value", value == null ? "" : value));
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected String getPresentText(By locator) {
        return waitPresent(locator).getText().trim();
    }

    protected String waitForNonEmptyText(By locator) {
        wait.until(d -> {
            List<WebElement> els = d.findElements(locator);
            return !els.isEmpty() && !els.get(0).getText().trim().isEmpty();
        });
        return driver.findElement(locator).getText().trim();
    }

    protected String getAttributeValue(By locator, String attributeName) {
        WebElement el = waitVisible(locator);
        return "value".equals(attributeName) ? el.getDomProperty("value") : el.getDomAttribute(attributeName);
    }

    protected boolean isDisplayed(By locator) {
        List<WebElement> els = driver.findElements(locator);
        return !els.isEmpty() && els.get(0).isDisplayed();
    }

    protected boolean waitIsDisplayed(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected List<String> getTexts(By locator) {
        List<String> result = new ArrayList<>();
        for (WebElement el : driver.findElements(locator)) {
            result.add(el.getText().trim());
        }
        return result;
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        new Select(waitVisible(locator)).selectByVisibleText(visibleText);
    }

    protected void selectByValue(By locator, String value) {
        new Select(waitVisible(locator)).selectByValue(value);
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
