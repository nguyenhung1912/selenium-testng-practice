package Bai10_DemoWebShop_Project.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsLoginPage;

/**
 * Module 2: Dang nhap, dang xuat va kiem thu du lieu khong hop le (Data-Driven Excel).
 */
public class Dws_02_LoginTest extends BaseTest {

    private String validEmail;
    private String validPassword;

    @Override
    protected String sheetName() {
        return "Dws_Login";
    }

    @BeforeClass(alwaysRun = true, dependsOnMethods = "setUpClass")
    public void provisionAccount() {
        validPassword = config.get("demowebshop.default.password", "AutoTest@123");
        validEmail = registerAndStayLoggedIn("bai10.login", "Tester", "Login", validPassword);
        new DwsHomePage(driver, timeout).logout();
    }

    @BeforeMethod(alwaysRun = true)
    public void openLoginPage() {
        driver.manage().deleteAllCookies();
        driver.get(baseUrl + "/login");
    }

    @Test(dataProvider = "excelData",
            description = "Kiem thu dang nhap Demo Web Shop voi du lieu hop le va khong hop le tu Excel")
    public void testLogin_DataDriven(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String email = "<VALID_EMAIL>".equalsIgnoreCase(data.get("Email")) ? validEmail : data.get("Email");
        String pass = "<VALID_PASSWORD>".equalsIgnoreCase(data.get("Password")) ? validPassword : data.get("Password");
        String expected = data.get("ExpectedResult");

        step(tcId + ": Dang nhap voi email='" + email + "'");
        DwsLoginPage login = new DwsLoginPage(driver, timeout);
        login.waitUntilLoaded();

        if ("LOGGED_IN".equalsIgnoreCase(expected)) {
            DwsHomePage home = login.loginSuccess(email, pass);
            Assert.assertTrue(home.isLoggedIn());
            Assert.assertEquals(home.getLoggedInEmail().toLowerCase(), email.toLowerCase());
            home.logout();
            Assert.assertFalse(home.isLoggedIn(), "Sau khi logout khong duoc con trang thai dang nhap");
            recordActual("Login & Logout OK: " + email);
        } else {
            login.enterEmail(email).enterPassword(pass).clickLogin();
            String err = login.getErrorMessage();
            recordActual(err);
            step("Thong bao loi thuc te: " + err);
            Assert.assertTrue(err.contains(expected),
                    "Sai thong bao loi. Mong doi chua: [" + expected + "] - Thuc te: [" + err + "]");
        }
    }
}
