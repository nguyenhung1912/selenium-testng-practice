package Bai10_DemoWebShop_Project.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import common.BasePage;

/** Page Object chung cho Header, Navigation va Search bar cua Demo Web Shop. */
public class DwsHomePage extends BasePage {

    private final By loginLink = By.cssSelector("a.ico-login");
    private final By logoutLink = By.cssSelector("a.ico-logout");
    private final By accountEmailLink = By.cssSelector("div.header-links a.account");
    private final By cartLink = By.cssSelector("li#topcartlink a.ico-cart");
    private final By cartQty = By.cssSelector("li#topcartlink span.cart-qty");
    private final By wishlistLink = By.cssSelector("div.header-links a.ico-wishlist");
    private final By wishlistQty = By.cssSelector("div.header-links span.wishlist-qty");
    private final By searchInput = By.id("small-searchterms");
    private final By searchBtn = By.cssSelector("input.search-box-button");

    public DwsHomePage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public DwsLoginPage goToLogin() {
        click(loginLink);
        DwsLoginPage page = new DwsLoginPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public DwsAccountPage goToMyAccount() {
        click(accountEmailLink);
        DwsAccountPage page = new DwsAccountPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public boolean isLoggedIn() {
        return isDisplayed(logoutLink);
    }

    public String getLoggedInEmail() {
        return getText(accountEmailLink);
    }

    public DwsHomePage logout() {
        if (isLoggedIn()) {
            click(logoutLink);
            waitVisible(loginLink);
        }
        return this;
    }

    public int getHeaderCartCount() {
        String txt = getText(cartQty).replaceAll("\\D+", "");
        return txt.isEmpty() ? 0 : Integer.parseInt(txt);
    }

    public int getHeaderWishlistCount() {
        String txt = getText(wishlistQty).replaceAll("\\D+", "");
        return txt.isEmpty() ? 0 : Integer.parseInt(txt);
    }

    public DwsCartPage goToCart() {
        click(cartLink);
        DwsCartPage page = new DwsCartPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public DwsWishlistPage goToWishlist() {
        click(wishlistLink);
        DwsWishlistPage page = new DwsWishlistPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }

    public DwsSearchAndCategoryPage search(String keyword) {
        type(searchInput, keyword);
        click(searchBtn);
        DwsSearchAndCategoryPage page = new DwsSearchAndCategoryPage(driver, timeout);
        page.waitUntilLoaded();
        return page;
    }
}
