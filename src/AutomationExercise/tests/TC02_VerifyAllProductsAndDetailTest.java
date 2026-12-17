package AutomationExercise.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import AutomationExercise.core.BaseTest;
import AutomationExercise.pages.HomePage;
import AutomationExercise.pages.ProductDetailPage;
import AutomationExercise.pages.ProductsPage;

public class TC02_VerifyAllProductsAndDetailTest extends BaseTest {

        @Test(description = "Xac minh trang ALL PRODUCTS hien thi day du danh sach san pham va trang chi tiet san pham")
        public void testVerifyAllProductsAndProductDetail() {
                step("Buoc 1: Mo trang chu https://automationexercise.com va xac minh trang chu hien thi");
                HomePage home = new HomePage(driver, timeout).open(baseUrl);
                Assert.assertTrue(home.isHomePageVisible(), "Trang chu AutomationExercise khong hien thi");

                step("Buoc 2: Click nut 'Products' va xac minh dieu huong den trang ALL PRODUCTS");
                ProductsPage productsPage = home.clickProducts();
                Assert.assertTrue(productsPage.isAllProductsPageVisible(),
                                "Khong dieu huong dung trang ALL PRODUCTS. Heading hien tai: "
                                                + productsPage.getHeadingText());

                step("Buoc 3: Xac minh danh sach tat ca san pham deu hien thi day du anh (tai thanh cong), ten, gia va link View Product");
                int totalProducts = productsPage.getProductCount();
                step("Tong so san pham hien thi tren trang ALL PRODUCTS: " + totalProducts);
                Assert.assertTrue(totalProducts > 0, "Danh sach san pham khong duoc rong");

                List<String> cardIssues = productsPage.verifyAllProductCardsDisplayInfo();
                Assert.assertTrue(cardIssues.isEmpty(),
                                "Co san pham thieu thong tin tren trang ALL PRODUCTS: "
                                                + String.join("; ", cardIssues));

                String expectedFirstName = productsPage.getProductName(0);
                String expectedFirstPrice = productsPage.getProductPrice(0);

                step("Buoc 4: Click 'View Product' cua san pham dau tien (" + expectedFirstName + " - "
                                + expectedFirstPrice + ")");
                ProductDetailPage detailPage = productsPage.clickViewProduct(0);
                Assert.assertTrue(detailPage.isOnProductDetailPage(), "Khong vao duoc trang chi tiet san pham");

                step("Buoc 5: Xac minh day du thong tin chi tiet (anh, Name, Category, Price, Availability, Condition, Brand) va doi chieu du lieu");
                Assert.assertTrue(detailPage.isProductImageVisible(),
                                "Anh san pham tren trang chi tiet khong hien thi hoac bi loi tai");
                Assert.assertTrue(detailPage.isProductNameVisible(), "Ten san pham khong hien thi");
                Assert.assertTrue(detailPage.isCategoryVisible(),
                                "Danh muc (Category) khong hien thi hoac thieu gia tri");
                Assert.assertTrue(detailPage.isPriceVisible(),
                                "Gia san pham (Price) khong hien thi hoac sai dinh dang");
                Assert.assertTrue(detailPage.isAvailabilityVisible(),
                                "Tinh trang con hang (Availability) khong hien thi hoac thieu gia tri");
                Assert.assertTrue(detailPage.isConditionVisible(),
                                "Tinh trang san pham (Condition) khong hien thi hoac thieu gia tri");
                Assert.assertTrue(detailPage.isBrandVisible(), "Thuong hieu (Brand) khong hien thi hoac thieu gia tri");

                Assert.assertEquals(detailPage.getProductName(), expectedFirstName,
                                "Ten san pham tren trang chi tiet khong khop voi trang ALL PRODUCTS");
                Assert.assertEquals(detailPage.getPrice(), expectedFirstPrice,
                                "Gia san pham tren trang chi tiet khong khop voi trang ALL PRODUCTS");

                step("Thong tin chi tiet san pham #1 -> "
                                + "Name: " + detailPage.getProductName()
                                + " | " + detailPage.getCategory()
                                + " | Price: " + detailPage.getPrice()
                                + " | " + detailPage.getAvailability()
                                + " | " + detailPage.getCondition()
                                + " | " + detailPage.getBrand());
        }
}
