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
import com.ineedtofindsomeonefor.ui.models.TestData;
import com.ineedtofindsomeonefor.ui.core.BrowserFactory;
import com.ineedtofindsomeonefor.ui.utils.JsonHandler;
import com.ineedtofindsomeonefor.test.listeners.TestResultLogger;
import org.openqa.selenium.WebDriver;
import org.testng.Reporter;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.lang.reflect.Method;
import java.util.List;

@Listeners(TestResultLogger.class)
public class BaseTest {

    protected final String assertionFilePath;

    protected WebDriver driver;
    protected SoftAssert softAssert;

    public BaseTest(String assertionFilePath) {
        this.assertionFilePath = assertionFilePath;
    }

    @BeforeClass(alwaysRun = true)
    public void openBrowser(){
        driver = BrowserFactory.createDriver();
        driver.manage().window().maximize();
        driver.get("https://test.ineedtofindsomeonefor.com/");
    }

    @BeforeMethod(alwaysRun = true)
    public void initializeSoftAssert(){
        softAssert = new SoftAssert();
    }

    // The result listener finalizes these before reporting the test's outcome.
    public void verifySoftAssertions(){
        if (softAssert != null) {
            softAssert.assertAll();
        }
    }

    protected void setPassReason(String reason) {
        Reporter.getCurrentTestResult().setAttribute(TestResultLogger.PASS_REASON_ATTRIBUTE, reason);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser(){
        try {
            BrowserFactory.quitDriver();
        } finally {
            driver = null;
        }
    }

    @DataProvider
    public Object[][] commonDataProvider(Method method){
        String testCaseId = method.getAnnotation(Test.class).description();
        List<TestData> testDataList = JsonHandler.getTestDataListById(assertionFilePath, testCaseId);
        Object[][] testDataArray = new Object[testDataList.size()][1];

        for (int index = 0; index < testDataList.size(); index++) {
            testDataArray[index][0] = testDataList.get(index);
        }

        return testDataArray;
    }
}
