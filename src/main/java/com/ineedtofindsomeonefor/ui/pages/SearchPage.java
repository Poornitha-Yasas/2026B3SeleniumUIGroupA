package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SearchPage extends BasePage {

    private final By locationFilter = By.cssSelector("input[placeholder='Colombo, Kandy...']");
    private final By mainCategoryFilter = By.xpath("//label[text()='Main category']/following-sibling::select");
    private final By subCategoryFilter = By.xpath("//label[text()='Sub-category']/following-sibling::select");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void setLocationFilter(String location) {
        selenium.type(locationFilter, location);
        selenium.waitUntilUrlContains("location=");
        selenium.waitUntilUrlContains(location);
    }

    public String getLocationFilter() {
        return selenium.getValue(locationFilter);
    }

    public void clearLocationFilter() {
        selenium.clear(locationFilter);
    }

    public void selectMainCategory(String mainCategory) {
        selenium.waitUntilUrlContains("preferred_currency=");
        selenium.waitUntilPresent(By.xpath("//label[text()='Main category']/following-sibling::select/option[text()='" + mainCategory + "']"));
        selenium.selectByVisibleText(mainCategoryFilter, mainCategory);
    }

    public String getMainCategoryFilter() {
        return selenium.getSelectedText(mainCategoryFilter);
    }

    public void selectSubCategory(String subCategory) {
        selenium.waitUntilPresent(By.xpath("//label[text()='Sub-category']/following-sibling::select/option[text()='" + subCategory + "']"));
        selenium.selectByVisibleText(subCategoryFilter, subCategory);
        selenium.waitUntilUrlContains("category_id=");
    }

    public String getSubCategoryFilter() {
        return selenium.getSelectedText(subCategoryFilter);
    }

    public String getSubCategoryFilterValue() {
        return selenium.getAttribute(subCategoryFilter, "value");
    }
}
//Test comment
