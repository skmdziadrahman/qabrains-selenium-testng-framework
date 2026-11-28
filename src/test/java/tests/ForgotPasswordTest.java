package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.QAFormPage;

/**
 * Tests for the Forgot Password page (https://practice.qabrains.com/forgot-password).
 */
public class ForgotPasswordTest extends BaseTest {

	private QAFormPage forgotPage;

	@BeforeMethod
	public void openForgotPasswordPage() {
		forgotPage = new QAFormPage(driver);
		forgotPage.open("forgot-password");
	}

	@Test(description = "Empty email shows required error")
	public void emptyEmailShowsError() {
		forgotPage.submit();

		Assert.assertEquals(forgotPage.getFieldError("email"), "Email is a required field");
	}

	@Test(description = "Email without @ is blocked by the browser")
	public void invalidEmailFormatIsBlocked() {
		forgotPage.type("email", "qa_testers.qabrains.com");
		forgotPage.submit();

		Assert.assertFalse(forgotPage.isValidForBrowser("email"));
		Assert.assertFalse(forgotPage.getCurrentUrl().contains("forgot=true"));
	}

	@Test(description = "Email with spaces only is not accepted")
	public void spacesOnlyEmailIsRejected() {
		forgotPage.type("email", "   ");
		forgotPage.submit();

		// the browser trims spaces in email fields, so this counts as empty
		Assert.assertEquals(forgotPage.getFieldError("email"), "Email is a required field");
	}

	@Test(description = "Placeholder and button text are correct")
	public void forgotPasswordFormLabels() {
		Assert.assertEquals(forgotPage.getPlaceholder("email"), "eg. user@user.com");
		Assert.assertTrue(forgotPage.getSubmitButtonText().toLowerCase().contains("reset password"));
	}

	@Test(description = "Valid email shows reset success message")
	public void validEmailShowsSuccess() {
		String email = dataProperties.getProperty("email");
		forgotPage.type("email", email);
		forgotPage.submit();

		Assert.assertEquals(forgotPage.getToastMessage(), "Password is reset successfully.");
		Assert.assertEquals(forgotPage.getSuccessHeading(), "check email");
		Assert.assertEquals(forgotPage.getSuccessText(), "Password has been sent to " + email);
		forgotPage.waitForUrlToContain("forgot=true");
	}

	@Test(description = "Any valid email (not only the demo one) is accepted")
	public void otherValidEmailIsAccepted() {
		String email = dataProperties.getProperty("email2");
		forgotPage.type("email", email);
		forgotPage.submit();

		Assert.assertEquals(forgotPage.getSuccessText(), "Password has been sent to " + email);
	}
}
