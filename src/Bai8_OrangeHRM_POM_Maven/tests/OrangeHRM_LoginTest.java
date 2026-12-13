package Bai8_OrangeHRM_POM_Maven.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import Bai8_OrangeHRM_POM_Maven.base.OrangeHRMBaseTest;
import Bai8_OrangeHRM_POM_Maven.pages.DashboardPage;
import Bai8_OrangeHRM_POM_Maven.pages.LoginPage;

public class OrangeHRM_LoginTest extends OrangeHRMBaseTest {

    @Test(priority = 1, description = "Dang nhap hop le, kiem tra Dashboard va dang xuat")
    public void testValidLoginAndLogout() {
        DashboardPage dashboardPage = loginPage.login(ADMIN_USER, ADMIN_PASS);
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), "Dang nhap phai mo duoc Dashboard.");
        Assert.assertEquals(dashboardPage.getDashboardHeaderTitle(), "Dashboard");

        LoginPage backToLogin = dashboardPage.logout();
        Assert.assertTrue(backToLogin.isLoginPageDisplayed(), "Dang xuat phai quay ve trang Login.");
    }

    @Test(priority = 2, description = "Dang nhap sai mat khau va kiem tra thong bao loi")
    public void testInvalidPassword() {
        loginPage.loginExpectingError(ADMIN_USER, "WrongPassword123");
        Assert.assertEquals(loginPage.getErrorMessage(), "Invalid credentials");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Dang nhap sai phai o lai trang login.");
    }

    @Test(priority = 3, description = "De trong Username/Password va kiem tra loi tung truong")
    public void testRequiredFieldValidation() {
        loginPage.clickLogin();
        Assert.assertEquals(loginPage.getUsernameErrorMessage(), "Required");
        Assert.assertEquals(loginPage.getPasswordErrorMessage(), "Required");
    }
}
