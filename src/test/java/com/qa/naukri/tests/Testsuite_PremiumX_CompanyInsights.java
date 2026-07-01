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
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

/**
 * PremiumX Talent Insights — Company tab: company distribution table only → Resdex SRP.
 */
public class Testsuite_PremiumX_CompanyInsights extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXCompanyInsightsPage companyPage;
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
                String username = prop.getProperty("premiumXUsername");
                String password = prop.getProperty("premiumXPassword");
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


    private void reachCompanyInsightsTab() {
        ilsp.fillForm();
        ilsp.clickSearch();
        companyPage = new PremiumXCompanyInsightsPage(generic, pageLocal.get());
        companyPage.clickTalentInsightsCompanyNav();
    }

    @Xray(test = "NIAITM-91443")
    @Test(description = "Company distribution table: first data row (page 1) → Resdex")
    public void Testsuite_Premiumx_Comp_001_Table_FirstRow_Page1_ToResdex() {
        try {
            reachCompanyInsightsTab();

            int total = companyPage.getTotalCandidatesFromAIHeader();
            String title = companyPage.getDistributionTableFirstDataRowTitle();
            double pct = companyPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = companyPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(companyPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Company table first row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Comp_001_Table_FirstRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91444")
    @Test(description = "Company distribution table: last row on page 1 → Resdex")
    public void Testsuite_Premiumx_Comp_002_Table_LastRow_Page1_ToResdex() {
        try {
            reachCompanyInsightsTab();

            int total = companyPage.getTotalCandidatesFromAIHeader();
            String title = companyPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = companyPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = companyPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(companyPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Company table last row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Comp_002_Table_LastRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91445")
    @Test(description = "Company distribution table: last pagination page, first row → Resdex")
    public void Testsuite_Premiumx_Comp_003_Table_LastPage_FirstRow_ToResdex() {
        try {
            reachCompanyInsightsTab();

            companyPage.clickDistributionTableLastPaginationPage();

            int total = companyPage.getTotalCandidatesFromAIHeader();
            String title = companyPage.getDistributionTableFirstDataRowTitle();
            double pct = companyPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = companyPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(companyPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Company table first row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Comp_003_Table_LastPage_FirstRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91446")
    @Test(description = "Company distribution table: last pagination page, last row → Resdex")
    public void Testsuite_Premiumx_Comp_004_Table_LastPage_LastRow_ToResdex() {
        try {
            reachCompanyInsightsTab();

            companyPage.clickDistributionTableLastPaginationPage();

            int total = companyPage.getTotalCandidatesFromAIHeader();
            String title = companyPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = companyPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = companyPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(companyPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Company table last row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Comp_004_Table_LastPage_LastRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Test(description = "Company AI-relevance sort should match Median-CTC descending order (top 30)")
    public void Testsuite_Premiumx_Comp_005_AIRelevance_SortedByMedianCTC() {
        try {
            reachCompanyInsightsTab();

            // Steps 2-3: Sort by Candidates, show 40 per page
            companyPage.selectSortByCandidates();
            companyPage.selectPageSize40();

            // Step 4: Capture first 30 rows with Median CTC while sorted by Candidates
            List<PremiumXCompanyInsightsPage.CompanyRow> candidatesSortedRows =
                    companyPage.readTopNCompanyRows(30);
            System.out.println("Captured " + candidatesSortedRows.size() + " rows sorted by Candidates: " + candidatesSortedRows);

            // Step 5: Derive expected order — sort captured rows by Median CTC descending
            List<PremiumXCompanyInsightsPage.CompanyRow> expectedOrder = candidatesSortedRows.stream()
                    .sorted(Comparator.comparingDouble(
                            (PremiumXCompanyInsightsPage.CompanyRow r) -> r.medianCtcLakhs).reversed())
                    .collect(Collectors.toList());

            // Step 6: Switch to AI-relevance sort
            companyPage.selectSortByAIRelevance();

            // Step 7: Read first 30 rows from AI-relevance UI
            List<PremiumXCompanyInsightsPage.CompanyRow> uiRows =
                    companyPage.readTopNCompanyRows(30);
            System.out.println("AI-relevance rows: " + uiRows);

            // Assertion A: Same set of 30 companies present in both views
            Set<String> expectedNames = expectedOrder.stream()
                    .map(r -> r.name).collect(Collectors.toCollection(HashSet::new));
            Set<String> uiNames = uiRows.stream()
                    .map(r -> r.name).collect(Collectors.toCollection(HashSet::new));
            Assert.assertEquals(uiNames, expectedNames,
                    "AI-relevance view contains different companies than Candidates-sorted view");

            // Assertion B: UI is in non-increasing Median-CTC order
            // Companies with equal CTC may appear in any relative order among themselves.
            List<String> violations = new ArrayList<>();
            for (int i = 0; i < uiRows.size() - 1; i++) {
                PremiumXCompanyInsightsPage.CompanyRow a = uiRows.get(i);
                PremiumXCompanyInsightsPage.CompanyRow b = uiRows.get(i + 1);
                if (a.medianCtcLakhs < b.medianCtcLakhs) {
                    violations.add(String.format(
                            "[%d] %s (\u20b9%.1fL) < [%d] %s (\u20b9%.1fL)",
                            i, a.name, a.medianCtcLakhs,
                            i + 1, b.name, b.medianCtcLakhs));
                }
            }
            Assert.assertTrue(violations.isEmpty(),
                    "Median-CTC order violated in AI-relevance view:\n" + String.join("\n", violations));

            System.out.println("Testsuite_Premiumx_Comp_005 passed | "
                    + uiRows.size() + " companies verified in non-increasing CTC order.");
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
