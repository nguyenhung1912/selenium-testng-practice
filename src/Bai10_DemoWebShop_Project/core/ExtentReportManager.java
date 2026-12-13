package Bai10_DemoWebShop_Project.core;

import java.io.File;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import common.ConfigReader;

/**
 * Quan ly bao cao HTML ExtentReports 5 (SparkReporter) cho Du an Bai 10 (Demo Web Shop).
 */
public final class ExtentReportManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static synchronized void startReport() {
        extent = null;
        TEST.remove();
        getExtent();
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            ConfigReader cfg = new ConfigReader(BaseTest.CONFIG_PATH);
            String reportPath = cfg.get("report.html.path", "test-output/Bai10_Report/Bai10_ExtentReport.html");
            File file = new File(reportPath);
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }

            ExtentSparkReporter spark = new ExtentSparkReporter(file);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Bai 10 - Demo Web Shop Automation Test Report");
            spark.config().setReportName("Du An Kiem Thu Tu Dong E-Commerce - Demo Web Shop");
            spark.config().setTimeStampFormat("dd/MM/yyyy HH:mm:ss");
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Bai 10 - Demo Web Shop Automation Project");
            extent.setSystemInfo("AUT", cfg.get("demowebshop.url"));
            extent.setSystemInfo("Browser", cfg.get("browser", "edge").toUpperCase());
            extent.setSystemInfo("Headless", String.valueOf(cfg.getBoolean("headless", false)));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extent;
    }

    public static ExtentTest createTest(String name, String description, String category) {
        ExtentTest test = getExtent().createTest(name, description);
        if (category != null && !category.isEmpty()) {
            test.assignCategory(category);
        }
        TEST.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST.get();
    }

    public static void logInfo(String message) {
        ExtentTest t = TEST.get();
        if (t != null) {
            t.info(message);
        }
    }

    public static void removeTest() {
        TEST.remove();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
