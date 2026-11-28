package tests;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.FormSubmissionPage;
import pages.LoginPage;

public class FormSubmissionTest extends BaseTest {

	@Test
	public void FormSubmissionTesting() throws InterruptedException {

		LoginPage loginPage = new LoginPage(driver);
		loginPage.loginPageAllProcess(dataProperties.getProperty("email"), dataProperties.getProperty("password"));

		FormSubmissionPage formSubmissionPage = new FormSubmissionPage(driver);
		formSubmissionPage.formSubmissionPageAllProcess(
				dataProperties.getProperty("formName"),
				dataProperties.getProperty("formEmail"),
				dataProperties.getProperty("formContact"),
				dataProperties.getProperty("formDate"),
				dataProperties.getProperty("formUploadFile"),
				dataProperties.getProperty("formCountry"));
		formSubmissionPage.verifyFormSubmitted();
	}
}
