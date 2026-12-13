package vn.automation.exercise.tests;

import java.util.*;
import java.util.stream.Collectors;
import org.testng.Assert;
import org.testng.annotations.*;
import vn.automation.exercise.api.ExerciseApi;
import vn.automation.exercise.core.BaseUiTest;
import vn.automation.exercise.data.*;
import vn.automation.exercise.model.Product;
import vn.automation.exercise.pages.ProductsPage;

public final class SearchTest extends BaseUiTest {
    @DataProvider public Object[][] searches() {
        return TestData.csv("search").stream().map(r -> new Object[]{r}).toArray(Object[][]::new);
    }
    private Set<Integer> ids(List<ProductsPage.Card> cards) {
        return cards.stream().map(ProductsPage.Card::id).collect(Collectors.toSet());
    }
    @Test(dataProvider = "searches", groups = {"search", "smoke"}, description = "SEARCH01-06: Exact, case-insensitive, partial, multiple results and no results")
    public void searchMatchesExpectedProducts(DataRow data) {
        ProductsPage page = home().products().search(data.get("keyword"));
        List<ProductsPage.Card> results = page.cards();
        Set<Integer> expected = data.get("expectedIds").isEmpty() ? Set.of()
                : Arrays.stream(data.get("expectedIds").split("\\|")).map(Integer::valueOf).collect(Collectors.toSet());
        Assert.assertEquals(ids(results), expected, "Search: " + data.get("keyword"));
        Assert.assertEquals(results.size(), expected.size(), "No missing/duplicate results");
        Map<Integer, Product> catalog = ExerciseApi.products().stream().collect(Collectors.toMap(Product::id, p -> p));
        for (ProductsPage.Card card : results) {
            Assert.assertTrue(card.visible());
            Assert.assertTrue(card.imageLoaded());
            Assert.assertEquals(card.name(), catalog.get(card.id()).name());
            Assert.assertEquals(card.price(), catalog.get(card.id()).price());
        }
    }
    @Test(groups = {"search"}, description = "SEARCH07: Empty keyword restores all products after a search")
    public void clearSearchRestoresCatalog() {
        ProductsPage page = home().products().search("Blue Top");
        Assert.assertEquals(ids(page.cards()), Set.of(1));
        List<ProductsPage.Card> restored = page.search("").cards();
        Assert.assertEquals(ids(restored), ExerciseApi.products().stream().map(Product::id).collect(Collectors.toSet()));
        Assert.assertEquals(restored.size(), ExerciseApi.products().size());
    }
    @Test(groups = {"search"}, description = "SEARCH08: A second search replaces previous results")
    public void nextSearchReplacesResults() {
        ProductsPage page = home().products().search("Blue Top");
        Assert.assertEquals(ids(page.cards()), Set.of(1));
        List<ProductsPage.Card> results = page.search("Jeans").cards();
        Assert.assertEquals(ids(results), Set.of(33, 35, 37));
        Assert.assertEquals(results.size(), 3);
    }
}
