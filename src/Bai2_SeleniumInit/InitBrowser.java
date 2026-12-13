package Bai2_SeleniumInit;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.DriverManager;

/**
 * Bai 2 - Lab 2: Khoi tao trinh duyet, truy cap OrangeHRM va in tieu de website.
 */
public class InitBrowser {
    public static void main(String[] args) {
        WebDriver driver = DriverManager.initDriver();
        try {
            driver.get("https://opensource-demo.orangehrmlive.com/");
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.titleIs("OrangeHRM"));
            System.out.println("Tieu de website la: " + driver.getTitle());
        } finally {
            DriverManager.quitDriver();
        }
    }
}
