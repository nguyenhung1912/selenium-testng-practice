package Bai6_Actions_Alert_Robot;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class IframeTest extends Bai6_BaseTest {

    @BeforeClass(alwaysRun = true, dependsOnMethods = "setupDriver")
    public void openFramesPage() {
        driver.get("https://demoqa.com/frames");
    }

    @Test(priority = 1)
    public void testFrame1() {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("frame1"));
        WebElement heading1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("sampleHeading")));
        String text1 = heading1.getText();
        System.out.println("Noi dung ben trong Frame 1: " + text1);
        Assert.assertEquals(text1, "This is a sample page");
    }

    @Test(priority = 2)
    public void testFrame2() {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("frame2"));
        WebElement heading2 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("sampleHeading")));
        String text2 = heading2.getText();
        System.out.println("Noi dung ben trong Frame 2: " + text2);
        Assert.assertEquals(text2, "This is a sample page");
    }

    @AfterMethod(alwaysRun = true)
    public void returnToMainPage() {
        if (driver != null) {
            driver.switchTo().defaultContent();
        }
    }
}
