package Bai10_DemoWebShop_Project.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Page Object cho trang Danh sach yeu thich (/wishlist). */
public class DwsWishlistPage extends BasePage {

    private final By pageTitle = By.cssSelector("div.page-title h1");
    private final By rows = By.cssSelector("tr.cart-item-row");
    private final By productNames = By.cssSelector("tr.cart-item-row td.product a");
    private final By updateWishlistBtn = By.name("updatecart");
    private final By addToCartBtn = By.name("addtocartbutton");
    private final By emptyContent = By.cssSelector("div.wishlist-content");

    public DwsWishlistPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(pageTitle);
    }

    public int getRowCount() {
        return driver.findElements(rows).size();
    }

    public List<String> getProductNames() {
        return getTexts(productNames);
    }

    public int getItemQuantity(String productName) {
        return Integer.parseInt(findRow(productName)
                .findElement(By.cssSelector("input.qty-input")).getDomProperty("value"));
    }

    public DwsWishlistPage updateItemQuantity(String productName, int newQty) {
        WebElement row = findRow(productName);
        WebElement qtyInput = row.findElement(By.cssSelector("input.qty-input"));
        qtyInput.clear();
        qtyInput.sendKeys(String.valueOf(newQty));
        click(updateWishlistBtn);
        wait.until(ExpectedConditions.stalenessOf(row));
        waitUntilLoaded();
        return this;
    }

    public DwsCartPage moveItemToCart(String productName) {
        WebElement row = findRow(productName);
        WebElement cb = row.findElement(By.cssSelector("input[name='addtocart']"));
        if (!cb.isSelected()) {
            cb.click();
        }
        click(addToCartBtn);
        DwsCartPage cart = new DwsCartPage(driver, timeout);
        cart.waitUntilLoaded();
        return cart;
    }

    public DwsWishlistPage removeItem(String productName) {
        WebElement row = findRow(productName);
        WebElement cb = row.findElement(By.cssSelector("input[name='removefromcart']"));
        if (!cb.isSelected()) {
            cb.click();
        }
        click(updateWishlistBtn);
        wait.until(ExpectedConditions.stalenessOf(row));
        waitUntilLoaded();
        return this;
    }

    public boolean isWishlistEmpty() {
        return getRowCount() == 0 && getText(emptyContent).contains("The wishlist is empty!");
    }

    private WebElement findRow(String productName) {
        for (WebElement row : driver.findElements(rows)) {
            String name = row.findElement(By.cssSelector("td.product a")).getText().trim();
            if (name.equalsIgnoreCase(productName.trim())) {
                return row;
            }
        }
        throw new IllegalStateException("Khong tim thay san pham trong Wishlist: " + productName);
    }
}
