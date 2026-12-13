package Bai3_Locator_WebElement;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.DriverManager;

public class Bai3_Lab3_DemoQA {
    public static void main(String[] args) {
        String expectedName = "VTA Courses";
        String expectedEmail = "thuanit15@gmail.com";
        String expectedCurrentAddress = "Dong Thap";
        String expectedPermanentAddress = "Can Tho";

        WebDriver driver = DriverManager.initDriver();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.get("https://demoqa.com/");

            // Dung JS click de tranh banner quang cao tren DemoQA che khuat element
            WebElement elementsCard = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//h5[text()='Elements']")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", elementsCard);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", elementsCard);

            WebElement textBoxMenu = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//span[text()='Text Box']")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", textBoxMenu);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", textBoxMenu);

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@id='userName']")))
                    .sendKeys(expectedName);
            driver.findElement(By.xpath("//input[@id='userEmail']")).sendKeys(expectedEmail);
            driver.findElement(By.xpath("//textarea[@id='currentAddress']")).sendKeys(expectedCurrentAddress);
            driver.findElement(By.xpath("//textarea[@id='permanentAddress']")).sendKeys(expectedPermanentAddress);

            WebElement submitBtn = driver.findElement(By.xpath("//button[@id='submit']"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", submitBtn);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitBtn);

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@id='output']")));
            String nameText = driver.findElement(By.xpath("//p[@id='name']")).getText();
            String emailText = driver.findElement(By.xpath("//p[@id='email']")).getText();
            String currentAddressText = driver.findElement(By.xpath("//p[@id='currentAddress']")).getText();
            String permanentAddressText = driver.findElement(By.xpath("//p[@id='permanentAddress']")).getText();

            System.out.println("Thong tin sau khi submit:");
            System.out.println("  " + nameText);
            System.out.println("  " + emailText);
            System.out.println("  " + currentAddressText);
            System.out.println("  " + permanentAddressText);

            // Doi chieu ket qua hien thi voi du lieu da nhap
            verifyContains(nameText, expectedName, "Name");
            verifyContains(emailText, expectedEmail, "Email");
            verifyContains(currentAddressText, expectedCurrentAddress, "Current Address");
            verifyContains(permanentAddressText, expectedPermanentAddress, "Permanent Address");
            System.out.println("PASS: Tat ca 4 thong tin output khop voi du lieu dau vao.");
        } finally {
            DriverManager.quitDriver();
        }
    }

    private static void verifyContains(String actual, String expected, String fieldName) {
        if (!actual.contains(expected)) {
            throw new AssertionError("Sai " + fieldName + " | Mong doi chua: " + expected + " | Thuc te: " + actual);
        }
    }
}
