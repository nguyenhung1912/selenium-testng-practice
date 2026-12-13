package Bai9_DataDriven_Gmail.base;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.DataProvider;

import Bai9_DataDriven_Gmail.pages.GmailLoginPage;
import common.ConfigReader;
import common.DriverManager;
import common.ExcelUtils;

/** BaseTest cho bo kiem thu Data-Driven (Excel + Properties) tren Gmail Demo cuc bo. */
public abstract class BaseTest {
    public static final String CONFIG_PATH = "src/Bai9_DataDriven_Gmail/testdata/config.properties";

    protected WebDriver driver;
    protected ConfigReader config;
    protected String appUrl;
    private final Map<String, String[]> excelResults = new LinkedHashMap<>();

    protected abstract String sheetName();

    @BeforeSuite(alwaysRun = true)
    public void prepareResults() {
        ConfigReader cfg = new ConfigReader(CONFIG_PATH);
        ExcelUtils.initializeResults(cfg.get("excel.path"), cfg.get("excel.result.path"));
    }

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        config = new ConfigReader(CONFIG_PATH);
        Path app = Path.of(config.get("app.url")).toAbsolutePath().normalize();
        if (!Files.isRegularFile(app)) {
            throw new IllegalArgumentException("Khong tim thay AUT Gmail Demo: " + app);
        }
        appUrl = app.toUri().toString();
        driver = DriverManager.initDriver(config.get("browser", "edge"),
                config.getBoolean("headless", false));
        System.out.println("Gmail Demo | " + getClass().getSimpleName() + " | sheet: " + sheetName());
    }

    @BeforeMethod(alwaysRun = true)
    public void resetDemo() {
        driver.get(appUrl + "?reset=true&case=" + System.nanoTime() + "#/login");
    }

    protected GmailLoginPage openGmail() {
        return new GmailLoginPage(driver, config.getInt("explicit.wait", 10));
    }

    @DataProvider(name = "excelData")
    public Object[][] excelData() {
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return ExcelUtils.getTestData(cfg.get("excel.path"), sheetName());
    }

    protected String attachmentPath(String fileName) {
        Path file = Path.of(config.get("attachment.dir"), fileName.trim()).toAbsolutePath().normalize();
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Khong tim thay tep dinh kem: " + file);
        }
        return file.toString();
    }

    @AfterMethod(alwaysRun = true)
    public void recordResult(ITestResult result) {
        String tcId = "PROPERTIES_E2E";
        if (result.getParameters().length > 0 && result.getParameters()[0] instanceof Map<?, ?> data) {
            tcId = String.valueOf(data.get("TC_ID"));
        }
        String status = switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.FAILURE -> "FAIL";
            default -> "SKIP";
        };
        String actual = result.getThrowable() == null
                ? String.valueOf(result.getAttribute("actual")) : result.getThrowable().getMessage();
        actual = actual == null || actual.equals("null") ? "" : actual.lines().findFirst().orElse("");
        System.out.println("[" + status + "] " + tcId + " | " + actual);
        excelResults.put(tcId, new String[] { status, actual });

        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            takeScreenshot(tcId, result);
        }
    }

    private void takeScreenshot(String tcId, ITestResult result) {
        String safeName = tcId.replaceAll("[^a-zA-Z0-9_-]", "_");
        Path file = Path.of("test-output", "Bai9_Result", "screenshots",
                safeName + "_" + System.currentTimeMillis() + ".png");
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            System.out.println("Screenshot: " + file.toAbsolutePath());
        } catch (IOException | WebDriverException evidenceFailure) {
            result.getThrowable().addSuppressed(evidenceFailure);
            System.out.println("Khong ghi duoc screenshot: " + evidenceFailure.getMessage());
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        try {
            if (config != null) {
                ExcelUtils.writeResults(config.get("excel.path"), config.get("excel.result.path"),
                        sheetName(), excelResults);
            }
        } finally {
            DriverManager.quitDriver();
            driver = null;
        }
    }
}
