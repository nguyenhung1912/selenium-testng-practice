package vn.automation.exercise.core;

import java.time.Duration;
import java.util.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.edge.*;
import org.testng.annotations.*;
import vn.automation.exercise.api.ExerciseApi;
import vn.automation.exercise.data.*;
import vn.automation.exercise.model.User;
import vn.automation.exercise.pages.HomePage;

public abstract class BaseUiTest {
    protected WebDriver driver;
    private final List<User> ownedAccounts = new ArrayList<>();
    public WebDriver driver() { return driver; }
    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        ownedAccounts.clear();
        String[] args = Boolean.parseBoolean(Config.get("headless"))
                ? new String[]{"--headless=new", "--window-size=1440,1000", "--disable-notifications"}
                : new String[]{"--window-size=1440,1000", "--disable-notifications"};
        ChromiumDriver browser;
        switch (Config.get("browser").toLowerCase(Locale.ROOT)) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions().addArguments(args);
                options.setPageLoadStrategy(PageLoadStrategy.NONE);
                browser = new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions().addArguments(args);
                options.setPageLoadStrategy(PageLoadStrategy.NONE);
                browser = new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("browser must be chrome or edge");
        }
        driver = browser;
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.seconds("page.load.seconds")));
        browser.executeCdpCommand("Network.enable", Map.of());
        browser.executeCdpCommand("Network.setBlockedURLs", Map.of("urls", List.of(
                "*doubleclick.net/*", "*googlesyndication.com/*", "*googleadservices.com/*", "*googletagservices.com/*",
                "*static.cloudflareinsights.com/*")));
    }
    protected HomePage home() { return new HomePage(driver).open(); }
    protected User freshUser(DataRow row) { return User.unique(row); }
    protected void track(User user) { ownedAccounts.add(user); }
    protected User seedUser(DataRow row) {
        User user = freshUser(row);
        track(user);
        ExerciseApi.create(user);
        return user;
    }
    protected DataRow userTemplate(String source) {
        return (source.startsWith("xls") ? TestData.xls("users") : TestData.csv("users")).get(0);
    }
    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        List<Throwable> errors = new ArrayList<>();
        for (User user : ownedAccounts) {
            try { ExerciseApi.delete(user); } catch (Throwable error) { errors.add(error); }
        }
        ownedAccounts.clear();
        if (driver != null) {
            try { driver.quit(); } catch (Throwable error) { errors.add(error); }
            finally { driver = null; }
        }
        if (!errors.isEmpty()) {
            IllegalStateException failure = new IllegalStateException("Cleanup failed; see suppressed errors");
            errors.forEach(failure::addSuppressed);
            throw failure;
        }
    }
}
