package Bai9_DataDriven_Gmail.tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import Bai9_DataDriven_Gmail.base.BaseTest;
import Bai9_DataDriven_Gmail.pages.GmailComposePage;
import Bai9_DataDriven_Gmail.pages.GmailInboxPage;
import Bai9_DataDriven_Gmail.pages.GmailLoginPage;
import Bai9_DataDriven_Gmail.pages.GmailMailPage;

/**
 * Bai 9 - Tinh nang 1: SOAN THU (Compose email) - du lieu tu sheet "ComposeEmail".
 * Kich ban: Gmail duoc mo len -> Login -> Soan email -> Viet noi dung, them tep dinh kem -> Send email -> Logout.
 * Moi dong Excel la 1 nguoi dung khac nhau voi tham so khac nhau (nguoi nhan, tieu de, noi dung, tep dinh kem).
 */
public class Bai9_ComposeEmailTest extends BaseTest {

    @Override
    protected String sheetName() {
        return "ComposeEmail";
    }

    @Test(dataProvider = "excelData", description = "Soan va gui email co dinh kem cho nhieu nguoi dung")
    public void composeEmail(Map<String, String> data) {
        String user = data.get("Email");
        String subject = data.get("Subject");
        String expected = data.get("ExpectedResult");
        Assert.assertFalse(expected.isBlank(), "ExpectedResult khong duoc rong.");
        System.out.println(">> " + data.get("TC_ID") + ": " + data.get("Description") + " | User: " + user);

        // Gmail Demo duoc reset truoc moi bo du lieu, sau do dang nhap qua UI.
        GmailLoginPage loginPage = openGmail();
        GmailInboxPage inbox = loginPage.login(user, data.get("Password"));
        Assert.assertEquals(inbox.getLoggedInEmail(), user, "Dang nhap sai tai khoan");

        // 3. Soan email -> 4. Viet noi dung, them tep dinh kem
        GmailComposePage compose = inbox.clickCompose();
        compose.enterRecipients(data.get("To")).enterSubject(subject).enterBody(data.get("Body"));

        List<String> files = new ArrayList<>();
        for (String f : data.getOrDefault("Attachments", "").split(";")) {
            if (!f.isBlank()) {
                files.add(f.trim());
                compose.attachFile(attachmentPath(f));
            }
        }
        Assert.assertEquals(compose.getAttachmentNames(), files, "Danh sach tep dinh kem khong dung");

        // 5. Send email
        String actual;
        if ("Message sent".equals(expected)) {
            actual = compose.sendAndGetConfirmation();
            Assert.assertEquals(actual, "Message sent", "Khong hien thi thong bao gui thanh cong");

            // Kiem tra thu nam trong thu muc Sent voi dung noi dung va tep dinh kem
            GmailInboxPage sent = inbox.goToSent();
            Assert.assertTrue(sent.waitForMail(null, subject), "Thu vua gui phai co trong thu muc Sent");
            Assert.assertEquals(sent.hasAttachmentIcon(null, subject), !files.isEmpty(), "Bieu tuong dinh kem khong dung");
            GmailMailPage mail = sent.openMail(null, subject);
            Assert.assertEquals(mail.getSubject(), subject);
            Assert.assertEquals(mail.getSenderEmail(), user);
            Assert.assertEquals(mail.getBody(), data.get("Body"), "Noi dung thu khong dung");
            Assert.assertEquals(mail.getAttachmentNames(), files, "Tep dinh kem cua thu da gui khong dung");
            List<String> recipients = Arrays.stream(data.get("To").split("[,;]"))
                    .map(String::trim).map(value -> value.toLowerCase(Locale.ROOT)).toList();
            Assert.assertEquals(mail.getRecipientEmails(), recipients, "Danh sach nguoi nhan khong dung.");
            inbox = mail.backToInbox();
        } else {
            compose.clickSend();
            Assert.assertTrue(compose.isErrorDialogDisplayed(), "Phai hien thi hop thoai loi");
            actual = compose.getErrorMessage();
            Reporter.getCurrentTestResult().setAttribute("actual", actual);
            Assert.assertTrue(actual.contains(expected), "Sai thong bao loi. Mong doi chua: [" + expected + "] - Thuc te: [" + actual + "]");
            compose.acceptError();
            Assert.assertTrue(compose.isOpened(), "Hop thoai soan thu van phai mo sau khi bao loi");
            inbox = compose.close();
        }
        Reporter.getCurrentTestResult().setAttribute("actual", actual);

        // 6. Logout
        Assert.assertTrue(inbox.logout().isDisplayed(), "Sau khi Logout phai quay ve trang dang nhap");
    }
}
