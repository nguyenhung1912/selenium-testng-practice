package Bai5_Priority_MultiSuite.suite2;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import common.DriverManager;

/**
 * Bai 5 - Lab 2 (Suite 2): Kiem thu tim kiem, chon, them va xoa san pham tren Demo Web Shop
 * (thay Snapdeal de tranh anti-bot/OTP).
 */
public class DemoWebShop {
    private static final String PRODUCT_NAME = "14.1-inch Laptop";
    private static final By PRODUCT_LINK = By.cssSelector(".product-item .product-title a[href='/141-inch-laptop']");
    private static final By CART_ROWS = By.cssSelector("tr.cart-item-row");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void init() {
        driver = DriverManager.initDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get("https://demowebshop.tricentis.com/");
    }

    @Test(priority = 1)
    public void searchProduct() {
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.id("small-searchterms")));
        searchBox.clear();
        searchBox.sendKeys("laptop", Keys.ENTER);

        wait.until(ExpectedConditions.urlContains("/search"));
        Assert.assertEquals(driver.findElement(By.id("Q")).getDomProperty("value"), "laptop");
        WebElement product = wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCT_LINK));
        Assert.assertEquals(product.getText(), PRODUCT_NAME, "Khong tim thay dung san pham.");
    }

    @Test(priority = 2, dependsOnMethods = "searchProduct")
    public void selectProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(PRODUCT_LINK)).click();

        WebElement productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".product-name h1")));
        Assert.assertEquals(productName.getText(), PRODUCT_NAME, "Da chon sai san pham.");
    }

    @Test(priority = 3, dependsOnMethods = "selectProduct")
    public void addToCart() {
        WebElement quantity = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".add-to-cart input.qty-input")));
        quantity.clear();
        quantity.sendKeys("1");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".add-to-cart-button"))).click();

        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#bar-notification p.content")));
        Assert.assertEquals(message.getText(), "The product has been added to your shopping cart");
        driver.get("https://demowebshop.tricentis.com/cart");

        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(CART_ROWS));
        Assert.assertEquals(driver.findElements(CART_ROWS).size(), 1, "Gio hang phai co dung mot san pham.");
        Assert.assertEquals(row.findElement(By.cssSelector("a.product-name")).getText(), PRODUCT_NAME);
        Assert.assertEquals(row.findElement(By.cssSelector("input.qty-input")).getDomProperty("value"), "1");
    }

    @Test(priority = 4, dependsOnMethods = "addToCart")
    public void removeFromCart() {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(CART_ROWS));
        row.findElement(By.name("removefromcart")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.name("updatecart"))).click();

        By summary = By.cssSelector(".order-summary-content");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(summary, "Your Shopping Cart is empty!"));
        wait.until(ExpectedConditions.numberOfElementsToBe(CART_ROWS, 0));
        Assert.assertEquals(driver.findElement(summary).getText(), "Your Shopping Cart is empty!");
        Assert.assertTrue(driver.findElements(CART_ROWS).isEmpty(), "San pham van con trong gio hang.");
        Assert.assertEquals(driver.findElement(By.cssSelector("#topcartlink .cart-qty")).getText(), "(0)");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
