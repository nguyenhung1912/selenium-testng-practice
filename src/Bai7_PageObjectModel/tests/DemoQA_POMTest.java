package Bai7_PageObjectModel.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import Bai7_PageObjectModel.base.Bai7BaseTest;
import Bai7_PageObjectModel.pages.DemoQA_TextBoxPage;

/**
 * Bai 7 - Tai cau truc Bai 3 Lab 3 (DemoQA Text Box) theo mo hinh POM.
 */
public class DemoQA_POMTest extends Bai7BaseTest {

    @Test(description = "Tai cau truc Bai 3 Lab 3: Dien form DemoQA Text Box va doi chieu output qua POM")
    public void testDemoQATextBoxWithPOM() {
        DemoQA_TextBoxPage page = new DemoQA_TextBoxPage(driver)
                .open()
                .fillAndSubmit("VTA Courses", "thuanit15@gmail.com", "Dong Thap", "Can Tho");

        Assert.assertEquals(page.getOutputName(), "Name:VTA Courses");
        Assert.assertEquals(page.getOutputEmail(), "Email:thuanit15@gmail.com");
        Assert.assertEquals(page.getOutputCurrentAddress(), "Current Address :Dong Thap");
        Assert.assertEquals(page.getOutputPermanentAddress(), "Permananet Address :Can Tho");
    }
}
