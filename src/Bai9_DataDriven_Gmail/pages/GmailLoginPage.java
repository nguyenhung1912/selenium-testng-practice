package Bai9_DataDriven_Gmail.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Trang dang nhap 2 buoc (Email -> Next -> Password -> Next) cua Gmail Demo. */
public class GmailLoginPage extends BasePage {

    private final By emailInput = By.id("identifierId");
    private final By emailNextBtn = By.id("identifierNext");
    private final By passwordInput = By.name("Passwd");
    private final By passwordNextBtn = By.id("passwordNext");
    private final By headingText = By.id("headingText");

    public GmailLoginPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public boolean isDisplayed() {
        try {
            waitVisible(emailInput);
            return getText(headingText).equals("Sign in");
        } catch (TimeoutException e) {
            return false;
        }
    }

    public GmailInboxPage login(String email, String password) {
        type(emailInput, email);
        click(emailNextBtn);
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));
        type(passwordInput, password);
        click(passwordNextBtn);
        GmailInboxPage inbox = new GmailInboxPage(driver, timeout);
        inbox.waitUntilLoaded();
        return inbox;
    }
}
