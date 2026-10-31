package com.ineedtofindsomeonefor.ui.pages;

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
