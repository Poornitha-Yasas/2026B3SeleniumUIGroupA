package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmailVerificationPage extends BasePage{

    private final By verificationEmail  = By.xpath("//label[text()=\"Email\"]/following-sibling::input");
    private final By verificationCode   = By.xpath("//label[text()=\"6-digit code\"]/following-sibling::input");
    private final By verificationButton =  By.xpath("//button[text()=\"Verify and continue\"]");

    public EmailVerificationPage(WebDriver driver) {
        super(driver);
    }

    public void typeVerificationEmail(String verificationEmailText) {
        selenium.clear(verificationEmail);
        selenium.type(verificationEmail, verificationEmailText);
    }


    public void typeVerificationCode(String verificationCodeText) {
        selenium.type(verificationCode, verificationCodeText);
    }

    public void clickOnVerificationButton() {
        selenium.click(verificationButton);
    }

    public String getVerificationButtonText() {
        return selenium.getText(verificationButton);
    }
}
