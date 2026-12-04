package com.ineedtofindsomeonefor.test.messagerequest;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;

import org.testng.annotations.Test;


@Epic("INeedToFindSomeoneFor")
@Feature("Message Request Validation")
public class MessageRequestValidationTest extends MessageRequestBaseTest {
    @Test(description = "TC-MSG-004: Empty message is not sent")
    public void rejectsEmptyMessage() {
        openMessageRequestFromSearchCard();
        messageRequestFunctions.enterMessage("");
        messageRequestFunctions.sendRequest();

        softAssert.assertTrue(messageRequestFunctions.isDialogDisplayed(),
                "Form should remain open when the message is empty");
        softAssert.assertFalse(messageRequestFunctions.isSentForApprovalPresent(),
                "An empty message should not be sent for approval");
        softAssert.assertAll();
    }

    @Test(description = "TC-MSG-005: Whitespace-only message is not sent")
    public void rejectsWhitespaceOnlyMessage() {
        openMessageRequestFromSearchCard();
        messageRequestFunctions.enterMessage("   ");
        messageRequestFunctions.sendRequest();

        softAssert.assertTrue(messageRequestFunctions.isDialogDisplayed(),
                "Form should remain open when the message contains only whitespace");
        softAssert.assertFalse(messageRequestFunctions.isSentForApprovalPresent(),
                "Whitespace-only content should not be sent for approval");
        softAssert.assertAll();
    }
}
