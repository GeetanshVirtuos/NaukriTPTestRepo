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
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;
import static com.qa.naukri.pages.NetworkListener.payloadList;
import static com.qa.naukri.pages.NetworkListener.responseBodywithBaseUrl;

@Listeners(TestNGExecutionListener.class)
public class Testsuite_CompetitorView extends Base {

    /** Print API vs UI data and whether they match (for debugging / logs). */
    private static void printApiVsUi(String label, Object apiData, Object uiData) {
        boolean match = (apiData == null && uiData == null) || (apiData != null && apiData.equals(uiData));
        System.out.println("--- " + label + " ---");
        System.out.println("API: " + apiData);
        System.out.println("UI:  " + uiData);
        System.out.println("Match: " + (match ? "YES" : "NO"));
    }

    /** Print two API/UI strings and whether they are different (e.g. Sankey before vs after). */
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
            System.out.println("DEBUG: Starting @BeforeMethod for test: " + method.getName());
            prop = UrlProviderPage.loadPropertiesFile();
            System.out.println("DEBUG: Properties loaded successfully");
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            System.out.println("DEBUG: Browser initialized successfully");
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));
            System.out.println("DEBUG: Page timeout set");

            tplp = new TalentPulseLanding(generic, page);
            tpp = new CompetitorView(generic, page);

            login = new LoginPage(generic, page);
            network = new NetworkListener();

            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("talentPulseUsername");
            password = prop.getProperty("talentPulsePassword");
            pulseHomePageURL = prop.getProperty("PulseHomePageURL");
            System.out.println("DEBUG: About to login with username: " + username);
            login.login(RloginWeb, username, password);
            System.out.println("DEBUG: Login completed successfully");

            generic.navigateToURL(page, pulseHomePageURL);
            System.out.println("DEBUG: Navigated to pulse home page");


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
        login.logout();
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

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

    @Xray(test = "NIAITM-71877,NIAITM-71877")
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
}

