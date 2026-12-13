package Bai6_Actions_Alert_Robot;

import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PopupWindowTest extends Bai6_BaseTest {

    private String mainWindow;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "setupDriver")
    public void openWindowsPage() {
        mainWindow = driver.getWindowHandle();
        driver.get("https://demoqa.com/browser-windows");
    }

    @Test(priority = 1)
    public void testNewTab() {
        openAndVerifyWindow("tabButton");
    }

    @Test(priority = 2)
    public void testNewWindow() {
        openAndVerifyWindow("windowButton");
    }

    private void openAndVerifyWindow(String buttonId) {
        Set<String> originalWindows = driver.getWindowHandles();
        wait.until(ExpectedConditions.elementToBeClickable(By.id(buttonId))).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(originalWindows.size() + 1));

        for (String handle : driver.getWindowHandles()) {
            if (!originalWindows.contains(handle)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        Assert.assertNotEquals(driver.getWindowHandle(), mainWindow, "Chua chuyen sang cua so moi.");
        WebElement heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("sampleHeading")));
        Assert.assertEquals(heading.getText(), "This is a sample page");
    }

    @AfterMethod(alwaysRun = true)
    public void closeChildWindows() {
        if (driver != null && mainWindow != null) {
            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(mainWindow)) {
                    driver.switchTo().window(handle);
                    driver.close();
                }
            }
            driver.switchTo().window(mainWindow);
        }
    }
}
