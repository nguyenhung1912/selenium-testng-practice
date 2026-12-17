package AutomationExercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object cho trang Signup / Login (/login).
 */
public class LoginSignupPage extends AutomationExercisePage {

    private static final By LOGIN_HEADING = By.cssSelector(".login-form h2");
    private static final By SIGNUP_HEADING = By.cssSelector(".signup-form h2");

    private static final By LOGIN_EMAIL = By.cssSelector("input[data-qa='login-email']");
    private static final By LOGIN_PASSWORD = By.cssSelector("input[data-qa='login-password']");
    private static final By LOGIN_BUTTON = By.cssSelector("button[data-qa='login-button']");
    private static final By LOGIN_ERROR = By.cssSelector(".login-form p[style*='color: red']");

    private static final By SIGNUP_NAME = By.cssSelector("input[data-qa='signup-name']");
    private static final By SIGNUP_EMAIL = By.cssSelector("input[data-qa='signup-email']");
    private static final By SIGNUP_BUTTON = By.cssSelector("button[data-qa='signup-button']");
    private static final By SIGNUP_ERROR = By.cssSelector(".signup-form p[style*='color: red']");

    public LoginSignupPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public LoginSignupPage waitUntilLoaded() {
        waitVisible(LOGIN_HEADING);
        waitVisible(SIGNUP_HEADING);
        dismissConsentAndAds();
        return this;
    }

    public boolean isLoginSectionVisible() {
        return waitIsDisplayed(LOGIN_HEADING, timeout);
    }

    public boolean isSignupSectionVisible() {
        return waitIsDisplayed(SIGNUP_HEADING, timeout);
    }

    public LoginSignupPage enterSignupInfo(String name, String email) {
        type(SIGNUP_NAME, name);
        type(SIGNUP_EMAIL, email);
        return this;
    }

    public void clickSignupButton() {
        dismissConsentAndAds();
        jsClick(SIGNUP_BUTTON);
    }

    public SignupAccountPage startSignup(String name, String email) {
        enterSignupInfo(name, email);
        clickSignupButton();
        return new SignupAccountPage(driver, timeout);
    }

    public String getSignupErrorMessage() {
        return waitIsDisplayed(SIGNUP_ERROR, 8) ? getText(SIGNUP_ERROR) : "";
    }

    public LoginSignupPage enterLoginCredentials(String email, String password) {
        type(LOGIN_EMAIL, email);
        type(LOGIN_PASSWORD, password);
        return this;
    }

    public void clickLoginButton() {
        dismissConsentAndAds();
        jsClick(LOGIN_BUTTON);
    }

    public HomePage loginExpectSuccess(String email, String password) {
        enterLoginCredentials(email, password);
        clickLoginButton();
        return new HomePage(driver, timeout);
    }

    public String getLoginErrorMessage() {
        return waitIsDisplayed(LOGIN_ERROR, 8) ? getText(LOGIN_ERROR) : "";
    }
}
