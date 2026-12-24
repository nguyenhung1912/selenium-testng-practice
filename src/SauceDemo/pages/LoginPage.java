package SauceDemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.id("user-name");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");

    public LoginPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl);
        waitForPageLoaded();
        waitVisible(USERNAME_INPUT);
        return this;
    }

    public InventoryPage login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
        InventoryPage inventoryPage = new InventoryPage(driver, timeout);
        inventoryPage.waitUntilLoaded();
        return inventoryPage;
    }
}
