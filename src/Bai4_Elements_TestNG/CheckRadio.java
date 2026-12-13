package Bai4_Elements_TestNG;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import common.DriverManager;

public class CheckRadio {
    public static void main(String[] args) {
        WebDriver driver = DriverManager.initDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        try {
            driver.get("https://demo.guru99.com/test/radio.html");

            WebElement radio1 = driver.findElement(By.id("vfb-7-1"));
            WebElement radio2 = driver.findElement(By.id("vfb-7-2"));

            radio1.click();
            System.out.println("Radio Button Option 1 Selected: " + radio1.isSelected());

            radio2.click();
            System.out.println("Radio Button Option 2 Selected: " + radio2.isSelected());

            WebElement option1 = driver.findElement(By.id("vfb-6-0"));
            option1.click();
            System.out.println(option1.isSelected() ? "Checkbox is Toggled On" : "Checkbox is Toggled Off");

            driver.get("https://demo.guru99.com/test/facebook.html");
            WebElement chkFBPersist = driver.findElement(By.id("persist_box"));
            for (int i = 0; i < 2; i++) {
                chkFBPersist.click();
                System.out.println("Facebook Persists Checkbox Status is - " + chkFBPersist.isSelected());
            }
        } finally {
            DriverManager.quitDriver();
        }
    }
}
