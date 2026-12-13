package Bai10_DemoWebShop_Project.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import common.BasePage;

/**
 * Page Object cho khu vuc My Account: Customer Info, Addresses (Add/Edit), Orders History va Change Password.
 */
public class DwsAccountPage extends BasePage {

    // Left menu links
    private final By infoMenu = By.cssSelector("div.block-account-navigation a[href='/customer/info']");
    private final By addressesMenu = By.cssSelector("div.block-account-navigation a[href='/customer/addresses']");
    private final By ordersMenu = By.cssSelector("div.block-account-navigation a[href='/customer/orders']");
    private final By changePasswordMenu = By.cssSelector("div.block-account-navigation a[href='/customer/changepassword']");

    // Customer Info
    private final By firstNameInput = By.id("FirstName");
    private final By lastNameInput = By.id("LastName");
    private final By saveInfoBtn = By.name("save-info-button");

    // Addresses
    private final By addNewAddressBtn = By.cssSelector("input.add-address-button");
    private final By addrFirstName = By.id("Address_FirstName");
    private final By addrLastName = By.id("Address_LastName");
    private final By addrEmail = By.id("Address_Email");
    private final By addrCountry = By.id("Address_CountryId");
    private final By addrCity = By.id("Address_City");
    private final By addrLine1 = By.id("Address_Address1");
    private final By addrZip = By.id("Address_ZipPostalCode");
    private final By addrPhone = By.id("Address_PhoneNumber");
    private final By saveAddressBtn = By.cssSelector("input.save-address-button");
    private final By addressItems = By.cssSelector("div.address-list div.address-item");

    // Orders History
    private final By orderItems = By.cssSelector("div.order-list div.order-item");

    // Change Password
    private final By oldPasswordInput = By.id("OldPassword");
    private final By newPasswordInput = By.id("NewPassword");
    private final By confirmNewPasswordInput = By.id("ConfirmNewPassword");
    private final By changePasswordBtn = By.cssSelector("input.change-password-button");
    private final By changePasswordResult = By.cssSelector("div.change-password-page div.result");

    public DwsAccountPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(infoMenu);
    }

    // ==================== CUSTOMER INFO ====================
    public DwsAccountPage openCustomerInfo() {
        click(infoMenu);
        waitVisible(firstNameInput);
        return this;
    }

    public DwsAccountPage updateCustomerName(String newFirstName, String newLastName) {
        type(firstNameInput, newFirstName);
        type(lastNameInput, newLastName);
        click(saveInfoBtn);
        waitVisible(firstNameInput);
        return this;
    }

    public String getFirstNameValue() {
        return getAttributeValue(firstNameInput, "value");
    }

    public String getLastNameValue() {
        return getAttributeValue(lastNameInput, "value");
    }

    // ==================== ADDRESSES ====================
    public DwsAccountPage openAddresses() {
        click(addressesMenu);
        waitVisible(addNewAddressBtn);
        return this;
    }

    public int getAddressCount() {
        return driver.findElements(addressItems).size();
    }

    public DwsAccountPage addAddress(String first, String last, String email, String country,
            String city, String address1, String zip, String phone) {
        click(addNewAddressBtn);
        waitVisible(addrFirstName);
        type(addrFirstName, first);
        type(addrLastName, last);
        type(addrEmail, email);
        selectByVisibleText(addrCountry, country);
        type(addrCity, city);
        type(addrLine1, address1);
        type(addrZip, zip);
        type(addrPhone, phone);
        click(saveAddressBtn);
        waitVisible(addNewAddressBtn);
        return this;
    }

    public boolean hasAddressContaining(String text) {
        for (WebElement item : driver.findElements(addressItems)) {
            if (item.getText().contains(text)) {
                return true;
            }
        }
        return false;
    }

    public DwsAccountPage editAddressContaining(String searchText, String newCity, String newAddress1, String newPhone) {
        for (WebElement item : driver.findElements(addressItems)) {
            if (item.getText().contains(searchText)) {
                item.findElement(By.cssSelector("input.edit-address-button")).click();
                waitVisible(addrCity);
                type(addrCity, newCity);
                type(addrLine1, newAddress1);
                type(addrPhone, newPhone);
                click(saveAddressBtn);
                waitVisible(addNewAddressBtn);
                return this;
            }
        }
        throw new IllegalStateException("Khong tim thay dia chi chua: " + searchText);
    }

    // ==================== ORDERS HISTORY ====================
    public DwsAccountPage openOrders() {
        click(ordersMenu);
        waitVisible(By.cssSelector("div.page-title h1"));
        return this;
    }

    public boolean isOrderPresent(String orderNumber) {
        for (WebElement order : driver.findElements(orderItems)) {
            if (order.getText().contains("Order Number: " + orderNumber)) {
                return true;
            }
        }
        return false;
    }

    public String getOrderSummaryText(String orderNumber) {
        for (WebElement order : driver.findElements(orderItems)) {
            if (order.getText().contains("Order Number: " + orderNumber)) {
                return order.getText();
            }
        }
        throw new IllegalStateException("Khong tim thay don hang so: " + orderNumber);
    }

    // ==================== CHANGE PASSWORD ====================
    public DwsAccountPage openChangePassword() {
        click(changePasswordMenu);
        waitVisible(oldPasswordInput);
        return this;
    }

    public String changePassword(String oldPass, String newPass) {
        type(oldPasswordInput, oldPass);
        type(newPasswordInput, newPass);
        type(confirmNewPasswordInput, newPass);
        click(changePasswordBtn);
        return getText(changePasswordResult);
    }
}
