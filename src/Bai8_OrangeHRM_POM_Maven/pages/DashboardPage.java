package Bai8_OrangeHRM_POM_Maven.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

public class DashboardPage extends BasePage {

    private final By dashboardHeader = By.xpath("//h6[normalize-space()='Dashboard']");
    private final By userDropdown = By.cssSelector(".oxd-userdropdown-tab");
    private final By logoutLink = By.cssSelector(".oxd-dropdown-menu a[href$='/auth/logout']");
    private final By adminMenu = By.xpath("//span[normalize-space()='Admin']");
    private final By pimMenu = By.xpath("//span[normalize-space()='PIM']");
    private final By myInfoMenu = By.xpath("//span[normalize-space()='My Info']");

    public DashboardPage(WebDriver driver) {
        super(driver, 15);
        waitVisible(dashboardHeader);
    }

    public boolean isDashboardDisplayed() {
        return getDashboardHeaderTitle().equals("Dashboard")
                && getCurrentUrl().contains("/dashboard/index");
    }

    public String getDashboardHeaderTitle() {
        return getText(dashboardHeader);
    }

    public AdminPage goToAdmin() {
        click(adminMenu);
        waitForPageLoaded();
        return new AdminPage(driver);
    }

    public PIMPage goToPIM() {
        click(pimMenu);
        waitForPageLoaded();
        return new PIMPage(driver);
    }

    public MyInfoPage goToMyInfo() {
        click(myInfoMenu);
        waitForPageLoaded();
        return new MyInfoPage(driver);
    }

    public LoginPage logout() {
        click(userDropdown);
        waitVisible(By.cssSelector(".oxd-dropdown-menu"));
        click(logoutLink);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.isLoginPageDisplayed();
        return loginPage;
    }
}
