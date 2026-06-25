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

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

/**
 * PremiumX Talent Insights — Salary tab: salary curve and trends widgets → Resdex SRP via "View Candidates".
 */
public class Testsuite_PremiumX_SalaryInsights extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXSalaryInsightsPage salaryPage;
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


    private void reachSalaryInsightsTab() {
        ilsp.fillForm();
        ilsp.clickSearch();
        salaryPage = new PremiumXSalaryInsightsPage(generic, pageLocal.get());
        salaryPage.clickTalentInsightsSalaryNav();
    }

    /**
     * Salary curve: hover one of the percentile dots, assert the tooltip exposes
     * "X.X% of candidates earn less than ₹ Y Lakhs" and the View Candidates CTA opens Resdex.
     */
    @Xray(test = "NIAITM-91409")
    @Test(description = "Salary curve: hover percentile dot → tooltip text valid → View Candidates → Resdex SRP")
    public void Testsuite_Premiumx_Sal_001_SalaryCurve_DotTooltip_ToResdex() {
        try {
            reachSalaryInsightsTab();

            // Use the 25% dot (index 1) — same as the example tooltip text the spec showed.
            int percentileIndex = 1;
            salaryPage.hoverSalaryCurveDot(percentileIndex);

            String tooltip = salaryPage.getSalaryCurveTooltipText();
            System.out.println("Salary curve tooltip: " + tooltip);

            int total = salaryPage.getTotalCandidatesFromAIHeader();
            double pct = salaryPage.extractTooltipPercentage(tooltip);

            Assert.assertTrue(pct > 0 && pct <= 100,
                    "Salary curve tooltip percentage out of range: " + pct);

            int expected = salaryPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context()
                    .waitForPage(salaryPage::clickSalaryCurveViewCandidates);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();

            assertCountsWithinTolerance(expected, resdexCount, "Salary graph count - (" + pct + "% of " + total + ")" );

            System.out.println("Testsuite_Premiumx_Sal_001_SalaryCurve_DotTooltip_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexCount);
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    /**
     * Trends — Median CTC view: hover a dot, then
     * "View Candidates" opens the Resdex SRP.
     */
    @Xray(test = "NIAITM-91410")
    @Test(description = "Trends (Median CTC): hover dot → tooltip text valid → View Candidates → Resdex SRP")
    public void Testsuite_Premiumx_Sal_002_Trends_MedianCTC_ToResdex() {
        try {
            reachSalaryInsightsTab();

            // "Median CTC" is the default view — selecting it explicitly is a defensive no-op
            // that also ensures stability if the default ever changes.
            salaryPage.selectTrendsMedianCTCTab();

            // Mid-range bucket (4th of 7 experience buckets); index 3 picks the first series dot at it.
            int dotIndex = 3;
            salaryPage.hoverTrendsDot(dotIndex);

            String tooltip = salaryPage.getTrendsTooltipText();
            System.out.println("Trends (Median CTC) tooltip: " + tooltip);

            int total = salaryPage.getTotalCandidatesFromAIHeader();
            double pct = salaryPage.extractTooltipPercentage(tooltip);
            Assert.assertTrue(pct > 0 && pct <= 100,
                    "Trends (Median CTC) tooltip percentage out of range: " + pct);

            int expected = salaryPage.getExpectedCountFromPercentage(total, pct);
            Page newPage = pageLocal.get().context()
                    .waitForPage(salaryPage::clickTrendsViewCandidates);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();

            assertCountsWithinTolerance(expected, resdexCount, "Salary graph count - (" + pct + "% of " + total + ")" );
            System.out.println("Testsuite_Premiumx_Sal_001_SalaryCurve_DotTooltip_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexCount);
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    /**
     * Trends — Distribution view: switch to the Distribution sub-tab, hover a dot,
     * assert tooltip is valid, then "View Candidates" opens the Resdex SRP.
     */
    @Xray(test = "NIAITM-91411")
    @Test(description = "Trends (Distribution): switch tab → hover dot → tooltip valid → View Candidates → Resdex SRP")
    public void Testsuite_Premiumx_Sal_003_Trends_Distribution_ToResdex() {
        try {
            reachSalaryInsightsTab();

            salaryPage.selectTrendsDistributionTab();

            int dotIndex = 3;
            salaryPage.hoverTrendsDot(dotIndex);

            String tooltip = salaryPage.getTrendsTooltipText();
            System.out.println("Trends (Distribution) tooltip: " + tooltip);

            int total = salaryPage.getTotalCandidatesFromAIHeader();
            double pct = salaryPage.extractTooltipPercentage(tooltip);
            Assert.assertTrue(pct > 0 && pct <= 100,
                    "Trends (Distribution) tooltip percentage out of range: " + pct);

            int expected = salaryPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context()
                    .waitForPage(salaryPage::clickTrendsViewCandidates);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(expected, resdexCount, "Salary graph count - (" + pct + "% of " + total + ")" );
            System.out.println("Testsuite_Premiumx_Sal_001_SalaryCurve_DotTooltip_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexCount);
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    // ============================================================
    // Talent matrix — adding a SECONDARY dimension column
    // ============================================================

    /** Talent matrix (Company column added) — first cell click opens Resdex SRP with matching count. */
    @Xray(test = "NIAITM-91412")
    @Test(description = "Talent matrix (Add Company column): first cell → Resdex SRP with matching count")
    public void Testsuite_Premiumx_Sal_004_TalentMatrix_AddCompany_FirstCell_ToResdex() {
        runTalentMatrixAddColumnFirstCellTest("Company", "Sal_004");
    }

    /** Talent matrix (Company column added) — last cell click opens Resdex SRP with matching count. */
    @Xray(test = "NIAITM-91413")
    @Test(description = "Talent matrix (Add Company column): last cell → Resdex SRP with matching count")
    public void Testsuite_Premiumx_Sal_005_TalentMatrix_AddCompany_LastCell_ToResdex() {
        runTalentMatrixAddColumnLastCellTest("Company", "Sal_005");
    }

    /** Talent matrix (Industry column added) — first cell click opens Resdex SRP with matching count. */
    @Xray(test = "NIAITM-91414")
    @Test(description = "Talent matrix (Add Industry column): first cell → Resdex SRP with matching count")
    public void Testsuite_Premiumx_Sal_006_TalentMatrix_AddIndustry_FirstCell_ToResdex() {
        runTalentMatrixAddColumnFirstCellTest("Industry", "Sal_006");
    }

    /** Talent matrix (Department column added) — first cell click opens Resdex SRP with matching count. */
    @Xray(test = "NIAITM-91415")
    @Test(description = "Talent matrix (Add Department column): first cell → Resdex SRP with matching count")
    public void Testsuite_Premiumx_Sal_007_TalentMatrix_AddDepartment_FirstCell_ToResdex() {
        runTalentMatrixAddColumnFirstCellTest("Department", "Sal_007");
    }

    /** Talent matrix (Designation column added) — first cell click opens Resdex SRP with matching count. */
    @Xray(test = "NIAITM-91416")
    @Test(description = "Talent matrix (Add Designation column): first cell → Resdex SRP with matching count")
    public void Testsuite_Premiumx_Sal_008_TalentMatrix_AddDesignation_FirstCell_ToResdex() {
        runTalentMatrixAddColumnFirstCellTest("Designation", "Sal_008");
    }

    /**
     * Shared driver: navigate to the Salary tab, add the requested secondary
     * column, click the first data cell, and assert the Resdex SRP count
     * matches {@code total × cellPercentage} within tolerance.
     */
    private void runTalentMatrixAddColumnFirstCellTest(String columnName, String testTag) {
        try {
            reachSalaryInsightsTab();

            // Read the universe BEFORE navigating to the Salary tab's matrix
            // section — it lives in the AI strip near the top of the page.
            int totalCount = salaryPage.getTotalCandidatesFromAIHeader();

            salaryPage.addSalaryMatrixSecondaryColumn(columnName);

            double pct = salaryPage.getTalentMatrixFirstCellCandidatePercentage();
            int expectedCount = salaryPage.getExpectedCountFromPercentage(totalCount, pct);

            Page newPage = pageLocal.get().context()
                    .waitForPage(salaryPage::clickTalentMatrixFirstDataCell);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Talent matrix (Add " + columnName + ") - first cell ("
                            + pct + "% of " + totalCount + ")"
            );

            System.out.println("Testsuite_Premiumx_" + testTag
                    + " passed | column=" + columnName
                    + " | cell% = " + pct + " | expected=" + expectedCount
                    + " | Resdex count=" + resdexCount);
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    /**
     * Shared driver: navigate to the Salary tab, add the requested secondary
     * column, click the LAST data cell, and assert the Resdex SRP count
     * matches within tolerance.
     */
    private void runTalentMatrixAddColumnLastCellTest(String columnName, String testTag) {
        try {
            reachSalaryInsightsTab();

            int totalCount = salaryPage.getTotalCandidatesFromAIHeader();

            salaryPage.addSalaryMatrixSecondaryColumn(columnName);

            double pct = salaryPage.getTalentMatrixLastCellCandidatePercentage();
            int expectedCount = salaryPage.getExpectedCountFromPercentage(totalCount, pct);

            Page newPage = pageLocal.get().context()
                    .waitForPage(salaryPage::clickTalentMatrixLastDataCell);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Talent matrix (Add " + columnName + ") - last cell ("
                            + pct + "% of " + totalCount + ")"
            );

            System.out.println("Testsuite_Premiumx_" + testTag
                    + " passed | column=" + columnName
                    + " | cell% = " + pct + " | expected=" + expectedCount
                    + " | Resdex count=" + resdexCount);
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    private static void assertCountsWithinTolerance(int expectedCount, int actualCount, String context) {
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
                    "Count mismatch for " + context
                            + " | Expected: " + expectedCount
                            + " | Actual: " + actualCount
                            + " | Allowed Deviation: +/-" + allowedDeltaPercentage + "%"
                            + " | Actual Deviation: " + String.format("%.2f", actualDeltaPercentage) + "%"
                            + " | Absolute Delta: " + absoluteDelta
            );
        }
    }
}
