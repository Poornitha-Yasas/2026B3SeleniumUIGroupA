package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page object for the location and profession filters on the search page. */
public class SearchPage extends BasePage {

    private final By locationFilter = By.xpath(
            "//input[@name='location' or @id='location' or @placeholder='Colombo, Kandy...']");
    private final By mainCategoryFilter = By.xpath(
            "//label[normalize-space()='Main category']/following-sibling::select"
                    + " | //select[@name='category' or @name='mainCategory' or @id='category']");
    private final By subCategoryFilter = By.xpath(
            "//label[normalize-space()='Sub-category']/following-sibling::select"
                    + " | //select[@name='subCategory' or @name='subcategory' or @id='subCategory']");
    private final By noResultsMessage =
            By.xpath("//*[normalize-space(text())='No results. Try widening your filters.']");
    private final By searchResults = By.cssSelector("main article");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void setLocationFilter(String location) {
        selenium.type(locationFilter, location);
        selenium.waitUntilUrlContains("location=");
    }

    public String getLocationFilter() {
        return selenium.getValue(locationFilter);
    }

    public String getNoResultsMessage() {
        return selenium.getText(noResultsMessage);
    }

    public int getSearchResultCount() {
        return selenium.findElements(searchResults).size();
    }

    public void clearLocationFilter() {
        selenium.clear(locationFilter);
    }

    public void selectMainCategory(String mainCategory) {
        waitForOption(mainCategoryFilter, mainCategory);
        selenium.selectByVisibleText(mainCategoryFilter, mainCategory);
    }

    public String getMainCategoryFilter() {
        return selenium.getSelectedText(mainCategoryFilter);
    }

    public void selectSubCategory(String subCategory) {
        waitForOption(subCategoryFilter, subCategory);
        selenium.selectByVisibleText(subCategoryFilter, subCategory);
        selenium.waitUntilUrlContains("category_id=");
    }

    public String getSubCategoryFilter() {
        return selenium.getSelectedText(subCategoryFilter);
    }

    public String getSubCategoryFilterValue() {
        return selenium.getAttribute(subCategoryFilter, "value");
    }

    private void waitForOption(By select, String text) {
        By option = By.xpath("(" + select.toString().substring(select.toString().indexOf(':') + 1)
                + ")/option[normalize-space()=" + quoteXPath(text) + "]");
        selenium.waitUntilPresent(option);
    }

    private String quoteXPath(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        return "concat('" + value.replace("'", "',\"'\",'") + "')";
    }
}