package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.RegistrationPage;
import org.openqa.selenium.WebDriver;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Collects the steps used to submit Seeker and Both registration forms.
 * The page object performs individual browser actions; this class arranges them into workflows.
 */
public class RegisterFunctions {

    // One page object handles the shared fields and role-specific fields on the registration page.
    private final RegistrationPage registrationPage;

    /**
     * Creates the registration page helper for the browser controlled by Selenium.
     *
     * @param driver the current browser session
     */
    public RegisterFunctions(WebDriver driver) {
        // Keep the page object so every workflow below can interact with the same browser.
        this.registrationPage = new RegistrationPage(driver);
    }

    /**
     * Fills and submits the Seeker form when no profile picture is needed.
     *
     * <p>This overload delegates to the version that supports an optional profile image,
     * passing {@code null} to indicate that no image should be uploaded.</p>
     *
     * @param registerEmail email for the new account; blank values are left empty for validation tests
     * @param registerPassword password for the new account; blank values are left empty for validation tests
     * @param displayName name displayed on the user's profile
     * @param registeringAs role selected on the form, normally Seeker
     * @param bornCity city entered in the profile
     * @param detailsBio profile biography
     */
    public void createAccountforSeeker(String registerEmail,
                                       String registerPassword,
                                       String displayName,
                                       String registeringAs,
                                       String bornCity,
                                       String detailsBio) {
        // Reuse the full workflow and explicitly skip its optional image-upload step.
        createAccountforSeeker(registerEmail, registerPassword, displayName, registeringAs, bornCity, detailsBio, null);
    }

    /**
     * Fills in and submits the Seeker form, optionally uploading a profile image.
     * A blank email or password is not typed, allowing required-field validation to be tested.
     * Agreement and email verification are handled by separate methods.
     *
     * @param registerEmail email for the new account
     * @param registerPassword password for the new account
     * @param displayName name displayed on the user's profile
     * @param registeringAs role selected on the form
     * @param bornCity city entered in the profile
     * @param detailsBio profile biography
     * @param profileImage image path to upload, or blank/null to skip image upload
     */
    public void createAccountforSeeker(String registerEmail,
                                       String registerPassword,
                                       String displayName,
                                       String registeringAs,
                                       String bornCity,
                                       String detailsBio,
                                       String profileImage) {
        // Only type the email when one was supplied; otherwise leave the field empty for validation.
        if (registerEmail != null && !registerEmail.isBlank()) {
            registrationPage.typeRegisterEmail(registerEmail);
        }
        // Only type the password when one was supplied; otherwise leave it empty for validation.
        if (registerPassword != null && !registerPassword.isBlank()) {
            registrationPage.typeRegisterPassword(registerPassword);
        }
        // Add the name that will appear on the user's profile.
        registrationPage.typeDisplayName(displayName);
        // Select the requested role; the page object rejects unsupported roles.
        registrationPage.selectRegisteringAs(registeringAs);
        // Fill in the Seeker location and biography details.
        registrationPage.typeBornCity(bornCity);
        registrationPage.typeDetailsBio(detailsBio);
        // Upload and crop a profile picture only when a path was configured.
        if (profileImage != null && !profileImage.isBlank()) {
            registrationPage.chooseProfilePicture(profileImage);
        }
        // Submit the completed form to continue registration.
        registrationPage.clickCreateAccountButton();
    }

    /**
     * Selects the required registration agreements and continues when configured to do so.
     *
     * @param testData agreement settings and selected account role from the test data
     * @return {@code true} when the agreements required for the selected role are checked
     */
    public boolean acceptAgreement(TestData testData) {
        // Wait until the agreement prompt is available before reading or clicking its controls.
        registrationPage.waitForAgreementPopup();
        // Both accounts require an extra professional agreement in addition to the general terms.
        boolean bothRole = "both".equalsIgnoreCase(testData.getBothRole());

        // Select general terms only if requested by the test and not already checked.
        if (testData.isSelectTermsCheckbox() && !registrationPage.isAgreementSelected()) {
            registrationPage.selectAgreementCheckbox();
        }

        // For Both accounts, also select professional terms when requested and not already checked.
        if (bothRole && testData.isSelectTermsCheckbox()
                && !registrationPage.isProfessionalAgreementSelected()) {
            registrationPage.selectProfessionalAgreementCheckbox();
        }

        // Verify all terms required for this role are selected before attempting to continue.
        boolean agreementSelected = registrationPage.isAgreementSelected()
                && (!bothRole || registrationPage.isProfessionalAgreementSelected());
        // Some tests only inspect checkbox state, so click Continue only when their data requests it.
        if (testData.isClickAgreeButton()) {
            // Fail explicitly rather than continuing with missing required consent.
            if (!agreementSelected) {
                throw new IllegalStateException(
                        "Cannot continue without selecting all required registration agreements");
            }
            // Confirm the selected terms and move to the next registration step.
            registrationPage.clickAgreementButton();
        }

        // Return the checked-state result so the test can assert that agreements were selected.
        return agreementSelected;
    }

    /**
     * Enters and submits the one-time code on the email verification step.
     *
     * @param verifyCode code displayed or configured for the verification scenario
     */
    public void verifyEmailAndCode(String verifyCode) {
        // Enter the verification code into the form.
        registrationPage.typeVerificationCode(verifyCode);
        // Submit the code to finish verification.
        registrationPage.clickOnVerificationButton();
    }

