package com.qa.naukri.tests;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.qa.naukri.base.Base;
import com.microsoft.playwright.Page;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import com.qa.naukri.util.UbaEventWriter;
import com.qa.naukri.xray.Xray;
import com.test.TestNGExecutionListener;
import io.restassured.internal.common.assertion.AssertionSupport;
import com.microsoft.playwright.APIResponse;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;
import static com.qa.naukri.pages.NetworkListener.payloadList;
import static com.qa.naukri.pages.NetworkListener.responseBodywithBaseUrl;

public class Testsuite_CompetitorView extends Base {

    /**
     * Print API vs UI data and whether they match (for debugging / logs).
     */
    private static void printApiVsUi(String label, Object apiData, Object uiData) {
        boolean match = (apiData == null && uiData == null) || (apiData != null && apiData.equals(uiData));
        System.out.println("--- " + label + " ---");
        System.out.println("API: " + apiData);
        System.out.println("UI:  " + uiData);
        System.out.println("Match: " + (match ? "YES" : "NO"));
    }

    /**
     * Print two API/UI strings and whether they are different (e.g. Sankey before vs after).
     */
    private static void printApiCompare(String label, String first, String second) {
        boolean same = (first == null && second == null) || (first != null && first.equals(second));
        System.out.println("--- " + label + " ---");
        System.out.println("First  (length " + (first != null ? first.length() : 0) + "): " + (first != null && first.length() > 200 ? first.substring(0, 200) + "..." : first));
        System.out.println("Second (length " + (second != null ? second.length() : 0) + "): " + (second != null && second.length() > 200 ? second.substring(0, 200) + "..." : second));
        System.out.println("Different: " + (same ? "NO" : "YES"));
    }

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    TalentPulseLanding tplp;
    CompetitorView tpp;
    Properties prop;
    Page page;
    String MNRLoginUrl;
    String MNRLogoutUrl;
    String username;
    String password;
    LoginPage login;
    ThreadLocal<Page> pageLocal = new ThreadLocal<>();
    NetworkListener network;

    // Standard View
    String expectedTitleCVPopUP, expectedSubtitleCVPopUp;
    String competitorListCV, competitorListVerifyComparingWith, departmentCV, cvWrongCompany, competitorListVerifyDuplicates;

    String infoCardContent;
    String cvTalentFlowURL, cvCourseDistributionURL;
    String listOfContent, listOfDepartment, listOfDepartment2, listOfContent2, listOfDepartment3;
    String departmentFAQ;

    // Competitor-Only View
    String usernameCOV, passwordCOV;
    String pulseHomePageURL;

