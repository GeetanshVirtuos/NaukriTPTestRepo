package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

/**
 * PremiumX Talent Insights — Location tab: location distribution table only → Resdex SRP.
 */
public class Testsuite_PremiumX_LocationInsights extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXLocationInsightsPage locationPage;
    PremiumXResdexSRPPage resdexPage;
    PremiumXInsightLedSearchPage ilsp;
    Properties prop;
    LoginPage login;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try {

            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            ilsp = new PremiumXInsightLedSearchPage(generic, page);
            login = new LoginPage(generic, page);

            String username = prop.getProperty("talentPulseUsername");
            String password = prop.getProperty("talentPulsePassword");
            login.login(RloginWeb, username, password);

            generic.navigateToURL(page, "https://resdex.naukri.com/v3/premiumx?activeTab=insights");

            String newSubModalHeading = "//span[text()=\"Activation enabled!\"]";
            String newSubModalCloseBtn = "//button[text()=\"Okay, got it\"]";

            page.waitForTimeout(1000);

            if (page.locator(newSubModalHeading).isVisible()) {
                page.locator(newSubModalCloseBtn).click();
                System.out.println("New Subscription Enabled modal found");
            } else {
                System.out.println("New Subscription Enabled modal not found");
            }

            String quotaUtilisationModalHeading = "//div[text()=\"Resdex Quota Utilisation Policy\"]";
            String closequotaUtilisationModal = "//span[text()=\"Okay\"]";

            page.waitForTimeout(1000);

            if (page.locator(quotaUtilisationModalHeading).isVisible()) {
                page.locator(closequotaUtilisationModal).click();
                System.out.println("Resdex Quota Utilisation Policy Modal found");
            } else {
                System.out.println("Resdex Quota Utilisation Policy Modal not found");
            }
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
        }
    }

    @AfterMethod
    public void stopDriver() {
        login.logout();
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

    private void reachLocationInsightsTab() {
        ilsp.fillForm_Sparse();
        ilsp.clickSearch();
        locationPage = new PremiumXLocationInsightsPage(generic, pageLocal.get());
        locationPage.clickTalentInsightsLocationNav();
    }

    @Test(description = "Location distribution table: first data row (page 1) → Resdex")
    public void Testsuite_Premiumx_Loc_001_Table_FirstRow_Page1_ToResdex() {
        try {
            reachLocationInsightsTab();

            int total = locationPage.getTotalCandidatesFromAIHeader();
            String title = locationPage.getDistributionTableFirstDataRowTitle();
            double pct = locationPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = locationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(locationPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Location table first row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Loc_001_Table_FirstRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Test(description = "Location distribution table: last row on page 1 → Resdex")
    public void Testsuite_Premiumx_Loc_002_Table_LastRow_Page1_ToResdex() {
        try {
            reachLocationInsightsTab();

            int total = locationPage.getTotalCandidatesFromAIHeader();
            String title = locationPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = locationPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = locationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(locationPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Location table last row (page 1) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Loc_002_Table_LastRow_Page1_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Test(description = "Location distribution table: last pagination page, first row → Resdex")
    public void Testsuite_Premiumx_Loc_003_Table_LastPage_FirstRow_ToResdex() {
        try {
            reachLocationInsightsTab();

            locationPage.clickDistributionTableLastPaginationPage();

            int total = locationPage.getTotalCandidatesFromAIHeader();
            String title = locationPage.getDistributionTableFirstDataRowTitle();
            double pct = locationPage.getDistributionTableFirstDataRowCandidatePercentage();
            int expected = locationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(locationPage::clickDistributionTableFirstDataRow);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Location table first row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Loc_003_Table_LastPage_FirstRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Test(description = "Location distribution table: last pagination page, last row → Resdex")
    public void Testsuite_Premiumx_Loc_004_Table_LastPage_LastRow_ToResdex() {
        try {
            reachLocationInsightsTab();

            locationPage.clickDistributionTableLastPaginationPage();

            int total = locationPage.getTotalCandidatesFromAIHeader();
            String title = locationPage.getDistributionTableLastDataRowTitleOnCurrentPage();
            double pct = locationPage.getDistributionTableLastDataRowCandidatePercentageOnCurrentPage();
            int expected = locationPage.getExpectedCountFromPercentage(total, pct);

            Page newPage = pageLocal.get().context().waitForPage(locationPage::clickDistributionTableLastDataRowOnCurrentPage);
            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            assertCountsWithinTolerance(expected, resdexPage.getResdexCount(),
                    "Location table last row (last page) — " + title + " (" + pct + "% of " + total + ")");
            System.out.println("Testsuite_Premiumx_Loc_004_Table_LastPage_LastRow_ToResdex passed\nExpected: " + expected + "\nResdex: " + resdexPage.getResdexCount());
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
