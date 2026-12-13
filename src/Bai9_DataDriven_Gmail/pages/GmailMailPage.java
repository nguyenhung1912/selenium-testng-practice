package Bai9_DataDriven_Gmail.pages;

import java.util.List;
import java.util.Arrays;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Trang doc noi dung 1 email. */
public class GmailMailPage extends GmailAppPage {

    private final By subject = By.cssSelector("h2.hP");
    private final By sender = By.cssSelector("span.gD");
    private final By toLine = By.id("mailTo");
    private final By body = By.cssSelector("div.a3s");
    private final By attachments = By.cssSelector("#mailAttachments span.aV3");
    private final By backBtn = By.id("backBtn");

    public GmailMailPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(subject);
        waitVisible(body);
    }

    public String getSubject() {
        return getText(subject);
    }

    public String getSenderName() {
        return waitVisible(sender).getDomAttribute("name");
    }

    public String getSenderEmail() {
        return waitVisible(sender).getDomAttribute("email");
    }

    public List<String> getRecipientEmails() {
        return Arrays.stream(getText(toLine).replaceFirst("^to ", "").split(","))
                .map(String::trim).map(value -> value.toLowerCase(Locale.ROOT)).toList();
    }

    public String getBody() {
        return getText(body);
    }

    public List<String> getAttachmentNames() {
        return getTexts(attachments);
    }

    public GmailInboxPage backToInbox() {
        click(backBtn);
        GmailInboxPage inbox = new GmailInboxPage(driver, timeout);
        inbox.waitUntilLoaded();
        return inbox;
    }

}
