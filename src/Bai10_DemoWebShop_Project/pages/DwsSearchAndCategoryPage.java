package Bai10_DemoWebShop_Project.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import common.BasePage;

/** Page Object cho trang Tim kiem co ban / nang cao (/search) va Danh muc san pham (/books, /apparel-shoes...). */
public class DwsSearchAndCategoryPage extends BasePage {

    private final By pageHeading = By.cssSelector(".page-title h1");
    private final By productTitles = By.cssSelector(".product-item h2.product-title a");
    private final By productPrices = By.cssSelector(".product-item .actual-price");
    private final By searchWarning = By.cssSelector(".search-results .warning");
    private final By searchNoResult = By.cssSelector(".search-results .result");

    // Advanced Search locators
    private final By queryInput = By.id("Q");
    private final By advancedCheckbox = By.id("As");
    private final By categoryDropdown = By.id("Cid");
    private final By includeSubCatCheckbox = By.id("Isc");
    private final By priceFromInput = By.id("Pf");
    private final By priceToInput = By.id("Pt");
    private final By searchSubmitBtn = By.cssSelector("input.search-button");

    // Catalog sort / view / page size locators
    private final By sortByDropdown = By.id("products-orderby");
    private final By pageSizeDropdown = By.id("products-pagesize");
    private final By viewModeDropdown = By.id("products-viewmode");
    private final By productListContainer = By.cssSelector("div.product-list");
    private final By productGridContainer = By.cssSelector("div.product-grid");

    public DwsSearchAndCategoryPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void waitUntilLoaded() {
        waitVisible(pageHeading);
        wait.until(d -> isDisplayed(productTitles) || isDisplayed(searchWarning) || isDisplayed(searchNoResult));
    }

    public void waitUntilSearchFormReady() {
        waitVisible(queryInput);
        waitVisible(searchSubmitBtn);
    }

    public DwsSearchAndCategoryPage performAdvancedSearch(String keyword, String categoryText,
            boolean includeSubCategories, String priceFrom, String priceTo) {
        waitUntilSearchFormReady();
        type(queryInput, keyword);
        WebElement advCb = waitClickable(advancedCheckbox);
        if (!advCb.isSelected()) {
            advCb.click();
        }
        waitVisible(categoryDropdown);
        if (categoryText != null && !categoryText.isBlank()) {
            selectByVisibleText(categoryDropdown, categoryText);
        }
        WebElement subCb = waitClickable(includeSubCatCheckbox);
        if (subCb.isSelected() != includeSubCategories) {
            subCb.click();
        }
        type(priceFromInput, priceFrom == null ? "" : priceFrom);
        type(priceToInput, priceTo == null ? "" : priceTo);
        click(searchSubmitBtn);
        waitUntilLoaded();
        return this;
    }

    public List<String> getProductTitles() {
        return getTexts(productTitles);
    }

    public List<Double> getProductPrices() {
        List<Double> prices = new ArrayList<>();
        for (String p : getTexts(productPrices)) {
            String cleaned = p.replaceAll("[^0-9.]", "");
            if (!cleaned.isEmpty()) {
                prices.add(Double.parseDouble(cleaned));
            }
        }
        return prices;
    }

    public String getSearchMessage() {
        if (isDisplayed(searchWarning)) {
            return getText(searchWarning);
        }
        if (isDisplayed(searchNoResult)) {
            return getText(searchNoResult);
        }
        return "";
    }

    public DwsSearchAndCategoryPage sortBy(String visibleText) {
        WebElement oldDropdown = waitVisible(sortByDropdown);
        selectByVisibleText(sortByDropdown, visibleText);
        wait.until(ExpectedConditions.stalenessOf(oldDropdown));
        waitUntilLoaded();
        return this;
    }

    public DwsSearchAndCategoryPage selectPageSize(String sizeText) {
        WebElement oldDropdown = waitVisible(pageSizeDropdown);
        selectByVisibleText(pageSizeDropdown, sizeText);
        wait.until(ExpectedConditions.stalenessOf(oldDropdown));
        waitUntilLoaded();
        return this;
    }

    public DwsSearchAndCategoryPage selectViewMode(String modeText) {
        WebElement oldDropdown = waitVisible(viewModeDropdown);
        selectByVisibleText(viewModeDropdown, modeText);
        wait.until(ExpectedConditions.stalenessOf(oldDropdown));
        waitUntilLoaded();
        return this;
    }

    public boolean isListViewActive() {
        return isDisplayed(productListContainer);
    }

    public boolean isGridViewActive() {
        return isDisplayed(productGridContainer);
    }
}
