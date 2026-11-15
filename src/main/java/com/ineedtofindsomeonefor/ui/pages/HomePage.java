package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public class HomePage extends BasePage{
    SignInPage signInPage;

    private By greetingText = By.xpath("//span[@class='user-identity']");

    public HomePage(WebDriver driver) {

        super(driver);
    }

    public String getGreetingText(){

        return selenium.getText(greetingText);
    }

}
