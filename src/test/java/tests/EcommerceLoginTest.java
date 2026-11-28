package tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.EcommercePage;

/**
 * Login tests for the demo E-Commerce site (https://practice.qabrains.com/ecommerce).
 */
public class EcommerceLoginTest extends BaseTest {

	private EcommercePage shop;

	// every test gets a brand-new browser, so one account's login can never affect the next test
	@BeforeMethod
	public void openShopLogin() {
		restartBrowser();
		shop = new EcommercePage(driver);
		shop.openFresh();
	}

	// the 3 accepted demo accounts
	@DataProvider(name = "validAccounts")
	public Object[][] validAccounts() {
		String password = dataProperties.getProperty("ecomPassword");
		return new Object[][] {
			{ dataProperties.getProperty("ecomEmail1"), password },
			{ dataProperties.getProperty("ecomEmail2"), password },
			{ dataProperties.getProperty("ecomEmail3"), password },
		};
	}

	@Test(dataProvider = "validAccounts", description = "Each demo account can log in")
	public void validAccountCanLogin(String email, String password) {
		shop.login(email, password);

		Assert.assertEquals(shop.getLoggedInUser(), email);
		Assert.assertTrue(shop.countAddToCartButtons() > 0, "Products should be listed after login");
	}

	@Test(description = "Correct email + wrong password")
	public void wrongPasswordShowsError() {
		shop.enterCredentials(dataProperties.getProperty("ecomEmail1"), dataProperties.getProperty("invalidPassword"));

		Assert.assertTrue(shop.isNotificationShown("Username matched but password is incorrect."));
		Assert.assertEquals(shop.getFieldError("password"), "Password is incorrect.");
	}

	@Test(description = "Wrong email + correct password")
	public void wrongEmailShowsError() {
		shop.enterCredentials(dataProperties.getProperty("invalidEmail"), dataProperties.getProperty("ecomPassword"));

		Assert.assertTrue(shop.isNotificationShown("Password matched but email is incorrect."));
		Assert.assertEquals(shop.getFieldError("email"), "Username is incorrect.");
	}

	@Test(description = "Wrong email + wrong password")
	public void wrongEmailAndPasswordShowsError() {
		shop.enterCredentials(dataProperties.getProperty("invalidEmail"), dataProperties.getProperty("invalidPassword"));

		Assert.assertTrue(shop.isNotificationShown("Neither email nor password matched."));
		Assert.assertEquals(shop.getFieldError("email"), "Username is incorrect.");
		Assert.assertEquals(shop.getFieldError("password"), "Password is incorrect.");
	}

	@Test(description = "Practice-site login (qa_testers) does not work on the shop")
	public void practiceSiteAccountIsNotAccepted() {
		shop.enterCredentials(dataProperties.getProperty("email"), dataProperties.getProperty("password"));

		Assert.assertTrue(shop.isNotificationShown("Password matched but email is incorrect."));
	}

	@Test(description = "Empty fields show required errors")
	public void emptyFieldsShowRequiredErrors() {
		shop.enterCredentials("", "");

		Assert.assertEquals(shop.getFieldError("email"), "Email is a required field");
		Assert.assertTrue(shop.getFieldError("password").startsWith("Password"));
	}

	@Test(description = "Short password shows length error")
	public void shortPasswordShowsError() {
		shop.enterCredentials(dataProperties.getProperty("ecomEmail1"), "abc");

		Assert.assertEquals(shop.getFieldError("password"), "Password must be at least 6 characters");
	}

	@Test(description = "Email without @ is blocked by the browser")
	public void invalidEmailFormatIsBlocked() {
		shop.enterCredentials("test.qabrains.com", dataProperties.getProperty("ecomPassword"));

		Assert.assertFalse(shop.isValidForBrowser("email"));
		Assert.assertTrue(shop.isLoginFormShownNow(), "Should stay on the login page");
	}

	@Test(description = "Logging out returns to the login page")
	public void logoutReturnsToLogin() {
		shop.login(dataProperties.getProperty("ecomEmail1"), dataProperties.getProperty("ecomPassword"));
		shop.logout();

		Assert.assertTrue(shop.getCurrentUrl().contains("/ecommerce/login"));
	}

	@Test(description = "Closing the log out dialog keeps the user logged in")
	public void cancelLogoutKeepsUserLoggedIn() {
		String email = dataProperties.getProperty("ecomEmail1");
		shop.login(email, dataProperties.getProperty("ecomPassword"));
		shop.cancelLogout();

		Assert.assertEquals(shop.getLoggedInUser(), email);
		Assert.assertFalse(shop.getCurrentUrl().contains("/ecommerce/login"));
	}
}
