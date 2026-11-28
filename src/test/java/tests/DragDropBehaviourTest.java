package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

import base.BaseTest;

/**
 * Extra checks for the Drag & Drop page: state before and after dropping.
 */
public class DragDropBehaviourTest extends BaseTest {

	private final By dragMe = By.xpath("//div[normalize-space()='Drag Me' and contains(@class,'cursor-move')]");
	private final By dropHere = By.xpath("//div[normalize-space()='Drop Here']");
	private final By droppedHeading = By.xpath("//h3[normalize-space()='Dropped!']");

	private WebDriverWait wait;

	@BeforeMethod
	public void openDragDropPage() {
		driver.get(url + "drag-drop");
		wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		try {
			wait.until(ExpectedConditions.visibilityOfElementLocated(dragMe));
		} catch (TimeoutException e) {
			driver.navigate().refresh(); // page was slow to load - try once more
			wait.until(ExpectedConditions.visibilityOfElementLocated(dragMe));
		}
	}

	@Test(description = "Before dropping: box is draggable and target says Drop Here")
	public void initialStateIsCorrect() {
		WebElement source = driver.findElement(dragMe);

		Assert.assertEquals(source.getAttribute("draggable"), "true");
		Assert.assertEquals(driver.findElement(dropHere).getText().trim(), "Drop Here");
		driver.manage().timeouts().implicitlyWait(Duration.ZERO); // check instantly instead of waiting 20s
		boolean droppedShown = !driver.findElements(droppedHeading).isEmpty();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
		Assert.assertFalse(droppedShown, "Dropped! should not be shown yet");
	}

	@Test(description = "After dropping: Dropped! is shown and the box can no longer be dragged")
	public void stateAfterDropIsCorrect() {
		new Actions(driver).dragAndDrop(driver.findElement(dragMe), driver.findElement(dropHere)).perform();

		Assert.assertEquals(wait.until(ExpectedConditions.visibilityOfElementLocated(droppedHeading)).getText().trim(), "Dropped!");

		// the original box stays on the page but is no longer draggable
		WebElement source = driver.findElement(dragMe);
		Assert.assertEquals(source.getAttribute("draggable"), "false");
	}

	@Test(description = "Reloading the page resets the drag and drop")
	public void reloadResetsDragDrop() {
		new Actions(driver).dragAndDrop(driver.findElement(dragMe), driver.findElement(dropHere)).perform();
		wait.until(ExpectedConditions.visibilityOfElementLocated(droppedHeading));

		driver.navigate().refresh();
		wait.until(ExpectedConditions.visibilityOfElementLocated(dropHere));

		Assert.assertEquals(driver.findElement(dragMe).getAttribute("draggable"), "true");
	}
}
