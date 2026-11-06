
package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SearchFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProfessionSpecificSearchTest extends NormalSearchBaseTest{

    private NavigationFunctions navigationFunctions;
    private SearchFunctions searchFunctions;

    public ProfessionSpecificSearchTest() {
        super("TestData/NormalSearch/professionSpecificSearch.json");
    }

    @BeforeClass
    public void initializeFunctions() {
        navigationFunctions = new NavigationFunctions(driver);
        searchFunctions = new SearchFunctions(driver);
    }

    @Test(description = "TC-PROF-001", dataProvider = "commonDataProvider")
    public void verifySearchResultsCanBeFilteredByProfession(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByProfession(
                testData.getMainCategory(), testData.getSubCategory());

        softAssert.assertEquals(searchPage.getMainCategoryFilter(), testData.getMainCategory(),
                "The main category filter should contain the requested category");
        softAssert.assertEquals(searchPage.getSubCategoryFilter(), testData.getSubCategory(),
                "The sub-category filter should contain the requested profession");
    }
}
