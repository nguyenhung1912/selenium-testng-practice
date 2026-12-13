package vn.automation.exercise.pages;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import vn.automation.exercise.core.Config;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.seconds("wait.seconds")));
    }
    protected By qa(String value) { return By.cssSelector("[data-qa='" + value + "']"); }
    protected WebElement visible(By by) { return wait.until(ExpectedConditions.visibilityOfElementLocated(by)); }
    protected void type(By by, String value) { WebElement field = visible(by); field.clear(); field.sendKeys(value); }
    protected void click(By by) {
        wait.until(d -> {
            try {
                WebElement element = d.findElement(by);
                if (!element.isDisplayed() || !element.isEnabled()) return false;
                ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
                element.click();
                return true;
            } catch (StaleElementReferenceException | ElementClickInterceptedException | NoSuchElementException movingLayout) {
                // No click reached the target. Re-locate while CSS/images finish moving the layout.
                return false;
            }
        });
    }
    public String text(By by) { return visible(by).getText().trim(); }
    public boolean displayed(By by) { return driver.findElements(by).stream().anyMatch(WebElement::isDisplayed); }
    protected void select(String dataQa, String value) { new Select(visible(qa(dataQa))).selectByValue(value); }
    public boolean imageLoaded(By by) {
        WebElement image = visible(by);
        return wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return arguments[0].complete && arguments[0].naturalWidth > 0", image)));
    }
}
