package vn.automation.exercise.pages;

import java.util.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class ProductsPage extends BasePage {
    private static final By CARDS = By.cssSelector(".features_items .product-image-wrapper");
    private static final By HEADING = By.cssSelector(".features_items h2.title");
    public record Card(int id, String name, String price, boolean visible, boolean imageLoaded, String detailUrl) {}
    public ProductsPage(WebDriver driver) { super(driver); }
    public ProductsPage loaded(String title) {
        wait.until(d -> visible(HEADING).getText().equalsIgnoreCase(title));
        // The search handler is an inline footer script. Parsing must finish before clicking it;
        // readyState=interactive is sufficient without waiting for deferred analytics modules.
        wait.until(d -> !"loading".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        visible(By.id("search_product")); return this;
    }
    public List<Card> cards() {
        List<Card> cards = new ArrayList<>();
        for (WebElement card : driver.findElements(CARDS)) {
            String href = card.findElement(By.cssSelector("a[href^='/product_details/']")).getDomAttribute("href");
            int id = Integer.parseInt(href.substring(href.lastIndexOf('/') + 1));
            WebElement image = card.findElement(By.cssSelector(".productinfo img"));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", image);
            boolean loaded = wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor)d).executeScript(
                    "return arguments[0].complete && arguments[0].naturalWidth > 0", image)));
            cards.add(new Card(id, card.findElement(By.cssSelector(".productinfo p")).getText(),
                    card.findElement(By.cssSelector(".productinfo h2")).getText(), card.isDisplayed(), loaded, href));
        }
        return cards;
    }
    public ProductsPage search(String keyword) {
        WebElement previousHeading = visible(HEADING);
        type(By.id("search_product"), keyword); click(By.id("submit_search"));
        wait.until(ExpectedConditions.stalenessOf(previousHeading));
        return loaded(keyword.isEmpty() ? "All Products" : "Searched Products");
    }
    public ProductDetailsPage view(int id) {
        click(By.cssSelector(".features_items a[href='/product_details/" + id + "']"));
        return new ProductDetailsPage(driver).loaded();
    }
}
