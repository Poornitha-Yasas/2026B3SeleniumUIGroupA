package com.ineedtofindsomeonefor.test.messagerequest;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;

/** Separate Cancel and Close behavior checks for the message request modal. */
public class MessageRequestDismissalTest extends MessageRequestBaseTest {
    private final By messageField = By.xpath("//label[normalize-space()='Message']/following-sibling::textarea");
    private final By sentForApproval = By.xpath("//*[normalize-space()='Sent for approval.']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");

    @Test(description = "TC-MSG-002: Cancel closes the request form without sending")
    public void cancelClosesRequestForm() {
        openMessageRequestFromSearchCard();
        driver.findElement(messageField).sendKeys("Please contact me about this service.");
        driver.findElement(cancelButton).click();

        softAssert.assertTrue(waitForRequestDialogToClose(), "Cancel should close the dialog");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "Cancel should not submit the request");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-003: Close control dismisses the request form")
    public void closeControlClosesRequestForm() {
        openMessageRequestFromSearchCard();
        driver.findElement(messageField).sendKeys("This request will be discarded.");
        driver.findElement(closeButton).click();

        softAssert.assertTrue(waitForRequestDialogToClose(), "Close should dismiss the dialog");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "Close should not submit the request");
        softAssert.assertAll();
    }

    private boolean waitForRequestDialogToClose() {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .withMessage("The message request dialog did not close")
                .until(ExpectedConditions.invisibilityOfElementLocated(requestDialog));
    }
}
