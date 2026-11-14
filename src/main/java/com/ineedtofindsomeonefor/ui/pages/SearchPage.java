package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
<<<<<<< HEAD
import org.openqa.selenium.support.ui.Select;

/** Page object for the search filters shared by the area and profession tests. */
public class SearchPage extends BasePage {
    private final By locationFilter = By.xpath("//input[@name='location' or @id='location' or contains(@placeholder,'ocation')]");
    private final By mainCategoryFilter = By.xpath("//select[@name='category' or @name='mainCategory' or @id='category']");
    private final By subCategoryFilter = By.xpath("//select[@name='subCategory' or @name='subcategory' or @id='subCategory']");
=======

public class SearchPage extends BasePage {

    private final By locationFilter = By.cssSelector("input[placeholder='Colombo, Kandy...']");
    private final By mainCategoryFilter = By.xpath("//label[text()='Main category']/following-sibling::select");
    private final By subCategoryFilter = By.xpath("//label[text()='Sub-category']/following-sibling::select");
>>>>>>> 65bf18d942fc1db8c8a21d2e0e560720cb05c9ed

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    public void setLocationFilter(String location) {
        selenium.type(locationFilter, location);
<<<<<<< HEAD
        submitFilterIfPresent();
=======
        selenium.waitUntilUrlContains("location=");
        selenium.waitUntilUrlContains(location);
>>>>>>> 65bf18d942fc1db8c8a21d2e0e560720cb05c9ed
    }

    public String getLocationFilter() {
        return selenium.getValue(locationFilter);
    }

    public void clearLocationFilter() {
        selenium.clear(locationFilter);
<<<<<<< HEAD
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
=======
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
>>>>>>> 65bf18d942fc1db8c8a21d2e0e560720cb05c9ed
