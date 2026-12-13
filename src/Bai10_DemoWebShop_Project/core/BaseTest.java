package Bai10_DemoWebShop_Project.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;

import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsRegisterPage;
import common.ConfigReader;
import common.DriverManager;
import common.ExcelUtils;

/**
 * Lop co so cho toan bo cac module kiem thu Demo Web Shop (Bai 10).
 * Tai su dung DriverManager, ConfigReader va ExcelUtils tu package common.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    public static final String CONFIG_PATH = "src/Bai10_DemoWebShop_Project/testdata/config.properties";

    protected WebDriver driver;
    protected ConfigReader config;
    protected int timeout;
    protected String baseUrl;
    private final Map<String, String[]> excelResults = new LinkedHashMap<>();
    private final Map<String, String[]> summaryResults = new LinkedHashMap<>();

    protected String sheetName() {
        return null;
    }

    @BeforeSuite(alwaysRun = true)
    public void prepareResultWorkbook() {
        ConfigReader cfg = new ConfigReader(CONFIG_PATH);
        ExcelUtils.initializeResults(cfg.get("excel.path"), cfg.get("excel.result.path"));
    }

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        excelResults.clear();
        summaryResults.clear();
        config = new ConfigReader(CONFIG_PATH);
        timeout = config.getInt("explicit.wait", 15);
        baseUrl = config.get("demowebshop.url");
        driver = DriverManager.initDriver(
                config.get("browser", "edge"),
                config.getBoolean("headless", false),
                config.getInt("implicit.wait", 0),
                config.getInt("pageload.timeout", 60));
        System.out.println("[BAI 10 - DemoWebShop] " + getClass().getSimpleName());
    }

    @DataProvider(name = "excelData")
    public Object[][] excelData() {
        if (sheetName() == null) {
            throw new IllegalStateException("Lop test chua khai bao sheetName()");
        }
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return ExcelUtils.getTestData(cfg.get("excel.path"), sheetName());
    }

    /** Tao nhanh 1 tai khoan sach ngau nhien va giu trang thai da dang nhap. */
    protected String registerAndStayLoggedIn(String prefix, String firstName, String lastName, String password) {
        driver.manage().deleteAllCookies();
        String email = prefix + "." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        driver.get(baseUrl + "/register");
        DwsRegisterPage reg = new DwsRegisterPage(driver, timeout);
        reg.waitUntilLoaded();
        reg.fillForm("M", firstName, lastName, email, password, password).clickRegister();
        Assert.assertTrue(reg.isRegistrationSuccess(), "Khong tao duoc tai khoan test: " + email);
        DwsHomePage home = reg.clickContinue();
        Assert.assertTrue(home.isLoggedIn(), "Tai khoan moi phai tu dong dang nhap.");
        return email;
    }

    protected void step(String message) {
        System.out.println("   -> " + message);
        ExtentReportManager.logInfo(message);
    }

    protected void recordActual(String actual) {
        Reporter.getCurrentTestResult().setAttribute("actual", actual);
    }

    void recordResult(ITestResult result) {
        String tcId = null;
        if (result.getParameters().length > 0 && result.getParameters()[0] instanceof Map<?, ?> map) {
            Object id = map.get("TC_ID");
            if (id != null) {
                tcId = String.valueOf(id);
            }
        }
        String status = result.getStatus() == ITestResult.SUCCESS ? "PASS"
                : result.getStatus() == ITestResult.FAILURE ? "FAIL" : "SKIP";
        Object detail = result.getThrowable() == null ? result.getAttribute("actual") : result.getThrowable();
        String actual = detail == null ? "" : detail.toString().split("\\R", 2)[0];
        String key = tcId != null ? tcId : getClass().getSimpleName() + "." + result.getMethod().getMethodName();
        String[] outcome = { status, actual };
        summaryResults.put(key, outcome);
        if (tcId != null) {
            excelResults.put(tcId, outcome);
        }
        System.out.println("   [" + status + "] " + key + " | " + actual);
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        try {
            if (config != null) {
                if (sheetName() != null) {
                    ExcelUtils.writeResults(config.get("excel.path"), config.get("excel.result.path"),
                            sheetName(), excelResults);
                }
                ExcelUtils.writeResults(config.get("excel.path"), config.get("excel.result.path"),
                        "ExecutionSummary", summaryResults);
            }
        } finally {
            DriverManager.quitDriver();
        }
    }
}
