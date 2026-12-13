package vn.automation.exercise.tests;

import org.testng.Assert;
import org.testng.annotations.*;
import vn.automation.exercise.core.*;
import vn.automation.exercise.data.*;
import vn.automation.exercise.model.User;
import vn.automation.exercise.pages.*;

public final class RegisterTest extends BaseUiTest {
    @DataProvider public Object[][] users() { return TestData.provider("users"); }
    @DataProvider public Object[][] signupValidation() {
        return TestData.load("validation").stream().filter(r -> r.get("form").equals("signup"))
                .map(r -> new Object[]{r}).toArray(Object[][]::new);
    }
    @Test(dataProvider = "users", groups = {"auth", "register", "smoke"}, description = "REG01: Register using file data; verify account and auto-login")
    public void registerNewUser(DataRow data) {
        User user = freshUser(data);
        LoginPage login = home().signupLogin();
        login.signup(user.get("name"), user.email());
        RegisterPage register = new RegisterPage(driver).loaded();
        Assert.assertEquals(register.name(), user.get("name"), "Name must carry over from signup");
        Assert.assertEquals(register.email(), user.email(), "Email must carry over from signup");
        track(user);
        register.create(user);
        Assert.assertEquals(register.createdMessage(), "ACCOUNT CREATED!");
        HomePage home = register.continueToHome();
        Assert.assertEquals(home.loggedInName(), user.get("name"));
    }
    @Test(dataProvider = "users", groups = {"auth", "register"}, description = "REG02: Reject an existing email")
    public void rejectDuplicateEmail(DataRow data) {
        User user = seedUser(data);
        LoginPage login = home().signupLogin();
        login.signup(user.get("name"), user.email());
        Assert.assertEquals(login.signupError(), "Email Address already exist!");
        Assert.assertFalse(new HomePage(driver).isLoggedIn());
    }
    @Test(dataProvider = "signupValidation", groups = {"auth", "register"}, description = "REG03: Required name and email format validation")
    public void rejectInvalidSignup(DataRow data) {
        LoginPage login = home().signupLogin();
        login.signup(data.get("name"), data.get("email"));
        Assert.assertTrue(login.fieldInvalid(data.get("invalidField")), "Browser must reject the invalid field");
        Assert.assertFalse(login.validationMessage(data.get("invalidField")).isBlank());
        Assert.assertEquals(driver.getCurrentUrl(), Config.baseUrl() + "/login");
    }
}
