package pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Common helpers shared by the newer page classes.
 * All QA Brains forms use the same layout, so field errors can be found the same way everywhere.
 */
public class BasePage {

	protected static final String SITE_URL = "https://practice.qabrains.com/";
	private static final Duration IMPLICIT_WAIT = Duration.ofSeconds(20); // same as base class

	// how long to wait for a page or element before giving up (the site can be slow)
	protected static final Duration WAIT_TIME = Duration.ofSeconds(30);

	protected WebDriver driver;
	protected WebDriverWait wait;

	public BasePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, WAIT_TIME);
	}

	// scrolls to the element, waits until clickable, falls back to JS click
	protected void safeClick(By locator) {
		WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(element)).click();
		} catch (ElementClickInterceptedException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
		}
	}

	// red error text shown under a form field (fieldId = the input's id, e.g. "email" or "Red")
	private By fieldErrorLocator(String fieldId) {
		return By.xpath("//*[@id='" + fieldId + "']/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' form-group ')][last()]"
				+ "//p[contains(@class,'text-red-500')]");
	}

	// waits for the field's error message and returns its text
	public String getFieldError(String fieldId) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(fieldErrorLocator(fieldId))).getText().trim();
	}

	// checks right now (no waiting) whether a field shows an error
	public boolean isFieldErrorShownNow(String fieldId) {
		return isPresentNow(fieldErrorLocator(fieldId));
	}

	// true if the browser's own HTML5 check accepts the field value (e.g. email must contain @)
	public boolean isValidForBrowser(String fieldId) {
		WebElement field = driver.findElement(By.id(fieldId));
		return (Boolean) ((JavascriptExecutor) driver).executeScript("return arguments[0].validity.valid;", field);
	}

	// checks for an element without the 20-second implicit wait
	protected boolean isPresentNow(By locator) {
		driver.manage().timeouts().implicitlyWait(Duration.ZERO);
		try {
			List<WebElement> found = driver.findElements(locator);
			return !found.isEmpty() && found.get(0).isDisplayed();
		} finally {
			driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT);
		}
	}

	// waits for an element; if the page has not loaded it in time, reloads once and waits again
	protected void waitForPageElement(By locator) {
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		} catch (TimeoutException e) {
			System.out.println("Page was slow to load - reloading once: " + driver.getCurrentUrl());
			driver.navigate().refresh();
			waitForPageToFinishLoading();
			wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		}
	}

	// waits until the browser reports the page as fully loaded
	public void waitForPageToFinishLoading() {
		wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
	}

	// counts matching elements right now, without the 20-second implicit wait
	protected int countNow(By locator) {
		driver.manage().timeouts().implicitlyWait(Duration.ZERO);
		try {
			return driver.findElements(locator).size();
		} finally {
			driver.manage().timeouts().implicitlyWait(IMPLICIT_WAIT);
		}
	}

	public void waitForUrlToContain(String text) {
		wait.until(ExpectedConditions.urlContains(text));
	}

	public String getCurrentUrl() {
		return driver.getCurrentUrl();
	}
}
