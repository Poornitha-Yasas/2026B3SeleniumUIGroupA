package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AgreementPopupPage extends BasePage{

    private final By agreementCheckbox = By.name("seeker_terms");
    private final By professionalAgreementCheckbox = By.name("professional_terms");
    private final By agreeButton = By.xpath("//button[text()=\"I agree and continue\"]");

    public AgreementPopupPage(WebDriver driver) {
        super(driver);
    }

    public void waitForAgreementPopup() {
        selenium.waitUntilVisible(agreeButton);
    }

    public void selectAgreementCheckbox() {
        selenium.click(agreementCheckbox);
    }

    public boolean isAgreementSelected() {
        return selenium.isSelected(agreementCheckbox);
    }

    public void selectProfessionalAgreementCheckbox() {
        selenium.click(professionalAgreementCheckbox);
    }

    public boolean isProfessionalAgreementSelected() {
        return selenium.isSelected(professionalAgreementCheckbox);
    }

    public void clickAgreementButton() {
        selenium.click(agreeButton);
    }

}
