package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.interactions.Actions;
import java.time.Duration;

public class FilterPanelPage extends BasePage {

    private final By browseProfessionsButton = By.xpath("//a[@href='/search?q=Plumbing']");
    private final By browseFriendLink = By.xpath("//a[@href='/search?q=Study Buddy']");

    private final By studyBuddyIntent = By.xpath("//div[contains(@class,'intent-chips')]//button[normalize-space()='Study Buddy']");
    private final By findFriendIntent = By.xpath("//div[contains(@class,'intent-chips')]//button[normalize-space()='Find a Friend']");
    private final By locationInput = By.xpath("//input[@placeholder='Colombo, Kandy...']");
    private final By mainCategorySelect = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Main category']]//select");
    private final By subCategorySelect = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Sub-category']]//select");
    private final By minRatingInput = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Min rating']]//input");
    private final By searchRadiusInput = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Search radius (km)']]//input");
    private final By map = By.cssSelector("div.leaflet-container");
    private final By selectedMapPin = By.cssSelector(".leaflet-marker-pane .leaflet-marker-icon");
    private final By zoomInButton = By.xpath("//a[contains(@class,'leaflet-control-zoom-in')]");
    private final By zoomOutButton = By.xpath("//a[contains(@class,'leaflet-control-zoom-out')]");
    private final By useMyLocationButton = By.xpath("//button[normalize-space()='Use my location']");
    private final By clearPinButton = By.xpath("//button[normalize-space()='Clear pin']");
    private final By currencySelect = By.xpath("//div[contains(@class,'field')][label[normalize-space()='Preferred currency']]//select");

    public FilterPanelPage(WebDriver driver){
        super(driver);
    }

    public void clickBrowseProfessionals(){
        selenium.click(browseProfessionsButton);
    }

    public void clickBrowseFriends(){
        selenium.click(browseFriendLink);
    }

    public boolean isStudyBuddyIntentDisplayed() {
        return selenium.isDisplayed(studyBuddyIntent);
    }

    public void clickStudyBuddyIntent(){
        selenium.click(studyBuddyIntent);
    }

    public boolean isFindFriendIntentDisplayed() {
        return selenium.isDisplayed(findFriendIntent);
    }

    public void clickFindFriendIntent(){
        selenium.click(findFriendIntent);
    }

    public String getLocationPlaceholder() {
        return selenium.getAttribute(locationInput, "placeholder");
    }

    public void typeLocation(String location){
        selenium.type(locationInput, location);
    }

    public String getLocationValue(){
        return selenium.getValue(locationInput);
    }

    public boolean isMainCategoryDisplayed() {
        return selenium.isDisplayed(mainCategorySelect);
    }

    public WebElement getMainCategoryElement() {
        return selenium.waitUntilVisible(mainCategorySelect);
    }

    public String getSelectMainCategory(){
        return selenium.getSelectedText(mainCategorySelect);
    }

    public void selectMainCategory(String category){
        selenium.selectByVisibleText(mainCategorySelect,category);
    }

    public boolean isSubCategoryDisplayed() {
        return selenium.isDisplayed(subCategorySelect);
    }

    public String getSelectSubCategory(){
        return selenium.getSelectedText(subCategorySelect);
    }

    public void selectSubCategory(String category){
        selenium.selectByVisibleText(subCategorySelect, category);
    }

    public WebElement getSubCategoryElement() {
        return selenium.waitUntilVisible(subCategorySelect);
    }

    public boolean isMinRatingDisplayed() {
        return selenium.isDisplayed(minRatingInput);
    }

    public void typeMinRating(String rating){
        selenium.type(minRatingInput, rating);
    }

    public String getMinRatingValue(){
        return selenium.getValue(minRatingInput);
    }

    public boolean isSearchRadiusDisplayed() {
        return selenium.isDisplayed(searchRadiusInput);
    }

    public void typeSearchRadius(String radius){
        selenium.type(searchRadiusInput, radius);
    }

    public String getSearchRadiusValue(){
        return selenium.getValue(searchRadiusInput);
    }

    public boolean isMapDisplayed(){
        return selenium.isDisplayed(map);
    }

    public boolean isZoomInButtonDisplayed() {
        return selenium.isDisplayed(zoomInButton);
    }

    public void clickZoomInButton(){

        selenium.click(zoomInButton);
    }

    public boolean isZoomOutButtonDisplayed() {
        return selenium.isDisplayed(zoomOutButton);
    }

    public void clickZoomOutButton(){
        selenium.click(zoomOutButton);
    }

    public boolean isUseMyLocationButtonDisplayed() {
        return selenium.isDisplayed(useMyLocationButton);
    }

    public void clickUseMyLocationButton(){
        selenium.click(useMyLocationButton);
    }

    public boolean isSelectedMapPinDisplayed() {
        return selenium.isDisplayed(selectedMapPin);
    }

    public boolean isClearPinButtonDisplayed() {
        return selenium.isDisplayed(clearPinButton);
    }

    public void clickClearPinButton(){
        selenium.click(clearPinButton);
    }

    public void selectLocationOnMap() {

        WebElement mapElement = selenium.waitUntilVisible(map, Duration.ofSeconds(20));

        selenium.scrollToElement(map);

        new Actions(driver).moveToElement(mapElement).click().perform();
    }


    public boolean isCurrencyDisplayed() {
        return selenium.isDisplayed(currencySelect);
    }

    public void selectCurrency(String currency){
        selenium.selectByVisibleText(currencySelect, currency);
    }

    public String getSelectedCurrency(){
        return selenium.getSelectedText(currencySelect);
    }


    private String selectAnotherOption(By locator) {

        Select dropdown =
                new Select(selenium.waitUntilVisible(locator));

        String currentValue =
                dropdown.getFirstSelectedOption().getText().trim();

        for (WebElement option : dropdown.getOptions()) {

            String text = option.getText().trim();
            String value = option.getAttribute("value");

            if (option.isEnabled()
                    && value != null
                    && !value.isBlank()
                    && !text.isBlank()
                    && !text.equals(currentValue)) {

                selenium.selectByVisibleText(locator, text);
                return text;
            }
        }

        throw new IllegalStateException(
                "No alternative option available for: " + locator
        );
    }

    public String selectAnotherMainCategory() {
        return selectAnotherOption(mainCategorySelect);
    }

    public String selectAnotherSubCategory() {
        return selectAnotherOption(subCategorySelect);
    }

    public String selectAnotherCurrency() {
        return selectAnotherOption(currencySelect);
    }
}
