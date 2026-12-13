package Bai8_OrangeHRM_POM_Maven.tests;

import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import Bai8_OrangeHRM_POM_Maven.base.OrangeHRMBaseTest;
import Bai8_OrangeHRM_POM_Maven.pages.PIMPage;

public class OrangeHRM_PIMTest extends OrangeHRMBaseTest {

    private PIMPage pimPage;
    private String createdEmployeeId;
    private String createdEmployeeName;

    @Test(description = "Them nhan vien moi voi ID rieng, kiem tra luu thanh cong va tim theo ID")
    public void testAddAndSearchEmployee() {
        pimPage = loginPage.login(ADMIN_USER, ADMIN_PASS).goToPIM();
        Assert.assertTrue(pimPage.isPIMPageDisplayed());

        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String firstName = "Auto";
        String lastName = "Tester" + suffix;
        createdEmployeeId = "AT" + suffix;
        createdEmployeeName = firstName + " " + lastName;
        System.out.println("PIM test employee: " + createdEmployeeId + " | " + createdEmployeeName);

        pimPage.addNewEmployee(firstName, lastName, createdEmployeeId);
        Assert.assertEquals(pimPage.getSavedEmployeeId(), createdEmployeeId,
                "Trang Personal Details phai hien thi ID nhan vien vua luu.");

        pimPage.searchEmployeeById(createdEmployeeId);
        Assert.assertEquals(pimPage.getResultsCount(), 1, "Phai tim thay duy nhat nhan vien vua tao.");
        Assert.assertTrue(pimPage.isEmployeeInResults(createdEmployeeId, createdEmployeeName),
                "Ket qua phai khop chinh xac ca Employee ID va ho ten.");
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupCreatedEmployee() {
        if (createdEmployeeId != null && pimPage != null) {
            boolean removed = pimPage.deleteCreatedEmployee(createdEmployeeId, createdEmployeeName);
            System.out.println("PIM cleanup: " + (removed ? "deleted " : "not found ") + createdEmployeeId);
            createdEmployeeId = null;
            createdEmployeeName = null;
        }
    }
}
