package SauceDemo.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import common.ConfigReader;

/**
 * Listener xuat bao cao ket qua test ra file TXT.
 */
public class TestReportListener implements ITestListener, ISuiteListener {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<String> txtLines = new ArrayList<>();
    private int passed = 0;
    private int failed = 0;
    private int skipped = 0;
    private Path reportDir;

    @Override
    public void onStart(ISuite suite) {
        ConfigReader cfg = new ConfigReader(BaseTest.CONFIG_PATH);
        reportDir = Paths.get(cfg.get("report.dir", "test-output/SauceDemo_Report"));
        try {
            Files.createDirectories(reportDir);
        } catch (IOException e) {
            throw new RuntimeException("Không thể tạo thư mục báo cáo: " + reportDir, e);
        }

        txtLines.clear();
        passed = 0;
        failed = 0;
        skipped = 0;

        txtLines.add("============================================================");
        txtLines.add("BÁO CÁO KẾT QUẢ TEST - SWAG LABS (https://www.saucedemo.com/)");
        txtLines.add("Suite     : " + suite.getName());
        txtLines.add("Thời gian : " + LocalDateTime.now().format(TIME_FMT));
        txtLines.add("============================================================");
        txtLines.add("");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        passed++;
        logResult(result, "PASS", null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        failed++;
        String err = result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown error";
        logResult(result, "FAIL", err);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        skipped++;
        String err = result.getThrowable() != null ? result.getThrowable().getMessage() : "Skipped";
        logResult(result, "SKIP", err);
    }

    @Override
    public void onFinish(ISuite suite) {
        txtLines.add("------------------------------------------------------------");
        txtLines.add(String.format("TỔNG KẾT: %d PASS | %d FAIL | %d SKIP (Tổng: %d)",
                passed, failed, skipped, passed + failed + skipped));
        txtLines.add("------------------------------------------------------------");

        Path txtPath = reportDir.resolve("SauceDemo_TestResult.txt");
        try {
            Files.write(txtPath, txtLines, StandardCharsets.UTF_8);
            System.out.println("Đã xuất báo cáo TXT: " + txtPath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Lỗi ghi file báo cáo TXT: " + e.getMessage());
        }
    }

    private void logResult(ITestResult result, String status, String error) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        String method = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        txtLines.add(String.format("[%s] %s (%d ms)", status, method, durationMs));
        if (desc != null && !desc.isEmpty()) {
            txtLines.add("   Mô tả : " + desc);
        }
        if (error != null && !error.isEmpty()) {
            txtLines.add("   Lỗi   : " + error);
        }
        txtLines.add("");
    }
}
