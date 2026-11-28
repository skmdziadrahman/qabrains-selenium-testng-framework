package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * QA Brains demo E-Commerce site: https://practice.qabrains.com/ecommerce
 */
public class EcommercePage extends BasePage {

	private static final String LOGIN_URL = SITE_URL + "ecommerce/login";

	private final By emailField = By.id("email");
	private final By passwordField = By.id("password");
	private final By loginButton = By.xpath("//form//button[@type='submit']");
	private final By loggedInUser = By.xpath("//span[contains(@class,'user-name')]");
	private final By firstAddToCart = By.xpath("(//button[normalize-space()='Add to cart'])[1]");
	private final By firstRemoveFromCart = By.xpath("(//button[normalize-space()='Remove from cart'])[1]");
	private final By cartBadge = By.xpath("//header//span[@role='button']//span[contains(@class,'bg-qa-clr')]");
	private final By cartIcon = By.xpath("//header//span[@role='button']");
	private final By sortDropdown = By.xpath("//button[@role='combobox']");
	private final By logoutConfirmButton = By.xpath("//button[normalize-space()='Logout']");

	public EcommercePage(WebDriver driver) {
		super(driver);
	}

	// opens the login page with an empty cart and no saved login
	public void openFresh() {
		driver.get(LOGIN_URL);
		driver.manage().deleteAllCookies();
		((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
		driver.get(LOGIN_URL);
		waitForPageToFinishLoading();
		waitForPageElement(emailField);
	}

	public void enterCredentials(String email, String password) {
		WebElement emailBox = wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
		emailBox.clear();
		emailBox.sendKeys(email);
		WebElement passwordBox = driver.findElement(passwordField);
		passwordBox.clear();
		passwordBox.sendKeys(password);
		safeClick(loginButton);
	}

	// logs in and waits until the shop header shows the user
	public void login(String email, String password) {
		enterCredentials(email, password);
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(loggedInUser));
		} catch (TimeoutException e) {
			// header did not appear in time - the next step opens the shop page directly
		}

		// the site reloads after login; if it stays on the login URL, open the shop page ourselves
		try {
			new WebDriverWait(driver, Duration.ofSeconds(10))
					.until(ExpectedConditions.not(ExpectedConditions.urlContains("/ecommerce/login")));
		} catch (TimeoutException e) {
			driver.get(SITE_URL + "ecommerce");
		}
		waitForPageElement(loggedInUser);
	}

	public String getLoggedInUser() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(loggedInUser)).getText().trim();
	}

	public boolean isLoginFormShownNow() {
		return isPresentNow(emailField);
	}

	// pop-up notifications (bottom of the screen) - true if a message containing the text appears
	public boolean isNotificationShown(String text) {
		By toast = By.xpath("//section[contains(@aria-label,'Notifications')]//li[contains(normalize-space(.), \"" + text + "\")]");
		wait.until(ExpectedConditions.visibilityOfElementLocated(toast));
		return true;
	}

	public void addFirstProductToCart() {
		safeClick(firstAddToCart);
	}

	public void removeFirstProductFromCart() {
		safeClick(firstRemoveFromCart);
	}

	public boolean isRemoveFromCartShownNow() {
		return isPresentNow(firstRemoveFromCart);
	}

	public int countAddToCartButtons() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(firstAddToCart));
		return driver.findElements(By.xpath("//button[normalize-space()='Add to cart']")).size();
	}

	public String getCartCount() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(cartBadge)).getText().trim();
	}

	public boolean isCartBadgeShownNow() {
		return isPresentNow(cartBadge);
	}

	// label examples: "A to Z (Ascending)", "Z to A (Descending)", "Low to High (Price)", "High to Low (Price)"
	public void sortBy(String label) {
		safeClick(sortDropdown);
		safeClick(By.xpath("//*[@role='option'][normalize-space()='" + label + "']"));
	}

	public String getSortDropdownText() {
		return driver.findElement(sortDropdown).getText().trim();
	}

	public void openCart() {
		safeClick(cartIcon);
		waitForUrlToContain("/ecommerce/cart");
	}

	// opens the menu under the user's email; clicks again if the menu did not open (page not ready yet)
	private void openUserMenu() {
		By menu = By.xpath("//*[@role='menu']");
		By menuButton = By.xpath("//button[.//span[contains(@class,'user-name')]]");
		for (int attempt = 1; attempt <= 3; attempt++) {
			safeClick(menuButton);
			try {
				new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.visibilityOfElementLocated(menu));
				return;
			} catch (TimeoutException e) {
				System.out.println("User menu did not open (attempt " + attempt + "), clicking again");
			}
		}
		wait.until(ExpectedConditions.visibilityOfElementLocated(menu));
	}

	public void openFavorites() {
		openUserMenu();
		safeClick(By.xpath("//*[@role='menuitem'][normalize-space()='Favorites']"));
		waitForUrlToContain("/ecommerce/favorites");
	}

	public void logout() {
		openUserMenu();
		safeClick(By.xpath("//*[@role='menuitem'][normalize-space()='Log out']"));
		safeClick(logoutConfirmButton);
		waitForUrlToContain("/ecommerce/login");
	}

	// opens the log out dialog and presses Close instead of Logout
	public void cancelLogout() {
		openUserMenu();
		safeClick(By.xpath("//*[@role='menuitem'][normalize-space()='Log out']"));
		safeClick(By.xpath("//div[@role='dialog']//button[normalize-space()='Close']"));
	}
}
