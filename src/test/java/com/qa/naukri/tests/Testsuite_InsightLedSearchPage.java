package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.InsightLedSearchPage;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_InsightLedSearchPage extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    InsightLedSearchPage ilsp;
    Properties prop;
    LoginPage login;

    /*
    * 1) fill keyword Java and hit Enter, repeat for python
    * 2) fill min experience 5 and hit enter, for max: 12
    * 3) fill location Bengaluru and hit enter, repeat for Mumbai
    * 4) Click "Search premium profiles"
    * 5) wait for API to resolve or page to load
    * 5) Verify that totalCandidate Count has loaded and has any digit in the text that it contains
    *       Eg: "<h1>41,762+</h1>"
    * */

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try{
            // Resdex Another user logged in Page Locators
            String quotaUtilDialogCloseBtn = "//button[text()=\"OK\"]";
            String quotaUtilResetUserTab = "//span[text()=\"Reset Subuser\"]";
            String quotaUtilResetLoginBtn = "//input[@value=\"Reset & Login\"]";

            // Go to Insight Led Search from the Premium
//            "//span[contains(text(), \"Insight-led search\")]"

            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            ilsp = new InsightLedSearchPage(generic, page);
            login = new LoginPage(generic, page);

            // Auth
            String username = prop.getProperty("talentPulseUsername");
            String password = prop.getProperty("talentPulsePassword");
            login.login(RloginWeb, username, password);

            // Navigate to Insight Led Search
            generic.navigateToURL(page, "https://resdex.naukri.com/v3/premiumx?activeTab=insights");
            generic.click(page, quotaUtilDialogCloseBtn);
            generic.click(page, quotaUtilResetUserTab);
            generic.click(page, quotaUtilResetLoginBtn);
            generic.navigateToURL(page, "https://resdex.naukri.com/v3/premiumx?activeTab=insights");
        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
        }
    }

    @AfterMethod
    public void stopDriver() {
        login.logout();
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }


    @Test(description = "Insight Led Search Form Check")
    public void Testsuite_Premiumx_001InsightLedSearchFormCheck() {
        try{
            // Fill form
            ilsp.fillForm();

            // Click search
            ilsp.clickSearch();

            // Validate result
            boolean isValid = ilsp.isCandidateCountValid();

            if(!isValid){
                throw new AssertionError("Candidate count is not valid or not loaded!");
            }

            System.out.println("Test Passed: Candidate count is displayed correctly.");

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }




}

