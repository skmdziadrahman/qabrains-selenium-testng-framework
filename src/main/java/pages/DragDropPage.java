package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

public class DragDropPage {

    private WebDriver driver;

    // constructor
    public DragDropPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    @FindBy(xpath = "//span[normalize-space()='Drag and Drop List']")
    private WebElement dragDropMenuElement;

    @FindBy(xpath = "//div[@class='w-30 h-30 text-white flex items-center justify-center font-bold cursor-move mb-5 sm:0']")
    private WebElement dragMeElement;

    @FindBy(xpath = "//div[@class='max-w-96 sm:w-96 h-64 flex items-center justify-center font-bold relative transition-all border-gray-300 bg-gray-100 text-black']")
    private WebElement dropHereElement;

    @FindBy(xpath = "//h3[normalize-space()='Dropped!']")
    private WebElement droppedMessageElement;

    public void dragDropPageAllProcess() throws InterruptedException {

        dragDropMenuElement.click();
        Thread.sleep(2000);

        Actions actions = new Actions(driver);
        actions.dragAndDrop(dragMeElement, dropHereElement).perform();

        Thread.sleep(2000);
    }

    public void verifyDropped() {
        Assert.assertEquals(droppedMessageElement.getText().trim(), "Dropped!");
        System.out.println("Drag and drop verified successfully");
    }
}