    @BeforeMethod
    public void startMethod(Method method) {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            tplp = new TalentPulseLanding(generic, page);
            tpp = new CompetitorView(generic, page);

            login = new LoginPage(generic, page);
            network = new NetworkListener();

            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("talentPulseUsername");
            password = prop.getProperty("talentPulsePassword");
            pulseHomePageURL = prop.getProperty("PulseHomePageURL");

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
            
            generic.navigateToURL(page, pulseHomePageURL);


            expectedTitleCVPopUP = prop.getProperty("expectedTitleCVPopUP");
            expectedSubtitleCVPopUp = prop.getProperty("expectedSubtitleCVPopUp");
            competitorListCV = prop.getProperty("competitorListCV");
            competitorListVerifyComparingWith = prop.getProperty("competitorListVerifyComparingWith");
            competitorListVerifyDuplicates = prop.getProperty("competitorListVerifyDuplicates");
            departmentCV = prop.getProperty("departmentCV");

            cvWrongCompany = prop.getProperty("cvWrongCompany");

            infoCardContent = prop.getProperty("infoCardContent");
            cvTalentFlowURL = prop.getProperty("cvTalentFlowURL");
            cvCourseDistributionURL = prop.getProperty("cvCourseDistributionURL");

            listOfContent = prop.getProperty("listOfContent");
            listOfDepartment = prop.getProperty("listOfDepartment");
            listOfContent2 = prop.getProperty("listOfContent2");

            departmentFAQ = prop.getProperty("departmentFAQ");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(ITestResult result) throws Exception {
        if(!fastLogin){
            login.logout(); 
        }
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

    // Talent Flow

    @Xray(test = "NIAITM-71681,NIAITM-71682")
    @Test(description = "It will check the default landing of Competitor insights tab")
    public void TC_Testsuite_TalentPulse_001CompetitorInsightsDefaultCheck() {
        try {
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();

            String expectedHeading = prop.getProperty("competitorViewTabTitleText");
            if (expectedHeading == null || expectedHeading.trim().isEmpty()) {
                expectedHeading = "Know your competitors";
            }
            Assert.assertEquals(tpp.getCompetitorInsightsHeading().trim(), expectedHeading, "Competitor insights heading doesn't match");
            Assert.assertTrue(tpp.isAddCompetitorsLabelVisible(), "Add competitors label is not visible");
            Assert.assertTrue(tpp.isCompetitorsInputVisible(), "Competitors input is not visible");
            Assert.assertEquals(tpp.getCompetitorsInputPlaceholder(), "Enter companies", "Competitors input placeholder doesn't match");
            Assert.assertTrue(tpp.isContinueButtonVisible(), "Continue button is not visible");
            Assert.assertTrue(tpp.isContinueButtonEnabled(), "Continue button is enabled");
            Assert.assertEquals(tpp.getContinueButtonText().trim(), "Continue", "Continue button text doesn't match");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71871,NIAITM-71870,NIAITM-71683,NIAITM-71684,NIAITM-71685,NIAITM-71686,NIAITM-71688,NIAITM-71693,NIAITM-71694,NIAITM-71695")
    @Test(description = "Verify companies entered in competitor input are same as visible adjacent to Comparing with")
    public void TC_Testsuite_TalentPulse_002VerifyComparingWithCompaniesMatchInput() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();
            List<String> expectedSorted = CompetitorView.parseCompaniesListToSorted(companiesToEnter);
            Assert.assertEquals(tpp.getComparingWithCompaniesListSorted(), expectedSorted, "Companies shown in 'Comparing with' do not match input list");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71689,NIAITM-71690,NIAITM-71873")
    @Test(description = "Verify department dropdown options match API")
    public void TC_Testsuite_TalentPulse_003VerifyDepartmentOptionsAndCompetitorAverageDisabled() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            AtomicReference<List<String>> apiDepartmentLabelsRef = new AtomicReference<>(new ArrayList<>());
            tpp.registerFareaLabelsCollector(apiDepartmentLabelsRef);

            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);

            Assert.assertTrue(tpp.isDepartmentHeadingVisible(), "Department heading is not visible");
            List<String> uiOptions = tpp.openTalentFlowAndDepartmentDropdownAndGetOptions();
            Assert.assertFalse(uiOptions.isEmpty(), "Department dropdown has no options");

            List<String> apiLabels = apiDepartmentLabelsRef.get();
            if (apiLabels != null && !apiLabels.isEmpty()) {
                List<String> uiSorted = new ArrayList<>(uiOptions);
                Collections.sort(uiSorted);
                List<String> apiSorted = new ArrayList<>(apiLabels);
                Collections.sort(apiSorted);
                printApiVsUi("Department dropdown (farea API vs UI)", apiSorted, uiSorted);
                Assert.assertEquals(uiSorted, apiSorted, "Department dropdown options do not match API competitorview/farea. UI: " + uiSorted + ", API: " + apiSorted);
            }
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71875")
    @Test(description = "Verify download report button")
    public void TC_Testsuite_TalentPulse_004VerifyDownloadReportButton() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            AtomicReference<List<String>> apiDepartmentLabelsRef = new AtomicReference<>(new ArrayList<>());
            tpp.registerFareaLabelsCollector(apiDepartmentLabelsRef);
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            Assert.assertTrue(tpp.isDownloadReportVisible(), "Download report option should be visible");
            tpp.clickOnDownloadReport();
            tpp.waitForDownloadNowAndClickIfPresent();
            tpp.waitForPreparingToDownloadMessage();
            Assert.assertTrue(tpp.isPreparingToDownloadVisible(), "'Preparing to download' text should be visible");
            tpp.waitForReportDownloadedMessage();
            Assert.assertTrue(tpp.isReportDownloadedVisible(), "'Report downloaded' text should be visible");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71872")
    @Test(description = "Verify modify button redirection")
    public void TC_Testsuite_TalentPulse_005VerifyModifyButtonRediretion() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            AtomicReference<List<String>> apiDepartmentLabelsRef = new AtomicReference<>(new ArrayList<>());
            tpp.registerFareaLabelsCollector(apiDepartmentLabelsRef);
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnModifyButton();
            String expectedHeading = prop.getProperty("competitorViewTabTitleText");
            if (expectedHeading == null || expectedHeading.trim().isEmpty()) {
                expectedHeading = "Know your competitors";
            }
            Assert.assertEquals(tpp.getCompetitorInsightsHeading().trim(), expectedHeading, "Competitor insights heading doesn't match");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71691")
    @Test(description = "After entering a company once, second occurrence of same company in dropdown is disabled")
    public void TC_Testsuite_TalentPulse_006VerifyDuplicateCompanies() {
        try {
            String company = competitorListVerifyDuplicates.trim();
            if (company.contains(",")) {
                company = company.split(",")[0].trim();
            }
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.enterCompanyAndSelectFirst(company);
            tpp.openCompetitorDropdownWithSearch(company);
            boolean isDuplicateDisabled = tpp.isCompanyOptionDisabled(company);
            Assert.assertTrue(isDuplicateDisabled, "Duplicate company option (second '" + company + "') should be disabled in dropdown");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71877") // Failed
    @Test(description = "Verify 'My company' tab functionality in Talent Flow overview")
    public void TC_Testsuite_TalentPulse_007VerifyMyCompanyTabInTalentFlow() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);

            String beforeApi = tpp.waitForSankeyApiResponseBodyAfterAction(() -> tpp.clickOnTalentFlow());
            Assert.assertTrue(beforeApi != null && !beforeApi.trim().isEmpty(), "Sankey API output should not be empty on initial load");
            Assert.assertTrue(tpp.isTalentFlowCompetitorsTabSelected(), "By default Competitors tab should be selected after clicking Talent Flow");

            String afterApi = tpp.waitForSankeyApiResponseBodyAfterAction(() -> tpp.clickTalentFlowMyCompanyTab());
            Assert.assertTrue(tpp.isTalentFlowMyCompanyTabSelected(), "'My company' tab should be selected");
            Assert.assertTrue(afterApi != null && !afterApi.trim().isEmpty(), "Sankey API output should not be empty after selecting 'My company'");
            printApiCompare("Sankey API (Competitors tab vs My company tab)", beforeApi, afterApi);
            Assert.assertNotEquals(afterApi, beforeApi, "Sankey API output should change after selecting 'My company' tab");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71878")
    @Test(description = "Verify percentages (Hired talent / Lost talent) shown in Talent Flow Sankey match sum of API inData/outData link values")
    public void TC_Testsuite_TalentPulse_008VerifySankeyPercentagesMatchApi() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            String sankeyApiJson = tpp.waitForSankeyApiResponseBodyAfterAction(() -> tpp.clickOnTalentFlow());
            Assert.assertTrue(sankeyApiJson != null && !sankeyApiJson.trim().isEmpty(), "Sankey API response should not be empty");
            Assert.assertTrue(tpp.isTalentFlowCompetitorsTabSelected(), "Competitors tab should be selected by default");

            boolean useCompetitorData = true;
            double[] apiSums = CompetitorView.getSankeyInDataOutDataSums(sankeyApiJson, useCompetitorData);
            generic.waitForTimeout(page, 1000);
            double[] uiPcts = tpp.getTalentFlowSankeyHiredAndLostPercentages();

            System.out.println("--- Sankey percentages (API inData/outData sum vs UI Hired/Lost talent) ---");
            System.out.println("API inData sum (Hired talent): " + apiSums[0] + " | UI Hired talent %: " + (uiPcts[0] >= 0 ? uiPcts[0] + "%" : "N/A"));
            System.out.println("API outData sum (Lost talent): " + apiSums[1] + " | UI Lost talent %: " + (uiPcts[1] >= 0 ? uiPcts[1] + "%" : "N/A"));
            boolean match = CompetitorView.sankeyPercentagesMatch(apiSums[0], apiSums[1], uiPcts[0], uiPcts[1], 0.1);
            System.out.println("Match: " + (match ? "YES" : "NO"));

            Assert.assertTrue(uiPcts[0] >= 0 && uiPcts[1] >= 0, "UI should show both Hired talent and Lost talent percentages");
            Assert.assertTrue(match, "Percentages shown in UI should match Sankey API (inData sum = Hired talent %, outData sum = Lost talent %). API: [" + apiSums[0] + ", " + apiSums[1] + "], UI: [" + uiPcts[0] + "%, " + uiPcts[1] + "%]");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71880")
    @Test(description = "Verify percentages (Hired/Lost talent) on My company tab match Sankey API primaryData inData/outData link value sums")
    public void TC_Testsuite_TalentPulse_009VerifySankeyPercentagesMatchApiMyCompanyTab() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            String sankeyApiJson = tpp.waitForSankeyApiResponseBodyAfterAction(() -> tpp.clickOnTalentFlow());
            Assert.assertTrue(sankeyApiJson != null && !sankeyApiJson.trim().isEmpty(), "Sankey API response should not be empty");
            Assert.assertTrue(tpp.isTalentFlowCompetitorsTabSelected(), "Competitors tab should be selected by default");

            tpp.clickTalentFlowMyCompanyTab();
            Assert.assertTrue(tpp.isTalentFlowMyCompanyTabSelected(), "My company tab should be selected");

            // Use the same Sankey response as initial load: UI for My company is built from it; parse primaryData only.
            boolean useCompetitorData = false;
            double[] apiSums = CompetitorView.getSankeyInDataOutDataSums(sankeyApiJson, useCompetitorData);
            generic.waitForTimeout(page, 1000);
            double[] uiPcts = tpp.getTalentFlowSankeyHiredAndLostPercentages();

            System.out.println("--- Sankey percentages My company tab (API primaryData inData/outData sum vs UI Hired/Lost talent) ---");
            System.out.println("API inData sum (Hired talent): " + apiSums[0] + " | UI Hired talent %: " + (uiPcts[0] >= 0 ? uiPcts[0] + "%" : "N/A"));
            System.out.println("API outData sum (Lost talent): " + apiSums[1] + " | UI Lost talent %: " + (uiPcts[1] >= 0 ? uiPcts[1] + "%" : "N/A"));
            boolean match = CompetitorView.sankeyPercentagesMatch(apiSums[0], apiSums[1], uiPcts[0], uiPcts[1], 0.1);
            System.out.println("Match: " + (match ? "YES" : "NO"));

            Assert.assertTrue(uiPcts[0] >= 0 && uiPcts[1] >= 0, "UI should show both Hired talent and Lost talent percentages on My company tab");
            Assert.assertTrue(match, "My company tab: Percentages shown in UI should match Sankey API primaryData. API: [" + apiSums[0] + ", " + apiSums[1] + "], UI: [" + uiPcts[0] + "%, " + uiPcts[1] + "%]");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71893")
    @Test(description = "Verify percentages (Hired/Lost talent) on My company tab match Sankey API primaryData inData/outData link value sums")
    public void TC_Testsuite_TalentPulse_009VerifySankeyPercentagesMatchApiMyCompanyTab2() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            String sankeyApiJson = tpp.waitForSankeyApiResponseBodyAfterAction(() -> tpp.clickOnTalentFlow());
            Assert.assertTrue(sankeyApiJson != null && !sankeyApiJson.trim().isEmpty(), "Sankey API response should not be empty");
            Assert.assertTrue(tpp.isTalentFlowCompetitorsTabSelected(), "Competitors tab should be selected by default");

            tpp.clickTalentFlowMyCompanyTab();
            Assert.assertTrue(tpp.isTalentFlowMyCompanyTabSelected(), "My company tab should be selected");

            // Use the same Sankey response as initial load: UI for My company is built from it; parse primaryData only.
            boolean useCompetitorData = false;
            double[] apiSums = CompetitorView.getSankeyInDataOutDataSums(sankeyApiJson, useCompetitorData);
            generic.waitForTimeout(page, 1000);
            double[] uiPcts = tpp.getTalentFlowSankeyHiredAndLostPercentages();

            System.out.println("--- Sankey percentages My company tab (API primaryData inData/outData sum vs UI Hired/Lost talent) ---");
            System.out.println("API inData sum (Hired talent): " + apiSums[0] + " | UI Hired talent %: " + (uiPcts[0] >= 0 ? uiPcts[0] + "%" : "N/A"));
            System.out.println("API outData sum (Lost talent): " + apiSums[1] + " | UI Lost talent %: " + (uiPcts[1] >= 0 ? uiPcts[1] + "%" : "N/A"));
            boolean match = CompetitorView.sankeyPercentagesMatch(apiSums[0], apiSums[1], uiPcts[0], uiPcts[1], 0.1);
            System.out.println("Match: " + (match ? "YES" : "NO"));

            Assert.assertTrue(uiPcts[0] >= 0 && uiPcts[1] >= 0, "UI should show both Hired talent and Lost talent percentages on My company tab");
            Assert.assertTrue(match, "My company tab: Percentages shown in UI should match Sankey API primaryData. API: [" + apiSums[0] + ", " + apiSums[1] + "], UI: [" + uiPcts[0] + "%, " + uiPcts[1] + "%]");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71881,NIAITM-71883")
    @Test(description = "Type a company in search box and verify that same company name is visible in table or not")
    public void TC_Testsuite_TalentPulse_010VerifyCompanySearchInDetailedInsights() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            // Wait for detailed insights search input to be visible
            Assert.assertTrue(tpp.isDetailedInsightsSearchInputVisible(), "Detailed insights search input should be visible");

            // Get a company name from the existing data to search for
            List<String> initialCompanies = tpp.getCompanyNamesFromDetailedInsightsTable();
            Assert.assertFalse(initialCompanies.isEmpty(), "Should have companies in the table to test search functionality");

            String companyToSearch = initialCompanies.get(0); // Search for the first company in the table

            // Search for the company
            tpp.searchInDetailedInsights(companyToSearch);

            // Verify the searched company is visible in the table
            boolean isCompanyVisible = tpp.isCompanyVisibleInDetailedInsightsTable(companyToSearch);
            Assert.assertTrue(isCompanyVisible, "Company '" + companyToSearch + "' should be visible in the table after searching");

            // Test with a company that doesn't exist
            String nonExistentCompany = "NonExistentCompany12345";
            tpp.searchInDetailedInsights(nonExistentCompany);

            // Wait for search to process and check if "No insights found" message appears
            generic.waitForTimeout(page, 2000);
            boolean isNoInsightsMessageVisible = tpp.isNoInsightsFoundMessageVisible();
            Assert.assertTrue(isNoInsightsMessageVisible, "'Oops! No insights found' message should be visible when searching for non-existent company");

            // Also verify that the non-existent company is not in the table
            boolean isNonExistentCompanyVisible = tpp.isCompanyVisibleInDetailedInsightsTable(nonExistentCompany);
            Assert.assertFalse(isNonExistentCompanyVisible, "Non-existent company should not be visible in the table");

            // Clear search and verify table is back to original state
            tpp.clearDetailedInsightsSearch();
            generic.waitForTimeout(page, 1000);

            List<String> companiesAfterClear = tpp.getCompanyNamesFromDetailedInsightsTable();
            Assert.assertFalse(companiesAfterClear.isEmpty(), "Table should show companies after clearing search");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71885")
    @Test(description = "Verify Pagination dropdown options and selection functionality")
    public void TC_Testsuite_TalentPulse_011VerifyPaginationDropdownFunctionality() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            // Click pagination dropdown and get options
            tpp.clickPaginationDropdown();
            List<String> dropdownOptions = tpp.getPaginationDropdownOptions();
            Assert.assertFalse(dropdownOptions.isEmpty(), "Pagination dropdown should have options");
            Assert.assertTrue(dropdownOptions.contains("10"), "Dropdown should contain option '10'");
            Assert.assertTrue(dropdownOptions.contains("20"), "Dropdown should contain option '20'");
            Assert.assertTrue(dropdownOptions.contains("40"), "Dropdown should contain option '40'");
            Assert.assertTrue(dropdownOptions.contains("50"), "Dropdown should contain option '50'");

            // Verify 10 is selected by default (check dropdown button text)
            String dropdownButtonText = generic.getText(page, "//button[@data-testid='pagination-menu-dropdown-button']");
            Assert.assertTrue(dropdownButtonText.contains("10"), "Dropdown button should show '10' by default");

            // Select 20 rows
            tpp.selectPaginationOption("20");

            // Verify 20 is now selected (check dropdown button text)
            String newDropdownButtonText = generic.getText(page, "//button[@data-testid='pagination-menu-dropdown-button']");
            Assert.assertTrue(newDropdownButtonText.contains("20"), "Dropdown button should show '20' after selection");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71886") //Failed
    @Test(description = "Verify next page functionality. By default user land on Page 1 click next button and check page 2 is selected or not")
    public void TC_Testsuite_TalentPulse_012VerifyNextPageFunctionality() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            // Verify on page 1 initially
            Assert.assertTrue(tpp.isPaginationPageSelected("1"), "Page 1 should be selected by default");
            Assert.assertTrue(tpp.getPaginationText().contains("Showing 1-"), "Should be showing results from page 1");

            // Click next button
            tpp.clickPaginationRightButton();

            // Verify page 2 is now selected
            Assert.assertTrue(tpp.isPaginationPageSelected("2"), "Page 2 should be selected after clicking next");
            Assert.assertTrue(tpp.getPaginationText().contains("Showing 11-"), "Should be showing results from page 2 (11-20)");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71887") //Failed
    @Test(description = "Now go back to 1st page by click back button and check 1st page is selected or not")
    public void TC_Testsuite_TalentPulse_013VerifyBackToFirstPageFunctionality() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            // First navigate to page 2
            tpp.clickPaginationRightButton();
            Assert.assertTrue(tpp.isPaginationPageSelected("2"), "Page 2 should be selected");

            // Click back button to go to page 1
            tpp.clickPaginationLeftButton();

            // Verify page 1 is selected again
            Assert.assertTrue(tpp.isPaginationPageSelected("1"), "Page 1 should be selected after clicking back");
            Assert.assertTrue(tpp.getPaginationText().contains("Showing 1-"), "Should be showing results from page 1 again");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71889")
    @Test(description = "By default previous button is not visible check that")
    public void TC_Testsuite_TalentPulse_014VerifyPreviousButtonNotVisibleOnFirstPage() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            // Verify previous button is not visible on first page
            Assert.assertFalse(tpp.isPaginationLeftButtonVisibleDisabled(), "Previous button should not be visible on first page");

            // Navigate to page 2 to verify previous button becomes visible
            tpp.clickPaginationRightButton();
            Assert.assertTrue(tpp.isPaginationLeftButtonVisibleEnabled(), "Previous button should become visible after navigating to page 2");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71890")
    @Test(description = "On going to the last page next button is not visible check that")
    public void TC_Testsuite_TalentPulse_015VerifyNextButtonNotVisibleOnLastPage() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            // Navigate to the last page (page 100 based on HTML)
            tpp.clickPaginationPage("100");

            // Wait for navigation to complete
            generic.waitForTimeout(page, 2000);

            // Verify next button is not visible on last page
            Assert.assertFalse(tpp.isPaginationRightButtonVisible(), "Next button should not be visible on last page");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-71891")
    @Test(description = "Verify graph companies match top 5 table companies for Hired and Lost")
    public void TC_Testsuite_TalentPulse_016VerifyGraphMatchesTop5Table() {

        try {

            String companiesToEnter = competitorListVerifyComparingWith.trim();

            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);
            tpp.clickOnTalentFlow();

            generic.waitForTimeout(page, 3000);

            // 🔹 Graph (FULL NAMES FROM TOOLTIP)
            List<String> graphHired = tpp.getGraphHiredCompaniesFromTooltip();
            System.out.println(graphHired);

            List<String> graphLost = tpp.getGraphLostCompaniesFromTooltip();
            System.out.println(graphLost);


            // 🔹 Table Top 5
            List<String> tableHiredTop5 = tpp.getTop5HiredTableCompanies();
            System.out.println(tableHiredTop5);
            List<String> tableLostTop5 = tpp.getTop5LostTableCompanies();
            System.out.println(tableLostTop5);

            // 🔹 Validate Hired
            for (String company : tableHiredTop5) {
                Assert.assertTrue(
                        graphHired.contains(company),
                        "Hired company missing in graph: " + company
                );
            }

            // 🔹 Validate Lost
            for (String company : tableLostTop5) {
                Assert.assertTrue(graphLost.contains(company), "Lost company missing in graph: " + company);
            }

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // Talent DNA

    @Xray(test = "NIAITM-81458")
    @Test(description = "Verify 'Talent DNA' header and description are displayed correctly")
    public void TC_Testsuite_TalentPulse_017VerifyTalentDNAHeaderAndDescription() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            
            // Enter companies and click continue
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);


            // Verify Talent DNA header is prominently displayed
            Assert.assertTrue(tpp.isTalentDNAHeaderVisible(), "Talent DNA header should be prominently displayed");
            String headerText = tpp.getTalentDNAHeaderText();
            Assert.assertEquals(headerText.trim(), "Talent DNA", "Talent DNA header text should match exactly");

            // Verify Talent DNA description is displayed accurately
            Assert.assertTrue(tpp.isTalentDNADescriptionVisible(), "Talent DNA description should be displayed");
            String descriptionText = tpp.getTalentDNADescriptionText();
            String expectedDescription = "Benchmark your talent composition, strength and salary with competitors";
            Assert.assertEquals(descriptionText.trim(), expectedDescription, "Talent DNA description text should match exactly");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-81470")
    @Test(description = "Verify 'Total employees' card displays data for competitors and 'My company'")
    public void TC_Testsuite_TalentPulse_018VerifyTotalEmployeesCard() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);

            // Verify Total employees card is visible
            Assert.assertTrue(tpp.isTotalEmployeesCardVisible(), "Total employees card should be displayed");

            // Get and verify card contains expected companies
            List<String> companyNames = tpp.getCompanyNamesFromCard("Total employees");
            Assert.assertFalse(companyNames.isEmpty(), "Total employees card should contain company names");

            // Verify data for entered companies and My company
            String[] companies = companiesToEnter.split(",");
            for (String company : companies) {
                String companyName = company.trim();
                System.out.println(companyName);
                boolean hasCompanyName = companyNames.stream().anyMatch(name -> 
                    name.equals(companyName));
                Assert.assertTrue(hasCompanyName, "Total employees card should show " + companyName);
            }

            // Verify My company data is present
            boolean hasMyCompany = companyNames.stream().anyMatch(name -> name.equals("My company"));
            System.out.println(hasMyCompany);
            Assert.assertTrue(hasMyCompany, "Total employees card should show My company");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-81475")
    @Test(description = "Verify 'Median tenure' card displays data for competitors and 'My company'")
    public void TC_Testsuite_TalentPulse_019VerifyMedianTenureCard() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);

            // Verify Median tenure card is visible
            Assert.assertTrue(tpp.isMedianTenureCardVisible(), "Median tenure card should be displayed");

            // Get and verify card contains expected companies
            List<String> companyNames = tpp.getCompanyNamesFromCard("Median tenure");
            Assert.assertFalse(companyNames.isEmpty(), "Median tenure card should contain company names");

            // Verify data for entered companies and My company
            String[] companies = companiesToEnter.split(",");
            for (String company : companies) {
                String companyName = company.trim();
                boolean hasCompanyName = companyNames.stream().anyMatch(name -> 
                    name.equals(companyName));
                Assert.assertTrue(hasCompanyName, "Median tenure card should show " + companyName);
            }
            
            // Verify My company data is present
            boolean hasMyCompany = companyNames.stream().anyMatch(name -> name.equals("My company"));
            Assert.assertTrue(hasMyCompany, "Median tenure card should show My company");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-81479")
    @Test(description = "Verify 'Median CTC' card displays data for competitors and 'My company'")
    public void TC_Testsuite_TalentPulse_020VerifyMedianCTCCard() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);

            // Verify Median CTC card is visible
            Assert.assertTrue(tpp.isMedianCTCCardVisible(), "Median CTC card should be displayed");

            // Get and verify card contains expected companies
            List<String> companyNames = tpp.getCompanyNamesFromCard("Median CTC");
            Assert.assertFalse(companyNames.isEmpty(), "Median CTC card should contain company names");

            // Verify data for entered companies and My company
            String[] companies = companiesToEnter.split(",");
            for (String company : companies) {
                String companyName = company.trim();
                boolean hasCompanyName = companyNames.stream().anyMatch(name -> 
                    name.equals(companyName));
                Assert.assertTrue(hasCompanyName, "Median CTC card should show " + companyName);
            }
            
            // Verify My company data is present
            boolean hasMyCompany = companyNames.stream().anyMatch(name -> name.equals("My company"));
            Assert.assertTrue(hasMyCompany, "Median CTC card should show My company");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NIAITM-81484")
    @Test(description = "Verify 'Female(%)' card displays data for competitors and 'My company'")
    public void TC_Testsuite_TalentPulse_021VerifyFemalePercentageCard() {
        try {
            String companiesToEnter = competitorListVerifyComparingWith.trim();
            tplp.clickRemindMeLater();
            tpp.openCompetitorInsightsTab();
            tpp.submitCompaniesAndWaitForComparingWith(companiesToEnter);

            // Verify Female(%) card is visible
            Assert.assertTrue(tpp.isFemalePercentageCardVisible(), "Female(%) card should be displayed");

            // Get and verify card contains expected companies
            List<String> companyNames = tpp.getCompanyNamesFromCard("Female");
            Assert.assertFalse(companyNames.isEmpty(), "Female(%) card should contain company names");
            System.out.println(companyNames);

            // Verify data for entered companies and My company
            String[] companies = companiesToEnter.split(",");
            for (String company : companies) {
                String companyName = company.trim();
                System.out.println(companyName);
                boolean hasCompanyName = companyNames.stream().anyMatch(name -> 
                    name.equals(companyName));
                Assert.assertTrue(hasCompanyName, "Female(%) card should show " + companyName);
            }
            
            // Verify My company data is present
            boolean hasMyCompany = companyNames.stream().anyMatch(name -> name.equals("My company"));
            System.out.println(hasMyCompany);
            Assert.assertTrue(hasMyCompany, "Female(%) card should show My company");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}

