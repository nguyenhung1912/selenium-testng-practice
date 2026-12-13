package common;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

public class DriverManager {

    private static WebDriver driver;

    public static WebDriver getDriver() {
        return driver;
    }

    public static WebDriver initDriver() {
        String browser = System.getProperty("browser", "edge");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        return initDriver(browser, headless, 0, 60);
    }

    public static WebDriver initDriver(String browser, boolean headless) {
        return initDriver(browser, headless, 0, 60);
    }

    public static WebDriver initDriver(String browser, boolean headless, int implicitWaitSec, int pageLoadTimeoutSec) {
        if (browser.trim().equalsIgnoreCase("chrome")) {
            ChromeOptions options = new ChromeOptions();
            if (headless) options.addArguments("--headless=new", "--window-size=1920,1080");
            driver = new ChromeDriver(options);
        } else {
            EdgeOptions options = new EdgeOptions();
            options.addArguments("--inprivate");
            if (headless) options.addArguments("--headless=new", "--window-size=1920,1080");
            driver = new EdgeDriver(options);
        }

        if (!headless) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSec));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSec));
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
