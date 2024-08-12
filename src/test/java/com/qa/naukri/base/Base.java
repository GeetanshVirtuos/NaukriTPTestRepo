package com.qa.naukri.base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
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
