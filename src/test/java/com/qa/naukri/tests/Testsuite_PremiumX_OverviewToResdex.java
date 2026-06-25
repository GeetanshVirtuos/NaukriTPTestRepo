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

public class Testsuite_PremiumX_OverviewToResdex extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXOverviewPage overviewPage;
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


    @Xray(test = "NIAITM-91392")
    @Test(description = "Verify Location Distribution click redirects to Resdex SRP and count matches")
    public void Testsuite_Premiumx_001_LocationDistribution_Bengaluru() {

        try{
            // Fill form
            ilsp.fillForm();

            // Click search
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            // Step 1: Capture PremiumX Overview Count
            int overviewCount = overviewPage.getOverviewCandidateCount();

            // Step 2: Click Bengaluru and capture new tab
            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickBengaluruLocation();
            });

            // Switch context to new tab
            pageLocal.set(newPage);

            // Reinitialize page object with new tab
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);

            // Step 3: Wait for SRP load
            resdexPage.waitForSRPLoad();

            // Step 4: Remove Bengaluru filter
            resdexPage.removeBengaluruFilterIfPresent();

            // Optional wait after filter removal
            generic.waitForLoadstate(pageLocal.get());

            // Step 5: Get Resdex Count
            int resdexCount = resdexPage.getResdexCount();

            // Step 6: Compare
            assertCountsWithinTolerance(overviewCount, resdexCount, "Location Distribution - Bengaluru");

            System.out.println("Test Passed: Overview → Resdex flow working and counts match.\nOverview count: "+overviewCount+"\nResdex count: "+resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91393")
    @Test(description = "Verify Company Distribution click redirects to Resdex SRP with company filter and matching count")
    public void Testsuite_Premiumx_002_CompanyDistribution_ToResdex() {

        try{
            // Fill form
            ilsp.fillForm();

            // Click search
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            // Step 1: Capture total candidates, selected company and its percentage
            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String selectedCompany = overviewPage.getFirstCompanyDistributionName();
            double selectedCompanyPercentage = overviewPage.getFirstCompanyDistributionPercentage();
            int expectedCompanyCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, selectedCompanyPercentage);

            // Step 2: Click company candidate bar and capture new tab
            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickFirstCompanyDistributionCandidatesBar();
            });

            // Switch context to new tab
            pageLocal.set(newPage);

            // Reinitialize page object with new tab
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);

            // Step 3: Wait for SRP load and verify redirection
            resdexPage.waitForSRPLoad();

            // Step 4: Validate SRP count matches expected count from company distribution percentage
            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCompanyCount,
                    resdexCount,
                    "Company Distribution - " + selectedCompany + " (" + selectedCompanyPercentage + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Company Distribution -> Resdex flow working and counts match.\nCompany count: "+expectedCompanyCount+"\nResdex count: "+resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91394")
    @Test(description = "Verify Industry Distribution click redirects to Resdex SRP with matching count")
    public void Testsuite_Premiumx_003_IndustryDistribution_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String selectedIndustry = overviewPage.getFirstIndustryDistributionName();
            double selectedIndustryPercentage = overviewPage.getFirstIndustryDistributionPercentage();
            int expectedIndustryCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, selectedIndustryPercentage);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickFirstIndustryDistributionRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);

            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedIndustryCount,
                    resdexCount,
                    "Industry Distribution - " + selectedIndustry + " (" + selectedIndustryPercentage + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Industry Distribution -> Resdex flow working and counts match.\nIndustry expected count: "
                    + expectedIndustryCount + "\nResdex count: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91395")
    @Test(description = "Notice Period distribution: first option opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_004_NoticePeriod_FirstOption_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String label = overviewPage.getNoticePeriodFirstOptionLabel();
            double pct = overviewPage.getNoticePeriodFirstOptionPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickNoticePeriodFirstOption();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Notice Period (first) - " + label + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Notice Period first option -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91396")
    @Test(description = "Notice Period distribution: last option opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_005_NoticePeriod_LastOption_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String label = overviewPage.getNoticePeriodLastOptionLabel();
            double pct = overviewPage.getNoticePeriodLastOptionPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickNoticePeriodLastOption();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Notice Period (last) - " + label + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Notice Period last option -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91397")
    @Test(description = "Salary distribution: hover Expected CTC dot for %, click dot opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_006_SalaryDistribution_FirstExpectedCtcDot_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();

            overviewPage.hoverSalaryDistributionFirstExpectedCtcDot();
            double pct = overviewPage.getSalaryDistributionTooltipCandidatePercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickSalaryDistributionFirstExpectedCtcDot();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Salary distribution - Expected CTC first dot (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Salary distribution -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91398")
    @Test(description = "Talent matrix: first data cell opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_007_TalentMatrix_FirstCell_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            double pct = overviewPage.getTalentMatrixFirstCellCandidatePercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickTalentMatrixFirstDataCell();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Talent matrix - first cell (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Talent matrix first cell -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91399")
    @Test(description = "Talent matrix: last data cell opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_008_TalentMatrix_LastCell_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            double pct = overviewPage.getTalentMatrixLastCellCandidatePercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickTalentMatrixLastDataCell();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Talent matrix - last cell (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Talent matrix last cell -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91400")
    @Test(description = "Designation distribution: first row opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_009_Designation_FirstRow_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String name = overviewPage.getDesignationFirstRowName();
            double pct = overviewPage.getDesignationFirstRowPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickDesignationFirstRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Designation (first) - " + name + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Designation first row -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91401")
    @Test(description = "Designation distribution: last row opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_010_Designation_LastRow_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String name = overviewPage.getDesignationLastRowName();
            double pct = overviewPage.getDesignationLastRowPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickDesignationLastRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Designation (last) - " + name + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Designation last row -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91402")
    @Test(description = "Department distribution: first row opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_011_Department_FirstRow_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String name = overviewPage.getDepartmentFirstRowName();
            double pct = overviewPage.getDepartmentFirstRowPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickDepartmentFirstRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Department (first) - " + name + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Department first row -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91403")
    @Test(description = "Department distribution: last row opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_012_Department_LastRow_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String name = overviewPage.getDepartmentLastRowName();
            double pct = overviewPage.getDepartmentLastRowPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickDepartmentLastRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Department (last) - " + name + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Department last row -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91404")
    @Test(description = "Institute distribution: first institute tile opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_013_Institute_FirstBox_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String instituteName = overviewPage.getInstituteFirstBoxName();
            double pct = overviewPage.getInstituteFirstBoxCandidatePercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickInstituteFirstBox();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Institute (first tile) - " + instituteName + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Institute first tile -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91405")
    @Test(description = "Course distribution: first row opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_014_Course_FirstRow_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String courseName = overviewPage.getCourseFirstRowName();
            double pct = overviewPage.getCourseFirstRowPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickCourseFirstRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Course (first) - " + courseName + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Course first row -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    @Xray(test = "NIAITM-91406")
    @Test(description = "Course distribution: last row opens Resdex SRP with matching count")
    public void Testsuite_Premiumx_015_Course_LastRow_ToResdex() {

        try{
            ilsp.fillForm();
            ilsp.clickSearch();

            overviewPage = new PremiumXOverviewPage(generic, pageLocal.get());

            int overviewTotalCount = overviewPage.getOverviewCandidateCount();
            String courseName = overviewPage.getCourseLastRowName();
            double pct = overviewPage.getCourseLastRowPercentage();
            int expectedCount = overviewPage.getExpectedCountFromPercentage(overviewTotalCount, pct);

            Page newPage = pageLocal.get().context().waitForPage(() -> {
                overviewPage.clickCourseLastRow();
            });

            pageLocal.set(newPage);
            resdexPage = new PremiumXResdexSRPPage(generic, newPage);
            resdexPage.waitForSRPLoad();

            int resdexCount = resdexPage.getResdexCount();
            assertCountsWithinTolerance(
                    expectedCount,
                    resdexCount,
                    "Course (last) - " + courseName + " (" + pct + "% of " + overviewTotalCount + ")"
            );

            System.out.println("Test Passed: Course last row -> Resdex.\nExpected: " + expectedCount + "\nResdex: " + resdexCount);

        } catch (Exception e){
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