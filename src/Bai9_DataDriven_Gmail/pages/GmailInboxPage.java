package Bai9_DataDriven_Gmail.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Trang danh sach thu (Inbox / Sent / ket qua tim kiem). */
public class GmailInboxPage extends GmailAppPage {

    private final By folderTitle = By.id("folderTitle");
    private final By mailRows = By.cssSelector("#mailList tr.zA");
    private final By inboxCount = By.id("inboxCount");

    public GmailInboxPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(folderTitle));
        wait.until(ExpectedConditions.visibilityOfElementLocated(composeBtn));
    }

    public boolean isLoaded() {
        return isDisplayed(folderTitle) && isDisplayed(composeBtn);
    }

    public String getFolderTitle() {
        return getText(folderTitle);
    }

    public GmailComposePage clickCompose() {
        click(composeBtn);
        GmailComposePage compose = new GmailComposePage(driver, timeout);
        compose.waitUntilOpened();
        return compose;
    }

    /** So thu chua doc hien thi canh menu Inbox (0 neu trong). */
    public int getUnreadBadge() {
        String t = driver.findElement(inboxCount).getText().trim();
        return t.isEmpty() ? 0 : Integer.parseInt(t);
    }

    /** Tim dong thu theo tieu de (va ten nguoi gui neu khac null). */
    public WebElement findMail(String sender, String subject) {
        for (WebElement row : driver.findElements(mailRows)) {
            String rowSubject = row.findElement(By.cssSelector("span.bog")).getText().trim();
            String rowSender = row.findElement(By.cssSelector("td.yW span")).getText().trim();
            if (rowSubject.equals(subject) && (sender == null || rowSender.equals(sender))) {
                return row;
            }
        }
        return null;
    }

    /** Cho toi da timeout giay de thu xuat hien trong danh sach (thu duoc "gui" bat dong bo). */
    public boolean waitForMail(String sender, String subject) {
        wait.until(d -> findMail(sender, subject) != null);
        return true;
    }

    public boolean isMailUnread(String sender, String subject) {
        WebElement row = findMail(sender, subject);
        return row != null && row.getAttribute("class").contains("zE");
    }

    public boolean hasAttachmentIcon(String sender, String subject) {
        WebElement row = findMail(sender, subject);
        return row != null && !row.findElements(By.cssSelector(".att-ico")).isEmpty();
    }

    /** Mo (doc) thu theo tieu de. */
    public GmailMailPage openMail(String sender, String subject) {
        WebElement row = findMail(sender, subject);
        if (row == null) {
            throw new IllegalStateException("Khong tim thay thu '" + subject + "' tu '" + sender + "' trong " + getFolderTitle());
        }
        row.click();
        GmailMailPage mail = new GmailMailPage(driver, timeout);
        mail.waitUntilLoaded();
        return mail;
    }

    public GmailInboxPage search(String keyword) {
        WebElement box = waitVisible(searchInput);
        box.clear();
        box.sendKeys(keyword, Keys.ENTER);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(folderTitle, "Search results"));
        return this;
    }

    public List<String> getAllSubjects() {
        return getTexts(By.cssSelector("#mailList tr.zA span.bog"));
    }
}
