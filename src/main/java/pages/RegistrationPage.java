package pages;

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

public class RegistrationPage {

	private WebDriver driver;
	private WebDriverWait wait;

	// constructor
	public RegistrationPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//span[normalize-space()='Registration']")
	private WebElement registrationElement;

	@FindBy(xpath = "//input[@id='name']")
	private WebElement nameFieldElement;

	@FindBy(xpath = "//select[@id='country']")
	private WebElement countryFieldElement;

	@FindBy(xpath = "//select[@id='account']")
	private WebElement accountTypeFieldElement;

	@FindBy(xpath = "//input[@id='email']")
	private WebElement emailElement;

	@FindBy(xpath = "//input[@id='password']")
	private WebElement passwordElement;

	@FindBy(xpath = "//input[@id='confirm_password']")
	private WebElement confirmpasswordElement;

	@FindBy(xpath = "//button[@type='submit']")
	private WebElement submitbuttonElement;

	@FindBy(xpath = "//span[@class='title text-black text-md']")
	private WebElement successMessageElement;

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

	public void registrationPageAllProcess(String nameField, String Country, String AccountType,
			String email2, String password1, String confirmpassword1) throws InterruptedException {

		safeClick(registrationElement);

		// wait for the form to appear after opening Registration
		wait.until(ExpectedConditions.visibilityOf(nameFieldElement));
		nameFieldElement.sendKeys(nameField);

		Select country = new Select(countryFieldElement);
		country.selectByVisibleText(Country);

		Select accountType = new Select(accountTypeFieldElement);
		accountType.selectByVisibleText(AccountType);

		emailElement.sendKeys(email2);
		passwordElement.sendKeys(password1);
		confirmpasswordElement.sendKeys(confirmpassword1);

		safeClick(submitbuttonElement);

		// wait for the pop-up message, then check it
		wait.until(ExpectedConditions.visibilityOf(successMessageElement));
		String actualMessage = successMessageElement.getText().trim();

		Assert.assertEquals(actualMessage, "Registration Successful", "Registration Successful message not match");
		System.out.println("Registration verified successfully");

		Thread.sleep(3000);
	}
}
