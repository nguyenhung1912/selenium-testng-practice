package Bai9_DataDriven_Gmail.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Thanh phan chung cua cac trang sau khi dang nhap: header (tai khoan, Sign out), menu trai, thong bao toast. */
public abstract class GmailAppPage extends BasePage {

    protected final By composeBtn = By.id("composeBtn");
    protected final By navSent = By.id("navSent");
    protected final By navContacts = By.id("navContacts");
    protected final By accountBtn = By.id("accountBtn");
    protected final By signOutBtn = By.id("signOutBtn");
    protected final By toastMsg = By.id("toastMsg");
    protected final By searchInput = By.name("q");

    protected GmailAppPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    /** Email dang dang nhap, lay tu aria-label cua avatar: "Google Account: Ten (email)". */
    public String getLoggedInEmail() {
        String label = waitVisible(accountBtn).getDomAttribute("aria-label");
        return label.substring(label.indexOf('(') + 1, label.indexOf(')'));
    }

    public GmailInboxPage goToSent() {
        click(navSent);
        wait.until(ExpectedConditions.textToBe(By.id("folderTitle"), "Sent"));
        return new GmailInboxPage(driver, timeout);
    }

    public GmailContactsPage goToContacts() {
        click(navContacts);
        GmailContactsPage page = new GmailContactsPage(driver, timeout);
        page.waitUntilListLoaded();
        return page;
    }

    /** Cho toast co noi dung mong muon xuat hien va tra ve noi dung do. */
    public String waitForToast(String expected) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(toastMsg));
        wait.until(ExpectedConditions.textToBe(toastMsg, expected));
        return driver.findElement(toastMsg).getText().trim();
    }

    /** Logout: click avatar -> Sign out. */
    public GmailLoginPage logout() {
        click(accountBtn);
        click(signOutBtn);
        GmailLoginPage login = new GmailLoginPage(driver, timeout);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("identifierId")));
        return login;
    }
}
