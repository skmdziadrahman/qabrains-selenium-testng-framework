package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * E-Commerce checkout: Your Information -> Overview -> Complete.
 */
public class EcommerceCheckoutPage extends BasePage {

	// step 1: your information
	private final By infoHeading = By.xpath("//h3[normalize-space()='Checkout: Your Information']");
	private final By emailField = By.xpath("//label[normalize-space()='Email']/following-sibling::input");
	private final By firstNameField = By.xpath("//input[@placeholder='Ex. John']");
	private final By lastNameField = By.xpath("//input[@placeholder='Ex. Doe']");
	private final By zipField = By.xpath("//label[normalize-space()='Zip Code']/following-sibling::input");
	private final By cancelButton = By.xpath("//button[.//span[normalize-space()='Cancel']]");
	private final By continueButton = By.xpath("//button[.//span[normalize-space()='Continue']]");

	// step 2: overview
	private final By overviewHeading = By.xpath("//h3[normalize-space()='Checkout: Overview']");
	private final By overviewItems = By.xpath("//div[contains(@class,'cart-list')]//h3");
	private final By itemTotal = By.xpath("//p[starts-with(normalize-space(),'Item Total')]");
	private final By tax = By.xpath("//p[starts-with(normalize-space(),'Tax')]");
	private final By grandTotal = By.xpath("//p[starts-with(normalize-space(),'Total :')]");
	private final By finishButton = By.xpath("//button[.//span[normalize-space()='Finish']]");

	// step 3: complete
	private final By completeHeading = By.xpath("//h3[normalize-space()='Checkout: Complete!']");
	private final By thankYou = By.xpath("//h3[contains(@class,'uppercase')]");
	private final By completeMessage = By.xpath("//h3[contains(@class,'uppercase')]/following-sibling::p");
	private final By continueShopping = By.xpath("//button[.//span[normalize-space()='Continue Shopping']]");

	public EcommerceCheckoutPage(WebDriver driver) {
		super(driver);
	}

	// ---------- step 1 ----------

	public boolean isInformationStepShown() {
		waitForPageElement(infoHeading);
		return true;
	}

	public String getEmail() {
		return driver.findElement(emailField).getAttribute("value");
	}

	public boolean isEmailEditable() {
		return driver.findElement(emailField).isEnabled();
	}

	public String getFirstNamePlaceholder() {
		return driver.findElement(firstNameField).getAttribute("placeholder");
	}

	public String getLastNamePlaceholder() {
		return driver.findElement(lastNameField).getAttribute("placeholder");
	}

	public String getZipCode() {
		return driver.findElement(zipField).getAttribute("value");
	}

	public void fillInformation(String firstName, String lastName, String zip) {
		type(firstNameField, firstName);
		type(lastNameField, lastName);
		type(zipField, zip);
	}

	public void cancel() {
		safeClick(cancelButton);
	}

	public void continueToOverview() {
		safeClick(continueButton);
		waitForUrlToContain("/ecommerce/checkout-overview");
		waitForPageElement(overviewHeading);
	}

	// ---------- step 2 ----------

	public int countOverviewItems() {
		return driver.findElements(overviewItems).size();
	}

	public String getItemTotal() {
		return driver.findElement(itemTotal).getText().trim();
	}

	public String getTax() {
		return driver.findElement(tax).getText().trim();
	}

	public String getGrandTotal() {
		return driver.findElement(grandTotal).getText().trim();
	}

	public boolean isTextShown(String text) {
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[normalize-space()='" + text + "']")));
		return true;
	}

	// the site waits about 2 seconds before showing the complete page
	public void finish() {
		safeClick(finishButton);
		waitForUrlToContain("/ecommerce/checkout-complete");
		waitForPageElement(completeHeading);
	}

	// ---------- step 3 ----------

	public String getThankYouText() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(thankYou)).getText().trim();
	}

	public String getCompleteMessage() {
		return driver.findElement(completeMessage).getText().trim();
	}

	public void continueShopping() {
		safeClick(continueShopping);
		waitForUrlToContain("/ecommerce");
	}

	private void type(By locator, String text) {
		WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		field.clear();
		field.sendKeys(text);
	}
}
