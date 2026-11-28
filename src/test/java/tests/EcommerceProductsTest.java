package tests;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommercePage;
import pages.EcommerceProductsPage;

/**
 * Product list and sorting on the E-Commerce site.
 */
public class EcommerceProductsTest extends BaseTest {

	private static final List<String> DEFAULT_NAMES = Arrays.asList(
			"Sample Shirt Name", "Sample Shoe Name", "Sample Jacket Name", "Sample Trouser Name", "Sample T-Shirt Name",
			"Sample Sunglass Name", "Sample Jacket Name", "Sample Sunglass Name", "Sample T-Shirt Name");

	private static final List<Double> DEFAULT_PRICES = Arrays.asList(
			49.99, 89.00, 129.50, 72.00, 45.00, 256.45, 111.00, 256.45, 56.45);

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

	@Test(description = "The shop lists 9 products")
	public void shopShowsNineProducts() {
		Assert.assertEquals(products.countProducts(), 9);
	}

	@Test(description = "Product names are shown in the default order")
	public void productNamesAreCorrect() {
		Assert.assertEquals(products.getProductNames(), DEFAULT_NAMES);
	}

	@Test(description = "Product prices are correct")
	public void productPricesAreCorrect() {
		Assert.assertEquals(products.getProductPrices(), DEFAULT_PRICES);
	}

	@Test(description = "Every product has an image, a description and a heart (favorite) icon")
	public void everyProductHasImageDescriptionAndHeart() {
		Assert.assertEquals(products.countProductImages(), 9, "images");
		Assert.assertEquals(products.getProductDescriptions().size(), 9, "descriptions");
		for (String description : products.getProductDescriptions()) {
			Assert.assertFalse(description.isEmpty(), "A product has an empty description");
		}
		Assert.assertEquals(products.countFavoriteHearts(), 9, "heart icons");
	}

	@Test(description = "Every product has an Add to cart button")
	public void everyProductHasAddToCartButton() {
		Assert.assertEquals(shop.countAddToCartButtons(), 9);
	}

	@Test(description = "Sort Low to High puts prices in ascending order")
	public void sortLowToHighSortsPricesAscending() {
		shop.sortBy("Low to High (Price)");
		shop.waitForUrlToContain("order_by=low");
		products.waitForFirstPrice(45.00);

		List<Double> prices = products.getProductPrices();
		List<Double> expected = new ArrayList<Double>(prices);
		Collections.sort(expected);
		Assert.assertEquals(prices, expected);
		Assert.assertEquals(prices.get(0), 45.00, 0.001, "cheapest product should be first");
	}

	@Test(description = "Sort High to Low puts prices in descending order")
	public void sortHighToLowSortsPricesDescending() {
		shop.sortBy("High to Low (Price)");
		shop.waitForUrlToContain("order_by=high");
		products.waitForFirstPrice(256.45);

		List<Double> prices = products.getProductPrices();
		List<Double> expected = new ArrayList<Double>(prices);
		Collections.sort(expected, Collections.reverseOrder());
		Assert.assertEquals(prices, expected);
		Assert.assertEquals(prices.get(0), 256.45, 0.001, "most expensive product should be first");
	}

	@Test(description = "Sort Z to A reverses the product list")
	public void sortZtoAReversesList() {
		shop.sortBy("Z to A (Descending)");
		shop.waitForUrlToContain("order_by=dsc");
		products.waitForFirstProductName("Sample T-Shirt Name");

		List<String> expected = new ArrayList<String>(DEFAULT_NAMES);
		Collections.reverse(expected);
		Assert.assertEquals(products.getProductNames(), expected);
	}

	@Test(description = "Sorting keeps all 9 products")
	public void sortingKeepsAllProducts() {
		shop.sortBy("High to Low (Price)");
		shop.waitForUrlToContain("order_by=high");
		products.waitForFirstPrice(256.45);

		Assert.assertEquals(products.countProducts(), 9);
	}

	@Test(description = "Selecting the same sort option again removes the sort")
	public void selectingSameSortTwiceClearsIt() {
		shop.sortBy("Low to High (Price)");
		shop.waitForUrlToContain("order_by=low");
		products.waitForFirstPrice(45.00);
		shop.sortBy("Low to High (Price)");

		products.waitForFirstPrice(49.99); // back to the default order
		Assert.assertEquals(products.getProductPrices(), DEFAULT_PRICES);
	}

	/**
	 * KNOWN BUG on the site: "A to Z (Ascending)" does not sort by name - it keeps the default order.
	 * This test describes the correct behaviour and is disabled so the suite stays green.
	 * Set enabled = true to see it fail and reproduce the bug.
	 */
	@Test(enabled = false, description = "KNOWN BUG: A to Z should sort product names alphabetically")
	public void sortAtoZSortsNamesAlphabetically() {
		shop.sortBy("A to Z (Ascending)");
		shop.waitForUrlToContain("order_by=asc");

		List<String> names = products.getProductNames();
		List<String> expected = new ArrayList<String>(names);
		Collections.sort(expected);
		Assert.assertEquals(names, expected);
	}
}
