package Bai10_DemoWebShop_Project.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsAccountPage;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsLoginPage;

/**
 * Module 7: Quan ly Tai khoan (My Account) - Cap nhat Customer Info, Them/Xoa Address, Doi Mat khau.
 */
public class Dws_07_MyAccountTest extends BaseTest {

    @Test(priority = 1, description = "ACC_01 - Cap nhat ho ten trong Customer Info va kiem tra luu ben vung sau F5")
    public void testUpdateCustomerInfo() {
        String pass = config.get("demowebshop.default.password", "AutoTest@123");
        registerAndStayLoggedIn("bai10.accinfo", "OldFirst", "OldLast", pass);

        step("Mo My Account -> Customer Info va doi ten thanh UpdatedFirst / UpdatedLast");
        DwsAccountPage account = new DwsHomePage(driver, timeout).goToMyAccount().openCustomerInfo();
        account.updateCustomerName("UpdatedFirst", "UpdatedLast");

        driver.navigate().refresh();
        account.openCustomerInfo();
        Assert.assertEquals(account.getFirstNameValue(), "UpdatedFirst", "First Name chua duoc luu");
        Assert.assertEquals(account.getLastNameValue(), "UpdatedLast", "Last Name chua duoc luu");
        recordActual("Customer Info updated & persisted after refresh");
    }

    @Test(priority = 2, description = "ACC_02 - Them dia chi giao hang moi, chinh sua dia chi va xac nhan luu ben vung")
    public void testAddAndEditAddress() {
        String pass = config.get("demowebshop.default.password", "AutoTest@123");
        String email = registerAndStayLoggedIn("bai10.accaddr", "Address", "Owner", pass);

        step("Mo My Account -> Addresses va them dia chi moi tai Can Tho");
        DwsAccountPage account = new DwsHomePage(driver, timeout).goToMyAccount().openAddresses();
        Assert.assertEquals(account.getAddressCount(), 0, "Tai khoan moi chua co dia chi nao");

        account.addAddress("Address", "Owner", email, "Viet Nam",
                "Can Tho", "99 Tran Hung Dao", "900000", "0988777666");
        Assert.assertEquals(account.getAddressCount(), 1, "Phai co 1 dia chi sau khi them");
        Assert.assertTrue(account.hasAddressContaining("99 Tran Hung Dao"), "Dia chi moi chua hien thi");

        // Luu y: endpoint /customer/addressdelete tren server Demo Web Shop hay bi timeout, nen kiem thu cap nhat (Edit)
        step("Chinh sua dia chi sang Ho Chi Minh va xac nhan du lieu cap nhat sau F5");
        account.editAddressContaining("99 Tran Hung Dao", "Ho Chi Minh", "123 Le Loi", "0911222333");
        driver.navigate().refresh();
        account.openAddresses();
        Assert.assertEquals(account.getAddressCount(), 1);
        Assert.assertTrue(account.hasAddressContaining("123 Le Loi"), "Dia chi moi sau khi Edit chua duoc luu");
        Assert.assertTrue(account.hasAddressContaining("Ho Chi Minh"), "Thanh pho sau khi Edit chua duoc luu");
        recordActual("Address Add -> Edit -> Verify after refresh OK");
    }

    @Test(priority = 3, description = "ACC_03 - Doi mat khau -> Logout -> xac nhan mat khau cu bi tu choi & mat khau moi dang nhap thanh cong")
    public void testChangePasswordAndVerifyLogin() {
        String oldPass = config.get("demowebshop.default.password", "AutoTest@123");
        String newPass = "NewSecure@456";
        String email = registerAndStayLoggedIn("bai10.accpwd", "Pass", "Changer", oldPass);

        step("Mo My Account -> Change Password va doi sang mat khau moi");
        DwsAccountPage account = new DwsHomePage(driver, timeout).goToMyAccount().openChangePassword();
        String result = account.changePassword(oldPass, newPass);
        Assert.assertEquals(result, "Password was changed", "Thong bao doi mat khau khong dung");

        step("Logout -> thu dang nhap bang mat khau cu (phai that bai)");
        DwsHomePage home = new DwsHomePage(driver, timeout).logout();
        DwsLoginPage login = home.goToLogin();
        login.enterEmail(email).enterPassword(oldPass).clickLogin();
        Assert.assertTrue(login.getErrorMessage().contains("The credentials provided are incorrect"),
                "Mat khau cu phai bi tu choi sau khi doi mat khau");

        step("Dang nhap bang mat khau moi (phai thanh cong)");
        home = login.loginSuccess(email, newPass);
        Assert.assertTrue(home.isLoggedIn());
        Assert.assertEquals(home.getLoggedInEmail().toLowerCase(), email.toLowerCase());
        home.logout();
        recordActual("Password changed & verified (old rejected, new accepted)");
    }
}
