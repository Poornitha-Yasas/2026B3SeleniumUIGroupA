package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SearchFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@Epic("INeedToFindSomeoneFor")
@Feature("Area Search")
public class AreaSpecificSearchTest extends NormalSearchBaseTest{

    private NavigationFunctions navigationFunctions;
    private SearchFunctions searchFunctions;

    public AreaSpecificSearchTest() {
        super("TestData/NormalSearch/areaSpecificSearch.json");
    }

    @BeforeClass
    public void initializeFunctions() {
        navigationFunctions = new NavigationFunctions(driver);
        searchFunctions = new SearchFunctions(driver);
    }

    @Test(description = "TC-AREA-001", dataProvider = "commonDataProvider")
    public void verifySearchResultsCanBeFilteredByArea(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getLocationFilter(), testData.getLocation(),
                "The location filter should contain the requested area");
    }

    @Test(description = "TC-AREA-002", dataProvider = "commonDataProvider")
    public void verifyAreaFilterIsAppliedToSearchUrl(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertTrue(driver.getCurrentUrl().contains("location=" + testData.getLocation()),
                "The search URL should contain the requested area");
    }

    @Test(description = "TC-AREA-003", dataProvider = "commonDataProvider")
    public void verifyAreaFilterCanBeChanged(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation("Colombo");
        searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getLocationFilter(), testData.getLocation(),
                "The location filter should show the updated area");
        softAssert.assertTrue(driver.getCurrentUrl().contains(testData.getLocation()),
                "The search URL should be updated to the new area");
    }

    @Test(description = "TC-AREA-004", dataProvider = "commonDataProvider")
    public void verifyAreaFilterCanBeCleared(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());
        searchPage.clearLocationFilter();

        softAssert.assertEquals(searchPage.getLocationFilter(), "",
                "The location filter should be empty after clearing it");
    }

    @Test(description = "TC-AREA-005", dataProvider = "commonDataProvider")
    public void verifyKandyCanBeUsedAsSearchArea(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getLocationFilter(), testData.getLocation(),
                "The location filter should contain the requested area");
        softAssert.assertTrue(driver.getCurrentUrl().contains("location=" + testData.getLocation()),
                "The search URL should contain Kandy as the requested area");
    }

    @Test(description = "TC-AREA-006", dataProvider = "commonDataProvider")
    public void verifyAreaSearchDoesNotApplyProfessionFilter(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertFalse(driver.getCurrentUrl().matches(".*[?&]category_id=[^&]+.*"),
                "Searching by area alone should not apply a profession filter");
    }

    @Test(description = "TC-AREA-007", dataProvider = "commonDataProvider", priority = 1)
    public void verifySpecialCharacterSearchDisplaysNoResultsMessage(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByLocation(testData.getLocation());

        softAssert.assertEquals(searchPage.getNoResultsMessage(),
                "No results. Try widening your filters.",
                "The no-results message should be displayed for a special-character area search");
    }
}
