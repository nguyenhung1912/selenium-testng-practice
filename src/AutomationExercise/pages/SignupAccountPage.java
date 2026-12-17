package AutomationExercise.pages;

import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class SignupAccountPage extends AutomationExercisePage {

    private static final By ENTER_ACCOUNT_INFO_HEADING = By.xpath("//b[contains(text(),'Enter Account Information')]");
    private static final By PREFILLED_NAME = By.id("name");
    private static final By PREFILLED_EMAIL = By.id("email");
    private static final By TITLE_MR = By.id("id_gender1");
    private static final By TITLE_MRS = By.id("id_gender2");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By DAY_SELECT = By.id("days");
    private static final By MONTH_SELECT = By.id("months");
    private static final By YEAR_SELECT = By.id("years");
    private static final By NEWSLETTER_CHECKBOX = By.id("newsletter");
    private static final By OPTIN_CHECKBOX = By.id("optin");

    private static final By FIRST_NAME = By.id("first_name");
    private static final By LAST_NAME = By.id("last_name");
    private static final By COMPANY = By.id("company");
    private static final By ADDRESS1 = By.id("address1");
    private static final By ADDRESS2 = By.id("address2");
    private static final By COUNTRY = By.id("country");
    private static final By STATE = By.id("state");
    private static final By CITY = By.id("city");
    private static final By ZIPCODE = By.id("zipcode");
    private static final By MOBILE_NUMBER = By.id("mobile_number");
    private static final By CREATE_ACCOUNT_BTN = By.cssSelector("button[data-qa='create-account']");

    private static final By ACCOUNT_CREATED_HEADING = By.cssSelector("h2[data-qa='account-created']");
    private static final By ACCOUNT_DELETED_HEADING = By.cssSelector("h2[data-qa='account-deleted']");
    private static final By CONTINUE_BTN = By.cssSelector("a[data-qa='continue-button']");

    public SignupAccountPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public boolean isEnterAccountInfoVisible() {
        return waitIsDisplayed(ENTER_ACCOUNT_INFO_HEADING, timeout);
    }

    public String getPrefilledName() {
        return getAttributeValue(PREFILLED_NAME, "value");
    }

    public String getPrefilledEmail() {
        return getAttributeValue(PREFILLED_EMAIL, "value");
    }

    public SignupAccountPage fillAccountDetails(Map<String, String> data) {
        waitVisible(ENTER_ACCOUNT_INFO_HEADING);
        dismissConsentAndAds();

        String title = data.getOrDefault("Title", "Mr");
        if ("Mrs".equalsIgnoreCase(title)) {
            jsClick(TITLE_MRS);
        } else {
            jsClick(TITLE_MR);
        }

        type(PASSWORD_INPUT, data.get("Password"));
        selectByVisibleText(DAY_SELECT, data.getOrDefault("Day", "10"));
        selectByVisibleText(MONTH_SELECT, data.getOrDefault("Month", "June"));
        selectByVisibleText(YEAR_SELECT, data.getOrDefault("Year", "1999"));

        ensureChecked(NEWSLETTER_CHECKBOX);
        ensureChecked(OPTIN_CHECKBOX);

        type(FIRST_NAME, data.get("FirstName"));
        type(LAST_NAME, data.get("LastName"));
        type(COMPANY, data.getOrDefault("Company", "QA Corp"));
        type(ADDRESS1, data.get("Address1"));
        type(ADDRESS2, data.getOrDefault("Address2", ""));
        selectByVisibleText(COUNTRY, data.getOrDefault("Country", "United States"));
        type(STATE, data.get("State"));
        type(CITY, data.get("City"));
        type(ZIPCODE, data.get("Zipcode"));
        type(MOBILE_NUMBER, data.get("MobileNumber"));
        return this;
    }

    private void ensureChecked(By checkboxLocator) {
        WebElement checkbox = waitPresent(checkboxLocator);
        if (!checkbox.isSelected()) {
            jsClick(checkboxLocator);
        }
    }

    public SignupAccountPage clickCreateAccount() {
        jsClick(CREATE_ACCOUNT_BTN);
        return this;
    }

    public boolean isAccountCreatedVisible() {
        return waitIsDisplayed(ACCOUNT_CREATED_HEADING, timeout);
    }

    public String getAccountCreatedText() {
        return getText(ACCOUNT_CREATED_HEADING);
    }

    public boolean isAccountDeletedVisible() {
        return waitIsDisplayed(ACCOUNT_DELETED_HEADING, timeout);
    }

    public String getAccountDeletedText() {
        return getText(ACCOUNT_DELETED_HEADING);
    }

    public HomePage clickContinue() {
        dismissConsentAndAds();
        jsClick(CONTINUE_BTN);
        handleVignetteRedirect("/");
        return new HomePage(driver, timeout);
    }
}
