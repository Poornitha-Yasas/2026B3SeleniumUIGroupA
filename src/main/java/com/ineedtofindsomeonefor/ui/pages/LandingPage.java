package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LandingPage extends BasePage{

    private By signInMenuButton = By.linkText("Sign in");
    private final By createAccountButton = By.cssSelector("a[href='/register']");
    private By findMenuButton = By.linkText("Find");
    private By myConsoleLink = By.linkText("My Console");

    public LandingPage(WebDriver driver) {
        super(driver);
    }

    public void clickOnSignInMenuButton(){
        selenium.click(signInMenuButton);
    }

    public void clickOnCreateAccountButton(){
        selenium.click(createAccountButton);
    }

    public void clickOnFindMenuButton(){
        selenium.click(findMenuButton);
    }

    public void clickOnMyConsole(){
        selenium.click(myConsoleLink);
    }
}
