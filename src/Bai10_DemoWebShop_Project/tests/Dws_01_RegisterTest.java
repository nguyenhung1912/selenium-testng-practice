package Bai10_DemoWebShop_Project.tests;

import java.util.Map;
import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsLoginPage;
import Bai10_DemoWebShop_Project.pages.DwsRegisterPage;

/**
 * Module 1: Dang ky tai khoan moi, xac nhan dang nhap lai va kiem thu validation (Data-Driven Excel).
 */
public class Dws_01_RegisterTest extends BaseTest {

    @Override
    protected String sheetName() {
        return "Dws_Register";
    }

    @BeforeMethod(alwaysRun = true)
    public void openRegisterPage() {
        driver.manage().deleteAllCookies();
        driver.get(baseUrl + "/register");
    }

    @Test(dataProvider = "excelData",
            description = "Dang ky tai khoan moi, xac nhan dang nhap lai va kiem thu validation form tu Excel")
    public void testRegisterAccount_DataDriven(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String gender = data.get("Gender");
        String first = data.get("FirstName");
        String last = data.get("LastName");
        String rawEmail = data.get("Email");
        String pass = data.get("Password");
        String confirm = data.get("ConfirmPassword");
        String expected = data.get("ExpectedResult");

        String email;
        if ("<UNIQUE_EMAIL>".equalsIgnoreCase(rawEmail)) {
            email = "bai10.reg." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        } else if ("<DUPLICATE_EMAIL>".equalsIgnoreCase(rawEmail)) {
            email = "bai10.dup." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
            DwsRegisterPage setup = new DwsRegisterPage(driver, timeout);
            setup.waitUntilLoaded();
            setup.fillForm(gender, first, last, email, pass, confirm).clickRegister();
            Assert.assertTrue(setup.isRegistrationSuccess(), "Khong tao duoc tai khoan chuan bi cho case trung email");
            setup.clickContinue().logout();
            driver.get(baseUrl + "/register");
        } else {
            email = rawEmail;
        }

        step(tcId + ": Dang ky tai khoan voi email='" + email + "'");
        DwsRegisterPage reg = new DwsRegisterPage(driver, timeout);
        reg.waitUntilLoaded();
        reg.fillForm(gender, first, last, email, pass, confirm).clickRegister();

        if ("Your registration completed".equalsIgnoreCase(expected)) {
            Assert.assertTrue(reg.isRegistrationSuccess(), "Phai hien thi thong bao dang ky thanh cong");
            Assert.assertEquals(reg.getRegistrationResult(), "Your registration completed");

            step("Xac nhan tu dong dang nhap -> Logout -> Dang nhap lai de xac minh tai khoan hoat dong");
            DwsHomePage home = reg.clickContinue();
            Assert.assertTrue(home.isLoggedIn());
            Assert.assertEquals(home.getLoggedInEmail().toLowerCase(), email.toLowerCase());

            home.logout();
            DwsLoginPage login = home.goToLogin();
            home = login.loginSuccess(email, pass);
            Assert.assertEquals(home.getLoggedInEmail().toLowerCase(), email.toLowerCase(),
                    "Khong dang nhap lai duoc bang tai khoan vua dang ky");
            home.logout();
            recordActual("Registered & Re-login verified: " + email);
        } else {
            String errors = reg.getAllErrorMessagesJoined();
            recordActual(errors);
            step("Thong bao loi validation thuc te: " + errors);
            Assert.assertTrue(errors.contains(expected),
                    "Thong bao loi khong khop. Mong doi chua: [" + expected + "] - Thuc te: [" + errors + "]");
        }
    }
}
