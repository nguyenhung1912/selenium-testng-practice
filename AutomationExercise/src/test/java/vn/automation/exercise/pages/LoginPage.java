package vn.automation.exercise.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class LoginPage extends BasePage {
    public LoginPage(WebDriver driver) { super(driver); }
    public LoginPage loaded() { visible(qa("login-button")); visible(qa("signup-button")); return this; }
    public void login(String email, String password) {
        type(qa("login-email"), email); type(qa("login-password"), password); click(qa("login-button"));
    }
    public void signup(String name, String email) {
        type(qa("signup-name"), name); type(qa("signup-email"), email); click(qa("signup-button"));
    }
    public String loginError() { return text(By.cssSelector(".login-form form p")); }
    public String signupError() { return text(By.cssSelector(".signup-form form p")); }
    public boolean fieldInvalid(String field) {
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "return !arguments[0].validity.valid", visible(qa(field))));
    }
    public String validationMessage(String field) { return visible(qa(field)).getDomProperty("validationMessage"); }
    public void waitForLogin() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[contains(.,'Logged in as')]")));
    }
}
