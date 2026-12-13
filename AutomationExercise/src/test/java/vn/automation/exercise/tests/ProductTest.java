package vn.automation.exercise.tests;

import java.util.*;
import java.util.stream.Collectors;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import org.testng.annotations.*;
import vn.automation.exercise.api.ExerciseApi;
import vn.automation.exercise.core.*;
import vn.automation.exercise.model.Product;
import vn.automation.exercise.pages.*;

public final class ProductTest extends BaseUiTest {
    @DataProvider public Object[][] allProducts() {
        // The API is an independent catalog oracle; do not derive expected data from the page under test.
        return ExerciseApi.products().stream().map(p -> new Object[]{p}).toArray(Object[][]::new);
    }
    @Test(groups = {"products", "smoke"}, description = "PROD01: Every API product appears once with name, price, image and detail link")
    public void allProductsAppearOnProductsPage() {
        List<Product> expected = ExerciseApi.products();
        List<ProductsPage.Card> actual = home().products().cards();
        Assert.assertEquals(actual.size(), expected.size(), "Product count must match API catalog");
        Set<Integer> actualIds = actual.stream().map(ProductsPage.Card::id).collect(Collectors.toSet());
        Assert.assertEquals(actualIds.size(), actual.size(), "No duplicate product cards");
        Assert.assertEquals(actualIds, expected.stream().map(Product::id).collect(Collectors.toSet()), "Missing or extra products");
        Map<Integer, Product> byId = expected.stream().collect(Collectors.toMap(Product::id, p -> p));
        SoftAssert check = new SoftAssert();
        for (ProductsPage.Card card : actual) {
            Product p = byId.get(card.id());
            check.assertEquals(card.name(), p.name(), "Name #" + p.id());
            check.assertEquals(card.price(), p.price(), "Price #" + p.id());
            check.assertTrue(card.visible(), "Card visible #" + p.id());
            check.assertTrue(card.imageLoaded(), "Image loaded #" + p.id());
            check.assertEquals(card.detailUrl(), "/product_details/" + p.id());
        }
        check.assertAll();
    }
    @Test(dataProvider = "allProducts", groups = {"products", "details"}, description = "PROD02: Open View Product and verify every detail for every catalog product")
    public void everyProductHasCorrectDetails(Product product) {
        ProductDetailsPage details = home().products().view(product.id());
        SoftAssert check = new SoftAssert();
        check.assertEquals(driver.getCurrentUrl(), Config.baseUrl() + "/product_details/" + product.id());
        check.assertEquals(details.name(), product.name(), "Product name");
        check.assertEquals(details.price(), product.price(), "Price");
        check.assertEquals(details.field("Category"), product.category(), "Category");
        check.assertEquals(details.field("Brand"), product.brand(), "Brand");
        check.assertEquals(details.field("Availability"), "In Stock", "Availability");
        check.assertEquals(details.field("Condition"), "New", "Condition");
        check.assertTrue(details.imageLoaded(), "Product image must load");
        check.assertTrue(details.quantityVisible(), "Quantity field visible");
        check.assertEquals(details.quantity(), "1", "Default quantity");
        check.assertTrue(details.addToCartEnabled(), "Add to cart enabled");
        check.assertAll();
    }
}
