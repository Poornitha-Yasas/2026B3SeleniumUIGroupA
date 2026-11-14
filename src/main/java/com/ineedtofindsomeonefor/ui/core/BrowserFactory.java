package com.ineedtofindsomeonefor.ui.core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;


import java.util.List;
import java.util.Map;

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
        ChromeOptions options = new ChromeOptions();
        // Keep real location-provider requests available in the fresh test
        // profile, using Chrome's normal permission path.
        options.setExperimentalOption("excludeSwitches", List.of("disable-background-networking", "test-type"));
        options.setExperimentalOption("prefs", Map.of("profile.default_content_setting_values.geolocation", 1));
        WebDriver driver = new ChromeDriver(options);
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
