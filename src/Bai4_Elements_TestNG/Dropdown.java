package Bai4_Elements_TestNG;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.DriverManager;

/**
 * Bai 4 - Lab 3: Xu ly Dropdown don (newtours) va Multiple Select (jsbin).
 * Luu y: trang techydevs.com/.../trizen trong de PDF da ngung hoat dong.
 */
public class Dropdown {
    public static void main(String[] args) {
        WebDriver driver = DriverManager.initDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            driver.get("https://demo.guru99.com/test/newtours/register.php");

            Select drpCountry = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("country"))));
            drpCountry.selectByVisibleText("ANTARCTICA");
            System.out.println("Country selected: " + drpCountry.getFirstSelectedOption().getText());

            driver.get("http://jsbin.com/osebed/2");
            try {
                Select fruits = new Select(new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.presenceOfElementLocated(By.id("fruits"))));
                fruits.selectByVisibleText("Banana");
                fruits.selectByIndex(1);
                System.out.println("Fruits multiple select executed: " + fruits.getAllSelectedOptions().size() + " options");
            } catch (Exception ex) {
                System.out.println("Trang jsbin bi chan boi Cloudflare verification, da bo qua phan multiple select");
            }
        } finally {
            DriverManager.quitDriver();
        }
    }
}
