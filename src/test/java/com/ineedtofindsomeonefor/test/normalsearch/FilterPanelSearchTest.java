
package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.FilterPanelFunctions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;

import java.time.Duration;

public class FilterPanelSearchTest extends NormalSearchBaseTest {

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


    @Test(description = "TCFP -001")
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

    @Test(description = "TCFP-002 - Verify Minimum Rating input")
    public void verifyMinimumRatingFilter() {

        filterPanelFunctions.enterMinRating("4");


        String actualRating =
                filterPanelFunctions.getMinRatingValue();


        softAssert.assertEquals(
                Double.parseDouble(actualRating), 4.0, 0.0001, "Minimum rating should be 4");
    }


    @Test(description = "TCFP-003 - Verify Search Radius input")
    public void verifySearchRadiusFilter() {

        filterPanelFunctions.enterSearchRadius("9");

        String actualRadius =
                filterPanelFunctions.getSearchRadiusValue();

        softAssert.assertEquals(
                actualRadius, "9", "Search radius should be 9"
        );
    }

    @Test(description = "TCFP-004")
    public void verifySubCategorySelection() {

            WebDriverWait wait = new WebDriverWait(
                    driver, Duration.ofSeconds(20));

            System.out.println("Current URL: " + driver.getCurrentUrl());

            // Step 1: Wait until Home & Office Services loads
            wait.until(d -> {

                Select mainDropdown = new Select(
                        filterPanelFunctions.getFilterPanelPage()
                                .getMainCategoryElement()
                );

                return mainDropdown.getOptions()
                        .stream()
                        .anyMatch(option ->
                                option.getText().trim()
                                        .equals("Home & Office Services")
                        );
            });

            // Step 2: Print loaded Main Categories
            Select mainDropdown = new Select(
                    filterPanelFunctions.getFilterPanelPage()
                            .getMainCategoryElement()
            );

            System.out.println("Available Main Categories:");

            for (org.openqa.selenium.WebElement option :
                    mainDropdown.getOptions()) {

                System.out.println("[" + option.getText() + "]");
            }

            // Step 3: Select Main Category
            filterPanelFunctions.selectMainCategory(
                    "Home & Office Services"
            );

            // Step 4: Wait for Plumbing Subcategory
            wait.until(d -> {

                Select subDropdown = new Select(
                        filterPanelFunctions.getFilterPanelPage()
                                .getSubCategoryElement()
                );

                return subDropdown.getOptions()
                        .stream()
                        .anyMatch(option ->
                                option.isEnabled()
                                        && option.getText().trim()
                                        .equals("Plumbing")
                        );
            });

            // Step 5: Select Subcategory
            filterPanelFunctions.selectSubCategory("Plumbing");

            // Step 6: Verify Main Category
            softAssert.assertEquals(
                    filterPanelFunctions.getSelectMainCategory().trim(),
                    "Home & Office Services",
                    "Main category selection failed"
            );

            // Step 7: Verify Subcategory
            softAssert.assertEquals(
                    filterPanelFunctions.getSelectSubCategory().trim(),
                    "Plumbing",
                    "Subcategory selection failed"
            );
        }

    @Test(description = "TCFP-005")
    public void verifyLocationInput() {

        filterPanelFunctions.enterLocation("Colombo");

        softAssert.assertEquals(filterPanelFunctions.getLocationValue(), "Colombo", "Location input value mismatch");
    }

    @Test(description = "TCFP-006")
    public void verifyPreferredCurrencySelection() {

        String currency = filterPanelFunctions.selectAnotherCurrency();

        softAssert.assertEquals(filterPanelFunctions.getSelectedPreferredCurrency(), currency, "Preferred currency selection failed");
    }

    @Test(description = "TCFP-007")
    public void verifyZoomInButton() {

        softAssert.assertTrue(filterPanelFunctions.isZoomInButtonDisplayed(), "Zoom In button should be displayed");

        filterPanelFunctions.clickZoomIn();

        softAssert.assertTrue(filterPanelFunctions.isMapDisplayed(), "Map should remain displayed after Zoom In");
    }

    @Test(description = "TCFP-008")
    public void verifyZoomOutButton() {

        softAssert.assertTrue(filterPanelFunctions.isZoomOutButtonDisplayed(), "Zoom Out button should be displayed");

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

        softAssert.assertTrue(filterPanelFunctions.isSelectedMapPinDisplayed(), "Selected map pin should appear");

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

        softAssert.assertTrue(filterPanelFunctions.getFilterPanelPage().isFindFriendIntentDisplayed(), "Find a Friend intent should be displayed");

        filterPanelFunctions.clickFindFriendIntent();
    }

    @Test(description = "TCFP-012")
    public void verifyStudyBuddyIntent() {

        driver.get(FRIEND_URL);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.until(d ->
                filterPanelFunctions.getFilterPanelPage().isStudyBuddyIntentDisplayed());

        softAssert.assertTrue(
                filterPanelFunctions.getFilterPanelPage().isStudyBuddyIntentDisplayed(), "Study Buddy intent should be displayed");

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

}
