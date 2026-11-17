package com.ineedtofindsomeonefor.test.myconsole;

import org.testng.annotations.Test;

public class IncomingRequestsTest extends MyConsoleBaseTest{
    public IncomingRequestsTest() {
        super();
    }

    @Test(priority = 1)
    public void verifyIncomingRequestsSectionDisplayed() {
        softAssert.assertTrue(myConsoleFunctions.isIncomingRequestsDisplayed(), "Incoming Requests section should be displayed");
        softAssert.assertAll();
    }

    @Test(priority = 2)
    public void verifyIncomingRequestsCountMatchesTableRows() {
        int displayedCount = myConsoleFunctions.getIncomingRequestsCount();
        int tableRowCount = myConsoleFunctions.getIncomingRequestsRowsCount();

        softAssert.assertEquals(
                displayedCount,
                tableRowCount,
                "Incoming Requests count should match the number of table rows"
        );
        softAssert.assertAll();
    }

    @Test(priority = 3)
    public void verifyEmptyMessageDisplayedWhenThereAreNoIncomingRequests() {
        if (myConsoleFunctions.getIncomingRequestsRowsCount() > 0) {
            return;
        }

        softAssert.assertTrue(
                myConsoleFunctions.isIncomingRequestsEmptyMessageDisplayed(),
                "Empty message should be displayed when there are no incoming requests"
        );
        softAssert.assertAll();
    }

}
