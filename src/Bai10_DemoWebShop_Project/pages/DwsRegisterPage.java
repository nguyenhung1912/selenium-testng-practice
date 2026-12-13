package Bai10_DemoWebShop_Project.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/** Page Object cho trang Dang ky tai khoan moi (/register). */
public class DwsRegisterPage extends BasePage {

    private final By genderMale = By.id("gender-male");
    private final By genderFemale = By.id("gender-female");
    private final By firstName = By.id("FirstName");
    private final By lastName = By.id("LastName");
    private final By email = By.id("Email");
    private final By password = By.id("Password");
    private final By confirmPassword = By.id("ConfirmPassword");
    private final By registerBtn = By.id("register-button");
    private final By resultMsg = By.cssSelector("div.registration-result-page div.result");
    private final By continueBtn = By.cssSelector("input.register-continue-button");
    private final By fieldErrors = By.cssSelector("span.field-validation-error");
    private final By summaryErrors = By.cssSelector("div.validation-summary-errors li");

    public DwsRegisterPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(registerBtn);
    }

    public DwsRegisterPage selectGender(String gender) {
        if ("F".equalsIgnoreCase(gender) || "Female".equalsIgnoreCase(gender)) {
            click(genderFemale);
        } else {
            click(genderMale);
        }
        return this;
    }

    public DwsRegisterPage fillForm(String gender, String first, String last, String mail, String pass, String confirm) {
        selectGender(gender);
        type(firstName, first);
        type(lastName, last);
        type(email, mail);
        type(password, pass);
        type(confirmPassword, confirm);
        return this;
    }

    public void clickRegister() {
        click(registerBtn);
    }

    public boolean isRegistrationSuccess() {
        return waitIsDisplayed(resultMsg, timeout);
    }

    public String getRegistrationResult() {
        return getText(resultMsg);
    }

    public DwsHomePage clickContinue() {
        click(continueBtn);
        return new DwsHomePage(driver, timeout);
    }

    public String getAllErrorMessagesJoined() {
        wait.until(d -> isDisplayed(fieldErrors) || isDisplayed(summaryErrors));
        StringBuilder sb = new StringBuilder();
        for (String e : getTexts(summaryErrors)) {
            if (!e.isEmpty()) {
                sb.append(e).append("; ");
            }
        }
        for (String e : getTexts(fieldErrors)) {
            if (!e.isEmpty()) {
                sb.append(e).append("; ");
            }
        }
        return sb.toString().trim();
    }
}
