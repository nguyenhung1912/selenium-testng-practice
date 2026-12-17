package AutomationExercise.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import common.BasePage;

/**
 * Lop Page Object co so cho website AutomationExercise.
 * Tap trung xu ly popup consent, quang cao Google Ads / #google_vignette va kiem tra anh tai thanh cong.
 */
public abstract class AutomationExercisePage extends BasePage {

    private static final By CONSENT_ACCEPT_BTN = By.cssSelector("button.fc-cta-consent");

    protected AutomationExercisePage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public void dismissConsentAndAds() {
        try {
            List<WebElement> consentBtns = driver.findElements(CONSENT_ACCEPT_BTN);
            if (!consentBtns.isEmpty() && consentBtns.get(0).isDisplayed()) {
                consentBtns.get(0).click();
            }
        } catch (Exception ignored) {
        }
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('ins.adsbygoogle, iframe[id^=\"aswift\"], iframe[id^=\"google_ads\"], div[id^=\"aswift\"], .grippy-host')"
                            + ".forEach(function(el){ el.remove(); });");
        } catch (Exception ignored) {
        }
    }

    /**
     * Cho ngan de phat hien chuyen trang hoac quang cao #google_vignette sau khi click.
     * Neu bi chan boi #google_vignette thi dieu huong truc tiep toi expectedPath.
     */
    protected void handleVignetteRedirect(String expectedPath) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                String url = d.getCurrentUrl();
                return url.contains("#google_vignette") || url.contains(expectedPath);
            });
        } catch (TimeoutException ignored) {
        }

        String currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("#google_vignette")) {
            String origin = currentUrl.replaceFirst("^(https?://[^/]+).*$", "$1");
            String targetPath = expectedPath.startsWith("/") ? expectedPath : "/" + expectedPath;
            driver.get(origin + targetPath);
            waitForPageLoaded();
        }
        dismissConsentAndAds();
    }

    /** Kiem tra anh hien thi va da tai du lieu that su (naturalWidth > 0). */
    protected boolean isImageLoaded(WebElement img) {
        if (img == null || !img.isDisplayed()) {
            return false;
        }
        try {
            Object loaded = ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].complete && typeof arguments[0].naturalWidth !== 'undefined' && arguments[0].naturalWidth > 0;",
                    img);
            return Boolean.TRUE.equals(loaded);
        } catch (Exception e) {
            return false;
        }
    }
}
