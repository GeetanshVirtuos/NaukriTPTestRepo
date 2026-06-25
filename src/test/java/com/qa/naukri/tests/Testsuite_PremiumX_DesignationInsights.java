package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.qa.naukri.xray.Xray;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

/**
 * PremiumX Talent Insights — Designation tab: charts and designation distribution table → Resdex SRP.
 */
public class Testsuite_PremiumX_DesignationInsights extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXDesignationInsightsPage designationPage;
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


    private void reachDesignationInsightsTab() {
        ilsp.fillForm();
        ilsp.clickSearch();
        designationPage = new PremiumXDesignationInsightsPage(generic, pageLocal.get());
        designationPage.clickTalentInsightsDesignationNav();
    }

    @Xray(test = "NIAITM-91433")
    @Test(description = "Top designations chart (Candidates axis): hover first bar for %, click bar → Resdex count match")
    public void Testsuite_Premiumx_DI_001_TopDesignations_CandidatesAxis_BarToResdex() {
        try {
            reachDesignationInsightsTab();

            int total = designationPage.getTotalCandidatesFromSummaryCard();
            designationPage.selectTopDesignationsCandidatesTab();
            designationPage.hoverFirstTopDesignationsBar();
            double pct = designationPage.getBarChartTooltipCandidatesPercentage();
            int expected = designationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(designationPage::clickFirstTopDesignationsBar);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Top designations (Candidates axis) first bar (" + pct + "% of " + total + ")");
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    // FT on hold: Bug on Salary View, candidate % not visible (present in Figma though)
    @Xray(test = "NIAITM-91434")
    @Test(description = "Top designations chart (Salary axis): use Candidates-axis % for same bar, click Salary bar → Resdex count match")
    public void Testsuite_Premiumx_DI_002_TopDesignations_SalaryAxis_BarToResdex() {
        try {
            reachDesignationInsightsTab();

            int total = designationPage.getTotalCandidatesFromSummaryCard();
            designationPage.selectTopDesignationsCandidatesTab();
            designationPage.hoverFirstTopDesignationsBar();
            double pct = designationPage.getBarChartTooltipCandidatesPercentage();
            int expected = designationPage.getExpectedCountFromPercentage(total, pct);

            designationPage.selectTopDesignationsSalaryTab();

            Page newPage = pageLocal.get().context().waitForPage(designationPage::clickFirstTopDesignationsBar);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Top designations (Salary axis) first bar — expected from " + pct + "% of " + total);
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91435")
    @Test(description = "Designation distribution table: first data row → Resdex")
    public void Testsuite_Premiumx_DI_003_Table_FirstRow_ToResdex() {
        try {
            reachDesignationInsightsTab();

            int total = designationPage.getTotalCandidatesFromSummaryCard();
            String title = designationPage.getDistributionTableFirstDataRowTitle();
            double pct = designationPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = designationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(designationPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Designation table first row — " + title + " (" + pct + "% of " + total + ")");
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91436")
    @Test(description = "Designation distribution table: last row on page 1 → Resdex")
    public void Testsuite_Premiumx_DI_004_Table_LastRow_Page1_ToResdex() {
        try {
            reachDesignationInsightsTab();

            int total = designationPage.getTotalCandidatesFromSummaryCard();
            String title = designationPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = designationPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = designationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(designationPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Designation table last row (page 1) — " + title + " (" + pct + "% of " + total + ")");
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91437")
    @Test(description = "Designation distribution table: go to last page, first row → Resdex")
    public void Testsuite_Premiumx_DI_005_Table_LastPage_FirstRow_ToResdex() {
        try {
            reachDesignationInsightsTab();

            designationPage.clickDistributionTableLastPaginationPage();

            int total = designationPage.getTotalCandidatesFromSummaryCard();
            String title = designationPage.getDistributionTableFirstDataRowTitle();
            double pct = designationPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = designationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(designationPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Designation table first row (last page) — " + title + " (" + pct + "% of " + total + ")");
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91438")
    @Test(description = "Designation distribution table: go to last page, last row → Resdex")
    public void Testsuite_Premiumx_DI_006_Table_LastPage_LastRow_ToResdex() {
        try {
            reachDesignationInsightsTab();

            designationPage.clickDistributionTableLastPaginationPage();

            int total = designationPage.getTotalCandidatesFromSummaryCard();
            String title = designationPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = designationPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = designationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(designationPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Designation table last row (last page) — " + title + " (" + pct + "% of " + total + ")");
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
