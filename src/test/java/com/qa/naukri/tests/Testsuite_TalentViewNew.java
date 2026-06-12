package com.qa.naukri.tests;

import com.microsoft.playwright.Response;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.*;
import com.qa.naukri.base.Base;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentViewPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.pages.TalentPulseLanding;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_TalentViewNew extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();
    TalentViewPage tpp;
    Properties prop;
    LoginPage login;

    // Frequently used test data / props
    String talentViewTabTitle, talentPulseText, talentViewText, competitorViewText;

    String tpSkill1, tpSkill2, tpSkill3, tpSkill4, tpSkill5;
    String tpLocation1, tpLocation2, tpLocation3, tpLocation4, tpLocation5;
    String minExperience, maxExperience, minFilterExperience, maxFilterExperience;
    String skillsLocationsExperienceList, skillsdesignationLocationsExperienceList;
    String designation;

    String expectedLocationFilter, expectedExperienceFilter;

    String copiedValue, copiedValue2;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            tpp = new TalentViewPage(generic, page);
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

            // Navigate to Pulse
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");

            // Load only the properties used in tests
            talentViewTabTitle = prop.getProperty("talentViewTabTitleText");

            tpSkill1 = prop.getProperty("tpSkill1");
            tpSkill2 = prop.getProperty("tpSkill2");
            tpSkill3 = prop.getProperty("tpSkill3");
            tpSkill4 = prop.getProperty("tpSkill4");
            tpSkill5 = prop.getProperty("tpSkill5");

            tpLocation1 = prop.getProperty("tpLocation1");
            tpLocation2 = prop.getProperty("tpLocation2");
            tpLocation3 = prop.getProperty("tpLocation3");
            tpLocation4 = prop.getProperty("tpLocation4");
            tpLocation5 = prop.getProperty("tpLocation5");

            minExperience = prop.getProperty("minExperience");
            maxExperience = prop.getProperty("maxExperience");
            minFilterExperience = prop.getProperty("minFilterExperience");
            maxFilterExperience = prop.getProperty("maxFilterExperience");

            skillsLocationsExperienceList = prop.getProperty("skillsLocationsExperienceList");
            skillsdesignationLocationsExperienceList = prop.getProperty("skillsdesignationLocationsExperienceList");

            designation = prop.getProperty("designation");

            expectedLocationFilter = prop.getProperty("expectedLocationFilter");
            expectedExperienceFilter = prop.getProperty("expectedExperienceFilter");

            copiedValue = prop.getProperty("copypasteskill1");
            copiedValue2 = prop.getProperty("copypasteskill2");

            talentPulseText = prop.getProperty("talentPulseText");
            talentViewText = prop.getProperty("talentViewText");
            competitorViewText = prop.getProperty("competitorViewText");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(ITestResult result) throws Exception {
        if(!fastLogin){
            login.logout(); 
        }
        playwrightFactory.getPage().close();
        playwrightFactory.getBrowser().close();
    }


    @Test(description = "UBA")
    public void Testsuite_TalentPulse() {
        try {
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Key skills -> Auto Concept with Boolean off")
    public void Testsuite_TalentPulse_001AutoSuggesterConceptBooleanOff() {
        try {
            tpp.clickRemindMeLater();
            String talentViewTitle = tpp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");

            List<String> expectedNames = new ArrayList<>();

            page.onResponse(response -> {
                if (response.url().contains("/suggest/dsCommonSuggester") && response.status() == 200) {
                    try {
                        String body = response.text();
                        if (body.startsWith("typeof")) {
                            int start = body.indexOf('(');
                            int end = body.lastIndexOf(')');
                            if (start > -1 && end > start) {
                                body = body.substring(start + 1, end);
                            }
                        }
                        ObjectMapper mapper = new ObjectMapper();
                        JsonNode root = mapper.readTree(body);
                        JsonNode titleArray = root.path("resultList").path("title");

                        if (titleArray.isArray()) {
                            expectedNames.clear();
                            for (JsonNode item : titleArray) {
                                JsonNode nameNode = item.path("name");
                                if (nameNode.isArray() && nameNode.size() > 0) {
                                    expectedNames.add(nameNode.get(0).asText());
                                }
                            }
                            System.out.println("✅ Captured names: " + expectedNames);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            tpp.talentViewWriteSkills(tpSkill4);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill4), "Skill name not visible");

            page.waitForSelector("//span[text()='AI suggested keywords']", new Page.WaitForSelectorOptions().setTimeout(10000));
            Locator label = page.locator("//span[text()='AI suggested keywords']");
            System.out.println(label.isVisible()
                    ? "✅ 'AI suggested keywords' label is visible."
                    : "❌ 'AI suggested keywords' label is NOT visible.");

            page.waitForTimeout(10000);
            for (String name : expectedNames) {
                String xpath = "//ul[@class='tags']//span[@title=\"" + name + "\"]";
                Locator skillElement = page.locator(xpath);
                System.out.println((skillElement.count() > 0 && skillElement.isVisible())
                        ? "✅ " + name + " is visible."
                        : "❌ " + name + " is missing or not visible.");
            }
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "This will copy skill & paste it in Skills input field")
    public void Testsuite_TalentPulse_002CopyPasteSkillBooleanOn() {
        try {
            tpp.clickRemindMeLater();

            String copiedValue = "( Capital Market OR Asset Management OR Wealth Management OR Asset & Wealth Management ) AND ( Operations Management OR Operations )";
            String selector = "input[placeholder='Add your target skills or roles here']";

            page.locator(selector).click();

            page.evaluate("([selector, value]) => {" +
                    "  const el = document.querySelector(selector);" +
                    "  if (el) {" +
                    "    el.focus();" +
                    "    const clipboardData = new DataTransfer();" +
                    "    clipboardData.setData('text/plain', value);" +
                    "    const pasteEvent = new ClipboardEvent('paste', {" +
                    "      bubbles: true," +
                    "      cancelable: true," +
                    "      clipboardData: clipboardData" +
                    "    });" +
                    "    el.dispatchEvent(pasteEvent);" +
                    "  }" +
                    "}", new Object[]{selector, copiedValue});

            page.waitForTimeout(2000);

            boolean booleanOn = tpp.booleanOn();
            Assert.assertTrue(booleanOn, "Boolean switch is not turned on as expected.");

            tpp.clickOnSubmitButton();
            boolean res = tpp.verifyTagsInHomePage2(copiedValue2);
            Assert.assertTrue(res, "Skill '" + copiedValue2 + "' doesn't match");

            Locator downloadButton = page.locator("//span[text()='Download report']");
            downloadButton.waitFor(new Locator.WaitForOptions().setTimeout(6000));
            Assert.assertTrue(downloadButton.isVisible(), "❌ Download button not visible");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Skills & Locations and check if they are visible or not in the input field")
    public void Testsuite_TalentPulse_003TalentViewAddSkillsAndLocations() {
        try {
            tpp.clickRemindMeLater();
            String talentViewTitle = tpp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");

            // Skills
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill1), "Skill 1 name not visible");
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill2), "Skill 2 name not visible");

            // Locations
            tpp.clickOnWorkExperience();
            tpp.talentViewWriteLocation(tpLocation1);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation1), "Location 1 not visible");
            tpp.talentViewWriteLocation(tpLocation2);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation2), "Location 2 not visible");
            tpp.talentViewWriteLocation(tpLocation3);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation3), "Location 3 not visible");
            tpp.talentViewWriteLocation(tpLocation4);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation4), "Location 4 not visible");
            tpp.talentViewWriteLocation(tpLocation5);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation5), "Location 5 not visible");

            // Experience
            tpp.clickOnCandidateLocation();
            tpp.talentViewWriteMinExperience(minExperience);
            Assert.assertTrue(tpp.isVisibleMinExpPopUp(minExperience), "Min. Experience not visible");
            tpp.talentViewWriteMaxExperience(maxExperience);
            Assert.assertTrue(tpp.isVisibleMaxExpPopUp(maxExperience), "Max. Experience not visible");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "It will check skills, locations and experience are visible or not in the Talent View Home Page")
    public void Testsuite_TalentPulse_004TalentViewAllReportsPage() {
        try {
            tpp.clickRemindMeLater();
            // Skills
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill1), "Skill 1 name not visible");
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill2), "Skill 2 name not visible");

            // Locations
            tpp.clickOnWorkExperience();
            tpp.talentViewWriteLocation(tpLocation1);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation1), "Location 1 not visible");
            tpp.talentViewWriteLocation(tpLocation2);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation2), "Location 2 not visible");
            tpp.talentViewWriteLocation(tpLocation3);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation3), "Location 3 not visible");
            tpp.talentViewWriteLocation(tpLocation4);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation4), "Location 4 not visible");
            tpp.talentViewWriteLocation(tpLocation5);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation5), "Location 5 not visible");

            // Experience
            tpp.clickOnCandidateLocation();
            tpp.talentViewWriteMinExperience(minExperience);
            Assert.assertTrue(tpp.isVisibleMinExpPopUp(minExperience), "Min. Experience not visible");
            tpp.talentViewWriteMaxExperience(maxExperience);
            Assert.assertTrue(tpp.isVisibleMaxExpPopUp(maxExperience), "Max. Experience not visible");

            // Submit and verify tags on homepage
            tpp.clickOnSubmitButton();
