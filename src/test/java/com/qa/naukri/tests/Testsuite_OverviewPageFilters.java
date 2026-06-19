package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.Assert;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_OverviewPageFilters extends Base {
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
        try{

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
                
            // Navigate to Talent insights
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

            // New Subscription Enabled modal
            String newSubModalHeading = "//span[text()=\"Activation enabled!\"]";
            String newSubModalCloseBtn = "//button[text()=\"Okay, got it\"]";

            // Wait a moment for the page to stabilize/modal to appear
            page.waitForTimeout(1000);

            // Check if the modal heading is visible on the page
            if (page.locator(newSubModalHeading).isVisible()) {
                // If found, click the 'Okay' button to close the modal
                page.locator(newSubModalCloseBtn).click();
                System.out.println("New Subscription Enabled modal found");
            } else {
                System.out.println("New Subscription Enabled modal not found");
            }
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

    @Test(description = "Experience Filter Histogram test : click on histogram and verify the experience filter is applied correctly")
    public void Testsuite_OverviewPageFilters_001_ExperienceFilterHistogramViewTest() {
        try {
            tpp.clickRemindMeLater();
            tpp.talentViewWriteSkills("Moment Js");
            tpp.pressEscape();

            tpp.talentViewWriteLocation("Bengaluru");
            tpp.clickOnKeySkills();

            tpp.clickOnSubmitButton();
            // page.waitForTimeout(2000);

            TalentViewPage overViewPage = new TalentViewPage(generic, page);
            int[][] experienceFilters = {
                    {0, 0, 2},
                    {1, 2, 4},
                    {2, 4, 6},
                    {3, 6, 8},
                    {4, 8, 12},
                    {5, 12, 30}
            };

            for (int[] experienceFilter : experienceFilters) {
                String histogramNumber = String.valueOf(experienceFilter[0]);
                int expectedMinExperience = experienceFilter[1];
                int expectedMaxExperience = experienceFilter[2];

                overViewPage.clickOnFilter(expectedExperienceFilter);
                overViewPage.clickOnExperienceFilterHistogram(histogramNumber);

                try {
                    int minExperienceFromTalentMatrix = overViewPage.getMinExperienceFromTalentMatrix();
                    int maxExperienceFromTalentMatrix = overViewPage.getMaxExperienceFromTalentMatrix();

                    Assert.assertEquals(minExperienceFromTalentMatrix, expectedMinExperience, "Min experience from talent matrix is not equal to min filter experience");
                    if( Integer.parseInt(histogramNumber) < 5 ){
                        Assert.assertEquals(maxExperienceFromTalentMatrix, expectedMaxExperience, "Max experience from talent matrix is not equal to max filter experience");
                    } else {
                        Assert.assertTrue(maxExperienceFromTalentMatrix <= expectedMaxExperience, "Max experience from talent matrix is greater than max filter experience");
                    }
                } finally {
                    overViewPage.clickOnResetFiltersButton();
                }
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}
