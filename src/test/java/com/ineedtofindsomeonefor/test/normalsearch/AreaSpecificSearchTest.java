package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SearchFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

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
}
