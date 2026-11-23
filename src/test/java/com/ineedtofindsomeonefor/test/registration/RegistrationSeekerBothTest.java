package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.RegisterFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.BothRegisterPage;
import com.ineedtofindsomeonefor.ui.pages.EmailVerificationPage;
import com.ineedtofindsomeonefor.ui.pages.SeekerRegisterPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("INeedToFindSomeoneFor")
@Feature("Registration")
public class RegistrationSeekerBothTest extends RegistrationBaseTest {
    private NavigationFunctions navigationFunctions;
    private RegisterFunctions registerFunctions;



    @BeforeClass
    public void initializeFunctions() {
        navigationFunctions = new NavigationFunctions(driver);
        registerFunctions = new RegisterFunctions(driver);
    }

    @BeforeMethod
    public void clearPreviousRegistrationSession() {
        driver.get("https://test.ineedtofindsomeonefor.com/");
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.removeItem('authToken');"
                        + "localStorage.removeItem('authRole');"
                        + "window.dispatchEvent(new Event('auth-changed'));"
        );
        driver.navigate().refresh();
    }

    //1.Seeker account creation end to end flow
    @Test(description = "REG-001", dataProvider = "commonDataProvider", priority = 1)
    public void verifyCreateAccountForSeekerEndToEndFlow(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        SeekerRegisterPage seekerRegisterPage = new SeekerRegisterPage(driver);
        softAssert.assertEquals(seekerRegisterPage.getCreateAccountButtonText(), testData.getCreateAccountButton(),
                "Create account button label should match the expected value");

        seekerRegisterPage.typeRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        seekerRegisterPage.typeRegisterPassword(testData.getRegisterPassword());
        seekerRegisterPage.typeDisplayName(testData.getDisplayName());
        seekerRegisterPage.selectRegisteringAs(testData.getRegisteringAs());
        seekerRegisterPage.typeBornCity(testData.getBornCity());
        seekerRegisterPage.typeDetailsBio(testData.getDetailsBio());
        seekerRegisterPage.clickCreateAccountButton();

        softAssert.assertTrue(registerFunctions.acceptAgreement(testData),
                "Seeker agreement should be selected before continuing");
        EmailVerificationPage emailVerificationPage = new EmailVerificationPage(driver);
        softAssert.assertEquals(emailVerificationPage.getVerificationButtonText(),
                testData.getVerificationButton(),
                "Email verification button label should match the expected value");
        registerFunctions.verifyEmailAndCode(
                testData.getVerificationCode()
        );
    }

    //2.Both account creation end to end flow
    @Test(description = "REG-002", dataProvider = "commonDataProvider",priority = 2)
    public void verifyCreateAccountForBothEndToEndFlow(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        BothRegisterPage bothRegisterPage = new BothRegisterPage(driver);
        softAssert.assertEquals(bothRegisterPage.getBothCreateAccountButtonText(), testData.getBothCreateAccountButton(),
                "Create account button label should match the expected value");


        bothRegisterPage.typeBothRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        bothRegisterPage.typeBothRegisterPassword(testData.getBothRegisterPassword());
        bothRegisterPage.typeBothDisplayName(testData.getBothDisplayName());
        bothRegisterPage.selectRegisteringAs(testData.getBothRole());
        bothRegisterPage.selectBothSpecialCategory(testData.getBothSpecialCategory());
        bothRegisterPage.selectBothSubCategory(testData.getBothSubCategory());
        bothRegisterPage.typeBothExperience(testData.getBothExperiencedYears());
        bothRegisterPage.typeBothHourlyRate(testData.getBothHourlyRate());
        bothRegisterPage.typeBothPrimaryWorkArea(testData.getBothPrimaryWorkArea());
        bothRegisterPage.typeBothPreferredArea(testData.getBothPreferredArea());
        bothRegisterPage.selectBothRateCurrency(testData.getBothRateCurrency());
        bothRegisterPage.typeBothServiceRadius(testData.getBothServiceRadius());
        if (testData.isBothUseMyLocation()) {
            bothRegisterPage.clickBothUseMyLocation();
        }
        if (testData.isBothClearPin()) {
            bothRegisterPage.clickBothClearPin();
        }
        if (testData.isBothServiceLocationPin()) {
            bothRegisterPage.clickBothServiceLocationPin();
        }
        bothRegisterPage.typeBothCity(testData.getBothCity());
        //bothRegisterPage.typeBothCountry(testData.getBothCountry());
        bothRegisterPage.typeBothBio(testData.getBothBio());
        bothRegisterPage.clickBothCreateAccountButton();

        softAssert.assertTrue(registerFunctions.acceptAgreement(testData),
                "Both agreement should be selected before continuing");
        EmailVerificationPage emailVerificationPage = new EmailVerificationPage(driver);
        softAssert.assertEquals(emailVerificationPage.getVerificationButtonText(),
                testData.getVerificationButton(),
                "Email verification button label should match the expected value");
        registerFunctions.verifyEmailAndCode(
                testData.getVerificationCode()
        );
    }

    //3.Verify the Email is mandatory for seeker account
    @Test(description = "REG-003", dataProvider = "commonDataProvider", priority = 3)
    public void validateSeekerEmailIsMandatory(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        SeekerRegisterPage seekerRegisterPage = new SeekerRegisterPage(driver);
        softAssert.assertEquals(seekerRegisterPage.getCreateAccountButtonText(), testData.getCreateAccountButton(),
                "Create account button label should match the expected value");

        seekerRegisterPage.typeRegisterPassword(testData.getRegisterPassword());
        seekerRegisterPage.typeDisplayName(testData.getDisplayName());
        seekerRegisterPage.selectRegisteringAs(testData.getRegisteringAs());
        seekerRegisterPage.typeBornCity(testData.getBornCity());
        seekerRegisterPage.typeDetailsBio(testData.getDetailsBio());
        seekerRegisterPage.clickCreateAccountButton();

        String validationMessage = seekerRegisterPage.waitForEmailValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing seeker email should show a browser email validation message");
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "Missing seeker email should keep the user on the registration form");
        Assert.assertFalse(seekerRegisterPage.isVerificationStepDisplayed(),
                "Missing seeker email must not proceed to email verification");
    }

    //4.Verify the password is mandatory for seeker account
    @Test(description = "REG-004", dataProvider = "commonDataProvider", priority = 4)
    public void validateSeekerPasswordIsMandatory(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        SeekerRegisterPage seekerRegisterPage = new SeekerRegisterPage(driver);
        seekerRegisterPage.typeRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        seekerRegisterPage.typeDisplayName(testData.getDisplayName());
        seekerRegisterPage.selectRegisteringAs(testData.getRegisteringAs());
        seekerRegisterPage.typeBornCity(testData.getBornCity());
        seekerRegisterPage.typeDetailsBio(testData.getDetailsBio());
        seekerRegisterPage.clickCreateAccountButton();

        String validationMessage = seekerRegisterPage.waitForPasswordValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing seeker password should show the password requirement message");
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "Missing seeker password should keep the user on the registration form");
        Assert.assertFalse(seekerRegisterPage.isVerificationStepDisplayed(),
                "Missing seeker password must not proceed to email verification");
    }

    //5.Duplicate Email verification for seeker account
    @Test(description = "REG-005", dataProvider = "commonDataProvider", priority = 5)
    public void validateSeekerAccDuplicateEmail(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        SeekerRegisterPage seekerRegisterPage = new SeekerRegisterPage(driver);
        seekerRegisterPage.typeRegisterEmail(testData.getRegisterEmail());
        seekerRegisterPage.typeRegisterPassword(testData.getRegisterPassword());
        seekerRegisterPage.typeDisplayName(testData.getDisplayName());
        seekerRegisterPage.selectRegisteringAs(testData.getRegisteringAs());
        seekerRegisterPage.typeBornCity(testData.getBornCity());
        seekerRegisterPage.typeDetailsBio(testData.getDetailsBio());
        seekerRegisterPage.clickCreateAccountButton();

        Assert.assertTrue(seekerRegisterPage.waitForRegistrationOutcome(),
                "Registration should show an error, agreement, or verification outcome");

        if (seekerRegisterPage.isRegistrationAgreementDisplayed()) {
            Assert.assertTrue(registerFunctions.acceptAgreement(testData),
                    "Seeker agreement should be selected before duplicate-email validation");
            Assert.assertTrue(seekerRegisterPage.waitForRegistrationOutcome(),
                    "Accepting the agreement should produce a registration result");
        }

        Assert.assertTrue(seekerRegisterPage.isRegistrationErrorDisplayed(),
                "A previously registered seeker email should be rejected after agreement submission");

        String errorMessage = seekerRegisterPage.waitForRegistrationError().toLowerCase();
        Assert.assertTrue(errorMessage.contains("email") || errorMessage.contains("already"),
                "Registered seeker email should show a duplicate email error; found: " + errorMessage);
        Assert.assertTrue(seekerRegisterPage.isRegistrationFormDisplayed(),
                "Duplicate email should keep the user on the registration form");
        Assert.assertFalse(seekerRegisterPage.isVerificationStepDisplayed(),
                "Duplicate email must not proceed to email verification");
        Assert.assertFalse(seekerRegisterPage.isRegistrationAgreementDisplayed(),
                "Duplicate email must not open the registration agreement");
    }

    //6.Verify the Email is mandatory for Both account
    @Test(description = "REG-006", dataProvider = "commonDataProvider", priority = 6)
    public void validateBothAccEmailIsMandatory(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        BothRegisterPage bothRegisterPage = new BothRegisterPage(driver);
        softAssert.assertEquals(bothRegisterPage.getBothCreateAccountButtonText(), testData.getBothCreateAccountButton(),
                "Create account button label should match the expected value");

        bothRegisterPage.typeBothRegisterPassword(testData.getBothRegisterPassword());
        bothRegisterPage.typeBothDisplayName(testData.getBothDisplayName());
        bothRegisterPage.selectRegisteringAs(testData.getBothRole());
        bothRegisterPage.selectBothSpecialCategory(testData.getBothSpecialCategory());
        bothRegisterPage.selectBothSubCategory(testData.getBothSubCategory());
        bothRegisterPage.typeBothExperience(testData.getBothExperiencedYears());
        bothRegisterPage.typeBothHourlyRate(testData.getBothHourlyRate());
        bothRegisterPage.typeBothPrimaryWorkArea(testData.getBothPrimaryWorkArea());
        bothRegisterPage.typeBothPreferredArea(testData.getBothPreferredArea());
        bothRegisterPage.selectBothRateCurrency(testData.getBothRateCurrency());
        bothRegisterPage.typeBothServiceRadius(testData.getBothServiceRadius());
        if (testData.isBothUseMyLocation()) {
            bothRegisterPage.clickBothUseMyLocation();
        }
        if (testData.isBothClearPin()) {
            bothRegisterPage.clickBothClearPin();
        }
        if (testData.isBothServiceLocationPin()) {
            bothRegisterPage.clickBothServiceLocationPin();
        }
        bothRegisterPage.typeBothCity(testData.getBothCity());
        //bothRegisterPage.typeBothCountry(testData.getBothCountry());
        bothRegisterPage.typeBothBio(testData.getBothBio());
        bothRegisterPage.clickBothCreateAccountButton();

        String validationMessage = bothRegisterPage.waitForEmailValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing Both email should show a browser email validation message");
        Assert.assertTrue(bothRegisterPage.isRegistrationFormDisplayed(),
                "Missing Both email should keep the user on the registration form");
        Assert.assertFalse(bothRegisterPage.isVerificationStepDisplayed(),
                "Missing Both email must not proceed to email verification");
    }

    //7.Verify the password is mandatory for both account
    @Test(description = "REG-007", dataProvider = "commonDataProvider", priority = 7)
    public void validateBothAccPasswordIsMandatory(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        BothRegisterPage bothRegisterPage = new BothRegisterPage(driver);
        bothRegisterPage.typeBothRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        bothRegisterPage.typeBothDisplayName(testData.getBothDisplayName());
        bothRegisterPage.selectRegisteringAs(testData.getBothRole());
        bothRegisterPage.selectBothSpecialCategory(testData.getBothSpecialCategory());
        bothRegisterPage.selectBothSubCategory(testData.getBothSubCategory());
        bothRegisterPage.typeBothExperience(testData.getBothExperiencedYears());
        bothRegisterPage.typeBothHourlyRate(testData.getBothHourlyRate());
        bothRegisterPage.typeBothPrimaryWorkArea(testData.getBothPrimaryWorkArea());
        bothRegisterPage.typeBothPreferredArea(testData.getBothPreferredArea());
        bothRegisterPage.selectBothRateCurrency(testData.getBothRateCurrency());
        bothRegisterPage.typeBothServiceRadius(testData.getBothServiceRadius());
        if (testData.isBothUseMyLocation()) {
            bothRegisterPage.clickBothUseMyLocation();
        }
        if (testData.isBothClearPin()) {
            bothRegisterPage.clickBothClearPin();
        }
        if (testData.isBothServiceLocationPin()) {
            bothRegisterPage.clickBothServiceLocationPin();
        }
        bothRegisterPage.typeBothCity(testData.getBothCity());
        bothRegisterPage.typeBothBio(testData.getBothBio());
        bothRegisterPage.clickBothCreateAccountButton();

        String validationMessage = bothRegisterPage.waitForPasswordValidationMessage();
        Assert.assertTrue(validationMessage != null && !validationMessage.isBlank(),
                "Missing Both password should show the password requirement message");
        Assert.assertTrue(bothRegisterPage.isRegistrationFormDisplayed(),
                "Missing Both password should keep the user on the registration form");
        Assert.assertFalse(bothRegisterPage.isVerificationStepDisplayed(),
                "Missing Both password must not proceed to email verification");
    }

    //8. Duplicate email validation for a Both account
    @Test(description = "REG-008", dataProvider = "commonDataProvider", priority = 8)
    public void validateBothAccDuplicateEmail(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        BothRegisterPage bothRegisterPage = new BothRegisterPage(driver);
        bothRegisterPage.typeBothRegisterEmail(testData.getBothRegisterEmail());
        bothRegisterPage.typeBothRegisterPassword(testData.getBothRegisterPassword());
        bothRegisterPage.typeBothDisplayName(testData.getBothDisplayName());
        bothRegisterPage.selectRegisteringAs(testData.getBothRole());
        bothRegisterPage.selectBothSpecialCategory(testData.getBothSpecialCategory());
        bothRegisterPage.selectBothSubCategory(testData.getBothSubCategory());
        bothRegisterPage.typeBothExperience(testData.getBothExperiencedYears());
        bothRegisterPage.typeBothHourlyRate(testData.getBothHourlyRate());
        bothRegisterPage.typeBothPrimaryWorkArea(testData.getBothPrimaryWorkArea());
        bothRegisterPage.typeBothPreferredArea(testData.getBothPreferredArea());
        bothRegisterPage.selectBothRateCurrency(testData.getBothRateCurrency());
        bothRegisterPage.typeBothServiceRadius(testData.getBothServiceRadius());
        if (testData.isBothUseMyLocation()) {
            bothRegisterPage.clickBothUseMyLocation();
        }
        if (testData.isBothClearPin()) {
            bothRegisterPage.clickBothClearPin();
        }
        if (testData.isBothServiceLocationPin()) {
            bothRegisterPage.clickBothServiceLocationPin();
        }
        bothRegisterPage.typeBothCity(testData.getBothCity());
        bothRegisterPage.typeBothBio(testData.getBothBio());
        bothRegisterPage.clickBothCreateAccountButton();

        Assert.assertTrue(bothRegisterPage.waitForRegistrationOutcome(),
                "Registration should show an error, agreement, or verification outcome");

        if (bothRegisterPage.isRegistrationAgreementDisplayed()) {
            Assert.assertTrue(registerFunctions.acceptAgreement(testData),
                    "Both agreements should be selected before duplicate-email validation");
            Assert.assertTrue(bothRegisterPage.waitForRegistrationOutcome(),
                    "Accepting the agreement should produce a registration result");
        }

        Assert.assertTrue(bothRegisterPage.isRegistrationErrorDisplayed(),
                "A previously registered email should be rejected for a Both account");

        String errorMessage = bothRegisterPage.waitForRegistrationError().toLowerCase();
        Assert.assertTrue(errorMessage.contains("email") || errorMessage.contains("already"),
                "Registered email should show a duplicate email error; found: " + errorMessage);
        Assert.assertTrue(bothRegisterPage.isRegistrationFormDisplayed(),
                "Duplicate email should keep the user on the registration form");
        Assert.assertFalse(bothRegisterPage.isVerificationStepDisplayed(),
                "Duplicate email must not proceed to email verification");
        Assert.assertFalse(bothRegisterPage.isRegistrationAgreementDisplayed(),
                "Duplicate email must not open the registration agreement");
    }
}
