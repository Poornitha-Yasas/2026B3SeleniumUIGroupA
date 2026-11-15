package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.RegisterFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.BothRegisterPage;
import com.ineedtofindsomeonefor.ui.pages.EmailVerificationPage;
import com.ineedtofindsomeonefor.ui.pages.SeekerRegisterPage;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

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

    @Test(description = "REG-001", dataProvider = "commonDataProvider")
    public void verifyCreateAccountForSeeker(TestData testData) {
        navigationFunctions.navigateToRegisterPage();
        SeekerRegisterPage seekerRegisterPage = new SeekerRegisterPage(driver);
        softAssert.assertEquals(seekerRegisterPage.getCreateAccountButtonText(), testData.getCreateAccountButton(),
                "Create account button label should match the expected value");

        seekerRegisterPage.typeRegisterEmail(RegisterFunctions.generateEmailWithTimestamp());
        seekerRegisterPage.typeRegisterPassword(testData.getRegisterPassword());
        seekerRegisterPage.typeDisplayName(testData.getDisplayName());
        seekerRegisterPage.selectRegisteringAs(testData.getRegisteringAs());
        seekerRegisterPage.typeBornCity(testData.getBornCity());
        //seekerRegisterPage.typeBornCountry(testData.getBornCountry());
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

    @Test(description = "REG-002", dataProvider = "commonDataProvider")
    public void verifyCreateAccountForBoth(TestData testData) {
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
}
