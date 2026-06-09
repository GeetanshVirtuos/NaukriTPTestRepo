package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.SameSiteAttribute;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.PremiumXInsightLedSearchPage;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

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
            // String username = prop.getProperty("talentPulseUsername");
            // String password = prop.getProperty("talentPulsePassword");
            // login.login(RloginWeb, username, password);

            // For Speed : Insert Premium Cookie
            // generic.navigateToURL(page, "https://www.naukri.com/recruit/login");
            // generic.navigateToURL(page, "https://fast.com/");
            String premiumCookie = prop.getProperty("premiumCookie");
            // System.out.println(premiumCookie);
            addCookiesFromJson(premiumCookie);

            // Navigate to Insight Led Search
            System.out.println("58: Redirecting now to Insight Led Search");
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
//            String quotaUtilDialogCloseBtn = "//button[text()=\"OK\"]";
//            String quotaUtilResetUserTab = "//span[text()=\"Reset Subuser\"]";
//            String quotaUtilResetLoginBtn = "//input[@value=\"Reset & Login\"]";
//            generic.click(page, quotaUtilDialogCloseBtn);
//            generic.click(page, quotaUtilResetUserTab);
//            generic.click(page, quotaUtilResetLoginBtn);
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

    private void addCookiesFromJson(String cookieJson) {
        if (cookieJson == null || cookieJson.trim().isEmpty()) {
            throw new IllegalArgumentException("premiumCookie is not configured in Config.properties");
        }

        // Properties file stores the value as "[{...}]" with wrapping quotes — strip them
        String json = cookieJson.trim();
        if (json.startsWith("\"") && json.endsWith("\"")) {
            json = json.substring(1, json.length() - 1);
        }

        JSONArray arr = new JSONArray(json);
        List<Cookie> cookies = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject c = arr.getJSONObject(i);
            Cookie cookie = new Cookie(c.getString("name"), c.optString("value", ""))
                    .setDomain(c.optString("domain", ".naukri.com"))
                    .setPath(c.optString("path", "/"))
                    .setExpires(c.optDouble("expirationDate", -1))
                    .setHttpOnly(c.optBoolean("httpOnly", false))
                    .setSecure(c.optBoolean("secure", false));

            if (!c.isNull("sameSite")) {
                try {
                    cookie.setSameSite(SameSiteAttribute.valueOf(c.getString("sameSite").toUpperCase(Locale.ENGLISH)));
                } catch (IllegalArgumentException ignored) {
                    // Unknown sameSite value from Chrome (e.g. "no_restriction") — skip it
                }
            }

            cookies.add(cookie);
        }

        try{
            page.context().addCookies(cookies);
            cookies.forEach(c -> System.out.println("  " + c.name + "=" + c.value + " [domain=" + c.domain + "]"));
            System.out.println("Cookies added successfully: " + cookies.size() + " cookies");
        } catch (Exception e){
            System.out.println("Error adding cookies: " + e);
        }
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

