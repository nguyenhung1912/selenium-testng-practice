package Bai6_Actions_Alert_Robot;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AlertTest extends Bai6_BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void openAlertsPage() {
        driver.get("https://demoqa.com/alerts");
    }

    @Test(priority = 1)
    public void demoHandleAlertAccept() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("alertButton"))).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "You clicked a button");
        alert.accept();
        wait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
    }

    @Test(priority = 2)
    public void demoHandleDelayedAlert() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("timerAlertButton"))).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "This alert appeared after 5 seconds");
        alert.accept();
        wait.until(ExpectedConditions.not(ExpectedConditions.alertIsPresent()));
    }

    @Test(priority = 3)
    public void demoHandleAlertDismiss() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("confirmButton"))).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Do you confirm action?");
        alert.dismiss();

        wait.until(ExpectedConditions.textToBe(By.id("confirmResult"), "You selected Cancel"));
        Assert.assertEquals(driver.findElement(By.id("confirmResult")).getText(), "You selected Cancel");
    }

    @Test(priority = 4)
    public void demoHandleAlertPrompt() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("promtButton"))).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Please enter your name");
        alert.sendKeys("Automation Tester");
        alert.accept();

        wait.until(ExpectedConditions.textToBe(By.id("promptResult"), "You entered Automation Tester"));
        Assert.assertEquals(driver.findElement(By.id("promptResult")).getText(), "You entered Automation Tester");
    }

    @AfterMethod(alwaysRun = true)
    public void closeRemainingAlert() {
        if (driver != null) {
            try {
                driver.switchTo().alert().dismiss();
            } catch (NoAlertPresentException ignored) {
                // Khong con alert nao dang mo
            }
        }
    }
}
