
package com.ineedtofindsomeonefor.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SignInPage extends BasePage {

    private WebDriverWait wait;

    // XPath locators
    private By loginEmail =
            By.xpath("//*[@id='email']");

    private By loginPassword =
            By.xpath("//*[@id='password']");

    private By loginButton =
            By.xpath("//button[contains(text(), 'Sign in')]");

    public SignInPage(WebDriver driver) {
        super(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void typeLoginEmail(String email) {

        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(loginEmail)
        );

        emailField.clear();
        emailField.sendKeys(email);
    }

    public void typeLoginPassword(String password) {

        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(loginPassword)
        );

        passwordField.clear();
        passwordField.sendKeys(password);
    }

    public void clickOnLoginButton() {

        WebElement button = wait.until(
                ExpectedConditions.elementToBeClickable(loginButton)
        );

        button.click();
    }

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
