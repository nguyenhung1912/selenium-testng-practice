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

    private String makeUniqueEmail(String baseEmail) {
        Assert.assertTrue(baseEmail != null && baseEmail.contains("@"),
                "Email gốc không hợp lệ: " + baseEmail);
        return baseEmail.replace("@", "." + System.currentTimeMillis() + "@");
    }

    private String resolveEmail(String rawEmail, String tcId) {
        if (PLACEHOLDER_XLS_EMAIL.equals(rawEmail)) {
            Assert.assertNotNull(xlsRegisteredEmail,
                    tcId + ": Chưa có email đăng ký từ Excel (" + PLACEHOLDER_XLS_EMAIL + ")");
            return xlsRegisteredEmail;
        }
        if (PLACEHOLDER_CSV_EMAIL.equals(rawEmail)) {
            Assert.assertNotNull(csvRegisteredEmail,
                    tcId + ": Chưa có email đăng ký từ CSV (" + PLACEHOLDER_CSV_EMAIL + ")");
            return csvRegisteredEmail;
        }
        return rawEmail;
    }

    @Test(priority = 1, dataProvider = "xlsRegisterData")
    public void testRegisterFromExcel(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String action = data.get("Action");
        String name = data.get("Name");
        String expected = data.get("ExpectedResult");

        step(tcId + ": Mở trang chủ -> Signup / Login");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chủ không hiển thị");

        LoginSignupPage auth = home.clickSignupLogin();
        Assert.assertTrue(auth.isSignupSectionVisible(), "Mục 'New User Signup!' không hiển thị");

        if ("REGISTER_SUCCESS".equalsIgnoreCase(action)) {
            String email = makeUniqueEmail(data.get("Email"));
            step(tcId + ": Đăng ký với " + email);
            SignupAccountPage signup = auth.startSignup(name, email);

            Assert.assertTrue(signup.isEnterAccountInfoVisible(), "Không hiện trang 'ENTER ACCOUNT INFORMATION'");
            Assert.assertEquals(signup.getPrefilledName(), name, "Tên điền sẵn không khớp");
            Assert.assertEquals(signup.getPrefilledEmail(), email, "Email điền sẵn không khớp");

            signup.fillAccountDetails(data).clickCreateAccount();
            Assert.assertTrue(signup.isAccountCreatedVisible(), "Không hiện 'ACCOUNT CREATED!'");
            Assert.assertEquals(signup.getAccountCreatedText().toUpperCase(), expected.toUpperCase());

            home = signup.clickContinue();
            Assert.assertTrue(home.isLoggedIn(), "Đăng ký xong chưa tự đăng nhập");
            Assert.assertTrue(home.getLoggedInText().contains(name),
                    "Trạng thái đăng nhập thiếu tên user: " + home.getLoggedInText());

            xlsRegisteredEmail = email;
            createdAccounts.add(new String[] { email, data.get("Password") });

            step(tcId + ": Đăng xuất");
            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "URL sau Logout không chứa /login");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Logout xong không về trang Login");
        } else if ("REGISTER_DUPLICATE_EMAIL".equalsIgnoreCase(action)) {
            String email = resolveEmail(data.get("Email"), tcId);
            step(tcId + ": Đăng ký trùng email " + email);
            auth.startSignup(name, email);

            String actualErr = auth.getSignupErrorMessage();
            step(tcId + ": Lỗi đăng ký: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Lỗi không khớp. Mong đợi: [" + expected + "] | Thực tế: [" + actualErr + "]");
        } else {
            Assert.fail(tcId + ": Action không hỗ trợ (Register): " + action);
        }
    }

    @Test(priority = 2, dependsOnMethods = "testRegisterFromExcel", dataProvider = "xlsLoginData")
    public void testLoginLogoutFromExcel(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String action = data.get("Action");
        String name = data.get("Name");
        String email = resolveEmail(data.get("Email"), tcId);
        String password = data.get("Password");
        String expected = data.get("ExpectedResult");

        step(tcId + ": Mở trang chủ -> Signup / Login");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chủ không hiển thị");

        LoginSignupPage auth = home.clickSignupLogin();
        Assert.assertTrue(auth.isLoginSectionVisible(), "Mục 'Login to your account' không hiển thị");

        step(tcId + ": Đăng nhập với " + email);
        if ("LOGIN_LOGOUT_SUCCESS".equalsIgnoreCase(action)) {
            home = auth.loginExpectSuccess(email, password);
            Assert.assertTrue(home.isLoggedIn(), "Đăng nhập thất bại: " + email);
            String loggedInText = home.getLoggedInText();
            Assert.assertTrue(loggedInText.contains(expected),
                    "Trạng thái đăng nhập không khớp. Mong đợi: [" + expected + "] | Thực tế: ["
                            + loggedInText + "]");
            Assert.assertTrue(loggedInText.contains(name),
                    "Trạng thái đăng nhập thiếu tên user: " + name);

            step(tcId + ": Đăng xuất -> kiểm tra /login");
            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "URL sau Logout không chứa /login");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Sau Logout không hiện form Login");
        } else if ("LOGIN_INVALID".equalsIgnoreCase(action)) {
            auth.enterLoginCredentials(email, password).clickLoginButton();
            String actualErr = auth.getLoginErrorMessage();
            step(tcId + ": Lỗi đăng nhập: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Lỗi Login không khớp. Mong đợi: [" + expected + "] | Thực tế: [" + actualErr + "]");
        } else {
            Assert.fail(tcId + ": Action không hỗ trợ (Login): " + action);
        }
    }

    @Test(priority = 3, dataProvider = "csvUserData")
    public void testRegisterLoginLogoutFromCsv(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String action = data.get("Action");
        String name = data.get("Name");
        String password = data.get("Password");
        String expected = data.get("ExpectedResult");

        step(tcId + ": Mở trang chủ -> Signup / Login");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chủ không hiển thị");
        LoginSignupPage auth = home.clickSignupLogin();

        if ("REGISTER_LOGIN_LOGOUT".equalsIgnoreCase(action)) {
            String email = makeUniqueEmail(data.get("Email"));
            step(tcId + ": Đăng ký với " + email);
            SignupAccountPage signup = auth.startSignup(name, email);
            Assert.assertTrue(signup.isEnterAccountInfoVisible(), "Không hiện trang nhập thông tin tài khoản");
            Assert.assertEquals(signup.getPrefilledName(), name, "Tên điền sẵn (CSV) không khớp");
            Assert.assertEquals(signup.getPrefilledEmail(), email, "Email điền sẵn (CSV) không khớp");

            signup.fillAccountDetails(data).clickCreateAccount();
            Assert.assertTrue(signup.isAccountCreatedVisible(), "Không hiện 'ACCOUNT CREATED!'");
            Assert.assertEquals(signup.getAccountCreatedText().toUpperCase(), expected.toUpperCase());

            home = signup.clickContinue();
            Assert.assertTrue(home.isLoggedIn(), "Tài khoản CSV chưa ở trạng thái đăng nhập");
            Assert.assertTrue(home.getLoggedInText().contains(name));

            csvRegisteredEmail = email;
            createdAccounts.add(new String[] { email, password });

            step(tcId + ": Đăng xuất -> Đăng nhập lại -> Đăng xuất");
            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "Không về /login sau Logout lần 1");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Không hiện form Login sau Logout lần 1");

            home = auth.loginExpectSuccess(email, password);
            Assert.assertTrue(home.isLoggedIn(), "Đăng nhập lại (CSV) thất bại");
            Assert.assertTrue(home.getLoggedInText().contains(name), "Tên user sau khi đăng nhập lại không khớp");

            auth = home.clickLogout();
            Assert.assertTrue(auth.getCurrentUrl().contains("/login"), "Không về /login sau Logout lần 2");
            Assert.assertTrue(auth.isLoginSectionVisible(), "Không hiện form Login sau Logout lần 2");
        } else if ("REGISTER_DUPLICATE_EMAIL".equalsIgnoreCase(action)) {
            String email = resolveEmail(data.get("Email"), tcId);
            step(tcId + ": Đăng ký trùng email " + email);
            auth.startSignup(name, email);
            String actualErr = auth.getSignupErrorMessage();
            step(tcId + ": Lỗi đăng ký: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Lỗi đăng ký (CSV) không khớp. Mong đợi: [" + expected + "] | Thực tế: [" + actualErr
                            + "]");
        } else if ("LOGIN_INVALID".equalsIgnoreCase(action)) {
            String email = resolveEmail(data.get("Email"), tcId);
            step(tcId + ": Đăng nhập sai với " + email);
            auth.enterLoginCredentials(email, password).clickLoginButton();
            String actualErr = auth.getLoginErrorMessage();
            step(tcId + ": Lỗi đăng nhập: " + actualErr);
            Assert.assertTrue(actualErr.contains(expected),
                    "Lỗi đăng nhập (CSV) không khớp. Mong đợi: [" + expected + "] | Thực tế: [" + actualErr + "]");
        } else {
            Assert.fail(tcId + ": Action không hỗ trợ (CSV): " + action);
        }
    }

    @Override
    protected void cleanupBeforeQuit() {
        for (String[] account : createdAccounts) {
            String email = account[0];
            String password = account[1];
            try {
                step("Xóa tài khoản test: " + email);
                driver.manage().deleteAllCookies();
                HomePage home = new HomePage(driver, timeout).open(baseUrl);
                LoginSignupPage auth = home.clickSignupLogin();
                home = auth.loginExpectSuccess(email, password);
                if (home.isLoggedIn()) {
                    SignupAccountPage deleted = home.clickDeleteAccount();
                    if (deleted.isAccountDeletedVisible()) {
                        step("Đã xóa: " + email);
                        deleted.clickContinue();
                    }
                }
            } catch (Exception e) {
                step("Không xóa được " + email + ": " + e.getMessage());
            }
        }
        createdAccounts.clear();
    }
}
