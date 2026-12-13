package Bai9_DataDriven_Gmail.tests;

import java.util.Map;
import java.util.List;

import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import Bai9_DataDriven_Gmail.base.BaseTest;
import Bai9_DataDriven_Gmail.pages.GmailComposePage;
import Bai9_DataDriven_Gmail.pages.GmailInboxPage;
import Bai9_DataDriven_Gmail.pages.GmailMailPage;

/**
 * Bai 9 - Tinh nang 3: NHAN THU (Receiving an email).
 * Kich ban: Gmail duoc mo len -> Login -> Kiem tra email -> Doc email -> Logout.
 *
 * - Test 1 (data-driven Excel, sheet "ReceiveEmail"): moi nguoi dung kiem tra 1 thu mong doi trong Inbox.
 * - Test 2 (data-driven Properties): tai khoan A (sender.*) gui thu cho tai khoan B (receiver.*),
 *   B dang nhap va xac nhan da nhan dung thu => kiem thu nhan thu end-to-end.
 */
public class Bai9_ReceiveEmailTest extends BaseTest {

    @Override
    protected String sheetName() {
        return "ReceiveEmail";
    }

    @Test(priority = 1, dataProvider = "excelData", description = "Kiem tra va doc email trong Inbox cua nhieu nguoi dung")
    public void receiveAndReadEmail(Map<String, String> data) {
        String user = data.get("Email");
        String sender = data.get("Sender");
        String subject = data.get("Subject");
        String attachment = data.getOrDefault("Attachment", "");
        System.out.println(">> " + data.get("TC_ID") + ": " + data.get("Description") + " | User: " + user);

        // Gmail duoc mo len -> Login
        GmailInboxPage inbox = openGmail().login(user, data.get("Password"));
        Assert.assertEquals(inbox.getLoggedInEmail(), user);
        Assert.assertEquals(inbox.getFolderTitle(), "Inbox");

        // Kiem tra email
        Assert.assertTrue(inbox.waitForMail(sender, subject), "Khong tim thay thu '" + subject + "' tu " + sender);
        int unreadBefore = inbox.getUnreadBadge();
        Assert.assertTrue(inbox.isMailUnread(sender, subject), "Thu moi nhan phai o trang thai CHUA DOC");
        Assert.assertEquals(inbox.hasAttachmentIcon(sender, subject), !attachment.isEmpty(), "Bieu tuong dinh kem khong dung");

        // Doc email
        GmailMailPage mail = inbox.openMail(sender, subject);
        Assert.assertEquals(mail.getSubject(), subject, "Sai tieu de thu");
        Assert.assertEquals(mail.getSenderName(), sender, "Sai ten nguoi gui");
        Assert.assertTrue(mail.getRecipientEmails().contains(user), "Thu phai duoc gui toi " + user);
        Assert.assertTrue(mail.getBody().contains(data.get("BodyContains")), "Noi dung thu khong chua: " + data.get("BodyContains"));
        Assert.assertEquals(mail.getAttachmentNames(), attachment.isEmpty() ? List.of() : List.of(attachment),
                "Danh sach tep dinh kem khong dung.");

        // Sau khi doc: thu chuyen sang DA DOC, so thu chua doc giam 1
        inbox = mail.backToInbox();
        Assert.assertTrue(inbox.waitForMail(sender, subject), "Thu phai van nam trong Inbox sau khi doc.");
        Assert.assertFalse(inbox.isMailUnread(sender, subject), "Thu da doc phai chuyen sang trang thai DA DOC");
        Assert.assertEquals(inbox.getUnreadBadge(), unreadBefore - 1, "So thu chua doc phai giam 1");
        Reporter.getCurrentTestResult().setAttribute("actual", "Doc thu thanh cong. Unread: " + unreadBefore + " -> " + (unreadBefore - 1));

        // Logout
        Assert.assertTrue(inbox.logout().isDisplayed(), "Sau khi Logout phai quay ve trang dang nhap");
    }

    @Test(priority = 2, description = "E2E: A gui thu cho B (tai khoan lay tu config.properties), B dang nhap va doc thu")
    public void sendThenReceive_DataFromProperties() {
        String senderEmail = config.get("sender.email");
        String receiverEmail = config.get("receiver.email");
        String subject = config.get("e2e.subject.prefix") + " " + System.currentTimeMillis();
        String body = config.get("e2e.body");
        String attachment = config.get("e2e.attachment");
        System.out.println(">> E2E (Properties): " + senderEmail + " -> " + receiverEmail + " | " + subject);

        // Nguoi gui: Login -> Compose -> Send -> Logout
        GmailInboxPage inbox = openGmail().login(senderEmail, config.get("sender.password"));
        Assert.assertEquals(inbox.getLoggedInEmail(), senderEmail, "Dang nhap sai tai khoan nguoi gui");
        GmailComposePage compose = inbox.clickCompose();
        compose.enterRecipients(receiverEmail).enterSubject(subject).enterBody(body).attachFile(attachmentPath(attachment));
        Assert.assertEquals(compose.sendAndGetConfirmation(), "Message sent");
        Assert.assertTrue(inbox.logout().isDisplayed(), "Nguoi gui phai dang xuat thanh cong.");

        // Nguoi nhan: Login -> Kiem tra email -> Doc email -> Logout
        inbox = openGmail().login(receiverEmail, config.get("receiver.password"));
        Assert.assertEquals(inbox.getLoggedInEmail(), receiverEmail);
        Assert.assertTrue(inbox.waitForMail(null, subject), "Nguoi nhan khong nhan duoc thu");
        Assert.assertTrue(inbox.isMailUnread(null, subject), "Thu moi phai o trang thai chua doc");
        Assert.assertEquals(inbox.getAllSubjects().get(0), subject, "Thu moi nhat phai nam dau Inbox");

        GmailMailPage mail = inbox.openMail(null, subject);
        Assert.assertEquals(mail.getSubject(), subject);
        Assert.assertEquals(mail.getRecipientEmails(), List.of(receiverEmail));
        Assert.assertEquals(mail.getSenderEmail(), senderEmail, "Sai dia chi nguoi gui");
        Assert.assertEquals(mail.getBody(), body, "Sai noi dung thu");
        Assert.assertEquals(mail.getAttachmentNames(), List.of(attachment), "Sai tep dinh kem");
        inbox = mail.backToInbox();

        // Tim kiem thu theo tu khoa
        inbox.search(config.get("e2e.subject.prefix"));
        Assert.assertTrue(inbox.findMail(null, subject) != null, "Tim kiem phai tra ve thu vua nhan");

        Assert.assertTrue(inbox.logout().isDisplayed());
        Reporter.getCurrentTestResult().setAttribute("actual", "Gui, nhan, doc va tim kiem thu thanh cong (Properties).");
        System.out.println("   >> E2E PASSED: " + receiverEmail + " da nhan va doc thu tu " + senderEmail);
    }
}
