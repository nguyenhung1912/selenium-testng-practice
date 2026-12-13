package Bai8_OrangeHRM_POM_Maven.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import Bai8_OrangeHRM_POM_Maven.base.OrangeHRMBaseTest;
import Bai8_OrangeHRM_POM_Maven.pages.MyInfoPage;

public class OrangeHRM_MyInfoTest extends OrangeHRMBaseTest {

    @Test(description = "Kiem tra Personal Details va doc Full Name, Employee ID")
    public void testVerifyPersonalDetails() {
        MyInfoPage myInfoPage = loginPage.login(ADMIN_USER, ADMIN_PASS).goToMyInfo();
        Assert.assertTrue(myInfoPage.isPersonalDetailsDisplayed());

        String fullName = myInfoPage.getFullName();
        String employeeId = myInfoPage.getEmployeeId();
        Assert.assertFalse(fullName.isBlank(), "Full Name khong duoc rong.");
        Assert.assertFalse(employeeId.isBlank(), "Employee ID khong duoc rong.");
        System.out.println("My Info: Full Name = " + fullName + " | Employee ID = " + employeeId);
    }
}
