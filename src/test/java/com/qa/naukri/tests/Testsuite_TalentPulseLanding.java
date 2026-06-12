package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentPulseLanding;
import com.qa.naukri.pages.UrlProviderPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_TalentPulseLanding extends Base {

    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    TalentPulseLanding tplp;
    Properties prop;
    Page page;
    LoginPage login;

    // Tab and card labels used in assertions
    String talentViewTab, competitorViewTab;
    String landingPageCardText1, landingPageCardText2, landingPageCardText3;

    // Talent View expectations
    String talentViewTabTitle;
    String expectedTalentViewTabKeySkills;
    String expectedTalentViewPopUpBooleanOption;
    String expectedTalentViewSearchCheckbox;
    String expectedTalentViewSkillsCheckbox;
    String expectedCandidateLocation;
    String expectedWorkExperience;
    String expectedTalentViewTabSubmitButton;

    // Competitor View expectations
    String competitorViewTabTitle;
    String expectedDepartmentTile;
    String expectedCompanyTitle;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();

            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            tplp = new TalentPulseLanding(generic, page);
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

            // Navigate to Landing
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");

            // Load only properties actually asserted in tests
            talentViewTab = prop.getProperty("talentViewTabTitle");
            competitorViewTab = prop.getProperty("competitorViewTabTitle");

            landingPageCardText1 = prop.getProperty("landingPageCardText1");
            landingPageCardText2 = prop.getProperty("landingPageCardText2");
            landingPageCardText3 = prop.getProperty("landingPageCardText3");

            talentViewTabTitle = prop.getProperty("talentViewTabTitleText");
            expectedTalentViewTabKeySkills = prop.getProperty("expectedTalentViewTabKeySkills");
            expectedTalentViewPopUpBooleanOption = prop.getProperty("expectedTalentViewPopUpBooleanOption");
            expectedTalentViewSearchCheckbox = prop.getProperty("expectedTalentViewSearchCheckbox");
            expectedTalentViewSkillsCheckbox = prop.getProperty("expectedTalentViewSkillsCheckbox");
            expectedCandidateLocation = prop.getProperty("expectedCandidateLocation");
            expectedWorkExperience = prop.getProperty("expectedWorkExperience");
            expectedTalentViewTabSubmitButton = prop.getProperty("expectedTalentViewTabSubmitButton");

            competitorViewTabTitle = prop.getProperty("competitorViewTabTitleText");
            expectedDepartmentTile = prop.getProperty("expectedDepartmentTile");
            expectedCompanyTitle = prop.getProperty("expectedCompanyTitle");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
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

    @Test(description = "Talent Pulse Landing page Talent View Tab Check")
    public void Testsuite_TalentPulse_001LandingPageTalentViewTabCheck() {
        try {
            tplp.clickRemindMeLater();
            String talentView = tplp.getTalentViewTab();
            Assert.assertEquals(talentView, talentViewTab, "Talent View Tab is not present");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Test(description = "Talent Pulse Landing page Competitor View Tab Check")
    public void Testsuite_TalentPulse_002LandingPageCompetitorViewTabCheck() {
        try {
            tplp.clickRemindMeLater();
            String competitorView = tplp.getCompetitorViewTab();
            Assert.assertTrue(competitorView.contains(competitorViewTab), "Competitor View Tab is not present");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Test(description = "Talent Pulse --> Talent View Default Check")
    public void Testsuite_TalentPulse_004TalentViewDefaultCheck() {
        try {
            tplp.clickRemindMeLater();
            // Title
            String tvTitle = tplp.getTalentViewTabTitle();
            Assert.assertEquals(tvTitle, talentViewTabTitle, "Talent View Title is not visible.");

            // Key Skills
            String keySkillsTitle = tplp.getKeySkillsTitle();
            Assert.assertEquals(keySkillsTitle, expectedTalentViewTabKeySkills, "Key Skills title does not match.");

            // Boolean OFF text
            String booleanToggle = tplp.getTalentViewTabBooleanOff();
            Assert.assertEquals(booleanToggle, expectedTalentViewPopUpBooleanOption, "Boolean OFF Text does not match.");


            // Skills mandatory checkbox
            String checkbox2Text = tplp.getTalentViewCheckBox2();
            Assert.assertEquals(checkbox2Text, expectedTalentViewSkillsCheckbox, "Checkbox 2 Text does not match.");

            // Candidate location
            String locationTitle = tplp.getLocationTitle();
            Assert.assertEquals(locationTitle, expectedCandidateLocation, "Candidate Location title does not match.");

            // Experience
            String workExperience = tplp.getWorkExperienceTitle();
            Assert.assertEquals(workExperience, expectedWorkExperience, "Work Experience title does not match.");

            // Submit button
            String submitBtn = tplp.getSubmitButton();
            Assert.assertEquals(submitBtn, expectedTalentViewTabSubmitButton, "Talent View Tab Submit button not found");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "It will test all the options are in the default state or not in the Talent View Tab")
    public void Testsuite_TalentPulse_005TalentViewDefaultStateCheck() {
        try {
            tplp.clickRemindMeLater();
            Assert.assertTrue(tplp.talentViewBooleanCheckOff(), "Boolean Button is not in the default state");
            Assert.assertTrue(tplp.isSkillMandatoryCheckboxDisabled(), "Mandatory Skills checkbox is not disabled in default state");

            tplp.clickOnToggleSwitch();
            Assert.assertTrue(tplp.isSkillMandatoryCheckboxDisabled(), "Mandatory Skills checkbox should remain disabled after toggle");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Designation Search")
    public void Testsuite_TalentPulse_007_DesignationSearch() {
        try {
            tplp.clickRemindMeLater();
            String tvTitle = tplp.getTalentViewTabTitle();
            Assert.assertEquals(tvTitle, talentViewTabTitle, "Talent View Title is not visible.");

            // Designation label
            Assert.assertTrue(tplp.isDesignationTitleVisible(), "'Designation' label is not visible.");

            String actualText = tplp.getDesignationTitleText().trim();
            Assert.assertTrue(actualText.contains("Designation"), "'Designation' label text missing.");

            // Include similar designations: visible + checked
            Assert.assertTrue(tplp.isIncludeSimilarDesignationsLabelVisible(), "'Include similar designations' label is not visible.");
            Assert.assertEquals(tplp.getIncludeSimilarDesignationsLabelText(), "Include similar designations", "Label text mismatch.");
            Assert.assertTrue(tplp.isIncludeSimilarDesignationsCheckboxUnChecked(), "'Include similar designations' checkbox should be checked.");

            System.out.println("All designation-related default values verifications passed successfully!");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // To check whether the entered Designation are visible in filters or not
}
