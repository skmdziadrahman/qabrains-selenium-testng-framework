package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.QAFormPage;

/**
 * Field checks and UI checks for the Login page (https://practice.qabrains.com/).
 */
public class LoginValidationTest extends BaseTest {

	private QAFormPage loginPage;

	@BeforeMethod
	public void openLoginPage() {
		loginPage = new QAFormPage(driver);
		loginPage.open("");
	}

	@Test(description = "Clicking Login with empty fields shows required errors")
	public void emptyFieldsShowRequiredErrors() {
		loginPage.submit();

		Assert.assertEquals(loginPage.getFieldError("email"), "Email is a required field");
		Assert.assertTrue(loginPage.getFieldError("password").startsWith("Password"),
				"Password error should be shown");
	}

	@Test(description = "Only email filled - password error shown")
	public void emptyPasswordShowsError() {
		loginPage.type("email", dataProperties.getProperty("email"));
		loginPage.submit();

		Assert.assertTrue(loginPage.getFieldError("password").startsWith("Password"));
		Assert.assertFalse(loginPage.isFieldErrorShownNow("email"), "Email should not have an error");
	}

	@Test(description = "Only password filled - email error shown")
	public void emptyEmailShowsError() {
		loginPage.type("password", dataProperties.getProperty("password"));
		loginPage.submit();

		Assert.assertEquals(loginPage.getFieldError("email"), "Email is a required field");
	}

	@Test(description = "Email without @ is blocked by the browser")
	public void emailWithoutAtSignIsBlocked() {
		loginPage.type("email", "qa_testers.qabrains.com");
		loginPage.type("password", dataProperties.getProperty("password"));
		loginPage.submit();

		Assert.assertFalse(loginPage.isValidForBrowser("email"), "Browser should reject an email without @");
		Assert.assertFalse(loginPage.getCurrentUrl().contains("logged=true"));
	}

	@Test(description = "Password shorter than 6 characters is rejected")
	public void shortPasswordShowsMinLengthError() {
		loginPage.type("email", dataProperties.getProperty("email"));
		loginPage.type("password", "abc");
		loginPage.submit();

		Assert.assertEquals(loginPage.getFieldError("password"), "Password must be at least 6 characters");
	}

	@Test(description = "Password longer than 25 characters is rejected")
	public void longPasswordShowsMaxLengthError() {
		loginPage.type("email", dataProperties.getProperty("email"));
		loginPage.type("password", "abcdefghijklmnopqrstuvwxyz"); // 26 characters
		loginPage.submit();

		Assert.assertEquals(loginPage.getFieldError("password"), "Password must be at most 25 characters");
	}

	@Test(description = "Email is case sensitive - capital letters are not accepted")
	public void uppercaseEmailIsRejected() {
		loginPage.type("email", dataProperties.getProperty("email").toUpperCase());
		loginPage.type("password", dataProperties.getProperty("password"));
		loginPage.submit();

		Assert.assertEquals(loginPage.getToastMessage(), "Your email is invalid!");
	}

	@Test(description = "Password is case sensitive")
	public void lowercasePasswordIsRejected() {
		loginPage.type("email", dataProperties.getProperty("email"));
		loginPage.type("password", dataProperties.getProperty("password").toLowerCase());
		loginPage.submit();

		Assert.assertEquals(loginPage.getToastMessage(), "Your password is invalid!");
	}

	@Test(description = "Password is hidden by default")
	public void passwordIsMaskedByDefault() {
		Assert.assertEquals(loginPage.getInputType("password"), "password");
	}

	@Test(description = "Eye icon shows and hides the password")
	public void eyeIconTogglesPasswordVisibility() {
		loginPage.type("password", "Password123");

		loginPage.togglePasswordVisibility("password");
		Assert.assertEquals(loginPage.getInputType("password"), "text", "Password should be visible");

		loginPage.togglePasswordVisibility("password");
		Assert.assertEquals(loginPage.getInputType("password"), "password", "Password should be hidden again");
	}

	@Test(description = "Placeholders and button text are correct")
	public void loginFormLabelsAreCorrect() {
		Assert.assertEquals(loginPage.getPlaceholder("email"), "eg. user@user.com");
		Assert.assertEquals(loginPage.getPlaceholder("password"), "*******");
		Assert.assertEquals(loginPage.getSubmitButtonText().toLowerCase(), "login");
	}

	@Test(description = "Demo login details are shown on the page")
	public void demoCredentialsAreDisplayed() {
		String pageText = loginPage.getPageText();
		Assert.assertTrue(pageText.contains(dataProperties.getProperty("email")));
		Assert.assertTrue(pageText.contains(dataProperties.getProperty("password")));
	}

	@Test(description = "Successful login shows the success box and hides the form")
	public void successfulLoginShowsSuccessBox() {
		loginPage.type("email", dataProperties.getProperty("email"));
		loginPage.type("password", dataProperties.getProperty("password"));
		loginPage.submit();

		Assert.assertEquals(loginPage.getToastMessage(), "Login Successful");
		Assert.assertTrue(loginPage.getSuccessText().contains("You have successfully logged in"));
		loginPage.waitForUrlToContain("logged=true");
		Assert.assertFalse(loginPage.isFormShownNow(), "Login form should be gone after login");
	}
}
