package com.ineedtofindsomeonefor.ui.pages;

import com.ineedtofindsomeonefor.ui.utils.Waitutils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class BasePage {

    protected WebDriver driver;
    protected Waitutils wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new Waitutils(driver);
    }

    protected WebElement find(By locator) {
        return wait.waitForVisibility(locator);
    }

    protected void click(By locator) {
        wait.waitForClickability(locator).click();
    }

    protected void enterText(By locator, String text) {
        WebElement element = find(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return find(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty()
                && driver.findElements(locator).get(0).isDisplayed();
    }
}
import org.openqa.selenium.WebDriver;
import com.ineedtofindsomeonefor.ui.selenium.SeleniumCardrige;

public class BasePage {

    protected final WebDriver driver;
    protected final SeleniumCardrige selenium;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.selenium = new SeleniumCardrige();
    }
}
