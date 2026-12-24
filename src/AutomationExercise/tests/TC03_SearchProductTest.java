package AutomationExercise.tests;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import AutomationExercise.core.BaseTest;
import AutomationExercise.core.DataFileUtils;
import AutomationExercise.pages.HomePage;
import AutomationExercise.pages.ProductDetailPage;
import AutomationExercise.pages.ProductsPage;
import common.ConfigReader;

public class TC03_SearchProductTest extends BaseTest {

    @DataProvider(name = "csvSearchData")
    public Object[][] csvSearchData() {
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return DataFileUtils.readCsvData(cfg.get("csv.search.path"));
    }

    private String normalize(String text) {
        return text == null ? "" : text.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    @Test(dataProvider = "csvSearchData", description = "Tìm kiếm sản phẩm với từ khóa từ CSV")
    public void testSearchProduct(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String keyword = data.get("Keyword");
        boolean expectFound = "Y".equalsIgnoreCase(data.get("ExpectFound"));

        step(tcId + ": Mở trang chủ -> Products");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chủ không hiển thị");

        ProductsPage productsPage = home.clickProducts();
        Assert.assertTrue(productsPage.isAllProductsPageVisible(), "Trang ALL PRODUCTS không hiển thị");
        int totalBeforeSearch = productsPage.getProductCount();

        step(tcId + ": Tìm kiếm '" + keyword + "'");
        productsPage.searchProduct(keyword);

        Assert.assertTrue(productsPage.isSearchedProductsHeadingVisible(),
                "Không hiện 'SEARCHED PRODUCTS'. Thực tế: " + productsPage.getHeadingText());

        int resultCount = productsPage.getProductCount();
        List<String> productNames = productsPage.getAllProductNames();
        step(tcId + ": Kết quả '" + keyword + "': " + resultCount + "/" + totalBeforeSearch
                + " SP -> " + productNames);

        if (expectFound) {
            Assert.assertTrue(resultCount > 0, "Không tìm thấy sản phẩm cho '" + keyword + "'");
            Assert.assertTrue(resultCount < totalBeforeSearch,
                    "Tìm kiếm không lọc danh sách (trả về đủ " + resultCount + " SP)");

            List<String> cardIssues = productsPage.verifyAllProductCardsDisplayInfo();
            Assert.assertTrue(cardIssues.isEmpty(),
                    "Sản phẩm thiếu thông tin: " + String.join("; ", cardIssues));

            String normKeyword = normalize(keyword);
            List<String[]> toVerifyByCategory = new ArrayList<>();
            for (int i = 0; i < productNames.size(); i++) {
                String name = productNames.get(i);
                if (!normalize(name).contains(normKeyword)) {
                    toVerifyByCategory.add(new String[] { name, productsPage.getProductDetailHref(i) });
                }
            }

            List<String> unrelatedProducts = new ArrayList<>();
            for (String[] item : toVerifyByCategory) {
                String name = item[0];
                String href = item[1];
                driver.get(baseUrl + href);
                ProductDetailPage detail = new ProductDetailPage(driver, timeout).waitUntilLoaded();
                String category = detail.getCategory();
                if (!normalize(category).contains(normKeyword)) {
                    unrelatedProducts.add(name + " [" + category + "]");
                }
            }

            Assert.assertTrue(unrelatedProducts.isEmpty(),
                    "Sản phẩm không liên quan tới '" + keyword + "': "
                            + String.join("; ", unrelatedProducts));
        } else {
            Assert.assertEquals(resultCount, 0,
                    "Từ khóa '" + keyword + "' phải trả về 0 SP nhưng tìm thấy: " + resultCount);
        }
    }
}
