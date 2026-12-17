package AutomationExercise.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailPage extends AutomationExercisePage {

    private static final By PRODUCT_IMAGE = By.cssSelector(".view-product img");
    private static final By PRODUCT_INFO_BOX = By.cssSelector(".product-information");
    private static final By PRODUCT_NAME = By.cssSelector(".product-information h2");
    private static final By PRODUCT_CATEGORY = By.xpath("//div[@class='product-information']/p[contains(.,'Category:')]");
    private static final By PRODUCT_PRICE = By.cssSelector(".product-information span > span");
    private static final By PRODUCT_AVAILABILITY = By.xpath("//div[@class='product-information']/p[contains(.,'Availability:')]");
    private static final By PRODUCT_CONDITION = By.xpath("//div[@class='product-information']/p[contains(.,'Condition:')]");
    private static final By PRODUCT_BRAND = By.xpath("//div[@class='product-information']/p[contains(.,'Brand:')]");

    public ProductDetailPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public ProductDetailPage waitUntilLoaded() {
        waitVisible(PRODUCT_INFO_BOX);
        dismissConsentAndAds();
        return this;
    }

    public boolean isOnProductDetailPage() {
        return getCurrentUrl().contains("/product_details/") && waitIsDisplayed(PRODUCT_INFO_BOX, timeout);
    }

    public boolean isProductImageVisible() {
        return waitIsDisplayed(PRODUCT_IMAGE, timeout) && isImageLoaded(waitVisible(PRODUCT_IMAGE));
    }

    public boolean isProductNameVisible() {
        return waitIsDisplayed(PRODUCT_NAME, timeout) && !getProductName().isEmpty();
    }

    public boolean isCategoryVisible() {
        return waitIsDisplayed(PRODUCT_CATEGORY, timeout) && hasValueAfterColon(getCategory());
    }

    public boolean isPriceVisible() {
        return waitIsDisplayed(PRODUCT_PRICE, timeout) && getPrice().contains("Rs.");
    }

    public boolean isAvailabilityVisible() {
        return waitIsDisplayed(PRODUCT_AVAILABILITY, timeout) && hasValueAfterColon(getAvailability());
    }

    public boolean isConditionVisible() {
        return waitIsDisplayed(PRODUCT_CONDITION, timeout) && hasValueAfterColon(getCondition());
    }

    public boolean isBrandVisible() {
        return waitIsDisplayed(PRODUCT_BRAND, timeout) && hasValueAfterColon(getBrand());
    }

    private boolean hasValueAfterColon(String text) {
        if (text == null) {
            return false;
        }
        int colonIdx = text.indexOf(':');
        return colonIdx >= 0 && !text.substring(colonIdx + 1).trim().isEmpty();
    }

    public String getProductName() {
        return getText(PRODUCT_NAME);
    }

    public String getCategory() {
        return getText(PRODUCT_CATEGORY);
    }

    public String getPrice() {
        return getText(PRODUCT_PRICE);
    }

    public String getAvailability() {
        return getText(PRODUCT_AVAILABILITY);
    }

    public String getCondition() {
        return getText(PRODUCT_CONDITION);
    }

    public String getBrand() {
        return getText(PRODUCT_BRAND);
    }
}
