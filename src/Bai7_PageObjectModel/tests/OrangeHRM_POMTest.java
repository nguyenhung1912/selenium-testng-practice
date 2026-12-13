package Bai7_PageObjectModel.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Bai7_PageObjectModel.base.Bai7BaseTest;
import Bai7_PageObjectModel.pages.OrangeHRM_DashboardPage;
import Bai7_PageObjectModel.pages.OrangeHRM_LoginPage;
import Bai7_PageObjectModel.pages.OrangeHRM_MaintenancePage;
import Bai7_PageObjectModel.pages.OrangeHRM_MyInfoPage;

/**
 * Bai 7 - Tai cau truc cac kich ban OrangeHRM (Bai 3 Lab 1 & Lab 2) theo mo hinh POM.
 */
public class OrangeHRM_POMTest extends Bai7BaseTest {

    private static final String ORANGE_HRM_URL = "https://opensource-demo.orangehrmlive.com/";
    private OrangeHRM_LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void openLoginPage() {
        driver.manage().deleteAllCookies();
        driver.get(ORANGE_HRM_URL);
        loginPage = new OrangeHRM_LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Phai hien thi day du trang dang nhap.");
    }

    @Test(priority = 1, description = "Tai cau truc Bai 3 Lab 1: Dang nhap thanh cong va kiem tra Dashboard qua POM")
    public void testLoginAndLogoutWithPOM() {
        OrangeHRM_DashboardPage dashboard = loginPage.login("Admin", "admin123");
        Assert.assertTrue(dashboard.isDashboardDisplayed(), "Sau khi login phai vao duoc trang Dashboard.");
        Assert.assertEquals(dashboard.getDashboardHeaderTitle(), "Dashboard");

        OrangeHRM_LoginPage backToLogin = dashboard.logout();
        Assert.assertTrue(backToLogin.isLoginPageDisplayed(), "Sau khi logout phai quay ve trang Login.");
    }

    @Test(priority = 2, description = "Tai cau truc Bai 3 Lab 2: Maintenance Access va doc thong tin My Info qua POM")
    public void testMaintenanceAndMyInfoWithPOM() {
        OrangeHRM_DashboardPage dashboard = loginPage.login("Admin", "admin123");

        OrangeHRM_MaintenancePage maintenancePage = dashboard.goToMaintenance();
        Assert.assertTrue(maintenancePage.isAdministratorAccessDisplayed(),
                "Phai hien thi trang xac nhan Administrator Access.");
        maintenancePage.confirmAccess("admin123");
        Assert.assertTrue(maintenancePage.isMaintenancePageDisplayed(),
                "Xac nhan mat khau phai mo duoc trang Maintenance.");

        OrangeHRM_MyInfoPage myInfoPage = dashboard.goToMyInfo();
        Assert.assertTrue(myInfoPage.isPersonalDetailsDisplayed(),
                "Phai hien thi trang Personal Details cua My Info.");

        String fullName = myInfoPage.getFullName();
        String employeeId = myInfoPage.getEmployeeId();
        Assert.assertEquals(myInfoPage.getTitle(), "OrangeHRM");
        Assert.assertFalse(fullName.isBlank(), "Full Name khong duoc rong.");
        Assert.assertFalse(employeeId.isBlank(), "Employee ID khong duoc rong.");
        System.out.println("My Info (POM): Full Name = " + fullName + " | Employee ID = " + employeeId);
    }

    @Test(priority = 3, description = "Kiem thu dang nhap sai mat khau qua POM")
    public void testInvalidLoginWithPOM() {
        loginPage.loginExpectingFailure("Admin", "WrongPassword123");
        Assert.assertEquals(loginPage.getErrorMessage(), "Invalid credentials",
                "Thong bao dang nhap sai khong dung.");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Dang nhap sai phai o lai trang login.");
    }
}
