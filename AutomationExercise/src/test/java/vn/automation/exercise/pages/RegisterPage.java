package vn.automation.exercise.pages;

import org.openqa.selenium.*;
import vn.automation.exercise.model.User;

public final class RegisterPage extends BasePage {
    public RegisterPage(WebDriver driver) { super(driver); }
    public RegisterPage loaded() { visible(qa("create-account")); return this; }
    public String name() { return visible(qa("name")).getDomProperty("value"); }
    public String email() { return visible(qa("email")).getDomProperty("value"); }
    public void create(User u) {
        click(By.id(u.get("title").equals("Mr") ? "id_gender1" : "id_gender2"));
        type(qa("password"), u.password());
        select("days", u.get("day")); select("months", u.get("month")); select("years", u.get("year"));
        click(By.id("newsletter")); click(By.id("optin"));
        for (String[] mapping : new String[][]{{"first_name","firstName"},{"last_name","lastName"},
                {"company","company"},{"address","address1"},{"address2","address2"},
                {"state","state"},{"city","city"},{"zipcode","zipcode"},{"mobile_number","mobile"}})
            type(qa(mapping[0]), u.get(mapping[1]));
        new org.openqa.selenium.support.ui.Select(visible(qa("country"))).selectByVisibleText(u.get("country"));
        click(qa("create-account"));
    }
    public String createdMessage() { return text(qa("account-created")); }
    public HomePage continueToHome() { click(qa("continue-button")); return new HomePage(driver).loaded(); }
}
