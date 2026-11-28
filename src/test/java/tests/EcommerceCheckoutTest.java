package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommerceCartPage;
import pages.EcommerceCheckoutPage;
import pages.EcommercePage;
import pages.EcommerceProductsPage;

/**
 * Checkout flow: Your Information -> Overview (5% tax) -> Complete.
 */
public class EcommerceCheckoutTest extends BaseTest {

	private EcommercePage shop;
	private EcommerceProductsPage products;
	private EcommerceCartPage cart;
	private EcommerceCheckoutPage checkout;
	private String email;

	@BeforeMethod
	public void loginToShop() {
		restartBrowser();
		shop = new EcommercePage(driver);
		products = new EcommerceProductsPage(driver);
		cart = new EcommerceCartPage(driver);
		checkout = new EcommerceCheckoutPage(driver);
		email = dataProperties.getProperty("ecomEmail1");
		shop.openFresh();
		shop.login(email, dataProperties.getProperty("ecomPassword"));
	}

	// adds product id 2 (Sample Shoe Name, $89.00) and goes to the information step
	private void addShoeAndStartCheckout() {
		products.openProductById(2);
		products.addToCartFromDetails();
		shop.isNotificationShown("Added to cart");
		cart.open();
		cart.checkout();
		checkout.isInformationStepShown();
	}

	@Test(description = "Information step shows the logged-in email, locked")
	public void informationStepShowsLockedEmail() {
		addShoeAndStartCheckout();

		Assert.assertEquals(checkout.getEmail(), email);
		Assert.assertFalse(checkout.isEmailEditable(), "Email should not be editable");
	}

	@Test(description = "Information step placeholders and default zip code")
	public void informationStepDefaults() {
		addShoeAndStartCheckout();

		Assert.assertEquals(checkout.getFirstNamePlaceholder(), "Ex. John");
		Assert.assertEquals(checkout.getLastNamePlaceholder(), "Ex. Doe");
		Assert.assertEquals(checkout.getZipCode(), "1207");
	}

	@Test(description = "Cancel on the information step goes back to the cart")
	public void cancelInformationGoesBack() {
		addShoeAndStartCheckout();
		checkout.cancel();

		shop.waitForUrlToContain("/ecommerce/cart");
		Assert.assertEquals(cart.getName(1), "Sample Shoe Name");
	}

	@Test(description = "Overview shows the item and payment/shipping information")
	public void overviewShowsItemAndInformation() {
		addShoeAndStartCheckout();
		checkout.fillInformation("Test", "User", "1212");
		checkout.continueToOverview();

		Assert.assertEquals(checkout.countOverviewItems(), 1);
		Assert.assertTrue(checkout.isTextShown("SampleCard #43287"));
		Assert.assertTrue(checkout.isTextShown("Free Express Delivery"));
	}

	@Test(description = "Overview calculates item total, 5% tax and total")
	public void overviewCalculatesTaxAndTotal() {
		addShoeAndStartCheckout();
		checkout.fillInformation("Test", "User", "1212");
		checkout.continueToOverview();

		Assert.assertEquals(checkout.getItemTotal(), "Item Total : $89.00");
		Assert.assertEquals(checkout.getTax(), "Tax : $4.45");
		Assert.assertEquals(checkout.getGrandTotal(), "Total : $93.45");
	}

	@Test(description = "Overview total uses quantity (2 x $89.00)")
	public void overviewTotalUsesQuantity() {
		addShoeAndStartCheckout();
		checkout.cancel();
		shop.waitForUrlToContain("/ecommerce/cart");
		cart.increaseQuantity(1);
		cart.checkout();
		checkout.continueToOverview();

		Assert.assertEquals(checkout.getItemTotal(), "Item Total : $178.00");
		Assert.assertEquals(checkout.getTax(), "Tax : $8.90");
		Assert.assertEquals(checkout.getGrandTotal(), "Total : $186.90");
	}

	@Test(description = "Cancel on the overview goes back to the information step")
	public void cancelOverviewGoesBack() {
		addShoeAndStartCheckout();
		checkout.continueToOverview();
		checkout.cancel();

		Assert.assertTrue(checkout.isInformationStepShown());
	}

	@Test(description = "Finish completes the order and shows the thank-you message")
	public void finishCompletesOrder() {
		addShoeAndStartCheckout();
		checkout.fillInformation("Test", "User", "1212");
		checkout.continueToOverview();
		checkout.finish();

		Assert.assertEquals(checkout.getThankYouText().toLowerCase(), "thank you for your order!");
		Assert.assertTrue(checkout.getCompleteMessage().contains("Your order has been dispatched"));
	}

	@Test(description = "Cart is empty after the order is completed")
	public void cartIsEmptyAfterOrder() {
		addShoeAndStartCheckout();
		checkout.continueToOverview();
		checkout.finish();
		checkout.continueShopping();

		products.waitForProducts();
		Assert.assertFalse(shop.isCartBadgeShownNow(), "Cart should be empty after ordering");
		cart.open();
		Assert.assertTrue(cart.isEmptyMessageShown());
	}

	@Test(description = "Full purchase: two products from list to order complete")
	public void endToEndPurchaseOfTwoProducts() {
		products.waitForProducts();
		shop.addFirstProductToCart(); // Sample Shirt Name $49.99
		shop.getCartCount();
		shop.addFirstProductToCart(); // Sample Shoe Name $89.00
		shop.isNotificationShown("Added to cart");
		Assert.assertEquals(shop.getCartCount(), "2");

		cart.open();
		Assert.assertEquals(cart.countRows(), 2);
		cart.checkout();

		checkout.fillInformation("Test", "User", "1207");
		checkout.continueToOverview();
		Assert.assertEquals(checkout.countOverviewItems(), 2);
		Assert.assertEquals(checkout.getItemTotal(), "Item Total : $138.99");

		checkout.finish();
		Assert.assertEquals(checkout.getThankYouText().toLowerCase(), "thank you for your order!");
	}
}
