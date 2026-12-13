package Bai10_DemoWebShop_Project.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/** Page Object cho trang Dang nhap (/login). */
public class DwsLoginPage extends BasePage {

    private final By emailInput = By.id("Email");
    private final By passwordInput = By.id("Password");
    private final By loginBtn = By.cssSelector("input.login-button");
    private final By summaryError = By.cssSelector("div.validation-summary-errors");
    private final By emailFieldError = By.cssSelector("span.field-validation-error");

    public DwsLoginPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(emailInput);
        waitVisible(loginBtn);
    }

    public DwsLoginPage enterEmail(String email) {
        type(emailInput, email);
        return this;
    }

    public DwsLoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLogin() {
        click(loginBtn);
    }

    public DwsHomePage loginSuccess(String email, String password) {
        enterEmail(email).enterPassword(password).clickLogin();
        waitVisible(By.cssSelector("a.ico-logout"));
        return new DwsHomePage(driver, timeout);
    }

    public String getErrorMessage() {
        wait.until(d -> isDisplayed(summaryError) || isDisplayed(emailFieldError));
        if (isDisplayed(summaryError)) {
            return getText(summaryError).replace("\n", " ");
        }
        if (isDisplayed(emailFieldError)) {
            return getText(emailFieldError);
        }
        return "";
    }
}
