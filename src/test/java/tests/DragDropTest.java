package tests;

import org.testng.annotations.Test;

import base.BaseTest;
import pages.DragDropPage;

public class DragDropTest extends BaseTest {

    @Test
    public void DragDropTesting() throws InterruptedException {

        DragDropPage dragDropPage = new DragDropPage(driver);
        dragDropPage.dragDropPageAllProcess();
        dragDropPage.verifyDropped();
    }
}