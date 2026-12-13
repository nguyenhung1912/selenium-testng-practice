package Bai7_PageObjectModel.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/**
 * Page Object trang Login OrangeHRM (tai cau truc Bai 3 Lab 1 theo POM).
 */
public class OrangeHRM_LoginPage extends BasePage {

    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginBtn = By.cssSelector("button[type='submit']");
    private final By loginTitle = By.xpath("//h5[contains(@class,'orangehrm-login-title')]");
    private final By errorMessage = By.xpath("//p[contains(@class,'oxd-alert-content-text')]");

    public OrangeHRM_LoginPage(WebDriver driver) {
        super(driver, 15);
    }

    public boolean isLoginPageDisplayed() {
        waitVisible(usernameInput);
        waitVisible(passwordInput);
        waitVisible(loginBtn);
        return getLoginTitle().equals("Login");
    }

    public String getLoginTitle() {
        return getText(loginTitle);
    }

    public OrangeHRM_DashboardPage login(String username, String password) {
        setInputValue(usernameInput, username);
        setInputValue(passwordInput, password);
        click(loginBtn);
        return new OrangeHRM_DashboardPage(driver);
    }

    public void loginExpectingFailure(String username, String password) {
        setInputValue(usernameInput, username);
        setInputValue(passwordInput, password);
        click(loginBtn);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }
}
