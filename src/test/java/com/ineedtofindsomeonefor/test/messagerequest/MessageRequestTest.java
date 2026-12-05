package com.ineedtofindsomeonefor.test.messagerequest;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;

@Epic("INeedToFindSomeoneFor")
@Feature("Message Requests")
public class MessageRequestTest extends MessageRequestBaseTest {
    @Test(description = "TC-MSG-001: Open, fill, and submit one friendship request")
    public void sendsFriendshipRequestForApproval() {
        openMessageRequestFromSearchCard();

        softAssert.assertTrue(messageRequestFunctions.isDialogDisplayed(), "Request dialog should open");
        softAssert.assertTrue(messageRequestFunctions.isPurposeDisplayed(), "Purpose should be shown");
        softAssert.assertTrue(messageRequestFunctions.isMessageDisplayed(), "Message field should be shown");
        softAssert.assertTrue(messageRequestFunctions.isServiceReadOnly(),
                "The selected profile service should be read-only");
        softAssert.assertEquals(messageRequestFunctions.getService(), "Friend > Study Buddy");

        messageRequestFunctions.selectPurpose("friendship");
        messageRequestFunctions.enterMessage("Hello, I would like to connect about this service.");
        messageRequestFunctions.sendRequest();

        softAssert.assertTrue(waitForSentForApproval(),
                "Submitting the request should display 'Sent for approval.'");
        softAssert.assertTrue(messageRequestFunctions.isDialogDisplayed(),
                "The request modal should remain open after a successful send");
        softAssert.assertAll();
    }

    private boolean waitForSentForApproval() {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .withMessage("The message request submission confirmation did not appear")
                .until(ignored -> messageRequestFunctions.isSentForApprovalDisplayed());
    }
}
