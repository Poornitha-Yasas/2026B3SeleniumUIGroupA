
package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.FilterPanelFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.openqa.selenium.TimeoutException;
import org.testng.annotations.Test;
import org.testng.Reporter;
import org.testng.SkipException;

import java.time.Duration;

public class FilterPanelSearchTest extends NormalSearchBaseTest {

    public FilterPanelSearchTest() {
        super("TestData/NormalSearch/filterPanelSearch.json");
    }

    private FilterPanelFunctions filterPanelFunctions;
    private static final String PROFESSIONAL_URL = "https://test.ineedtofindsomeonefor.com/search?q=Plumbing";

    private static final String FRIEND_URL = "https://test.ineedtofindsomeonefor.com/search?q=Study%20Buddy";


    @BeforeClass(alwaysRun = true)
    public void initializeFunctions() {
        filterPanelFunctions = new FilterPanelFunctions(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void setupFilterPanel() {

        driver.get("https://test.ineedtofindsomeonefor.com/search?q=Plumbing");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(d -> filterPanelFunctions.isMainCategoryDisplayed());
    }


    @Test(description = "TCFP-001")
    public void verifyFilterPanelControls() {

        softAssert.assertTrue(
                filterPanelFunctions.isMainCategoryDisplayed(),
                "Main category dropdown should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isSubCategoryDisplayed(),
                "Subcategory dropdown should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isMinRatingDisplayed(),
                "Minimum rating input should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isSearchRadiusDisplayed(),
                "Search radius input should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isMapDisplayed(),
                "Map should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isZoomInButtonDisplayed(),
                "Zoom in button should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isZoomOutButtonDisplayed(),
                "Zoom out button should be visible"
        );

        softAssert.assertTrue(
                filterPanelFunctions.isUseMyLocationButtonDisplayed(),
                "Use my location button should be visible"
        );


        softAssert.assertTrue(
                filterPanelFunctions.isPreferredCurrencyDisplayed(),
                "Preferred currency dropdown should be visible"
        );
    }

    @Test(description = "TCFP-002")
    public void verifyMinimumRatingFilter() {

        filterPanelFunctions.enterMinRating("4");


        String actualRating =
                filterPanelFunctions.getMinRatingValue();


        softAssert.assertEquals(
                Double.parseDouble(actualRating), 4.0, 0.0001, "Minimum rating should be 4");
    }


    @Test(description = "TCFP-003")
    public void verifySearchRadiusFilter() {

        filterPanelFunctions.enterSearchRadius("9");

        String actualRadius =
                filterPanelFunctions.getSearchRadiusValue();

        softAssert.assertEquals(
                actualRadius, "9", "Search radius should be 9"
        );
    }

    @Test(description = "TCFP-004", dataProvider = "commonDataProvider")
    public void verifySubCategorySelection(TestData data) {
        filterPanelFunctions.selectMainCategory(data.getMainCategory());
        filterPanelFunctions.selectSubCategory(data.getSubCategory());

        softAssert.assertEquals(filterPanelFunctions.getSelectMainCategory().trim(), data.getMainCategory(),
                "Main category selection failed");
        softAssert.assertEquals(filterPanelFunctions.getSelectSubCategory().trim(), data.getSubCategory(),
                "Subcategory selection failed");
    }

    @Test(description = "TCFP-005", dataProvider = "commonDataProvider")
    public void verifyLocationInput(TestData data) {

        filterPanelFunctions.enterLocation(data.getLocation());

        softAssert.assertEquals(filterPanelFunctions.getLocationValue(), data.getLocation(), "Location input value mismatch");
    }

    @Test(description = "TCFP-006")
    public void verifyPreferredCurrencySelection() {

        String currency = filterPanelFunctions.selectAnotherCurrency();

        softAssert.assertEquals(filterPanelFunctions.getSelectedPreferredCurrency(), currency, "Preferred currency selection failed");
    }

    @Test(description = "TCFP-007")
    public void verifyZoomInButton() {

        boolean zoomInDisplayed = filterPanelFunctions.isZoomInButtonDisplayed();
        softAssert.assertTrue(zoomInDisplayed, "Zoom In button should be displayed");
        if (!zoomInDisplayed) {
            return;
        }

        filterPanelFunctions.clickZoomIn();

        softAssert.assertTrue(filterPanelFunctions.isMapDisplayed(), "Map should remain displayed after Zoom In");
    }

    @Test(description = "TCFP-008")
    public void verifyZoomOutButton() {

        boolean zoomOutDisplayed = filterPanelFunctions.isZoomOutButtonDisplayed();
        softAssert.assertTrue(zoomOutDisplayed, "Zoom Out button should be displayed");
        if (!zoomOutDisplayed) {
            return;
        }

        filterPanelFunctions.clickZoomOut();

        softAssert.assertTrue(filterPanelFunctions.isMapDisplayed(), "Map should remain displayed after Zoom Out");
    }


    @Test(description = "TCFP-009")
    public void verifyUseMyLocationButton() {

        softAssert.assertTrue(filterPanelFunctions.isUseMyLocationButtonDisplayed(), "Use My Location button should be displayed");
    }

    @Test(description = "TCFP-010")
    public void verifyClearPinButton() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(d -> filterPanelFunctions.isMapDisplayed());

        filterPanelFunctions.selectLocationOnMap();

        wait.until(d -> filterPanelFunctions.isSelectedMapPinDisplayed());

        boolean pinDisplayed = filterPanelFunctions.isSelectedMapPinDisplayed();
        softAssert.assertTrue(pinDisplayed, "Selected map pin should appear");
        if (!pinDisplayed) {
            return;
        }

        wait.until(d -> filterPanelFunctions.isClearPinButtonDisplayed());

        filterPanelFunctions.clickClearPin();

        wait.until(d -> !filterPanelFunctions.isSelectedMapPinDisplayed());

        softAssert.assertFalse(filterPanelFunctions.isSelectedMapPinDisplayed(), "Selected pin should disappear after clearing");
    }


    @Test(description = "TCFP-011")
    public void verifyFindFriendIntent() {

        driver.get(FRIEND_URL);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(d -> filterPanelFunctions.getFilterPanelPage().isFindFriendIntentDisplayed());

        boolean intentDisplayed = filterPanelFunctions.getFilterPanelPage().isFindFriendIntentDisplayed();
        softAssert.assertTrue(intentDisplayed, "Find a Friend intent should be displayed");
        if (!intentDisplayed) {
            return;
        }

        filterPanelFunctions.clickFindFriendIntent();
    }

    @Test(description = "TCFP-012")
    public void verifyStudyBuddyIntent() {

        driver.get(FRIEND_URL);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(d ->
                filterPanelFunctions.getFilterPanelPage().isStudyBuddyIntentDisplayed());

        boolean intentDisplayed = filterPanelFunctions.getFilterPanelPage().isStudyBuddyIntentDisplayed();
        softAssert.assertTrue(intentDisplayed, "Study Buddy intent should be displayed");
        if (!intentDisplayed) {
            return;
        }

        filterPanelFunctions.clickStudyBuddyIntent();
    }

    @Test(description = "TCFP-013")
    public void verifyCombinedFilterInputs() {

        filterPanelFunctions.enterMinRating("4");
        filterPanelFunctions.enterSearchRadius("9");

        softAssert.assertEquals(
                Double.parseDouble(filterPanelFunctions.getMinRatingValue()), 4.0, 0.0001, "Minimum rating should equal 4");

        softAssert.assertEquals(
                Double.parseDouble(filterPanelFunctions.getSearchRadiusValue()), 9.0, 0.0001, "Search radius should equal 9");
    }

    @Test(description = "TCFP-014")
    public void verifyNegativeSearchRadiusHtmlValidation() {
        filterPanelFunctions.enterSearchRadius("-5");
        filterPanelFunctions.blurSearchRadius();

        var validation = filterPanelFunctions.getSearchRadiusValidation();
        softAssert.assertEquals(validation.min(), "1", "Search radius should declare an HTML minimum of 1");
        softAssert.assertTrue(validation.willValidate(), "Search radius should participate in HTML validation");
        softAssert.assertTrue(validation.rangeUnderflow(), "Negative search radius should flag HTML range underflow");
        softAssert.assertFalse(validation.valid(), "Negative search radius should be invalid under HTML constraints");
    }

    @Test(description = "TCFP-015")
    public void verifyNonNumericSearchRadiusHtmlInput() {
        filterPanelFunctions.enterSearchRadius("abc");
        var afterEntry = filterPanelFunctions.getSearchRadiusValidation();
        filterPanelFunctions.blurSearchRadius();
        var afterBlur = filterPanelFunctions.getSearchRadiusValidation();

        softAssert.assertEquals(afterEntry.type(), "number", "Search radius should use an HTML numeric input");
        softAssert.assertEquals(afterEntry.value(), "", "Alphabetic characters should not be retained by the numeric input");
        softAssert.assertEquals(afterBlur.value(), "", "Search radius should remain empty after blur");
        softAssert.assertTrue(afterBlur.valid(), "An empty optional radius should satisfy HTML constraints");
    }

    @Test(description = "TCFP-016")
    public void verifyNegativeMinimumRatingHtmlValidation() {
        filterPanelFunctions.enterMinRating("-1");
        filterPanelFunctions.blurMinRating();

        var validation = filterPanelFunctions.getMinRatingValidation();
        softAssert.assertEquals(validation.min(), "0", "Minimum rating should declare an HTML minimum of 0");
        softAssert.assertTrue(validation.willValidate(), "Minimum rating should participate in HTML validation");
        softAssert.assertTrue(validation.rangeUnderflow(), "Negative minimum rating should flag HTML range underflow");
        softAssert.assertFalse(validation.valid(), "Negative minimum rating should be invalid under HTML constraints");
    }

    @Test(description = "TCFP-017")
    public void verifyMinimumRatingAboveRangeHtmlValidation() {
        filterPanelFunctions.enterMinRating("6");
        filterPanelFunctions.blurMinRating();

        var validation = filterPanelFunctions.getMinRatingValidation();
        softAssert.assertEquals(validation.max(), "5", "Minimum rating should declare an HTML maximum of 5");
        softAssert.assertTrue(validation.willValidate(), "Minimum rating should participate in HTML validation");
        softAssert.assertTrue(validation.rangeOverflow(), "Minimum rating above 5 should flag HTML range overflow");
        softAssert.assertFalse(validation.valid(), "Minimum rating above 5 should be invalid under HTML constraints");
    }


    @Test(description = "TCFP-018", dataProvider = "commonDataProvider", groups = {"filter-panel-diagnostic"})
    public void verifyDependentSubCategoryWhenMainCategoryChanges(TestData data) {
        String homeAndOffice = data.getMainCategory();
        String plumbing = data.getSubCategory();
        String education = "Education";

        filterPanelFunctions.selectMainCategory(homeAndOffice);
        String initialMainCategory = filterPanelFunctions.getSelectMainCategory().trim();
        softAssert.assertEquals(initialMainCategory, homeAndOffice,
                "Home & Office Services must be selected before choosing Plumbing");
        if (!homeAndOffice.equals(initialMainCategory)) {
            return;
        }

        filterPanelFunctions.selectSubCategory(plumbing);
        String initialSubCategory = filterPanelFunctions.getSelectSubCategory().trim();
        softAssert.assertEquals(initialSubCategory, plumbing,
                "Plumbing must be selected before changing Main Category");
        if (!plumbing.equals(initialSubCategory)) {
            return;
        }
        var previousOptions = filterPanelFunctions.getAvailableSubCategories();

        filterPanelFunctions.selectMainCategory(education);
        var subCategory = filterPanelFunctions.waitForSubCategoryRefresh(previousOptions);
        Reporter.log("TCFP-018 - After selecting Education, available subcategories: "
                + subCategory.availableOptions() + ", selected label: [" + subCategory.selectedLabel()
                + "], selected value: [" + subCategory.selectedValue() + "]", true);

        String selectedMainCategory = filterPanelFunctions.getSelectMainCategory().trim();
        boolean plumbingAvailable = subCategory.availableOptions().contains(plumbing);
        softAssert.assertEquals(selectedMainCategory, education, "Education should be selected");
        softAssert.assertFalse(plumbingAvailable,
                "Plumbing should no longer be selectable under Education");
        softAssert.assertNotEquals(subCategory.selectedLabel(), plumbing,
                "Plumbing should no longer be selected under Education");


        if (!education.equals(selectedMainCategory) || plumbingAvailable
                || plumbing.equals(subCategory.selectedLabel())) {
            return;
        }
        throw new SkipException("TCFP-018 - The dropdown state was logged. "
                + "The expected Subcategory reset behavior requires confirmation.");
    }

    @Test(description = "TCFP-019", dataProvider = "commonDataProvider")
    public void verifyNoMatchingProfessionals(TestData data) {
        String noMatchLocation = data.getLocation();
        int baselineCount = filterPanelFunctions.waitForVisibleSearchResults();
        Reporter.log("TCFP-019 - Visible professional results before filtering: " + baselineCount, true);

        filterPanelFunctions.enterLocation(noMatchLocation);
        try {
            filterPanelFunctions.waitForNoSearchResults(noMatchLocation);
        } catch (TimeoutException timeout) {
            softAssert.fail("Search did not show the empty state with zero visible results for "
                    + noMatchLocation, timeout);
        }
    }

    @Test(description = "TCFP-020", dataProvider = "commonDataProvider", groups = {"filter-panel-diagnostic"})
    public void investigateUnknownLocationHandling(TestData data) {
        String unknownLocation = data.getLocation();
        var beforeEntry = filterPanelFunctions.observeLocation();
        filterPanelFunctions.enterLocation(unknownLocation);
        var afterEntry = filterPanelFunctions.observeLocation();
        filterPanelFunctions.blurLocation();
        var afterBlur = filterPanelFunctions.observeLocation();

        Reporter.log("TCFP-020 - Before entry: " + beforeEntry, true);
        Reporter.log("TCFP-020 - After entering " + unknownLocation + ": " + afterEntry, true);
        Reporter.log("TCFP-020 - After blur: " + afterBlur, true);

        var invalidAfterEntry = afterEntry.invalidCoordinateParameters();
        var invalidAfterBlur = afterBlur.invalidCoordinateParameters();
        softAssert.assertTrue(invalidAfterEntry.isEmpty(),
                "Search URL should not contain invalid coordinates after entry: " + invalidAfterEntry);
        softAssert.assertTrue(invalidAfterBlur.isEmpty(),
                "Search URL should not contain invalid coordinates after blur: " + invalidAfterBlur);
        if (!invalidAfterEntry.isEmpty() || !invalidAfterBlur.isEmpty()) {
            return;
        }
        throw new SkipException("TCFP-020 - Autocomplete and validation behavior require confirmation. "
                + "The diagnostic checks URL coordinates only.");
    }

    @Test(description = "TCFP-021", dataProvider = "commonDataProvider")
    public void verifyAutomaticProfessionalFiltering(TestData data) {
        String location = data.getLocation();
        String mainCategory = data.getMainCategory();
        String subCategory = data.getSubCategory();

        filterPanelFunctions.waitForVisibleSearchResults();
        var baseline = filterPanelFunctions.observeProfessionalResults();
        boolean matchingBaselineCard = baseline.cards().stream().anyMatch(card -> card.matches(subCategory, location));
        boolean excludedBaselineCard = baseline.cards().stream()
                .anyMatch(card -> !card.profession().isBlank() && !card.location().isBlank()
                        && !card.matches(subCategory, location));
        if (!matchingBaselineCard || !excludedBaselineCard) {
            throw new SkipException("TCFP-021 requires a baseline with a matching card and a card that should be excluded.");
        }

        filterPanelFunctions.enterLocation(location);
        filterPanelFunctions.waitForAppliedLocation(location);
        filterPanelFunctions.selectMainCategory(mainCategory);
        filterPanelFunctions.selectSubCategory(subCategory);
        filterPanelFunctions.waitForAppliedLocation(location);
        var filtered = filterPanelFunctions.observeProfessionalResults();

        String actualMain = filterPanelFunctions.getSelectMainCategory().trim();
        String actualSub = filterPanelFunctions.getSelectSubCategory().trim();
        String actualLocation = filterPanelFunctions.getLocationValue();
        softAssert.assertEquals(actualMain, mainCategory, "Main category should remain selected after filtering");
        softAssert.assertEquals(actualSub, subCategory, "Subcategory should remain selected after filtering");
        softAssert.assertEquals(actualLocation, location, "Location should remain applied after filtering");

        softAssert.assertFalse(filtered.emptyStateVisible(), "The matching baseline professional should remain available");
        softAssert.assertFalse(filtered.cards().isEmpty(), "Filtered results should contain a matching professional card");
        for (var card : filtered.cards()) {
            softAssert.assertEquals(card.profession(), subCategory, "Result card should display the selected profession");
            softAssert.assertEquals(card.location(), location, "Result card should display the selected location");
        }
        Reporter.log("TCFP-021 - Baseline cards: " + baseline.cards()
                + ", filtered cards: " + filtered.cards(), true);
    }

}
