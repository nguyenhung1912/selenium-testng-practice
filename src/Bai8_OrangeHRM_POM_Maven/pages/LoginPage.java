package Bai8_OrangeHRM_POM_Maven.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

public class LoginPage extends BasePage {

    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginBtn = By.cssSelector("button[type='submit']");
    private final By loginTitle = By.xpath("//h5[contains(@class,'orangehrm-login-title')]");
    private final By errorMessage = By.xpath("//p[contains(@class,'oxd-alert-content-text')]");
    private final By usernameError = By.xpath(
            "//input[@name='username']/parent::div/parent::div//span[contains(@class,'oxd-input-field-error-message')]");
    private final By passwordError = By.xpath(
            "//input[@name='password']/parent::div/parent::div//span[contains(@class,'oxd-input-field-error-message')]");

    public LoginPage(WebDriver driver) {
        super(driver, 15);
    }

    public boolean isLoginPageDisplayed() {
        waitVisible(usernameInput);
        waitVisible(passwordInput);
        waitVisible(loginBtn);
        return getText(loginTitle).equals("Login");
    }

    public DashboardPage login(String username, String password) {
        setInputValue(usernameInput, username);
        setInputValue(passwordInput, password);
        click(loginBtn);
        return new DashboardPage(driver);
    }

    public void loginExpectingError(String username, String password) {
        setInputValue(usernameInput, username);
        setInputValue(passwordInput, password);
        click(loginBtn);
    }

    public void clickLogin() {
        click(loginBtn);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public String getUsernameErrorMessage() {
        return getText(usernameError);
    }

    public String getPasswordErrorMessage() {
        return getText(passwordError);
    }
}
