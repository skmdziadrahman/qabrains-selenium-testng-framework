package tests;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.LoginPage;

public class LoginTest extends BaseTest {
	
	@Test
	 public void loginPageTest() throws InterruptedException {
		 
		 
		 LoginPage loginpage = new LoginPage(driver);
		 loginpage.loginPageAllProcess(dataProperties.getProperty("email"), dataProperties.getProperty("password"));
		 
		
	}

}
