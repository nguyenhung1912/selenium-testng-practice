package Bai9_DataDriven_Gmail.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Google Contacts: danh sach, tao moi, xem chi tiet lien he. */
public class GmailContactsPage extends GmailAppPage {

    private final By contactsHeader = By.id("contactsHeader");
    private final By createContactBtn = By.id("createContactBtn");
    private final By contactRows = By.cssSelector("#contactList tr.contact-row");
    // Form tao contact
    private final By firstName = By.name("firstName");
    private final By lastName = By.name("lastName");
    private final By company = By.name("company");
    private final By email = By.name("email");
    private final By phone = By.name("phone");
    private final By saveBtn = By.id("saveContactBtn");
    private final By emailError = By.id("emailError");
    private final By phoneError = By.id("phoneError");
    // Trang chi tiet
    private final By displayName = By.id("contactDisplayName");
    private final By detailEmail = By.id("detailEmail");
    private final By detailPhone = By.id("detailPhone");
    private final By detailCompany = By.id("detailCompany");
    private final By backToContacts = By.id("backToContacts");

    public GmailContactsPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilListLoaded() {
        waitVisible(contactsHeader);
    }

    /** "Contacts (n)" -> n */
    public int getContactCount() {
        String t = getText(contactsHeader);
        return Integer.parseInt(t.replaceAll("\\D+", ""));
    }

    public GmailContactsPage clickCreateContact() {
        click(createContactBtn);
        waitVisible(firstName);
        return this;
    }

    public GmailContactsPage fillContactForm(String first, String last, String comp, String mail, String tel) {
        type(firstName, first);
        type(lastName, last);
        type(company, comp);
        type(email, mail);
        type(phone, tel);
        return this;
    }

    public boolean isSaveEnabled() {
        return driver.findElement(saveBtn).isEnabled();
    }

    public void clickSave() {
        click(saveBtn);
    }

    /** Sau khi Save: tra ve "SAVED" neu chuyen sang trang chi tiet, nguoc lai tra ve thong bao loi. */
    public String saveAndGetOutcome() {
        clickSave();
        wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(displayName),
                    ExpectedConditions.textMatches(emailError, java.util.regex.Pattern.compile(".+")),
                    ExpectedConditions.textMatches(phoneError, java.util.regex.Pattern.compile(".+"))));
        if (isDisplayed(displayName)) {
            return "SAVED";
        }
        String err = driver.findElement(emailError).getText().trim();
        return err.isEmpty() ? driver.findElement(phoneError).getText().trim() : err;
    }

    public String getDisplayedName() {
        return getText(displayName);
    }

    public String getDetailEmail() {
        return getPresentText(detailEmail);
    }

    public String getDetailPhone() {
        return getPresentText(detailPhone);
    }

    public String getDetailCompany() {
        return getPresentText(detailCompany);
    }

    public GmailContactsPage backToList() {
        click(backToContacts);
        waitUntilListLoaded();
        return this;
    }

    public boolean isContactInList(String fullName, String mail) {
        for (WebElement row : driver.findElements(contactRows)) {
            String name = row.findElement(By.cssSelector(".contact-name")).getText().trim();
            String em = row.findElement(By.cssSelector(".contact-email")).getText().trim();
            if (name.equals(fullName) && (mail == null || mail.isEmpty() || em.equalsIgnoreCase(mail))) {
                return true;
            }
        }
        return false;
    }
}
