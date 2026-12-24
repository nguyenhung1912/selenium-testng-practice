package SauceDemo.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import common.BasePage;

public class InventoryPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("span.title");
    private static final By SORT_DROPDOWN = By.cssSelector("select.product_sort_container");
    private static final By PRODUCT_NAMES = By.cssSelector(".inventory_item_name");
    private static final By PRODUCT_PRICES = By.cssSelector(".inventory_item_price");
    private static final By CART_BADGE = By.cssSelector(".shopping_cart_badge");

    public InventoryPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public InventoryPage waitUntilLoaded() {
        waitVisible(PAGE_TITLE);
        waitVisible(SORT_DROPDOWN);
        return this;
    }

    public boolean isProductsPageVisible() {
        return waitIsDisplayed(PAGE_TITLE, timeout)
                && "Products".equalsIgnoreCase(getText(PAGE_TITLE));
    }

    public void selectSortOption(String visibleText) {
        selectByVisibleText(SORT_DROPDOWN, visibleText);
    }

    public String getSelectedSortOption() {
        return new Select(waitVisible(SORT_DROPDOWN)).getFirstSelectedOption().getText().trim();
    }

    public List<String> getAllProductNames() {
        return getTexts(PRODUCT_NAMES);
    }

    public List<Double> getAllProductPrices() {
        List<Double> prices = new ArrayList<>();
        for (String priceText : getTexts(PRODUCT_PRICES)) {
            prices.add(Double.parseDouble(priceText.replace("$", "").trim()));
        }
        return prices;
    }

    private By productButtonLocator(String productName) {
        return By.xpath(
                "//div[@class='inventory_item'][.//div[contains(@class,'inventory_item_name') and normalize-space()='"
                        + productName + "']]//button");
    }

    public void addToCart(String productName) {
        By btn = productButtonLocator(productName);
        if ("Add to cart".equalsIgnoreCase(getText(btn))) {
            click(btn);
        }
    }

    public void removeProduct(String productName) {
        By btn = productButtonLocator(productName);
        if ("Remove".equalsIgnoreCase(getText(btn))) {
            click(btn);
        }
    }

    public String getProductButtonText(String productName) {
        return getText(productButtonLocator(productName));
    }

    public boolean isCartBadgeVisible() {
        return isDisplayed(CART_BADGE);
    }

    public int getCartBadgeCount() {
        if (!isCartBadgeVisible()) {
            return 0;
        }
        return Integer.parseInt(getText(CART_BADGE));
    }
}
