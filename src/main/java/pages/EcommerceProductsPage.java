package pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * E-Commerce product list, product details page and favorites page.
 */
public class EcommerceProductsPage extends BasePage {

	// product list (also used on the favorites page)
	private final By productGrid = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]");
	private final By productCards = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]/div");
	private final By productNames = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]//a[contains(@class,'text-lg')]");
	private final By productPrices = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]//span[contains(@class,'text-lg font-bold')]");
	private final By productDescriptions = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]//a[contains(@class,'text-sm')]");
	private final By productImages = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]//img");
	private final By favoriteHearts = By.xpath("//span[@role='button' and contains(@class,'top-3')]/button");

	// product details page
	private final By detailsName = By.xpath("//div[contains(@class,'product-details-wrapper')]//h1");
	private final By detailsDescription = By.xpath("//div[contains(@class,'product-details-wrapper')]//h1/following-sibling::p");
	private final By detailsPrice = By.xpath("//div[contains(@class,'product-details-wrapper')]//div[contains(@class,'text-xl')]");
	private final By detailsQuantity = By.xpath("//div[contains(@class,'product-details-wrapper')]//input");
	private final By detailsMinus = By.xpath("//div[contains(@class,'product-details-wrapper')]//input/preceding-sibling::button");
	private final By detailsPlus = By.xpath("//div[contains(@class,'product-details-wrapper')]//input/following-sibling::button");
	private final By detailsAddToCart = By.xpath("//div[contains(@class,'add-cart')]/button");
	private final By detailsHeart = By.xpath("//span[@role='button' and contains(@class,'top-4')]/button");
	private final By backToProducts = By.xpath("//button[contains(normalize-space(),'Back to Products')]");
	private final By productNotFound = By.xpath("//*[normalize-space()='Product not found.']");

	// favorites page
	private final By noFavoritesMessage = By.xpath("//h2[contains(normalize-space(),'You have no favorite products')]");

	public EcommerceProductsPage(WebDriver driver) {
		super(driver);
	}

	// ---------- product list ----------

	public void waitForProducts() {
		waitForPageElement(productGrid);
		wait.until(ExpectedConditions.visibilityOfElementLocated(productNames));
	}

	public int countProducts() {
		waitForProducts();
		return driver.findElements(productCards).size();
	}

	public List<String> getProductNames() {
		waitForProducts();
		return texts(productNames);
	}

	public List<String> getProductDescriptions() {
		waitForProducts();
		return texts(productDescriptions);
	}

	public int countProductImages() {
		waitForProducts();
		return driver.findElements(productImages).size();
	}

	// prices as numbers, e.g. "$49.99" -> 49.99
	public List<Double> getProductPrices() {
		waitForProducts();
		List<Double> prices = new ArrayList<Double>();
		for (String text : texts(productPrices)) {
			prices.add(toNumber(text));
		}
		return prices;
	}

	// after sorting, the list reloads - wait until the first product is the expected one
	public void waitForFirstProductName(final String expectedName) {
		wait.until(d -> {
			try {
				List<String> names = texts(productNames);
				return !names.isEmpty() && names.get(0).equals(expectedName);
			} catch (StaleElementReferenceException e) {
				return false;
			}
		});
	}

	public void waitForFirstPrice(final double expectedPrice) {
		wait.until(d -> {
			try {
				List<String> prices = texts(productPrices);
				return !prices.isEmpty() && Math.abs(toNumber(prices.get(0)) - expectedPrice) < 0.001;
			} catch (StaleElementReferenceException e) {
				return false;
			}
		});
	}

	public void openProductByPosition(int position) {
		waitForProducts();
		safeClick(By.xpath("(//div[contains(concat(' ', normalize-space(@class), ' '), ' products ')]//a[contains(@class,'text-lg')])[" + position + "]"));
		waitForPageElement(detailsName);
	}

	public void openProductById(int id) {
		driver.get(SITE_URL + "ecommerce/product-details?id=" + id);
		waitForPageToFinishLoading();
	}

	// clicks the heart icon on a product card (1 = first product)
	public void toggleFavoriteOnCard(int position) {
		waitForProducts();
		safeClick(By.xpath("(//span[@role='button' and contains(@class,'top-3')]/button)[" + position + "]"));
	}

	public int countFavoriteHearts() {
		waitForProducts();
		return driver.findElements(favoriteHearts).size();
	}

	// ---------- product details ----------

	public String getDetailsName() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(detailsName)).getText().trim();
	}

	public String getDetailsDescription() {
		return driver.findElement(detailsDescription).getText().trim();
	}

	public String getDetailsPrice() {
		return driver.findElement(detailsPrice).getText().trim();
	}

	public int getDetailsQuantity() {
		return Integer.parseInt(driver.findElement(detailsQuantity).getAttribute("value").trim());
	}

	public boolean isDetailsQuantityReadOnly() {
		return driver.findElement(detailsQuantity).getAttribute("readonly") != null;
	}

	public void increaseDetailsQuantity() {
		safeClick(detailsPlus);
	}

	public void decreaseDetailsQuantity() {
		safeClick(detailsMinus);
	}

	public void addToCartFromDetails() {
		safeClick(detailsAddToCart);
	}

	public void toggleFavoriteOnDetails() {
		safeClick(detailsHeart);
	}

	public void goBackToProducts() {
		safeClick(backToProducts);
		waitForProducts();
	}

	public boolean isProductNotFoundShown() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(productNotFound));
		return true;
	}

	// ---------- favorites ----------

	public void openFavoritesPage() {
		driver.get(SITE_URL + "ecommerce/favorites");
		waitForPageToFinishLoading();
	}

	public boolean isNoFavoritesMessageShown() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(noFavoritesMessage));
		return true;
	}

	// ---------- helpers ----------

	private List<String> texts(By locator) {
		List<String> result = new ArrayList<String>();
		for (WebElement element : driver.findElements(locator)) {
			result.add(element.getText().trim());
		}
		return result;
	}

	public static double toNumber(String priceText) {
		return Double.parseDouble(priceText.replaceAll("[^0-9.]", ""));
	}
}
