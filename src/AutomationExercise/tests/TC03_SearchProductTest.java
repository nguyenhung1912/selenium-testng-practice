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

/**
 * Yeu cau 3: Kiem thu chuc nang tim kiem san pham tren https://automationexercise.com.
 */
public class TC03_SearchProductTest extends BaseTest {

    @DataProvider(name = "csvSearchData")
    public Object[][] csvSearchData() {
        ConfigReader cfg = config != null ? config : new ConfigReader(CONFIG_PATH);
        return DataFileUtils.readCsvData(cfg.get("csv.search.path"));
    }

    /** Chuan hoa chuoi (chu thuong, bo dau gach ngang/khoang trang) de so khop linh hoat nhu Tshirt vs T-Shirt. */
    private String normalize(String text) {
        return text == null ? "" : text.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    @Test(dataProvider = "csvSearchData",
            description = "Kiem thu chuc nang tim kiem san pham voi nhieu tu khoa tu file CSV")
    public void testSearchProduct(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String keyword = data.get("Keyword");
        boolean expectFound = "Y".equalsIgnoreCase(data.get("ExpectFound"));

        step(tcId + ": Mo trang chu va click nut 'Products'");
        HomePage home = new HomePage(driver, timeout).open(baseUrl);
        Assert.assertTrue(home.isHomePageVisible(), "Trang chu khong hien thi");

        ProductsPage productsPage = home.clickProducts();
        Assert.assertTrue(productsPage.isAllProductsPageVisible(), "Trang ALL PRODUCTS khong hien thi");
        int totalBeforeSearch = productsPage.getProductCount();

        step(tcId + ": Nhap tu khoa tim kiem '" + keyword + "' va nhan nut Search");
        productsPage.searchProduct(keyword);

        step(tcId + ": Xac minh tieu de 'SEARCHED PRODUCTS' hien thi");
        Assert.assertTrue(productsPage.isSearchedProductsHeadingVisible(),
                "Tieu de 'SEARCHED PRODUCTS' khong hien thi. Thuc te: " + productsPage.getHeadingText());

        int resultCount = productsPage.getProductCount();
        List<String> productNames = productsPage.getAllProductNames();
        step(tcId + ": Tim thay " + resultCount + "/" + totalBeforeSearch
                + " san pham cho tu khoa '" + keyword + "' -> " + productNames);

        if (expectFound) {
            Assert.assertTrue(resultCount > 0,
                    "Mong doi tim thay san pham cho tu khoa '" + keyword + "' nhung ket qua rong");
            Assert.assertTrue(resultCount < totalBeforeSearch,
                    "Chuc nang tim kiem khong loc danh sach (tra ve nguyen " + resultCount + " san pham)");

            List<String> cardIssues = productsPage.verifyAllProductCardsDisplayInfo();
            Assert.assertTrue(cardIssues.isEmpty(),
                    "San pham tim kiem thieu thong tin hien thi: " + String.join("; ", cardIssues));

            // Xac minh tat ca san pham tra ve deu lien quan den tu khoa (theo ten hoac danh muc Category)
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
                    "Co san pham tra ve khong lien quan den tu khoa '" + keyword + "': "
                            + String.join("; ", unrelatedProducts));
        } else {
            Assert.assertEquals(resultCount, 0,
                    "Tu khoa khong ton tai '" + keyword + "' phai tra ve 0 san pham nhung tim thay: " + resultCount);
        }
    }
}
