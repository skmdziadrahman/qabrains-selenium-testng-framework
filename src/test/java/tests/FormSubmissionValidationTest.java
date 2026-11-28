package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.QAFormPage;

/**
 * Field checks, radio/checkbox checks and success checks for the Form Submission page.
 */
public class FormSubmissionValidationTest extends BaseTest {

	private QAFormPage formPage;

	@BeforeMethod
	public void openFormPage() {
		formPage = new QAFormPage(driver);
		formPage.open("form-submission");
	}

	// fills every required field with valid data from TestData (date is left empty)
	private void fillRequiredFields() {
		formPage.type("name", dataProperties.getProperty("formName"));
		formPage.type("email", dataProperties.getProperty("formEmail"));
		formPage.type("contact", dataProperties.getProperty("formContact"));
		formPage.uploadFile(dataProperties.getProperty("formUploadFile"));
		formPage.clickOption("Green");
		formPage.clickOption("Pizza");
		formPage.selectOption("country", dataProperties.getProperty("formCountry"));
	}

	@Test(description = "Empty form shows errors under all required fields")
	public void emptyFormShowsRequiredErrors() {
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("name"), "Name is a required field");
		Assert.assertEquals(formPage.getFieldError("email"), "Email is a required field");
		Assert.assertFalse(formPage.getFieldError("contact").isEmpty(), "Contact error missing");
		Assert.assertEquals(formPage.getFieldError("file"), "Upload File is a required field");
		Assert.assertFalse(formPage.getFieldError("Red").isEmpty(), "Colour error missing");
		Assert.assertFalse(formPage.getFieldError("Pasta").isEmpty(), "Food error missing");
		Assert.assertEquals(formPage.getFieldError("country"), "Country is a required field");
	}

	@Test(description = "Date is optional - no error for empty date")
	public void dateFieldIsOptional() {
		formPage.submit();
		formPage.getFieldError("name"); // wait until errors appear

		Assert.assertFalse(formPage.isFieldErrorShownNow("date"), "Date should not be required");
	}

	@Test(description = "Name with 1 character is too short")
	public void oneCharacterNameIsRejected() {
		fillRequiredFields();
		formPage.type("name", "Z");
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("name"), "Name must be at least 2 characters");
	}

	@Test(description = "Contact number with letters is rejected")
	public void contactWithLettersIsRejected() {
		fillRequiredFields();
		formPage.type("contact", "8801ABCDEFGH");
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("contact"), "Only numbers are allowed");
	}

	@Test(description = "Contact number with + or spaces is rejected")
	public void contactWithSymbolsIsRejected() {
		fillRequiredFields();
		formPage.type("contact", "+880 1712 345");
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("contact"), "Only numbers are allowed");
	}

	@Test(description = "Contact number shorter than 11 digits is rejected")
	public void shortContactIsRejected() {
		fillRequiredFields();
		formPage.type("contact", "0171234567"); // 10 digits
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("contact"), "Contact must be at least 11 characters");
	}

	@Test(description = "Contact number longer than 14 digits is rejected")
	public void longContactIsRejected() {
		fillRequiredFields();
		formPage.type("contact", "880171234567890"); // 15 digits
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("contact"), "Contact must be at most 14 characters");
	}

	@Test(description = "Contact number with exactly 11 digits is accepted")
	public void elevenDigitContactIsAccepted() {
		fillRequiredFields();
		formPage.type("contact", "01712345678");
		formPage.submit();

		Assert.assertEquals(formPage.getToastMessage(), "Form submit successfully.");
	}

	@Test(description = "Email without @ is blocked by the browser")
	public void invalidEmailFormatIsBlocked() {
		fillRequiredFields();
		formPage.type("email", "test.user.example.com");
		formPage.submit();

		Assert.assertFalse(formPage.isValidForBrowser("email"));
		Assert.assertFalse(formPage.getCurrentUrl().contains("submitted=true"));
	}

	@Test(description = "Missing file upload shows error")
	public void missingFileShowsError() {
		formPage.type("name", dataProperties.getProperty("formName"));
		formPage.type("email", dataProperties.getProperty("formEmail"));
		formPage.type("contact", dataProperties.getProperty("formContact"));
		formPage.clickOption("Green");
		formPage.clickOption("Pizza");
		formPage.selectOption("country", dataProperties.getProperty("formCountry"));
		formPage.submit();

		Assert.assertEquals(formPage.getFieldError("file"), "Upload File is a required field");
	}

	@Test(description = "No food selected shows error")
	public void noFoodSelectedShowsError() {
		fillRequiredFields();
		formPage.clickOption("Pizza"); // untick it again
		formPage.submit();

		Assert.assertFalse(formPage.getFieldError("Pasta").isEmpty(), "Food error missing");
	}

	@Test(description = "Only one colour can be selected at a time")
	public void onlyOneColourCanBeSelected() {
		formPage.clickOption("Red");
		formPage.clickOption("Blue");

		Assert.assertTrue(formPage.isOptionSelected("Blue"));
		Assert.assertFalse(formPage.isOptionSelected("Red"), "Red should be unselected after picking Blue");
	}

	@Test(description = "Several foods can be selected together")
	public void multipleFoodsCanBeSelected() {
		String[] foods = { "Pasta", "Pizza", "Burger", "Sandwich" };
		for (String food : foods) {
			formPage.clickOption(food);
		}
		for (String food : foods) {
			Assert.assertTrue(formPage.isOptionSelected(food), food + " should be selected");
		}
	}

	@Test(description = "Clicking a ticked checkbox unticks it")
	public void checkboxCanBeUnticked() {
		formPage.clickOption("Burger");
		Assert.assertTrue(formPage.isOptionSelected("Burger"));

		formPage.clickOption("Burger");
		Assert.assertFalse(formPage.isOptionSelected("Burger"));
	}

	@Test(description = "There are 4 colours and 4 foods")
	public void optionCountsAreCorrect() {
		Assert.assertEquals(formPage.countInputs("color"), 4);
		Assert.assertEquals(formPage.countInputs("food"), 4);
	}

	@Test(description = "Form submits successfully without a date")
	public void submitWithoutDateSucceeds() {
		fillRequiredFields();
		formPage.submit();

		Assert.assertEquals(formPage.getToastMessage(), "Form submit successfully.");
		Assert.assertEquals(formPage.getSuccessHeading(), "successfully submitted");
		formPage.waitForUrlToContain("submitted=true");
	}

	@Test(description = "Form submits successfully with all fields including date")
	public void submitWithAllFieldsSucceeds() {
		fillRequiredFields();
		formPage.type("date", dataProperties.getProperty("formDate"));
		formPage.clickOption("Burger");
		formPage.submit();

		Assert.assertEquals(formPage.getToastMessage(), "Form submit successfully.");
		Assert.assertTrue(formPage.getSuccessText().contains("You have successfully submitted user registration form"));
	}
}
