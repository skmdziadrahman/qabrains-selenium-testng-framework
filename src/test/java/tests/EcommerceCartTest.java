package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommerceCartPage;
import pages.EcommercePage;
import pages.EcommerceProductsPage;

/**
 * Cart page: items, quantities, totals, removing items.
 */
public class EcommerceCartTest extends BaseTest {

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
		products.waitForProducts();
	}

	// adds the first product (Sample Shirt Name, $49.99) and opens the cart
	private void addShirtAndOpenCart() {
		shop.addFirstProductToCart();
		shop.isNotificationShown("Added to cart");
		cart.open();
	}

	@Test(description = "Empty cart shows a message")
	public void emptyCartShowsMessage() {
		cart.open();

		Assert.assertTrue(cart.isEmptyMessageShown());
		Assert.assertEquals(cart.countRows(), 0);
	}

	@Test(description = "Continue Shopping on the empty cart returns to the products")
	public void continueShoppingFromEmptyCart() {
		cart.open();
		cart.isEmptyMessageShown();
		cart.continueShopping();

		Assert.assertEquals(products.countProducts(), 9);
	}

	@Test(description = "Cart shows the added product with name, quantity, price and total")
	public void cartShowsAddedProduct() {
		addShirtAndOpenCart();

		Assert.assertEquals(cart.countRows(), 1);
		Assert.assertEquals(cart.getName(1), "Sample Shirt Name");
		Assert.assertEquals(cart.getQuantity(1), 1);
		Assert.assertEquals(cart.getPrice(1), "$49.99");
		Assert.assertEquals(cart.getTotal(1), "$49.99");
	}

	@Test(description = "+ increases quantity and total")
	public void plusIncreasesQuantityAndTotal() {
		addShirtAndOpenCart();
		cart.increaseQuantity(1);

		Assert.assertEquals(cart.getQuantity(1), 2);
		Assert.assertEquals(cart.getTotal(1), "$99.98");
	}

	@Test(description = "- decreases quantity and total")
	public void minusDecreasesQuantityAndTotal() {
		addShirtAndOpenCart();
		cart.increaseQuantity(1);
		cart.increaseQuantity(1);
		cart.decreaseQuantity(1);

		Assert.assertEquals(cart.getQuantity(1), 2);
		Assert.assertEquals(cart.getTotal(1), "$99.98");
	}

	@Test(description = "Price per item stays the same when quantity changes")
	public void unitPriceDoesNotChange() {
		addShirtAndOpenCart();
		cart.increaseQuantity(1);
		cart.increaseQuantity(1);

		Assert.assertEquals(cart.getPrice(1), "$49.99");
		Assert.assertEquals(cart.getTotal(1), "$149.97");
	}

	@Test(description = "- at quantity 1 asks for confirmation; Close keeps the item")
	public void minusAtOneAsksAndCloseKeepsItem() {
		addShirtAndOpenCart();
		cart.decreaseQuantity(1);

		Assert.assertEquals(cart.getDialogTitle(), "Are you absolutely sure?");
		cart.closeDialog();
		Assert.assertEquals(cart.countRows(), 1);
		Assert.assertEquals(cart.getQuantity(1), 1);
	}

	@Test(description = "Remove + confirm deletes the item and empties the cart")
	public void removeItemEmptiesCart() {
		addShirtAndOpenCart();
		cart.clickRemove(1);
		Assert.assertEquals(cart.getDialogTitle(), "Are you absolutely sure?");
		cart.confirmRemove();

		Assert.assertTrue(cart.isEmptyMessageShown());
		Assert.assertFalse(shop.isCartBadgeShownNow(), "Cart badge should disappear");
	}

	@Test(description = "Removing one of two items keeps the other")
	public void removeOneOfTwoItems() {
		shop.addFirstProductToCart(); // Shirt
		shop.getCartCount();
		shop.addFirstProductToCart(); // Shoe (next Add to cart button)
		shop.isNotificationShown("Added to cart");
		cart.open();
		Assert.assertEquals(cart.countRows(), 2);

		cart.clickRemove(1);
		cart.confirmRemove();

		Assert.assertEquals(cart.countRows(), 1);
		Assert.assertEquals(cart.getName(1), "Sample Shoe Name");
	}

	@Test(description = "Cart badge counts different products, not total quantity")
	public void badgeCountsDifferentProducts() {
		addShirtAndOpenCart();
		cart.increaseQuantity(1);
		cart.increaseQuantity(1);

		Assert.assertEquals(cart.getQuantity(1), 3);
		Assert.assertEquals(shop.getCartCount(), "1");
	}

	@Test(description = "Continue Shopping returns to the product list")
	public void continueShoppingFromCart() {
		addShirtAndOpenCart();
		cart.continueShopping();

		Assert.assertEquals(products.countProducts(), 9);
		Assert.assertEquals(shop.getCartCount(), "1");
	}

	@Test(description = "Checkout button opens the information step")
	public void checkoutOpensInformationStep() {
		addShirtAndOpenCart();
		cart.checkout();

		Assert.assertTrue(shop.getCurrentUrl().contains("/ecommerce/checkout-info"));
	}
}
