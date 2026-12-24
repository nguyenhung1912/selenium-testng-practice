package SauceDemo.tests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import SauceDemo.core.BaseTest;
import SauceDemo.pages.InventoryPage;

public class TC01_SortProductsTest extends BaseTest {

    @Test(priority = 1, description = "Sắp xếp sản phẩm theo Name (Z to A)")
    public void testSortByNameZtoA() {
        step("Mở https://www.saucedemo.com/ và đăng nhập vào trang Swag Labs");
        InventoryPage inventoryPage = openAndLogin();
        Assert.assertTrue(inventoryPage.isProductsPageVisible(), "Không hiển thị trang Products");

        step("Chọn kiểu sắp xếp: Name (Z to A)");
        inventoryPage.selectSortOption("Name (Z to A)");
        Assert.assertEquals(inventoryPage.getSelectedSortOption(), "Name (Z to A)",
                "Dropdown sắp xếp không chọn đúng Name (Z to A)");

        List<String> actualNames = inventoryPage.getAllProductNames();
        List<String> expectedNames = new ArrayList<>(actualNames);
        expectedNames.sort(Comparator.reverseOrder());

        step("Danh sách tên sau khi sắp xếp Z -> A: " + actualNames);
        Assert.assertFalse(actualNames.isEmpty(), "Danh sách sản phẩm bị rỗng");
        Assert.assertEquals(actualNames, expectedNames,
                "Sản phẩm không được sắp xếp đúng thứ tự Name (Z to A)");
    }

    @Test(priority = 2, description = "Sắp xếp sản phẩm theo Price (low to high)")
    public void testSortByPriceLowToHigh() {
        step("Mở https://www.saucedemo.com/ và đăng nhập vào trang Swag Labs");
        InventoryPage inventoryPage = openAndLogin();
        Assert.assertTrue(inventoryPage.isProductsPageVisible(), "Không hiển thị trang Products");

        step("Chọn kiểu sắp xếp: Price (low to high)");
        inventoryPage.selectSortOption("Price (low to high)");
        Assert.assertEquals(inventoryPage.getSelectedSortOption(), "Price (low to high)",
                "Dropdown sắp xếp không chọn đúng Price (low to high)");

        List<Double> actualPrices = inventoryPage.getAllProductPrices();
        List<Double> expectedPrices = new ArrayList<>(actualPrices);
        Collections.sort(expectedPrices);

        step("Danh sách giá sau khi sắp xếp tăng dần: " + actualPrices);
        Assert.assertFalse(actualPrices.isEmpty(), "Danh sách giá sản phẩm bị rỗng");
        Assert.assertEquals(actualPrices, expectedPrices,
                "Sản phẩm không được sắp xếp đúng thứ tự Price (low to high)");
    }
}
