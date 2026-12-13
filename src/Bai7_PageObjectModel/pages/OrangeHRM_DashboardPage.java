package Bai7_PageObjectModel.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/**
 * Page Object trang Dashboard OrangeHRM (tai cau truc Bai 3 Lab 1 & Lab 2 theo POM).
 */
public class OrangeHRM_DashboardPage extends BasePage {

    private final By dashboardHeader = By.xpath("//h6[normalize-space()='Dashboard']");
    private final By maintenanceMenu = By.xpath("//span[normalize-space()='Maintenance']");
    private final By myInfoMenu = By.xpath("//span[normalize-space()='My Info']");
    private final By userDropdown = By.cssSelector(".oxd-userdropdown-tab");
    private final By logoutLink = By.cssSelector(".oxd-dropdown-menu a[href$='/auth/logout']");

    public OrangeHRM_DashboardPage(WebDriver driver) {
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

    public OrangeHRM_MaintenancePage goToMaintenance() {
        click(maintenanceMenu);
        waitForPageLoaded();
        return new OrangeHRM_MaintenancePage(driver);
    }

    public OrangeHRM_MyInfoPage goToMyInfo() {
        click(myInfoMenu);
        waitForPageLoaded();
        return new OrangeHRM_MyInfoPage(driver);
    }

    public OrangeHRM_LoginPage logout() {
        click(userDropdown);
        waitVisible(By.cssSelector(".oxd-dropdown-menu"));
        click(logoutLink);
        OrangeHRM_LoginPage loginPage = new OrangeHRM_LoginPage(driver);
        loginPage.isLoginPageDisplayed();
        return loginPage;
    }
}