//            To do by hovering on truncated text
//            page.waitForTimeout(10000);
//            boolean res = tpp.verifyTagsInHomePage(skillsLocationsExperienceList);
//            Assert.assertTrue(res, "Some skills, locations, or experience values are not visible on the homepage.");
//            System.out.println("Verified skills, location and experience values on Talent Pulse Homepage.");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Locations to check if they are visible or not in the filters")
    public void Testsuite_TalentPulse_005TalentViewLocationFilter() {
        try {
            tpp.clickRemindMeLater();
            String talentViewTitle = tpp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");

            // Skills
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill1), "Skill 1 name not visible");
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill2), "Skill 2 name not visible");

            // Locations
            tpp.clickOnWorkExperience();
            tpp.talentViewWriteLocation(tpLocation1);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation1), "Location 1 not visible");
            tpp.talentViewWriteLocation(tpLocation2);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation2), "Location 2 not visible");
            tpp.talentViewWriteLocation(tpLocation3);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation3), "Location 3 not visible");
            tpp.talentViewWriteLocation(tpLocation4);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation4), "Location 4 not visible");
            tpp.talentViewWriteLocation(tpLocation5);
            Assert.assertTrue(tpp.isVisibleLocationPopUp(tpLocation5), "Location 5 not visible");

            // Experience
            tpp.clickOnCandidateLocation();
            tpp.talentViewWriteMinExperience(minExperience);
            Assert.assertTrue(tpp.isVisibleMinExpPopUp(minExperience), "Min. Experience not visible");
            tpp.talentViewWriteMaxExperience(maxExperience);
            Assert.assertTrue(tpp.isVisibleMaxExpPopUp(maxExperience), "Max. Experience not visible");

            // Submit and verify location filter dropdown values
            tpp.clickOnSubmitButton();
            page.waitForTimeout(10000);

            tpp.clickOnFilter(expectedLocationFilter);

            List<String> expectedLocations = Arrays.asList(tpLocation1, tpLocation2, tpLocation3, tpLocation4, tpLocation5);
            List<String> actualLocations = tpp.getLocationsInFilterDropdown();

            Collections.sort(expectedLocations);
            Collections.sort(actualLocations);

            Assert.assertEquals(actualLocations, expectedLocations,
                    "Location filter dropdown values do not match expected values.\nExpected: "
                            + expectedLocations + "\nActual: " + actualLocations);

            System.out.println("Verified location filter dropdown contains only expected values: " + actualLocations);
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Experience to check if it is visible or not in the filters")
    public void Testsuite_TalentPulse_006TalentViewExperienceFilter() {
        try {
            tpp.clickRemindMeLater();
            String talentViewTitle = tpp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");

            // Skills
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill1), "Skill 1 name not visible");
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill2), "Skill 2 name not visible");

            // Experience
            tpp.talentViewWriteMinExperience(minExperience);
            Assert.assertTrue(tpp.isVisibleMinExpPopUp(minExperience), "Min. Experience not visible");
            tpp.talentViewWriteMaxExperience(maxExperience);
            Assert.assertTrue(tpp.isVisibleMaxExpPopUp(maxExperience), "Max. Experience not visible");

            // Submit and open filter
            tpp.clickOnSubmitButton();
            page.waitForTimeout(10000);

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(minFilterExperience, maxFilterExperience);
            tpp.clickOnRangeSubmitButton();

            String expectedExperienceLabel = "Experience (1)";

            String actualExperience = tpp.getVisibleExperienceFilterText().trim();
            Assert.assertEquals(actualExperience, expectedExperienceLabel,
                    "Experience filter mismatch.\nExpected: " + expectedExperienceLabel + "\nActual: " + actualExperience);

            System.out.println("Verified experience filter matches expected values: " + actualExperience);
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Here it will add a skill and check report download is working or not")
    public void Testsuite_TalentPulse_007AssetAndWealthManagement() {
        try {
            tpp.clickRemindMeLater();
            String talentViewTitle = tpp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");

            tpp.clickOnToggleSwitch();

            tpp.talentViewWriteSkills(tpSkill3);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill3), "Skill '" + tpSkill3 + "' not visible");
            tpp.clickOnSubmitButton();
            Assert.assertTrue(tpp.verifyTagsInHomePage(tpSkill3), "Skill '" + tpSkill3 + "' doesn't match");
            
            TalentPulseLanding tplp = new TalentPulseLanding(generic, page);
            
            tplp.clickOnDownloadReport();
            tplp.waitForDownloadNowVisible();
            Assert.assertTrue(tplp.isDownloadNowVisible(), "Download button not visible");
            final String targetEndpoint = "/insights/html/pdf";


            // Register listener first, then click to avoid missing the response before
            // waitForResponse sets up its internal handler.
            // Explicit 20 s timeout to wait for the response.
            Response pdfResp = page.waitForResponse(
                response -> response.url().contains(targetEndpoint),
                new Page.WaitForResponseOptions().setTimeout(20000),
                () -> {
                    tplp.clickDownloadNow();
            
                    tplp.waitForPreparingToDownloadMessage();
                    Assert.assertTrue(tplp.isPreparingToDownloadVisible(),
                            "'Preparing to download' not visible");
                }
            );

            // 4. Assert API returned 200; throw on any other status so catch block handles it
            if (pdfResp.status() != 200) {
                throw new RuntimeException("PDF API returned unexpected status " + pdfResp.status()
                        + " for " + targetEndpoint);
            }
            System.out.println("API call to " + targetEndpoint + " returned 200");

            // 5. Assert toast messages after confirmed 200 response
            tplp.waitForReportDownloadedMessage();
            Assert.assertTrue(tplp.isReportDownloadedVisible(), "'Report downloaded' message not visible");
            tplp.clickOnModifyButton();
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Test(description = "Toggle Switch Between Views")
    public void Testsuite_TalentPulse_008_ToggleSwitch(){
        try{
            tpp.clickRemindMeLater();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnWorkExperience();
            tpp.talentViewWriteLocation(tpLocation1);
            tpp.talentViewWriteLocation(tpLocation2);
            tpp.talentViewWriteLocation(tpLocation3);
            tpp.talentViewWriteLocation(tpLocation4);
            tpp.talentViewWriteLocation(tpLocation5);
            tpp.clickOnCandidateLocation();
            tpp.clickOnSubmitButton();
            String talentViewTitle = tpp.getTalentViewText();
            Assert.assertEquals(talentViewTitle,talentViewText,"Talent View Title is not visible.");
            tpp.clickOnSwitchView();
            page.waitForTimeout(5000);
//            To Do locator is getting identified at 2 places
//            String competitorViewTitle = tpp.getCompetitorViewText();
//            Assert.assertEquals(competitorViewTitle,competitorViewText,"Competitor View Title is not visible.");
//            tpp.clickOnCompetitorView();
        }catch (Exception e ){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Here it will add a skill and check report download is working or not")
    public void Testsuite_TalentPulse_009ForgingDies() {
        try {
            tpp.clickRemindMeLater();
            String talentViewTitle = tpp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");
            tpp.clickOnToggleSwitch();
            tpp.talentViewWriteSkills(tpSkill5);
            Assert.assertTrue(tpp.isVisibleSkillPopUp(tpSkill5), "Skill '" + tpSkill5 + "' not visible");
            tpp.clickOnSubmitButton();
            Assert.assertTrue(tpp.verifyTagsInHomePage(tpSkill5), "Skill '" + tpSkill5 + "' doesn't match");

            final String targetEndpoint = "/insights/html/pdf";
            AtomicReference<Response> pdfResponseRef = new AtomicReference<>();
            BrowserContext ctx = page.context();
            ctx.onResponse(response -> {
                if (response.url().contains(targetEndpoint) && pdfResponseRef.get() == null) {
                    pdfResponseRef.set(response);
                }
            });

            tpp.clickOnDownloadReport();
            Locator downloadButton = page.locator("//button[text()='Download']");
            downloadButton.waitFor(new Locator.WaitForOptions().setTimeout(5000));
            Assert.assertTrue(downloadButton.isVisible(), "Download button not visible");

            page.waitForDownload(downloadButton::click);

            Locator preparingMsg = page.locator("text=Preparing to download");
            preparingMsg.waitFor(new Locator.WaitForOptions().setTimeout(10000));
            Assert.assertTrue(preparingMsg.isVisible(), "'Preparing to download' not visible");

            Locator doneMsg = page.locator("text=Report downloaded");
            doneMsg.waitFor(new Locator.WaitForOptions().setTimeout(10000));
            Assert.assertTrue(doneMsg.isVisible(), "'Report downloaded' message not visible");

            Response pdfResp = pdfResponseRef.get();
            Assert.assertNotNull(pdfResp, "Expected a call to " + targetEndpoint + " but none was captured");
            Assert.assertEquals(pdfResp.status(), 200, "PDF API did not return 200");
            System.out.println("API call to " + targetEndpoint + " returned 200");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}
