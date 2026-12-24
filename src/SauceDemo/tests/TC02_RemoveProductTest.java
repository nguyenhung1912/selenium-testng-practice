package SauceDemo.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import SauceDemo.core.BaseTest;
import SauceDemo.pages.InventoryPage;

public class TC02_RemoveProductTest extends BaseTest {

    private static final String PRODUCT_1 = "Sauce Labs Backpack";
    private static final String PRODUCT_2 = "Sauce Labs Bike Light";

    @Test(priority = 1, description = "TC1 Remove: Thêm 1 sản phẩm rồi bấm Remove, giỏ hàng trở về rỗng")
    public void testRemoveSingleProduct() {
        step("Mở https://www.saucedemo.com/ và đăng nhập vào trang Swag Labs");
        InventoryPage inventoryPage = openAndLogin();
        Assert.assertTrue(inventoryPage.isProductsPageVisible(), "Không hiển thị trang Products");

        step("Thêm sản phẩm '" + PRODUCT_1 + "' vào giỏ hàng");
        inventoryPage.addToCart(PRODUCT_1);
        Assert.assertEquals(inventoryPage.getProductButtonText(PRODUCT_1), "Remove",
                "Nút của sản phẩm phải chuyển sang 'Remove' sau khi thêm");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1,
                "Số lượng trên biểu tượng giỏ hàng phải là 1");

        step("Bấm nút Remove cho sản phẩm '" + PRODUCT_1 + "'");
        inventoryPage.removeProduct(PRODUCT_1);

        Assert.assertEquals(inventoryPage.getProductButtonText(PRODUCT_1), "Add to cart",
                "Nút của sản phẩm phải đổi lại thành 'Add to cart' sau khi Remove");
        Assert.assertFalse(inventoryPage.isCartBadgeVisible(),
                "Biểu tượng số lượng trên giỏ hàng phải biến mất khi không còn sản phẩm");
    }

    @Test(priority = 2, description = "TC2 Remove: Thêm 2 sản phẩm rồi Remove 1 sản phẩm, giỏ hàng còn 1")
    public void testRemoveOneOfMultipleProducts() {
        step("Mở https://www.saucedemo.com/ và đăng nhập vào trang Swag Labs");
        InventoryPage inventoryPage = openAndLogin();
        Assert.assertTrue(inventoryPage.isProductsPageVisible(), "Không hiển thị trang Products");

        step("Thêm 2 sản phẩm: '" + PRODUCT_1 + "' và '" + PRODUCT_2 + "'");
        inventoryPage.addToCart(PRODUCT_1);
        inventoryPage.addToCart(PRODUCT_2);
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 2,
                "Số lượng trên biểu tượng giỏ hàng phải là 2");

        step("Bấm nút Remove cho sản phẩm '" + PRODUCT_1 + "'");
        inventoryPage.removeProduct(PRODUCT_1);

        Assert.assertEquals(inventoryPage.getProductButtonText(PRODUCT_1), "Add to cart",
                "Sản phẩm đã Remove phải đổi nút lại thành 'Add to cart'");
        Assert.assertEquals(inventoryPage.getProductButtonText(PRODUCT_2), "Remove",
                "Sản phẩm chưa Remove vẫn phải giữ nút 'Remove'");
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), 1,
                "Số lượng trên biểu tượng giỏ hàng phải giảm từ 2 xuống 1");
    }
}
