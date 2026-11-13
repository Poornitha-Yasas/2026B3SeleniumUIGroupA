package com.ineedtofindsomeonefor.test;

import com.ineedtofindsomeonefor.ui.core.BrowserFactory;
import com.ineedtofindsomeonefor.ui.functions.SignInFunctions;
import com.ineedtofindsomeonefor.ui.utils.ConfigReader;
import com.ineedtofindsomeonefor.ui.utils.TestData;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.openqa.selenium.By;

public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {

        // Initialize browser
        BrowserFactory.initializeDriver();

        driver = BrowserFactory.getDriver();

        if (driver == null) {
            throw new RuntimeException(
                    "WebDriver initialization failed!"
            );
        }

        // Open sign-in page
        String loginUrl = ConfigReader.getProperty("loginurl");

        driver.get(loginUrl);

        // Create sign-in functions object
        SignInFunctions signInFunctions =
                new SignInFunctions(driver);

        // Perform login
        signInFunctions.performLogin(
                TestData.EMAIL,
                TestData.PASSWORD
        );

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("========== LOGIN DEBUG ==========");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        System.out.println("Page content:");
        System.out.println(
                driver.findElement(By.tagName("body")).getText()
        );

        System.out.println("=================================");
    }





    @AfterMethod
    public void tearDown() {

        // Close browser
        BrowserFactory.quitDriver();
    }
}
