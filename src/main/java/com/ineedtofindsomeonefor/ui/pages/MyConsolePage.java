package com.ineedtofindsomeonefor.ui.pages;

import com.ineedtofindsomeonefor.ui.models.RequestData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MyConsolePage extends BasePage {
    private final WebDriverWait wait;

    private final By incomingRequestsHeading = By.xpath("//h2[text()='Incoming Requests']");
    private final By incomingRequestsTable = By.xpath("//h2[text()='Incoming Requests']/ancestor::div[@class='card'][1]//table[@class='table']");
    private final By incomingRequestsRows = By.xpath("//h2[text()='Incoming Requests']/ancestor::div[@class='card'][1]//table[@class='table']/tbody/tr");
    private final By incomingRequestsCount = By.xpath("//h2[text()='Incoming Requests']/following-sibling::span[@class='chip']");
    private final By incomingRequestsHeaders = By.xpath("//h2[text='Incoming Requests']/ancestor::div[@class='card'][1]//thead/tr/th");
    private final By incomingRequestDate = By.xpath("//h2[text()='Incoming Requests']/following::table[1]//tr[1]/td[1]");
    private final By incomingRequestSeeker = By.xpath("//h2[text()='Incoming Requests']/following::table[1]//tr[1]/td[2]");
    private final By incomingRequestPurpose = By.xpath("//h2[text()='Incoming Requests']/following::table[1]//tr[1]/td[3]");
    private final By incomingRequestMessage = By.xpath("//h2[text()='Incoming Requests']/following::table[1]//tr[1]/td[4]");
    private final By incomingRequestStatus = By.xpath("//h2[text()='Incoming Requests']/following::table[1]//tr[1]/td[5]//span[@class='chip']");
    private final By chatButton = By.xpath("//h2[text()='Incoming Requests']/following::table[1]//tr[1]/td[5]//a[@class='btn ghost' and text='Chat']");
    private final By incomingRequestsEmptyMessage = By.xpath("//h2[text()='Incoming Requests']/following::div[text()='No incoming requests yet.']");

    private final By sentRequestsHeading = By.xpath("//h2[text()='Sent Requests']");
    private final By sentRequestsTable = By.xpath("//h2[text()='Sent Requests']/following::table[1]");
    private final By sentRequestsRows = By.xpath("//h2[text()='Sent Requests']/following::table[1]/tbody/tr");
    private final By sentRequestsCount = By.xpath("//h2[text()='Sent Requests']/following::*[contains(@class,'chip')][1]");
    private final By sentRequestsEmptyMessage = By.xpath("//h2[text()='Sent Requests']/following::div[text()='No sent requests yet.']");
    private final By sentRequestSeeker = By.xpath("//h2[text()='Sent Requests']/following::table[1]//tr[1]/td[2]");
    private final By sentRequestPurpose = By.xpath("//h2[text()='Sent Requests']/following::table[1]//tr[1]/td[3]");
    private final By sentRequestMessage = By.xpath("//h2[text()='Sent Requests']/following::table[1]//tr[1]/td[4]");
    private final By sentRequestStatus = By.xpath("//h2[text()='Sent Requests']/following::table[1]//tr[1]/td[5]//span[@class='chip']");



    public MyConsolePage(WebDriver driver) {
        super(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }


    public boolean isIncomingRequestsSectionDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsHeading)).isDisplayed();
    }

    public boolean isSentRequestsSectionDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(sentRequestsHeading)).isDisplayed();
    }

    public boolean isIncomingRequestsTableDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsTable)).isDisplayed();
    }

    public boolean isIncomingRequestsEmptyMessageDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsEmptyMessage)).isDisplayed();
    }

    public boolean isSentRequestsEmptyMessageDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(sentRequestsEmptyMessage)).isDisplayed();
    }

    public List<WebElement> getIncomingRequestsRows() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsHeading));
        if (!driver.findElements(incomingRequestsTable).isEmpty()) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsTable));
            return driver.findElements(incomingRequestsRows);
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsEmptyMessage));
        return List.of();
    }


    public int getIncomingRequestsRowsCount() {return getIncomingRequestsRows().size();
    }


    public String getIncomingRequestsCount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(incomingRequestsCount)).getText();
    }


    public String getIncomingRequestSeeker(int rowIndex) {
        WebElement row = getIncomingRequestsRows().get(rowIndex);
        return row.findElement(incomingRequestSeeker).getText().trim();
    }


    public String getIncomingRequestPurpose(int rowIndex) {
        WebElement row = getIncomingRequestsRows().get(rowIndex);
        return row.findElement(incomingRequestPurpose).getText().trim();
    }


    public String getIncomingRequestMessage(int rowIndex) {
        WebElement row = getIncomingRequestsRows().get(rowIndex);
        return row.findElement(incomingRequestMessage).getText();
    }


    public String getIncomingRequestStatus(int rowIndex) {
        WebElement row = getIncomingRequestsRows().get(rowIndex);
        return row.findElement(incomingRequestStatus).getText().trim();
    }


    public boolean isChatButtonDisplayed(int rowIndex) {
        WebElement row = getIncomingRequestsRows().get(rowIndex);
        List<WebElement> buttons = row.findElements(chatButton);
        return !buttons.isEmpty() && buttons.get(0).isDisplayed();
    }


    public void clickChatButton(int rowIndex) {
        WebElement row = getIncomingRequestsRows().get(rowIndex);
        WebElement button = row.findElement(chatButton);
        wait.until(ExpectedConditions.elementToBeClickable(button)).click();
    }

    public boolean isSentRequestsTableDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(sentRequestsTable)).isDisplayed();
    }

    public List<WebElement> getSentRequestsRows() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(sentRequestsHeading));
        wait.until(driver ->
                driver.findElements(sentRequestsRows).stream().anyMatch(WebElement::isDisplayed)
                        || driver.findElements(sentRequestsEmptyMessage).stream().anyMatch(WebElement::isDisplayed)
        );
        List<WebElement> rows = driver.findElements(sentRequestsRows).stream()
                .filter(WebElement::isDisplayed)
                .toList();
        return rows.isEmpty() ? List.of() : rows;
    }

    public int getSentRequestsRowsCount() {
        return getSentRequestsRows().size();
    }

    public String getSentRequestsCount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(sentRequestsCount)).getText();
    }

    public String getSentRequestSeeker(int rowIndex) {
        WebElement row = getSentRequestsRows().get(rowIndex);
        return row.findElement(sentRequestSeeker).getText().trim();
    }


    public String getSentRequestPurpose(int rowIndex) {
        WebElement row = getSentRequestsRows().get(rowIndex);
        return row.findElement(sentRequestPurpose).getText().trim();
    }


    public String getSentRequestMessage(int rowIndex) {
        WebElement row = getSentRequestsRows().get(rowIndex);
        return row.findElement(sentRequestMessage).getText();
    }


    public String getSentRequestStatus(int rowIndex) {
        WebElement row = getSentRequestsRows().get(rowIndex);
        return row.findElement(sentRequestStatus).getText().trim();
    }

    public boolean isMyConsolePageDisplayed() {
        return isIncomingRequestsSectionDisplayed()
                && isSentRequestsSectionDisplayed();
    }

}
