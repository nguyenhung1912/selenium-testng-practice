package Bai10_DemoWebShop_Project.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Page Object cho trang So sanh san pham (/compareproducts). */
public class DwsComparePage extends BasePage {

    private final By pageTitle = By.cssSelector("div.page-title h1");
    private final By productNames = By.cssSelector("table.compare-products-table tr.product-name a");
    private final By removeButtons = By.cssSelector("table.compare-products-table input.remove-button");
    private final By clearListBtn = By.cssSelector("a.clear-list");
    private final By pageBody = By.cssSelector("div.compare-products-page div.page-body");

    public DwsComparePage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(pageTitle);
    }

    public List<String> getComparedProductNames() {
        return getTexts(productNames);
    }

    public DwsComparePage removeFirstProduct() {
        List<WebElement> buttons = driver.findElements(removeButtons);
        if (buttons.isEmpty()) {
            return this;
        }
        WebElement btn = buttons.get(0);
        btn.click();
        wait.until(ExpectedConditions.stalenessOf(btn));
        waitUntilLoaded();
        return this;
    }

    public DwsComparePage clearCompareList() {
        WebElement btn = waitClickable(clearListBtn);
        btn.click();
        wait.until(ExpectedConditions.stalenessOf(btn));
        waitUntilLoaded();
        return this;
    }

    public boolean isCompareListEmpty() {
        return getComparedProductNames().isEmpty()
                && getText(pageBody).contains("You have no items to compare.");
    }
}
