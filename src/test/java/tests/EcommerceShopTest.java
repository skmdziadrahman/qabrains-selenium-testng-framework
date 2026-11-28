package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommercePage;

/**
 * Shopping tests for the demo E-Commerce site: cart, sorting, favorites page.
 * Every test starts logged in with an empty cart.
 */
public class EcommerceShopTest extends BaseTest {

	private EcommercePage shop;

	// every test gets a brand-new browser, so one account's cart or login can never affect the next test
	@BeforeMethod
	public void loginToShop() {
		restartBrowser();
		shop = new EcommercePage(driver);
		shop.openFresh();
		shop.login(dataProperties.getProperty("ecomEmail1"), dataProperties.getProperty("ecomPassword"));
	}

	@Test(description = "Cart badge is hidden when the cart is empty")
	public void emptyCartHasNoBadge() {
		shop.countAddToCartButtons(); // wait for products
		Assert.assertFalse(shop.isCartBadgeShownNow(), "Badge should not show for an empty cart");
	}

	@Test(description = "Adding a product shows a message and cart count 1")
	public void addProductToCart() {
		shop.addFirstProductToCart();

		Assert.assertTrue(shop.isNotificationShown("Added to cart"));
		Assert.assertEquals(shop.getCartCount(), "1");
		Assert.assertTrue(shop.isRemoveFromCartShownNow(), "Button should change to Remove from cart");
	}

	@Test(description = "Adding two products shows cart count 2")
	public void addTwoProductsToCart() {
		shop.addFirstProductToCart(); // after this, the next "Add to cart" button is the 2nd product
		shop.getCartCount();
		shop.addFirstProductToCart();

		Assert.assertEquals(shop.getCartCount(), "2");
	}

	@Test(description = "Removing the product empties the cart")
	public void removeProductFromCart() {
		shop.addFirstProductToCart();
		Assert.assertEquals(shop.getCartCount(), "1");

		shop.removeFirstProductFromCart();

		Assert.assertTrue(shop.isNotificationShown("Removed from cart"));
		shop.countAddToCartButtons();
		Assert.assertFalse(shop.isCartBadgeShownNow(), "Badge should disappear when cart is empty");
	}

	@Test(description = "Cart is kept after reloading the page")
	public void cartSurvivesPageReload() {
		shop.addFirstProductToCart();
		Assert.assertEquals(shop.getCartCount(), "1");

		driver.navigate().refresh();

		Assert.assertEquals(shop.getCartCount(), "1");
	}

	@Test(description = "Cart icon opens the cart page")
	public void cartIconOpensCartPage() {
		shop.addFirstProductToCart();
		shop.openCart();

		Assert.assertTrue(shop.getCurrentUrl().contains("/ecommerce/cart"));
	}

	@Test(description = "Sort Low to High updates the page")
	public void sortLowToHigh() {
		shop.sortBy("Low to High (Price)");

		shop.waitForUrlToContain("order_by=low");
		Assert.assertEquals(shop.getSortDropdownText(), "Low to High (Price)");
	}

	@Test(description = "Sort High to Low updates the page")
	public void sortHighToLow() {
		shop.sortBy("High to Low (Price)");

		shop.waitForUrlToContain("order_by=high");
	}

	@Test(description = "Sort A to Z updates the page")
	public void sortAtoZ() {
		shop.sortBy("A to Z (Ascending)");

		shop.waitForUrlToContain("order_by=asc");
	}

	@Test(description = "Sort Z to A updates the page")
	public void sortZtoA() {
		shop.sortBy("Z to A (Descending)");

		shop.waitForUrlToContain("order_by=dsc");
	}

	@Test(description = "Favorites page opens from the user menu")
	public void favoritesPageOpens() {
		shop.openFavorites();

		Assert.assertTrue(shop.getCurrentUrl().contains("/ecommerce/favorites"));
	}

	@Test(description = "Each user has their own cart")
	public void cartIsSeparatePerUser() {
		shop.addFirstProductToCart();
		Assert.assertEquals(shop.getCartCount(), "1");

		shop.logout();
		shop.login(dataProperties.getProperty("ecomEmail2"), dataProperties.getProperty("ecomPassword"));

		shop.countAddToCartButtons();
		Assert.assertFalse(shop.isCartBadgeShownNow(), "Second user's cart should be empty");
	}
}
