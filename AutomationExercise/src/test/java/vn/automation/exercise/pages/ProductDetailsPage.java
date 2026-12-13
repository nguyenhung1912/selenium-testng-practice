package vn.automation.exercise.pages;

import org.openqa.selenium.*;

public final class ProductDetailsPage extends BasePage {
    public ProductDetailsPage(WebDriver driver) { super(driver); }
    public ProductDetailsPage loaded() { visible(By.cssSelector(".product-information h2")); return this; }
    public String name() { return text(By.cssSelector(".product-information h2")); }
    public String price() { return text(By.cssSelector(".product-information > span > span")); }
    public String field(String label) {
        String value = text(By.xpath("//div[@class='product-information']/p[starts-with(normalize-space(.), '" + label + ":')]"));
        return value.substring(value.indexOf(':') + 1).trim();
    }
    public boolean imageLoaded() { return imageLoaded(By.cssSelector(".view-product > img")); }
    public boolean quantityVisible() { return visible(By.id("quantity")).isDisplayed(); }
    public String quantity() { return visible(By.id("quantity")).getDomProperty("value"); }
    public boolean addToCartEnabled() { return visible(By.cssSelector(".product-information button.cart")).isEnabled(); }
}
