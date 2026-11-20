package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SeekerRegisterPage extends BasePage {

    private final By registerEmail = By.xpath("//label[text()=\"Email\"]/following-sibling::input");
    private final By registerPassword = By.xpath("//label[text()=\"Password\"]/following-sibling::input");
    private final By displayName = By.xpath("//label[text()=\"Display name\"]/following-sibling::input");
    private final By seekerRadioButton = By.xpath("//input[@value=\"seeker\"]");
    private final By bornCity = By.xpath("//label[text()=\"City\"]/following-sibling::input");
    private final By bornCountry = By.xpath("//label[text()=\"Country\"]/following-sibling::input");
    private final By detailsBio = By.xpath("//label[text()=\"Bio\"]/following-sibling::textarea");
    private final By createAccountButton = By.xpath("//button[text()=\"Create account\"]");
    private final By verificationCode = By.xpath("//label[text()=\"6-digit code\"]/following-sibling::input");
    private final By registrationError = By.xpath(
            "//*[contains(@class,'error-text') or (contains(@class,'muted') and contains(@style,'crimson'))]");
    private final By agreementContinueButton = By.xpath("//button[text()='I agree and continue']");

    public SeekerRegisterPage(WebDriver driver) {
        super(driver);
    }

    public void typeRegisterEmail(String registerEmailText) {
        selenium.type(registerEmail, registerEmailText);
    }

    public void typeRegisterPassword(String registerPasswordText) {
        selenium.type(registerPassword, registerPasswordText);
    }

    public void typeDisplayName(String displayNameText) {
        selenium.type(displayName, displayNameText);
    }

    public void selectRegisteringAs(String registeringAs) {
        if (registeringAs == null || !registeringAs.equalsIgnoreCase("seeker")) {
            throw new IllegalArgumentException("Unsupported registering type: " + registeringAs);
        }

        selenium.click(seekerRadioButton);
    }

    public void typeBornCity(String bornCityText) {
        selenium.type(bornCity, bornCityText);
    }

    public void typeBornCountry(String bornCountryText) {
        selenium.clear(bornCountry);
        selenium.type(bornCountry, bornCountryText);
    }

    public void typeDetailsBio(String detailsBioText) {
        selenium.type(detailsBio, detailsBioText);
    }

    public void clickCreateAccountButton() {
        selenium.click(createAccountButton);
    }

    public String getCreateAccountButtonText() {
        return selenium.getText(createAccountButton);
    }

    public String waitForEmailValidationMessage() {
        return waitForFieldValidationMessage(registerEmail);
    }

    public String waitForPasswordValidationMessage() {
        return waitForFieldValidationMessage(registerPassword);
    }

    private String waitForFieldValidationMessage(By field) {
        selenium.waitUntilPresent(field);
        String validationMessage = (String) selenium.executeScript(
                "return arguments[0].validationMessage;", selenium.findElement(field));
        if (validationMessage == null || validationMessage.isBlank()) {
            throw new IllegalStateException("The browser did not provide a validation message for " + field);
        }
        return validationMessage;
    }

    public boolean isRegistrationFormDisplayed() {
        return selenium.isDisplayed(registerEmail)
                && selenium.isDisplayed(registerPassword)
                && selenium.isDisplayed(createAccountButton);
    }

    public String waitForRegistrationError() {
        return selenium.getText(registrationError);
    }

    public boolean isRegistrationErrorDisplayed() {
        return selenium.isDisplayed(registrationError);
    }

    public boolean waitForRegistrationOutcome() {
        return new WebDriverWait(driver, Duration.ofSeconds(10)).until(currentDriver ->
                selenium.isDisplayed(verificationCode)
                        || selenium.isDisplayed(registrationError)
                        || selenium.isDisplayed(agreementContinueButton));
    }

    public boolean isVerificationStepDisplayed() {
        return selenium.isDisplayed(verificationCode);
    }

    public boolean isRegistrationAgreementDisplayed() {
        return selenium.isDisplayed(agreementContinueButton);
    }
}
