package pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

public class LoginPage {

	private WebDriver driver;
	private WebDriverWait wait;

	// constructor
	public LoginPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		PageFactory.initElements(driver, this);
	}

	@FindBy(xpath = "//input[@id='email']")
	private WebElement loginemailElement;

	@FindBy(xpath = "//input[@id='password']")
	private WebElement loginpasswordElement;

	@FindBy(xpath = "//button[@type='submit']")
	private WebElement loginbuttonElement;

	@FindBy(xpath = "//span[@class='title text-black text-md']")
	private WebElement successMessageElement;

	public void loginPageAllProcess(String email, String password) throws InterruptedException {

		loginemailElement.sendKeys(email);
		loginpasswordElement.sendKeys(password);
		loginbuttonElement.click();

		// wait for the pop-up message, then check it
		wait.until(ExpectedConditions.visibilityOf(successMessageElement));
		String actualMessage = successMessageElement.getText().trim();

		Assert.assertEquals(actualMessage, "Login Successful", "Login Successful message not match");
		System.out.println("Login verified successfully");

		Thread.sleep(3000);
	}

	// types email and password and clicks Login (no check) - used by negative tests
	public void enterCredentialsAndLogin(String email, String password) {
		loginemailElement.clear();
		loginemailElement.sendKeys(email);
		loginpasswordElement.clear();
		loginpasswordElement.sendKeys(password);
		loginbuttonElement.click();
	}

	// returns the text of the pop-up message (success or error)
	public String getToastMessage() {
		wait.until(ExpectedConditions.visibilityOf(successMessageElement));
		return successMessageElement.getText().trim();
	}

	// true while the Login button is still on the page (user not logged in)
	public boolean isLoginButtonDisplayed() {
		return loginbuttonElement.isDisplayed();
	}
}
