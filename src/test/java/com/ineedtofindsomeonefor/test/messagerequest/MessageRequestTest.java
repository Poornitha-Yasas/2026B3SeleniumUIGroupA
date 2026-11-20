package com.ineedtofindsomeonefor.test.messagerequest;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

/** Exercises sending a message request from a search result. */
public class MessageRequestTest extends MessageRequestBaseTest {
    private final By requestDialog = By.xpath("//*[@role='dialog' and @aria-modal='true']");
    private final By purposeSelect = By.xpath("//label[normalize-space()='Purpose']/following-sibling::select");
    private final By serviceInput = By.xpath("//label[normalize-space()='Service']/following-sibling::input");
    private final By messageField = By.xpath("//label[normalize-space()='Message']/following-sibling::textarea");
    private final By sentForApproval = By.xpath("//*[normalize-space()='Sent for approval.']");
    private final By sendButton = By.xpath("//button[normalize-space()='Send message']");
    private final By closeButton = By.xpath("//button[@aria-label='Close request contact modal']");

    @BeforeMethod(alwaysRun = true)
    public void openMessageRequestFromSearchCard() {
        // Sign-in runs once in @BeforeClass. Find opens Search; the Message
        // button on the first result card opens the request form directly.
        closeRequestDialogIfOpen();
        new NavigationFunctions(driver).navigateToSearchPage();
        new SearchPage(driver).clickFirstMessageButton();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .withMessage("The selected result did not open the message request form; current URL: "
                        + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(requestDialog));
    }

    @Test(description = "TC-MSG-001: Message button opens request form")
    public void messageButtonOpensRequestForm() {
        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(), "Request dialog should open");
        softAssert.assertTrue(driver.findElement(purposeSelect).isDisplayed(), "Purpose should be shown");
        softAssert.assertTrue(driver.findElement(serviceInput).isDisplayed(), "Service should be shown");
        softAssert.assertTrue(driver.findElement(messageField).isDisplayed(), "Message field should be shown");
        softAssert.assertTrue(driver.findElement(sendButton).isDisplayed(), "Send message should be available");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-002: Request shows selected result service as read-only")
    public void requestShowsReadOnlyService() {
        WebElement service = driver.findElement(serviceInput);
        softAssert.assertTrue(service.getAttribute("readonly") != null,
                "The service associated with the selected profile should be read-only");
        softAssert.assertEquals(service.getAttribute("value"), "Friend > Study Buddy");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-003: Friendship message request is sent for approval")
    public void sendsFriendshipRequestForApproval() {
        new Select(driver.findElement(purposeSelect)).selectByValue("friendship");
        WebElement message = driver.findElement(messageField);
        message.clear();
        message.sendKeys("hi i want to drnd");
        driver.findElement(sendButton).click();

        softAssert.assertTrue(driver.findElement(sentForApproval).isDisplayed(),
                "Submitted request should show that it was sent for approval");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-004: Job message request is sent for approval")
    public void sendsJobRequestForApproval() {
        new Select(driver.findElement(purposeSelect)).selectByValue("job");
        WebElement message = driver.findElement(messageField);
        message.clear();
        message.sendKeys("Hello, I would like to discuss this opportunity with you.");
        driver.findElement(sendButton).click();

        softAssert.assertTrue(driver.findElement(sentForApproval).isDisplayed(),
                "Submitted request should show that it was sent for approval");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-005: Empty message is not sent")
    public void rejectsEmptyMessage() {
        driver.findElement(messageField).clear();
        driver.findElement(sendButton).click();

        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(),
                "Form should remain open when the message is empty");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "An empty message should not be sent for approval");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-006: Whitespace-only message is not sent")
    public void rejectsWhitespaceOnlyMessage() {
        WebElement message = driver.findElement(messageField);
        message.clear();
        message.sendKeys("   ");
        driver.findElement(sendButton).click();

        softAssert.assertTrue(driver.findElement(requestDialog).isDisplayed(),
                "Form should remain open when the message contains only whitespace");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(),
                "Whitespace-only content should not be sent for approval");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-007: Cancel closes the request form without sending")
    public void cancelClosesRequestForm() {
        driver.findElement(messageField).sendKeys("Please contact me about this service.");
        driver.findElement(By.xpath("//button[normalize-space()='Cancel']")).click();

        softAssert.assertTrue(driver.findElements(requestDialog).isEmpty(), "Cancel should close the dialog");
        softAssert.assertTrue(driver.findElements(sentForApproval).isEmpty(), "Cancel should not submit the request");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-008: Close control dismisses the request form")
    public void closeControlClosesRequestForm() {
        driver.findElement(closeButton).click();

        softAssert.assertTrue(driver.findElements(requestDialog).isEmpty(), "Close should dismiss the dialog");
        softAssert.assertAll();
    }

    private void closeRequestDialogIfOpen() {
        if (driver.findElements(requestDialog).stream().anyMatch(WebElement::isDisplayed)) {
            driver.findElement(closeButton).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.invisibilityOfElementLocated(requestDialog));
        }
    }
}
