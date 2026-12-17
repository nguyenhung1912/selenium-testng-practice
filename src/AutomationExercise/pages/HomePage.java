package AutomationExercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object cho Trang chu (Home Page) va thanh dieu huong chung cua AutomationExercise.
 */
public class HomePage extends AutomationExercisePage {

    private static final By LOGO = By.cssSelector("div.logo img");
    private static final By SLIDER = By.id("slider-carousel");
    private static final By SIGNUP_LOGIN_LINK = By.cssSelector("a[href='/login']");
    private static final By PRODUCTS_LINK = By.cssSelector("a[href='/products']");
    private static final By LOGOUT_LINK = By.cssSelector("a[href='/logout']");
    private static final By DELETE_ACCOUNT_LINK = By.cssSelector("a[href='/delete_account']");
    private static final By LOGGED_IN_TEXT = By.xpath("//a[contains(., 'Logged in as')]");

    public HomePage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public HomePage open(String baseUrl) {
        driver.get(baseUrl);
        waitForPageLoaded();
        dismissConsentAndAds();
        return this;
    }

    public boolean isHomePageVisible() {
        return waitIsDisplayed(LOGO, timeout) && waitIsDisplayed(SLIDER, timeout);
    }

    public LoginSignupPage clickSignupLogin() {
        dismissConsentAndAds();
        click(SIGNUP_LOGIN_LINK);
        handleVignetteRedirect("/login");
        LoginSignupPage page = new LoginSignupPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public ProductsPage clickProducts() {
        dismissConsentAndAds();
        click(PRODUCTS_LINK);
        handleVignetteRedirect("/products");
        ProductsPage page = new ProductsPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public boolean isLoggedIn() {
        return waitIsDisplayed(LOGGED_IN_TEXT, 10);
    }

    public String getLoggedInText() {
        return getText(LOGGED_IN_TEXT);
    }

    public LoginSignupPage clickLogout() {
        dismissConsentAndAds();
        click(LOGOUT_LINK);
        handleVignetteRedirect("/login");
        LoginSignupPage page = new LoginSignupPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public SignupAccountPage clickDeleteAccount() {
        dismissConsentAndAds();
        click(DELETE_ACCOUNT_LINK);
        handleVignetteRedirect("/delete_account");
        return new SignupAccountPage(driver, timeout);
    }
}
