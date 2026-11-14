package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class BothRegisterPage extends BasePage{

    private final By bothRegisterEmail = By.xpath("//label[text()=\"Email\"]/following-sibling::input");
    private final By bothRegisterPassword = By.xpath("//label[text()=\"Password\"]/following-sibling::input");
    private final By bothDisplayName = By.xpath("//label[text()=\"Display name\"]/following-sibling::input");
    private final By bothRole = By.xpath("//input[@value=\"both\"]");
    private final By bothSpecialCategory =  By.xpath("//label[text()=\"Category\"]/following-sibling::select");
    private final By bothSubCategory = By.xpath("//label[text()=\"Sub-category\"]/following-sibling::select");
    private final By bothExperiencedYears =  By.xpath("//label[text()=\"Experience (years)\"]/following-sibling::input");
    private final By bothHourlyRate = By.xpath("//label[text()=\"Hourly rate\"]/following-sibling::input");
    private final By bothPrimaryWorkArea =  By.xpath("//input[@placeholder=\"e.g., Colombo 05\"]");
    private final By bothPreferredArea  =   By.xpath("//input[@placeholder=\"e.g., Nugegoda, Rajagiriya, Battaramulla\"]");
    private final By bothRateCurrency = By.xpath("//label[text()=\"Rate currency\"]/following-sibling::select");
    private final By bothServiceRadius = By.xpath("//label[text()=\"Service radius (km)\"]/following-sibling::input");
    private final By bothServiceLocationPin =  By.xpath("//label[text()=\"Service location pin\"]/following-sibling::div");
    private final By bothUseMyLocation =  By.xpath("//button[text()=\"Use my location\"]");
    private final By bothClearPin = By.xpath("//button[text()=\"Clear pin\"]");
    private final By bothCity = By.xpath("//label[text()=\"City\"]/following-sibling::input");
    private final By bothCountry  = By.xpath("//label[text()=\"Country\"]/following-sibling::input");
    private final By bothBio =  By.xpath("//label[text()=\"Bio\"]/following-sibling::textarea");
    private final By bothCreateAccountButton =  By.xpath("//button[text()=\"Create account\"]");

    public BothRegisterPage(WebDriver driver){
        super(driver);
    }

    public void typeBothRegisterEmail(String bothRegisterEmailText){
        selenium.type(bothRegisterEmail,bothRegisterEmailText);
    }

    public void typeBothRegisterPassword(String bothRegisterPasswordText){
        selenium.type(bothRegisterPassword,bothRegisterPasswordText);
    }

    public void typeBothDisplayName(String bothDisplayNameText){
        selenium.type(bothDisplayName,bothDisplayNameText);
    }

    public void selectRegisteringAs(String registeringAs) {
        if (registeringAs == null || !registeringAs.equalsIgnoreCase("both")) {
            throw new IllegalArgumentException("Unsupported registering type: " + registeringAs);
        }

        selenium.click(bothRole);
    }

    public void selectBothSpecialCategory(String bothSpecialCategoryDropdown){
        selenium.selectByVisibleTextWhenAvailable(bothSpecialCategory,bothSpecialCategoryDropdown);
    }

    public void selectBothSubCategory(String bothSubCategoryDropdown){
        selenium.selectByVisibleTextWhenAvailable(bothSubCategory,bothSubCategoryDropdown);
    }

    public void typeBothExperience(String bothExperienceText){
        selenium.type(bothExperiencedYears,bothExperienceText);
    }

    public void typeBothHourlyRate(String bothHourlyRateText){
        selenium.type(bothHourlyRate,bothHourlyRateText);
    }

    public void typeBothPrimaryWorkArea(String bothPrimaryWorkAreaText){
        selenium.type(bothPrimaryWorkArea,bothPrimaryWorkAreaText);
    }

    public void typeBothPreferredArea(String bothPreferredAreaText){
        selenium.type(bothPreferredArea,bothPreferredAreaText);
    }

    public void selectBothRateCurrency(String bothRateCurrencyDropdown){
        selenium.selectByVisibleText(bothRateCurrency,bothRateCurrencyDropdown);
    }

    public void typeBothServiceRadius(String bothServiceRadiusText){
        selenium.type(bothServiceRadius,bothServiceRadiusText);
    }

    public void clickBothServiceLocationPin(){
        selenium.click(bothServiceLocationPin);
    }

    public void clickBothUseMyLocation(){
        selenium.click(bothUseMyLocation);
    }

    public void clickBothClearPin(){
        selenium.click(bothClearPin);
    }

    public void typeBothCity(String bothCityText){
        selenium.type(bothCity,bothCityText);
    }

    public void typeBothCountry(String bothCountryText){
        selenium.clear(bothCountry);
        selenium.type(bothCountry,bothCountryText);
    }

    public void typeBothBio(String bothBioText){
        selenium.type(bothBio,bothBioText);
    }


    public void clickBothCreateAccountButton() {
        selenium.click(bothCreateAccountButton);
    }

    public String getBothCreateAccountButtonText() {
        return selenium.getText(bothCreateAccountButton);
    }

}
