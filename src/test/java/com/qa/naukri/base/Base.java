package com.qa.naukri.base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.UrlProviderPage;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Base {
    protected Page page;
    Browser.NewContextOptions newContextOptions;
    protected PlaywrightFactory playwrightFactory;
    static Properties prop;

    public Base(){
        newContextOptions = new Browser.NewContextOptions();
        playwrightFactory = new PlaywrightFactory();
    }
    @BeforeSuite
    public void createConfigFile() {
        String seleniumExecution = System.getenv("seleniumExecution");
        String username = System.getProperty("user.name");
        System.out.println("Logged-in username: " + username);
        System.out.println("seleniumExecution is " + seleniumExecution);
        if (seleniumExecution == null) {
            Properties prop = new Properties();
            try {
                Properties configProp = UrlProviderPage.loadPropertiesFile();
                String testorLive = configProp.getProperty("TestorLive");
                try (FileOutputStream output = new FileOutputStream("env.properties")) {
                    prop.setProperty("TestorLive", testorLive);
                    prop.setProperty("username", username);
                    prop.store(output, "Test Configuration Properties");
                    System.out.println("env.properties file created successfully.");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }
    protected static Properties initProp()
    {
        try {
            FileInputStream ip = new FileInputStream("./Config.properties");
            prop = new Properties();
            prop.load(ip);
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }catch(Exception e) {
            e.printStackTrace();
        }
        return prop;
    }
    

}
