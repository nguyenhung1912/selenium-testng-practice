package Bai10_DemoWebShop_Project.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import common.BasePage;

/**
 * Page Object cho luong One-Page Checkout 6 buoc (/onepagecheckout) va Xac nhan don hang (/checkout/completed).
 */
public class DwsCheckoutPage extends BasePage {

    // Step 1: Billing Address
    private final By billingAddressSelect = By.id("billing-address-select");
    private final By billingCountry = By.id("BillingNewAddress_CountryId");
    private final By billingCity = By.id("BillingNewAddress_City");
    private final By billingAddress1 = By.id("BillingNewAddress_Address1");
    private final By billingZip = By.id("BillingNewAddress_ZipPostalCode");
    private final By billingPhone = By.id("BillingNewAddress_PhoneNumber");
    private final By billingContinueBtn = By.cssSelector("#billing-buttons-container input.new-address-next-step-button");
    private final By billingFieldErrors = By.cssSelector("#checkout-billing-load span.field-validation-error");

    // Step 2: Shipping Address
    private final By shippingContinueBtn = By.cssSelector("#shipping-buttons-container input.new-address-next-step-button");

    // Step 3: Shipping Method
    private final By shippingMethodContinueBtn = By.cssSelector(
            "#shipping-method-buttons-container input.shipping-method-next-step-button");

    // Step 4: Payment Method
    private final By paymentMethodContinueBtn = By.cssSelector(
            "#payment-method-buttons-container input.payment-method-next-step-button");

    // Step 5: Payment Info
    private final By paymentInfoContinueBtn = By.cssSelector(
            "#payment-info-buttons-container input.payment-info-next-step-button");

    // Step 6: Confirm Order & Summary Totals
    private final By confirmOrderBtn = By.cssSelector(
            "#confirm-order-buttons-container input.confirm-order-next-step-button");
    private final By summarySubTotal = By.xpath(
            "//div[@id='checkout-confirm-order-load']//tr[td/span[contains(.,'Sub-Total')]]//span[@class='product-price']");
    private final By summaryShipping = By.xpath(
            "//div[@id='checkout-confirm-order-load']//tr[td/span[contains(.,'Shipping')]]//span[@class='product-price']");
    private final By summaryPaymentFee = By.xpath(
            "//div[@id='checkout-confirm-order-load']//tr[td/span[contains(.,'Payment method additional fee')]]//span[@class='product-price']");
    private final By summaryOrderTotal = By.cssSelector(
            "#checkout-confirm-order-load span.order-total strong");

    // Completed page
    private final By completedTitle = By.cssSelector("div.order-completed div.title strong");
    private final By orderNumberLine = By.cssSelector("div.order-completed ul.details li:first-child");
    private final By completedContinueBtn = By.cssSelector("input.order-completed-continue-button");

    public DwsCheckoutPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(billingContinueBtn);
    }

    public DwsCheckoutPage fillNewBillingAddress(String country, String city, String address1, String zip, String phone) {
        if (isDisplayed(billingAddressSelect)) {
            selectByVisibleText(billingAddressSelect, "New Address");
            waitVisible(billingCountry);
        }
        if (country != null && !country.isBlank()) {
            selectByVisibleText(billingCountry, country);
        }
        type(billingCity, city);
        type(billingAddress1, address1);
        type(billingZip, zip);
        type(billingPhone, phone);
        return this;
    }

    public void clickBillingContinue() {
        click(billingContinueBtn);
    }

    public String getBillingValidationErrors() {
        wait.until(d -> isDisplayed(billingFieldErrors));
        return String.join("; ", getTexts(billingFieldErrors));
    }

    public DwsCheckoutPage completeBillingStep() {
        click(billingContinueBtn);
        waitVisible(shippingContinueBtn);
        return this;
    }

    public DwsCheckoutPage completeShippingAddressStep() {
        click(shippingContinueBtn);
        waitVisible(shippingMethodContinueBtn);
        return this;
    }

    public DwsCheckoutPage selectShippingMethodAndContinue(String methodOptionId) {
        WebElement radio = waitClickable(By.id(methodOptionId));
        if (!radio.isSelected()) {
            radio.click();
        }
        click(shippingMethodContinueBtn);
        waitVisible(paymentMethodContinueBtn);
        return this;
    }

    public DwsCheckoutPage selectPaymentMethodAndContinue(String paymentOptionId) {
        WebElement radio = waitClickable(By.id(paymentOptionId));
        if (!radio.isSelected()) {
            radio.click();
        }
        click(paymentMethodContinueBtn);
        waitVisible(paymentInfoContinueBtn);
        return this;
    }

    public DwsCheckoutPage completePaymentInfoStep() {
        click(paymentInfoContinueBtn);
        waitVisible(confirmOrderBtn);
        return this;
    }

    public double getConfirmSubTotal() {
        return parsePrice(getText(summarySubTotal));
    }

    public double getConfirmShippingFee() {
        return isDisplayed(summaryShipping) ? parsePrice(getText(summaryShipping)) : 0.0;
    }

    public double getConfirmPaymentFee() {
        return isDisplayed(summaryPaymentFee) ? parsePrice(getText(summaryPaymentFee)) : 0.0;
    }

    public double getConfirmOrderTotal() {
        return parsePrice(getText(summaryOrderTotal));
    }

    public DwsCheckoutPage confirmOrder() {
        click(confirmOrderBtn);
        waitVisible(completedTitle);
        return this;
    }

    public String getCompletedMessage() {
        return getText(completedTitle);
    }

    public String getOrderNumber() {
        return getText(orderNumberLine).replaceAll("\\D+", "");
    }

    public DwsHomePage clickCompletedContinue() {
        click(completedContinueBtn);
        return new DwsHomePage(driver, timeout);
    }

    private double parsePrice(String text) {
        String cleaned = text.replaceAll("[^0-9.]", "");
        return cleaned.isEmpty() ? 0.0 : Double.parseDouble(cleaned);
    }
}
