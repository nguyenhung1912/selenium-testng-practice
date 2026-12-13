package Bai10_DemoWebShop_Project.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Page Object cho trang chi tiet san pham (Add to Cart, Add to Wishlist, Add to Compare). */
public class DwsProductPage extends BasePage {

    private final By productName = By.cssSelector("div.product-name h1");
    private final By shortDescription = By.cssSelector("div.short-description");
    private final By productPrice = By.cssSelector("div.product-price span[itemprop='price']");
    private final By qtyInput = By.cssSelector("input.qty-input");
    private final By addToCartBtn = By.cssSelector("input.add-to-cart-button");
    private final By addToWishlistBtn = By.cssSelector("input.add-to-wishlist-button");
    private final By addToCompareBtn = By.cssSelector("input.add-to-compare-list-button");
    private final By notificationContent = By.cssSelector("#bar-notification p.content");
    private final By notificationClose = By.cssSelector("#bar-notification span.close");

    public DwsProductPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(productName);
        waitVisible(addToCartBtn);
    }

    public String getProductName() {
        return getText(productName);
    }

    public String getShortDescription() {
        return isDisplayed(shortDescription) ? getText(shortDescription) : "";
    }

    public double getProductPrice() {
        String txt = getText(productPrice).replaceAll("[^0-9.]", "");
        return Double.parseDouble(txt);
    }

    public DwsProductPage setQuantity(int qty) {
        type(qtyInput, String.valueOf(qty));
        return this;
    }

    public String addToCartAndGetNotification() {
        click(addToCartBtn);
        return readAndCloseNotification();
    }

    public String addToWishlistAndGetNotification() {
        click(addToWishlistBtn);
        return readAndCloseNotification();
    }

    public DwsComparePage addToCompareList() {
        click(addToCompareBtn);
        DwsComparePage page = new DwsComparePage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    private String readAndCloseNotification() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(notificationContent));
        String msg = getText(notificationContent);
        if (isDisplayed(notificationClose)) {
            click(notificationClose);
            waitInvisible(notificationContent);
        }
        return msg;
    }
}
