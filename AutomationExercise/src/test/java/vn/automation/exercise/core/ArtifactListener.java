package vn.automation.exercise.core;

import java.nio.file.*;
import java.util.UUID;
import org.openqa.selenium.*;
import org.testng.*;

public final class ArtifactListener implements ITestListener, IConfigurationListener {
    @Override public void onTestSuccess(ITestResult result) { log("PASS", result); }
    @Override public void onTestSkipped(ITestResult result) { log("SKIP", result); }
    @Override public void onTestFailure(ITestResult result) { log("FAIL", result); capture(result); }
    @Override public void onConfigurationFailure(ITestResult result) { capture(result); }
    private void log(String status, ITestResult result) {
        System.out.println("[" + status + "] " + result.getTestClass().getRealClass().getSimpleName()
                + "." + result.getName() + " " + java.util.Arrays.toString(result.getParameters()));
    }
    private void capture(ITestResult result) {
        if (!(result.getInstance() instanceof BaseUiTest test) || test.driver() == null) return;
        try {
            Path directory = Path.of("target", "artifacts");
            Files.createDirectories(directory);
            String name = result.getTestClass().getRealClass().getSimpleName() + "-" + result.getName()
                    + "-" + UUID.randomUUID().toString().substring(0, 8);
            byte[] screenshot = ((TakesScreenshot) test.driver()).getScreenshotAs(OutputType.BYTES);
            Files.write(directory.resolve(name + ".png"), screenshot);
            Files.writeString(directory.resolve(name + ".txt"), "Test: " + result.getName()
                    + "\nURL: " + test.driver().getCurrentUrl() + "\nFailure: " + result.getThrowable());
            Reporter.log("<a href='../artifacts/" + name + ".png'>Failure screenshot</a>");
        } catch (Exception error) { Reporter.log("Cannot capture screenshot: " + error.getClass().getSimpleName()); }
    }
}
