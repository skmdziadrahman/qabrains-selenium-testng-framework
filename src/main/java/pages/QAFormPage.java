package pages;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * One page class for all QA Brains practice forms:
 * Login (""), Registration ("registration"), Forgot Password ("forgot-password")
 * and Form Submission ("form-submission"). They all use the same form layout and field ids.
 */
public class QAFormPage extends BasePage {

	private final By formFields = By.cssSelector("div.form-fields");
	private final By submitButton = By.xpath("//form[.//div[contains(@class,'form-fields')]]//button[@type='submit']");
	private final By toastMessage = By.xpath("//span[@class='title text-black text-md']");
	private final By successHeading = By.xpath("//div[contains(@class,'success-msg')]//h2");
	private final By successText = By.xpath("//div[contains(@class,'success-msg')]//p");

	public QAFormPage(WebDriver driver) {
		super(driver);
	}

	// opens a practice page, e.g. open("registration"); open("") is the login page
	public void open(String path) {
		driver.get(SITE_URL + path);
		waitForPageToFinishLoading();
		waitForPageElement(formFields);
	}

	public void type(String fieldId, String text) {
		WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(fieldId)));
		field.clear();
		field.sendKeys(text);
	}

	public void selectOption(String fieldId, String visibleText) {
		new Select(driver.findElement(By.id(fieldId))).selectByVisibleText(visibleText);
	}

	public List<String> getDropdownOptions(String fieldId) {
		List<String> texts = new ArrayList<String>();
		for (WebElement option : new Select(driver.findElement(By.id(fieldId))).getOptions()) {
			texts.add(option.getText().trim());
		}
		return texts;
	}

	// radio buttons and checkboxes use the option name as id, e.g. "Red", "Pizza"
	public void clickOption(String optionId) {
		safeClick(By.id(optionId));
	}

	public boolean isOptionSelected(String optionId) {
		return driver.findElement(By.id(optionId)).isSelected();
	}

	public int countInputs(String name) {
		return driver.findElements(By.name(name)).size();
	}

	// accepts a path relative to the project folder (e.g. src/test/resources/sample-upload.txt)
	public void uploadFile(String filePath) {
		driver.findElement(By.id("file")).sendKeys(new File(filePath).getAbsolutePath());
	}

	public void submit() {
		safeClick(submitButton);
	}

	public String getSubmitButtonText() {
		return driver.findElement(submitButton).getText().trim();
	}

	public String getInputType(String fieldId) {
		return driver.findElement(By.id(fieldId)).getAttribute("type");
	}

	public String getPlaceholder(String fieldId) {
		return driver.findElement(By.id(fieldId)).getAttribute("placeholder");
	}

	public String getFieldValue(String fieldId) {
		return driver.findElement(By.id(fieldId)).getAttribute("value");
	}

	// clicks the eye icon inside a password field
	public void togglePasswordVisibility(String fieldId) {
		safeClick(By.xpath("//input[@id='" + fieldId + "']/following-sibling::button"));
	}

	// green/red pop-up message at the top of the form
	public String getToastMessage() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(toastMessage)).getText().trim();
	}

	// heading of the success box, returned in lower case (the site shows it in capitals)
	public String getSuccessHeading() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(successHeading)).getText().trim().toLowerCase();
	}

	public String getSuccessText() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(successText)).getText().trim();
	}

	public boolean isFormShownNow() {
		return isPresentNow(formFields);
	}

	public String getPageText() {
		return driver.findElement(By.tagName("body")).getText();
	}
}
