package Bai4_Elements_TestNG;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import common.DriverManager;

/**
 * Bai 4 - Lab 4: Su dung @Test cua TestNG de kiem thu tieu de website OrangeHRM.
 */
public class FirstTest {

    private static final String BASE_URL = "https://opensource-demo.orangehrmlive.com/";
    private WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        driver = DriverManager.initDriver();
    }

    @Test(description = "Kiem tra tieu de trang chu OrangeHRM bang TestNG")
    public void verifyHomepageTitle() {
        driver.navigate().to(BASE_URL);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.titleIs("OrangeHRM"));

        String expectedTitle = "OrangeHRM";
        String actualTitle = driver.getTitle();
        System.out.println("Actual Title: " + actualTitle);
        Assert.assertEquals(actualTitle, expectedTitle);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
