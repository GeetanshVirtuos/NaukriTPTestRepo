package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.qa.naukri.xray.Xray;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

/**
 * PremiumX Talent Insights — Institute tab: institute distribution table only → Resdex SRP.
 */
public class Testsuite_PremiumX_InstituteInsights extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXInstituteInsightsPage institutePage;
    PremiumXResdexSRPPage resdexPage;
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
                String username = prop.getProperty("PremiumXUsername");
                String password = prop.getProperty("PremiumXPassword");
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


    private void reachInstituteInsightsTab() {
        ilsp.fillForm();
        ilsp.clickSearch();
        institutePage = new PremiumXInstituteInsightsPage(generic, pageLocal.get());
        institutePage.clickTalentInsightsInstituteNav();
    }

    @Xray(test = "NIAITM-91429")
    @Test(description = "Institute distribution table: first data row (page 1) → Resdex")
    public void Testsuite_Premiumx_Inst_001_Table_FirstRow_Page1_ToResdex() {
        try {
            reachInstituteInsightsTab();

            int total = institutePage.getTotalCandidatesFromAIHeader();
            String title = institutePage.getDistributionTableFirstDataRowTitle();
            double pct = institutePage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = institutePage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(institutePage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Institute table first row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Inst_001_Table_FirstRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91430")
    @Test(description = "Institute distribution table: last row on page 1 → Resdex")
    public void Testsuite_Premiumx_Inst_002_Table_LastRow_Page1_ToResdex() {
        try {
            reachInstituteInsightsTab();

            int total = institutePage.getTotalCandidatesFromAIHeader();
            String title = institutePage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = institutePage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = institutePage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(institutePage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Institute table last row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Inst_002_Table_LastRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91431")
    @Test(description = "Institute distribution table: last pagination page, first row → Resdex")
    public void Testsuite_Premiumx_Inst_003_Table_LastPage_FirstRow_ToResdex() {
        try {
            reachInstituteInsightsTab();

            institutePage.clickDistributionTableLastPaginationPage();

            int total = institutePage.getTotalCandidatesFromAIHeader();
            String title = institutePage.getDistributionTableFirstDataRowTitle();
            double pct = institutePage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = institutePage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(institutePage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Institute table first row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Inst_003_Table_LastPage_FirstRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91432")
    @Test(description = "Institute distribution table: last pagination page, last row → Resdex")
    public void Testsuite_Premiumx_Inst_004_Table_LastPage_LastRow_ToResdex() {
        try {
            reachInstituteInsightsTab();

            institutePage.clickDistributionTableLastPaginationPage();

            int total = institutePage.getTotalCandidatesFromAIHeader();
            String title = institutePage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = institutePage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = institutePage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(institutePage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Institute table last row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Inst_004_Table_LastPage_LastRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Test(description = "Institute AI-relevance sort: premium institutes appear before non-premium (pages 1 & 2)")
    public void Testsuite_Premiumx_Inst_005_AIRelevance_PremiumInstitutesSortedFirst() {
        try {
            reachInstituteInsightsTab();

            institutePage.selectSortByAIRelevance();   // Step 1: sort by AI relevance
            institutePage.selectPageSize50();           // Step 2: show 50 per page
            
            System.out.println("240: ");
            
            // Step 3: collect all institute names from page 1
            List<String> uiInstitutes = new ArrayList<>(institutePage.readAllInstituteNamesOnCurrentPage());

            // Steps 4 & 5: navigate to page 2 and append names
            institutePage.clickPaginationPage2();
            uiInstitutes.addAll(institutePage.readAllInstituteNamesOnCurrentPage());

            System.out.println("Testsuite_Premiumx_Inst_005 — total institutes read: " + uiInstitutes.size());

            // Step 6: verify ordering — premium institutes must all come before non-premium ones
            Set<String> premiumSet = institutePage.getPremiumInstitutesSet();
            boolean seenNonPremium = false;
            List<String> violations = new ArrayList<>();
            for (String name : uiInstitutes) {
                boolean isPremium = premiumSet.contains(name);
                if (!isPremium) {
                    seenNonPremium = true;
                } else if (seenNonPremium) {
                    // A premium institute appeared after a non-premium one — ordering is broken
                    violations.add(name);
                }
            }

            Assert.assertTrue(violations.isEmpty(),
                    "Premium institutes found after non-premium ones (ordering violated): " + violations);
            System.out.println("Testsuite_Premiumx_Inst_005 passed | "
                    + uiInstitutes.size() + " institutes checked, 0 ordering violations.");
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    private void assertCountsWithinTolerance(int expectedCount, int actualCount, String context) {
        final double allowedDeltaPercentage = 3.0;
        int absoluteDelta = Math.abs(expectedCount - actualCount);

        double actualDeltaPercentage;
        if (expectedCount == 0) {
            actualDeltaPercentage = actualCount == 0 ? 0.0 : 100.0;
        } else {
            actualDeltaPercentage = (absoluteDelta * 100.0) / expectedCount;
        }

        if (actualDeltaPercentage > allowedDeltaPercentage) {
            throw new AssertionError(
                    "Count mismatch for " + context +
                            " | Expected: " + expectedCount +
                            " | Actual: " + actualCount +
                            " | Allowed Deviation: +/-" + allowedDeltaPercentage + "%" +
                            " | Actual Deviation: " + String.format("%.2f", actualDeltaPercentage) + "%" +
                            " | Absolute Delta: " + absoluteDelta
            );
        }
    }
}
