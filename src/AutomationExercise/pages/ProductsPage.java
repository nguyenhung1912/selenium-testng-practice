package AutomationExercise.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object cho trang Danh sach san pham (/products) va chuc nang Tim kiem san pham.
 */
public class ProductsPage extends AutomationExercisePage {

    private static final By PAGE_HEADING = By.cssSelector(".features_items h2.title");
    private static final By PRODUCT_CARDS = By.cssSelector(".features_items .product-image-wrapper");
    private static final By PRODUCT_NAMES = By.cssSelector(".features_items .productinfo p");
    private static final By PRODUCT_PRICES = By.cssSelector(".features_items .productinfo h2");
    private static final By VIEW_PRODUCT_LINKS = By.cssSelector(".features_items .choose a[href^='/product_details/']");

    private static final By SEARCH_INPUT = By.id("search_product");
    private static final By SEARCH_BUTTON = By.id("submit_search");

    public ProductsPage(WebDriver driver, int timeoutSeconds) {
        super(driver, timeoutSeconds);
    }

    public ProductsPage waitUntilLoaded() {
        waitVisible(PAGE_HEADING);
        dismissConsentAndAds();
        return this;
    }

    public String getHeadingText() {
        return getText(PAGE_HEADING);
    }

    public boolean isAllProductsPageVisible() {
        return getCurrentUrl().contains("/products")
                && getHeadingText().equalsIgnoreCase("ALL PRODUCTS");
    }

    public boolean isSearchedProductsHeadingVisible() {
        return waitIsDisplayed(PAGE_HEADING, timeout)
                && getHeadingText().equalsIgnoreCase("SEARCHED PRODUCTS");
    }

    public List<WebElement> getAllProductCards() {
        return driver.findElements(PRODUCT_CARDS);
    }

    public int getProductCount() {
        return getAllProductCards().size();
    }

    public List<String> verifyAllProductCardsDisplayInfo() {
        List<String> issues = new ArrayList<>();
        List<WebElement> cards = getAllProductCards();
        for (int i = 0; i < cards.size(); i++) {
            WebElement card = cards.get(i);
            List<WebElement> imgs = card.findElements(By.cssSelector(".productinfo img"));
            List<WebElement> prices = card.findElements(By.cssSelector(".productinfo h2"));
            List<WebElement> names = card.findElements(By.cssSelector(".productinfo p"));
            List<WebElement> viewLinks = card.findElements(By.cssSelector(".choose a[href^='/product_details/']"));

            String nameText = names.isEmpty() ? "" : names.get(0).getText().trim();
            String priceText = prices.isEmpty() ? "" : prices.get(0).getText().trim();

            if (imgs.isEmpty() || !isImageLoaded(imgs.get(0))) {
                issues.add("San pham #" + (i + 1) + " (" + nameText + ") anh khong hien thi hoac bi loi tai");
            }
            if (nameText.isEmpty()) {
                issues.add("San pham #" + (i + 1) + " bi trong ten");
            }
            if (priceText.isEmpty() || !priceText.contains("Rs.")) {
                issues.add("San pham #" + (i + 1) + " (" + nameText + ") gia khong hop le: " + priceText);
            }
            if (viewLinks.isEmpty() || !viewLinks.get(0).isDisplayed()) {
                issues.add("San pham #" + (i + 1) + " (" + nameText + ") khong hien thi nut View Product");
            }
        }
        return issues;
    }

    public List<String> getAllProductNames() {
        return getTexts(PRODUCT_NAMES);
    }

    public String getProductName(int index) {
        List<WebElement> names = driver.findElements(PRODUCT_NAMES);
        if (index < 0 || index >= names.size()) {
            throw new IndexOutOfBoundsException("Khong co ten san pham tai vi tri: " + index);
        }
        return names.get(index).getText().trim();
    }

    public String getProductPrice(int index) {
        List<WebElement> prices = driver.findElements(PRODUCT_PRICES);
        if (index < 0 || index >= prices.size()) {
            throw new IndexOutOfBoundsException("Khong co gia san pham tai vi tri: " + index);
        }
        return prices.get(index).getText().trim();
    }

    public String getProductDetailHref(int index) {
        List<WebElement> links = driver.findElements(VIEW_PRODUCT_LINKS);
        if (index < 0 || index >= links.size()) {
            throw new IndexOutOfBoundsException("Khong co link san pham tai vi tri: " + index);
        }
        return links.get(index).getDomAttribute("href");
    }

    public ProductDetailPage clickViewProduct(int index) {
        dismissConsentAndAds();
        List<WebElement> links = driver.findElements(VIEW_PRODUCT_LINKS);
        if (index < 0 || index >= links.size()) {
            throw new IndexOutOfBoundsException("Khong co san pham tai vi tri: " + index);
        }
        WebElement link = links.get(index);
        String href = link.getDomAttribute("href");
        scrollIntoView(link);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);

        handleVignetteRedirect(href != null ? href : "/product_details/");
        ProductDetailPage detailPage = new ProductDetailPage(driver, timeout);
        detailPage.waitUntilLoaded();
        return detailPage;
    }

    public ProductsPage searchProduct(String keyword) {
        dismissConsentAndAds();
        type(SEARCH_INPUT, keyword);
        jsClick(SEARCH_BUTTON);
        handleVignetteRedirect("/products");
        waitVisible(PAGE_HEADING);
        dismissConsentAndAds();
        return this;
    }
}
