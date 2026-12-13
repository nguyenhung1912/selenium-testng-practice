package Bai4_Elements_TestNG;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.edge.EdgeDriver;

public class Bai4_Lab1_2_Ajax {
    public static void main(String[] args) {
        WebDriver driver = new EdgeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        try {
            driver.get("http://demo.guru99.com/test/ajax.html");

            driver.findElement(By.id("yes")).click();
            driver.findElement(By.id("buttoncheck")).click();
            String checkResult = driver.findElement(By.className("radiobutton")).getText().trim();
            System.out.println("Lab 1: Da chon radio Yes va click Check Button -> " + checkResult);

            List<WebElement> elements = driver.findElements(By.name("name"));
            System.out.println("Lab 2 - Number of elements: " + elements.size());
            for (int i = 0; i < elements.size(); i++) {
                System.out.println("Radio button text: " + elements.get(i).getAttribute("value"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
