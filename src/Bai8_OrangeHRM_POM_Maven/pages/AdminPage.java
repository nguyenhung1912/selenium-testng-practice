package Bai8_OrangeHRM_POM_Maven.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

public class AdminPage extends BasePage {

    private static final By TABLE_BODY = By.cssSelector(".oxd-table-body");
    private static final By TABLE_ROWS = By.cssSelector(".oxd-table-body [role='row']");
    private static final By CELLS = By.cssSelector("[role='cell']");
    private static final By TABLE_LOADER = By.className("oxd-table-loader");
    private static final By RECORDS_FOUND = By.xpath(
            "//span[contains(@class,'oxd-text--span') and contains(.,'Record')]");

    private final By adminHeader = By.xpath("//h6[normalize-space()='Admin']");
    private final By systemUsersHeader = By.xpath("//h5[normalize-space()='System Users']");
    private final By usernameInput = By.xpath("//label[normalize-space()='Username']/following::input[1]");
    private final By searchBtn = By.cssSelector("button[type='submit']");
    private final By resetBtn = By.xpath("//button[normalize-space()='Reset']");

    public AdminPage(WebDriver driver) {
        super(driver, 15);
        waitVisible(systemUsersHeader);
        waitForTableLoaded();
    }

    public boolean isAdminPageDisplayed() {
        return getText(adminHeader).equals("Admin")
                && getText(systemUsersHeader).equals("System Users");
    }

    public void waitForTableLoaded() {
        waitInvisible(TABLE_LOADER);
        waitPresent(TABLE_BODY);
        waitVisible(RECORDS_FOUND);
    }

    public void searchUser(String username) {
        setInputValue(usernameInput, username);
        refreshTable(searchBtn);
    }

    public void resetFilter() {
        refreshTable(resetBtn);
    }

    private void refreshTable(By button) {
        WebElement previousTable = waitPresent(TABLE_BODY);
        click(button);
        wait.until(ExpectedConditions.stalenessOf(previousTable));
        waitForTableLoaded();
    }

    public String getUsernameFilter() {
        return getAttributeValue(usernameInput, "value");
    }

    public int getResultsCount() {
        waitForTableLoaded();
        return driver.findElements(TABLE_ROWS).size();
    }

    public List<String> getUsernames() {
        waitForTableLoaded();
        return driver.findElements(TABLE_ROWS).stream()
                .map(row -> row.findElements(CELLS).get(1).getText().trim()).toList();
    }

    public boolean isUsernameFound(String expectedUsername) {
        return getUsernames().contains(expectedUsername);
    }
}
