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
 * PremiumX Talent Insights — Department (farea) tab: department distribution table only → Resdex SRP.
 */
public class Testsuite_PremiumX_DepartmentInsights extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXDepartmentInsightsPage departmentPage;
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


    private void reachDepartmentInsightsTab() {
        ilsp.fillForm();
        ilsp.clickSearch();
        departmentPage = new PremiumXDepartmentInsightsPage(generic, pageLocal.get());
        departmentPage.clickTalentInsightsDepartmentNav();
    }

    @Xray(test = "NIAITM-91439")
    @Test(description = "Department distribution table: first data row (page 1) → Resdex")
    public void Testsuite_Premiumx_Dept_001_Table_FirstRow_Page1_ToResdex() {
        try {
            reachDepartmentInsightsTab();

            int total = departmentPage.getTotalCandidatesFromAIHeader();
            String title = departmentPage.getDistributionTableFirstDataRowTitle();
            double pct = departmentPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = departmentPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(departmentPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Department table first row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Dept_001_Table_FirstRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91440")
    @Test(description = "Department distribution table: last row on page 1 → Resdex")
    public void Testsuite_Premiumx_Dept_002_Table_LastRow_Page1_ToResdex() {
        try {
            reachDepartmentInsightsTab();

            int total = departmentPage.getTotalCandidatesFromAIHeader();
            String title = departmentPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = departmentPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = departmentPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(departmentPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Department table last row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Dept_002_Table_LastRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91441")
    @Test(description = "Department distribution table: last pagination page, first row → Resdex")
    public void Testsuite_Premiumx_Dept_003_Table_LastPage_FirstRow_ToResdex() {
        try {
            reachDepartmentInsightsTab();

            departmentPage.clickDistributionTableLastPaginationPage();

            int total = departmentPage.getTotalCandidatesFromAIHeader();
            String title = departmentPage.getDistributionTableFirstDataRowTitle();
            double pct = departmentPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = departmentPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(departmentPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Department table first row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Dept_003_Table_LastPage_FirstRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91442")
    @Test(description = "Department distribution table: last pagination page, last row → Resdex")
    public void Testsuite_Premiumx_Dept_004_Table_LastPage_LastRow_ToResdex() {
        try {
            reachDepartmentInsightsTab();

            departmentPage.clickDistributionTableLastPaginationPage();

            int total = departmentPage.getTotalCandidatesFromAIHeader();
            String title = departmentPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = departmentPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = departmentPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(departmentPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Department table last row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Dept_004_Table_LastPage_LastRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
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
