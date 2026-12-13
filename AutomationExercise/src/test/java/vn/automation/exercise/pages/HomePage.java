package vn.automation.exercise.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import vn.automation.exercise.core.Config;

public final class HomePage extends BasePage {
    private final By loggedIn = By.xpath("//a[contains(., 'Logged in as')]");
    public HomePage(WebDriver driver) { super(driver); }
    public HomePage open() {
        driver.get(Config.baseUrl() + "/");
        return loaded();
    }
    public HomePage loaded() {
        visible(By.cssSelector("#slider"));
        return this;
    }
    public LoginPage signupLogin() {
        click(By.cssSelector("a[href='/login']"));
        return new LoginPage(driver).loaded();
    }
    public ProductsPage products() {
        click(By.cssSelector("a[href='/products']"));
        return new ProductsPage(driver).loaded("All Products");
    }
    public String loggedInName() { return visible(loggedIn).findElement(By.tagName("b")).getText(); }
    public boolean isLoggedIn() { return displayed(loggedIn); }
    public LoginPage logout() {
        click(By.cssSelector("a[href='/logout']"));
        wait.until(ExpectedConditions.urlToBe(Config.baseUrl() + "/login"));
        return new LoginPage(driver).loaded();
    }
}