    /**
     * Fills and submits the Both form without uploading a profile picture.
     *
     * @param bothRegisterEmail email for the new account
     * @param bothRegisterPassword password for the new account
     * @param bothDisplayName name displayed on the user's profile
     * @param bothRole role selected on the form
     * @param bothSpecialCategory professional category
     * @param bothSubCategory professional sub-category
     * @param bothExperiencedYears years of professional experience
     * @param bothHourlyRate requested hourly rate
     * @param bothPrimaryWorkArea main service area
     * @param bothPreferredAreas additional preferred service areas
     * @param bothRateCurrency currency used for the hourly rate
     * @param bothServiceRadius maximum service distance
     * @param bothServiceLocationPin whether to set the service-location pin
     * @param bothUseMyLocation whether to use the browser's current location
     * @param bothClearPin whether to clear an existing service-location pin
     * @param bothCity city entered in the profile
     * @param bothBio profile biography
     */
    public void createAccountforBoth(String bothRegisterEmail,
                                     String bothRegisterPassword,
                                     String bothDisplayName,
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
                                     String bothBio) {
        // Reuse the full version and explicitly omit the optional profile image.
        createAccountforBoth(
                bothRegisterEmail,
                bothRegisterPassword,
                bothDisplayName,
                bothRole,
                bothSpecialCategory,
                bothSubCategory,
                bothExperiencedYears,
                bothHourlyRate,
                bothPrimaryWorkArea,
                bothPreferredAreas,
                bothRateCurrency,
                bothServiceRadius,
                bothServiceLocationPin,
                bothUseMyLocation,
                bothClearPin,
                bothCity,
                bothBio,
                null
        );
    }

    /**
     * Fills and submits the Both form, optionally uploading a profile picture.
     * Blank email and password values are left untouched for required-field validation tests.
     *
     * @param bothRegisterEmail email for the new account
     * @param bothRegisterPassword password for the new account
     * @param bothDisplayName name displayed on the user's profile
     * @param bothRole role selected on the form
     * @param bothSpecialCategory professional category
     * @param bothSubCategory professional sub-category
     * @param bothExperiencedYears years of professional experience
     * @param bothHourlyRate requested hourly rate
     * @param bothPrimaryWorkArea main service area
     * @param bothPreferredAreas additional preferred service areas
     * @param bothRateCurrency currency used for the hourly rate
     * @param bothServiceRadius maximum service distance
     * @param bothServiceLocationPin whether to set the service-location pin
     * @param bothUseMyLocation whether to use the browser's current location
     * @param bothClearPin whether to clear an existing service-location pin
     * @param bothCity city entered in the profile
     * @param bothBio profile biography
     * @param profileImage image path to upload, or blank/null to skip image upload
     */
    public void createAccountforBoth(String bothRegisterEmail,
                                     String bothRegisterPassword,
                                     String bothDisplayName,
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
                                     String bothBio,
                                     String profileImage) {
        // Enter account email only when supplied; null/blank values remain available to validation tests.
        if (bothRegisterEmail != null && !bothRegisterEmail.isBlank()) {
            registrationPage.typeBothRegisterEmail(bothRegisterEmail);
        }
        // Enter account password only when supplied; null/blank values remain available to validation tests.
        if (bothRegisterPassword != null && !bothRegisterPassword.isBlank()) {
            registrationPage.typeBothRegisterPassword(bothRegisterPassword);
        }
        // Fill the profile name and choose the requested registration role.
        registrationPage.typeBothDisplayName(bothDisplayName);
        registrationPage.selectRegisteringAs(bothRole);
        // Select professional category options and enter experience/rate details.
        registrationPage.selectBothSpecialCategory(bothSpecialCategory);
        registrationPage.selectBothSubCategory(bothSubCategory);
        registrationPage.typeBothExperience(bothExperiencedYears);
        registrationPage.typeBothHourlyRate(bothHourlyRate);
        // Enter the main and additional locations where services are offered.
        registrationPage.typeBothPrimaryWorkArea(bothPrimaryWorkArea);
        registrationPage.typeBothPreferredArea(bothPreferredAreas);
        // Set the billing currency and the maximum distance for service.
        registrationPage.selectBothRateCurrency(bothRateCurrency);
        registrationPage.typeBothServiceRadius(bothServiceRadius);

        // Use the browser's current location only when this scenario requests it.
        if (bothUseMyLocation) {
            registrationPage.clickBothUseMyLocation();
        }
        // Clear any existing map marker only when requested.
        if (bothClearPin) {
            registrationPage.clickBothClearPin();
        }
        // Set the service-location pin only when requested.
        if (bothServiceLocationPin) {
            registrationPage.clickBothServiceLocationPin();
        }

        // Enter the profile city and biography.
        registrationPage.typeBothCity(bothCity);
        registrationPage.typeBothBio(bothBio);
        // Upload and crop a profile picture only when an image path was configured.
        if (profileImage != null && !profileImage.isBlank()) {
            registrationPage.chooseProfilePicture(profileImage);
        }
        // Submit the Both form to continue with agreement and verification.
        registrationPage.clickBothCreateAccountButton();
    }

    /**
     * Creates a new-looking email address for a registration test run.
     *
     * @return an address made from the current timestamp
     */
    public static String generateEmailWithTimestamp() {
        // Format the current date and time down to milliseconds to reduce address collisions.
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        // Return the timestamp as part of an email-shaped string for form input.
        return "user" + timestamp + "@gmail.com";
    }
}
