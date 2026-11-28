package tests;

import java.util.Arrays;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.QAFormPage;

/**
 * Field checks, dropdown checks and success checks for the Registration page.
 */
public class RegistrationValidationTest extends BaseTest {

	private QAFormPage registrationPage;

	@BeforeMethod
	public void openRegistrationPage() {
		registrationPage = new QAFormPage(driver);
		registrationPage.open("registration");
	}

	// fills every field with valid data from TestData
	private void fillValidForm() {
		registrationPage.type("name", dataProperties.getProperty("nameField"));
		registrationPage.selectOption("country", dataProperties.getProperty("Country"));
		registrationPage.selectOption("account", dataProperties.getProperty("AccountType"));
		registrationPage.type("email", dataProperties.getProperty("email2"));
		registrationPage.type("password", dataProperties.getProperty("password1"));
		registrationPage.type("confirm_password", dataProperties.getProperty("confirmpassword1"));
	}

	@Test(description = "Empty form shows an error under every field")
	public void emptyFormShowsAllRequiredErrors() {
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("name"), "Name is a required field");
		Assert.assertEquals(registrationPage.getFieldError("country"), "Country is a required field");
		Assert.assertEquals(registrationPage.getFieldError("account"), "Account is a required field");
		Assert.assertEquals(registrationPage.getFieldError("email"), "Email is a required field");
		Assert.assertTrue(registrationPage.getFieldError("password").startsWith("Password"));
		Assert.assertEquals(registrationPage.getFieldError("confirm_password"), "Confirm Password is required");
	}

	@Test(description = "Name with 1 character is too short")
	public void oneCharacterNameIsRejected() {
		fillValidForm();
		registrationPage.type("name", "A");
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("name"), "Name must be at least 2 characters");
	}

	@Test(description = "Name with exactly 2 characters is accepted")
	public void twoCharacterNameIsAccepted() {
		fillValidForm();
		registrationPage.type("name", "Al");
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getToastMessage(), "Registration Successful");
	}

	@Test(description = "Country not selected shows error")
	public void missingCountryShowsError() {
		fillValidForm();
		registrationPage.selectOption("country", "Select Country");
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("country"), "Country is a required field");
	}

	@Test(description = "Account type not selected shows error")
	public void missingAccountTypeShowsError() {
		fillValidForm();
		registrationPage.selectOption("account", "Select Account Type");
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("account"), "Account is a required field");
	}

	@Test(description = "Email without @ is blocked by the browser")
	public void invalidEmailFormatIsBlocked() {
		fillValidForm();
		registrationPage.type("email", "test.user.example.com");
		registrationPage.submit();

		Assert.assertFalse(registrationPage.isValidForBrowser("email"));
		Assert.assertFalse(registrationPage.getCurrentUrl().contains("registered=true"));
	}

	@Test(description = "Password shorter than 6 characters is rejected")
	public void shortPasswordIsRejected() {
		fillValidForm();
		registrationPage.type("password", "Ab1");
		registrationPage.type("confirm_password", "Ab1");
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("password"), "Password must be at least 6 characters");
	}

	@Test(description = "Password longer than 25 characters is rejected")
	public void longPasswordIsRejected() {
		String longPassword = "Password@1234567890123456X"; // 26 characters
		fillValidForm();
		registrationPage.type("password", longPassword);
		registrationPage.type("confirm_password", longPassword);
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("password"), "Password must be at most 25 characters");
	}

	@Test(description = "Different password and confirm password")
	public void passwordsDoNotMatch() {
		fillValidForm();
		registrationPage.type("confirm_password", "Different@123");
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getFieldError("confirm_password"), "Passwords must match");
	}

	@Test(description = "Confirm password left empty")
	public void emptyConfirmPasswordShowsError() {
		fillValidForm();
		registrationPage.type("confirm_password", "");
		registrationPage.submit();

		Assert.assertFalse(registrationPage.getFieldError("confirm_password").isEmpty(),
				"Confirm password should show an error");
	}

	@Test(description = "Account Type dropdown has the right options")
	public void accountTypeOptionsAreCorrect() {
		List<String> expected = Arrays.asList("Select Account Type", "Engineer", "Private Job", "Student", "Government Job");
		Assert.assertEquals(registrationPage.getDropdownOptions("account"), expected);
	}

	@Test(description = "Country dropdown contains Bangladesh and many countries")
	public void countryDropdownHasCountries() {
		List<String> countries = registrationPage.getDropdownOptions("country");
		Assert.assertTrue(countries.contains("Bangladesh"));
		Assert.assertTrue(countries.size() > 200, "Expected 200+ countries but found " + countries.size());
	}

	@Test(description = "Both password fields are hidden by default")
	public void passwordFieldsAreMasked() {
		Assert.assertEquals(registrationPage.getInputType("password"), "password");
		Assert.assertEquals(registrationPage.getInputType("confirm_password"), "password");
	}

	@Test(description = "Each account type can be selected")
	public void everyAccountTypeCanBeSelected() {
		for (String type : Arrays.asList("Engineer", "Private Job", "Student", "Government Job")) {
			registrationPage.selectOption("account", type);
			Assert.assertEquals(registrationPage.getFieldValue("account"), type);
		}
	}

	@Test(description = "Valid registration shows success box")
	public void successfulRegistration() {
		fillValidForm();
		registrationPage.submit();

		Assert.assertEquals(registrationPage.getToastMessage(), "Registration Successful");
		Assert.assertEquals(registrationPage.getSuccessHeading(), "registration successful");
		registrationPage.waitForUrlToContain("registered=true");
		Assert.assertFalse(registrationPage.isFormShownNow());
	}
}
