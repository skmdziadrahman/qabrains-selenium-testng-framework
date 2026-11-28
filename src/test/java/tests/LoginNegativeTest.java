package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.LoginPage;

public class LoginNegativeTest extends BaseTest {

	private LoginPage loginPage;

	// reload the login page before every test so each one starts clean
	@BeforeMethod
	public void openLoginPage() {
		driver.get(url);
		loginPage = new LoginPage(driver);
	}

	@Test(priority = 1, description = "Wrong email + correct password shows email error")
	public void loginWithInvalidEmail() {
		loginPage.enterCredentialsAndLogin(
				dataProperties.getProperty("invalidEmail"),
				dataProperties.getProperty("password"));

		Assert.assertEquals(loginPage.getToastMessage(), "Your email is invalid!");
		Assert.assertTrue(driver.getCurrentUrl().contains("email=false"));
		System.out.println("Invalid email test passed");
	}

	@Test(priority = 2, description = "Correct email + wrong password shows password error")
	public void loginWithInvalidPassword() {
		loginPage.enterCredentialsAndLogin(
				dataProperties.getProperty("email"),
				dataProperties.getProperty("invalidPassword"));

		Assert.assertEquals(loginPage.getToastMessage(), "Your password is invalid!");
		Assert.assertTrue(driver.getCurrentUrl().contains("password=false"));
		System.out.println("Invalid password test passed");
	}

	@Test(priority = 3, description = "Wrong email + wrong password shows combined error")
	public void loginWithInvalidEmailAndPassword() {
		loginPage.enterCredentialsAndLogin(
				dataProperties.getProperty("invalidEmail"),
				dataProperties.getProperty("invalidPassword"));

		Assert.assertEquals(loginPage.getToastMessage(), "Your email and password both are invalid!");
		System.out.println("Invalid email and password test passed");
	}

	@Test(priority = 4, description = "Empty email and password must not log in")
	public void loginWithEmptyFields() throws InterruptedException {
		loginPage.enterCredentialsAndLogin("", "");

		Thread.sleep(3000); // the site waits about 2 seconds before reacting

		Assert.assertFalse(driver.getCurrentUrl().contains("logged=true"), "User was logged in with empty fields!");
		Assert.assertTrue(loginPage.isLoginButtonDisplayed(), "Login button disappeared");
		System.out.println("Empty fields test passed");
	}
}
