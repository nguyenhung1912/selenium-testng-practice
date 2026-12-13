package Bai5_Priority_MultiSuite.suite1;

import java.time.Duration;

import org.openqa.selenium.By;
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
 * Bai 5 - Lab 2 (Suite 1): Kiem thu tim kiem, chon, them va xoa san pham tren TutorialsNinja
 * (thay Flipkart de tranh anti-bot/OTP).
 */
public class Ninja {
    private static final By PRODUCT_LINK = By.xpath("//div[@id='content']//h4/a[normalize-space()='MacBook']");
    private static final By CART_ROWS = By.cssSelector("#content .table-responsive tbody tr");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void init() {
        driver = DriverManager.initDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get("https://tutorialsninja.com/demo/");
    }

    @Test(priority = 1)
    public void searchProduct() {
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#search input[name='search']")));
        searchBox.clear();
        searchBox.sendKeys("MacBook");
        driver.findElement(By.cssSelector("#search button")).click();

        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content h1")));
        Assert.assertEquals(heading.getText(), "Search - MacBook");
        Assert.assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCT_LINK)).isDisplayed(),
                "Khong tim thay MacBook trong ket qua tim kiem.");
    }

    @Test(priority = 2, dependsOnMethods = "searchProduct")
    public void selectProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(PRODUCT_LINK)).click();

        WebElement productName = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#product-product #content h1")));
        Assert.assertEquals(productName.getText(), "MacBook", "Da chon sai san pham.");
    }

    @Test(priority = 3, dependsOnMethods = "selectProduct")
    public void addToCart() {
        WebElement quantity = wait.until(ExpectedConditions.elementToBeClickable(By.id("input-quantity")));
        quantity.clear();
        quantity.sendKeys("1");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("button-cart"))).click();

        WebElement message = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        Assert.assertTrue(message.getText().contains("Success: You have added MacBook to your shopping cart!"),
                "Chua them thanh cong MacBook vao gio hang.");

        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("cart-total"), "1 item(s)"));
        driver.findElement(By.cssSelector("#top-links a[title='Shopping Cart']")).click();
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(CART_ROWS));
        Assert.assertEquals(driver.findElements(CART_ROWS).size(), 1, "Gio hang phai co dung mot san pham.");
        Assert.assertEquals(row.findElement(By.cssSelector("td.text-left a")).getText(), "MacBook");
        Assert.assertEquals(row.findElement(By.cssSelector("input[name^='quantity[']")).getDomProperty("value"), "1");
    }

    @Test(priority = 4, dependsOnMethods = "addToCart")
    public void removeFromCart() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#content .table-responsive tbody tr button.btn-danger"))).click();

        By emptyMessage = By.cssSelector("#content > p");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(emptyMessage, "Your shopping cart is empty!"));
        wait.until(ExpectedConditions.numberOfElementsToBe(CART_ROWS, 0));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("cart-total"), "0 item(s)"));
        Assert.assertEquals(driver.findElement(emptyMessage).getText(), "Your shopping cart is empty!");
        Assert.assertTrue(driver.findElements(CART_ROWS).isEmpty(), "San pham van con trong gio hang.");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
