package Bai6_Actions_Alert_Robot;

import java.awt.AWTException;
import java.awt.GraphicsEnvironment;
import java.awt.Robot;
import java.awt.event.KeyEvent;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class RobotClassTest extends Bai6_BaseTest {

    @Override
    @BeforeClass(alwaysRun = true)
    public void setupDriver() {
        if (Boolean.getBoolean("headless") || GraphicsEnvironment.isHeadless()) 
            throw new SkipException("Robot can trinh duyet hien thi va dang duoc focus; hay chay khong co -Dheadless=true.");
        
        super.setupDriver();
        driver.get("https://demoqa.com/text-box");
    }

    @Test
    public void testRobotKeyPress() throws AWTException {
        WebElement userName = wait.until(ExpectedConditions.elementToBeClickable(By.id("userName")));
        userName.click();
        Assert.assertEquals(driver.switchTo().activeElement().getDomAttribute("id"), "userName");

        Robot robot = new Robot();
        robot.setAutoDelay(100);
        robot.keyPress(KeyEvent.VK_TAB);
        robot.keyRelease(KeyEvent.VK_TAB);

        wait.withMessage("Phim Tab cua Robot chua chuyen sang o Email. Can giu focus tren cua so trinh duyet.")
                .until(browser -> "userEmail".equals(browser.switchTo().activeElement().getDomAttribute("id")));
        Assert.assertEquals(driver.switchTo().activeElement().getDomAttribute("id"), "userEmail",
                "Robot phai chuyen focus tu Full Name sang Email.");
    }
}
