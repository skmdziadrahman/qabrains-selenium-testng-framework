package pages;

import java.io.File;
import java.time.Duration;

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

public class FormSubmissionPage {

	private WebDriver driver;
	private WebDriverWait wait;

	// constructor
	public FormSubmissionPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//span[normalize-space()='Form Submission']")
	private WebElement FormSubmissionFieldElement;

	@FindBy(xpath = "//input[@id='name']")
	private WebElement nameFieldElement;

	@FindBy(xpath = "//input[@id='email']")
	private WebElement emailFieldElement;

	@FindBy(xpath = "//input[@id='contact']")
	private WebElement contactFieldElement;

	@FindBy(xpath = "//input[@id='date']")
	private WebElement dateFieldElement;

	@FindBy(xpath = "//input[@id='file']")
	private WebElement fileUploadElement;

	// radio button - colour (options: Red, Green, Blue, Yellow)
	@FindBy(xpath = "//input[@id='Green']")
	private WebElement colorGreenElement;

	// checkboxes - food (options: Pasta, Pizza, Burger, Sandwich)
	@FindBy(xpath = "//input[@id='Pizza']")
	private WebElement foodPizzaElement;

	@FindBy(xpath = "//input[@id='Burger']")
	private WebElement foodBurgerElement;

	@FindBy(xpath = "//select[@id='country']")
	private WebElement countryFieldElement;

	@FindBy(xpath = "//button[@type='submit']")
	private WebElement submitButtonElement;

	// green pop-up message (disappears after a few seconds)
	@FindBy(xpath = "//span[contains(@class,'title') and normalize-space()='Form submit successfully.']")
	private WebElement toastMessageElement;

	// "SUCCESSFULLY SUBMITTED" heading
	@FindBy(xpath = "//div[contains(@class,'success-msg')]//h2")
	private WebElement successHeadingElement;

	// "Congratulations..." line
	@FindBy(xpath = "//div[contains(@class,'success-msg')]//p")
	private WebElement successTextElement;

	// scrolls to the element, waits until clickable, falls back to JS click
	private void safeClick(WebElement element) {
		((JavascriptExecutor) driver).executeScript(
				"arguments[0].scrollIntoView({block: 'center'});", element);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(element)).click();
		} catch (ElementClickInterceptedException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
		}
	}

	public void formSubmissionPageAllProcess(String name, String email, String contact, String date,
			String uploadFile, String countryName) throws InterruptedException {

		safeClick(FormSubmissionFieldElement);

		// wait for the form to load
		wait.until(ExpectedConditions.visibilityOf(nameFieldElement));

		// text fields
		nameFieldElement.sendKeys(name);
		emailFieldElement.sendKeys(email);
		contactFieldElement.sendKeys(contact);

		// date field (Chrome on Windows uses mm/dd/yyyy - type digits only)
		dateFieldElement.sendKeys(date);

		// file upload - path relative to the project folder
		fileUploadElement.sendKeys(new File(uploadFile).getAbsolutePath());

		// radio button
		safeClick(colorGreenElement);

		// checkboxes (only click if not already ticked)
		if (!foodPizzaElement.isSelected()) safeClick(foodPizzaElement);
		if (!foodBurgerElement.isSelected()) safeClick(foodBurgerElement);

		// dropdown
		Select country = new Select(countryFieldElement);
		country.selectByVisibleText(countryName);

		// submit
		safeClick(submitButtonElement);
	}

	public void verifyFormSubmitted() {
		// pop-up message
		wait.until(ExpectedConditions.visibilityOf(toastMessageElement));
		Assert.assertEquals(toastMessageElement.getText().trim(), "Form submit successfully.");

		// heading
		wait.until(ExpectedConditions.visibilityOf(successHeadingElement));
		Assert.assertEquals(successHeadingElement.getText().trim().toLowerCase(),
				"successfully submitted");

		// congratulations text
		Assert.assertTrue(successTextElement.getText()
				.contains("Congratulations. You have successfully submitted user registration form"));

		System.out.println("Form submitted and verified successfully");
	}
}
