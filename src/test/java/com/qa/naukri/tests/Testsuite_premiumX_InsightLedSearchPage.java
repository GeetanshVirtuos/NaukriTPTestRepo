package com.qa.naukri.tests;

import com.microsoft.playwright.Page;

import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.PremiumXInsightLedSearchPage;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.qa.naukri.xray.Xray;

import java.util.Properties;

public class Testsuite_premiumX_InsightLedSearchPage extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXInsightLedSearchPage ilsp;
    Properties prop;
    LoginPage login;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try{

            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            ilsp = new PremiumXInsightLedSearchPage(generic, page);
            login = new LoginPage(generic, page);

            // Auth
            if(!fastLogin){
                String username = prop.getProperty("talentPulseUsername");
                String password = prop.getProperty("talentPulsePassword");
                login.login(RloginWeb, username, password);
            }
            else{   
                // For Speed : Insert Premium Cookie
                String premiumCookie = prop.getProperty("premiumCookie");
                addCookiesFromJson(premiumCookie, page);
            }
                
            // Navigate to Insight Led Search
            generic.navigateToURL(page, "https://resdex.naukri.com/v3/premiumx?activeTab=insights");
                
            // New Subscription Enabled modal
            String newSubModalHeading = "//span[text()=\"Activation enabled!\"]";
            String newSubModalCloseBtn = "//button[text()=\"Okay, got it\"]";

            // Wait a moment for the page to stabilize/modal to appear
            page.waitForTimeout(5000);

            // Check if the modal heading is visible on the page
            if (page.locator(newSubModalHeading).isVisible()) {
                // If found, click the 'Okay' button to close the modal
                page.locator(newSubModalCloseBtn).click();
                System.out.println("New Subscription Enabled modal found");
            } else {
                System.out.println("New Subscription Enabled modal not found");
            }

            // Resdex Quota Utilisation Policy Modal
            String quotaUtilisationModalHeading = "//div[text()=\"Resdex Quota Utilisation Policy\"]";
            String closequotaUtilisationModal = "//span[text()=\"Okay\"]";

            // Wait a moment for the page to stabilize/modal to appear
            page.waitForTimeout(1000);

            // Check if the modal heading is visible on the page
            if (page.locator(quotaUtilisationModalHeading).isVisible()) {
                // If found, click the 'Okay' button to close the modal
                page.locator(closequotaUtilisationModal).click();
                System.out.println("Resdex Quota Utilisation Policy Modal found");
            } else {
                System.out.println("Resdex Quota Utilisation Policy Modal not found");
            }

            // Resdex Another user logged in Page Locators : Disabled on test account so should not be required
            // String quotaUtilDialogCloseBtn = "//button[text()=\"OK\"]";
            // String quotaUtilResetUserTab = "//span[text()=\"Reset Subuser\"]";
            // String quotaUtilResetLoginBtn = "//input[@value=\"Reset & Login\"]";
            // generic.click(page, quotaUtilDialogCloseBtn);
            // generic.click(page, quotaUtilResetUserTab);
            // generic.click(page, quotaUtilResetLoginBtn);
        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
        }
    }

    @AfterMethod
    public void stopDriver() {
        if(!fastLogin){
            login.logout(); 
        }
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

    @Xray(test = "NIAITM-91389")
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

    @Xray(test = "NIAITM-91390")
    @Test(description = "Verify Boolean AND operator functionality in Keywords field")
    public void Testsuite_Premiumx_002BooleanAndOperatorCheck() {
        try{

            // Perform Boolean AND Search
            ilsp.performBooleanAndSearch();

            // Click Search
            ilsp.clickSearch();

            // Validate result
            boolean isValid = ilsp.isCandidateCountValid();

            if(!isValid){
                throw new AssertionError("Candidate count is not valid or not loaded for Boolean AND search!");
            }

            System.out.println("Test Passed: Boolean AND operator works correctly and results are displayed.");

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91391")
    @Test(description = "Verify Recent Searches functionality with Search Profiles action")
    public void Testsuite_Premiumx_003RecentSearchesValidation() {
        try{

            // Step 1: Precondition
            boolean isAvailable = ilsp.isRecentSearchAvailable();

            if(!isAvailable){
                throw new AssertionError("Unable to test: No previous recent searches available.");
            }

            // Step 2: Structure validation (baseline)
            boolean isValidStructure = ilsp.validateRecentSearchStructure();

            if(!isValidStructure){
                throw new AssertionError("Recent Searches structure is invalid!");
            }

            // Step 3: Click "Search profiles" on first recent search
            ilsp.clickSearchProfilesFromRecent(0);

            // Step 4: Validate candidate count again (same as main search flow)
            boolean isValid = ilsp.isCandidateCountValid();

            if(!isValid){
                throw new AssertionError("Candidate count not displayed after clicking Search Profiles from Recent Searches!");
            }

            System.out.println("Test Passed: Recent Search -> Search Profiles flow works correctly.");

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

}

