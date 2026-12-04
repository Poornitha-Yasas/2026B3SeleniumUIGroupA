package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/** Page object for the message request dialog opened from a search result. */
public class MessageRequestPage extends BasePage {
    private final By dialog = By.xpath("//*[@role='dialog' and @aria-modal='true']");
    private final By purposeSelect = By.xpath("//label[normalize-space()='Purpose']/following-sibling::select");
    private final By serviceInput = By.xpath("//label[normalize-space()='Service']/following-sibling::input");
    private final By messageField = By.xpath("//label[normalize-space()='Message']/following-sibling::textarea");
    private final By sendButton = By.xpath("//button[normalize-space()='Send message']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");
    private final By closeButton = By.xpath("//button[@aria-label='Close request contact modal']");
    private final By sentForApproval = By.xpath("//*[normalize-space()='Sent for approval.']");

    public MessageRequestPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDialogDisplayed() { return isDisplayed(dialog); }
    public boolean isPurposeDisplayed() { return isDisplayed(purposeSelect); }
    public boolean isMessageDisplayed() { return isDisplayed(messageField); }
    public String getService() { return find(serviceInput).getAttribute("value"); }
    public boolean isServiceReadOnly() { return find(serviceInput).getAttribute("readonly") != null; }
    public void selectPurpose(String purpose) { new Select(find(purposeSelect)).selectByValue(purpose); }
    public void setMessage(String message) {
        WebElement field = find(messageField);
        field.clear();
        field.sendKeys(message);
    }
    public void sendRequest() { find(sendButton).click(); }
    public void cancel() { find(cancelButton).click(); }
    public void close() { find(closeButton).click(); }
    public boolean isSentForApprovalDisplayed() { return isDisplayed(sentForApproval); }
    public boolean isSentForApprovalPresent() { return !driver.findElements(sentForApproval).isEmpty(); }
}
