package Bai10_DemoWebShop_Project.tests;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsCartPage;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsProductPage;

/**
 * Module 5: Quan ly Gio hang (Data-Driven Excel + CRUD + F5 Persistence + Coupon/GiftCard + Terms of Service).
 */
public class Dws_05_ShoppingCartTest extends BaseTest {

    private static final String LAPTOP = "14.1-inch Laptop";
    private static final String BOOK = "Computing and Internet";

    @Override
    protected String sheetName() {
        return "Dws_Cart";
    }

    @BeforeMethod(alwaysRun = true)
    public void startEmptyGuestCart() {
        driver.manage().deleteAllCookies();
        driver.get(baseUrl);
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderCartCount(), 0,
                "Gio hang cua phien moi phai rong");
    }

    private double addProduct(String slug, String name, int quantity) {
        driver.get(baseUrl + slug);
        DwsProductPage product = new DwsProductPage(driver, timeout);
        product.waitUntilLoaded();
        Assert.assertEquals(product.getProductName(), name);
        double price = product.getProductPrice();
        step("Them " + name + " x" + quantity + " (gia: " + price + ")");
        String msg = product.setQuantity(quantity).addToCartAndGetNotification();
        Assert.assertTrue(msg.contains("The product has been added to your shopping cart"), msg);
        return price;
    }

    @Test(priority = 1, dataProvider = "excelData",
            description = "Them 1 hoac nhieu san pham vao gio hang theo du lieu Excel (sheet Dws_Cart)")
    public void testAddProductsToCart_DataDriven(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        int expectedTotalQty = Integer.parseInt(data.get("ExpectedTotalQty"));
        String[] itemSpecs = data.get("Items").split(";");

        List<String> expectedNames = new ArrayList<>();
        double expectedSubTotal = 0.0;

        for (String spec : itemSpecs) {
            String[] parts = spec.trim().split("\\|");
            String slug = parts[0].trim();
            String name = parts[1].trim();
            int qty = Integer.parseInt(parts[2].trim());
            double unitPrice = addProduct(slug, name, qty);
            expectedNames.add(name);
            expectedSubTotal += unitPrice * qty;
        }

        DwsHomePage home = new DwsHomePage(driver, timeout);
        Assert.assertEquals(home.getHeaderCartCount(), expectedTotalQty, "Tong so luong tren header khong dung");

        DwsCartPage cart = home.goToCart();
        Assert.assertEquals(cart.getProductNames(), expectedNames, "Danh sach san pham trong gio khong khop");
        Assert.assertEquals(cart.getSubTotal(), expectedSubTotal, 0.01, "SubTotal tinh khong chinh xac");
        recordActual(tcId + ": " + expectedNames.size() + " loai SP | Qty=" + expectedTotalQty + " | SubTotal=" + expectedSubTotal);
    }

    @Test(priority = 2, description = "DCART_04 - Cap nhat so luong san pham trong gio va kiem tra tinh lai SubTotal")
    public void testUpdateQuantityAndRecalculateSubTotal() {
        double laptopPrice = addProduct("/141-inch-laptop", LAPTOP, 1);
        double bookPrice = addProduct("/computing-and-internet", BOOK, 2);

        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart().updateItemQuantity(BOOK, 4);
        Assert.assertEquals(cart.getItemQuantity(LAPTOP), 1);
        Assert.assertEquals(cart.getItemQuantity(BOOK), 4);
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderCartCount(), 5);
        Assert.assertEquals(cart.getSubTotal(), laptopPrice + 4 * bookPrice, 0.01);
        recordActual("Book 2 -> 4 | SubTotal = " + cart.getSubTotal());
    }

    @Test(priority = 3, description = "DCART_05 - Xoa 1 san pham trong gio, giu nguyen san pham con lai")
    public void testRemoveSingleItemFromCart() {
        addProduct("/141-inch-laptop", LAPTOP, 1);
        double bookPrice = addProduct("/computing-and-internet", BOOK, 2);

        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart().removeItem(LAPTOP);
        Assert.assertEquals(cart.getProductNames(), List.of(BOOK));
        Assert.assertEquals(cart.getItemQuantity(BOOK), 2);
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderCartCount(), 2);
        Assert.assertEquals(cart.getSubTotal(), 2 * bookPrice, 0.01);
        recordActual("Removed Laptop | Book x2 preserved");
    }

    @Test(priority = 4, description = "DCART_06 - Xoa toan bo gio hang")
    public void testClearEntireCart() {
        addProduct("/141-inch-laptop", LAPTOP, 1);
        addProduct("/computing-and-internet", BOOK, 2);

        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart().removeAllItems();
        Assert.assertTrue(cart.isCartEmpty(), "Phai hien thi Your Shopping Cart is empty!");
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderCartCount(), 0);
        recordActual("Cart empty | Header = 0");
    }

    @Test(priority = 5, description = "DCART_07 - Kiem tra gio hang van giu nguyen sau khi tai lai trang (F5)")
    public void testCartPersistenceAfterRefresh() {
        addProduct("/computing-and-internet", BOOK, 2);
        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart();
        Assert.assertEquals(cart.getItemQuantity(BOOK), 2);

        step("Tai lai trang (F5) va kiem tra gio hang van giu nguyen");
        driver.navigate().refresh();
        cart.waitUntilLoaded();
        Assert.assertEquals(cart.getProductNames(), List.of(BOOK));
        Assert.assertEquals(cart.getItemQuantity(BOOK), 2);
        Assert.assertEquals(new DwsHomePage(driver, timeout).getHeaderCartCount(), 2);
        recordActual("Cart persisted after refresh (Book x2)");
    }

    @Test(priority = 6, description = "DCART_08 - Nhap ma Coupon & Gift Card khong hop le va kiem tra thong bao loi")
    public void testInvalidCouponAndGiftCard() {
        addProduct("/computing-and-internet", BOOK, 1);
        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart();

        step("Ap dung ma giam gia khong ton tai");
        String couponMsg = cart.applyCouponAndGetMessage("INVALID_COUPON_999");
        Assert.assertTrue(couponMsg.toLowerCase().contains("couldn't be applied"),
                "Thong bao loi coupon khong dung: " + couponMsg);

        step("Ap dung ma Gift Card khong ton tai");
        String giftMsg = cart.applyGiftCardAndGetMessage("INVALID_GIFT_999");
        Assert.assertTrue(giftMsg.toLowerCase().contains("couldn't be applied"),
                "Thong bao loi gift card khong dung: " + giftMsg);
        recordActual("Coupon & GiftCard validation OK");
    }

    @Test(priority = 7, description = "DCART_09 - Bam Checkout khi chua tick Terms of Service phai hien popup canh bao")
    public void testCheckoutRequiresTermsOfService() {
        addProduct("/computing-and-internet", BOOK, 1);
        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart();

        step("Bam Checkout khi chua dong y Terms of Service");
        String warning = cart.clickCheckoutWithoutTermsAndGetWarning();
        Assert.assertTrue(warning.contains("Please accept the terms of service"),
                "Popup canh bao Terms of Service khong dung: " + warning);
        recordActual("Terms of Service warning dialog OK");
    }
}
