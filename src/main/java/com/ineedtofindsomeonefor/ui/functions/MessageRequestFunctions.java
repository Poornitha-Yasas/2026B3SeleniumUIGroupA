package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.MessageRequestPage;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import org.openqa.selenium.WebDriver;

/** User actions and checks for sending or dismissing a message request. */
public class MessageRequestFunctions {
    private final SearchPage searchPage;
    private final MessageRequestPage requestPage;

    public MessageRequestFunctions(WebDriver driver) {
        this.searchPage = new SearchPage(driver);
        this.requestPage = new MessageRequestPage(driver);
    }

    public void openFromFirstSearchResult() { searchPage.clickFirstMessageButton(); }
    public boolean isDialogDisplayed() { return requestPage.isDialogDisplayed(); }
    public boolean isPurposeDisplayed() { return requestPage.isPurposeDisplayed(); }
    public boolean isMessageDisplayed() { return requestPage.isMessageDisplayed(); }
    public String getService() { return requestPage.getService(); }
    public boolean isServiceReadOnly() { return requestPage.isServiceReadOnly(); }
    public void selectPurpose(String purpose) { requestPage.selectPurpose(purpose); }
    public void enterMessage(String message) { requestPage.setMessage(message); }
    public void sendRequest() { requestPage.sendRequest(); }
    public void cancel() { requestPage.cancel(); }
    public void close() { requestPage.close(); }
    public boolean isSentForApprovalDisplayed() { return requestPage.isSentForApprovalDisplayed(); }
    public boolean isSentForApprovalPresent() { return requestPage.isSentForApprovalPresent(); }
}
