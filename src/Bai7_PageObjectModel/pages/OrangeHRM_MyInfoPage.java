package Bai7_PageObjectModel.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/**
 * Page Object trang My Info - Personal Details (tai cau truc Bai 3 Lab 2 theo POM).
 */
public class OrangeHRM_MyInfoPage extends BasePage {

    private final By personalDetailsHeader = By.xpath("//h6[normalize-space()='Personal Details']");
    private final By firstNameInput = By.name("firstName");
    private final By middleNameInput = By.name("middleName");
    private final By lastNameInput = By.name("lastName");
    private final By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/following::input[1]");
    private final By formLoader = By.className("oxd-form-loader");

    public OrangeHRM_MyInfoPage(WebDriver driver) {
        super(driver, 15);
    }

    public void waitForInfoLoaded() {
        waitVisible(personalDetailsHeader);
        waitInvisible(formLoader);
        wait.until(browser -> !browser.findElement(firstNameInput).getDomProperty("value").isBlank()
                && !browser.findElement(lastNameInput).getDomProperty("value").isBlank());
    }

    public boolean isPersonalDetailsDisplayed() {
        waitForInfoLoaded();
        return getText(personalDetailsHeader).equals("Personal Details")
                && getCurrentUrl().contains("/viewPersonalDetails");
    }

    public String getFullName() {
        waitForInfoLoaded();
        String first = getAttributeValue(firstNameInput, "value");
        String middle = getAttributeValue(middleNameInput, "value");
        String last = getAttributeValue(lastNameInput, "value");
        return (first + " " + (middle != null && !middle.isEmpty() ? middle + " " : "") + last).trim();
    }

    public String getEmployeeId() {
        waitForInfoLoaded();
        return getAttributeValue(employeeIdInput, "value");
    }
}
