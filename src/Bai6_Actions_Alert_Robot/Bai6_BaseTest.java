package Bai6_Actions_Alert_Robot;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import common.DriverManager;

public abstract class Bai6_BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    protected int waitSeconds() {
        return 15;
    }

    @BeforeClass(alwaysRun = true)
    public void setupDriver() {
        driver = DriverManager.initDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(waitSeconds()));
    }

    @AfterClass(alwaysRun = true)
    public void tearDownDriver() {
        DriverManager.quitDriver();
    }
}
