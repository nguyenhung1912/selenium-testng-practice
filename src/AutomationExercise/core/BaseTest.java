package AutomationExercise.core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import common.ConfigReader;
import common.DriverManager;

/**
 * Lop co so cho cac test script kiem thu https://automationexercise.com.
 */
public abstract class BaseTest {

    public static final String CONFIG_PATH = "src/AutomationExercise/testdata/config.properties";

    protected WebDriver driver;
    protected ConfigReader config;
    protected String baseUrl;
    protected int timeout;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        config = new ConfigReader(CONFIG_PATH);
        baseUrl = config.get("base.url");
        timeout = config.getInt("explicit.wait", 15);
        initBrowser();
        System.out.println("[AutomationExercise] Bat dau chay: " + getClass().getSimpleName());
    }

    @BeforeMethod(alwaysRun = true)
    public void ensureBrowserAlive() {
        if (!isBrowserAlive()) {
            step("Phat hien trinh duyet da dong bat ngo -> khoi tao lai WebDriver");
            DriverManager.quitDriver();
            initBrowser();
        }
    }

    private void initBrowser() {
        driver = DriverManager.initDriver(
                config.get("browser", "edge"),
                config.getBoolean("headless", false),
                config.getInt("implicit.wait", 0),
                config.getInt("pageload.timeout", 60));
    }

    private boolean isBrowserAlive() {
        if (driver == null) {
            return false;
        }
        try {
            return !driver.getWindowHandles().isEmpty();
        } catch (WebDriverException e) {
            return false;
        }
    }

    /** Hook cho lop con don dep du lieu (vi du: xoa tai khoan test) truoc khi dong trinh duyet. */
    protected void cleanupBeforeQuit() {
        // Lop con ghi de neu can
    }

    protected void step(String message) {
        System.out.println("   -> " + message);
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        try {
            if (isBrowserAlive()) {
                cleanupBeforeQuit();
            }
        } finally {
            DriverManager.quitDriver();
            System.out.println("[AutomationExercise] Ket thuc: " + getClass().getSimpleName());
        }
    }
}
