package Bai3_Locator_WebElement;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.DriverManager;

/**
 * Bai 3 - Lab 4: Kiem tra tim kiem tren Google va thuc hanh XPath / CSS Selector tren demo.guru99.com
 * (Thay facebook.com bang demo.guru99.com/test/login.html de tranh anti-bot va xac thuc 2 buoc).
 */
public class Bai3_Lab4_Search_Login {
    public static void main(String[] args) {
        WebDriver driver = DriverManager.initDriver();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // 1. Kiem tra chuc nang tim kiem tren Google
            String keyword = "Selenium WebDriver";
            driver.get("https://www.google.com");
            WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("q")));
            searchBox.sendKeys(keyword);
            searchBox.submit();

            wait.until(ExpectedConditions.or(
                    ExpectedConditions.titleContains("Selenium"),
                    ExpectedConditions.urlContains("Selenium")));
            String googleTitle = driver.getTitle();
            boolean searchOk = googleTitle.toLowerCase().contains("selenium")
                    || driver.getCurrentUrl().toLowerCase().contains("selenium");
            System.out.println("Tieu de Google sau khi tim kiem: " + googleTitle);
            if (!searchOk) {
                throw new AssertionError("Tim kiem that bai, khong tim thay tu khoa!");
            }

            // 2. Thuc hanh XPath & CSS Selector cho form dang nhap tren demo.guru99.com
            driver.get("https://demo.guru99.com/test/login.html");
            WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input#email")));
            emailInput.clear();
            emailInput.sendKeys("tester@example.com");

            WebElement passwordInput = driver.findElement(By.xpath("//input[@id='passwd']"));
            passwordInput.clear();
            passwordInput.sendKeys("SecurePass123");

            driver.findElement(By.cssSelector("button#SubmitLogin")).click();

            WebElement successMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3")));
            String actualLoginMsg = successMsg.getText().trim();
            System.out.println("Thong bao sau khi dang nhap: " + actualLoginMsg);
            if (!actualLoginMsg.contains("Successfully Logged in")) {
                throw new AssertionError("Dang nhap that bai hoac sai thong bao: " + actualLoginMsg);
            }
            System.out.println("PASS: Hoan thanh kiem tra Google Search va Guru99 Login.");
        } finally {
            DriverManager.quitDriver();
        }
    }
}
