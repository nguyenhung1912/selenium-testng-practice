package Bai7_PageObjectModel.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import common.DriverManager;

public abstract class Bai7BaseTest {

    protected WebDriver driver;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        driver = DriverManager.initDriver();
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverManager.quitDriver();
    }
}
