
package com.qa.naukri.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentPulseLanding;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.*;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_AIAssist extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    TalentPulseLanding tplp;
    Properties prop;
    Page page;
    String MNRLoginUrl;
    String MNRLogoutUrl;
    String username;
    String password;
    LoginPage login;

    String talentViewTab, fillManuallyTab, aiSearchAssistTab;
    String talentViewTabTitle, nlpquery;

    String aiSearchAssistTitle,aiSearchAssistSubTitle;
    ThreadLocal<Page> pageLocal = new ThreadLocal<>();


    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            tplp = new TalentPulseLanding(generic, page);

            login = new LoginPage(generic,page);

            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("talentPulseUsername");
            password = prop.getProperty("talentPulsePassword");


            login.login(RloginWeb, username,password);
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");
            talentViewTab = prop.getProperty("talentViewTabTitle");
            fillManuallyTab = prop.getProperty("fillmanually");
            aiSearchAssistTab = prop.getProperty("aiSearchAssist");
            talentViewTabTitle = prop.getProperty("talentViewTabTitleText");
            aiSearchAssistTitle = prop.getProperty("aiSearchAssistTitle");
            aiSearchAssistSubTitle = prop.getProperty("aiSearchAssistSubTitle");
            nlpquery = prop.getProperty("nlpquery");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }


    @AfterMethod
    public void stopDriver(){
        login.logout();
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

    @Xray(test="NIAITM-85285")
    @Test(description = "AI Assist via Remind me Later")
    public void Testsuite_TalentPulse_001_AIAssistViaRemindMeLater(){
        try{
            tplp.clickRemindMeLater();
            String talentView = tplp.getTalentViewTab();
            Assert.assertEquals(talentView,talentViewTab,"Talent View Tab is not present");
            tplp.clickUseAIAssist();
            String aiSearchAssist = tplp.getAiSearchAssist();
            Assert.assertEquals(aiSearchAssist,aiSearchAssistTab,"AI Search Assist Tab is not present");
            boolean continueButtonDisableCheck = tplp.isContinueButtonDisabledWithText();
            Assert.assertTrue(continueButtonDisableCheck, "Continue button is not disabled with correct text");
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test="NIAITM-85286")
    @Test(description = "AI Assist via Try Now")
    public void Testsuite_TalentPulse_002_AIAssistViaTryNow(){
        try{
            String aiAssistTitle = tplp.getAiSearchAssistTitle();
            Assert.assertEquals(aiAssistTitle,aiSearchAssistTitle,"AI Search Assist Title does not match");
            String aiAssistSubTitle = tplp.getAiSearchAssistSubTitle();
            Assert.assertEquals(aiAssistSubTitle,aiSearchAssistSubTitle,"AI Search Assist SubTitle does not match");
            page.waitForTimeout(5000);
            tplp.clickTryNow();
            String aiSearchAssist = tplp.getAiSearchAssist();
            Assert.assertEquals(aiSearchAssist,aiSearchAssistTab,"AI Search Assist Tab is not present");
            boolean continueButtonDisableCheck = tplp.isContinueButtonDisabledWithText();
            Assert.assertTrue(continueButtonDisableCheck, "Continue button is not disabled with correct text");
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test="NIAITM-85287")
    @Test(description = "Suggestions & API check")
    public void Testsuite_TalentPulse_003_SuggestionAndRecentSearchAPICheck(){
        try{
            tplp.clickTryNow();
            String aiSearchAssist = tplp.getAiSearchAssist();
            Assert.assertEquals(aiSearchAssist,aiSearchAssistTab,"AI Search Assist Tab is not present");
            List<String> apiRecentSearches = new ArrayList<>();
            List<String> apiNlpSuggestions = new ArrayList<>();

            page.onResponse(response -> {
                if (response.url().contains("/search/v2?type=NLP_SEARCH_TYPE") && response.status() == 200) {
                    try {
                        String body = response.text();

                        // Parse JSON
                        ObjectMapper mapper = new ObjectMapper();
                        JsonNode root = mapper.readTree(body);

                        // recentSearchesResponse
                        apiRecentSearches.clear();
                        for (JsonNode item : root.path("recentSearchesResponse")) {
                            apiRecentSearches.add(item.path("searchInput").asText().trim());
                        }

                        // nlpInputSuggestions
                        apiNlpSuggestions.clear();
                        for (JsonNode item : root.path("nlpInputSuggestions")) {
                            apiNlpSuggestions.add(item.path("label").asText().trim());
                        }

                        System.out.println("✅ Captured API recent searches: " + apiRecentSearches);
                        System.out.println("✅ Captured API NLP suggestions: " + apiNlpSuggestions);

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });

            tplp.waitForRecentSearchesVisible();
            List<String> uiRecentSearches = tplp.getRecentSearchesTexts();

            tplp.waitForNlpSuggestionsVisible();
            List<String> uiNlpSuggestions = tplp.getNlpSuggestionsTexts();

            Assert.assertEquals(uiRecentSearches, apiRecentSearches, "Mismatch in Recent Searches between UI & API");
            Assert.assertEquals(uiNlpSuggestions, apiNlpSuggestions, "Mismatch in NLP Suggestions between UI & API");
            System.out.println("✅ Captured UI recent searches: " + uiRecentSearches);
            System.out.println("✅ Captured UI NLP suggestions: " + uiNlpSuggestions);

        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test="NIAITM-85288")
    @Test(description = "AI Assist -> Continue -> Report Download -> Modify")
    public void Testsuite_TalentPulse_004_AIAssistInputForm(){
        try{
            String aiAssistTitle = tplp.getAiSearchAssistTitle();
            Assert.assertEquals(aiAssistTitle,aiSearchAssistTitle,"AI Search Assist Title does not match");

            String aiAssistSubTitle = tplp.getAiSearchAssistSubTitle();
            Assert.assertEquals(aiAssistSubTitle,aiSearchAssistSubTitle,"AI Search Assist SubTitle does not match");

            tplp.clickTryNow();

            String talentView = tplp.getTalentViewTab();
            Assert.assertEquals(talentView,talentViewTab,"Talent View Tab is not present");

            String aiSearchAssist = tplp.getAiSearchAssist();
            Assert.assertEquals(aiSearchAssist,aiSearchAssistTab,"AI Search Assist Tab is not present");

            boolean continueButtonDisableCheck = tplp.isContinueButtonDisabledWithText();
            Assert.assertTrue(continueButtonDisableCheck, "Continue button is not disabled with correct text");

            tplp.talentViewEnterNlpQuery(nlpquery);

            boolean continueButtonEnableCheck = tplp.isContinueButtonEnabledWithText();
            Assert.assertTrue(continueButtonEnableCheck, "Continue button is not enabled with correct text");

            tplp.clickContinueButton();

            boolean isNlpQueryVisible = tplp.verifyNlpQueryVisible(nlpquery);
            Assert.assertTrue(isNlpQueryVisible, "Entered NLP query is not visible on All Reports page");

            String expectedMsg = "We have added key skills in your search based on the query you shared";

            Assert.assertTrue(tplp.verifyBannerText(expectedMsg), "Banner text did not match!");

            tplp.clickOnDownloadReport();
            tplp.waitForDownloadNowVisible();
            Assert.assertTrue(tplp.isDownloadNowVisible(), "Download button not visible");

            final String targetEndpoint = "/insights/html/pdf";
            java.util.concurrent.atomic.AtomicReference<Response> pdfResponseRef = new java.util.concurrent.atomic.AtomicReference<>();

            // Response listener
            BrowserContext ctx = page.context();
            ctx.onResponse(response -> {
                if (response.url().contains(targetEndpoint) && pdfResponseRef.get() == null) {
                    pdfResponseRef.set(response);
                }
            });

            // 1. Click download button & wait for download
            Download download = page.waitForDownload(() -> tplp.clickDownloadNow());

            // 2. Wait for "Preparing to download"
            tplp.waitForPreparingToDownloadMessage();
            Assert.assertTrue(tplp.isPreparingToDownloadVisible(), "'Preparing to download' not visible");

            // 3. Wait for "Report downloaded"
            tplp.waitForReportDownloadedMessage();
            Assert.assertTrue(tplp.isReportDownloadedVisible(), "'Report downloaded' message not visible");

            // 4. Assert API status after toast
            Response pdfResp = pdfResponseRef.get();
            Assert.assertNotNull(pdfResp, "Expected a call to " + targetEndpoint + " but none was captured");
            Assert.assertEquals(pdfResp.status(), 200, "PDF API did not return 200");
            System.out.println("API call to " + targetEndpoint + " returned 200");

            tplp.clickOnModifyButton();

            // === Verify same query is visible in input box again ===
            boolean isQueryInInput = tplp.verifyQueryInInputBox(nlpquery);
            Assert.assertTrue(isQueryInInput, "Query is not visible in input box after clicking Modify");

        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test="NIAITM-85289")
    @Test(description = "AI Assist Popular Queries")
    public void Testsuite_TalentPulse_005_AIAssist_PopularQueries(){
        try{
            String talentView = tplp.getTalentViewTab();
            Assert.assertEquals(talentView,talentViewTab,"Talent View Tab is not present");

            tplp.clickRemindMeLater();
            tplp.clickUseAIAssist();

            String aiSearchAssist = tplp.getAiSearchAssist();
            Assert.assertEquals(aiSearchAssist,aiSearchAssistTab,"AI Search Assist Tab is not present");

            boolean continueButtonDisableCheck = tplp.isContinueButtonDisabledWithText();
            Assert.assertTrue(continueButtonDisableCheck, "Continue button is not disabled with correct text");

            Assert.assertTrue(tplp.verifyPopularQueriesTitle(), "'Popular queries' title is not visible or incorrect");
            // Get text of first popular query
            String firstQueryText = tplp.getFirstPopularQueryText();

            // Click first popular query
            tplp.clickFirstPopularQuery();

            // Verify that same text appears in the input field
            boolean isSame = tplp.verifyPopularQueryInInput(firstQueryText);
            Assert.assertTrue(isSame, "First popular query is not visible in the input field");

            boolean continueButtonEnableCheck = tplp.isContinueButtonEnabledWithText();
            Assert.assertTrue(continueButtonEnableCheck, "Continue button is not enabled with correct text");

        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test="NIAITM-85289")
    @Test(description = "Entities API Check")
    public void Testsuite_TalentPulse_006_AIAssist_EntitiesAPICheck(){
        try{
            String aiAssistTitle = tplp.getAiSearchAssistTitle();
            Assert.assertEquals(aiAssistTitle,aiSearchAssistTitle,"AI Search Assist Title does not match");

            String aiAssistSubTitle = tplp.getAiSearchAssistSubTitle();
            Assert.assertEquals(aiAssistSubTitle,aiSearchAssistSubTitle,"AI Search Assist SubTitle does not match");

            tplp.clickTryNow();

            String talentView = tplp.getTalentViewTab();
            Assert.assertEquals(talentView,talentViewTab,"Talent View Tab is not present");

            String aiSearchAssist = tplp.getAiSearchAssist();
            Assert.assertEquals(aiSearchAssist,aiSearchAssistTab,"AI Search Assist Tab is not present");

            boolean continueButtonDisableCheck = tplp.isContinueButtonDisabledWithText();
            Assert.assertTrue(continueButtonDisableCheck, "Continue button is not disabled with correct text");

            tplp.talentViewEnterNlpQuery(nlpquery);

            boolean continueButtonEnableCheck = tplp.isContinueButtonEnabledWithText();
            Assert.assertTrue(continueButtonEnableCheck, "Continue button is not enabled with correct text");

            tplp.clickContinueButton();

            List<String> apiEndpoints = Arrays.asList(
                    "search/nlp/entities",
                    "talent/filters",
                    "search/v2",
                    "subscriptions/active",
                    "talent/overview",
                    "talent/company",
                    "talent/location",
                    "talent/role",
                    "talent/noticeperiod",
                    "talent/v1/location/details",
                    "talent/skills",
                    "talent/exp",
                    "talent/functionalArea",
                    "talent/industry",
                    "talent/college",
                    "talent/course"
            );

            Set<String> printedEndpoints = new HashSet<>();

            page.onResponse(response -> {
                String url = response.url();
                for (String endpoint : apiEndpoints) {
                    if (url.contains(endpoint) && !printedEndpoints.contains(endpoint)) {
                        printedEndpoints.add(endpoint);
                        int status = response.status();

                        String statusText = (status == 200) ? "PASS" : "FAIL";
                        String formattedLog = String.format(
                                "%-10s | %-35s | Status: %-3d",
                                statusText,
                                endpoint,
                                status,
                                url
                        );

                        System.out.println(formattedLog);
                    }
                }
            });

            page.waitForTimeout(5000);

            boolean isNlpQueryVisible = tplp.verifyNlpQueryVisible(nlpquery);
            Assert.assertTrue(isNlpQueryVisible, "Entered NLP query is not visible on All Reports page");

        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}

