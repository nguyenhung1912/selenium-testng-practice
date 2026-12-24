package SauceDemo.core;

import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import SauceDemo.pages.InventoryPage;
import SauceDemo.pages.LoginPage;
import common.ConfigReader;
import common.DriverManager;

public abstract class BaseTest {

    public static final String CONFIG_PATH = "src/SauceDemo/testdata/config.properties";

    protected WebDriver driver;
    protected ConfigReader config;
    protected String baseUrl;
    protected String username;
    protected String password;
    protected int timeout;

    static {
        if (!StandardCharsets.UTF_8.equals(Charset.defaultCharset())) {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        }
    }

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        config = new ConfigReader(CONFIG_PATH);
        baseUrl = config.get("base.url");
        username = config.get("username");
        password = config.get("password");
        timeout = config.getInt("explicit.wait", 15);
        initBrowser();
        System.out.println("Bắt đầu: " + getClass().getSimpleName());
    }

    @BeforeMethod(alwaysRun = true)
    public void ensureBrowserAlive() {
        if (!isBrowserAlive()) {
            step("Trình duyệt đã đóng -> khởi tạo lại WebDriver");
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

    protected InventoryPage openAndLogin() {
        LoginPage loginPage = new LoginPage(driver, timeout).open(baseUrl);
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        return loginPage.login(username, password);
    }

    protected void step(String message) {
        System.out.println("   -> " + message);
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverManager.quitDriver();
        System.out.println("Kết thúc: " + getClass().getSimpleName());
    }
}
