package Bai8_OrangeHRM_POM_Maven.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

public class PIMPage extends BasePage {

    private static final By TABLE_BODY = By.cssSelector(".oxd-table-body");
    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body [role='row']");
    private static final By CELLS = By.cssSelector("[role='cell']");
    private static final By TABLE_LOADER = By.className("oxd-table-loader");
    private static final By RECORDS_FOUND = By.xpath(
            "//span[contains(@class,'oxd-text--span') and contains(.,'Record')]");

    private final By pimHeader = By.xpath("//h6[normalize-space()='PIM']");
    private final By addEmployeeTab = By.xpath("//a[normalize-space()='Add Employee']");
    private final By employeeListTab = By.xpath("//a[normalize-space()='Employee List']");
    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/following::input[1]");
    private final By saveBtn = By.cssSelector("button[type='submit']");
    private final By personalDetailsHeader = By.xpath("//h6[normalize-space()='Personal Details']");
    private final By searchEmpIdInput = By.xpath("//label[normalize-space()='Employee Id']/following::input[1]");
    private final By searchBtn = By.cssSelector("button[type='submit']");
    private final By confirmDeleteBtn = By.xpath(
            "//div[contains(@class,'oxd-dialog-container')]//button[normalize-space()='Yes, Delete']");
    private final By formErrors = By.cssSelector(".oxd-input-field-error-message, .oxd-toast--error");

    public PIMPage(WebDriver driver) {
        super(driver, 15);
        waitVisible(employeeListTab);
        waitForTableLoaded();
    }

    public boolean isPIMPageDisplayed() {
        return getText(pimHeader).equals("PIM")
                && getCurrentUrl().contains("/pim/viewEmployeeList");
    }

    public void waitForTableLoaded() {
        waitInvisible(TABLE_LOADER);
        waitPresent(TABLE_BODY);
        waitVisible(RECORDS_FOUND);
    }

    public void clickAddEmployeeTab() {
        click(addEmployeeTab);
        waitVisible(firstNameInput);
    }

    public void clickEmployeeListTab() {
        click(employeeListTab);
        waitVisible(searchEmpIdInput);
        waitForTableLoaded();
    }

    public void addNewEmployee(String firstName, String lastName, String employeeId) {
        clickAddEmployeeTab();
        setInputValue(firstNameInput, firstName);
        setInputValue(lastNameInput, lastName);
        setInputValue(employeeIdInput, employeeId);
        click(saveBtn);

        wait.until(browser -> browser.getCurrentUrl().contains("/pim/viewPersonalDetails/empNumber/")
                || browser.findElements(formErrors).stream().anyMatch(WebElement::isDisplayed));
        List<String> errors = driver.findElements(formErrors).stream()
                .filter(WebElement::isDisplayed).map(WebElement::getText).toList();
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Khong luu duoc nhan vien: " + String.join("; ", errors));
        }
        waitVisible(personalDetailsHeader);
        wait.until(browser -> employeeId.equals(browser.findElement(employeeIdInput).getDomProperty("value")));
    }

    public String getSavedEmployeeId() {
        return getAttributeValue(employeeIdInput, "value");
    }

    public void searchEmployeeById(String employeeId) {
        clickEmployeeListTab();
        setInputValue(searchEmpIdInput, employeeId);
        WebElement previousTable = waitPresent(TABLE_BODY);
        click(searchBtn);
        wait.until(ExpectedConditions.stalenessOf(previousTable));
        waitForTableLoaded();
    }

    public boolean isEmployeeInResults(String employeeId, String expectedName) {
        waitForTableLoaded();
        return driver.findElements(TABLE_ROWS).stream().anyMatch(row ->
                row.findElements(CELLS).get(1).getText().trim().equals(employeeId)
                        && employeeFullName(row).equals(expectedName));
    }

    public int getResultsCount() {
        waitForTableLoaded();
        return driver.findElements(TABLE_ROWS).size();
    }

    private String employeeFullName(WebElement row) {
        List<WebElement> cells = row.findElements(CELLS);
        return (cells.get(2).getText().trim() + " " + cells.get(3).getText().trim()).trim();
    }

    public boolean deleteCreatedEmployee(String employeeId, String expectedName) {
        searchEmployeeById(employeeId);
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        if (rows.isEmpty()) {
            return false;
        }
        if (rows.size() != 1
                || !rows.get(0).findElements(CELLS).get(1).getText().trim().equals(employeeId)
                || !employeeFullName(rows.get(0)).equals(expectedName)) {
            throw new IllegalStateException("Khong xoa: ket qua khong khop nhan vien test " + employeeId);
        }

        WebElement row = rows.get(0);
        row.findElement(By.xpath(".//button[.//i[contains(@class,'bi-trash')]]")).click();
        click(confirmDeleteBtn);
        wait.until(ExpectedConditions.stalenessOf(row));
        waitForTableLoaded();
        wait.until(ExpectedConditions.numberOfElementsToBe(TABLE_ROWS, 0));
        return true;
    }
}
