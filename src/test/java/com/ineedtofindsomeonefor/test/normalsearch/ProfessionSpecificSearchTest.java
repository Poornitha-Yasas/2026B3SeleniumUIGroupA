
package com.ineedtofindsomeonefor.test.normalsearch;

import com.ineedtofindsomeonefor.ui.functions.NavigationFunctions;
import com.ineedtofindsomeonefor.ui.functions.SearchFunctions;
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

@Epic("INeedToFindSomeoneFor")
@Feature("Profession Search")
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

    @BeforeMethod(alwaysRun = true)
    public void resetSearchState() {
        // Re-mount the search page for every test. Find may navigate to the
        // already-open SPA route without resetting its previous filter values.
        driver.get("https://test.ineedtofindsomeonefor.com/");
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

    @Test(description = "TC-PROF-002", dataProvider = "commonDataProvider")
    public void verifyProfessionFilterIsAppliedToSearchUrl(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        searchFunctions.searchByProfession(testData.getMainCategory(), testData.getSubCategory());

        softAssert.assertTrue(driver.getCurrentUrl().matches(".*[?&]category_id=[^&]+.*"),
                "The search URL should contain a category_id for the selected profession");
    }

    @Test(description = "TC-PROF-003", dataProvider = "commonDataProvider")
    public void verifyMainCategorySelectionDoesNotApplyProfessionFilter(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = new SearchPage(driver);
        searchPage.selectMainCategory(testData.getMainCategory());

        softAssert.assertEquals(searchPage.getMainCategoryFilter(), testData.getMainCategory(),
                "The main category filter should contain the requested category");
        softAssert.assertFalse(driver.getCurrentUrl().matches(".*[?&]category_id=[^&]+.*"),
                "The search URL should not contain a profession until a sub-category is selected");
    }

    @Test(description = "TC-PROF-004", dataProvider = "commonDataProvider")
    public void verifySelectedProfessionIdIsAppliedToSearchUrl(TestData testData) {
        // The landing-page Find link can leave this test on the home route
        // when the full suite has repeatedly remounted the SPA. Open the
        // search route directly and wait until its category options are ready.
        driver.get("https://test.ineedtofindsomeonefor.com/search");
        By mainCategoryOption = By.xpath("//label[normalize-space()='Main category']/following-sibling::select"
                + "/option[normalize-space()='" + testData.getMainCategory() + "']");
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .withMessage("Search page did not load the main category option: " + testData.getMainCategory())
                .until(ignored -> !driver.findElements(mainCategoryOption).isEmpty());

        SearchPage searchPage = searchFunctions.searchByProfession(
                testData.getMainCategory(), testData.getSubCategory());
        String selectedProfessionId = searchPage.getSubCategoryFilterValue();

        softAssert.assertTrue(driver.getCurrentUrl().contains("category_id=" + selectedProfessionId),
                "The search URL should use the selected profession's category id");
    }

    @Test(description = "TC-PROF-005", dataProvider = "commonDataProvider",
            expectedExceptions = IllegalStateException.class)
    public void verifyUnknownProfessionCannotBeSelected(TestData testData) {
        // Load the search route directly so this validation test reaches the
        // invalid sub-category check even after repeated SPA navigation in a suite run.
        driver.get("https://test.ineedtofindsomeonefor.com/search");
        By mainCategoryOption = By.xpath("//label[normalize-space()='Main category']/following-sibling::select"
                + "/option[normalize-space()='" + testData.getMainCategory() + "']");
        new WebDriverWait(driver, Duration.ofSeconds(20))
                .withMessage("Search page did not load the main category option: " + testData.getMainCategory())
                .until(ignored -> !driver.findElements(mainCategoryOption).isEmpty());

        SearchPage searchPage = new SearchPage(driver);
        searchPage.selectMainCategory(testData.getMainCategory());
        searchPage.selectSubCategory(testData.getSubCategory());
    }

    @Test(description = "TC-PROF-006", dataProvider = "commonDataProvider",
            expectedExceptions = TimeoutException.class)
    public void verifyUnknownMainCategoryCannotBeSelected(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = new SearchPage(driver);
        searchPage.selectMainCategory(testData.getMainCategory());
    }

    @Test(description = "TC-PROF-007", dataProvider = "commonDataProvider")
    public void verifySelectingProfessionAgainDoesNotDuplicateUrlParameter(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByProfession(
                testData.getMainCategory(), testData.getSubCategory());
        searchPage.selectSubCategory(testData.getSubCategory());

        long categoryIdParameterCount = java.util.Arrays.stream(driver.getCurrentUrl().split("[?&]"))
                .filter(parameter -> parameter.startsWith("category_id="))
                .count();
        softAssert.assertEquals(categoryIdParameterCount, 1L,
                "The search URL should contain category_id only once");
    }

    @Test(description = "TC-PROF-008", dataProvider = "commonDataProvider", priority = 1)
    public void verifyMathTutorSearchDisplaysResults(TestData testData) {
        navigationFunctions.navigateToSearchPage();
        SearchPage searchPage = searchFunctions.searchByProfession(
                testData.getMainCategory(), testData.getSubCategory());

        softAssert.assertEquals(searchPage.getSubCategoryFilter(), testData.getSubCategory(),
                "The Mathematics profession should be selected");
        softAssert.assertTrue(searchPage.getSearchResultCount() > 0,
                "At least one Math tutor search result should be displayed");
    }
}
