package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommerceCartPage;
import pages.EcommercePage;
import pages.EcommerceProductsPage;

/**
 * Product details page: information, quantity selector, add to cart, navigation.
 */
public class EcommerceProductDetailsTest extends BaseTest {

	private EcommercePage shop;
	private EcommerceProductsPage products;
	private EcommerceCartPage cart;

	@BeforeMethod
	public void loginToShop() {
		restartBrowser();
		shop = new EcommercePage(driver);
		products = new EcommerceProductsPage(driver);
		cart = new EcommerceCartPage(driver);
		shop.openFresh();
		shop.login(dataProperties.getProperty("ecomEmail1"), dataProperties.getProperty("ecomPassword"));
	}

	@Test(description = "Clicking a product name opens its details page")
	public void clickingProductOpensDetails() {
		products.openProductByPosition(1);

		shop.waitForUrlToContain("product-details?id=1");
		Assert.assertEquals(products.getDetailsName(), "Sample Shirt Name");
	}

	@Test(description = "Details page shows the right name, description and price")
	public void detailsShowCorrectInformation() {
		products.openProductByPosition(2);

		Assert.assertEquals(products.getDetailsName(), "Sample Shoe Name");
		Assert.assertEquals(products.getDetailsDescription(), "A sample description for the product.");
		Assert.assertEquals(products.getDetailsPrice(), "$89.00");
	}

	@Test(description = "Opening a product by URL works")
	public void productOpensDirectlyByUrl() {
		products.openProductById(6);

		Assert.assertEquals(products.getDetailsName(), "Sample Sunglass Name");
		Assert.assertEquals(products.getDetailsPrice(), "$256.45");
	}

	@Test(description = "A product id that does not exist shows Product not found")
	public void unknownProductShowsNotFound() {
		products.openProductById(999);

		Assert.assertTrue(products.isProductNotFoundShown());
	}

	@Test(description = "Quantity starts at 1 and cannot be typed into")
	public void quantityStartsAtOneAndIsReadOnly() {
		products.openProductByPosition(1);

		Assert.assertEquals(products.getDetailsQuantity(), 1);
		Assert.assertTrue(products.isDetailsQuantityReadOnly(), "Quantity box should be read-only");
	}

	@Test(description = "+ increases the quantity")
	public void plusIncreasesQuantity() {
		products.openProductByPosition(1);
		products.increaseDetailsQuantity();
		products.increaseDetailsQuantity();

		Assert.assertEquals(products.getDetailsQuantity(), 3);
	}

	@Test(description = "- decreases the quantity")
	public void minusDecreasesQuantity() {
		products.openProductByPosition(1);
		products.increaseDetailsQuantity();
		products.increaseDetailsQuantity();
		products.decreaseDetailsQuantity();

		Assert.assertEquals(products.getDetailsQuantity(), 2);
	}

	@Test(description = "Quantity can not go below 1")
	public void quantityCannotGoBelowOne() {
		products.openProductByPosition(1);
		products.decreaseDetailsQuantity();
		products.decreaseDetailsQuantity();

		Assert.assertEquals(products.getDetailsQuantity(), 1);
	}

	@Test(description = "Add to cart from details page shows a message and cart count 1")
	public void addToCartFromDetails() {
		products.openProductByPosition(1);
		products.addToCartFromDetails();

		Assert.assertTrue(shop.isNotificationShown("Added to cart"));
		Assert.assertEquals(shop.getCartCount(), "1");
	}

	@Test(description = "Adding quantity 3 puts 3 of that product in the cart")
	public void addThreeFromDetailsSetsCartQuantity() {
		products.openProductByPosition(1);
		products.increaseDetailsQuantity();
		products.increaseDetailsQuantity();
		products.addToCartFromDetails();
		shop.isNotificationShown("Added to cart");

		cart.open();
		Assert.assertEquals(cart.getName(1), "Sample Shirt Name");
		Assert.assertEquals(cart.getQuantity(1), 3);
		Assert.assertEquals(cart.getTotal(1), "$149.97");
	}

	@Test(description = "Back to Products returns to the product list")
	public void backToProductsReturnsToList() {
		products.openProductByPosition(1);
		products.goBackToProducts();

		Assert.assertEquals(products.countProducts(), 9);
		Assert.assertFalse(shop.getCurrentUrl().contains("product-details"));
	}
}
