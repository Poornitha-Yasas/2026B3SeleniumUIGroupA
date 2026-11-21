package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegisterFunctions {

    private final SeekerRegisterPage seekerRegisterPage;
    private final BothRegisterPage bothRegisterPage;
    private final AgreementPopupPage agreementPopupPage;
    private final EmailVerificationPage emailVerificationPage;
    private final WebDriver driver;

    public RegisterFunctions(WebDriver driver) {
        this.driver = driver;
        this.seekerRegisterPage = new SeekerRegisterPage(driver);
        this.bothRegisterPage   =   new BothRegisterPage(driver);
        this.agreementPopupPage = new AgreementPopupPage(driver);
        this.emailVerificationPage  =   new EmailVerificationPage(driver);
    }

    public HomePage createAccountforSeeker(String registerEmail,
                                           String registerPassword,
                                           String displayName,
                                           String registeringAs,
                                           String bornCity,
                                           //String bornCountry,
                                           String detailsBio,
                                           boolean  agreeCheckBox,
                                           boolean  agreeButton,
                                           String verificationEmail,
                                           String verificationCode) {
        seekerRegisterPage.typeRegisterEmail(registerEmail);
        seekerRegisterPage.typeRegisterPassword(registerPassword);
        seekerRegisterPage.typeDisplayName(displayName);
        seekerRegisterPage.selectRegisteringAs(registeringAs);
        seekerRegisterPage.typeBornCity(bornCity);
        //seekerRegisterPage.typeBornCountry(bornCountry);
        seekerRegisterPage.typeDetailsBio(detailsBio);
        //seekerRegisterPage.clickCreateAccountButton();
        //agreementPopupPage.selectAgreementCheckbox();
        //agreementPopupPage.clickAgreementButton();
        //emailVerificationPage.typeVerificationEmail(verificationEmail);
        //emailVerificationPage.typeVerificationCode(verificationCode);
        //emailVerificationPage.clickOnVerificationButton();
        return PageFactory.initElements(driver, HomePage.class);

    }

    public boolean acceptAgreement(TestData testData) {
        agreementPopupPage.waitForAgreementPopup();
        boolean bothRole = "both".equalsIgnoreCase(testData.getBothRole());

        if (testData.isSelectTermsCheckbox() && !agreementPopupPage.isAgreementSelected()) {
            agreementPopupPage.selectAgreementCheckbox();
        }

        if (bothRole && testData.isSelectTermsCheckbox()
                && !agreementPopupPage.isProfessionalAgreementSelected()) {
            agreementPopupPage.selectProfessionalAgreementCheckbox();
        }

        boolean agreementSelected = agreementPopupPage.isAgreementSelected()
                && (!bothRole || agreementPopupPage.isProfessionalAgreementSelected());
        if (testData.isClickAgreeButton()) {
            if (!agreementSelected) {
                throw new IllegalStateException(
                        "Cannot continue without selecting all required registration agreements");
            }
            agreementPopupPage.clickAgreementButton();
        }

        return agreementSelected;
    }

    public HomePage verifyEmailAndCode(String verifyCode) {
        emailVerificationPage.typeVerificationCode(verifyCode);
        emailVerificationPage.clickOnVerificationButton();
        return PageFactory.initElements(driver, HomePage.class);
    }

    public HomePage createAccountforBoth(String bothRegisterEmail,
                                         String bothRegisterPassword,
                                         String  bothDisplayName,
                                         String bothRole,
                                         String bothSpecialCategory,
                                         String bothSubCategory,
                                         String bothExperiencedYears,
                                         String bothHourlyRate,
                                         String bothPrimaryWorkArea,
                                         String bothPreferredAreas,
                                         String bothRateCurrency,
                                         String bothServiceRadius,
                                         boolean bothServiceLocationPin,
                                         boolean bothUseMyLocation,
                                         boolean bothClearPin,
                                         String bothCity,
                                         String bothCountry,
                                         String bothBio) {
        bothRegisterPage.typeBothRegisterEmail(bothRegisterEmail);
        bothRegisterPage.typeBothRegisterPassword(bothRegisterPassword);
        bothRegisterPage.typeBothDisplayName(bothDisplayName);
        bothRegisterPage.selectRegisteringAs(bothRole);
        bothRegisterPage.selectBothSpecialCategory(bothSpecialCategory);
        bothRegisterPage.selectBothSubCategory(bothSubCategory);
        bothRegisterPage.typeBothExperience(bothExperiencedYears);
        bothRegisterPage.typeBothHourlyRate(bothHourlyRate);
        bothRegisterPage.typeBothPrimaryWorkArea(bothPrimaryWorkArea);
        bothRegisterPage.typeBothPreferredArea(bothPreferredAreas);
        bothRegisterPage.selectBothRateCurrency(bothRateCurrency);
        bothRegisterPage.typeBothServiceRadius(bothServiceRadius);

        if (bothServiceLocationPin) {
            bothRegisterPage.clickBothServiceLocationPin();
        }
        if (bothUseMyLocation) {
            bothRegisterPage.clickBothUseMyLocation();
        }
        if (bothClearPin) {
            bothRegisterPage.clickBothClearPin();
        }

        bothRegisterPage.typeBothCity(bothCity);
        bothRegisterPage.typeBothCountry(bothCountry);
        bothRegisterPage.typeBothBio(bothBio);
        bothRegisterPage.clickBothCreateAccountButton();
        return PageFactory.initElements(driver, HomePage.class);

    }

    public static String generateEmailWithTimestamp() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        return "user" + timestamp + "@gmail.com";
    }



}
