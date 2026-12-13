package Bai8_OrangeHRM_POM_Maven.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import Bai8_OrangeHRM_POM_Maven.base.OrangeHRMBaseTest;
import Bai8_OrangeHRM_POM_Maven.pages.AdminPage;

public class OrangeHRM_AdminTest extends OrangeHRMBaseTest {

    @Test(description = "Tim dung username Admin va kiem tra Reset bo loc tren module Admin")
    public void testSystemUsersSearchAndReset() {
        AdminPage adminPage = loginPage.login(ADMIN_USER, ADMIN_PASS).goToAdmin();
        Assert.assertTrue(adminPage.isAdminPageDisplayed());

        adminPage.searchUser(ADMIN_USER);
        Assert.assertEquals(adminPage.getUsernames(), List.of(ADMIN_USER),
                "Ket qua phai chua dung username Admin.");
        Assert.assertEquals(adminPage.getResultsCount(), 1);

        adminPage.resetFilter();
        Assert.assertEquals(adminPage.getUsernameFilter(), "", "Reset phai xoa tu khoa tim kiem.");
        Assert.assertTrue(adminPage.getResultsCount() > 0, "Reset phai tai lai danh sach nguoi dung.");
        Assert.assertTrue(adminPage.isUsernameFound(ADMIN_USER), "Danh sach sau Reset phai co Admin.");
    }
}
