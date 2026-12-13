package vn.automation.exercise.tests;

import java.util.UUID;
import org.testng.Assert;
import org.testng.annotations.*;
import vn.automation.exercise.core.*;
import vn.automation.exercise.data.*;
import vn.automation.exercise.model.User;
import vn.automation.exercise.pages.*;

public final class LoginLogoutTest extends BaseUiTest {
    @DataProvider public Object[][] credentials() { return TestData.provider("login"); }
    @DataProvider public Object[][] users() { return TestData.provider("users"); }
    @DataProvider public Object[][] loginValidation() {
        return TestData.load("validation").stream().filter(r -> r.get("form").equals("login"))
                .map(r -> new Object[]{r}).toArray(Object[][]::new);
    }
    @Test(dataProvider = "credentials", groups = {"auth", "login"}, description = "LOGIN01-03: Correct credentials, wrong password, unknown email")
    public void loginWithFileData(DataRow data) {
        User user = data.get("seedAccount").equals("true") ? seedUser(userTemplate(data.source())) : null;
        String email = resolve(data.get("email"), user);
        String password = resolve(data.get("password"), user);
        LoginPage login = home().signupLogin();
        login.login(email, password);
        if (data.get("expected").equals("SUCCESS")) {
            login.waitForLogin();
            Assert.assertEquals(new HomePage(driver).loggedInName(), user.get("name"));
        } else {
            Assert.assertEquals(login.loginError(), data.get("expected"));
            Assert.assertFalse(new HomePage(driver).isLoggedIn());
            Assert.assertEquals(driver.getCurrentUrl(), Config.baseUrl() + "/login");
        }
    }
    private String resolve(String value, User user) {
        String resolved = value.replace("${unique}", UUID.randomUUID().toString());
        return user == null ? resolved : resolved.replace("${email}", user.email()).replace("${password}", user.password());
    }
    @Test(dataProvider = "users", groups = {"auth", "logout", "smoke"}, description = "LOGOUT01: Logout clears session, including after refresh")
    public void logoutClearsSession(DataRow data) {
        User user = seedUser(data);
        LoginPage login = home().signupLogin();
        login.login(user.email(), user.password());
        login.waitForLogin();
        HomePage home = new HomePage(driver);
        Assert.assertEquals(home.loggedInName(), user.get("name"));
        home.logout();
        Assert.assertFalse(home.isLoggedIn());
        driver.navigate().refresh();
        new LoginPage(driver).loaded();
        Assert.assertFalse(home.isLoggedIn(), "Refresh must not restore the logged-out session");
        Assert.assertEquals(driver.getCurrentUrl(), Config.baseUrl() + "/login");
    }
    @Test(dataProvider = "loginValidation", groups = {"auth", "login"}, description = "LOGIN04: Empty fields and invalid email format")
    public void rejectInvalidLoginForm(DataRow data) {
        LoginPage login = home().signupLogin();
        login.login(data.get("email"), data.get("password"));
        Assert.assertTrue(login.fieldInvalid(data.get("invalidField")));
        Assert.assertFalse(login.validationMessage(data.get("invalidField")).isBlank());
        Assert.assertFalse(new HomePage(driver).isLoggedIn());
        Assert.assertEquals(driver.getCurrentUrl(), Config.baseUrl() + "/login");
    }
}
