package tests;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.RegistrationPage;

public class RegistrationTest extends BaseTest {

	@Test
	public void RegistrationTesting() throws InterruptedException {
		
		RegistrationPage registrationPage = new RegistrationPage(driver);
		
		registrationPage.registrationPageAllProcess(dataProperties.getProperty("nameField"), dataProperties.getProperty("Country"), dataProperties.getProperty("AccountType"), dataProperties.getProperty("email2"), dataProperties.getProperty("password1"), dataProperties.getProperty("confirmpassword1"));
	}
	
}
