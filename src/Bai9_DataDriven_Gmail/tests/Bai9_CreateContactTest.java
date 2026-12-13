package Bai9_DataDriven_Gmail.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import Bai9_DataDriven_Gmail.base.BaseTest;
import Bai9_DataDriven_Gmail.pages.GmailContactsPage;
import Bai9_DataDriven_Gmail.pages.GmailInboxPage;

/**
 * Bai 9 - Tinh nang 2: TAO CONTACT - du lieu tu sheet "CreateContact".
 * Kich ban: Gmail duoc mo len -> Login -> Chon Contacts -> Tao contact -> Save -> Logout.
 */
public class Bai9_CreateContactTest extends BaseTest {

    @Override
    protected String sheetName() {
        return "CreateContact";
    }

    @Test(dataProvider = "excelData", description = "Tao contact moi cho nhieu nguoi dung voi tham so khac nhau")
    public void createContact(Map<String, String> data) {
        String user = data.get("Email");
        String first = data.get("FirstName");
        String last = data.get("LastName");
        String fullName = (first + " " + last).trim();
        String expected = data.get("ExpectedResult");
        System.out.println(">> " + data.get("TC_ID") + ": " + data.get("Description") + " | User: " + user);

        // Gmail duoc mo len -> Login
        GmailInboxPage inbox = openGmail().login(user, data.get("Password"));
        Assert.assertEquals(inbox.getLoggedInEmail(), user);

        // Chon Contacts -> Tao contact
        GmailContactsPage contacts = inbox.goToContacts();
        Assert.assertEquals(contacts.getTitle(), "Google Contacts");
        int before = contacts.getContactCount();
        contacts.clickCreateContact();
        Assert.assertFalse(contacts.isSaveEnabled(), "Nut Save phai bi vo hieu khi form con trong");

        contacts.fillContactForm(first, last, data.get("Company"), data.get("ContactEmail"), data.get("Phone"));
        Assert.assertTrue(contacts.isSaveEnabled(), "Nut Save phai duoc kich hoat sau khi nhap du lieu");

        // Save
        String actual = contacts.saveAndGetOutcome();
        Reporter.getCurrentTestResult().setAttribute("actual", actual);
        Assert.assertEquals(actual, expected, "Ket qua luu contact khong dung.");

        if ("SAVED".equals(expected)) {
            Assert.assertEquals(contacts.waitForToast("Contact saved"), "Contact saved");
            Assert.assertEquals(contacts.getDisplayedName(), fullName, "Ten contact hien thi khong dung");
            Assert.assertEquals(contacts.getDetailEmail(), data.get("ContactEmail"));
            Assert.assertEquals(contacts.getDetailPhone(), data.get("Phone"));
            Assert.assertEquals(contacts.getDetailCompany(), data.get("Company"));

            contacts.backToList();
            Assert.assertEquals(contacts.getContactCount(), before + 1, "So luong contact phai tang them 1");
            Assert.assertTrue(contacts.isContactInList(fullName, data.get("ContactEmail")), "Contact moi phai co trong danh sach");
            actual = "SAVED - Contacts (" + (before + 1) + ")";
            Reporter.getCurrentTestResult().setAttribute("actual", actual);
        } else {
            contacts = contacts.goToContacts();
            Assert.assertEquals(contacts.getContactCount(), before, "Contact khong hop le khong duoc luu.");
        }

        // Logout
        Assert.assertTrue(contacts.logout().isDisplayed(), "Sau khi Logout phai quay ve trang dang nhap");
    }
}
