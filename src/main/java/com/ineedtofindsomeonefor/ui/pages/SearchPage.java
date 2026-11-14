package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

/** Page object for the search filters shared by the area and profession tests. */
public class SearchPage extends BasePage {
    private final By locationFilter = By.xpath("//input[@name='location' or @id='location' or contains(@placeholder,'ocation')]");
    private final By mainCategoryFilter = By.xpath("//select[@name='category' or @name='mainCategory' or @id='category']");
    private final By subCategoryFilter = By.xpath("//select[@name='subCategory' or @name='subcategory' or @id='subCategory']");

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void setLocationFilter(String location) {
        selenium.type(locationFilter, location);
        submitFilterIfPresent();
    }

    public String getLocationFilter() {
        return selenium.getValue(locationFilter);
    }

    public void clearLocationFilter() {
        selenium.clear(locationFilter);
        submitFilterIfPresent();
    }

    public void selectMainCategory(String category) {
        new Select(selenium.waitUntilVisible(mainCategoryFilter)).selectByVisibleText(category);
    }

    public String getMainCategoryFilter() {
        return new Select(selenium.waitUntilVisible(mainCategoryFilter)).getFirstSelectedOption().getText().trim();
    }

    public void selectSubCategory(String subCategory) {
        new Select(selenium.waitUntilVisible(subCategoryFilter)).selectByVisibleText(subCategory);
        submitFilterIfPresent();
    }

    public String getSubCategoryFilter() {
        return new Select(selenium.waitUntilVisible(subCategoryFilter)).getFirstSelectedOption().getText().trim();
    }

    public String getSubCategoryFilterValue() {
        return new Select(selenium.waitUntilVisible(subCategoryFilter)).getFirstSelectedOption().getDomAttribute("value");
    }

    private void submitFilterIfPresent() {
        By submit = By.xpath("//button[@type='submit' and (contains(normalize-space(),'Search') or contains(normalize-space(),'Apply'))]");
        if (selenium.isDisplayed(submit)) {
            selenium.click(submit);
        }
    }
}
