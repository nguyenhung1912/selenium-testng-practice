package Bai7_PageObjectModel.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/**
 * Page Object trang DemoQA Text Box (tai cau truc Bai 3 Lab 3 theo POM).
 */
public class DemoQA_TextBoxPage extends BasePage {

    private static final String URL = "https://demoqa.com/text-box";

    private final By fullNameInput = By.id("userName");
    private final By emailInput = By.id("userEmail");
    private final By currentAddressInput = By.id("currentAddress");
    private final By permanentAddressInput = By.id("permanentAddress");
    private final By submitBtn = By.id("submit");
    private final By outputBox = By.id("output");
    private final By outputName = By.id("name");
    private final By outputEmail = By.id("email");
    private final By outputCurrentAddress = By.cssSelector("p#currentAddress");
    private final By outputPermanentAddress = By.cssSelector("p#permanentAddress");

    public DemoQA_TextBoxPage(WebDriver driver) {
        super(driver, 15);
    }

    public DemoQA_TextBoxPage open() {
        driver.get(URL);
        waitVisible(fullNameInput);
        return this;
    }

    public DemoQA_TextBoxPage fillAndSubmit(String fullName, String email, String currentAddr, String permanentAddr) {
        type(fullNameInput, fullName);
        type(emailInput, email);
        type(currentAddressInput, currentAddr);
        type(permanentAddressInput, permanentAddr);
        jsClick(submitBtn);
        waitVisible(outputBox);
        return this;
    }

    public String getOutputName() {
        return getText(outputName);
    }

    public String getOutputEmail() {
        return getText(outputEmail);
    }

    public String getOutputCurrentAddress() {
        return getText(outputCurrentAddress);
    }

    public String getOutputPermanentAddress() {
        return getText(outputPermanentAddress);
    }
}
