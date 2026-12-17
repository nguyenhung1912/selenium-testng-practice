package AutomationExercise.tests;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import AutomationExercise.core.BaseTest;
import AutomationExercise.core.DataFileUtils;
import AutomationExercise.pages.HomePage;
import AutomationExercise.pages.LoginSignupPage;
import AutomationExercise.pages.SignupAccountPage;
import common.ConfigReader;

/**
 * Yeu cau 1: Kiem thu chuc nang Register, Login, Logout User (Data-Driven tu file .xls va .csv).
 */
public class TC01_RegisterLoginLogoutTest extends BaseTest {

    private static final String PLACEHOLDER_XLS_EMAIL = "{{REGISTERED_EMAIL}}";
    private static final String PLACEHOLDER_CSV_EMAIL = "{{CSV_REGISTERED_EMAIL}}";

    private String xlsRegisteredEmail;
    private String csvRegisteredEmail;
    private final List<String[]> createdAccounts = new ArrayList<>();

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "ensureBrowserAlive")
    public void resetSession() {
        driver.manage().deleteAllCookies();
    }

    @DataProvider(name = "xlsRegisterData")
    public Object[][] xlsRegisterData() {
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return DataFileUtils.readExcelData(cfg.get("xls.path"), "Register");
    }

    @DataProvider(name = "xlsLoginData")
    public Object[][] xlsLoginData() {
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return DataFileUtils.readExcelData(cfg.get("xls.path"), "Login");
    }

    @DataProvider(name = "csvUserData")
    public Object[][] csvUserData() {
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return DataFileUtils.readCsvData(cfg.get("csv.user.path"));
    }

    /** Them timestamp vao truoc dau @ de moi lan chay Register co 1 email duy nhat. */
    private String makeUniqueEmail(String baseEmail) {
        Assert.assertTrue(baseEmail != null && baseEmail.contains("@"),
                "Email goc khong hop le de tao email duy nhat: " + baseEmail);
        return baseEmail.replace("@", "." + System.currentTimeMillis() + "@");
    }

    /** Thay the placeholder email bang tai khoan vua dang ky trong phien chay. */
    private String resolveEmail(String rawEmail, String tcId) {
        if (PLACEHOLDER_XLS_EMAIL.equals(rawEmail)) {
            Assert.assertNotNull(xlsRegisteredEmail,
                    tcId + ": Thieu tai khoan da dang ky tu sheet Register Excel (" + PLACEHOLDER_XLS_EMAIL + ")");
            return xlsRegisteredEmail;
        }
        if (PLACEHOLDER_CSV_EMAIL.equals(rawEmail)) {
            Assert.assertNotNull(csvRegisteredEmail,
                    tcId + ": Thieu tai khoan da dang ky tu file CSV (" + PLACEHOLDER_CSV_EMAIL + ")");
            return csvRegisteredEmail;
        }
        return rawEmail;
    }

    @Test(priority = 1, dataProvider = "xlsRegisterData",
            description = "Kiem thu Register User tu file Excel (.xls)")
    public void testRegisterFromExcel(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String action = data.get("Action");
        String name = data.get("Name");
        String expected = data.get("ExpectedResult");

        step(tcId + " [XLS] Mo trang chu -> Signup / Login");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chu khong hien thi");

        LoginSignupPage auth = home.clickSignupLogin();
        Assert.assertTrue(auth.isSignupSectionVisible(), "Muc 'New User Signup!' khong hien thi");

        if ("REGISTER_SUCCESS".equalsIgnoreCase(action)) {
            String email = makeUniqueEmail(data.get("Email"));
            step(tcId + " [XLS] Dang ky tai khoan moi voi email: " + email);
            SignupAccountPage signup = auth.startSignup(name, email);

            Assert.assertTrue(signup.isEnterAccountInfoVisible(), "Trang 'ENTER ACCOUNT INFORMATION' khong hien thi");
            Assert.assertEquals(signup.getPrefilledName(), name, "Ten tu dong dien san khong khop");
            Assert.assertEquals(signup.getPrefilledEmail(), email, "Email tu dong dien san khong khop");

            signup.fillAccountDetails(data).clickCreateAccount();
            Assert.assertTrue(signup.isAccountCreatedVisible(), "Thong bao 'ACCOUNT CREATED!' khong hien thi");
            Assert.assertEquals(signup.getAccountCreatedText().toUpperCase(), expected.toUpperCase());

            home = signup.clickContinue();
            Assert.assertTrue(home.isLoggedIn(), "Sau khi dang ky phai tu dong dang nhap");
            Assert.assertTrue(home.getLoggedInText().contains(name),
                    "Trang thai dang nhap khong chua ten user: " + home.getLoggedInText());

            xlsRegisteredEmail = email;
            createdAccounts.add(new String[] { email, data.get("Password") });

            step(tcId + " [XLS] Thuc hien Logout sau khi dang ky");
            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "URL sau Logout phai chua /login");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Logout xong phai quay ve trang Login");
        } else if ("REGISTER_DUPLICATE_EMAIL".equalsIgnoreCase(action)) {
            String email = resolveEmail(data.get("Email"), tcId);
            step(tcId + " [XLS] Dang ky voi email da ton tai: " + email);
            auth.startSignup(name, email);

            String actualErr = auth.getSignupErrorMessage();
            step(tcId + " [XLS] Loi dang ky thuc te: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Thong bao loi khong khop. Mong doi: [" + expected + "] - Thuc te: [" + actualErr + "]");
        } else {
            Assert.fail(tcId + ": Action khong duoc ho tro trong sheet Register: " + action);
        }
    }

    @Test(priority = 2, dependsOnMethods = "testRegisterFromExcel", dataProvider = "xlsLoginData",
            description = "Kiem thu Login & Logout User tu file Excel (.xls)")
    public void testLoginLogoutFromExcel(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String action = data.get("Action");
        String name = data.get("Name");
        String email = resolveEmail(data.get("Email"), tcId);
        String password = data.get("Password");
        String expected = data.get("ExpectedResult");

        step(tcId + " [XLS] Mo trang chu -> Signup / Login");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chu khong hien thi");

        LoginSignupPage auth = home.clickSignupLogin();
        Assert.assertTrue(auth.isLoginSectionVisible(), "Muc 'Login to your account' khong hien thi");

        step(tcId + " [XLS] Dang nhap voi email: " + email);
        if ("LOGIN_LOGOUT_SUCCESS".equalsIgnoreCase(action)) {
            home = auth.loginExpectSuccess(email, password);
            Assert.assertTrue(home.isLoggedIn(), "Dang nhap that bai voi tai khoan hop le: " + email);
            String loggedInText = home.getLoggedInText();
            Assert.assertTrue(loggedInText.contains(expected),
                    "Chuoi trang thai dang nhap khong khop. Mong doi chua: [" + expected + "] - Thuc te: [" + loggedInText + "]");
            Assert.assertTrue(loggedInText.contains(name),
                    "Chuoi trang thai dang nhap khong chua ten user: " + name);

            step(tcId + " [XLS] Thuc hien Logout va xac minh quay ve trang /login");
            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "URL sau Logout phai chua /login");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Sau khi Logout phai hien thi form Login");
        } else if ("LOGIN_INVALID".equalsIgnoreCase(action)) {
            auth.enterLoginCredentials(email, password).clickLoginButton();
            String actualErr = auth.getLoginErrorMessage();
            step(tcId + " [XLS] Loi dang nhap thuc te: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Thong bao loi Login khong khop. Mong doi: [" + expected + "] - Thuc te: [" + actualErr + "]");
        } else {
            Assert.fail(tcId + ": Action khong duoc ho tro trong sheet Login: " + action);
        }
    }

    @Test(priority = 3, dataProvider = "csvUserData",
            description = "Kiem thu Register, Login va Logout User tu file CSV (.csv)")
    public void testRegisterLoginLogoutFromCsv(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String action = data.get("Action");
        String name = data.get("Name");
        String password = data.get("Password");
        String expected = data.get("ExpectedResult");

        step(tcId + " [CSV] Mo trang chu -> Signup / Login");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chu khong hien thi");
        LoginSignupPage auth = home.clickSignupLogin();

        if ("REGISTER_LOGIN_LOGOUT".equalsIgnoreCase(action)) {
            String email = makeUniqueEmail(data.get("Email"));
            step(tcId + " [CSV] Dang ky tai khoan moi tu CSV: " + email);
            SignupAccountPage signup = auth.startSignup(name, email);
            Assert.assertTrue(signup.isEnterAccountInfoVisible(), "Trang nhap thong tin tai khoan khong hien thi");
            Assert.assertEquals(signup.getPrefilledName(), name, "Ten tu dong dien san CSV khong khop");
            Assert.assertEquals(signup.getPrefilledEmail(), email, "Email tu dong dien san CSV khong khop");

            signup.fillAccountDetails(data).clickCreateAccount();
            Assert.assertTrue(signup.isAccountCreatedVisible(), "Khong thay thong bao ACCOUNT CREATED!");
            Assert.assertEquals(signup.getAccountCreatedText().toUpperCase(), expected.toUpperCase());

            home = signup.clickContinue();
            Assert.assertTrue(home.isLoggedIn(), "Tai khoan CSV phai o trang thai da dang nhap");
            Assert.assertTrue(home.getLoggedInText().contains(name));

            csvRegisteredEmail = email;
            createdAccounts.add(new String[] { email, password });

            step(tcId + " [CSV] Logout -> Login lai -> Logout xac minh luong day du");
            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "Khong quay ve /login sau Logout lan 1");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Khong thay form Login sau Logout lan 1");

            home = auth.loginExpectSuccess(email, password);
            Assert.assertTrue(home.isLoggedIn(), "Login lai bang du lieu CSV that bai");
            Assert.assertTrue(home.getLoggedInText().contains(name), "Ten user sau khi Login lai khong khop");

            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "Khong quay ve /login sau Logout lan 2");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Khong thay form Login sau Logout lan 2");
        } else if ("REGISTER_DUPLICATE_EMAIL".equalsIgnoreCase(action)) {
            String email = resolveEmail(data.get("Email"), tcId);
            step(tcId + " [CSV] Kiem thu dang ky trung email tu CSV: " + email);
            auth.startSignup(name, email);
            String actualErr = auth.getSignupErrorMessage();
            step(tcId + " [CSV] Loi dang ky thuc te: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Thong bao loi Register CSV khong khop. Mong doi: [" + expected + "] - Thuc te: [" + actualErr + "]");
        } else if ("LOGIN_INVALID".equalsIgnoreCase(action)) {
            String email = resolveEmail(data.get("Email"), tcId);
            step(tcId + " [CSV] Kiem thu dang nhap sai thong tin tu CSV: " + email);
            auth.enterLoginCredentials(email, password).clickLoginButton();
            String actualErr = auth.getLoginErrorMessage();
            step(tcId + " [CSV] Loi dang nhap thuc te: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Thong bao loi Login CSV khong khop. Mong doi: [" + expected + "] - Thuc te: [" + actualErr + "]");
        } else {
            Assert.fail(tcId + ": Action khong duoc ho tro trong file CSV: " + action);
        }
    }

    @Override
    protected void cleanupBeforeQuit() {
        for (String[] account : createdAccounts) {
            String email = account[0];
            String password = account[1];
            try {
                step("[Cleanup] Xoa tai khoan test da tao: " + email);
                driver.manage().deleteAllCookies();
                HomePage home = new HomePage(driver, timeout).open(baseUrl);
                LoginSignupPage auth = home.clickSignupLogin();
                home = auth.loginExpectSuccess(email, password);
                if (home.isLoggedIn()) {
                    SignupAccountPage deleted = home.clickDeleteAccount();
                    if (deleted.isAccountDeletedVisible()) {
                        step("[Cleanup] Da xoa thanh cong: " + email + " (" + deleted.getAccountDeletedText() + ")");
                        deleted.clickContinue();
                    }
                }
            } catch (Exception e) {
                step("[Cleanup] Canh bao: khong the xoa tai khoan " + email + " - " + e.getMessage());
            }
        }
        createdAccounts.clear();
    }
}
