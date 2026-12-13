package Bai10_DemoWebShop_Project.tests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import Bai10_DemoWebShop_Project.core.BaseTest;
import Bai10_DemoWebShop_Project.pages.DwsHomePage;
import Bai10_DemoWebShop_Project.pages.DwsSearchAndCategoryPage;

/**
 * Module 3: Tim kiem co ban (Excel), Tim kiem nang cao (danh muc + khoang gia),
 * Sap xep 4 chieu (A-Z, Z-A, Gia tang/giam) va Che do hien thi (List/Grid, Page Size).
 */
public class Dws_03_SearchAndCatalogTest extends BaseTest {

    @Override
    protected String sheetName() {
        return "Dws_Search";
    }

    @BeforeMethod(alwaysRun = true)
    public void openHome() {
        driver.get(baseUrl);
    }

    @Test(priority = 1, dataProvider = "excelData",
            description = "Tim kiem san pham voi nhieu tu khoa tu Excel (co ket qua / khong co / qua ngan)")
    public void testBasicSearch_DataDriven(Map<String, String> data) {
        String tcId = data.get("TC_ID");
        String keyword = data.get("Keyword");
        String expectedType = data.get("ExpectedType");
        String expectedValue = data.get("ExpectedValue");

        step(tcId + ": Tim kiem tu khoa '" + keyword + "'");
        DwsSearchAndCategoryPage resultPage = new DwsHomePage(driver, timeout).search(keyword);

        if ("FOUND".equalsIgnoreCase(expectedType)) {
            List<String> titles = resultPage.getProductTitles();
            Assert.assertFalse(titles.isEmpty(), "Phai tra ve it nhat 1 san pham cho tu khoa: " + keyword);
            boolean matched = titles.stream().allMatch(t -> t.toLowerCase().contains(expectedValue.toLowerCase()));
            Assert.assertTrue(matched, "Ket qua co san pham khong chua '" + expectedValue + "' trong " + titles);
            recordActual("Tim thay " + titles.size() + " SP: " + titles.get(0));
        } else {
            String msg = resultPage.getSearchMessage();
            recordActual(msg);
            step("Thong bao tim kiem: " + msg);
            Assert.assertTrue(msg.contains(expectedValue),
                    "Thong bao khong khop. Mong doi chua: [" + expectedValue + "] - Thuc te: [" + msg + "]");
        }
    }

    @Test(priority = 2, description = "CAT_05 - Tim kiem nang cao (Advanced Search) loc theo danh muc Books & khoang gia 5 - 15")
    public void testAdvancedSearchByCategoryAndPriceRange() {
        step("Mo trang /search va loc Advanced Search: keyword='Book', Category='Books', gia 5 -> 15");
        driver.get(baseUrl + "/search");
        DwsSearchAndCategoryPage searchPage = new DwsSearchAndCategoryPage(driver, timeout);
        searchPage.performAdvancedSearch("Book", "Books", true, "5", "15");

        List<String> titles = searchPage.getProductTitles();
        List<Double> prices = searchPage.getProductPrices();
        Assert.assertFalse(titles.isEmpty(), "Phai tim thay sach trong khoang gia 5 - 15");
        for (Double price : prices) {
            Assert.assertTrue(price >= 5.0 && price <= 15.0,
                    "Gia san pham " + price + " nam ngoai khoang loc [5, 15]");
        }
        recordActual("Advanced Search OK: " + titles.size() + " SP trong khoang gia 5-15 -> " + titles);
    }

    @Test(priority = 3, description = "CAT_06 - Sap xep danh muc Books theo Gia (Tang dan & Giam dan)")
    public void testCategoryBooksSortByPrice() {
        step("Mo danh muc Books va kiem tra sap xep gia Low->High va High->Low");
        driver.get(baseUrl + "/books");
        DwsSearchAndCategoryPage books = new DwsSearchAndCategoryPage(driver, timeout);
        books.waitUntilLoaded();

        List<Double> baseline = books.getProductPrices();
        Assert.assertTrue(baseline.size() >= 2, "Can it nhat 2 san pham de kiem tra sap xep");

        List<Double> expectedAsc = new ArrayList<>(baseline);
        Collections.sort(expectedAsc);
        books.sortBy("Price: Low to High");
        Assert.assertEquals(books.getProductPrices(), expectedAsc, "Gia sach chua duoc sap xep tang dan");

        List<Double> expectedDesc = new ArrayList<>(baseline);
        expectedDesc.sort(Collections.reverseOrder());
        books.sortBy("Price: High to Low");
        Assert.assertEquals(books.getProductPrices(), expectedDesc, "Gia sach chua duoc sap xep giam dan");
        recordActual("Sort Price Low->High & High->Low OK (" + baseline.size() + " SP)");
    }

    @Test(priority = 4, description = "CAT_07 - Sap xep danh muc Books theo Ten (A->Z & Z->A)")
    public void testCategoryBooksSortByName() {
        step("Mo danh muc Books va kiem tra sap xep ten A->Z va Z->A");
        driver.get(baseUrl + "/books");
        DwsSearchAndCategoryPage books = new DwsSearchAndCategoryPage(driver, timeout);
        books.waitUntilLoaded();

        List<String> baseline = books.getProductTitles();
        Assert.assertTrue(baseline.size() >= 2);

        List<String> expectedAZ = new ArrayList<>(baseline);
        expectedAZ.sort(String.CASE_INSENSITIVE_ORDER);
        books.sortBy("Name: A to Z");
        Assert.assertEquals(books.getProductTitles(), expectedAZ, "Ten sach chua sap xep A -> Z");

        List<String> expectedZA = new ArrayList<>(baseline);
        expectedZA.sort(String.CASE_INSENSITIVE_ORDER.reversed());
        books.sortBy("Name: Z to A");
        Assert.assertEquals(books.getProductTitles(), expectedZA, "Ten sach chua sap xep Z -> A");
        recordActual("Sort Name A->Z & Z->A OK (" + baseline.size() + " SP)");
    }

    @Test(priority = 5, description = "CAT_08 - Chuyen doi che do hien thi List/Grid va gioi han Page Size")
    public void testCatalogViewModeAndPageSize() {
        step("Mo danh muc Apparel & Shoes, doi View Mode List <-> Grid va Page Size = 4");
        driver.get(baseUrl + "/apparel-shoes");
        DwsSearchAndCategoryPage catalog = new DwsSearchAndCategoryPage(driver, timeout);
        catalog.waitUntilLoaded();

        catalog.selectViewMode("List");
        Assert.assertTrue(catalog.isListViewActive(), "Phai chuyen sang giao dien List");

        catalog.selectViewMode("Grid");
        Assert.assertTrue(catalog.isGridViewActive(), "Phai chuyen ve giao dien Grid");

        catalog.selectPageSize("4");
        int count = catalog.getProductTitles().size();
        Assert.assertTrue(count > 0 && count <= 4, "So san pham hien thi phai <= 4 khi chon Page Size 4, thuc te: " + count);
        recordActual("ViewMode List/Grid & PageSize=4 OK (hien thi " + count + " SP)");
    }
}
