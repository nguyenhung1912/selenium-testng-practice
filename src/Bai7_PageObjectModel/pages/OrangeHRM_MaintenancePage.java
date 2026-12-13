package Bai7_PageObjectModel.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/**
 * Page Object trang Maintenance & Administrator Access (tai cau truc Bai 3 Lab 2 theo POM).
 */
public class OrangeHRM_MaintenancePage extends BasePage {

    private final By adminAccessHeader = By.cssSelector(".orangehrm-admin-access-title");
    private final By passwordInput = By.name("password");
    private final By confirmBtn = By.cssSelector("button[type='submit']");
    private final By maintenanceHeader = By.xpath("//h6[normalize-space()='Maintenance']");

    public OrangeHRM_MaintenancePage(WebDriver driver) {
        super(driver, 15);
    }

    public boolean isAdministratorAccessDisplayed() {
        String title = getText(adminAccessHeader);
        waitVisible(passwordInput);
        return title.equals("Administrator Access");
    }

    public void confirmAccess(String password) {
        setInputValue(passwordInput, password);
        click(confirmBtn);
        waitVisible(maintenanceHeader);
        waitInvisible(adminAccessHeader);
    }

    public boolean isMaintenancePageDisplayed() {
        return getText(maintenanceHeader).equals("Maintenance")
                && !isDisplayed(adminAccessHeader);
    }
}
