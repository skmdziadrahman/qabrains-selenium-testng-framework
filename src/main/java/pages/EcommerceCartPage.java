package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * E-Commerce cart page: https://practice.qabrains.com/ecommerce/cart
 */
public class EcommerceCartPage extends BasePage {

	private final By heading = By.xpath("//h3[normalize-space()='Your Cart']");
	private final By rows = By.xpath("//div[contains(@class,'cart-list')]//div[contains(@class,'border-gray-200') and contains(@class,'p-4')]");
	private final By emptyMessage = By.xpath("//h1[normalize-space()='Your cart is empty.']");
	private final By continueShopping = By.xpath("//button[.//span[normalize-space()='Continue Shopping']]");
	private final By checkoutButton = By.xpath("//button[.//span[normalize-space()='Checkout']]");
	private final By dialog = By.xpath("//div[@role='dialog']");
	private final By dialogTitle = By.xpath("//div[@role='dialog']//h2");
	private final By dialogRemove = By.xpath("//div[@role='dialog']//button[normalize-space()='Remove']");
	private final By dialogClose = By.xpath("(//div[@role='dialog']//button[normalize-space()='Close'])[1]");

	public EcommerceCartPage(WebDriver driver) {
		super(driver);
	}

	// one row of the cart (1 = first)
	private String row(int position) {
		return "(//div[contains(@class,'cart-list')]//div[contains(@class,'border-gray-200') and contains(@class,'p-4')])[" + position + "]";
	}

	public void open() {
		driver.get(SITE_URL + "ecommerce/cart");
		waitForPageToFinishLoading();
		waitForPageElement(heading);
	}

	public int countRows() {
		return countNow(rows);
	}

	public boolean isEmptyMessageShown() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(emptyMessage));
		return true;
	}

	public String getName(int position) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(row(position) + "//h3"))).getText().trim();
	}

	public int getQuantity(int position) {
		return Integer.parseInt(driver.findElement(By.xpath(row(position) + "//span[contains(@class,'border rounded')]")).getText().trim());
	}

	public String getPrice(int position) {
		return driver.findElement(By.xpath(row(position) + "//p[normalize-space()='Price']/following-sibling::p")).getText().trim();
	}

	public String getTotal(int position) {
		return driver.findElement(By.xpath(row(position) + "//p[normalize-space()='Total']/following-sibling::p")).getText().trim();
	}

	public void increaseQuantity(int position) {
		safeClick(By.xpath(row(position) + "//button[normalize-space()='+']"));
	}

	// at quantity 1 this opens the "Are you absolutely sure?" dialog instead
	public void decreaseQuantity(int position) {
		safeClick(By.xpath(row(position) + "//button[normalize-space()='-']"));
	}

	public void clickRemove(int position) {
		safeClick(By.xpath(row(position) + "//button[normalize-space()='Remove']"));
	}

	public String getDialogTitle() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(dialogTitle)).getText().trim();
	}

	public void confirmRemove() {
		safeClick(dialogRemove);
		wait.until(d -> countNow(dialog) == 0);
	}

	public void closeDialog() {
		safeClick(dialogClose);
		wait.until(d -> countNow(dialog) == 0);
	}

	public void continueShopping() {
		safeClick(continueShopping);
	}

	public void checkout() {
		safeClick(checkoutButton);
		waitForUrlToContain("/ecommerce/checkout-info");
	}
}
