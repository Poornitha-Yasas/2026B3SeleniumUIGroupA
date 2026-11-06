package com.ineedtofindsomeonefor.test.myprofile;

import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.MyProfilePage;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;
import org.openqa.selenium.JavascriptExecutor;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Pattern;

public class MyProfileTest extends MyProfileBaseTest {

    @Test(description = "TC_001", dataProvider = "commonDataProvider")
    public void verifyUserCanUpdateProfileWithValidData(TestData testData) {
        MyProfilePage profile = myProfileFunctions.updateSeekerProfile(testData);

        softAssert.assertEquals(profile.getUpdateMessage(), testData.getProfileUpdateMessage(),
                "Profile update confirmation mismatch");
        String savedPictureUrl = profile.getProfilePictureUrl();
        softAssert.assertFalse(savedPictureUrl.startsWith("blob:"),
                "The profile picture should be uploaded, not only previewed locally");

        profile.reload();

        softAssert.assertEquals(profile.getRole(), testData.getRole(), "Role was not saved");
        softAssert.assertEquals(profile.getDisplayName(), testData.getDisplayName(), "Display name was not saved");
        softAssert.assertEquals(profile.getGender(), testData.getGender(), "Gender was not saved");
        softAssert.assertEquals(profile.getCountryCode(), testData.getCountryCode(), "Country code was not saved");
        softAssert.assertEquals(profile.getCity(), testData.getCity(), "City was not saved");
        softAssert.assertEquals(profile.getBio(), testData.getBio(), "Bio was not saved");
        softAssert.assertEquals(profile.getProfilePictureUrl(), savedPictureUrl, "Profile picture was not saved");
        softAssert.assertTrue(profile.isProfilePictureLoaded(), "Saved profile picture should load successfully");
        setPassReason("Profile details and photo were saved and retained after refreshing the page.");
    }

    @Test(description = "TC_002", dataProvider = "commonDataProvider")
    public void verifyEmailFieldCannotBeEdited(TestData testData) {
        myProfilePage.selectRole(testData.getRole());
        String originalEmail = myProfilePage.getEmail();

        Assert.assertNotNull(originalEmail, "The signed-in account should have an email value");
        Assert.assertFalse(originalEmail.isBlank(), "The signed-in account email should not be blank");
        Assert.assertNotEquals(testData.getEmailEditAttempt(), originalEmail,
                "emailEditAttempt must differ from the account email to test editing");
        softAssert.assertTrue(myProfilePage.isEmailReadOnlyOrDisabled(),
                "Email field should be read-only or disabled");

        myProfilePage.attemptToEditEmail(testData.getEmailEditAttempt());

        softAssert.assertEquals(myProfilePage.getEmail(), originalEmail,
                "Typing or deleting should not change the email field");

        myProfilePage.reload();

        softAssert.assertEquals(myProfilePage.getEmail(), originalEmail,
                "The account email should remain unchanged after reloading");
        softAssert.assertTrue(myProfilePage.isEmailReadOnlyOrDisabled(),
                "Email field should remain read-only or disabled after reloading");
        setPassReason("Email remained read-only or disabled and unchanged after attempted editing and refresh.");
    }

    @Test(description = "TC_003", dataProvider = "commonDataProvider")
    public void verifyUploadingValidProfilePicture(TestData testData) {
        myProfilePage.selectRole(testData.getRole());
        myProfilePage.chooseProfilePicture(testData.getProfileImage());

        String previewUrl = myProfilePage.getProfilePictureUrl();
        softAssert.assertTrue(previewUrl.startsWith("blob:"),
                "Choosing and cropping the file should update the local photo preview");
        softAssert.assertTrue(myProfilePage.isProfilePictureLoaded(),
                "The selected photo preview should load successfully");

        myProfilePage.uploadProfilePicture(testData.getProfileUpdateMessage());

        softAssert.assertEquals(myProfilePage.getUpdateMessage(), testData.getProfileUpdateMessage(),
                "Photo upload confirmation mismatch");
        String uploadedPictureUrl = myProfilePage.getProfilePictureUrl();
        softAssert.assertFalse(uploadedPictureUrl.isBlank(), "The uploaded photo should have a URL");
        softAssert.assertFalse(uploadedPictureUrl.startsWith("blob:"),
                "Uploading should replace the local preview with the saved photo");
        softAssert.assertNotEquals(uploadedPictureUrl, previewUrl,
                "Uploading should update the photo preview source");
        softAssert.assertTrue(myProfilePage.isProfilePictureLoaded(),
                "The uploaded photo should display successfully");

        myProfilePage.reload();

        softAssert.assertEquals(myProfilePage.getProfilePictureUrl(), uploadedPictureUrl,
                "The uploaded photo should persist without clicking Save Changes");
        softAssert.assertTrue(myProfilePage.isProfilePictureLoaded(),
                "The uploaded photo should load after reloading the page");
        setPassReason("The valid profile photo uploaded, displayed correctly, and remained saved after refresh.");
    }

