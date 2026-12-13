package Bai6_Actions_Alert_Robot;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ActionClass extends Bai6_BaseTest {

    private Actions actions;

    @BeforeClass(dependsOnMethods = "setupDriver")
    public void initActions() {
        actions = new Actions(driver);
    }

    @Test(priority = 1, description = "Dung Actions (click, sendKeys, Ctrl+A/C/V) dien form Text Box thay cho WebElement")
    public void testActionsTextBoxForm() {
        driver.get("https://demoqa.com/text-box");

        WebElement fullName = wait.until(ExpectedConditions.elementToBeClickable(By.id("userName")));
        WebElement email = driver.findElement(By.id("userEmail"));
        WebElement currentAddr = driver.findElement(By.id("currentAddress"));
        WebElement permanentAddr = driver.findElement(By.id("permanentAddress"));
        WebElement submitBtn = driver.findElement(By.id("submit"));

        actions.scrollToElement(fullName).scrollByAmount(0, 200)
                .click(fullName).sendKeys("Automation Tester").perform();
        actions.click(email).sendKeys("tester@demoqa.com").perform();
        actions.scrollToElement(currentAddr).scrollByAmount(0, 200)
                .click(currentAddr).sendKeys("Can Tho, Viet Nam").perform();

        actions.click(currentAddr)
                .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
                .keyDown(Keys.CONTROL).sendKeys("c").keyUp(Keys.CONTROL)
                .click(permanentAddr)
                .keyDown(Keys.CONTROL).sendKeys("v").keyUp(Keys.CONTROL)
                .perform();
        wait.until(ExpectedConditions.domPropertyToBe(permanentAddr, "value", "Can Tho, Viet Nam"));
        Assert.assertEquals(permanentAddr.getDomProperty("value"), currentAddr.getDomProperty("value"),
                "Dia chi chua duoc copy/paste chinh xac.");

        actions.scrollToElement(submitBtn).scrollByAmount(0, 200).click(submitBtn).perform();

        WebElement outName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));
        Assert.assertEquals(outName.getText(), "Name:Automation Tester");
        Assert.assertEquals(driver.findElement(By.id("email")).getText(), "Email:tester@demoqa.com");
        Assert.assertEquals(driver.findElement(By.cssSelector("p#currentAddress")).getText(),
                "Current Address :Can Tho, Viet Nam");
        Assert.assertEquals(driver.findElement(By.cssSelector("p#permanentAddress")).getText(),
                "Permananet Address :Can Tho, Viet Nam");
    }

    @Test(priority = 2, description = "Dung Actions doubleClick va contextClick (chuot phai) tren DemoQA Buttons")
    public void testActionsDoubleClickAndRightClick() {
        driver.get("https://demoqa.com/buttons");

        WebElement doubleBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("doubleClickBtn")));
        actions.scrollToElement(doubleBtn).scrollByAmount(0, 200).doubleClick(doubleBtn).perform();
        String doubleMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("doubleClickMessage"))).getText();
        System.out.println("Actions Double Click -> " + doubleMsg);
        Assert.assertEquals(doubleMsg, "You have done a double click");

        WebElement rightBtn = driver.findElement(By.id("rightClickBtn"));
        actions.contextClick(rightBtn).perform();
        String rightMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightClickMessage"))).getText();
        System.out.println("Actions Right Click -> " + rightMsg);
        Assert.assertEquals(rightMsg, "You have done a right click");
    }
}
