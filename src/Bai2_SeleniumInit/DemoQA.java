package Bai2_SeleniumInit;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.DriverManager;

/**
 * Bai 2 - Bo sung: Dieu huong den website DemoQA va in tieu de.
 */
public class DemoQA {
    public static void main(String[] args) {
        WebDriver driver = DriverManager.initDriver();
        try {
            driver.get("https://demoqa.com/");
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.not(ExpectedConditions.titleIs("")));
            System.out.println("Tieu de website la: " + driver.getTitle());
        } finally {
            DriverManager.quitDriver();
        }
    }
}
