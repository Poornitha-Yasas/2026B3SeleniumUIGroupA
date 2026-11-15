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

    @Test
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
}
