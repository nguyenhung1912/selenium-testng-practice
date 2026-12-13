package Bai9_DataDriven_Gmail.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Hop thoai "New Message" - soan thu, dinh kem tep va gui. */
public class GmailComposePage extends GmailAppPage {

    private final By dialog = By.cssSelector("div[role='dialog'][aria-label='New Message']");
    private final By toField = By.name("to");
    private final By subjectField = By.name("subjectbox");
    private final By bodyField = By.cssSelector("div[aria-label='Message Body']");
    private final By fileInput = By.cssSelector("input[type='file'][name='Filedata']");
    private final By attachmentNames = By.cssSelector("#attachmentList b.vI");
    private final By sendBtn = By.id("sendBtn");
    private final By closeBtn = By.id("closeCompose");
    private final By errorDialog = By.id("composeError");
    private final By errorMsg = By.id("composeErrorMsg");
    private final By errorOk = By.id("composeErrorOk");

    public GmailComposePage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilOpened() {
        waitVisible(dialog);
    }

    public GmailComposePage enterRecipients(String to) {
        type(toField, to);
        return this;
    }

    public GmailComposePage enterSubject(String subject) {
        type(subjectField, subject);
        return this;
    }

    public GmailComposePage enterBody(String body) {
        type(bodyField, body);
        return this;
    }

    /** Dinh kem 1 tep: sendKeys duong dan tuyet doi vao input type=file. */
    public GmailComposePage attachFile(String absolutePath) {
        int before = driver.findElements(attachmentNames).size();
        driver.findElement(fileInput).sendKeys(absolutePath);
        wait.until(ExpectedConditions.numberOfElementsToBe(attachmentNames, before + 1));
        return this;
    }

    public List<String> getAttachmentNames() {
        return getTexts(attachmentNames);
    }

    public void clickSend() {
        click(sendBtn);
    }

    /** Gui thu va tra ve noi dung toast "Message sent". */
    public String sendAndGetConfirmation() {
        clickSend();
        return waitForToast("Message sent");
    }

    public boolean isErrorDialogDisplayed() {
        try {
            waitVisible(errorDialog);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getErrorMessage() {
        return getText(errorMsg);
    }

    public GmailComposePage acceptError() {
        click(errorOk);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(errorDialog));
        return this;
    }

    public boolean isOpened() {
        return isDisplayed(dialog);
    }

    public GmailInboxPage close() {
        click(closeBtn);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
        return new GmailInboxPage(driver, timeout);
    }
}
