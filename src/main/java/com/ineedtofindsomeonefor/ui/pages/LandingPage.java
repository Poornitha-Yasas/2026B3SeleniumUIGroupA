package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LandingPage extends BasePage{

    private By signInMenuButton = By.linkText("Sign in");

    public LandingPage(WebDriver driver) {
        super(driver);
    }

    public void clickOnSignInMenuButton(){
        selenium.click(signInMenuButton);
    }

}
