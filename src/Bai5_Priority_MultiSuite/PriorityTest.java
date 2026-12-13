package Bai5_Priority_MultiSuite;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import common.DriverManager;

/**
 * Bai 5 - Lab 1: Priority Test voi 4 buoc tuan tu (tim Facebook tren Wikipedia thay Google de tranh CAPTCHA).
 */
public class PriorityTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @Test(priority = 1)
    public void openBrowser() {
        driver = DriverManager.initDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        Assert.assertNotNull(driver.getWindowHandle(), "Chua mo duoc trinh duyet.");
    }

    @Test(priority = 2, dependsOnMethods = "openBrowser")
    public void launchWikipedia() {
        driver.get("https://www.wikipedia.org/");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("searchInput")));
        Assert.assertEquals(driver.getTitle(), "Wikipedia", "Chua mo dung trang Wikipedia.");
    }

    @Test(priority = 3, dependsOnMethods = "launchWikipedia")
    public void searchFacebook() {
        new Select(driver.findElement(By.id("searchLanguage"))).selectByValue("en");
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.id("searchInput")));
        searchBox.clear();
        searchBox.sendKeys("Facebook", Keys.ENTER);

        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstHeading")));
        Assert.assertEquals(heading.getText(), "Facebook", "Ket qua tim kiem khong dung.");
    }

    @Test(priority = 4, dependsOnMethods = "searchFacebook")
    public void verifyFacebookPageTitle() {
        wait.until(ExpectedConditions.titleIs("Facebook - Wikipedia"));
        String title = driver.getTitle();
        System.out.println("Page Title: " + title);
        Assert.assertEquals(title, "Facebook - Wikipedia", "Tieu de trang ket qua tim kiem khong dung.");
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
