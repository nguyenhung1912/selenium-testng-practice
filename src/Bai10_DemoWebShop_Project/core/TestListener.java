package Bai10_DemoWebShop_Project.core;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Map;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.IConfigurationListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;

import common.ConfigReader;
import common.DriverManager;

/**
 * TestNG Listener cho Du an Bai 10: ghi ExtentReports, luu ket qua Excel va chup anh Base64 khi FAIL.
 */
public class TestListener implements ITestListener, ISuiteListener, IConfigurationListener {

    @Override
    public void onStart(ISuite suite) {
        ExtentReportManager.startReport();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = buildTestDisplayName(result);
        String desc = result.getMethod().getDescription();
        String category = result.getTestClass().getRealClass().getSimpleName();
        ExtentReportManager.createTest(testName, desc != null ? desc : "", category);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        recordResult(result);
        if (ExtentReportManager.getTest() != null) {
            Object actual = result.getAttribute("actual");
            String msg = actual != null ? "PASSED - " + actual : "PASSED";
            ExtentReportManager.getTest().log(Status.PASS, msg);
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        recordResult(result);
        if (ExtentReportManager.getTest() != null) {
            String fileTag = buildSafeFileName(result);
            String base64 = captureScreenshot(fileTag);
            if (base64 != null) {
                ExtentReportManager.getTest().fail(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64, fileTag).build());
            } else {
                ExtentReportManager.getTest().fail(result.getThrowable());
            }
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        recordResult(result);
        if (ExtentReportManager.getTest() == null) {
            onTestStart(result);
        }
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.SKIP,
                    result.getThrowable() != null ? result.getThrowable().getMessage() : "Test skipped");
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReportManager.flush();
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        ExtentReportManager.createTest("CONFIG: " + result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getMethod().getMethodName(), "Loi setup/teardown", "Configuration")
                .fail(result.getThrowable());
        ExtentReportManager.removeTest();
    }

    private void recordResult(ITestResult result) {
        if (result.getInstance() instanceof BaseTest baseTest) {
            baseTest.recordResult(result);
        }
    }

    private String buildTestDisplayName(ITestResult result) {
        String method = result.getMethod().getMethodName();
        if (result.getParameters().length > 0 && result.getParameters()[0] instanceof Map<?, ?> row) {
            Object id = row.get("TC_ID");
            Object desc = row.get("Description");
            if (id != null) {
                return id + " - " + (desc != null ? desc : method);
            }
        }
        return method;
    }

    private String buildSafeFileName(ITestResult result) {
        String name = result.getMethod().getMethodName();
        if (result.getParameters().length > 0 && result.getParameters()[0] instanceof Map<?, ?> row) {
            Object id = row.get("TC_ID");
            if (id != null) {
                name = id + "_" + name;
            }
        }
        return name.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private String captureScreenshot(String tag) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            return null;
        }
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            String dir = new ConfigReader(BaseTest.CONFIG_PATH)
                    .get("report.screenshot.dir", "test-output/Bai10_Report/screenshots");
            File dest = new File(dir, tag + "_" + System.currentTimeMillis() + ".png");
            Files.createDirectories(dest.getParentFile().toPath());
            Files.write(dest.toPath(), bytes);
            return Base64.getEncoder().encodeToString(bytes);
        } catch (IOException | WebDriverException e) {
            System.out.println("   >> Khong chup duoc man hinh: " + e.getMessage());
            return null;
        }
    }
}
