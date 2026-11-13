package com.ineedtofindsomeonefor.ui.core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class BrowserFactory {

    private static WebDriver driver;

    public static WebDriver getDriver() {
        return driver;
    }

    public static void initializeDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
    }

    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}

public class BrowserFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private BrowserFactory(){}

    public static WebDriver createDriver(){
        if (DRIVER.get() != null) {
            throw new IllegalStateException("Driver is already initialized for this thread");
        }
        WebDriver driver = new ChromeDriver();
        setDriver(driver);
        return driver;
    }

    public static void setDriver(WebDriver driver){
        if(driver == null){
            throw new RuntimeException("Driver cannot be null...");
        }
        DRIVER.set(driver);
    }

    public static WebDriver getDriver(){
        WebDriver driver = DRIVER.get();
        if(driver == null){
            throw new RuntimeException("Driver is not initialized...");
        }
        return driver;
    }

    public static void quitDriver(){
        WebDriver driver = DRIVER.get();
        try{
            if(driver != null){
                driver.quit();
            }
        }finally {
            DRIVER.remove();
        }
    }

}
