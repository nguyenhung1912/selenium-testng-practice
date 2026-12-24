package AutomationExercise.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import AutomationExercise.core.BaseTest;
import AutomationExercise.pages.HomePage;
import AutomationExercise.pages.ProductDetailPage;
import AutomationExercise.pages.ProductsPage;

public class TC02_VerifyAllProductsAndDetailTest extends BaseTest {

        @Test(description = "Kiểm tra danh sách sản phẩm và trang chi tiết sản phẩm")
        public void testVerifyAllProductsAndProductDetail() {
                step("Bước 1: Mở trang chủ");
                HomePage home = new HomePage(driver, timeout).open(baseUrl);
                Assert.assertTrue(home.isHomePageVisible(), "Trang chủ không hiển thị");

                step("Bước 2: Mở trang ALL PRODUCTS");
                ProductsPage productsPage = home.clickProducts();
                Assert.assertTrue(productsPage.isAllProductsPageVisible(),
                                "Không vào được trang ALL PRODUCTS. Heading: "
                                                + productsPage.getHeadingText());

                step("Bước 3: Kiểm tra danh sách sản phẩm");
                int totalProducts = productsPage.getProductCount();
                step("Tổng số sản phẩm: " + totalProducts);
                Assert.assertTrue(totalProducts > 0, "Danh sách sản phẩm rỗng");

                List<String> cardIssues = productsPage.verifyAllProductCardsDisplayInfo();
                Assert.assertTrue(cardIssues.isEmpty(),
                                "Sản phẩm thiếu thông tin: " + String.join("; ", cardIssues));

                String expectedFirstName = productsPage.getProductName(0);
                String expectedFirstPrice = productsPage.getProductPrice(0);

                step("Bước 4: Xem chi tiết sản phẩm #1 (" + expectedFirstName + " - " + expectedFirstPrice + ")");
                ProductDetailPage detailPage = productsPage.clickViewProduct(0);
                Assert.assertTrue(detailPage.isOnProductDetailPage(), "Không vào được trang chi tiết sản phẩm");

                step("Bước 5: Kiểm tra thông tin chi tiết sản phẩm");
                Assert.assertTrue(detailPage.isProductImageVisible(), "Ảnh sản phẩm lỗi hoặc không hiển thị");
                Assert.assertTrue(detailPage.isProductNameVisible(), "Tên sản phẩm không hiển thị");
                Assert.assertTrue(detailPage.isCategoryVisible(), "Category không hiển thị");
                Assert.assertTrue(detailPage.isPriceVisible(), "Giá sản phẩm không hiển thị hoặc sai định dạng");
                Assert.assertTrue(detailPage.isAvailabilityVisible(), "Availability không hiển thị");
                Assert.assertTrue(detailPage.isConditionVisible(), "Condition không hiển thị");
                Assert.assertTrue(detailPage.isBrandVisible(), "Brand không hiển thị");

                Assert.assertEquals(detailPage.getProductName(), expectedFirstName, "Tên sản phẩm không khớp");
                Assert.assertEquals(detailPage.getPrice(), expectedFirstPrice, "Giá sản phẩm không khớp");

                step("Chi tiết SP #1 -> "
                                + detailPage.getProductName()
                                + " | " + detailPage.getCategory()
                                + " | " + detailPage.getPrice()
                                + " | " + detailPage.getAvailability()
                                + " | " + detailPage.getCondition()
                                + " | " + detailPage.getBrand());
        }
}
