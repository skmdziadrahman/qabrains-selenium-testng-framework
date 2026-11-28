package tests;

import java.util.Arrays;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommercePage;
import pages.EcommerceProductsPage;

/**
 * Favorites (heart icon) on the E-Commerce site.
 */
public class EcommerceFavoritesTest extends BaseTest {

	private EcommercePage shop;
	private EcommerceProductsPage products;

	@BeforeMethod
	public void loginToShop() {
		restartBrowser();
		shop = new EcommercePage(driver);
		products = new EcommerceProductsPage(driver);
		shop.openFresh();
		shop.login(dataProperties.getProperty("ecomEmail1"), dataProperties.getProperty("ecomPassword"));
	}

	@Test(description = "Favorites page is empty for a new user")
	public void favoritesStartEmpty() {
		products.openFavoritesPage();

		Assert.assertTrue(products.isNoFavoritesMessageShown());
	}

	@Test(description = "Clicking the heart adds the product to favorites")
	public void heartAddsToFavorites() {
		products.toggleFavoriteOnCard(1);

		Assert.assertTrue(shop.isNotificationShown("Added to favorites"));
	}

	@Test(description = "A favorited product appears on the Favorites page")
	public void favoriteAppearsOnFavoritesPage() {
		products.toggleFavoriteOnCard(2);
		shop.isNotificationShown("Added to favorites");

		products.openFavoritesPage();

		Assert.assertEquals(products.getProductNames(), Arrays.asList("Sample Shoe Name"));
	}

	@Test(description = "Two favorites both appear on the Favorites page")
	public void twoFavoritesAppear() {
		products.toggleFavoriteOnCard(1);
		shop.isNotificationShown("Added to favorites");
		products.toggleFavoriteOnCard(4);

		products.openFavoritesPage();

		Assert.assertEquals(products.countProducts(), 2);
		Assert.assertEquals(products.getProductNames(), Arrays.asList("Sample Shirt Name", "Sample Trouser Name"));
	}

	@Test(description = "Clicking the heart again removes the favorite")
	public void heartTwiceRemovesFavorite() {
		products.toggleFavoriteOnCard(1);
		shop.isNotificationShown("Added to favorites");
		products.toggleFavoriteOnCard(1);

		Assert.assertTrue(shop.isNotificationShown("Removed from favorites"));
		products.openFavoritesPage();
		Assert.assertTrue(products.isNoFavoritesMessageShown());
	}

	@Test(description = "A product can be favorited from its details page")
	public void favoriteFromDetailsPage() {
		products.openProductByPosition(3);
		products.toggleFavoriteOnDetails();
		shop.isNotificationShown("Added to favorites");

		products.openFavoritesPage();

		Assert.assertEquals(products.getProductNames(), Arrays.asList("Sample Jacket Name"));
	}

	@Test(description = "Favorites are kept after reloading the page")
	public void favoritesSurviveReload() {
		products.toggleFavoriteOnCard(5);
		shop.isNotificationShown("Added to favorites");

		driver.navigate().refresh();
		products.openFavoritesPage();

		Assert.assertEquals(products.getProductNames(), Arrays.asList("Sample T-Shirt Name"));
	}

	@Test(description = "Each user has their own favorites")
	public void favoritesAreSeparatePerUser() {
		products.toggleFavoriteOnCard(1);
		shop.isNotificationShown("Added to favorites");

		shop.logout();
		shop.login(dataProperties.getProperty("ecomEmail2"), dataProperties.getProperty("ecomPassword"));
		products.openFavoritesPage();

		Assert.assertTrue(products.isNoFavoritesMessageShown());
	}

	@Test(description = "A product can be added to cart from the Favorites page")
	public void addToCartFromFavorites() {
		products.toggleFavoriteOnCard(1);
		shop.isNotificationShown("Added to favorites");
		products.openFavoritesPage();
		products.waitForProducts();

		shop.addFirstProductToCart();

		Assert.assertTrue(shop.isNotificationShown("Added to cart"));
		Assert.assertEquals(shop.getCartCount(), "1");
	}
}
