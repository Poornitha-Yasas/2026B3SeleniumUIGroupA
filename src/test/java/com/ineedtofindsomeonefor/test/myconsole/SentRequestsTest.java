package com.ineedtofindsomeonefor.test.myconsole;

import org.testng.annotations.Test;

public class SentRequestsTest extends MyConsoleBaseTest {
    public SentRequestsTest() {
        super();
    }

    @Test(priority = 1)
    public void verifySentRequestsSectionDisplayed() {
        softAssert.assertTrue(
                myConsoleFunctions.isSentRequestsDisplayed(),
                "Sent Requests section should be displayed"
        );
        softAssert.assertAll();
    }

    @Test(priority = 2)
    public void verifySentRequestsCountMatchesTableRows() {
        int displayedCount = myConsoleFunctions.getSentRequestsCount();
        int tableRowCount = myConsoleFunctions.getSentRequestsRowsCount();

        softAssert.assertEquals(
                displayedCount,
                tableRowCount,
                "Sent Requests count should match the number of table rows"
        );
        softAssert.assertAll();
    }

    @Test(priority = 3)
    public void verifyEmptyMessageDisplayedWhenThereAreNoSentRequests() {
        if (myConsoleFunctions.getSentRequestsRowsCount() > 0) {
            return;
        }

        softAssert.assertTrue(
                myConsoleFunctions.isSentRequestsEmptyMessageDisplayed(),
                "Empty message should be displayed when there are no sent requests"
        );
        softAssert.assertAll();
    }
}
