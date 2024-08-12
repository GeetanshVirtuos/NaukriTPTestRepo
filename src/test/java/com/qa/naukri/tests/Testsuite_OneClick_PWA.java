package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWebPwa;

public class Testsuite_OneClick_PWA extends Base{

        Properties prop;
        GenericFunctionsLibrary generic;
        ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
        String MNRLoginUrl;
        String MNRLogoutUrl;
        String username;
        String password;
        Page page;
        LoginPage login;
        @BeforeMethod
        public void startDriver() throws Exception{
            prop = UrlProviderPage.loadPropertiesFile();
            generic = new GenericFunctionsLibrary();
            pageThreadLocal.set(playwrightFactory.initBrowser(prop,null, true));
            page = pageThreadLocal.get();
            login  = new LoginPage(generic,page);
            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("ERUsername");
            password = prop.getProperty("ERPassword");

        }

        @AfterMethod
        public void stopDriver(){
            page.close();
        }


        @Xray(test = "")
        @Test
        public void Testsuite_OneClick_PWA_LoginFlow(){
            login.login(RloginWebPwa,"sumant.choudhary@naukri.com","Test@1234");
        }
    }

