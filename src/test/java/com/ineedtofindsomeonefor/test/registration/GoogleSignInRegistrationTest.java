package com.ineedtofindsomeonefor.test.registration;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.RegistrationPage;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;

/**
 * Covers Google authentication reached through Sign in → Create Account → Continue with Google.
 * Test-account credentials are resolved from JVM properties or environment variables whose names
 * are referenced by the registration test data. The first-time account must be new to the app.
 */
@Epic("INeedToFindSomeoneFor")
@Feature("Registration with Google")
public class GoogleSignInRegistrationTest extends RegistrationBaseTest {
    private static final String APP_URL = "https://test.ineedtofindsomeonefor.com/";
    private static final String REGISTRATION_TEST_DATA = "TestData/Registration/register.json";

    private NavigationFunctions navigationFunctions;
    private RegistrationPage googleSignInPage;

    @BeforeClass
    public void initializeGoogleSignIn() {
        navigationFunctions = new NavigationFunctions(driver);
        googleSignInPage = new RegistrationPage(driver);
    }

    @BeforeMethod
    public void resetAppSession() {
        closeExtraWindows();
        driver.get(APP_URL);
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.removeItem('authToken');"
                        + "localStorage.removeItem('authRole');"
                        + "window.dispatchEvent(new Event('auth-changed'));"
        );
        navigationFunctions.navigateToSignInPage();
    }

    @Test(description = "Google-001 - First-Time Google User")
    public void firstTimeGoogleUserCanCreateAnAppAccount() {
        TestData testData = googleTestData("Google-001");
        String appWindow = startGoogleLogin(
                requiredCredential(testData.getGoogleEmailProperty()),
                requiredCredential(testData.getGooglePasswordProperty())
        );

        googleSignInPage.finishGoogleFlow(appWindow);
        Assert.assertTrue(googleSignInPage.isAuthenticatedInAppWindow(),
                "A first-time Google user should be able to create an app account");
    }

    @Test(description = "Google-002 - Google Login - Existing Account")
    public void existingGoogleAccountCanSignInFromRegistration() {
        TestData testData = googleTestData("Google-002");
        String appWindow = startGoogleLogin(
                requiredCredential(testData.getGoogleEmailProperty()),
                requiredCredential(testData.getGooglePasswordProperty())
        );
        googleSignInPage.finishGoogleFlow(appWindow);
        Assert.assertTrue(googleSignInPage.isAuthenticatedInAppWindow(),
                "The existing Google account should sign in to the app");
    }

    @Test(description = "Google-003 - Close Popup Mid Flow")
    public void closingGooglePopupMidFlowKeepsRegistrationPageOpen() {
        String appWindow = openRegistrationGooglePopup();
        String popupWindow = driver.getWindowHandle();
        Assert.assertNotEquals(popupWindow, appWindow,
                "Google sign-in should open in a separate popup");

        driver.close();
        driver.switchTo().window(appWindow);

        Assert.assertTrue(driver.getCurrentUrl() != null
                        && driver.getCurrentUrl().contains("/register"),
                "Closing the Google popup should return to the registration page");
        Assert.assertFalse(googleSignInPage.isAuthenticatedInAppWindow(),
                "Closing the popup before completing sign-in should not authenticate the user");
    }

    private String openRegistrationGooglePopup() {
        String appWindow = googleSignInPage.openGooglePopupFromSignIn();
        Assert.assertTrue(driver.getWindowHandles().contains(appWindow),
                "The original app window should remain open during Google sign-in");
        return appWindow;
    }

    private String startGoogleLogin(String email, String password) {
        String appWindow = openRegistrationGooglePopup();
        googleSignInPage.enterCredentials(email, password, appWindow);
        String googleError = googleSignInPage.getGoogleErrorSummary();
        Assert.assertNull(googleError, "Google sign-in failed: " + googleError
                + " Check the dedicated test account and OAuth authorization.");
        if (googleSignInPage.isConsentDisplayed()) {
            googleSignInPage.approveConsent();
        }
        return appWindow;
    }

    private String requiredCredential(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Google credential property name must be configured in test data");
        }
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            value = System.getenv(name);
        }
        if (value == null || value.isBlank()) {
            throw new SkipException("Configure " + name
                    + " as a JVM property or environment variable");
        }
        return value.trim();
    }

    private TestData googleTestData(String testCaseId) {
        return JsonHandler.getTestDataListById(REGISTRATION_TEST_DATA, testCaseId).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No Google test data is configured for test case: " + testCaseId));
    }

    private void closeExtraWindows() {
        ArrayList<String> handles = new ArrayList<>(driver.getWindowHandles());
        if (handles.isEmpty()) {
            return;
        }
        String appWindow = handles.getFirst();
        for (String handle : handles) {
            driver.switchTo().window(handle);
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl != null && currentUrl.startsWith(APP_URL)) {
                appWindow = handle;
                break;
            }
        }
        for (String handle : handles) {
            if (!handle.equals(appWindow)) {
                driver.switchTo().window(handle);
                driver.close();
            }
        }
        driver.switchTo().window(appWindow);
    }
}
