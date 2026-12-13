package Bai3_Locator_WebElement;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.DriverManager;

public class Bai3_Lab2_Maintenance_MyInfo {
    public static void main(String[] args) {
        WebDriver driver = DriverManager.initDriver();

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            driver.get("https://www.google.com.vn");
            driver.navigate().to("https://opensource-demo.orangehrmlive.com/");

            WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
            usernameInput.sendKeys("Admin");
            driver.findElement(By.name("password")).sendKeys("admin123");
            driver.findElement(By.cssSelector("button[type='submit']")).click();

            wait.until(ExpectedConditions.urlContains("/dashboard"));

            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Maintenance']"))).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("password"))).sendKeys("admin123");
            driver.findElement(By.cssSelector("button[type='submit']")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h6[normalize-space()='Maintenance']")));

            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='My Info']"))).click();
            wait.until(ExpectedConditions.urlContains("/viewPersonalDetails"));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("oxd-form-loader")));
            wait.until(d -> !d.findElement(By.name("firstName")).getDomProperty("value").isBlank());

            String firstName = driver.findElement(By.name("firstName")).getDomProperty("value");
            String middleName = driver.findElement(By.name("middleName")).getDomProperty("value");
            String lastName = driver.findElement(By.name("lastName")).getDomProperty("value");
            String fullName = (firstName + " " + middleName + " " + lastName).replaceAll("\\s+", " ").trim();

            WebElement empIdInput = driver.findElement(
                    By.xpath("//label[normalize-space()='Employee Id']/following::input[1]"));
            String employeeId = empIdInput.getDomProperty("value");

            System.out.println("Tieu de trang: " + driver.getTitle());
            System.out.println("Employee Full Name: " + fullName);
            System.out.println("Employee Id: " + employeeId);
        } finally {
            DriverManager.quitDriver();
        }
    }
}
