package com.ineedtofindsomeonefor.ui.functions;

import com.ineedtofindsomeonefor.ui.pages.SignInPage;
import org.openqa.selenium.WebDriver;

public class SignInFunctions {

    private SignInPage signInPage;

    public SignInFunctions(WebDriver driver) {
        signInPage = new SignInPage(driver);
    }

    public void performLogin(String email, String password) {

        signInPage.typeLoginEmail(email);

        signInPage.typeLoginPassword(password);

        signInPage.clickOnLoginButton();
    }
}
