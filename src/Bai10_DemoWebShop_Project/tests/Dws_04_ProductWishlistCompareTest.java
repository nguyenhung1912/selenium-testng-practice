package Bai10_DemoWebShop_Project.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsCartPage;
import Bai10_DemoWebShop_Project.pages.DwsComparePage;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsProductPage;
import Bai10_DemoWebShop_Project.pages.DwsWishlistPage;

/**
 * Module 4: Chi tiet san pham, Danh sach yeu thich (Wishlist -> Cart) va So sanh san pham (Compare).
 */
public class Dws_04_ProductWishlistCompareTest extends BaseTest {

    private static final String HEART_SLUG = "/black-white-diamond-heart";
    private static final String HEART_NAME = "Black & White Diamond Heart";
    private static final String HEALTH_SLUG = "/health";
    private static final String HEALTH_NAME = "Health Book";

    @BeforeMethod(alwaysRun = true)
    public void startFreshGuestSession() {
        driver.manage().deleteAllCookies();
        driver.get(baseUrl);
    }

    @Test(priority = 1, description = "PWC_01 - Kiem tra thong tin chi tiet san pham (ten, gia, mo ta)")
    public void testProductDetailInformation() {
        step("Mo trang chi tiet san pham " + HEART_NAME);
        driver.get(baseUrl + HEART_SLUG);
        DwsProductPage product = new DwsProductPage(driver, timeout);
        product.waitUntilLoaded();

        Assert.assertEquals(product.getProductName(), HEART_NAME);
        Assert.assertTrue(product.getProductPrice() > 0, "Gia san pham phai > 0");
        Assert.assertFalse(product.getShortDescription().isBlank(), "Mo ta ngan khong duoc rong");
        recordActual(HEART_NAME + " | Price = " + product.getProductPrice());
    }

    @Test(priority = 2, description = "PWC_02 - Them san pham vao Wishlist va cap nhat so luong")
    public void testAddToWishlistAndUpdateQuantity() {
        step("Them " + HEART_NAME + " vao Wishlist");
        driver.get(baseUrl + HEART_SLUG);
        DwsProductPage product = new DwsProductPage(driver, timeout);
        product.waitUntilLoaded();
        String msg = product.addToWishlistAndGetNotification();
        Assert.assertTrue(msg.contains("The product has been added to your wishlist"), msg);

        DwsHomePage home = new DwsHomePage(driver, timeout);
        Assert.assertEquals(home.getHeaderWishlistCount(), 1, "Badge Wishlist tren header phai la 1");

        step("Mo Wishlist va cap nhat so luong 1 -> 3");
        DwsWishlistPage wishlist = home.goToWishlist();
        Assert.assertEquals(wishlist.getProductNames(), List.of(HEART_NAME));
        wishlist.updateItemQuantity(HEART_NAME, 3);
        Assert.assertEquals(wishlist.getItemQuantity(HEART_NAME), 3);
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderWishlistCount(), 3);
        recordActual("Wishlist qty updated 1 -> 3 OK");
    }

    @Test(priority = 3, description = "PWC_03 - Chuyen san pham truc tiep tu Wishlist sang Shopping Cart")
    public void testMoveItemFromWishlistToCart() {
        step("Them " + HEALTH_NAME + " vao Wishlist -> chuyen sang Shopping Cart");
        driver.get(baseUrl + HEALTH_SLUG);
        DwsProductPage product = new DwsProductPage(driver, timeout);
        product.waitUntilLoaded();
        product.addToWishlistAndGetNotification();

        DwsWishlistPage wishlist = new DwsHomePage(driver, timeout).goToWishlist();
        DwsCartPage cart = wishlist.moveItemToCart(HEALTH_NAME);

        Assert.assertEquals(cart.getProductNames(), List.of(HEALTH_NAME), "San pham phai xuat hien trong Cart");
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderCartCount(), 1);
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderWishlistCount(), 0,
                "Wishlist phai ve 0 sau khi chuyen sang Cart");
        recordActual("Moved " + HEALTH_NAME + " from Wishlist -> Cart OK");
    }

    @Test(priority = 4, description = "PWC_04 - Xoa san pham khoi Wishlist")
    public void testRemoveItemFromWishlist() {
        step("Them " + HEART_NAME + " vao Wishlist -> xoa khoi Wishlist");
        driver.get(baseUrl + HEART_SLUG);
        DwsProductPage product = new DwsProductPage(driver, timeout);
        product.waitUntilLoaded();
        product.addToWishlistAndGetNotification();

        DwsWishlistPage wishlist = new DwsHomePage(driver, timeout).goToWishlist();
        wishlist.removeItem(HEART_NAME);

        Assert.assertTrue(wishlist.isWishlistEmpty(), "Wishlist phai trong sau khi xoa");
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderWishlistCount(), 0);
        recordActual("Wishlist cleared OK");
    }

    @Test(priority = 5, description = "PWC_05 - Them 2 san pham vao Compare Products, xoa 1 va Clear list")
    public void testCompareProductsAddRemoveAndClear() {
        step("Them 2 san pham vao danh sach so sanh: " + HEART_NAME + " & " + HEALTH_NAME);
        driver.get(baseUrl + HEART_SLUG);
        DwsProductPage p1 = new DwsProductPage(driver, timeout);
        p1.waitUntilLoaded();
        p1.addToCompareList();

        driver.get(baseUrl + HEALTH_SLUG);
        DwsProductPage p2 = new DwsProductPage(driver, timeout);
        p2.waitUntilLoaded();
        DwsComparePage compare = p2.addToCompareList();

        List<String> compared = compare.getComparedProductNames();
        Assert.assertEquals(compared.size(), 2, "Phai co dung 2 san pham trong bang so sanh");
        Assert.assertTrue(compared.contains(HEART_NAME) && compared.contains(HEALTH_NAME));

        step("Xoa 1 san pham -> con 1 -> bam Clear list");
        compare.removeFirstProduct();
        Assert.assertEquals(compare.getComparedProductNames().size(), 1);

        compare.clearCompareList();
        Assert.assertTrue(compare.isCompareListEmpty(), "Danh sach so sanh phai trong sau khi Clear list");
        recordActual("Compare 2 SP -> remove 1 -> Clear list OK");
    }
}
