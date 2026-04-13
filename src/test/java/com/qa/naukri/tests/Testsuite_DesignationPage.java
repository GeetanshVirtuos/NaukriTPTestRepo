package com.qa.naukri.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.pages.*;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_DesignationPage extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();
    DesignationPage dp;
    Properties prop;
    LoginPage login;
    String talentViewTabTitle, talentPulseText, talentViewText, competitorViewText;
    String tpSkill1, tpSkill2, tpSkill3, tpSkill4;
    String tpLocation1, tpLocation2, tpLocation3, tpLocation4, tpLocation5, location;
    String minExperience, maxExperience, minFilterExperience, maxFilterExperience, experience;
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

            dp = new DesignationPage(generic, page);
            login = new LoginPage(generic, page);

            // Login
            String username = prop.getProperty("talentPulseUsername");
            String password = prop.getProperty("talentPulsePassword");
            login.login(RloginWeb, username, password);

            // Navigate to Pulse
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");

            // Load only the properties used in tests
            talentViewTabTitle = prop.getProperty("talentViewTabTitleText");

            tpSkill1 = prop.getProperty("tpSkill1");
            tpSkill2 = prop.getProperty("tpSkill2");
            tpSkill3 = prop.getProperty("tpSkill3");
            tpSkill4 = prop.getProperty("tpSkill4");

            tpLocation1 = prop.getProperty("tpLocation1");
            tpLocation2 = prop.getProperty("tpLocation2");
            tpLocation3 = prop.getProperty("tpLocation3");
            tpLocation4 = prop.getProperty("tpLocation4");
            tpLocation5 = prop.getProperty("tpLocation5");
            location = prop.getProperty("location");

            minExperience = prop.getProperty("minExperience");
            maxExperience = prop.getProperty("maxExperience");
            minFilterExperience = prop.getProperty("minFilterExperience");
            maxFilterExperience = prop.getProperty("maxFilterExperience");
            experience = prop.getProperty("experience");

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
        login.logout();
        playwrightFactory.getPage().close();
        playwrightFactory.getBrowser().close();
    }


    @Test(description = "Designation -> Auto Concept with Boolean off")
    public void Testsuite_TalentPulse_001AutoConceptDesignationBooleanOff() {
        try {
            dp.clickRemindMeLater();
            String talentViewTitle = dp.getTalentViewTabTitle();
            Assert.assertEquals(talentViewTitle, talentViewTabTitle, "Talent View Title is not visible.");

            final List<String> expectedNames = new ArrayList<>();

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
                            System.out.println("✅ Captured designation suggestions: " + expectedNames);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            dp.talentViewWriteSkills(tpSkill4);
            Assert.assertTrue(dp.isVisibleSkillPopUp(tpSkill4), "Skill name not visible");

            dp.clickOnWorkExperience();

            final String designationInputXpath = "//input[@data-testid='designation-input']";
            page.click(designationInputXpath);

            final String labelXpath = "//span[text()='Related designations']";
            page.waitForSelector(labelXpath, new Page.WaitForSelectorOptions().setTimeout(5000));
            Locator label = page.locator(labelXpath);
            System.out.println(label.isVisible()
                    ? "✅ Related designations label is visible."
                    : "❌ Related designations label is NOT visible.");

            page.waitForTimeout(1000);
            for (String name : expectedNames) {
                String xpath = "//ul[@class='tags']//span[@title=\"" + name + "\"]";
                Locator suggestionChip = page.locator(xpath);
                System.out.println((suggestionChip.count() > 0 && suggestionChip.isVisible())
                        ? "✅ " + name + " is visible."
                        : "❌ " + name + " is missing or not visible.");
            }
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Designation Search -> Verify chips on Talent View Home Page")
    public void Testsuite_TalentPulse_002_DesignationSearch() {
        try {
            dp.clickRemindMeLater();
            dp.talentViewWriteSkills(tpSkill1);
            dp.talentViewWriteSkills(tpSkill2);
            Assert.assertTrue(dp.isVisibleSkillPopUp(tpSkill1), "Skill 1 name not visible");
            Assert.assertTrue(dp.isVisibleSkillPopUp(tpSkill2), "Skill 2 name not visible");

            dp.clickOnWorkExperience();
            dp.talentViewWriteDesignation(designation);
            dp.clickOnKeySkills();

            dp.talentViewWriteLocation(tpLocation1);
            Assert.assertTrue(dp.isVisibleLocationPopUp(tpLocation1), "Location 1 not visible");
            dp.talentViewWriteLocation(tpLocation2);
            Assert.assertTrue(dp.isVisibleLocationPopUp(tpLocation2), "Location 2 not visible");
            dp.talentViewWriteLocation(tpLocation3);
            Assert.assertTrue(dp.isVisibleLocationPopUp(tpLocation3), "Location 3 not visible");
            dp.talentViewWriteLocation(tpLocation4);
            Assert.assertTrue(dp.isVisibleLocationPopUp(tpLocation4), "Location 4 not visible");
            dp.talentViewWriteLocation(tpLocation5);
            Assert.assertTrue(dp.isVisibleLocationPopUp(tpLocation5), "Location 5 not visible");

            dp.clickOnCandidateLocation();
            dp.talentViewWriteMinExperience(minExperience);
            Assert.assertTrue(dp.isVisibleMinExpPopUp(minExperience), "Min. Experience not visible");
            dp.talentViewWriteMaxExperience(maxExperience);
            Assert.assertTrue(dp.isVisibleMaxExpPopUp(maxExperience), "Max. Experience not visible");

            dp.clickOnSubmitButton();
            page.waitForTimeout(5000);
            boolean res = dp.verifyTagsInHomePage(skillsdesignationLocationsExperienceList);
            Assert.assertTrue(res, "Some skills, designation, locations, or experience values are not visible on the homepage.");
            System.out.println("Verified skills, designation, location and experience values on Talent Pulse Homepage.");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Designation Search Sorting")
    public void Testsuite_TalentPulse_003_DesignationSearchSorting() {
        try {
            dp.setupDesignationSearch(tpSkill1, tpSkill2,tpLocation1,tpLocation2,tpLocation3,tpLocation4,tpLocation5);

            List<Integer> descValues = dp.getCandidateCounts();
            List<Integer> expectedDesc = new ArrayList<>(descValues);
            expectedDesc.sort(Collections.reverseOrder());

            Assert.assertEquals(descValues, expectedDesc, "❌ Candidates are not in descending order by default");

            dp.clickSortIcon();
            dp.waitForSorting();

            List<Integer> ascValues = dp.getCandidateCounts();
            List<Integer> expectedAsc = new ArrayList<>(ascValues);
            Collections.sort(expectedAsc);

            Assert.assertEquals(ascValues, expectedAsc, "❌ Candidates are not in ascending order after clicking sort");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Designation Page Top Widgets")
    public void Testsuite_TalentPulse_004_DesignationPage(){
        try{
            dp.setupDesignationSearch(tpSkill1, tpSkill2,tpLocation1,tpLocation2,tpLocation3,tpLocation4,tpLocation5);

            Assert.assertTrue(dp.isTotalCandidatesLabelVisible(), "Label 'Total candidates' is not visible");
            Assert.assertTrue(dp.isMedianCTCLabelVisible(), "Label 'Median CTC' is not visible");
            Assert.assertTrue(dp.isMostCandidatesLabelVisible(), "Label 'Most candidates' is not visible");
            Assert.assertTrue(dp.isMostInDemandLabelVisible(), "Label 'Most in-demand' is not visible");

            Assert.assertFalse(dp.getTotalCandidates().isEmpty(), "Total candidates value is empty");
            Assert.assertFalse(dp.getMedianCTC().isEmpty(), "Median CTC value is empty");
            Assert.assertFalse(dp.getMostCandidatesNumber().isEmpty(), "Most candidates number value is empty");
            Assert.assertFalse(dp.getMostCandidatesRole().isEmpty(), "Most candidates role is empty");
            Assert.assertFalse(dp.getMostInDemand().isEmpty(), "Most in-demand value is empty");

        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Exclude Designation")
    public void Testsuite_TalentPulse_005_ExcludeDesignation(){
        try{
            dp.setupDesignationSearch(tpSkill1, tpSkill2,tpLocation1,tpLocation2,tpLocation3,tpLocation4,tpLocation5);
            dp.selectDesignationCheckboxByRowIndex(0);
            dp.selectDesignationCheckboxByRowIndex(1);

            List<String> excludedNames = dp.getDesignationNamesByRowIndex(0, 1);

            dp.confirmExcludeSelections();

            for (String name : excludedNames) {
                dp.searchInMainSearchBox(name);
                boolean presentInTable = dp.isDesignationPresentInTable(name);
                Assert.assertFalse(presentInTable, "❌ Designation '" + name + "' should NOT appear in table after exclusion");
            }
            dp.openMoreFilters();

            for (String name : excludedNames) {
                dp.searchInDesignationFilter(name);
                boolean presentInFilter = dp.isDesignationPresentInFilterResults(name);
                Assert.assertFalse(presentInFilter, "❌ Designation '" + name + "' should NOT appear in designation filter after exclusion");
            }
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Include Similar Designation Widget")
    public void Testsuite_TalentPulse_006_IncludeSimilarDesignationWidget(){
        try{
            dp.setUpSimilarDesignationSearch(tpSkill1, designation,location,minExperience,experience);
            Assert.assertTrue(dp.getSimilarDesignationsBannerText().contains("designations found"), "Similar designations banner not visible!");
            dp.clickOnAddSimilarDesignations();
            String modalHeading = dp.isModalVisible();
            Assert.assertEquals(modalHeading.trim(), "Similar designations", "Modal heading mismatch or modal not visible!");

            String titleText = dp.getModalTitleText();
            Assert.assertEquals(titleText.trim(), "Similar designations", "Modal title text mismatch!");

            String subTitleText = dp.getModalSubtitleText();
            Assert.assertEquals(subTitleText.trim(), "We have identified others designation similar to your input", "Modal subtitle text mismatch!");

            String cancelCtaText = dp.isCancelButtonVisible();
            Assert.assertEquals(cancelCtaText.trim(), "Cancel", "Cancel CTA text mismatch!");

            String addDesignationsCtaText = dp.isAddDesignationsButtonVisible();
            Assert.assertEquals(addDesignationsCtaText.trim(), "Add designations", "Add designations CTA text mismatch!");

            dp.clickOnAddDesignations();

        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}
