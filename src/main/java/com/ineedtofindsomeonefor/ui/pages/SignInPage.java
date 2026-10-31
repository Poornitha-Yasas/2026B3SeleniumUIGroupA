package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SignInPage extends BasePage{

    private By loginEmail = By.id("email");
    private By loginPassword = By.id("password");
    private By loginButton = By.xpath("//button[text()='Sign in']");

    public SignInPage(WebDriver driver) {
        super(driver);
    }

    public void typeLoginEmail(String loginEmailText){
        selenium.type(loginEmail, loginEmailText);
    }

    public void typeLoginPassword(String passwordText){
        selenium.type(loginPassword, passwordText);
    }

    public void clickOnLoginButton(){
        selenium.click(loginButton);
    }


}
