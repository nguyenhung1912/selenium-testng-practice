package Bai10_DemoWebShop_Project.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Page Object cho trang Gio hang (/cart): CRUD, Coupon, Gift Card, Terms of Service & Checkout. */
public class DwsCartPage extends BasePage {

    private final By pageTitle = By.cssSelector("div.page-title h1");
    private final By cartRows = By.cssSelector("tr.cart-item-row");
    private final By productNames = By.cssSelector("tr.cart-item-row a.product-name");
    private final By updateCartBtn = By.name("updatecart");
    private final By subTotalValue = By.cssSelector("table.cart-total tr:first-child span.product-price");
    private final By emptySummary = By.cssSelector("div.order-summary-content");

    // Coupon & Gift Card
    private final By couponInput = By.name("discountcouponcode");
    private final By applyCouponBtn = By.name("applydiscountcouponcode");
    private final By couponMessage = By.cssSelector("div.coupon-box div.message");
    private final By giftCardInput = By.name("giftcardcouponcode");
    private final By applyGiftCardBtn = By.name("applygiftcardcouponcode");
    private final By giftCardMessage = By.cssSelector("div.giftcard-box div.message");

    // Checkout & Terms of Service
    private final By termsCheckbox = By.id("termsofservice");
    private final By checkoutBtn = By.id("checkout");
    private final By termsWarningDialog = By.id("terms-of-service-warning-box");
    private final By termsDialogCloseBtn = By.cssSelector("button.ui-dialog-titlebar-close");

    public DwsCartPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(pageTitle);
    }

    public int getRowCount() {
        return driver.findElements(cartRows).size();
    }

    public List<String> getProductNames() {
        return getTexts(productNames);
    }

    public double getSubTotal() {
        String txt = getText(subTotalValue).replaceAll("[^0-9.]", "");
        return Double.parseDouble(txt);
    }

    public int getItemQuantity(String productName) {
        return Integer.parseInt(findRow(productName)
                .findElement(By.cssSelector("input.qty-input")).getDomProperty("value"));
    }

    public boolean isCartEmpty() {
        return getRowCount() == 0 && getText(emptySummary).contains("Your Shopping Cart is empty!");
    }

    public DwsCartPage updateItemQuantity(String productName, int newQty) {
        WebElement row = findRow(productName);
        WebElement qtyBox = row.findElement(By.cssSelector("input.qty-input"));
        qtyBox.clear();
        qtyBox.sendKeys(String.valueOf(newQty));
        click(updateCartBtn);
        wait.until(ExpectedConditions.stalenessOf(row));
        waitUntilLoaded();
        return this;
    }

    public DwsCartPage removeItem(String productName) {
        WebElement row = findRow(productName);
        WebElement checkbox = row.findElement(By.cssSelector("input[name='removefromcart']"));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        click(updateCartBtn);
        wait.until(ExpectedConditions.stalenessOf(row));
        waitUntilLoaded();
        return this;
    }

    public DwsCartPage removeAllItems() {
        List<WebElement> rows = driver.findElements(cartRows);
        if (rows.isEmpty()) {
            return this;
        }
        WebElement oldRow = rows.get(0);
        for (WebElement row : rows) {
            WebElement cb = row.findElement(By.cssSelector("input[name='removefromcart']"));
            if (!cb.isSelected()) {
                cb.click();
            }
        }
        click(updateCartBtn);
        wait.until(ExpectedConditions.stalenessOf(oldRow));
        waitUntilLoaded();
        return this;
    }

    public String applyCouponAndGetMessage(String code) {
        type(couponInput, code);
        click(applyCouponBtn);
        return getText(couponMessage);
    }

    public String applyGiftCardAndGetMessage(String code) {
        type(giftCardInput, code);
        click(applyGiftCardBtn);
        return getText(giftCardMessage);
    }

    public String clickCheckoutWithoutTermsAndGetWarning() {
        WebElement cb = waitClickable(termsCheckbox);
        if (cb.isSelected()) {
            cb.click();
        }
        click(checkoutBtn);
        String msg = getText(termsWarningDialog);
        if (isDisplayed(termsDialogCloseBtn)) {
            click(termsDialogCloseBtn);
            waitInvisible(termsWarningDialog);
        }
        return msg;
    }

    public DwsCheckoutPage agreeTermsAndCheckout() {
        WebElement cb = waitClickable(termsCheckbox);
        if (!cb.isSelected()) {
            cb.click();
        }
        click(checkoutBtn);
        DwsCheckoutPage checkout = new DwsCheckoutPage(driver, timeout);
        checkout.waitUntilLoaded();
        return checkout;
    }

    private WebElement findRow(String productName) {
        for (WebElement row : driver.findElements(cartRows)) {
            String name = row.findElement(By.cssSelector("a.product-name")).getText().trim();
            if (name.equalsIgnoreCase(productName.trim())) {
                return row;
            }
        }
        throw new IllegalStateException("Khong tim thay san pham trong gio DemoWebShop: " + productName);
    }
}
