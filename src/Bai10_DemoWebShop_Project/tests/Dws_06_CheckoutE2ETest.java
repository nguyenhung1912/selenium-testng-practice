package Bai10_DemoWebShop_Project.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsAccountPage;
import Bai10_DemoWebShop_Project.pages.DwsCartPage;
import Bai10_DemoWebShop_Project.pages.DwsCheckoutPage;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsProductPage;

/**
 * Module 6: Thanh toan End-to-End 6 buoc (One-Page Checkout: Billing -> Shipping -> Method -> Payment -> Confirm)
 * va doi chieu ma don hang + tong tien trong My Account -> Orders History (Data-Driven Excel).
 */
public class Dws_06_CheckoutE2ETest extends BaseTest {

    @Override
    protected String sheetName() {
        return "Dws_Checkout";
    }

    @Test(dataProvider = "excelData",
            description = "Kiem thu luong Checkout E2E 6 buoc va validation dia chi thanh toan tu Excel")
    public void testCheckoutE2E_DataDriven(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String slug = data.get("ProductSlug");
        String productName = data.get("ProductName");
        int qty = Integer.parseInt(data.get("Qty"));
        String expected = data.get("ExpectedResult");
        String defaultPass = config.get("demowebshop.default.password", "AutoTest@123");

        step(tcId + ": Tao tai khoan moi de dam bao lich su don hang & dia chi sach");
        registerAndStayLoggedIn("bai10.chk", "Order", "Tester", defaultPass);

        step("Them " + productName + " x" + qty + " vao gio hang");
        driver.get(baseUrl + slug);
        DwsProductPage product = new DwsProductPage(driver, timeout);
        product.waitUntilLoaded();
        double unitPrice = product.getProductPrice();
        product.setQuantity(qty).addToCartAndGetNotification();

        DwsCartPage cart = new DwsHomePage(driver, timeout).goToCart();
        double expectedSubTotal = unitPrice * qty;
        Assert.assertEquals(cart.getSubTotal(), expectedSubTotal, 0.01);

        DwsCheckoutPage checkout = cart.agreeTermsAndCheckout();
        checkout.fillNewBillingAddress(
                data.get("Country"), data.get("City"), data.get("Address1"), data.get("Zip"), data.get("Phone"));

        if ("ORDER_COMPLETED".equalsIgnoreCase(expected)) {
            step("Thuc hien 6 buoc Checkout: Billing -> Shipping -> Method -> Payment -> Info -> Confirm");
            checkout.completeBillingStep()
                    .completeShippingAddressStep()
                    .selectShippingMethodAndContinue(data.get("ShippingOption"))
                    .selectPaymentMethodAndContinue(data.get("PaymentOption"))
                    .completePaymentInfoStep();

            double confirmSub = checkout.getConfirmSubTotal();
            double shippingFee = checkout.getConfirmShippingFee();
            double paymentFee = checkout.getConfirmPaymentFee();
            double orderTotal = checkout.getConfirmOrderTotal();

            step(String.format("Doi chieu tong tien: SubTotal=%.2f, Shipping=%.2f, PaymentFee=%.2f, Total=%.2f",
                    confirmSub, shippingFee, paymentFee, orderTotal));
            Assert.assertEquals(confirmSub, expectedSubTotal, 0.01, "SubTotal tai buoc Confirm khong khop");
            Assert.assertEquals(orderTotal, confirmSub + shippingFee + paymentFee, 0.01,
                    "Order Total phai bang SubTotal + Shipping + Payment Fee");

            checkout.confirmOrder();
            Assert.assertEquals(checkout.getCompletedMessage(), "Your order has been successfully processed!");
            String orderNumber = checkout.getOrderNumber();
            Assert.assertFalse(orderNumber.isBlank(), "Phai sinh ra ma don hang (Order number)");

            DwsHomePage home = checkout.clickCompletedContinue();
            Assert.assertEquals(home.getHeaderCartCount(), 0, "Sau khi dat hang gio hang phai ve 0");

            step("Kiem tra don hang #" + orderNumber + " trong My Account -> Orders History");
            DwsAccountPage account = home.goToMyAccount().openOrders();
            Assert.assertTrue(account.isOrderPresent(orderNumber),
                    "Don hang #" + orderNumber + " phai xuat hien trong lich su Orders");
            String summary = account.getOrderSummaryText(orderNumber);
            Assert.assertTrue(summary.contains(String.format("%.2f", orderTotal)),
                    "Tong tien trong Orders History khong khop: " + summary);
            recordActual(String.format("Order #%s | Total=%.2f | Verified in Orders History", orderNumber, orderTotal));
        } else {
            step("Bam Continue khi thieu thong tin dia chi -> kiem tra thong bao loi");
            checkout.clickBillingContinue();
            String errors = checkout.getBillingValidationErrors();
            recordActual(errors);
            Assert.assertTrue(errors.contains(expected),
                    "Loi validation khong khop. Mong doi chua: [" + expected + "] - Thuc te: [" + errors + "]");
        }
    }
}
