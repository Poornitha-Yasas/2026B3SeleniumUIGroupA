package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.SearchPage;
import org.openqa.selenium.WebDriver;

public class SearchFunctions {

    private final SearchPage searchPage;

    public SearchFunctions(WebDriver driver) {
        this.searchPage = new SearchPage(driver);
    }

    public SearchPage searchByLocation(String location) {
        searchPage.setLocationFilter(location);
        return searchPage;
    }

    public SearchPage searchByProfession(String mainCategory, String subCategory) {
        searchPage.selectMainCategory(mainCategory);
        searchPage.selectSubCategory(subCategory);
        return searchPage;
    }
}
