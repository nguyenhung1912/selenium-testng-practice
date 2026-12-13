package Bai8_OrangeHRM_POM_Maven.base;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import Bai8_OrangeHRM_POM_Maven.pages.LoginPage;
import common.DriverManager;

/**
 * Lop co so cho bo kiem thu OrangeHRM (Bai 8 - POM & Maven).
 */
public abstract class OrangeHRMBaseTest {

    protected static final String BASE_URL = "https://opensource-demo.orangehrmlive.com/";
    protected static final String ADMIN_USER = "Admin";
    protected static final String ADMIN_PASS = "admin123";

    protected WebDriver driver;
    protected LoginPage loginPage;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        driver = DriverManager.initDriver();
    }

    @BeforeMethod(alwaysRun = true)
    public void openFreshLoginPage() {
        driver.manage().deleteAllCookies();
        driver.get(BASE_URL);
        loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Phai hien thi trang dang nhap OrangeHRM.");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverManager.quitDriver();
    }
}