    @Test(description = "TC_004", dataProvider = "commonDataProvider")
    public void verifyOversizedProfilePictureIsRejected(TestData testData) throws IOException {
        Path image = Path.of(testData.getProfileImage()).toAbsolutePath().normalize();
        if (testData.isGenerateOversizedImage()) {
            createOversizedImageIfMissing(image);
        }
        Assert.assertTrue(Files.isRegularFile(image), "Oversized profile image not found: " + image);
        Assert.assertTrue(Files.size(image) > 3L * 1024 * 1024,
                "TC_004 requires an image larger than 3 MB: " + image);
        Reporter.log("[TC_004] Image: " + image.getFileName() + " (" + Files.size(image) + " bytes)", true);
        Reporter.log("[TC_004] Expected: An error message indicating that the file exceeds the maximum size of 3 MB.", true);
        // Check image metadata without allocating a full bitmap for very large files.
        try (ImageInputStream imageInput = ImageIO.createImageInputStream(image.toFile())) {
            Assert.assertNotNull(imageInput, "Unable to read TC_004 image: " + image);
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            Assert.assertTrue(readers.hasNext(),
                    "TC_004 requires a valid image so rejection tests file size rather than file format");
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput);
                Assert.assertTrue(reader.getWidth(0) > 0 && reader.getHeight(0) > 0,
                        "TC_004 image dimensions should be valid");
            } finally {
                reader.dispose();
            }
        }

        myProfilePage.selectRole(testData.getRole());
        String originalPictureUrl = myProfilePage.getProfilePictureUrlIfPresent();
        String uploadResult = myProfilePage.attemptToUploadProfilePicture(image.toString());
        boolean fileSizeErrorDisplayed = myProfilePage.isProfilePictureErrorDisplayed()
                && Pattern.compile(testData.getProfileImageSizeErrorPattern()).matcher(uploadResult).find();
        String pictureAfterUpload = myProfilePage.getProfilePictureUrlIfPresent();

        Reporter.log("[TC_004] Actual upload message: " + uploadResult, true);
        Reporter.log("[TC_004] File-size-limit error displayed: " + fileSizeErrorDisplayed, true);
        Reporter.log("[TC_004] Local image preview shown after upload: "
                + (pictureAfterUpload != null && pictureAfterUpload.startsWith("blob:")), true);

        myProfilePage.reload();
        boolean originalPhotoRetained = Objects.equals(
                myProfilePage.getProfilePictureUrlIfPresent(), originalPictureUrl);
        Reporter.log("[TC_004] Original profile photo retained after refresh: " + originalPhotoRetained, true);

        String missingSizeErrorReason = "No error message indicating that the file exceeds"
                + " the maximum size limit (3 MB) was displayed. Actual upload message: " + uploadResult
                + ". Original profile photo retained after refresh: " + originalPhotoRetained;
        Assert.assertTrue(fileSizeErrorDisplayed, missingSizeErrorReason);

        String photoChangedReason = "The oversized image replaced the saved profile photo.";
        Assert.assertTrue(originalPhotoRetained, photoChangedReason);
        setPassReason("The oversized image triggered a size-limit error and the saved photo remained unchanged.");
    }

    @Test(description = "TC_005", dataProvider = "commonDataProvider")
    public void verifyPdfProfilePictureIsRejected(TestData testData) throws IOException {
        Path uploadFile = Path.of(testData.getProfileImage()).toAbsolutePath().normalize();
        Assert.assertTrue(Files.isRegularFile(uploadFile), "Upload file not found: " + uploadFile);
        Assert.assertTrue(Files.size(uploadFile) > 0, "The invalid-format upload file must not be empty");
        try (ImageInputStream input = ImageIO.createImageInputStream(uploadFile.toFile())) {
            Assert.assertNotNull(input, "Unable to read upload file: " + uploadFile);
            Assert.assertFalse(ImageIO.getImageReaders(input).hasNext(),
                    "TC_005 requires a non-image file, such as a PDF or Word document");
        }
        Reporter.log("[TC_005] File: " + uploadFile.getFileName() + " (" + Files.size(uploadFile) + " bytes)", true);
        Reporter.log("[TC_005] Expected message: " + testData.getProfileImageFormatErrorMessage(), true);
        Reporter.log("[TC_005] Crop zoom: " + testData.getProfileImageCropZoom() + "; action: Use this crop", true);

        myProfilePage.selectRole(testData.getRole());
        String originalPictureUrl = myProfilePage.getProfilePictureUrlIfPresent();
        String uploadResult = myProfilePage.selectInvalidProfilePictureAndWaitForError(
                uploadFile.toString(), testData.getProfileImageCropZoom());
        boolean formatErrorDisplayed = testData.getProfileImageFormatErrorMessage().equals(uploadResult);

        Reporter.log("[TC_005] Observed result: " + uploadResult, true);
        Reporter.log("[TC_005] Invalid-file-format error displayed: " + formatErrorDisplayed, true);

        myProfilePage.reload();
        boolean originalPhotoRetained = Objects.equals(
                myProfilePage.getProfilePictureUrlIfPresent(), originalPictureUrl);
        Reporter.log("[TC_005] Original profile photo retained after refresh: " + originalPhotoRetained, true);

        String missingFormatErrorReason = "Expected the visible message '"
                + testData.getProfileImageFormatErrorMessage() + "' after choosing " + uploadFile.getFileName()
                + " and confirming the crop. Observed result: " + uploadResult;
        Assert.assertEquals(uploadResult, testData.getProfileImageFormatErrorMessage(), missingFormatErrorReason);

        String photoChangedReason = "Uploading '" + uploadFile.getFileName()
                + "' changed the saved profile photo.";
        Assert.assertTrue(originalPhotoRetained, photoChangedReason);
        setPassReason("The system displayed '" + testData.getProfileImageFormatErrorMessage()
                + "' for the uploaded file '" + uploadFile.getFileName()
                + "', and the saved profile photo remained unchanged.");
    }

    @Test(description = "TC_006", dataProvider = "commonDataProvider")
    public void verifyDisplayNameIsRequired(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Reporter.log("[TC_006] Observation delay between steps: " + stepDelayMs + " ms", true);
        Assert.assertNotNull(testData.getDisplayNameValidationMessage(),
                "Set displayNameValidationMessage in the TC_006 test data");
        Assert.assertFalse(testData.getDisplayNameValidationMessage().isBlank(),
                "The expected display-name validation message must not be blank");
        myProfilePage.selectRole(testData.getRole());
        String originalDisplayName = myProfilePage.getDisplayName();
        Assert.assertNotNull(originalDisplayName, "The account must have a saved display name for TC_006");
        Assert.assertFalse(originalDisplayName.isBlank(),
                "The account must have a saved display name for TC_006");

        // Intentional viewing pauses let the user follow this test in Chrome.
        Thread.sleep(stepDelayMs);
        myProfilePage.clearDisplayName();
        Assert.assertEquals(myProfilePage.getDisplayName(), "",
                "The Display name field must be empty before clicking Save Changes");
        Reporter.log("[TC_006] Action: Clear Display name and click Save Changes.", true);
        Reporter.log("[TC_006] Expected validation: " + testData.getDisplayNameValidationMessage(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.clickSaveChanges();
        String validationMessage = myProfilePage.getDisplayNameValidationMessage();
        boolean missingNameValidationActive = myProfilePage.isMissingDisplayNameValidationActive();
        Reporter.log("[TC_006] Actual validation: "
                + (validationMessage == null || validationMessage.isBlank() ? "<no message>" : validationMessage), true);
        Reporter.log("[TC_006] Required-field validation active on Display name: "
                + missingNameValidationActive, true);
        Thread.sleep(stepDelayMs);

        // Reload even if validation is missing, to verify the persisted value and
        // discard the unsaved blank field before the next test.
        myProfilePage.reload();
        boolean originalNameRetained = Objects.equals(myProfilePage.getDisplayName(), originalDisplayName);
        Reporter.log("[TC_006] Original display name retained after refresh: " + originalNameRetained, true);
        Thread.sleep(stepDelayMs);

        softAssert.assertEquals(validationMessage, testData.getDisplayNameValidationMessage(),
                "Clearing Display name and clicking Save Changes should show the required-field validation message");
        softAssert.assertTrue(missingNameValidationActive,
                "The browser should reject the empty Display name and focus that invalid field");
        softAssert.assertTrue(originalNameRetained,
                "Submitting an empty Display name changed the saved profile name");
        setPassReason("Leaving Display name empty displayed '" + testData.getDisplayNameValidationMessage()
                + "', and the saved display name remained unchanged after refresh.");
    }

    @Test(description = "TC_007", dataProvider = "commonDataProvider")
    public void verifyInvalidCountryCodeIsRejected(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Reporter.log("[TC_007] Observation delay between steps: " + stepDelayMs + " ms", true);
        Assert.assertNotNull(testData.getCountryCode(), "Set countryCode in the TC_007 test data");
        Assert.assertFalse(testData.getCountryCode().isBlank(), "TC_007 requires a nonblank invalid country code");
        Assert.assertFalse(testData.getCountryCode().matches("[A-Za-z]{2}"),
                "TC_007 requires an invalid country-code format, such as ABCD");
        Assert.assertNotNull(testData.getCountryCodeErrorPattern(),
                "Set countryCodeErrorPattern in the TC_007 test data");
        Assert.assertFalse(testData.getCountryCodeErrorPattern().isBlank(),
                "countryCodeErrorPattern must not be blank");
        Pattern countryCodeError = Pattern.compile(testData.getCountryCodeErrorPattern());
        myProfilePage.selectRole(testData.getRole());
        String originalCountryCode = myProfilePage.getCountryCode();

        // Intentional viewing pauses let the user follow this test in Chrome.
        Thread.sleep(stepDelayMs);
        myProfilePage.enterCountryCode(testData.getCountryCode());
        String enteredCountryCode = myProfilePage.getCountryCode();
        Assert.assertEquals(enteredCountryCode, testData.getCountryCode(),
                "The invalid country code must be entered before testing Save Changes validation");
        Reporter.log("[TC_007] Entered country code: " + enteredCountryCode, true);
        Reporter.log("[TC_007] Expected: An error indicating an invalid country-code format.", true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForCountryCodeResult();
        String formError = myProfilePage.getProfileFormErrorIfPresent();
        String nativeValidation = myProfilePage.getCountryCodeValidationMessage();
        boolean formatErrorDisplayed = (myProfilePage.isCountryCodeValidationActive()
                && nativeValidation != null && !nativeValidation.isBlank())
                || (!formError.isBlank() && countryCodeError.matcher(formError).find());
        Reporter.log("[TC_007] Actual result: " + submissionResult, true);
        Reporter.log("[TC_007] Invalid-country-code error displayed: " + formatErrorDisplayed, true);

        Thread.sleep(stepDelayMs);
        myProfilePage.reload();
        String savedCountryCode = myProfilePage.getCountryCode();
        boolean originalCodeRetained = Objects.equals(savedCountryCode, originalCountryCode);
        Reporter.log("[TC_007] Saved country code after refresh: " + savedCountryCode, true);
        Reporter.log("[TC_007] Original country code retained: " + originalCodeRetained, true);
        Thread.sleep(stepDelayMs);

        // A defective application can save the invalid input. Restore the account
        // before reporting failure so this test does not affect subsequent cases.
        if (!originalCodeRetained) {
            myProfilePage.enterCountryCode(originalCountryCode);
            myProfilePage.saveChanges(testData.getProfileUpdateMessage());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getCountryCode(), originalCountryCode,
                    "TC_007 cleanup could not restore the original country code. Actual submission result: "
                            + submissionResult);
            Reporter.log("[TC_007] Cleanup: Original country code restored.", true);
        }

        softAssert.assertTrue(formatErrorDisplayed,
                "No error indicating an invalid country-code format was displayed after submitting '"
                        + enteredCountryCode + "'. Actual result: " + submissionResult
                        + ". Saved country code after refresh: '" + savedCountryCode + "'");
        softAssert.assertTrue(originalCodeRetained,
                "The invalid country code '" + enteredCountryCode + "' changed the saved country code from '"
                        + originalCountryCode + "' to '" + savedCountryCode + "'");
        setPassReason("The invalid country code '" + enteredCountryCode + "' displayed '"
                + submissionResult + "', and the saved country code remained unchanged after refresh.");
    }

    @Test(description = "TC_008", dataProvider = "commonDataProvider")
    public void verifyInvalidCityIsRejected(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertNotNull(testData.getCity(), "Set city in the TC_008 test data");
        Assert.assertFalse(testData.getCity().isBlank(), "TC_008 requires a nonblank invalid city, such as 15000");
        Assert.assertNotNull(testData.getCityErrorPattern(), "Set cityErrorPattern in the TC_008 test data");
        Assert.assertFalse(testData.getCityErrorPattern().isBlank(), "cityErrorPattern must not be blank");
        Pattern cityError = Pattern.compile(testData.getCityErrorPattern());
        Reporter.log("[TC_008] Observation delay between steps: " + stepDelayMs + " ms", true);

        myProfilePage.selectRole(testData.getRole());
        String originalCity = myProfilePage.getCity();
        Thread.sleep(stepDelayMs);
        myProfilePage.enterCity(testData.getCity());
        String enteredCity = myProfilePage.getCity();
        Assert.assertEquals(enteredCity, testData.getCity(),
                "The invalid city must be entered before testing Save Changes validation");
        Reporter.log("[TC_008] Entered city: " + enteredCity, true);
        Reporter.log("[TC_008] Expected: An error indicating an invalid city format.", true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForCityResult();
        String formError = myProfilePage.getProfileFormErrorIfPresent();
        String nativeValidation = myProfilePage.getCityValidationMessage();
        boolean formatErrorDisplayed = (myProfilePage.isCityValidationActive()
                && nativeValidation != null && !nativeValidation.isBlank())
                || (!formError.isBlank() && cityError.matcher(formError).find());
        Reporter.log("[TC_008] Actual result: " + submissionResult, true);
        Reporter.log("[TC_008] Invalid-city-format error displayed: " + formatErrorDisplayed, true);

        Thread.sleep(stepDelayMs);
        myProfilePage.reload();
        String savedCity = myProfilePage.getCity();
        boolean originalCityRetained = Objects.equals(savedCity, originalCity);
        Reporter.log("[TC_008] Saved city after refresh: " + savedCity, true);
        Reporter.log("[TC_008] Original city retained: " + originalCityRetained, true);
        Thread.sleep(stepDelayMs);

        // Restore any invalid value accepted by the application before reporting
        // the failure, keeping the account ready for subsequent profile tests.
        if (!originalCityRetained) {
            myProfilePage.enterCity(originalCity);
            myProfilePage.saveChanges(testData.getProfileUpdateMessage());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getCity(), originalCity,
                    "TC_008 cleanup could not restore the original city. Actual submission result: "
                            + submissionResult);
            Reporter.log("[TC_008] Cleanup: Original city restored.", true);
        }

        softAssert.assertTrue(formatErrorDisplayed,
                "No error indicating an invalid city format was displayed after submitting '"
                        + enteredCity + "'. Actual result: " + submissionResult
                        + ". Saved city after refresh: '" + savedCity + "'");
        softAssert.assertTrue(originalCityRetained,
                "The invalid city '" + enteredCity + "' changed the saved city from '"
                        + originalCity + "' to '" + savedCity + "'");
        setPassReason("The invalid city '" + enteredCity + "' displayed '" + submissionResult
                + "', and the saved city remained unchanged after refresh.");
    }

    @Test(description = "TC_009", dataProvider = "commonDataProvider")
    public void verifyBioCharacterLimitIsEnforced(TestData testData) throws InterruptedException {
        int maximumLength = testData.getBioMaxLength();
        int attemptedLength = testData.getBioTestLength();
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(maximumLength > 0, "Set a positive bioMaxLength in the TC_009 test data");
        Assert.assertTrue(attemptedLength > maximumLength, "bioTestLength must exceed bioMaxLength");
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertNotNull(testData.getBioLengthErrorPattern(), "Set bioLengthErrorPattern for TC_009");
        Assert.assertFalse(testData.getBioLengthErrorPattern().isBlank(), "bioLengthErrorPattern must not be blank");
        Pattern lengthWarningPattern = Pattern.compile(testData.getBioLengthErrorPattern());
        String sample = "Automation bio length validation. ";
        String oversizedBio = sample.repeat((attemptedLength - 1) / sample.length() + 1)
                .substring(0, attemptedLength);

        myProfilePage.selectRole(testData.getRole());
        String originalBio = myProfilePage.getBio();
        Reporter.log("[TC_009] Configured Bio limit: " + maximumLength + " characters", true);
        Reporter.log("[TC_009] HTML maxlength (-1 means no HTML limit): " + myProfilePage.getBioHtmlMaxLength(), true);
        Reporter.log("[TC_009] Attempted Bio length: " + attemptedLength, true);
        Reporter.log("[TC_009] Observation delay between steps: " + stepDelayMs + " ms", true);

        Thread.sleep(stepDelayMs);
        myProfilePage.enterBio(oversizedBio);
        String enteredBio = myProfilePage.getBio();
        // A shorter value must be a nonempty prefix of the actual typed text.
        boolean typingRestricted = !enteredBio.isEmpty() && enteredBio.length() <= maximumLength
                && oversizedBio.startsWith(enteredBio);
        Reporter.log("[TC_009] Entered Bio length: " + enteredBio.length(), true);
        Reporter.log("[TC_009] Typing restricted to the configured limit: " + typingRestricted, true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForBioResult();
        String warning = myProfilePage.getBioLengthWarningIfPresent();
        String nativeValidation = myProfilePage.getBioValidationMessage();
        boolean lengthWarningDisplayed = (myProfilePage.isBioValidationActive()
                && nativeValidation != null && !nativeValidation.isBlank()
                && lengthWarningPattern.matcher(nativeValidation).find())
                || (!warning.isBlank() && lengthWarningPattern.matcher(warning).find());
        Reporter.log("[TC_009] Actual result: " + submissionResult, true);
        Reporter.log("[TC_009] Bio character-limit warning displayed: " + lengthWarningDisplayed, true);

        Thread.sleep(stepDelayMs);
        myProfilePage.reload();
        String savedBio = myProfilePage.getBio();
        Reporter.log("[TC_009] Saved Bio length after refresh: " + savedBio.length(), true);
        Thread.sleep(stepDelayMs);

        // Both restricted input and an accepted oversized value can change the
        // account. Restore the original bio before reporting the test result.
        if (!Objects.equals(savedBio, originalBio)) {
            myProfilePage.enterBio(originalBio);
            myProfilePage.saveChanges(testData.getProfileUpdateMessage());
            myProfilePage.reload();
            Assert.assertEquals(myProfilePage.getBio(), originalBio,
                    "TC_009 cleanup could not restore the original Bio. Actual result: " + submissionResult);
            Reporter.log("[TC_009] Cleanup: Original Bio restored.", true);
        }

        softAssert.assertTrue(typingRestricted || lengthWarningDisplayed,
                "The Bio field neither restricted typing to " + maximumLength
                        + " characters nor displayed a character-limit warning. Attempted length: "
                        + attemptedLength + "; entered length: " + enteredBio.length()
                        + "; saved length after refresh: " + savedBio.length() + ". Actual result: " + submissionResult);
        softAssert.assertTrue(savedBio.length() <= maximumLength,
                "The application saved a Bio of " + savedBio.length() + " characters, exceeding the configured limit of "
                        + maximumLength);
        setPassReason((typingRestricted ? "Bio typing was restricted to " + enteredBio.length() + " characters."
                : "A Bio character-limit warning was displayed: '" + submissionResult + "'.")
                + " The saved Bio stayed within the " + maximumLength + "-character limit; the original Bio was retained or restored.");
    }

    @Test(description = "TC_010", dataProvider = "commonDataProvider")
    public void verifyWorkAreasAreSavedAndPersist(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_010 requires role professional or both in myprofile.json");
        Assert.assertNotNull(testData.getPrimaryWorkArea(), "Set primaryWorkArea for TC_010");
        Assert.assertFalse(testData.getPrimaryWorkArea().isBlank(), "primaryWorkArea must not be blank");
        Assert.assertNotNull(testData.getPreferredSurroundingAreas(), "Set preferredSurroundingAreas for TC_010");
        Assert.assertFalse(testData.getPreferredSurroundingAreas().isBlank(),
                "preferredSurroundingAreas must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_010");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_010");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_010");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_010");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_010");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "Set a positive, finite serviceLocationTolerance for TC_010");

        Reporter.log("[TC_010] Account's saved role: " + myProfilePage.getRole()
                + "; requested role: " + testData.getRole(), true);
        myProfilePage.selectRole(testData.getRole());
        Reporter.log("[TC_010] Observation delay between steps: " + stepDelayMs + " ms", true);

        Thread.sleep(stepDelayMs);
        myProfilePage.enterPrimaryWorkArea(testData.getPrimaryWorkArea());
        Assert.assertEquals(myProfilePage.getPrimaryWorkArea(), testData.getPrimaryWorkArea(),
                "Primary work area was not entered correctly");
        Reporter.log("[TC_010] Primary work area entered: " + myProfilePage.getPrimaryWorkArea(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.enterPreferredSurroundingAreas(testData.getPreferredSurroundingAreas());
        Assert.assertEquals(myProfilePage.getPreferredSurroundingAreas(), testData.getPreferredSurroundingAreas(),
                "Preferred surrounding areas were not entered correctly");
        Reporter.log("[TC_010] Preferred surrounding areas entered: " + myProfilePage.getPreferredSurroundingAreas(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
        Assert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                "The selected specialty must be added before saving work areas");
        Reporter.log("[TC_010] Specialty added: " + testData.getSpecialtyCategory()
                + " / " + testData.getSpecialtySubCategory(), true);

        Thread.sleep(stepDelayMs);
        myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                testData.getServiceLocationTolerance());
        Reporter.log("[TC_010] Service-location pin placed near " + testData.getServiceLocationName()
                + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);

        Thread.sleep(stepDelayMs);
        String submissionResult = myProfilePage.submitAndWaitForWorkAreasResult();
        // On this page, Save Changes opens the agreement dialog when required.
        // Follow the dialog's actual order before completing the profile save.
        if (myProfilePage.isRegistrationAgreementDisplayed()) {
            myProfilePage.checkSeekerAgreement();
            Reporter.log("[TC_010] Seeker agreement checkbox selected.", true);
            Thread.sleep(stepDelayMs);
            myProfilePage.checkProfessionalAgreement();
            Reporter.log("[TC_010] Professional agreement checkbox selected.", true);
            Thread.sleep(stepDelayMs);
            submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
        } else {
            Reporter.log("[TC_010] No agreement dialog was requested by the application for this save.", true);
        }
        Reporter.log("[TC_010] Actual save result: " + submissionResult, true);
        Thread.sleep(stepDelayMs);
        myProfilePage.reload();

        softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                "Saving work areas did not display the expected success confirmation. Actual result: " + submissionResult);
        Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                "The Professional/Both role did not persist after saving work areas. Actual result: " + submissionResult);
        String persistedPrimaryArea = myProfilePage.getPrimaryWorkArea();
        String persistedSurroundingAreas = myProfilePage.getPreferredSurroundingAreas();
        Reporter.log("[TC_010] Primary work area after refresh: " + persistedPrimaryArea, true);
        Reporter.log("[TC_010] Preferred surrounding areas after refresh: " + persistedSurroundingAreas, true);
        softAssert.assertEquals(persistedPrimaryArea, testData.getPrimaryWorkArea(),
                "Primary work area did not persist after refreshing");
        softAssert.assertEquals(persistedSurroundingAreas, testData.getPreferredSurroundingAreas(),
                "Preferred surrounding areas did not persist after refreshing");
        softAssert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                "The selected specialty did not persist after refreshing");
        softAssert.assertTrue(myProfilePage.isServiceLocationNear(testData.getServiceLatitude(),
                        testData.getServiceLongitude(), testData.getServiceLocationTolerance()),
                "The service-location pin near " + testData.getServiceLocationName() + " did not persist after refreshing");
        Reporter.log("[TC_010] Service-location pin after refresh: "
                + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
        Thread.sleep(stepDelayMs);
        setPassReason("Primary work area '" + persistedPrimaryArea + "' and preferred surrounding areas '"
                + persistedSurroundingAreas + "' were saved successfully and retained after refresh, along with the specialty"
                + " and the service-location pin near " + testData.getServiceLocationName() + ".");
    }

    @Test(description = "TC_011", dataProvider = "commonDataProvider")
    public void verifySpecialtyCategoryAndSubcategorySelection(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_011 requires role professional or both");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_011");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_011");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getComparisonSpecialtyCategory(), "Set comparisonSpecialtyCategory for TC_011");
        Assert.assertFalse(testData.getComparisonSpecialtyCategory().isBlank(),
                "comparisonSpecialtyCategory must not be blank");
        Assert.assertNotNull(testData.getComparisonSpecialtySubCategory(), "Set comparisonSpecialtySubCategory for TC_011");
        Assert.assertFalse(testData.getComparisonSpecialtySubCategory().isBlank(),
                "comparisonSpecialtySubCategory must not be blank");
        Assert.assertNotEquals(testData.getSpecialtyCategory(), testData.getComparisonSpecialtyCategory(),
                "Choose different categories to verify dependent sub-category filtering");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_011");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Reporter.log("[TC_011] Observation delay between steps: " + stepDelayMs + " ms", true);

        myProfilePage.selectRole(testData.getRole());
        boolean comparisonOriginallySelected = myProfilePage.hasSelectedSpecialty(
                testData.getComparisonSpecialtyCategory(), testData.getComparisonSpecialtySubCategory());
        boolean refreshedAfterSave = false;
        try {
            // Exercise addition even if this specialty already exists on the
            // account, then save the final selection and verify persistence.
            if (myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory())) {
                myProfilePage.removeSelectedSpecialtyIfPresent(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
                Reporter.log("[TC_011] Existing target specialty removed temporarily for the addition check.", true);
            }

            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialty(testData.getComparisonSpecialtyCategory(), testData.getComparisonSpecialtySubCategory());
            List<String> comparisonOptions = myProfilePage.getAvailableSpecialtySubCategories();
            Assert.assertTrue(comparisonOptions.contains(testData.getComparisonSpecialtySubCategory()),
                    "The comparison category must offer its configured sub-category");
            Assert.assertFalse(comparisonOptions.contains(testData.getSpecialtySubCategory()),
                    "Choose a comparison category that does not offer the target sub-category");
            Reporter.log("[TC_011] " + testData.getComparisonSpecialtyCategory() + " sub-categories: " + comparisonOptions, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialtyCategory(testData.getSpecialtyCategory());
            Assert.assertEquals(myProfilePage.getSelectedSpecialtyCategory(), testData.getSpecialtyCategory(),
                    "The requested Category was not selected");
            Assert.assertTrue(myProfilePage.isSpecialtySubCategoryEnabled(),
                    "Selecting Category should enable the Sub-category dropdown");
            List<String> targetOptions = myProfilePage.getAvailableSpecialtySubCategories();
            Reporter.log("[TC_011] " + testData.getSpecialtyCategory() + " sub-categories: " + targetOptions, true);
            softAssert.assertNotEquals(targetOptions, comparisonOptions,
                    "Sub-category options did not change after switching Category");
            softAssert.assertFalse(targetOptions.contains(testData.getComparisonSpecialtySubCategory()),
                    "The previous category's sub-category remained available after switching Category");
            softAssert.assertEquals(myProfilePage.getSelectedSpecialtySubCategoryValue(), "",
                    "Switching Category should reset the previous Sub-category selection");
            Assert.assertTrue(targetOptions.contains(testData.getSpecialtySubCategory()),
                    "Expected sub-category '" + testData.getSpecialtySubCategory() + "' is missing under '"
                            + testData.getSpecialtyCategory() + "'. Actual options: " + targetOptions);

            int countBeforeAddition = myProfilePage.getSelectedSpecialtyCount();
            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialtySubCategory(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            int countAfterAddition = myProfilePage.getSelectedSpecialtyCount();
            boolean specialtyAdded = myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            Reporter.log("[TC_011] Specialty added to the list: " + specialtyAdded, true);
            Reporter.log("[TC_011] Specialty count before: " + countBeforeAddition + "; after: " + countAfterAddition, true);
            softAssert.assertTrue(specialtyAdded,
                    "The selected Category/Sub-category specialty was not displayed in the list");
            softAssert.assertEquals(countAfterAddition, countBeforeAddition + 1,
                    "Selecting the sub-category should add exactly one specialty");

            // The comparison specialty is only needed to test filtering. Preserve
            // it if it already existed; otherwise remove it before saving.
            int expectedSavedCount = countAfterAddition;
            if (!comparisonOriginallySelected) {
                myProfilePage.removeSelectedSpecialtyIfPresent(testData.getComparisonSpecialtyCategory(),
                        testData.getComparisonSpecialtySubCategory());
                expectedSavedCount--;
                Reporter.log("[TC_011] Temporary comparison specialty removed before saving.", true);
            }

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForSpecialtyResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_011] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_011] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_011] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            boolean specialtyPersisted = myProfilePage.hasSelectedSpecialty(
                    testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            int savedSpecialtyCount = myProfilePage.getSelectedSpecialtyCount();
            Reporter.log("[TC_011] Specialty retained after refresh: " + specialtyPersisted, true);
            Reporter.log("[TC_011] Saved specialty count: " + savedSpecialtyCount, true);
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the specialty did not display the expected confirmation. Actual save result: " + submissionResult);
            softAssert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The requested Professional/Both role did not persist after saving the specialty");
            softAssert.assertTrue(specialtyPersisted,
                    "The selected specialty '" + testData.getSpecialtyCategory() + " / "
                            + testData.getSpecialtySubCategory() + "' was not saved after refresh. Actual save result: "
                            + submissionResult);
            softAssert.assertEquals(savedSpecialtyCount, expectedSavedCount,
                    "The specialty count after refresh does not match the saved selection");
            Thread.sleep(stepDelayMs);
            setPassReason("Selecting '" + testData.getSpecialtyCategory() + "' filtered and reset the Sub-category dropdown; '"
                    + testData.getSpecialtySubCategory() + "' was added, saved successfully, and retained after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_011] Page refreshed after the incomplete test to clear any unsaved edits.", true);
            }
        }
    }

    @Test(description = "TC_012", dataProvider = "commonDataProvider")
    public void verifySpecialtyIsRequiredForProfessionalProfile(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_012 requires role professional or both");
        Assert.assertNotNull(testData.getSpecialtyRequiredMessage(), "Set specialtyRequiredMessage for TC_012");
        Assert.assertFalse(testData.getSpecialtyRequiredMessage().isBlank(), "specialtyRequiredMessage must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_012 cleanup");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        List<MyProfilePage.SpecialtySelection> originalSpecialties = myProfilePage.getSelectedSpecialties();
        Reporter.log("[TC_012] Original saved specialty count: " + originalSpecialties.size(), true);
        Reporter.log("[TC_012] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.clearSpecialtySelections();
            Assert.assertEquals(myProfilePage.getSelectedSpecialtyCount(), 0,
                    "TC_012 must have no selected specialties before saving");
            Assert.assertEquals(myProfilePage.getSelectedSpecialtyCategoryValue(), "", "Category must be left blank");
            Assert.assertEquals(myProfilePage.getSelectedSpecialtySubCategoryValue(), "", "Sub-category must be left blank");
            Reporter.log("[TC_012] Category and Sub-category are blank; selected specialty count: 0", true);
            Reporter.log("[TC_012] Expected validation: " + testData.getSpecialtyRequiredMessage(), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForSpecialtyResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            String visibleError = myProfilePage.getProfileFormErrorIfPresent().trim();
            Reporter.log("[TC_012] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_012] Visible validation error: "
                    + (visibleError.isBlank() ? "<no error displayed>" : visibleError), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            String roleAfterRefresh = myProfilePage.getRole();
            myProfilePage.selectRole(testData.getRole());
            List<MyProfilePage.SpecialtySelection> savedSpecialties = myProfilePage.getSelectedSpecialties();
            boolean specialtiesUnchanged = savedSpecialties.equals(originalSpecialties);
            Reporter.log("[TC_012] Saved specialty count after refresh: " + savedSpecialties.size(), true);
            Reporter.log("[TC_012] Original saved specialties unchanged: " + specialtiesUnchanged, true);

            // Restore the account if an application defect accepted the empty list.
            if (!specialtiesUnchanged || !Objects.equals(roleAfterRefresh, originalRole)) {
                myProfilePage.clearSpecialtySelections();
                for (MyProfilePage.SpecialtySelection specialty : originalSpecialties) {
                    myProfilePage.selectSpecialty(specialty.category(), specialty.subCategory());
                }
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole, "TC_012 cleanup could not restore the original role");
                myProfilePage.selectRole(testData.getRole());
                Assert.assertEquals(myProfilePage.getSelectedSpecialties(), originalSpecialties,
                        "TC_012 cleanup could not restore the original specialties. Actual save result: " + submissionResult);
                Reporter.log("[TC_012] Cleanup: Original role and specialties restored.", true);
            }

            softAssert.assertEquals(visibleError, testData.getSpecialtyRequiredMessage(),
                    "Saving without specialties should show the required-specialty validation error. Actual save result: "
                            + submissionResult);
            softAssert.assertTrue(specialtiesUnchanged,
                    "The empty specialty selection changed the saved specialties from " + originalSpecialties
                            + " to " + savedSpecialties);
            softAssert.assertEquals(roleAfterRefresh, originalRole,
                    "Saving without specialties should not change the saved role");
            Thread.sleep(stepDelayMs);
            setPassReason("Saving with no specialties displayed '" + visibleError
                    + "', and the original saved specialties and role remained unchanged after refresh.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Test(description = "TC_013", dataProvider = "commonDataProvider")
    public void verifyTagAdditionUsingEnterCommaAndButton(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_013 requires role professional or both");
        Assert.assertNotNull(testData.getTagUsingEnter(), "Set tagUsingEnter for TC_013");
        Assert.assertNotNull(testData.getTagUsingComma(), "Set tagUsingComma for TC_013");
        Assert.assertNotNull(testData.getTagUsingButton(), "Set tagUsingButton for TC_013");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_013");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Assert.assertNotNull(testData.getPrimaryWorkArea(), "Set primaryWorkArea for TC_013");
        Assert.assertFalse(testData.getPrimaryWorkArea().isBlank(), "primaryWorkArea must not be blank");
        Assert.assertNotNull(testData.getPreferredSurroundingAreas(), "Set preferredSurroundingAreas for TC_013");
        Assert.assertFalse(testData.getPreferredSurroundingAreas().isBlank(), "preferredSurroundingAreas must not be blank");
        Assert.assertNotNull(testData.getSpecialtyCategory(), "Set specialtyCategory for TC_013");
        Assert.assertFalse(testData.getSpecialtyCategory().isBlank(), "specialtyCategory must not be blank");
        Assert.assertNotNull(testData.getSpecialtySubCategory(), "Set specialtySubCategory for TC_013");
        Assert.assertFalse(testData.getSpecialtySubCategory().isBlank(), "specialtySubCategory must not be blank");
        Assert.assertNotNull(testData.getServiceLocationName(), "Set serviceLocationName for TC_013");
        Assert.assertFalse(testData.getServiceLocationName().isBlank(), "serviceLocationName must not be blank");
        Assert.assertNotNull(testData.getServiceLatitude(), "Set serviceLatitude for TC_013");
        Assert.assertNotNull(testData.getServiceLongitude(), "Set serviceLongitude for TC_013");
        Assert.assertTrue(Double.isFinite(testData.getServiceLocationTolerance())
                        && testData.getServiceLocationTolerance() > 0,
                "Set a positive, finite serviceLocationTolerance for TC_013");
        List<String> tags = List.of(testData.getTagUsingEnter(), testData.getTagUsingComma(), testData.getTagUsingButton())
                .stream().map(tag -> tag.trim().toLowerCase(java.util.Locale.ROOT)).toList();
        Assert.assertTrue(tags.stream().noneMatch(String::isBlank), "TC_013 tags must not be blank");
        Assert.assertEquals(tags.stream().distinct().count(), 3L, "TC_013 requires three distinct tags");
        List<String> actions = List.of("Enter", "comma", "Add tag button");
        Reporter.log("[TC_013] Observation delay between steps: " + stepDelayMs + " ms", true);
        myProfilePage.selectRole(testData.getRole());
        boolean refreshedAfterSave = false;
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterPrimaryWorkArea(testData.getPrimaryWorkArea());
            Assert.assertEquals(myProfilePage.getPrimaryWorkArea(), testData.getPrimaryWorkArea(),
                    "TC_013 primary work area was not entered correctly");
            Reporter.log("[TC_013] Primary work area entered: " + myProfilePage.getPrimaryWorkArea(), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.enterPreferredSurroundingAreas(testData.getPreferredSurroundingAreas());
            Assert.assertEquals(myProfilePage.getPreferredSurroundingAreas(), testData.getPreferredSurroundingAreas(),
                    "TC_013 preferred surrounding areas were not entered correctly");
            Reporter.log("[TC_013] Preferred surrounding areas entered: " + myProfilePage.getPreferredSurroundingAreas(), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.selectSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory());
            Assert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                    "TC_013 specialty must be selected before adding tags and saving");
            Reporter.log("[TC_013] Specialty selected: " + testData.getSpecialtyCategory()
                    + " / " + testData.getSpecialtySubCategory(), true);

            // Remove only these test tags locally so every run exercises all
            // three addition methods, while retaining other existing tags.
            for (String tag : tags) {
                myProfilePage.removeTagIfPresent(tag);
            }
            List<String> otherExistingTags = myProfilePage.getTags();
            int initialCount = myProfilePage.getTagCount();
            Assert.assertEquals(initialCount, otherExistingTags.size(),
                    "The initial Tags counter should match the displayed chips");
            Reporter.log("[TC_013] Tags count before adding the three test tags: " + initialCount, true);

            for (int index = 0; index < tags.size(); index++) {
                Thread.sleep(stepDelayMs);
                String tag = tags.get(index);
                int countBefore = myProfilePage.getTagCount();
                switch (index) {
                    case 0 -> myProfilePage.addTagUsingEnter(tag);
                    case 1 -> myProfilePage.addTagUsingComma(tag);
                    case 2 -> myProfilePage.addTagUsingButton(tag);
                    default -> throw new IllegalStateException("Unexpected TC_013 tag action");
                }
                List<String> visibleTags = myProfilePage.getTags();
                int countAfter = myProfilePage.getTagCount();
                Reporter.log("[TC_013] Added '" + tag + "' using " + actions.get(index)
                        + "; counter: " + countBefore + " -> " + countAfter, true);
                softAssert.assertEquals(visibleTags.stream().filter(tag::equals).count(), 1L,
                        "Adding '" + tag + "' using " + actions.get(index) + " should create exactly one distinct chip");
                softAssert.assertEquals(countAfter, countBefore + 1,
                        "The Tags counter should increase by one after adding '" + tag + "'");
                softAssert.assertEquals(countAfter, visibleTags.size(), "The Tags counter does not match the displayed chips");
                softAssert.assertTrue(myProfilePage.isTagRemovable(tag), "The chip for '" + tag + "' should be removable");
                softAssert.assertEquals(myProfilePage.getTagInputValue(), "", "The tag input should clear after adding '" + tag + "'");
            }

            String removableTag = tags.get(2);
            int countBeforeRemoval = myProfilePage.getTagCount();
            Thread.sleep(stepDelayMs);
            myProfilePage.removeTagIfPresent(removableTag);
            softAssert.assertFalse(myProfilePage.getTags().contains(removableTag),
                    "Clicking the tag chip should remove '" + removableTag + "'");
            softAssert.assertEquals(myProfilePage.getTagCount(), countBeforeRemoval - 1,
                    "Removing a tag should decrease the Tags counter by one");
            Reporter.log("[TC_013] Removed '" + removableTag + "'; counter: " + countBeforeRemoval
                    + " -> " + myProfilePage.getTagCount(), true);
            Thread.sleep(stepDelayMs);
            myProfilePage.addTagUsingButton(removableTag);
            softAssert.assertEquals(myProfilePage.getTagCount(), countBeforeRemoval,
                    "Re-adding the removed tag should restore the Tags counter");
            Reporter.log("[TC_013] Re-added '" + removableTag + "' before saving.", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.placeServiceLocationPin(testData.getServiceLatitude(), testData.getServiceLongitude(),
                    testData.getServiceLocationTolerance());
            Reporter.log("[TC_013] Service-location pin placed near " + testData.getServiceLocationName()
                    + ": " + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForTagsResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_013] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_013] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            } else {
                Reporter.log("[TC_013] No agreement dialog was requested by the application for this save.", true);
            }
            Reporter.log("[TC_013] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            List<String> savedTags = myProfilePage.getTags();
            Reporter.log("[TC_013] Saved tags after refresh: " + savedTags, true);
            Reporter.log("[TC_013] Saved Tags counter: " + myProfilePage.getTagCount(), true);
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the tags did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The requested role must persist for the professional fields to remain visible. Actual result: " + submissionResult);
            softAssert.assertEquals(myProfilePage.getPrimaryWorkArea(), testData.getPrimaryWorkArea(),
                    "TC_013 primary work area did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getPreferredSurroundingAreas(), testData.getPreferredSurroundingAreas(),
                    "TC_013 preferred surrounding areas did not persist after refresh");
            softAssert.assertTrue(myProfilePage.hasSelectedSpecialty(testData.getSpecialtyCategory(), testData.getSpecialtySubCategory()),
                    "TC_013 selected specialty did not persist after refresh");
            softAssert.assertTrue(myProfilePage.isServiceLocationNear(testData.getServiceLatitude(),
                            testData.getServiceLongitude(), testData.getServiceLocationTolerance()),
                    "TC_013 service-location pin near " + testData.getServiceLocationName() + " did not persist after refresh");
            Reporter.log("[TC_013] Work areas after refresh: " + myProfilePage.getPrimaryWorkArea()
                    + "; " + myProfilePage.getPreferredSurroundingAreas(), true);
            Reporter.log("[TC_013] Service-location pin after refresh: "
                    + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            for (String tag : tags) {
                softAssert.assertEquals(savedTags.stream().filter(tag::equals).count(), 1L,
                        "Tag '" + tag + "' should remain saved exactly once after refresh");
                softAssert.assertTrue(myProfilePage.isTagRemovable(tag), "Saved tag '" + tag + "' should remain removable");
            }
            softAssert.assertTrue(savedTags.containsAll(otherExistingTags), "Saving test tags removed other existing tags");
            softAssert.assertEquals(myProfilePage.getTagCount(), initialCount + tags.size(),
                    "The saved Tags counter should include the three test tags and other existing tags");
            softAssert.assertEquals(myProfilePage.getTagCount(), savedTags.size(), "The saved Tags counter does not match the displayed chips");
            Thread.sleep(stepDelayMs);
            setPassReason("Tags '" + tags.get(0) + "', '" + tags.get(1) + "', and '" + tags.get(2)
                    + "' were added using Enter, comma, and Add tag; distinct chips and counter changes were verified,"
                    + " removal worked, and the tags, work areas, specialty, and service pin near "
                    + testData.getServiceLocationName() + " remained saved after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_013] Page refreshed after the incomplete test to clear unsaved edits.", true);
            }
        }
    }

    @Test(description = "TC_014", dataProvider = "commonDataProvider")
    public void verifyExperienceRejectsNonNumericAndNegativeValues(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_014 requires role professional or both");
        Assert.assertNotNull(testData.getExperienceInput(), "Set experienceInput for TC_014");
        Assert.assertFalse(testData.getExperienceInput().isBlank(), "TC_014 requires a nonblank invalid experience value");
        Assert.assertFalse(isNonNegativeExperience(testData.getExperienceInput()),
                "TC_014 requires a non-numeric or negative value, such as abc or -2");
        Assert.assertNotNull(testData.getExperienceErrorPattern(), "Set experienceErrorPattern for TC_014");
        Assert.assertFalse(testData.getExperienceErrorPattern().isBlank(), "experienceErrorPattern must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_014");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Pattern numericError = Pattern.compile(testData.getExperienceErrorPattern());
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        String originalExperience = myProfilePage.getExperience();
        Reporter.log("[TC_014] Test input: '" + testData.getExperienceInput() + "'; original experience: '"
                + originalExperience + "'", true);
        Reporter.log("[TC_014] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterExperience(testData.getExperienceInput());
            String enteredExperience = myProfilePage.getExperience();
            boolean inputRejected = !Objects.equals(enteredExperience, testData.getExperienceInput())
                    && isNonNegativeExperience(enteredExperience);
            Reporter.log("[TC_014] Actual field value after typing: '" + enteredExperience + "'", true);
            Reporter.log("[TC_014] Invalid input rejected while typing: " + inputRejected, true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForExperienceResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            String nativeMessage = myProfilePage.getExperienceValidationMessage();
            String formError = myProfilePage.getProfileFormErrorIfPresent();
            boolean validationDisplayed = (myProfilePage.isExperienceNumericValidationActive()
                    && nativeMessage != null && !nativeMessage.isBlank())
                    || (!formError.isBlank() && numericError.matcher(formError).find());
            Reporter.log("[TC_014] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_014] Experience numeric/range validation displayed: " + validationDisplayed, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            String savedRole = myProfilePage.getRole();
            myProfilePage.selectRole(testData.getRole());
            String savedExperience = myProfilePage.getExperience();
            Reporter.log("[TC_014] Saved experience after refresh: '" + savedExperience + "'", true);

            // Typing alphabetic input may leave an optional numeric field empty,
            // which the application saves as zero. Restore any changed value.
            if (!Objects.equals(savedExperience, originalExperience)) {
                myProfilePage.enterExperience(originalExperience);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                myProfilePage.selectRole(testData.getRole());
                Assert.assertEquals(myProfilePage.getExperience(), originalExperience,
                        "TC_014 cleanup could not restore the original experience. Actual result: " + submissionResult);
                Reporter.log("[TC_014] Cleanup: Original experience restored.", true);
            }
            if (!Objects.equals(savedRole, originalRole)) {
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole,
                        "TC_014 cleanup could not restore the original role");
                Reporter.log("[TC_014] Cleanup: Original role restored.", true);
            }

            softAssert.assertTrue(inputRejected || validationDisplayed,
                    "Experience accepted invalid input '" + testData.getExperienceInput()
                            + "' without numeric/range validation. Entered value: '" + enteredExperience
                            + "'. Actual save result: " + submissionResult + ". Saved experience: '" + savedExperience + "'");
            softAssert.assertTrue(validationDisplayed || testData.getProfileUpdateMessage().equals(submissionResult),
                    "Save Changes did not reach a profile-save result or an experience validation error. Actual result: "
                            + submissionResult);
            softAssert.assertTrue(isNonNegativeExperience(savedExperience),
                    "The application saved an invalid experience value: '" + savedExperience + "'");
            Thread.sleep(stepDelayMs);
            setPassReason((inputRejected ? "The field rejected invalid input '" + testData.getExperienceInput() + "' while typing."
                    : "Saving invalid experience '" + testData.getExperienceInput() + "' displayed validation: '" + submissionResult + "'.")
                    + " No non-numeric or negative experience was saved; the original account values were retained or restored.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Test(description = "TC_015", dataProvider = "commonDataProvider")
    public void verifyHourlyRateAndCurrencyAreSaved(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_015 requires role professional or both");
        Assert.assertNotNull(testData.getHourlyRate(), "Set hourlyRate for TC_015");
        Assert.assertFalse(testData.getHourlyRate().isBlank(), "hourlyRate must not be blank");
        BigDecimal expectedRate;
        try {
            expectedRate = new BigDecimal(testData.getHourlyRate());
        } catch (NumberFormatException invalidRate) {
            throw new IllegalArgumentException("TC_015 hourlyRate must be a valid number: " + testData.getHourlyRate(), invalidRate);
        }
        Assert.assertTrue(expectedRate.signum() >= 0, "TC_015 hourlyRate must not be negative");
        Assert.assertNotNull(testData.getRateCurrency(), "Set rateCurrency for TC_015");
        Assert.assertFalse(testData.getRateCurrency().isBlank(), "rateCurrency must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_015");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Reporter.log("[TC_015] Expected hourly rate: " + testData.getHourlyRate()
                + "; currency: " + testData.getRateCurrency(), true);
        Reporter.log("[TC_015] Observation delay between steps: " + stepDelayMs + " ms", true);
        myProfilePage.selectRole(testData.getRole());
        boolean refreshedAfterSave = false;
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterHourlyRate(testData.getHourlyRate());
            String enteredRate = myProfilePage.getHourlyRate();
            Assert.assertFalse(enteredRate.isBlank(), "The Hourly rate field remained empty after entering the test rate");
            Assert.assertEquals(new BigDecimal(enteredRate).compareTo(expectedRate), 0,
                    "The numeric hourly rate was not entered correctly");
            Reporter.log("[TC_015] Hourly rate entered: " + enteredRate, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.selectRateCurrency(testData.getRateCurrency());
            Assert.assertEquals(myProfilePage.getRateCurrency(), testData.getRateCurrency(),
                    "The requested rate currency was not selected");
            Reporter.log("[TC_015] Selected rate currency: " + myProfilePage.getRateCurrencyDisplayText(), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForHourlyRateResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_015] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_015] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_015] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;

            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the rate and currency did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The Professional/Both role did not persist after saving the hourly rate. Actual result: " + submissionResult);
            String savedRate = myProfilePage.getHourlyRate();
            String savedCurrency = myProfilePage.getRateCurrency();
            String displayedCurrency = myProfilePage.getRateCurrencyDisplayText();
            Reporter.log("[TC_015] Hourly rate after refresh: " + savedRate, true);
            Reporter.log("[TC_015] Rate currency after refresh: " + savedCurrency
                    + "; displayed selection: " + displayedCurrency, true);
            softAssert.assertFalse(savedRate.isBlank(), "The saved hourly rate was empty after refresh");
            if (!savedRate.isBlank()) {
                // Numeric equality allows harmless display formatting such as 2500.00.
                softAssert.assertEquals(new BigDecimal(savedRate).compareTo(expectedRate), 0,
                        "The hourly rate did not persist after refresh");
            }
            softAssert.assertEquals(savedCurrency, testData.getRateCurrency(), "The rate currency did not persist after refresh");
            softAssert.assertEquals(displayedCurrency, testData.getRateCurrency(),
                    "The saved rate currency was not displayed correctly in the dropdown");
            Thread.sleep(stepDelayMs);
            setPassReason("Hourly rate " + savedRate + " and currency " + savedCurrency
                    + " were saved successfully and displayed correctly after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_015] Page refreshed after the incomplete test to clear unsaved edits.", true);
            }
        }
    }

    @Test(description = "TC_016", dataProvider = "commonDataProvider")
    public void verifyServiceRadiusRejectsOutOfRangeValues(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_016 requires role professional or both");
        Assert.assertNotNull(testData.getServiceRadiusInput(), "Set serviceRadiusInput for TC_016");
        Assert.assertFalse(testData.getServiceRadiusInput().isBlank(), "TC_016 requires a nonblank invalid service radius");
        Assert.assertNotNull(testData.getServiceRadiusErrorPattern(), "Set serviceRadiusErrorPattern for TC_016");
        Assert.assertFalse(testData.getServiceRadiusErrorPattern().isBlank(), "serviceRadiusErrorPattern must not be blank");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_016 cleanup");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Pattern radiusError = Pattern.compile(testData.getServiceRadiusErrorPattern());
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        String originalRadius = myProfilePage.getServiceRadius();
        String minimumAttribute = myProfilePage.getServiceRadiusMinimum();
        String maximumAttribute = myProfilePage.getServiceRadiusMaximum();
        Assert.assertNotNull(minimumAttribute, "Service radius should declare a minimum valid distance");
        Assert.assertFalse(minimumAttribute.isBlank(), "Service radius minimum should not be blank");
        Assert.assertNotNull(maximumAttribute, "Service radius should declare a maximum valid distance");
        Assert.assertFalse(maximumAttribute.isBlank(), "Service radius maximum should not be blank");
        BigDecimal minimum = new BigDecimal(minimumAttribute);
        BigDecimal maximum = new BigDecimal(maximumAttribute);
        Assert.assertTrue(minimum.signum() > 0, "The minimum allowed service radius must be positive");
        Assert.assertTrue(maximum.compareTo(minimum) >= 0, "The service radius maximum must not be below its minimum");
        Assert.assertFalse(isServiceRadiusWithinRange(testData.getServiceRadiusInput(), minimum, maximum),
                "TC_016 requires an invalid radius outside the declared range of " + minimum + " to " + maximum + " km");
        Reporter.log("[TC_016] Test input: '" + testData.getServiceRadiusInput() + "'; allowed range: "
                + minimum + " to " + maximum + " km; original radius: '" + originalRadius + "'", true);
        Reporter.log("[TC_016] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.enterServiceRadius(testData.getServiceRadiusInput());
            String enteredRadius = myProfilePage.getServiceRadius();
            boolean inputRejected = !Objects.equals(enteredRadius, testData.getServiceRadiusInput())
                    && isServiceRadiusWithinRange(enteredRadius, minimum, maximum);
            Reporter.log("[TC_016] Actual field value after typing: '" + enteredRadius + "'", true);
            Reporter.log("[TC_016] Invalid radius rejected while typing: " + inputRejected, true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForServiceRadiusResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            String nativeMessage = myProfilePage.getServiceRadiusValidationMessage();
            String formError = myProfilePage.getProfileFormErrorIfPresent();
            boolean validationDisplayed = (myProfilePage.isServiceRadiusValidationActive()
                    && nativeMessage != null && !nativeMessage.isBlank())
                    || (!formError.isBlank() && radiusError.matcher(formError).find());
            Reporter.log("[TC_016] Actual save result: " + submissionResult, true);
            Reporter.log("[TC_016] Service-radius numeric/range validation displayed: " + validationDisplayed, true);

            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            String savedRole = myProfilePage.getRole();
            myProfilePage.selectRole(testData.getRole());
            String savedRadius = myProfilePage.getServiceRadius();
            boolean originalRadiusRetained = Objects.equals(savedRadius, originalRadius);
            Reporter.log("[TC_016] Saved service radius after refresh: '" + savedRadius + "'", true);
            Reporter.log("[TC_016] Original service radius retained: " + originalRadiusRetained, true);

            if (!originalRadiusRetained) {
                myProfilePage.enterServiceRadius(originalRadius);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                myProfilePage.selectRole(testData.getRole());
                Assert.assertEquals(myProfilePage.getServiceRadius(), originalRadius,
                        "TC_016 cleanup could not restore the original service radius. Actual save result: " + submissionResult);
                Reporter.log("[TC_016] Cleanup: Original service radius restored.", true);
            }
            if (!Objects.equals(savedRole, originalRole)) {
                myProfilePage.selectRole(originalRole);
                myProfilePage.saveChanges(testData.getProfileUpdateMessage());
                myProfilePage.reload();
                Assert.assertEquals(myProfilePage.getRole(), originalRole, "TC_016 cleanup could not restore the original role");
                Reporter.log("[TC_016] Cleanup: Original role restored.", true);
            }

            softAssert.assertTrue(inputRejected || validationDisplayed,
                    "Service radius accepted invalid input '" + testData.getServiceRadiusInput()
                            + "' without numeric/range validation. Allowed range: " + minimum + " to " + maximum
                            + " km. Actual field value: '" + enteredRadius + "'. Actual save result: " + submissionResult);
            softAssert.assertTrue(validationDisplayed || testData.getProfileUpdateMessage().equals(submissionResult),
                    "Save Changes did not reach a profile-save result or a service-radius validation error. Actual result: "
                            + submissionResult);
            softAssert.assertTrue(isServiceRadiusWithinRange(savedRadius, minimum, maximum),
                    "The application saved an out-of-range service radius: '" + savedRadius
                            + "'. Allowed range: " + minimum + " to " + maximum + " km");
            Thread.sleep(stepDelayMs);
            setPassReason((inputRejected ? "The field rejected service radius '" + testData.getServiceRadiusInput() + "' while typing."
                    : "Saving service radius '" + testData.getServiceRadiusInput() + "' displayed validation: '" + submissionResult + "'.")
                    + " No out-of-range radius was saved; the original account values were retained or restored.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Test(description = "TC_017", dataProvider = "commonDataProvider")
    public void verifyServiceLocationPinPlacementAndDragging(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        double tolerance = testData.getServiceLocationTolerance();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_017 requires role professional or both");
        Assert.assertTrue(Double.isFinite(tolerance) && tolerance > 0,
                "TC_017 serviceLocationTolerance must be positive and finite");
        Assert.assertTrue(testData.getMapDragOffsetX() != 0 || testData.getMapDragOffsetY() != 0,
                "TC_017 requires a nonzero drag offset to verify marker movement");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_017");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        myProfilePage.selectRole(testData.getRole());
        Reporter.log("[TC_017] Observation delay between steps: " + stepDelayMs + " ms", true);
        Reporter.log("[TC_017] Original selected pin: "
                + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
        boolean refreshedAfterSave = false;
        try {
            Thread.sleep(stepDelayMs);
            double[] expectedClick = myProfilePage.clickServiceLocationMap(
                    testData.getMapClickOffsetX(), testData.getMapClickOffsetY(), tolerance);
            double[] clickedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(clickedPin, "Clicking the map did not select service-location coordinates");
            Assert.assertTrue(myProfilePage.isServiceLocationMarkerDisplayed(), "The map click did not display a pin marker");
            softAssert.assertEquals(clickedPin[0], expectedClick[0], tolerance, "The pin latitude did not match the clicked map location");
            softAssert.assertEquals(clickedPin[1], expectedClick[1], tolerance, "The pin longitude did not match the clicked map location");
            Reporter.log("[TC_017] Expected coordinates for map click: " + java.util.Arrays.toString(expectedClick), true);
            Reporter.log("[TC_017] Selected coordinates after click: " + java.util.Arrays.toString(clickedPin), true);

            Thread.sleep(stepDelayMs);
            double[] expectedDrag = myProfilePage.dragServiceLocationMarker(
                    testData.getMapDragOffsetX(), testData.getMapDragOffsetY(), tolerance);
            double[] draggedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(draggedPin, "Dragging the marker removed the selected service location");
            softAssert.assertTrue(Math.abs(draggedPin[0] - clickedPin[0]) > 0.00001
                            || Math.abs(draggedPin[1] - clickedPin[1]) > 0.00001,
                    "Dragging the marker did not change the selected coordinates");
            softAssert.assertEquals(draggedPin[0], expectedDrag[0], tolerance, "The pin latitude did not match the drag distance");
            softAssert.assertEquals(draggedPin[1], expectedDrag[1], tolerance, "The pin longitude did not match the drag distance");
            Reporter.log("[TC_017] Marker drag offset in pixels: " + testData.getMapDragOffsetX()
                    + ", " + testData.getMapDragOffsetY(), true);
            Reporter.log("[TC_017] Expected coordinates after drag: " + java.util.Arrays.toString(expectedDrag), true);
            Reporter.log("[TC_017] Selected coordinates after drag: " + java.util.Arrays.toString(draggedPin), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForServiceLocationResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_017] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_017] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_017] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the dragged service pin did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(),
                    "The Professional/Both role did not persist after saving the service pin");
            myProfilePage.waitForSelectedServiceLocation(draggedPin[0], draggedPin[1], tolerance);
            double[] savedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(savedPin, "The selected service location disappeared after refresh");
            softAssert.assertEquals(savedPin[0], draggedPin[0], tolerance, "The dragged pin latitude did not persist after refresh");
            softAssert.assertEquals(savedPin[1], draggedPin[1], tolerance, "The dragged pin longitude did not persist after refresh");
            Reporter.log("[TC_017] Saved service-location pin after refresh: " + java.util.Arrays.toString(savedPin), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Clicking the map placed a visible pin at the clicked location; dragging updated its coordinates,"
                    + " and the adjusted pin remained saved after refresh at " + java.util.Arrays.toString(savedPin) + ".");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_017] Page refreshed after the incomplete test to clear unsaved map edits.", true);
            }
        }
    }

    @Test(description = "TC_018", dataProvider = "commonDataProvider")
    public void verifyUseMyLocationSetsAndSavesServicePin(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_018 requires role professional or both");
        double tolerance = testData.getServiceLocationTolerance();
        Assert.assertTrue(Double.isFinite(tolerance) && tolerance > 0,
                "TC_018 serviceLocationTolerance must be positive and finite");
        Assert.assertTrue(testData.getGeolocationTimeoutSeconds() > 0, "geolocationTimeoutSeconds must be positive");
        Assert.assertTrue(testData.getMapCenterTolerancePixels() >= 0, "mapCenterTolerancePixels must not be negative");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_018");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        URI pageUri = URI.create(driver.getCurrentUrl());
        String origin = pageUri.getScheme() + "://" + pageUri.getAuthority();
        boolean refreshedAfterSave = false;
        try {
            // BrowserFactory enables native location permission in the temporary
            // Chrome profile. Read the actual provider without DevTools overrides.
            Object permission = ((JavascriptExecutor) driver).executeAsyncScript(
                    "const done = arguments[arguments.length - 1];"
                            + "navigator.permissions.query({name:'geolocation'}).then(result => done(result.state),"
                            + "error => done('error: ' + error.name));");
            Assert.assertEquals(permission, "granted", "TC_018 requires browser geolocation permission to be granted");
            Reporter.log("[TC_018] Geolocation permission: " + permission + " for " + origin, true);
            MyProfilePage.BrowserLocation currentLocation = myProfilePage.getCurrentBrowserLocation(testData.getGeolocationTimeoutSeconds());
            double latitude = currentLocation.latitude();
            double longitude = currentLocation.longitude();
            Assert.assertTrue(Double.isFinite(latitude) && latitude >= -85 && latitude <= 85,
                    "The live browser latitude is outside the supported map range");
            Assert.assertTrue(Double.isFinite(longitude) && longitude >= -180 && longitude <= 180,
                    "The browser returned an invalid live longitude");
            Assert.assertTrue(Double.isFinite(currentLocation.accuracyMeters()) && currentLocation.accuracyMeters() >= 0,
                    "The browser returned an invalid location accuracy");
            // These are two independent live location requests. Compare their
            // distance using the provider's accuracy, then check persistence precisely.
            double allowedDistanceMeters = Math.max(tolerance * 111_320, currentLocation.accuracyMeters() * 2);
            double readingTolerance = Math.max(tolerance,
                    allowedDistanceMeters / (111_000 * Math.max(0.05, Math.cos(Math.toRadians(latitude)))));
            Reporter.log("[TC_018] Live browser coordinates: [" + latitude + ", " + longitude
                    + "]; reported accuracy: " + currentLocation.accuracyMeters() + " m", true);
            Reporter.log("[TC_018] Allowed difference between live readings: " + allowedDistanceMeters + " m", true);
            Reporter.log("[TC_018] Observation delay between steps: " + stepDelayMs + " ms", true);
            myProfilePage.selectRole(testData.getRole());

            // Start with no local pin so an existing matching location cannot
            // make a broken Use my location action appear to pass.
            Thread.sleep(stepDelayMs);
            myProfilePage.clearServiceLocationPin();
            Assert.assertFalse(myProfilePage.hasSelectedServiceLocationPin(), "The setup pin was not cleared before geolocation");
            Reporter.log("[TC_018] Local pin cleared before clicking Use my location.", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.clickUseMyLocation();
            myProfilePage.waitForSelectedServiceLocation(latitude, longitude, readingTolerance);
            double[] locatedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(locatedPin, "Use my location did not select service-location coordinates");
            double distanceFromLiveLocation = distanceMeters(latitude, longitude, locatedPin[0], locatedPin[1]);
            softAssert.assertTrue(distanceFromLiveLocation <= allowedDistanceMeters,
                    "The service pin differs from the live browser location by " + distanceFromLiveLocation
                            + " m; allowed difference based on reported accuracy: " + allowedDistanceMeters + " m");
            myProfilePage.waitForServiceMapCenteredOn(locatedPin[0], locatedPin[1], testData.getMapCenterTolerancePixels());
            softAssert.assertTrue(myProfilePage.isServiceLocationMarkerDisplayed(), "Use my location should display a visible marker");
            Reporter.log("[TC_018] Selected pin after Use my location: " + java.util.Arrays.toString(locatedPin), true);
            Reporter.log("[TC_018] Distance from live browser location: " + distanceFromLiveLocation + " m", true);
            Reporter.log("[TC_018] Map center coordinates: " + java.util.Arrays.toString(myProfilePage.getServiceMapCenterCoordinates()), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForServiceLocationResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_018] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving the geolocation pin did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The profile role did not persist after saving the location");
            myProfilePage.waitForSelectedServiceLocation(locatedPin[0], locatedPin[1], tolerance);
            double[] savedPin = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(savedPin, "The browser-selected location disappeared after refresh");
            softAssert.assertEquals(savedPin[0], locatedPin[0], tolerance, "The browser-selected latitude did not persist after refresh");
            softAssert.assertEquals(savedPin[1], locatedPin[1], tolerance, "The browser-selected longitude did not persist after refresh");
            Reporter.log("[TC_018] Saved service-location pin after refresh: " + java.util.Arrays.toString(savedPin), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Use my location placed a visible pin matching Chrome's live location within the reported accuracy,"
                    + " centered the map, and retained the saved location " + java.util.Arrays.toString(savedPin) + " after refresh.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
            }
        }
    }

    @Test(description = "TC_019", dataProvider = "commonDataProvider")
    public void verifyClearPinRemovesMarkerAndCoordinates(TestData testData) throws InterruptedException {
        long stepDelayMs = testData.getStepDelayMs();
        double tolerance = testData.getServiceLocationTolerance();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_019 requires role professional or both");
        Assert.assertTrue(Double.isFinite(tolerance) && tolerance > 0,
                "TC_019 serviceLocationTolerance must be positive and finite");
        String originalRole = myProfilePage.getRole();
        myProfilePage.selectRole(testData.getRole());
        double[] originalSavedPin = myProfilePage.getSelectedServiceLocation();
        Reporter.log("[TC_019] Observation delay between steps: " + stepDelayMs + " ms", true);
        try {
            if (originalSavedPin == null) {
                Thread.sleep(stepDelayMs);
                myProfilePage.clickServiceLocationMap(testData.getMapClickOffsetX(), testData.getMapClickOffsetY(), tolerance);
                Reporter.log("[TC_019] Setup: Placed a temporary map pin before checking Clear pin.", true);
            } else {
                myProfilePage.waitForSelectedServiceLocation(originalSavedPin[0], originalSavedPin[1], tolerance);
            }
            double[] pinBeforeClear = myProfilePage.getSelectedServiceLocation();
            Assert.assertNotNull(pinBeforeClear, "TC_019 requires selected coordinates before clicking Clear pin");
            Assert.assertTrue(myProfilePage.isServiceLocationMarkerDisplayed(),
                    "TC_019 requires a visible map marker before clicking Clear pin");
            Reporter.log("[TC_019] Selected pin before Clear pin: " + java.util.Arrays.toString(pinBeforeClear), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.clearServiceLocationPin();
            boolean markerDisplayed = myProfilePage.isServiceLocationMarkerDisplayed();
            boolean coordinateValuesDisplayed = myProfilePage.hasSelectedServiceLocationPin();
            double[] coordinatesAfterClear = myProfilePage.getSelectedServiceLocation();
            Reporter.log("[TC_019] Marker displayed after Clear pin: " + markerDisplayed, true);
            Reporter.log("[TC_019] Selected coordinate values displayed after Clear pin: " + coordinateValuesDisplayed, true);
            Reporter.log("[TC_019] Selected coordinates after Clear pin: " + java.util.Arrays.toString(coordinatesAfterClear), true);
            softAssert.assertFalse(markerDisplayed, "Clear pin did not remove the marker from the map");
            softAssert.assertFalse(coordinateValuesDisplayed, "Clear pin did not clear the displayed coordinate values");
            softAssert.assertNull(coordinatesAfterClear, "Selected coordinates should be cleared after clicking Clear pin");
            Thread.sleep(stepDelayMs);

            // This workbook case checks Clear pin in the form. Refresh discards
            // that unsaved edit and keeps the account ready for subsequent cases.
            myProfilePage.reload();
            softAssert.assertEquals(myProfilePage.getRole(), originalRole,
                    "The saved profile role changed while testing Clear pin");
            myProfilePage.selectRole(testData.getRole());
            if (originalSavedPin == null) {
                softAssert.assertNull(myProfilePage.getSelectedServiceLocation(),
                        "The temporary setup pin should not have been saved");
            } else {
                myProfilePage.waitForSelectedServiceLocation(originalSavedPin[0], originalSavedPin[1], tolerance);
                softAssert.assertTrue(myProfilePage.isServiceLocationNear(originalSavedPin[0], originalSavedPin[1], tolerance),
                        "The account's original saved location changed while testing Clear pin");
            }
            Reporter.log("[TC_019] After refresh, saved profile location: "
                    + java.util.Arrays.toString(myProfilePage.getSelectedServiceLocation()), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Clear pin removed the map marker and cleared the selected coordinate values."
                    + " The original saved profile location was retained after refreshing the unsaved form.");
        } finally {
            myProfilePage.reload();
        }
    }

    @Test(description = "TC_020", dataProvider = "commonDataProvider")
    public void verifyAddingAndSavingValidLastWorkEntry(TestData testData) throws InterruptedException, IOException {
        long stepDelayMs = testData.getStepDelayMs();
        Assert.assertTrue(stepDelayMs >= 0, "stepDelayMs must be zero or greater");
        Assert.assertTrue("professional".equals(testData.getRole()) || "both".equals(testData.getRole()),
                "TC_020 requires role professional or both");
        Assert.assertNotNull(testData.getWorkTitle(), "Set workTitle for TC_020");
        Assert.assertFalse(testData.getWorkTitle().isBlank(), "workTitle must not be blank");
        Assert.assertNotNull(testData.getWorkDescription(), "Set workDescription for TC_020");
        Assert.assertFalse(testData.getWorkDescription().isBlank(), "workDescription must not be blank");
        Assert.assertNotNull(testData.getWorkImage(), "Set workImage for TC_020");
        Assert.assertNotNull(testData.getProfileUpdateMessage(), "Set profileUpdateMessage for TC_020");
        Assert.assertFalse(testData.getProfileUpdateMessage().isBlank(), "profileUpdateMessage must not be blank");
        Path image = Path.of(testData.getWorkImage()).toAbsolutePath().normalize();
        Assert.assertTrue(Files.isRegularFile(image), "Work image not found: " + image);
        Assert.assertTrue(Files.size(image) > 0, "The TC_020 work image must not be empty");
        myProfilePage.selectRole(testData.getRole());
        int initialWorkCount = myProfilePage.getLastWorkCount();
        int originalPreferredWorkCount = myProfilePage.getPreferredWorkCount();
        Reporter.log("[TC_020] My last two works count before adding: " + initialWorkCount, true);
        Assert.assertEquals(initialWorkCount, 0,
                "TC_020 precondition requires zero entries under My last two works. Use an account with an empty section"
                        + " or remove the previous test work before rerunning; existing works were not removed by this test");
        Assert.assertTrue(myProfilePage.isLastWorkEmptyPlaceholderDisplayed(),
                "The empty work section should display No work items added yet.");
        Reporter.log("[TC_020] Image: " + image.getFileName() + " (" + Files.size(image) + " bytes)", true);
        Reporter.log("[TC_020] Observation delay between steps: " + stepDelayMs + " ms", true);
        boolean refreshedAfterSave = false;
        try {
            Thread.sleep(stepDelayMs);
            myProfilePage.addLastWork();
            Assert.assertEquals(myProfilePage.getLastWorkCount(), 1, "Add work should create exactly one work card");
            Assert.assertEquals(myProfilePage.getFirstLastWorkHeading(), "Work 1", "The new card should be labeled Work 1");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "Adding a last work should not add a preferred work");
            Reporter.log("[TC_020] Work 1 card displayed under My last two works.", true);

            Thread.sleep(stepDelayMs);
            myProfilePage.enterFirstLastWorkTitle(testData.getWorkTitle());
            Assert.assertEquals(myProfilePage.getFirstLastWorkTitle(), testData.getWorkTitle(), "Work title was not entered correctly");
            Reporter.log("[TC_020] Title entered: " + myProfilePage.getFirstLastWorkTitle(), true);

            Thread.sleep(stepDelayMs);
            myProfilePage.enterFirstLastWorkDescription(testData.getWorkDescription());
            Assert.assertEquals(myProfilePage.getFirstLastWorkDescription(), testData.getWorkDescription(),
                    "Work description was not entered correctly");
            Reporter.log("[TC_020] Description entered: " + myProfilePage.getFirstLastWorkDescription(), true);

            Thread.sleep(stepDelayMs);
            String uploadedImageUrl = myProfilePage.uploadFirstLastWorkImage(image.toString());
            softAssert.assertEquals(myProfilePage.getFirstLastWorkImageCounter(), "Images (1/3)",
                    "Uploading one work image should update the counter to Images (1/3)");
            softAssert.assertEquals(myProfilePage.getFirstLastWorkImageUrls().size(), 1, "One work image preview should be displayed");
            softAssert.assertTrue(myProfilePage.areFirstLastWorkImagesLoaded(), "The uploaded work image preview should load");
            Reporter.log("[TC_020] Work image upload finished; counter: " + myProfilePage.getFirstLastWorkImageCounter(), true);

            Thread.sleep(stepDelayMs);
            String submissionResult = myProfilePage.submitAndWaitForLastWorkResult();
            if (myProfilePage.isRegistrationAgreementDisplayed()) {
                myProfilePage.checkSeekerAgreement();
                Reporter.log("[TC_020] Seeker agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                myProfilePage.checkProfessionalAgreement();
                Reporter.log("[TC_020] Professional agreement checkbox selected.", true);
                Thread.sleep(stepDelayMs);
                submissionResult = myProfilePage.confirmAgreementsAndWaitForProfileSaveResult();
            }
            Reporter.log("[TC_020] Actual save result: " + submissionResult, true);
            Thread.sleep(stepDelayMs);
            myProfilePage.reload();
            refreshedAfterSave = true;
            softAssert.assertEquals(submissionResult, testData.getProfileUpdateMessage(),
                    "Saving Work 1 did not display the expected confirmation. Actual result: " + submissionResult);
            Assert.assertEquals(myProfilePage.getRole(), testData.getRole(), "The Professional/Both role did not persist after saving Work 1");
            Assert.assertEquals(myProfilePage.getLastWorkCount(), 1,
                    "Work 1 did not persist after refresh. Actual save result: " + submissionResult);
            softAssert.assertEquals(myProfilePage.getFirstLastWorkHeading(), "Work 1", "The saved card should remain labeled Work 1");
            softAssert.assertEquals(myProfilePage.getFirstLastWorkTitle(), testData.getWorkTitle(), "Work title did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getFirstLastWorkDescription(), testData.getWorkDescription(),
                    "Work description did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getFirstLastWorkImageCounter(), "Images (1/3)",
                    "The work image counter did not persist after refresh");
            softAssert.assertEquals(myProfilePage.getFirstLastWorkImageUrls(), List.of(uploadedImageUrl),
                    "The uploaded work image did not persist after refresh");
            softAssert.assertTrue(myProfilePage.areFirstLastWorkImagesLoaded(), "The saved work image should load after refresh");
            softAssert.assertEquals(myProfilePage.getPreferredWorkCount(), originalPreferredWorkCount,
                    "Saving a last work changed the preferred-work section");
            Reporter.log("[TC_020] Saved Work 1 title: " + myProfilePage.getFirstLastWorkTitle(), true);
            Reporter.log("[TC_020] Saved Work 1 description: " + myProfilePage.getFirstLastWorkDescription(), true);
            Reporter.log("[TC_020] Image counter after refresh: " + myProfilePage.getFirstLastWorkImageCounter(), true);
            Thread.sleep(stepDelayMs);
            setPassReason("Work 1 '" + testData.getWorkTitle() + "' was added under My last two works, displayed Images (1/3),"
                    + " and retained its title, description, and loaded image after saving and refreshing.");
        } finally {
            if (!refreshedAfterSave) {
                myProfilePage.reload();
                Reporter.log("[TC_020] Page refreshed after the incomplete test to clear unsaved work edits.", true);
            }
        }
    }

    private double distanceMeters(double latitudeA, double longitudeA, double latitudeB, double longitudeB) {
        double latitudeDifference = Math.toRadians(latitudeB - latitudeA);
        double longitudeDifference = Math.toRadians(longitudeB - longitudeA);
        double a = Math.pow(Math.sin(latitudeDifference / 2), 2)
                + Math.cos(Math.toRadians(latitudeA)) * Math.cos(Math.toRadians(latitudeB))
                * Math.pow(Math.sin(longitudeDifference / 2), 2);
        return 6_371_000 * 2 * Math.asin(Math.sqrt(Math.min(1, a)));
    }

    private boolean isServiceRadiusWithinRange(String radius, BigDecimal minimum, BigDecimal maximum) {
        if (radius == null) {
            return false;
        }
        // This field is optional; an empty saved value means no radius was set.
        if (radius.isBlank()) {
            return true;
        }
        try {
            BigDecimal value = new BigDecimal(radius);
            return value.compareTo(minimum) >= 0 && value.compareTo(maximum) <= 0;
        } catch (NumberFormatException invalidNumber) {
            return false;
        }
    }

    private boolean isNonNegativeExperience(String experience) {
        if (experience == null) {
            return false;
        }
        if (experience.isBlank()) {
            return true;
        }
        try {
            double value = Double.parseDouble(experience);
            return Double.isFinite(value) && value >= 0;
        } catch (NumberFormatException invalidNumber) {
            return false;
        }
    }

    private void createOversizedImageIfMissing(Path imagePath) throws IOException {
        if (Files.exists(imagePath)) {
            return;
        }
        Files.createDirectories(imagePath.getParent());
        // Noise prevents PNG compression from shrinking this valid image below 10 MB.
        BufferedImage image = new BufferedImage(2048, 2048, BufferedImage.TYPE_INT_RGB);
        int[] pixels = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        Random random = new Random(4004);
        for (int index = 0; index < pixels.length; index++) {
            pixels[index] = random.nextInt(0x1000000);
        }
        if (!ImageIO.write(image, "png", imagePath.toFile())) {
            throw new IOException("Unable to create oversized PNG test image: " + imagePath);
        }
    }
}
