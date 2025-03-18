package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import com.qa.naukri.util.UbaEventWriter;
import com.qa.naukri.xray.Xray;

//import org.apache.groovy.json.internal.IO;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONString;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


import java.io.IOException;
import java.util.*;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;
import static com.qa.naukri.pages.NetworkListener.payloadList;


public class Testsuite_TalentView extends Base{
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();


    TalentViewPage tpp;
    Properties prop;
    String MNRLoginUrl;
    String MNRLogoutUrl;
    String username;
    String password;
    LoginPage login;
    NetworkListener network;


    String expectedTalentViewPopUpTitle, expectedTalentViewPopUpSubTitle, expectedTalentViewPopUpBooleanOption, expectedTalentViewPopUpClearAll, expectedTalentViewButtonOption1, expectedTalentViewButtonOption2, expectedTalentViewButtonPopUpSubmitButton;
    String tpSkill1, tpSkill2, tpSkill2Wrong;
    String booleanAND, booleanOR, booleanBracketStart, booleanBracketEnd, booleanOptionTitle, booleanNOT;
    String expectedTalentViewHomePageTitle;
    String expectedLocationFilter, expectedExperienceFilter, expectedIndustryFilter, expectedCTCFilter, expectedInstituteFilter;
    String expectedLocation, expectedCTC, expectedIndustry, expectedInstitute, expectedExperience, expectedMoreFilter, expectedCompanyFilter;
    String locations, location2;
    String industry;
    String institutes, companies, role;
    String designationSearch, companySearch, departmentSearch;
    String expectedDesignationFilter, expectedDepartmentFilter;
    String departments;
    String infoCardList;
    String companyHomePageTitle;
    String noticePeriodList, expWidgetList;
    String expWidgetTitle, expectedCourseTitleWidget;
    String expectedInstituteWidgetTitle, expectedDepartmentWidgetTitle,expectedCompanyWidgetTitle,expectedLocationWidgetTitle,  expectedDesignationWidgetTitle, expectedExperienceWidgetTitle;
    String tppExperienceMinYear, tppExperienceMaxYear;
    String tppAbsoluteMinCTC, tppAbsoluteMaxCTC;
    String tppPercentileMin, tppPercentileMax, skillsList;
    String locationViewDetailsURL, companyViewDetailsURL, designationViewDetailsURL, skillViewDetailsURL, experienceViewDetailsURL, talentMatrixViewDetailsURL, departmentViewDetailsURL, industryViewDetailsURL, courseViewDetailsURL, instituteViewDetailsURL;
    String expectedDepartmentName;
    String environment;
    String expectedCourse, expectedSkill, expectedTalentMatrix;
    String expectedLocationPageURL, expectedCompanyPageURL, expectedDesignationPageURL, expectedIndustryPageURL, expectedInstitutePageURL;
    String expectedDemandColumnTitle, expectedSupplyColumnTitle, expectedMedianCTCColumnTitle;
    String searchedInstitute;
    String expectedDemand;
    String expectedSupplyLocation, expectedSupplyCompany, expectedSupplyDesignation, expectedSupplyIndustry, expectedSupplyInstitute;
    String expectedSearchedLocation, expectedSearchCompany, expectedSearchDesignation, expectedSearchIndustry, expectedSearchInstitute;
    String locationInput, companyInput, designationInput, industryInput, instituteInput;
    String demandLocationURI, demandCompanyURI, demandDesignationURI, demandIndustryURI, demandInstituteURI;
    String supplyLocationURI, supplyCompanyURI, supplyDesignationURI, supplyIndustryURI, supplyInstituteURI;
    String demandKey, supplyKey, locationKey, companyKey, industryKey, designationKey, instituteKey;
    String expectedSupplyTooltipContent;
    String expectedDemandTooltipContent,expectedDemandTooltipContent2;
    String tppAbsoluteMaxCTC2, locations2;
    String expectedSearch1, expectedSearch2, expectedSearch3, expectedSearch4, expectedSearch5, expectedSearch6, expectedSearch7, expectedSearch8;
    String expectedSkill7, expectedSkill8;
    String locations3, companies2, designations, designations2, industry2, institutes2;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();
    String expContent;


    @BeforeMethod
    public void startMethod() {
        try {
            System.out.println("Is this getting triggered");
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));
            tpp = new TalentViewPage(generic, page);
            login = new LoginPage(generic, page);
            network = new NetworkListener();
//            network.setPage(page);


            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("talentPulseUsername");
            password = prop.getProperty("talentPulsePassword");



            login.login(RloginWeb, username,password);
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");
            tpp.clickOnTalentViewButton();



            expectedTalentViewPopUpTitle = prop.getProperty("expectedTalentViewPopUpTitle");
            expectedTalentViewPopUpSubTitle = prop.getProperty("expectedTalentViewPopUpSubTitle");
            expectedTalentViewPopUpBooleanOption = prop.getProperty("expectedTalentViewPopUpBooleanOption");
            expectedTalentViewPopUpClearAll = prop.getProperty("expectedTalentViewPopUpClearAll");
            expectedTalentViewButtonOption1 = prop.getProperty("expectedTalentViewButtonOption1");
            expectedTalentViewButtonOption2 = prop.getProperty("expectedTalentViewButtonOption2");
            expectedTalentViewButtonPopUpSubmitButton = prop.getProperty("expectedTalentViewButtonPopUpSubmitButton");

            tpSkill1 = prop.getProperty("tpSkill1");
            tpSkill2 = prop.getProperty("tpSkill2");
            tpSkill2Wrong = prop.getProperty("tpSkill2Wrong");


            booleanAND = prop.getProperty("booleanAND");
            booleanOR = prop.getProperty("booleanOR");
            booleanBracketStart = prop.getProperty("booleanBracketStart");
            booleanBracketEnd = prop.getProperty("booleanBracketEnd");
            booleanOptionTitle = prop.getProperty("booleanOptionTitle");
            booleanNOT = prop.getProperty("booleanNOT");

            expectedTalentViewHomePageTitle = prop.getProperty("expectedTalentViewHomePageTitle");
            expectedLocationFilter = prop.getProperty("expectedLocationFilter");
            expectedExperienceFilter = prop.getProperty("expectedExperienceFilter");
            expectedIndustryFilter = prop.getProperty("expectedIndustryFilter");
            expectedCTCFilter = prop.getProperty("expectedCTCFilter");
            expectedInstituteFilter = prop.getProperty("expectedInstituteFilter");

            expectedLocation = prop.getProperty("expectedLocation");
            expectedCTC = prop.getProperty("expectedCTC");
            expectedExperience = prop.getProperty("expectedExperience");
            expectedIndustry = prop.getProperty("expectedIndustry");
            expectedInstitute = prop.getProperty("expectedInstitute");
            expectedMoreFilter= prop.getProperty("expectedMoreFilter");

            locations = prop.getProperty("locations");
            location2 = prop.getProperty("location2");

            industry = prop.getProperty("industry");

            institutes = prop.getProperty("institutes");
            companies = prop.getProperty("companies");
            expectedCompanyFilter = prop.getProperty("expectedCompanyFilter");
            role = prop.getProperty("role");
            departmentSearch = prop.getProperty("departmentSearch");
            companySearch= prop.getProperty("companySearch");
            designationSearch = prop.getProperty("designationSearch");

            expectedDepartmentFilter  = prop.getProperty("expectedDepartmentFilter");
            expectedDesignationFilter = prop.getProperty("expectedDesignationFilter");
            departments = prop.getProperty("departments");

            infoCardList = prop.getProperty("infoCardList");
            companyHomePageTitle = prop.getProperty("companyHomePageTitle");

            noticePeriodList = prop.getProperty("noticePeriodList");

            expWidgetList = prop.getProperty("expWidgetList");
            expWidgetTitle = prop.getProperty("expWidgetTitle");

            expectedCourseTitleWidget = prop.getProperty("expectedCourseTitleWidget");
            expectedInstituteWidgetTitle = prop.getProperty("expectedInstituteWidgetTitle");

            expectedDepartmentWidgetTitle = prop.getProperty("expectedDepartmentWidgetTitle");
            expectedExperienceWidgetTitle = prop.getProperty("expectedExperienceWidgetTitle");
            expectedDesignationWidgetTitle = prop.getProperty("expectedDesignationWidgetTitle");
            expectedExperienceWidgetTitle = prop.getProperty("expectedExperienceWidgetTitle");
            expectedCompanyWidgetTitle = prop.getProperty("expectedCompanyWidgetTitle");

            tppExperienceMinYear = prop.getProperty("tppExperienceMinYear");
            tppExperienceMaxYear = prop.getProperty("tppExperienceMaxYear");

            tppAbsoluteMinCTC = prop.getProperty("tppAbsoluteMinCTC");
            tppAbsoluteMaxCTC = prop.getProperty("tppAbsoluteMaxCTC");

            tppPercentileMin = prop.getProperty("tppPercentileMin");
            tppPercentileMax = prop.getProperty("tppPercentileMax");

            expectedLocationWidgetTitle = prop.getProperty("expectedLocationWidgetTitle");
            skillsList = prop.getProperty("skillsList");

            locationViewDetailsURL = prop.getProperty("locationViewDetailsURL");
            companyViewDetailsURL = prop.getProperty("companyViewDetailsURL");
            designationViewDetailsURL = prop.getProperty("designationViewDetailsURL");
            skillViewDetailsURL = prop.getProperty("skillViewDetailsURL");
            experienceViewDetailsURL = prop.getProperty("experienceViewDetailsURL");
            talentMatrixViewDetailsURL = prop.getProperty("talentMatrixViewDetailsURL");
            departmentViewDetailsURL = prop.getProperty("departmentViewDetailsURL");
            industryViewDetailsURL = prop.getProperty("industryViewDetailsURL");
            courseViewDetailsURL = prop.getProperty("courseViewDetailsURL");
            instituteViewDetailsURL = prop.getProperty("instituteViewDetailsURL");

            expectedDepartmentName = prop.getProperty("expectedDepartmentName");
            environment = prop.getProperty("TestorLive");

            expectedTalentMatrix = prop.getProperty("expectedTalentMatrix");
            expectedSkill = prop.getProperty("expectedSkill");
            expectedCourse = prop.getProperty("expectedCourse");
            expContent = prop.getProperty("expContent");

            expectedLocationPageURL = prop.getProperty("locationPageURL");
            expectedCompanyPageURL = prop.getProperty("companyPageURL");
            expectedDesignationPageURL = prop.getProperty("designationPageURL");
            expectedIndustryPageURL = prop.getProperty("industryPageURL");
            expectedInstitutePageURL = prop.getProperty("institutePageURL");

            expectedDemandColumnTitle = prop.getProperty("expectedDemandColumnTitle");
            expectedSupplyColumnTitle = prop.getProperty("expectedSupplyColumnTitle");
            expectedMedianCTCColumnTitle = prop.getProperty("expectedMedianCTCColumnTitle");

            searchedInstitute = prop.getProperty("searchedInstitute");
            expectedDemand = prop.getProperty("expectedDemandColumn");
            expectedSupplyLocation = prop.getProperty("expectedSupplyColumnDataLocation");
            expectedSupplyCompany = prop.getProperty("expectedSupplyColumnDataCompany");
            expectedSupplyDesignation = prop.getProperty("expectedSupplyColumnDataDesignation");
            expectedSupplyIndustry = prop.getProperty("expectedSupplyColumnDataIndustry");
            expectedSupplyInstitute = prop.getProperty("expectedSupplyColumnDataInstitute");

            expectedSearchedLocation = prop.getProperty("expectedSearchLocation");
            expectedSearchCompany = prop.getProperty("expectedSearchCompany");
            expectedSearchDesignation = prop.getProperty("expectedSearchDesignation");
            expectedSearchIndustry = prop.getProperty("expectedSearchIndustry");
            expectedSearchInstitute = prop.getProperty("expectedSearchInstitute");

            locationInput = prop.getProperty("locationInput");
            companyInput = prop.getProperty("companyInput");
            designationInput = prop.getProperty("designationInput");
            industryInput = prop.getProperty("industryInput");
            instituteInput = prop.getProperty("instituteInput");

            demandLocationURI = prop.getProperty("demandLocationPath");
            demandCompanyURI = prop.getProperty("demandCompanyPath");
            demandDesignationURI = prop.getProperty("demandDesignationPath");
            demandIndustryURI = prop.getProperty("demandIndustryPath");
            demandInstituteURI = prop.getProperty("demandInstitutePath");

            supplyLocationURI = prop.getProperty("supplyLocationPath");
            supplyCompanyURI = prop.getProperty("supplyCompanyPath");
            supplyDesignationURI = prop.getProperty("supplyDesignationPath");
            supplyIndustryURI = prop.getProperty("supplyIndustryPath");
            supplyInstituteURI = prop.getProperty("supplyInstitutePath");

            locationKey = prop.getProperty("locationKey");
            companyKey = prop.getProperty("companyKey");
            designationKey = prop.getProperty("designationKey");
            industryKey = prop.getProperty("industryKey");
            instituteKey = prop.getProperty("instituteKey");

            demandKey = prop.getProperty("demandKey");
            supplyKey = prop.getProperty("supplyKey");

            expectedSupplyTooltipContent = prop.getProperty("expectedSupplyTooltipContent");
            expectedDemandTooltipContent = prop.getProperty("expectedDemandTooltipContent");
            expectedDemandTooltipContent2 = prop.getProperty("expectedDemandTooltipContent2");
            tppAbsoluteMaxCTC2 = prop.getProperty("tppAbsoluteMaxCTC2");
            locations2 = prop.getProperty("locations2");

            expectedSearch1 = prop.getProperty("expectedSearch1");
            expectedSearch2 = prop.getProperty("expectedSearch2");
            expectedSearch3 = prop.getProperty("expectedSearch3");
            expectedSearch4 = prop.getProperty("expectedSearch4");
            expectedSearch5 = prop.getProperty("expectedSearch5");
            expectedSearch6 = prop.getProperty("expectedSearch6");
            expectedSearch7 = prop.getProperty("expectedSearch7");
            expectedSearch8 = prop.getProperty("expectedSearch8");

            expectedSkill7 = prop.getProperty("expectedSkill7");
            expectedSkill8 = prop.getProperty("expectedSkill8");

            locations3 = prop.getProperty("locations3");
            companies2 = prop.getProperty("companies2");
            designations = prop.getProperty("designations");
            designations2 = prop.getProperty("designations2");
            industry2 = prop.getProperty("industry2");
            institutes2 = prop.getProperty("institutes2");
        }
        catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(ITestResult result) throws Exception {


        login.logout();
        playwrightFactory.getPage().close();
        playwrightFactory.getBrowser().close();




    }

    @Xray (test= "NITM-49765")
    @Test (description = "Talent Pulse --> Talent View Default view Option Test")
    public void Testsuite_TalentPulse_001TalentViewTest(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            String actualTalentViewPopUpSubTitle = tpp.getTalentViewPopUpSubTitle();
            String actualTalentViewPopUpBooleanOption = tpp.getTalentViewPopUpBooleanOption();
            String actualTalentViewPopUpClearAll = tpp.getTalentViewPopUpClearAll();
            String actualTalentViewButtonOption1 = tpp.getTalentViewButtonOption1();
            String actualTalentViewButtonOption2 = tpp.getTalentViewButtonOption2();
            String actualTalentViewButtonPopUpSubmitButton = tpp.getTalentViewButtonPopUpSubmitButton();

            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");
            Assert.assertEquals(actualTalentViewPopUpSubTitle, expectedTalentViewPopUpSubTitle, "Talent View Button PopUp Subtitle doesn't match");
            Assert.assertEquals(actualTalentViewPopUpBooleanOption, expectedTalentViewPopUpBooleanOption, "Talent View Button PopUp Boolean Option not match");
            Assert.assertEquals(actualTalentViewPopUpClearAll, expectedTalentViewPopUpClearAll, "Talent View Button PopUp Clear All button doesn't found");
            Assert.assertEquals(actualTalentViewButtonOption1, expectedTalentViewButtonOption1, "Talent View Button PopUp Option 1 doesn't found");
            Assert.assertEquals(actualTalentViewButtonOption2, expectedTalentViewButtonOption2, "Talent View Button PopUp Option 2 doesn't found");
            Assert.assertEquals(actualTalentViewButtonPopUpSubmitButton, expectedTalentViewButtonPopUpSubmitButton, "Talent View Button PopUp Submit button not found");
//String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
//Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }
    @Xray(test= "NITM-49766")
    @Test(description = "It will test all the options are in the default state or not in the Talent View Pop Up window")
    public void Testsuite_TalentPulse_002TalentViewDefaultButtonTest(){
        try{
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");
            boolean booleanDefaultButtonCheck = tpp.talentViewBooleanCheckOff();
            Assert.assertTrue(booleanDefaultButtonCheck, "Boolean Button is not in the default state");
            boolean defaultMandatoryCheck2 = tpp.talentViewDefaultMandatoryCheck2();
            Assert.assertTrue(defaultMandatoryCheck2, "Default Check button is not checked");
            boolean defaultSubmitButton = tpp.talentViewSubmitButtonDisable();
            Assert.assertTrue(defaultSubmitButton, "Submit Option is showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49767")
    @Test(description = "Here It will add the Skills and check if they are visible or not")
    public void Testsuite_TalentPulse_003TalentViewAddSkills(){
        try{
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);

            boolean isVisibleSkillName1 = tpp.isVisibleSkillPopUp(tpSkill1);
            Assert.assertTrue(isVisibleSkillName1, "Skill 1 name not visible");
            boolean isVisibleSkillName2 = tpp.isVisibleSkillPopUp(tpSkill2);
            Assert.assertTrue(isVisibleSkillName2, "Skill 2 name not visible");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-49768")
    @Test (description = "It will check clear All button")
    public void Testsuite_TalentPulse_004TalentViewClearAllButton(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnClearAll();
            boolean checkSkill1Available = tpp.isVisibleSkillPopUp(tpSkill1);
            boolean checkSkill2Available = tpp.isVisibleSkillPopUp(tpSkill2);
            Assert.assertFalse(checkSkill1Available, "Skill 1 is visible");
            Assert.assertFalse(checkSkill2Available, "Skill 2 is visible");
        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }


    }

    @Xray(test= "NITM-49769")
    @Test (description = "Now testing with boolean button on")
    public void Testsuite_TalentPulse_005TalentViewBooleanOn(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnBooleanButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();
//                if(NetworkListener.payloadList.get() != null){
//                    ubaEventWriter.writeUbaEvents("UBA\\TalentPulse.xls", NetworkListener.getEventData(), tpp.getCurrentFunctionName());
//            }

                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            boolean isKeySkillMandatoryOff = tpp.isKeySkillsMandataryVisible();
            Assert.assertTrue(isKeySkillMandatoryOff, "KeySkills Mandatory button is clickable");
            boolean checkSubmitButton = tpp.talentViewSubmitButtonDisable();
            Assert.assertTrue(checkSubmitButton, "Submit button is showing");
        }
        catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49770")
    @Test (description = "It will check if boolean operators are visible or not")
    public void Testsuite_TalentPulse_006TalentViewCheckBooleanOperators(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            //This function type python in the search bar, now all the boolean options will appear
            tpp.checkBooleanBeforeState();


            boolean checkBooleanOptionsSearchAND = tpp.checkBooleanOperators(booleanAND);
            boolean checkBooleanOptionsSearchOR = tpp.checkBooleanOperators(booleanOR);
            boolean checkBooleanOptionsSearchStartBracket = tpp.checkBooleanOperators(booleanBracketStart);
            boolean checkBooleanOptionsSearchEndBracket = tpp.checkBooleanOperators(booleanBracketEnd);
            boolean checkBooleanTitleCheck = tpp.checkBooleanSearchOptionTitle();

            Assert.assertTrue(checkBooleanTitleCheck, "Search title doesn't match");

            Assert.assertTrue(checkBooleanOptionsSearchAND, "AND not visible");
            Assert.assertTrue(checkBooleanOptionsSearchOR, "OR not visible");
            Assert.assertTrue(checkBooleanOptionsSearchStartBracket, "Bracket Start not visible");
            Assert.assertTrue(checkBooleanOptionsSearchEndBracket, "Bracket End not visible");
        }

        catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-49771")
    @Test (description = "It will check after writing various skills OR option visible or not after turing on Boolean button")
    public void Testsuite_TalentPulse_007TalentViewBooleanOptionsCheckingInSearchBar(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            boolean isORVisibleInSearchBar = tpp.checkBooleanOptionAvailble(booleanOR);
            Assert.assertTrue(isORVisibleInSearchBar, "Or Option is not visible");
            boolean submitButtonCheck = tpp.isSubmitButtonVisible();
            Assert.assertTrue(submitButtonCheck, "Submit is disabled");
        }
        catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-49772")
    @Test(description = "It will write a skill that doesn't exist and check if it is showing error")
    public void Testsuite_TalentPulse_008TalentViewNotFoundSkill(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            boolean result = tpp.checkNotFoundButton(tpSkill2Wrong);
            Assert.assertTrue(result, "SKill found but it shouldn't be found");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49773")
    @Test(description = "It will check AND Operators btw two skills")
    public void Testsuite_TalentPulse_009TalentViewAddANDBooleanInSearch(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnBooleanOperators(booleanAND);
            tpp.talentViewWriteSkills(tpSkill2);
            boolean checkBooleanShowing = tpp.checkBooleanOperatorInSearch(booleanAND);
            boolean checkSkill1 = tpp.isVisibleSkillPopUp(tpSkill1);
            boolean checkSkill2 = tpp.isVisibleSkillPopUp(tpSkill2);
            Assert.assertTrue(checkBooleanShowing, "Boolean Operator not visible");
            Assert.assertTrue(checkSkill2, "Skill 2 not visible");
            Assert.assertTrue(checkSkill1, "Skill 1 not visible");
            boolean submitButton = tpp.isSubmitButtonVisible();
            Assert.assertTrue(submitButton, "Submit button not showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-49774")
    @Test(description = "It will check OR Operators btw two skills")
    public void Testsuite_TalentPulse_010TalentViewAddORBooleanInSearch(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnBooleanOperators(booleanOR);
            tpp.talentViewWriteSkills(tpSkill2);
            boolean checkBooleanShowing = tpp.checkBooleanOperatorInSearch(booleanOR);
            boolean checkSkill1 = tpp.isVisibleSkillPopUp(tpSkill1);
            boolean checkSkill2 = tpp.isVisibleSkillPopUp(tpSkill2);
            Assert.assertTrue(checkBooleanShowing, "Boolean Operator not visible");
            Assert.assertTrue(checkSkill2, "Skill 2 not visible");
            Assert.assertTrue(checkSkill1, "Skill 1 not visible");
            boolean submitButton = tpp.isSubmitButtonVisible();
            Assert.assertTrue(submitButton, "Submit button not showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }
    @Xray(test= "NITM-49775")
    @Test(description = "It will check NOT Operators btw two skills")
    public void Testsuite_TalentPulse_011TalentViewAddNOTBooleanInSearch(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnBooleanOperators(booleanNOT);
            tpp.talentViewWriteSkills(tpSkill2);
            boolean checkBooleanShowing = tpp.checkBooleanOperatorInSearch(booleanNOT);
            boolean checkSkill1 = tpp.isVisibleSkillPopUp(tpSkill1);
            boolean checkSkill2 = tpp.isVisibleSkillPopUp(tpSkill2);
            Assert.assertTrue(checkBooleanShowing, "Boolean Operator not visible");
            Assert.assertTrue(checkSkill2, "Skill 2 not visible");
            Assert.assertTrue(checkSkill1, "Skill 1 not visible");
            boolean submitButton = tpp.isSubmitButtonVisible();
            Assert.assertTrue(submitButton, "Submit button not showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-49776")
    @Test(description = "It will checked all the field like entire resume check and mandatory keySkills buttons")
    public void Testsuite_TalentPulse_012TalentViewAddSkillsWithALLChecks()  {
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);

            boolean isVisibleSkillName1 = tpp.isVisibleSkillPopUp(tpSkill1);
            Assert.assertTrue(isVisibleSkillName1, "Skill 1 name not visible");
            boolean isVisibleSkillName2 = tpp.isVisibleSkillPopUp(tpSkill2);
            Assert.assertTrue(isVisibleSkillName2, "Skill 2 name not visible");

            boolean result = tpp.entireResumeCheckedVerify();
            Assert.assertTrue(result, "Entire Resume is not checked");
            boolean submitButton = tpp.isSubmitButtonVisible();
            Assert.assertTrue(submitButton, "Submit button not showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-49777")
    @Test(description = "It will checked all the field like entire resume check and mandatory keySkills buttons and will not input any skills")
    public void Testsuite_TalentPulse_013TalentViewAllChecksButNoSKills(){
        try
        {
            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");

            boolean result = tpp.entireResumeCheckedVerify();
            Assert.assertTrue(result, "Entire Resume is not checked");
            boolean submitButton = tpp.talentViewSubmitButtonDisable();
            Assert.assertTrue(submitButton, "Submit button is showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-49778")
    @Test(description = "It will check skills are visible or not in the Talent View Home Page")
    public void Testsuite_TalentPulse_014TalentViewHomePageTest(){
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);


            network.setPage(page);
            network.startUBARecorder();


            tpp.clickOnSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }



            boolean res = tpp.verifyKeySkillsInHomePage(skillsList);
            Assert.assertTrue(res, "Skills doesn't match");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49780")
    @Test(description = "It will check HomePage title of Talent View")
    public void Testsuite_TalentPulse_015TalentViewHomePageTitleCheck(){
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            System.out.println(tpp.getCurrentTestCaseName());
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-49781")
    @Test(description = "It will check Filters of HomePage of Talent View")
    public void Testsuite_TalentPulse_016TalentViewFilterCheck(){
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualLocationFilter = tpp.talentViewHomePageFilterCheck(expectedLocationFilter);
            String actualIndustryFilter = tpp.talentViewHomePageFilterCheck(expectedIndustryFilter);
            String actualCTCFilter = tpp.talentViewHomePageFilterCheck(expectedCTCFilter);
            String actualInstituteFilter = tpp.talentViewHomePageFilterCheck(expectedInstituteFilter);
            String actualExperienceFilter = tpp.talentViewHomePageFilterCheck(expectedExperienceFilter);
            String actualMoreFilter = tpp.checkMoreFilterButton();

            Assert.assertEquals(actualLocationFilter, expectedLocation, "Location Filter is not showing");
            Assert.assertEquals(actualCTCFilter, expectedCTC, "CTC Filter is not showing");
            Assert.assertEquals(actualIndustryFilter, expectedIndustry, "Industry Filter is not showing");
            Assert.assertEquals(actualInstituteFilter, expectedInstitute, "Institute Filter is not showing");
            Assert.assertEquals(actualExperienceFilter, expectedExperience, "Experience Filter is not showing");
            Assert.assertEquals(actualMoreFilter, expectedMoreFilter, "More Filter is not showing");
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }

    @Xray(test= "NITM-19507")
    @Test(description = "It will check Location Filter of Talent View")
    public void Testsuite_TalentPulse_17TalentViewLocationFilterCheck(){
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);
            generic.waitForLoadstate(page);

            tpp.clickOnFilter(expectedLocationFilter);
            Assert.assertTrue(tpp.checkNullInTheListOfDropdown(tpp.dropdownList), "Dropdown List contains null values");
            network.setPage(page);
            network.startUBARecorder();

            tpp.searchLocation(locations);

            tpp.clickOnFilterSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();
//                if(NetworkListener.payloadList.get() != null){
//                    ubaEventWriter.writeUbaEvents("UBA\\TalentPulse.xls", NetworkListener.getEventData(), tpp.getCurrentFunctionName());
//                }

                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            boolean res = tpp.checkLocationFilter(locations);
            generic.waitForLoadstate(page);
            Assert.assertTrue(res, "Location doesn't match");
            List<List<String>> listOfLocationHome = tpp.getListOfLocation();
            generic.waitForLoadstate(page);

            List<List<String>> listOfLocationSubSection = tpp.getListOfSubSectionInfo("Location");
            boolean res1 = tpp.checkListEqual(listOfLocationHome, listOfLocationSubSection);
            Assert.assertTrue(res1);
        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }



    }


    @Xray(test= "NITM-49788")
    @Test(description = "It will check Institute Filter of Talent View")
    public void Testsuite_TalentPulse_018TalentViewInstituteFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnFilter(expectedInstituteFilter);
            Assert.assertTrue(tpp.checkNullInTheListOfDropdown(tpp.dropdownList), "Dropdown List contains null values");

            tpp.searchForInstitutes(institutes);
            tpp.clickOnFilterSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();
//                if(payloadList.get() != null){
//                    ubaEventWriter.writeUbaEvents("UBA\\TalentPulse.xls", NetworkListener.getEventData(), tpp.getCurrentFunctionName());
//                }

              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            boolean res1 = tpp.checkInstituteFilter(institutes);
            Assert.assertTrue(res1, "Institute does not match doesn't match");

            List<String> homePageInstituteName = tpp.getListOfInstituteHomePage();
            List<List<String>> subSectionInstituteName = tpp.getListOfSubSectionInfo(expectedInstitute);

            boolean res2 = tpp.compareInstituteLists(homePageInstituteName, subSectionInstituteName);
            Assert.assertTrue(res2,"SubSection List and HomePage Institute list are not equal");



        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-19510")
    @Test(description = "It will check Absolute CTC Filter of Talent View")
    public void Testsuite_TalentPulse_019TalentViewAbsoluteCTCFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            tpp.clickOnFilter(expectedCTCFilter);

            network.setPage(page);
            network.startUBARecorder();

            tpp.searchOnAbsoluteCTCFilter(tppAbsoluteMinCTC,tppAbsoluteMaxCTC);

            tpp.clickOnRangeSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();
//                if(payloadList.get() != null){
//                    ubaEventWriter.writeUbaEvents("UBA\\TalentPulse.xls", NetworkListener.getEventData(), tpp.getCurrentFunctionName());
//                }

              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            boolean res = tpp.checkNormalFlowOfPage();
            Assert.assertTrue(res, "No issue in the homepage");


            boolean result = tpp.checkInfoCardLength();
            Assert.assertTrue(result, "InfoCard is not available");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-20663")
    @Test(description = "It will check Percentile CTC Filter of Talent View")
    public void Testsuite_TalentPulse_020TalentViewPercentileCTCFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnFilter(expectedCTCFilter);
            tpp.clickOnPercentileCTCButton();

            tpp.searchOnPercentileCTCFilter(tppPercentileMin, tppPercentileMax);


            tpp.clickOnRangeSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();
//                if(payloadList.get() != null){
//                    ubaEventWriter.writeUbaEvents("UBA\\TalentPulse.xls", NetworkListener.getEventData(), tpp.getCurrentFunctionName());
//                }

              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            boolean res = tpp.checkNormalFlowOfPage();
            Assert.assertTrue(res, "No issue in the homepage");


            boolean result = tpp.checkInfoCardLength();
            Assert.assertTrue(result, "InfoCard is not available");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-19509")
    @Test(description = "It will check Experience Filter of Talent View")
    public void Testsuite_TalentPulse_021TalentViewExperienceFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnFilter(expectedExperienceFilter);


            tpp.searchOnExperienceFilter(tppExperienceMinYear,tppExperienceMaxYear);

            tpp.clickOnRangeSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            boolean res = tpp.checkNormalFlowOfPage();
            Assert.assertTrue(res, "No issue in the homepage");


            boolean result = tpp.checkInfoCardLength();
            Assert.assertTrue(result, "InfoCard is not available");

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }



    @Xray(test= "NITM-19512")
    @Test(description = "It will check Company Filter of Talent View")
    public void Testsuite_TalentPulse_022TalentViewCompanyFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();


            tpp.clickOnMoreFilterButton();

            Assert.assertTrue(tpp.checkNullInTheListOfDropdown(tpp.getDropdownXpath(1)), "Dropdown List contains null values");

            tpp.searchInTheListMoreFilter(companies, companySearch);
            tpp.clickOnMoreFilterSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            boolean result = tpp.checkCompanyFilter(companies);
            Assert.assertTrue(result, "Applied Company are not showing in the home Page");

            List<List<String>> homePageList = tpp.getCompaniesInfoHomePage();
            List<List<String>> SubSectionList = tpp.getListOfSubSectionInfo(expectedCompanyFilter);
            boolean res = tpp.checkListEqual(homePageList, SubSectionList);
            Assert.assertTrue(res, "Value doesn't match");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-19511")
    @Test(description = "It will check Designation Filter of Talent View")
    public void Testsuite_TalentPulse_023TalentViewDesignationFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);



            network.setPage(page);
            network.startUBARecorder();


            tpp.clickOnMoreFilterButton();
            Assert.assertTrue(tpp.checkNullInTheListOfDropdown(tpp.getDropdownXpath(2)), "Dropdown List contains null values");

            tpp.searchInTheListMoreFilter(role, designationSearch);

            tpp.clickOnMoreFilterSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            //checkDesignationFilter
            boolean result = tpp.checkDesignationFilter(role);
            Assert.assertTrue(result, "Applied Roles are not showing in the home Page");

            List<List<String>> homePageList = tpp.getDesignationInfoHomePage();
            List<List<String>> SubSectionList = tpp.getListOfSubSectionInfo(expectedDesignationFilter);
            boolean res = tpp.checkListEqual(homePageList, SubSectionList);
            Assert.assertTrue(res, "Value doesn't match");




        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49789")
    @Test(description = "It will check Department Filter of Talent View")
    public void Testsuite_TalentPulse_024TalentViewDepartmentFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();


            tpp.clickOnMoreFilterButton();
            Assert.assertTrue(tpp.checkNullInTheListOfDropdown(tpp.getDropdownXpath(3)), "Dropdown List contains null values");

            tpp.searchInTheListMoreFilter(departments, departmentSearch);
            tpp.clickOnMoreFilterSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }


            boolean result = tpp.checkDepartmentFilter(departments);
            Assert.assertTrue(result, "Applied Department are not showing in the home Page");



            List<List<String>> homePageList = tpp.getDepartmentInfoHomePage();
            List<List<String>> SubSectionList = tpp.getListOfSubSectionInfo(expectedDepartmentFilter);
            boolean res = tpp.checkListEqual(homePageList, SubSectionList);
            Assert.assertTrue(res, "Value doesn't match");

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }


    @Xray(test= "NITM-49790")
    @Test(description = "It will check InfoCard Section of Talent View")
    public void Testsuite_TalentPulse_025TalentViewInfoCardCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);



            boolean checkInfoCardLength = tpp.checkInfoCardLength();
            Assert.assertTrue(checkInfoCardLength, "Info Card Length doesn't match");

            boolean checkInfoCardContent = tpp.checkInfoCardContent(infoCardList);
            Assert.assertTrue(checkInfoCardContent, "InfoCard Content/Titles doesn't content match");



        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49791")
    @Test(description = "It will check Location Widget Section of Talent View")
    public void Testsuite_TalentPulse_026TalentViewLocationWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);
            //checkLengthOfDesignationWidget

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualTitle = tpp.widgetTitleCheck("Location");
            Assert.assertEquals(actualTitle,expectedLocationWidgetTitle, "Title doesn't match");


            boolean res = tpp.checkCompanyLength();
            Assert.assertTrue(res, "Length doesn't match");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }



    @Xray(test= "NITM-49792")
    @Test(description = "It will check Company Widget Section of Talent View")
    public void Testsuite_TalentPulse_027TalentViewCompanyWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualTitle = tpp.widgetTitleCheck("Company");
            Assert.assertEquals(actualTitle,expectedCompanyWidgetTitle, "Title doesn't match");

            boolean res = tpp.checkLengthOfCompanyWidget();
            Assert.assertTrue(res, "Length doesn't match");

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49793")
    @Test(description = "It will check Designation Widget Section of Talent View")
    public void Testsuite_TalentPulse_028TalentViewDesignationWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);
            //checkLengthOfDesignationWidget

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualTitle = tpp.widgetTitleCheck("Designation");
            Assert.assertEquals(actualTitle,expectedDesignationWidgetTitle, "Title doesn't match");


            boolean res = tpp.checkLengthOfDesignationWidget();
            Assert.assertTrue(res, "Length doesn't match");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }


    @Xray(test= "NITM-49794")
    @Test(description = "It will check Notice Period Widget Section of Talent View")
    public void Testsuite_TalentPulse_029TalentViewNoticePeriodWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);
            //checkLengthOfDesignationWidget

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);



            boolean res = tpp.noticePeriodContentCheck(noticePeriodList);
            Assert.assertTrue(res, "Content doesn't match");

            boolean res2 = tpp.noticePeriodLengthCheck();
            Assert.assertTrue(res2, "Length doesn't match");

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49795")
    @Test(description = "It will check Experience Widget Section of Talent View")
    public void Testsuite_TalentPulse_030TalentViewExperienceWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);
            //checkLengthOfDesignationWidget

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualTitle = tpp.widgetTitleCheck("Experience");
            Assert.assertEquals(actualTitle,expectedExperienceWidgetTitle, "Title doesn't match");


            boolean res = tpp.widgetContentCheck(expWidgetList);
            Assert.assertTrue(res, "Content doesn't match");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }



    @Xray(test= "NITM-49796")
    @Test(description = "It will check Department Widget Section of Talent View")
    public void Testsuite_TalentPulse_031TalentViewDepartmentWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualTitle = tpp.widgetTitleCheck("Department");
            Assert.assertEquals(actualTitle,expectedDepartmentWidgetTitle, "Title doesn't match");

            boolean res = tpp.departmentWidgetLengthCheck();
            Assert.assertTrue(res, "Length doesn't match");



        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49797")
    @Test(description = "It will check Industry Widget Section of Talent View")
    public void Testsuite_TalentPulse_032TalentViewIndustryWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            String actualTitle = tpp.widgetTitleCheck("Industry");
            String expectedTitle = expWidgetTitle;
            Assert.assertEquals(actualTitle,expectedTitle, "Title doesn't match");
            boolean res = tpp.industryWidgetLengthCheck();
            Assert.assertTrue(res, "Length doesn't match");
            //Arrays.asList(generic.locateByXpath(page, "//h2[text()='Industry Distribution']").innerText().split("\n")).get(0)



        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49798")
    @Test(description = "It will check Course Widget Section of Talent View")
    public void Testsuite_TalentPulse_033TalentViewCourseWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            String actualTitle = tpp.widgetTitleCheck("Course");
            Assert.assertEquals(actualTitle,expectedCourseTitleWidget, "Title doesn't match");
            generic.waitForLoadstate(page);
            //crosscheck with sumant
            boolean subtitleCheck = tpp.checkCourseSubtitleWidget(expWidgetList);
            Assert.assertTrue(subtitleCheck, "SubTitle doesn't match");

            boolean res = tpp.courseLengthCheck();
            Assert.assertTrue(res, "Length doesn't match");



        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49799")
    @Test(description = "It will check Institute Widget Section of Talent View")
    public void Testsuite_TalentPulse_034TalentViewInstituteWidgetCheck(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            String actualTitle = tpp.widgetTitleCheck("Institute");
            Assert.assertEquals(actualTitle,expectedInstituteWidgetTitle, "Title doesn't match");

            boolean res = tpp.instituteLengthCheck();
            Assert.assertTrue(res, "Length doesn't match");




        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-49800")
    @Test(description = "It will check Home Section of Talent View after applying multiple filter i.e industry and location filter")
    public void Testsuite_TalentPulse_035TalentViewMultipleFilterCheck1(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            tpp.clickOnFilter(expectedLocationFilter);
            tpp.searchLocation(locations);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedIndustryFilter);
            tpp.searchIndustry(industry);
            tpp.clickOnFilterSubmitButton();

            boolean res1 = tpp.checkIndustryFilter(industry);
            Assert.assertTrue(res1, "Industry doesn't match in the homePage");


            boolean res2 = tpp.checkLocationFilter(locations);
            generic.waitForLoadstate(page);
            Assert.assertTrue(res2, "Location doesn't match in the homePage");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-20379")
    @Test(description = "It will check view details button of location widget")
    public void Testsuite_TalentPulse_036TalentViewLocationViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButton(expectedLocation);

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, locationViewDetailsURL);

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-19484")
    @Test(description = "It will check view details button of Company widget")
    public void Testsuite_TalentPulse_037TalentViewCompanyViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButtonNormal(expectedCompanyFilter);

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, companyViewDetailsURL);

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-19469")
    @Test(description = "It will check view details button of Designation widget")
    public void Testsuite_TalentPulse_038TalentViewDesignationViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButtonNormal(expectedDesignationFilter);

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, designationViewDetailsURL);

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-19658")
    @Test(description = "It will check view details button of Experience widget")
    public void Testsuite_TalentPulse_039TalentViewExperienceViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButtonNormal(expectedExperience);

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, experienceViewDetailsURL);

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-19477")
    @Test(description = "It will check view details button of Department widget")
    public void Testsuite_TalentPulse_040TalentViewDepartmentViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButtonNormal(expectedDepartmentName);
            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, departmentViewDetailsURL);

        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test= "NITM-19461")
    @Test(description = "It will check view details button of Industry widget")
    public void Testsuite_TalentPulse_041TalentViewIndustryViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButtonNormal(expectedIndustry);

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, industryViewDetailsURL);

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test= "NITM-20058")
    @Test(description = "It will check view details button of Institute widget")
    public void Testsuite_TalentPulse_042TalentViewInstituteViewDetailsButton(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailsButtonNormal(expectedInstitute);

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, instituteViewDetailsURL);

        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }



    @Xray(test= "NITM-49801")
    @Test(description = "It will check Home Section of Talent View after applying multiple filter i.e location, industry and company filter")
    public void Testsuite_TalentPulse_043TalentViewMultipleFilterCheck2(){
        try{

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            tpp.clickOnFilter(expectedLocationFilter);
            tpp.searchLocation(locations);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedIndustryFilter);
            tpp.searchIndustry(industry);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnMoreFilterButton();
            tpp.searchInTheListMoreFilter(companies, companySearch);
            tpp.clickOnMoreFilterSubmitButton();

            boolean result = tpp.checkCompanyFilter(companies);
            Assert.assertTrue(result, "Applied Company are not showing in the home Page");

            boolean res1 = tpp.checkIndustryFilter(industry);
            Assert.assertTrue(res1, "Industry doesn't match in the homePage");

            boolean res2 = tpp.checkLocationFilter(locations);
            generic.waitForLoadstate(page);
            Assert.assertTrue(res2, "Location doesn't match in the homePage");


        }catch (Exception e)
        {
Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }





    @Xray(test= "NITM-19508")
    @Test(description = "It will check Industry Filter of Talent View")
    public void Testsuite_TalentPulse_44TalentViewIndustryFilterCheck() {
        try
        {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();
            generic.waitForLoadstate(page);

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            tpp.clickOnFilter(expectedIndustryFilter);
            Assert.assertTrue(tpp.checkNullInTheListOfDropdown(tpp.dropdownList), "Dropdown List contains null values");


            network.setPage(page);
            network.startUBARecorder();

            tpp.searchIndustry(industry);
            tpp.clickOnFilterSubmitButton();

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            //It will check if the given filters are present or not.
            boolean res = tpp.checkIndustryFilter(industry);

            Assert.assertTrue(res, "Industry doesn't match");

            List<List<String>> listOfIndustries = tpp.getIndustriesInfoHomePage();
            List<List<String>> listFfIndustriesSubSection = tpp.getListOfSubSectionInfo("Industry");
            boolean areTheyEqual = tpp.checkListEqual(listOfIndustries,listFfIndustriesSubSection);
            Assert.assertTrue(areTheyEqual, "SubSection List and HomePage Industry list are not equal");


//            List<List<String>> listOfIndustries = tpp.getIndustriesInfoHomePage();
//            List<List<String>> listFfIndustriesSubSection = tpp.getListOfIndustrySubSectionInfo("Industry");
//            boolean areTheyEqual = tpp.checkListEqualOfIndustry(listOfIndustries,listFfIndustriesSubSection);
//            Assert.assertTrue(areTheyEqual, "SubSection List and HomePage Industry list are not equal");


        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50657")
    @Test(description = "It will check sorting of location detailed page")
    public void TP_UP_045_LocationFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButton(expectedLocation);

            generic.assertHasURL(page, locationViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50658")
    @Test(description = "It will check sorting of Company detailed page")
    public void TP_UP_046_CompanyFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButtonNormal(expectedCompanyFilter);

            generic.assertHasURL(page, companyViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50659")
    @Test(description = "It will check sorting of Designation detailed page")
    public void TP_UP_047_DesignationFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButtonNormal(expectedDesignationFilter);

            generic.assertHasURL(page, designationViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50660")
    @Test(description = "It will check sorting of Department detailed page")
    public void TP_UP_048_DepartmentFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButtonNormal(expectedDepartmentName);

            generic.assertHasURL(page, departmentViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50661")
    @Test(description = "It will check sorting of Industry detailed page")
    public void TP_UP_049_IndustryFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButtonNormal(expectedIndustry);

            generic.assertHasURL(page, industryViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50663")
    @Test(description = "It will check sorting of Institute detailed page")
    public void TP_UP_050_InstituteFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButtonNormal(expectedInstitute);

            generic.assertHasURL(page, instituteViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50662")
    @Test(description = "It will check sorting of Course detailed page")
    public void TP_UP_051_CourseFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnViewDetailsButtonNormal(expectedCourse);

            generic.assertHasURL(page, courseViewDetailsURL);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the location detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50664")
    @Test(description = "It will check sorting of Skills detailed page")
    public void TP_UP_062_SkillsFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnLeftPaneButton(expectedSkill);

            Assert.assertTrue(tpp.checkSortingInDetailedPage(), "Sorting is incorrect in the Skills detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50783")
    @Test(description = "It will check sorting of Experience detailed page")
    public void TP_UP_063_ExperienceFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnLeftPaneButton(expectedExperience);

            Assert.assertTrue(tpp.checkExpSorting(expContent), "Sorting is incorrect in the Skills detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50784")
    @Test(description = "It will check sorting of Talent Matrix detailed page")
    public void TP_UP_064_TalentMatrixFilterSortingCheck(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            tpp.clickOnLeftPaneButton(expectedTalentMatrix);

            Assert.assertTrue(tpp.checkExpSortingRow(expContent), "Sorting is incorrect in the Skills detailed page");


        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    @Xray(test = "NITM-20670")
    @Test(description = "It will check left pane button of location")
    public void TP_UP_052_LocationLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);


            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedLocation);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }


            generic.assertHasURL(page, locationViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20671")
    @Test(description = "It will check left pane button of Company")
    public void TP_UP_053_CompanyLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedCompanyFilter);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, companyViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20672")
    @Test(description = "It will check left pane button of Designation")
    public void TP_UP_054_DesignationLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedDesignationFilter);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, designationViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20674")
    @Test(description = "It will check left pane button of Experience")
    public void TP_UP_055_ExperienceLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedExperience);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, experienceViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20675")
    @Test(description = "It will check left pane button of Department")
    public void TP_UP_056_DepartmentLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedDepartmentFilter);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, departmentViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20676")
    @Test(description = "It will check left pane button of Industry")
    public void TP_UP_057_IndustryLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedIndustry);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, industryViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20677")
    @Test(description = "It will check left pane button of Institute")
    public void TP_UP_058_InstituteLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedInstitute);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, instituteViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }
    @Xray(test = "NITM-20678")
    @Test(description = "It will check left pane button of Course")
    public void TP_UP_059_CourseLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedCourse);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, courseViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-20673")
    @Test(description = "It will check left pane button of Skills")
    public void TP_UP_060_SkillsLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedSkill);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, skillViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray(test = "NITM-50665")
    @Test(description = "It will check left pane button of Talent Matrix")
    public void TP_UP_061_TalentMatrixLeftPaneButton(){
        try{
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentViewHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentViewHomePageTitle, expectedTalentViewHomePageTitle);

            //add UBA here

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneButton(expectedTalentMatrix);


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


              ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, talentMatrixViewDetailsURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    // Demand and Supply Story Test cases

    // verifies location demand api data as well
    @Xray(test = "NITM-53513")
    @Test(description = "It will check if demand column is visible in location details page when total candidates >= 10,000")
    public void TestSuite_TP_TC01_demandColumnVisibilityLocation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedLocation);

            String actualLocationPageUrl = tpp.getPageUrl();
            Assert.assertEquals(actualLocationPageUrl, expectedLocationPageURL, "Location page url doesn't match.");
            System.out.println("--- location page url matched ---");

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(demandLocationURI)){
                        System.out.println("location demand api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                        for (int i = 0; i < primaryData.length(); i++) {
                            JSONObject data = primaryData.getJSONObject(i);
                            if(data.has(locationKey)){
                                if(data.get(locationKey) instanceof String){
                                    String key = data.getString(locationKey);
                                    String value = data.getString(demandKey);
                                    apiDataMap.put(key.toUpperCase().trim(),value);
                                } else{
                                    System.out.println("Warning: The value for key '" + locationKey + "' is not a string. Skipping entry.");
                                }
                            }
                        }

                        if (tpp.verifyChildData(apiDataMap, tpp.getDemandData(),tpp.getSupplyData())){
                            Assert.assertTrue(tpp.checkRemainingParentKeys(apiDataMap,tpp.getDemandData()),"empty data not matched");
                            System.out.println("**** data completely verified ****");
                        } else{
                            Assert.fail("child and parent data doesn't match");
                        }
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean checkTotalCount = tpp.verifyTotalCandidatesCount();
            Assert.assertTrue(checkTotalCount, "total count is less than 10,000.");

            boolean checkDemandHeading = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(checkDemandHeading, "demand column is not visible.");

            String actualDemandColumnTitle = tpp.getDemandColumnHeading();
            Assert.assertEquals(actualDemandColumnTitle, expectedDemandColumnTitle, "Demand column heading is different.");
            System.out.println("--- demand column title matched ---");

            boolean checkDemandColumnDataEmpty = tpp.checkDemandColumnNotEmpty();
            Assert.assertTrue(checkDemandColumnDataEmpty, "demand column is empty");
            System.out.println("--- demand column data valid ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            String actualSupplyColumnTitle = tpp.getSupplyColumnHeading();
            Assert.assertEquals(actualSupplyColumnTitle, expectedSupplyColumnTitle, "Supply column heading is different.");
            System.out.println("--- supply column title matched ---");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies company demand api data as well
    @Xray(test = "NITM-53514")
    @Test(description = "It will check if demand column is visible in company details page when total candidates >= 10,000")
    public void TestSuite_TP_TC02_demandColumnVisibilityCompany(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedCompanyFilter);

            String actualCompanyPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualCompanyPageURL, expectedCompanyPageURL, "Company page url doesn't match.");
            System.out.println("--- company page url matched ---");

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(demandCompanyURI)){
                        System.out.println("company demand api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                        for (int i = 0; i < primaryData.length(); i++) {
                            JSONObject data = primaryData.getJSONObject(i);
                            if(data.has(companyKey)){
                                if(data.get(companyKey) instanceof String){
                                    String key = data.getString(companyKey);
                                    String value = data.getString(demandKey);
                                    apiDataMap.put(key.toUpperCase().trim(),value);
                                } else{
                                    System.out.println("Warning: The value for key '" + companyKey + "' is not a string. Skipping entry.");
                                }
                            }
                        }

                        if (tpp.verifyChildData(apiDataMap, tpp.getDemandData(),tpp.getSupplyData())){
                            Assert.assertTrue(tpp.checkRemainingParentKeys(apiDataMap,tpp.getDemandData()),"empty data not matched");
                            System.out.println("**** data completely verified ****");
                        } else{
                            Assert.fail("child and parent data doesn't match");
                        }
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean checkTotalCount = tpp.verifyTotalCandidatesCount();
            Assert.assertTrue(checkTotalCount, "total count is less than 10,000.");

            boolean checkDemandHeading = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(checkDemandHeading, "demand column is not visible.");

            String actualDemandColumnTitle = tpp.getDemandColumnHeading();
            Assert.assertEquals(actualDemandColumnTitle, expectedDemandColumnTitle, "Demand column heading is different.");
            System.out.println("--- demand column title matched ---");

            boolean checkDemandColumnDataEmpty = tpp.checkDemandColumnNotEmpty();
            Assert.assertTrue(checkDemandColumnDataEmpty, "demand column is empty");
            System.out.println("--- demand column data valid ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            String actualSupplyColumnTitle = tpp.getSupplyColumnHeading();
            Assert.assertEquals(actualSupplyColumnTitle, expectedSupplyColumnTitle, "Supply column heading is different.");
            System.out.println("--- supply column title matched ---");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies designation api data as well
    @Xray(test = "NITM-53515")
    @Test(description = "It will check if demand column is visible in designation details page when total candidates >= 10,000")
    public void TestSuite_TP_TC03_demandColumnVisibilityDesignation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedDesignationFilter);

            String actualDesignationPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualDesignationPageURL, expectedDesignationPageURL, "Designation page url doesn't match.");
            System.out.println("--- designation page url matched ---");

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(demandDesignationURI)){
                        System.out.println("designation demand api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                        for (int i = 0; i < primaryData.length(); i++) {
                            JSONObject data = primaryData.getJSONObject(i);
                            if(data.has(designationKey)){
                                if(data.get(designationKey) instanceof String){
                                    String key = data.getString(designationKey);
                                    String value = data.getString(demandKey);
                                    apiDataMap.put(key.toUpperCase().trim(),value);
                                } else{
                                    System.out.println("Warning: The value for key '" + designationKey + "' is not a string. Skipping entry.");
                                }
                            }
                        }

                        if (tpp.verifyChildData(apiDataMap, tpp.getDemandData(),tpp.getSupplyData())){
                            Assert.assertTrue(tpp.checkRemainingParentKeys(apiDataMap,tpp.getDemandData()),"empty data not matched");
                            System.out.println("**** data completely verified ****");
                        } else{
                            Assert.fail("child and parent data doesn't match");
                        }
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean checkTotalCount = tpp.verifyTotalCandidatesCount();
            Assert.assertTrue(checkTotalCount, "total count is less than 10,000.");

            boolean checkDemandHeading = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(checkDemandHeading, "demand column is not visible.");

            String actualDemandColumnTitle = tpp.getDemandColumnHeading();
            Assert.assertEquals(actualDemandColumnTitle, expectedDemandColumnTitle, "Demand column heading is different.");
            System.out.println("--- demand column title matched ---");

            boolean checkDemandColumnDataEmpty = tpp.checkDemandColumnNotEmpty();
            Assert.assertTrue(checkDemandColumnDataEmpty, "demand column is empty");
            System.out.println("--- demand column data valid ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            String actualSupplyColumnTitle = tpp.getSupplyColumnHeading();
            Assert.assertEquals(actualSupplyColumnTitle, expectedSupplyColumnTitle, "Supply column heading is different.");
            System.out.println("--- supply column title matched ---");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies industry demand api data as well
    @Xray(test = "NITM-53516")
    @Test(description = "It will check if demand column is visible in industry details page when total candidates >= 10,000")
    public void TestSuite_TP_TC04_demandColumnVisibilityIndustry() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedIndustry);

            String actualIndustryPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualIndustryPageURL, expectedIndustryPageURL, "Industry page url doesn't match.");
            System.out.println("--- industry page url matched ---");

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(demandIndustryURI)){
                        System.out.println("industry demand api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                        for (int i = 0; i < primaryData.length(); i++) {
                            JSONObject data = primaryData.getJSONObject(i);
                            if(data.has(industryKey)){
                                if(data.get(industryKey) instanceof String){
                                    String key = data.getString(industryKey);
                                    String value = data.getString(demandKey);
                                    apiDataMap.put(key.toUpperCase().trim(),value);
                                } else{
                                    System.out.println("Warning: The value for key '" + industryKey + "' is not a string. Skipping entry.");
                                }
                            }
                        }

                        if (tpp.verifyChildData(apiDataMap, tpp.getDemandData(),tpp.getSupplyData())){
                            Assert.assertTrue(tpp.checkRemainingParentKeys(apiDataMap,tpp.getDemandData()),"empty data not matched");
                            System.out.println("**** data completely verified ****");
                        } else{
                            Assert.fail("child and parent data doesn't match");
                        }
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean checkTotalCount = tpp.verifyTotalCandidatesCount();
            Assert.assertTrue(checkTotalCount, "total count is less than 10,000.");

            boolean checkDemandHeading = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(checkDemandHeading, "demand column is not visible.");

            String actualDemandColumnTitle = tpp.getDemandColumnHeading();
            Assert.assertEquals(actualDemandColumnTitle, expectedDemandColumnTitle, "Demand column heading is different.");
            System.out.println("--- demand column title matched ---");

            boolean checkDemandColumnDataEmpty = tpp.checkDemandColumnNotEmpty();
            Assert.assertTrue(checkDemandColumnDataEmpty, "demand column is empty");
            System.out.println("--- demand column data valid ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            String actualSupplyColumnTitle = tpp.getSupplyColumnHeading();
            Assert.assertEquals(actualSupplyColumnTitle, expectedSupplyColumnTitle, "Supply column heading is different.");
            System.out.println("--- supply column title matched ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies institute demand api data as well
    @Xray(test = "NITM-53517")
    @Test(description = "It will check if demand column is visible in institute details page when total candidates >= 10,000")
    public void TestSuite_TP_TC05_demandColumnVisibilityInstitute() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedInstitute);

            String actualInstitutePageURL = tpp.getPageUrl();
            Assert.assertEquals(actualInstitutePageURL, expectedInstitutePageURL, "Institute page url doesn't match.");
            System.out.println("--- institute page url matched ---");

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(demandInstituteURI)){
                        System.out.println("institute demand api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                        for (int i = 0; i < primaryData.length(); i++) {
                            JSONObject data = primaryData.getJSONObject(i);
                            if(data.has(instituteKey)){
                                if(data.get(instituteKey) instanceof String){
                                    String key = data.getString(instituteKey);
                                    String value = data.getString(demandKey);
                                    apiDataMap.put(key.toUpperCase().trim(),value);
                                } else{
                                    System.out.println("Warning: The value for key '" + instituteKey + "' is not a string. Skipping entry.");
                                }
                            }
                        }

                        if (tpp.verifyChildData(apiDataMap, tpp.getDemandData(),tpp.getSupplyData())){
                            Assert.assertTrue(tpp.checkRemainingParentKeys(apiDataMap,tpp.getDemandData()),"empty data not matched");
                            System.out.println("**** data completely verified ****");
                        } else{
                            Assert.fail("child and parent data doesn't match");
                        }
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean checkTotalCount = tpp.verifyTotalCandidatesCount();
            Assert.assertTrue(checkTotalCount, "total count is less than 10,000.");

            boolean checkDemandHeading = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(checkDemandHeading, "demand column is not visible.");

            String actualDemandColumnTitle = tpp.getDemandColumnHeading();
            Assert.assertEquals(actualDemandColumnTitle, expectedDemandColumnTitle, "Demand column heading is different.");
            System.out.println("--- demand column title matched ---");

            boolean checkDemandColumnDataEmpty = tpp.checkDemandColumnNotEmpty();
            Assert.assertTrue(checkDemandColumnDataEmpty, "demand column is empty");
            System.out.println("--- demand column data valid ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            String actualSupplyColumnTitle = tpp.getSupplyColumnHeading();
            Assert.assertEquals(actualSupplyColumnTitle, expectedSupplyColumnTitle, "Supply column heading is different.");
            System.out.println("--- supply column title matched ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53518")
    @Test(description = "It will check that demand column is not visible in location page when total candidates < 10,000")
    public void TestSuite_TP_TC06_demandColumnHiddenLocation() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(searchedInstitute);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedCTCFilter);
            tpp.searchOnAbsoluteCTCFilter(tppAbsoluteMinCTC, tppAbsoluteMaxCTC2);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(tppExperienceMinYear,tppExperienceMaxYear);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnLeftPaneButton(expectedLocation);

            boolean checkCount = tpp.verifyTotalCandidatesCountHidden();
            Assert.assertTrue(checkCount, "total count >= 10,000.");

            boolean checkDemandHeadingHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(checkDemandHeadingHidden, "demand column is visible.");
            System.out.println("--- demand column hidden ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53519")
    @Test(description = "It will check that demand column is not visible in company page when total candidates < 10,000")
    public void TestSuite_TP_TC07_demandColumnHiddenCompany() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(searchedInstitute);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedCTCFilter);
            tpp.searchOnAbsoluteCTCFilter(tppAbsoluteMinCTC, tppAbsoluteMaxCTC2);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(tppExperienceMinYear,tppExperienceMaxYear);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnLeftPaneButton(expectedCompanyFilter);

            boolean checkCount = tpp.verifyTotalCandidatesCountHidden();
            Assert.assertTrue(checkCount, "total count >= 10,000.");

            boolean checkDemandHeadingHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(checkDemandHeadingHidden, "demand column is visible.");
            System.out.println("--- demand column hidden ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53520")
    @Test(description = "It will check that demand column is not visible in designation page when total candidates < 10,000")
    public void TestSuite_TP_TC08_demandColumnHiddenDesignation() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(searchedInstitute);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedCTCFilter);
            tpp.searchOnAbsoluteCTCFilter(tppAbsoluteMinCTC, tppAbsoluteMaxCTC2);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(tppExperienceMinYear,tppExperienceMaxYear);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnLeftPaneButton(expectedDesignationFilter);

            boolean checkCount = tpp.verifyTotalCandidatesCountHidden();
            Assert.assertTrue(checkCount, "total count >= 10,000.");

            boolean checkDemandHeadingHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(checkDemandHeadingHidden, "demand column is visible.");
            System.out.println("--- demand column hidden ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53521")
    @Test(description = "It will check that demand column is not visible in industry page when total candidates < 10,000")
    public void TestSuite_TP_TC09_demandColumnHiddenIndustry() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");
            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(searchedInstitute);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedCTCFilter);
            tpp.searchOnAbsoluteCTCFilter(tppAbsoluteMinCTC, tppAbsoluteMaxCTC2);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(tppExperienceMinYear,tppExperienceMaxYear);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnLeftPaneButton(expectedIndustry);

            boolean checkCount = tpp.verifyTotalCandidatesCountHidden();
            Assert.assertTrue(checkCount, "total count >= 10,000.");

            boolean checkDemandHeadingHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(checkDemandHeadingHidden, "demand column is visible.");
            System.out.println("--- demand column hidden ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53522")
    @Test(description = "It will check that demand column is not visible in institute page when total candidates < 10,000")
    public void TestSuite_TP_TC10_demandColumnHiddenInstitute() {
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(searchedInstitute);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(tppExperienceMinYear,tppExperienceMaxYear);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnFilter(expectedCTCFilter);
            tpp.searchOnAbsoluteCTCFilter(tppAbsoluteMinCTC, tppAbsoluteMaxCTC2);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnLeftPaneButton(expectedInstitute);

            boolean checkCount = tpp.verifyTotalCandidatesCountHidden();
            Assert.assertTrue(checkCount, "total count >= 10,000.");

            boolean checkDemandHeadingHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(checkDemandHeadingHidden, "demand column is visible.");
            System.out.println("--- demand column hidden ---");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies location supply api data as well
    @Xray(test = "NITM-53525")
    @Test(description = "It will check candidate growth data i.e supply data is visible where candidates >= 100 in location page.")
    public void TestSuite_TP_TC13_checkSupplyGrowthDataVisibleLocation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedLocation);

            String actualLocationPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualLocationPageURL, locationViewDetailsURL, "Location page url doesn't match.");
            System.out.println("--- location page url matched ---");

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(supplyLocationURI)){
                        System.out.println("location supply api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                        for (int i = 0; i < primaryData.length(); i++) {
                            JSONObject data = primaryData.getJSONObject(i);
                            if(data.has(locationKey)){
                                if(data.get(locationKey) instanceof String){
                                    String key = data.getString(locationKey);
                                    String value = data.getString(supplyKey);
                                    if(value.startsWith("-") && value.endsWith(".0")){
                                        value = value.replace("-","");
                                    }
                                    apiDataMap.put(key,value);
                                } else{
                                    System.out.println("Warning: The value for key '" + locationKey + "' is not a string. Skipping entry.");
                                }
                            }
                        }

                        Assert.assertTrue(tpp.verifySupplyChildData(apiDataMap, tpp.getSupplyData()),"supply data not matched");
                        System.out.println("*** supply data verified ***");
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            boolean checkSupplyGrowthData = tpp.verifySupplyDataCountVisible();
            Assert.assertTrue(checkSupplyGrowthData, "supply growth data is not visible.");
            System.out.println("--- supply data visible ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies company supply api data as well
    @Xray(test = "NITM-53526")
    @Test(description = "It will check candidate growth data i.e supply data is visible where candidates >= 100 in company page.")
    public void TestSuite_TP_TC14_checkSupplyGrowthDataVisibleCompany(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedCompanyFilter);
            Map<String, String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(supplyCompanyURI)){
                        System.out.println("Company supply API response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);

                        if (resObj.has(prop.getProperty("apiFieldKey"))) {
                            JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                            for (int i = 0; i < primaryData.length(); i++) {
                                JSONObject data = primaryData.getJSONObject(i);

                                if(data.has(companyKey) && data.has(supplyKey)){
                                    if(data.get(companyKey) instanceof String && data.get(supplyKey) instanceof String){
                                        String key = data.getString(companyKey);
                                        String value = data.getString(supplyKey);
                                        if(value.startsWith("-") && value.endsWith(".0")){
                                            value = value.replace("-","");
                                        }
                                        apiDataMap.put(key,value);
                                    } else{
                                        System.out.println("Warning: The value for key '" + companyKey + "' is not a string. Skipping entry.");
                                    }
                                }
                            }

                            if (!apiDataMap.isEmpty()) {
                                Assert.assertTrue(tpp.verifySupplyChildData(apiDataMap, tpp.getSupplyData()), "supply data not matched");
                                System.out.println("*** supply data verified ***");
                            }
                        }
                    }
                });
            } catch (Exception e) {
                Assert.fail("API verification failed: " + e.getMessage());
            }

            String actualCompanyPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualCompanyPageURL, companyViewDetailsURL, "Company page url doesn't match.");
            System.out.println("--- company page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies designation supply api data as well
    @Xray(test = "NITM-53527")
    @Test(description = "It will check candidate growth data i.e supply data is visible where candidates >= 100 in designation page.")
    public void TestSuite_TP_TC15_checkSupplyGrowthDataVisibleDesignation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedDesignationFilter);

            Map<String,String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(supplyDesignationURI)){
                        System.out.println("Designation supply API response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);

                        if (resObj.has(prop.getProperty("apiFieldKey"))) {
                            JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                            for (int i = 0; i < primaryData.length(); i++) {
                                JSONObject data = primaryData.getJSONObject(i);

                                if(data.has(designationKey) && data.has(supplyKey)){
                                    if(data.get(designationKey) instanceof String && data.get(supplyKey) instanceof String){
                                        String key = data.getString(designationKey);
                                        String value = data.getString(supplyKey);
                                        if(value.startsWith("-") && value.endsWith(".0")){
                                            value = value.replace("-","");
                                        }
                                        apiDataMap.put(key,value);
                                    } else{
                                        System.out.println("Warning: The value for key '" + designationKey + "' is not a string. Skipping entry.");
                                    }
                                }
                            }

                            if (!apiDataMap.isEmpty()) {
                                Assert.assertTrue(tpp.verifySupplyChildData(apiDataMap, tpp.getSupplyData()), "supply data not matched");
                                System.out.println("*** supply data verified ***");
                            }
                        }
                    }
                });
            } catch (Exception e) {
                Assert.fail("API verification failed: " + e.getMessage());
            }

            String actualDesignationPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualDesignationPageURL, designationViewDetailsURL, "Designation page url doesn't match.");
            System.out.println("--- designation page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies industry supply api data as well
    @Xray(test = "NITM-53528")
    @Test(description = "It will check candidate growth data i.e supply data is visible where candidates >= 100 in industry page.")
    public void TestSuite_TP_TC16_checkSupplyGrowthDataVisibleIndustry(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedIndustry);

            Map<String, String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(supplyIndustryURI)){
                        System.out.println("Industry supply API response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);

                        if (resObj.has(prop.getProperty("apiFieldKey"))) {
                            JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                            for (int i = 0; i < primaryData.length(); i++) {
                                JSONObject data = primaryData.getJSONObject(i);

                                if(data.has(industryKey) && data.has(supplyKey)){
                                    if(data.get(industryKey) instanceof String && data.get(supplyKey) instanceof String){
                                        String key = data.getString(industryKey);
                                        String value = data.getString(supplyKey);
                                        if(value.startsWith("-") && value.endsWith(".0")){
                                            value = value.replace("-","");
                                        }
                                        apiDataMap.put(key,value);
                                    } else{
                                        System.out.println("Warning: The value for key '" + industryKey + "' is not a string. Skipping entry.");
                                    }
                                }
                            }

                            if (!apiDataMap.isEmpty()) {
                                Assert.assertTrue(tpp.verifySupplyChildData(apiDataMap, tpp.getSupplyData()), "supply data not matched");
                                System.out.println("*** supply data verified ***");
                            }
                        }
                    }
                });
            } catch (Exception e) {
                Assert.fail("API verification failed: " + e.getMessage());
            }

            String actualIndustryPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualIndustryPageURL, industryViewDetailsURL, "Industry page url doesn't match.");
            System.out.println("--- industry page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // verifies institute supply api data as well
    @Xray(test = "NITM-53529")
    @Test(description = "It will check candidate growth data i.e supply data is visible where candidates >= 100 in institute page.")
    public void TestSuite_TP_TC17_checkSupplyGrowthDataVisibleInstitute(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedInstitute);

            Map<String, String> apiDataMap = new HashMap<>();

            try {
                page.onResponse(response -> {
                    if(response.url().contains(supplyInstituteURI)){
                        System.out.println("Institute supply API response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);

                        if (resObj.has(prop.getProperty("apiFieldKey"))) {
                            JSONArray primaryData = resObj.getJSONArray(prop.getProperty("apiFieldKey"));

                            for (int i = 0; i < primaryData.length(); i++) {
                                JSONObject data = primaryData.getJSONObject(i);

                                if(data.has(instituteKey) && data.has(supplyKey)){
                                    if(data.get(instituteKey) instanceof String && data.get(supplyKey) instanceof String){
                                        String key = data.getString(instituteKey);
                                        String value = data.getString(supplyKey);
                                        if(value.startsWith("-") && value.endsWith(".0")){
                                            value = value.replace("-","");
                                        }
                                        apiDataMap.put(key.trim(),value);
                                    } else{
                                        System.out.println("Warning: The value for key '" + instituteKey + "' is not a string. Skipping entry.");
                                    }
                                }
                            }

                            System.out.println(apiDataMap);

                            if (!apiDataMap.isEmpty()) {
                                Assert.assertTrue(tpp.verifySupplyChildData(apiDataMap, tpp.getSupplyData()), "supply data not matched");
                                System.out.println("*** supply data verified ***");
                            }
                        }
                    }
                });
            } catch (Exception e) {
                Assert.fail("API verification failed: " + e.getMessage());
            }

            String actualInstitutePageURL = tpp.getPageUrl();
            Assert.assertEquals(actualInstitutePageURL, instituteViewDetailsURL, "Institute page url doesn't match.");
            System.out.println("--- institute page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53530")
    @Test(description = "It will check that supply data is not visible where candidates < 100 in location page.")
    public void TestSuite_TP_TC18_checkSupplyGrowthDataHiddenLocation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedLocation);

            String actualLocationPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualLocationPageURL, locationViewDetailsURL, "Location page url doesn't match.");
            System.out.println("--- location page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            boolean checkSupplyGrowthDataHidden = tpp.verifySupplyDataCountHidden();
            Assert.assertTrue(checkSupplyGrowthDataHidden, "supply growth data is visible.");
            System.out.println("--- trail (-) visible verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53531")
    @Test(description = "It will check that supply data is not visible where candidates < 100 in company page.")
    public void TestSuite_TP_TC19_checkSupplyGrowthDataHiddenCompany(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedCompanyFilter);

            String actualPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualPageURL, companyViewDetailsURL, "Company page url doesn't match.");
            System.out.println("--- company page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            boolean checkSupplyGrowthDataHidden = tpp.verifySupplyDataCountHidden();
            Assert.assertTrue(checkSupplyGrowthDataHidden, "supply growth data is visible.");
            System.out.println("--- trail (-) visible verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53532")
    @Test(description = "It will check that supply data is not visible where candidates < 100 in designation page.")
    public void TestSuite_TP_TC20_checkSupplyGrowthDataHiddenDesignation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedDesignationFilter);

            String actualPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualPageURL, designationViewDetailsURL, "Designation page url doesn't match.");
            System.out.println("--- designation page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            boolean checkSupplyGrowthDataHidden = tpp.verifySupplyDataCountHidden();
            Assert.assertTrue(checkSupplyGrowthDataHidden, "supply growth data is visible.");
            System.out.println("--- trail (-) visible verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53533")
    @Test(description = "It will check that supply data is not visible where candidates < 100 in industry page.")
    public void TestSuite_TP_TC21_checkSupplyGrowthDataHiddenIndustry(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedIndustry);

            String actualPageURL = tpp.getPageUrl();
            Assert.assertEquals(actualPageURL, industryViewDetailsURL, "Industry page url doesn't match.");
            System.out.println("--- industry page url matched ---");

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            boolean checkSupplyGrowthDataHidden = tpp.verifySupplyDataCountHidden();
            Assert.assertTrue(checkSupplyGrowthDataHidden, "supply growth data is visible.");
            System.out.println("--- trail (-) visible verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53534")
    @Test(description = "It will check that supply data is not visible where candidates < 100 in institute page.")
    public void TestSuite_TP_TC22_checkSupplyGrowthDataHiddenInstitute(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnFilter(expectedExperienceFilter);
            tpp.searchOnExperienceFilter(tppExperienceMinYear, tppExperienceMaxYear);
            tpp.clickOnFilterSubmitButton();

            tpp.clickOnLeftPaneButton(expectedInstitute);

            boolean isSupplyColumnVisible = tpp.checkSupplyColumnHeadingVisibility();
            Assert.assertTrue(isSupplyColumnVisible, "supply column is not visible.");
            System.out.println("--- supply column visible ---");

            boolean checkSupplyGrowthDataHidden = tpp.verifySupplyDataCountHidden();
            Assert.assertTrue(checkSupplyGrowthDataHidden, "supply growth data is visible.");
            System.out.println("--- trail (-) visible verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53537")
    @Test(description = "It will check that a single median ctc column is visible in institute details page.")
    public void TestSuite_TP_TC25_instituteMedianCTCColumnVisible(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            String actualTalentPulseHomePageTitle = tpp.talentViewHomePageTitleCheck();
            Assert.assertEquals(actualTalentPulseHomePageTitle, expectedTalentViewHomePageTitle, "Home page title doesn't match.");
            System.out.println("--- home page title matched ---");

            tpp.clickOnLeftPaneButton(expectedInstitute);

            String actualInstitutePageURL = tpp.getPageUrl();
            Assert.assertEquals(actualInstitutePageURL, instituteViewDetailsURL, "Institute page url doesn't match.");
            System.out.println("--- institute page url matched ---");

            boolean isMedianCTCColumnVisible = tpp.checkColumnVisibility(expectedMedianCTCColumnTitle);
            Assert.assertTrue(isMedianCTCColumnVisible, "median ctc column is not visible in institute");
            System.out.println("--- column visible ---");

            String actualMedianCTCColumnHeading = tpp.getColumnHeading(expectedMedianCTCColumnTitle);
            Assert.assertEquals(actualMedianCTCColumnHeading, expectedMedianCTCColumnTitle, "Median CTC column title is different.");
            System.out.println("--- column title matched ---");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53659")
    @Test(description = "It will check demand and supply for particular location search")
    public void TestSuite_TP_TC27_verifyDemandSupplyLocationSearch(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedLocation);

        tpp.searchInputDashboard(locationInput, expectedSearchedLocation);

        boolean verifyDemand = tpp.checkDemandColumnVisibility();
        Assert.assertTrue(verifyDemand, "demand column is not visible");
        System.out.println("--- demand column verified ---");

        boolean verifySupply = tpp.checkSupplyColumnHeadingVisibility();
        Assert.assertTrue(verifySupply, "supply column is not visible");
        System.out.println("--- supply column verified ---");

        boolean verifySupplyData = tpp.verifySupplyData();
        Assert.assertTrue(verifySupplyData, "supply data is not correctly matched");
    }

    @Xray(test = "NITM-53660")
    @Test(description = "It will check demand and supply for particular company search")
    public void TestSuite_TP_TC28_verifyDemandSupplyCompanySearch(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedCompanyFilter);

        tpp.searchInputDashboard(companyInput, expectedSearchCompany);

        boolean verifyDemand = tpp.checkDemandColumnVisibility();
        Assert.assertTrue(verifyDemand, "demand column is not visible");
        System.out.println("--- demand column verified ---");

        boolean verifySupply = tpp.checkSupplyColumnHeadingVisibility();
        Assert.assertTrue(verifySupply, "supply column is not visible");
        System.out.println("--- supply column verified ---");

        boolean verifySupplyData = tpp.verifySupplyData();
        Assert.assertTrue(verifySupplyData, "supply data is not correctly matched");
    }

    @Xray(test = "NITM-53661")
    @Test(description = "It will check demand and supply for particular designation search")
    public void TestSuite_TP_TC29_verifyDemandSupplyDesignationSearch(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedDesignationFilter);

        tpp.searchInputDashboard(designationInput, expectedSearchDesignation);

        boolean verifyDemand = tpp.checkDemandColumnVisibility();
        Assert.assertTrue(verifyDemand, "demand column is not visible");
        System.out.println("--- demand column verified ---");

        boolean verifySupply = tpp.checkSupplyColumnHeadingVisibility();
        Assert.assertTrue(verifySupply, "supply column is not visible");
        System.out.println("--- supply column verified ---");

        boolean verifySupplyData = tpp.verifySupplyData();
        Assert.assertTrue(verifySupplyData, "supply data is not correctly matched");
    }

    @Xray(test = "NITM-53662")
    @Test(description = "It will check demand and supply for particular industry search")
    public void TestSuite_TP_TC30_verifyDemandSupplyIndustrySearch(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedIndustry);

        tpp.searchInputDashboard(industryInput, expectedSearchIndustry);

        boolean verifyDemand = tpp.checkDemandColumnVisibility();
        Assert.assertTrue(verifyDemand, "demand column is not visible");
        System.out.println("--- demand column verified ---");

        boolean verifySupply = tpp.checkSupplyColumnHeadingVisibility();
        Assert.assertTrue(verifySupply, "supply column is not visible");
        System.out.println("--- supply column verified ---");

        boolean verifySupplyData = tpp.verifySupplyData();
        Assert.assertTrue(verifySupplyData, "supply data is not correctly matched");
    }

    @Xray(test = "NITM-53663")
    @Test(description = "It will check demand and supply for particular institute search")
    public void TestSuite_TP_TC31_verifyDemandSupplyInstituteSearch(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedInstitute);

        tpp.searchInputDashboard(instituteInput, expectedSearchInstitute);

        boolean verifyDemand = tpp.checkDemandColumnVisibility();
        Assert.assertTrue(verifyDemand, "demand column is not visible");
        System.out.println("--- demand column verified ---");

        boolean verifySupply = tpp.checkSupplyColumnHeadingVisibility();
        Assert.assertTrue(verifySupply, "supply column is not visible");
        System.out.println("--- supply column verified ---");

        boolean verifySupplyData = tpp.verifySupplyData();
        Assert.assertTrue(verifySupplyData, "supply data is not correctly matched");
    }

    @Xray(test = "NITM-53827")
    @Test(description = "It checks tooltip structure for demand and supply in location.")
    public void TestSuite_TP_TC32_verifyDemandSupplyTooltipLocation(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedLocation);

        String actualSupplyTooltipContent = tpp.getSupplyTooltipContent();
        Assert.assertEquals(actualSupplyTooltipContent, expectedSupplyTooltipContent, "Supply tooltip content doesn't match.");
        System.out.println("--- supply tooltip verified ---");

        String actualDemandTooltipContent = tpp.getDemandTooltipContent();
        Assert.assertEquals(actualDemandTooltipContent, String.format(expectedDemandTooltipContent,"location"), "Demand tooltip content doesn't match.");
        System.out.println("--- demand tooltip verified ---");
    }

    @Xray(test = "NITM-53828")
    @Test(description = "It checks tooltip structure for demand and supply in company.")
    public void TestSuite_TP_TC33_verifyDemandSupplyTooltipCompany(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedCompanyFilter);

        String actualSupplyTooltipContent = tpp.getSupplyTooltipContent();
        Assert.assertEquals(actualSupplyTooltipContent, expectedSupplyTooltipContent, "Supply tooltip content doesn't match.");
        System.out.println("--- supply tooltip verified ---");

        String actualDemandTooltipContent = tpp.getDemandTooltipContent();
        Assert.assertEquals(actualDemandTooltipContent, String.format(expectedDemandTooltipContent,"company"), "Demand tooltip content doesn't match.");
        System.out.println("--- demand tooltip verified ---");
    }

    @Xray(test = "NITM-53829")
    @Test(description = "It checks tooltip structure for demand and supply in designation.")
    public void TestSuite_TP_TC34_verifyDemandSupplyTooltipDesignation(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedDesignationFilter);

        String actualSupplyTooltipContent = tpp.getSupplyTooltipContent();
        Assert.assertEquals(actualSupplyTooltipContent, expectedSupplyTooltipContent, "Supply tooltip content doesn't match.");
        System.out.println("--- supply tooltip verified ---");

        String actualDemandTooltipContent = tpp.getDemandTooltipContent();
        Assert.assertEquals(actualDemandTooltipContent, String.format(expectedDemandTooltipContent,"designation"), "Demand tooltip content doesn't match.");
        System.out.println("--- demand tooltip verified ---");
    }

    @Xray(test = "NITM-53830")
    @Test(description = "It checks tooltip structure for demand and supply in industry.")
    public void TestSuite_TP_TC35_verifyDemandSupplyTooltipIndustry(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedIndustry);

        String actualSupplyTooltipContent = tpp.getSupplyTooltipContent();
        Assert.assertEquals(actualSupplyTooltipContent, expectedSupplyTooltipContent, "Supply tooltip content doesn't match.");
        System.out.println("--- supply tooltip verified ---");

        String actualDemandTooltipContent = tpp.getDemandTooltipContent();
        Assert.assertEquals(actualDemandTooltipContent, String.format(expectedDemandTooltipContent2,"industry"), "Demand tooltip content doesn't match.");
        System.out.println("--- demand tooltip verified ---");
    }

    @Xray(test = "NITM-53831")
    @Test(description = "It checks tooltip structure for demand and supply in institute.")
    public void TestSuite_TP_TC36_verifyDemandSupplyTooltipInstitute(){
        tpp.talentViewWriteSkills(tpSkill1);
        tpp.clickOnSubmitButton();

        tpp.clickOnLeftPaneButton(expectedInstitute);

        String actualSupplyTooltipContent = tpp.getSupplyTooltipContent();
        Assert.assertEquals(actualSupplyTooltipContent, expectedSupplyTooltipContent, "Supply tooltip content doesn't match.");
        System.out.println("--- supply tooltip verified ---");

        String actualDemandTooltipContent = tpp.getDemandTooltipContent();
        Assert.assertEquals(actualDemandTooltipContent, String.format(prop.getProperty("expectedDemandTooltipContent3"),"institute"), "Demand tooltip content doesn't match.");
        System.out.println("--- demand tooltip verified ---");
    }

    // Demand Column 3 rows check test cases
    @Xray(test = "NITM-54248")
    @Test(description = "It verifies the visibility of demand column as per 3 rows check in location.")
    public void TestSuite_TP_TC37_verifyThreeRowCheckLocation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            tpp.clickOnLeftPaneButton(expectedLocation);

            // select less than 3 locations - demand hidden
            tpp.clickOnFilter(expectedLocationFilter);
            tpp.searchLocation(locations);
            tpp.clickOnFilterSubmitButton();

            boolean isDemandColumnHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(isDemandColumnHidden, "Demand column is visible.");
            System.out.println("--- check verified for less than 3 rows");

            // select 3 or more locations - demand visible
            tpp.clickOnFilter(expectedLocationFilter);
            tpp.searchLocation(locations3);
            tpp.clickOnFilterSubmitButton();

            boolean isDemandColumnVisibleMoreThan3 = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(isDemandColumnVisibleMoreThan3, "Demand column is hidden.");
            System.out.println("--- check verified for more than 3 rows");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54249")
    @Test(description = "It verifies the visibility of demand column as per 3 rows check in company.")
    public void TestSuite_TP_TC38_verifyThreeRowCheckCompany(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            tpp.clickOnLeftPaneButton(expectedCompanyFilter);

            // select less than 3 companies - demand hidden
            tpp.clickOnMoreFilterButton();
            tpp.searchInTheListMoreFilter(companies2, companySearch);
            tpp.clickOnMoreFilterSubmitButton();

            boolean isDemandColumnHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(isDemandColumnHidden, "Demand column is visible.");
            System.out.println("--- check verified for less than 3 rows");

            tpp.clickOnResetFiltersButton();
            // select 3 or more companies - demand visible
            tpp.clickOnMoreFilterButton();
            tpp.searchInTheListMoreFilter(companies, companySearch);
            tpp.clickOnMoreFilterSubmitButton();

            boolean isDemandColumnVisibleMoreThan3 = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(isDemandColumnVisibleMoreThan3, "Demand column is hidden.");
            System.out.println("--- check verified for more than 3 rows");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54250")
    @Test(description = "It verifies the visibility of demand column as per 3 rows check in designation.")
    public void TestSuite_TP_TC39_verifyThreeRowCheckDesignation(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            tpp.clickOnLeftPaneButton(expectedDesignationFilter);

            // select less than 3 designations - demand hidden
            tpp.clickOnMoreFilterButton();
            tpp.searchInTheListMoreFilter(designations, designationSearch);
            tpp.clickOnMoreFilterSubmitButton();

            boolean isDemandColumnHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(isDemandColumnHidden, "Demand column is visible.");
            System.out.println("--- check verified for less than 3 rows");

            tpp.clickOnResetFiltersButton();
            // select 3 or more designations - demand visible
            tpp.clickOnMoreFilterButton();
            tpp.searchInTheListMoreFilter(designations2, designationSearch);
            tpp.clickOnMoreFilterSubmitButton();

            boolean isDemandColumnVisibleMoreThan3 = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(isDemandColumnVisibleMoreThan3, "Demand column is hidden.");
            System.out.println("--- check verified for more than 3 rows");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54251")
    @Test(description = "It verifies the visibility of demand column as per 3 rows check in industry.")
    public void TestSuite_TP_TC40_verifyThreeRowCheckIndustry(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            tpp.clickOnLeftPaneButton(expectedIndustry);

            // select less than 3 industries - demand hidden
            tpp.clickOnFilter(expectedIndustryFilter);
            tpp.searchIndustry(industry);
            tpp.clickOnFilterSubmitButton();

            boolean isDemandColumnHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(isDemandColumnHidden, "Demand column is visible.");
            System.out.println("--- check verified for less than 3 rows");

            // select 3 or more industries - demand visible
            tpp.clickOnFilter(expectedIndustryFilter);
            tpp.searchIndustry(industry2);
            tpp.clickOnFilterSubmitButton();

            boolean isDemandColumnVisibleMoreThan3 = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(isDemandColumnVisibleMoreThan3, "Demand column is hidden.");
            System.out.println("--- check verified for more than 3 rows");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54252")
    @Test(description = "It verifies the visibility of demand column as per 3 rows check in institute.")
    public void TestSuite_TP_TC41_verifyThreeRowCheckInstitute(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            tpp.clickOnLeftPaneButton(expectedLocation);

            // select less than 3 institutes - demand hidden
            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(institutes);
            tpp.clickOnFilterSubmitButton();

            boolean isDemandColumnHidden = tpp.checkDemandColumnHidden();
            Assert.assertTrue(isDemandColumnHidden, "Demand column is visible.");
            System.out.println("--- check verified for less than 3 rows");

            // select 3 or more institutes - demand visible
            tpp.clickOnFilter(expectedInstituteFilter);
            tpp.searchForInstitutes(institutes2);
            tpp.clickOnFilterSubmitButton();

            boolean isDemandColumnVisibleMoreThan3 = tpp.checkDemandColumnVisibility();
            Assert.assertTrue(isDemandColumnVisibleMoreThan3, "Demand column is hidden.");
            System.out.println("--- check verified for more than 3 rows");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // FAQ Tooltip and Help Button Test Cases
    @Xray(test = "NITM-53766")
    @Test(description = "It verifies ? help button and tooltip visibility in Talent View.")
    public void TestSuite_TalentPulse_TC_04_FAQ_verifyHelpButtonAndTooltipTalentView(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            // already in talent view
            // verify help button in all reports page
            boolean helpButtonVisibleAllReportsPage = tpp.checkHelpBtnVisibility();
            Assert.assertTrue(helpButtonVisibleAllReportsPage, "Help button not visible in all reports page.");
            System.out.println("--- help button visible in all reports page ---");
            String actualHelpButtonTooltipContent = tpp.getFaqHelpBtnTooltipContent();
            Assert.assertEquals(actualHelpButtonTooltipContent, prop.getProperty("expectedHelpButtonTooltipContent"),
                    "Help button tooltip content doesn't match.");
            System.out.println("--- Help button tooltip verified ---");

            tpp.clickOnLeftPaneButton(expectedTalentMatrix);
            // verify help button in talent matrix dashboard
            boolean helpButtonVisibleTalentMatrix = tpp.checkHelpBtnVisibility();
            Assert.assertTrue(helpButtonVisibleTalentMatrix, "Help button not visible in talent matrix dashboard.");
            System.out.println("--- help button visible in talent matrix dashboard ---");
            String actualHelpButtonTooltipContentComponent = tpp.getFaqHelpBtnTooltipContent();
            Assert.assertEquals(actualHelpButtonTooltipContentComponent, prop.getProperty("expectedHelpButtonTooltipContent"),
                    "Help button tooltip content in component doesn't match.");
            System.out.println("--- Help button tooltip verified in component ---");

            network.setPage(page);
            network.startUBARecorder();
            generic.click(page, TalentViewPage.faqHelpBtn);
            network.stopUBARecorder();

            try{

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();

                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53767")
    @Test(description = "It checks FAQ section accessibility with ? help button from Talent View.")
    public void TestSuite_TalentPulse_TC_06_FAQ_checkFAQAccessibilityTalentView(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            network.setPage(page);
            network.startUBARecorder();
            Page newPage = generic.handlePopupInNewTab(page, TalentViewPage.faqHelpBtn);
            generic.waitForTimeout(page, 1000);
            network.stopUBARecorder();

            String actualNewPageUrl = newPage.url();
            Assert.assertEquals(actualNewPageUrl, prop.getProperty("expectedNewPageUrl"), "Pulse page url doesn't match.");
            System.out.println("--- New Pulse page url matched ---");

            TalentPulsePage pp = new TalentPulsePage(generic, newPage);
            String actualFAQSectionTitle = pp.getFaqSectionTitle();
            Assert.assertEquals(actualFAQSectionTitle, prop.getProperty("expectedFAQSectionTitle"), "FAQ section title doesn't match.");
            System.out.println("--- FAQ section title matched ---");

            boolean allCollapsed = pp.checkAllFAQsCollapsed();
            Assert.assertTrue(allCollapsed, "all faq's are not collapsed in default view.");
            System.out.println("--- All FAQs are in collapsed state ---");

            boolean allVisible = pp.checkAllFAQsVisible();
            Assert.assertTrue(allVisible, "all faq questions are not visible in default view.");
            System.out.println("--- All FAQ questions are visible ---");

            try{

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();

                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53769")
    @Test(description = "It checks tooltip structure of Boolean off in Talent Insights form.")
    public void TestSuite_TalentPulse_TC_08_FAQ_BooleanTooltipModel(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            network.setPage(page);
            network.startUBARecorder();

            tpp.openBooleanTooltipModel();

            boolean isModelVisible = tpp.checkBooleanModelVisible();
            Assert.assertTrue(isModelVisible, "boolean model is not visible");
            System.out.println("--- Boolean model opened ---");

            String actualBooleanHeading = tpp.getBooleanModelHeading();
            Assert.assertEquals(actualBooleanHeading, prop.getProperty("expectedBooleanModelHeading"), "Model heading doesn't match.");
            System.out.println("--- Model heading verified ---");

            String actualBooleanModelDescription = tpp.getBooleanModelDescriptionContent();
            Assert.assertEquals(actualBooleanModelDescription, prop.getProperty("expectedBooleanModelContent"), "Model content doesn't match.");
            System.out.println("--- Model content verified ---");

            boolean isCrossVisible = tpp.checkBooleanModelCrossVisible();
            Assert.assertTrue(isCrossVisible, "boolean model's cross icon is not visible");
            System.out.println("--- Cross icon is visible ---");

            tpp.closeBooleanTooltipModel();
            System.out.println("--- Boolean Model closed ---");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();

                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53770")
    @Test(description = "It checks tooltip structure of Search in entire resume in Talent Insights form.")
    public void TestSuite_TalentPulse_TC_09_FAQ_verifyToolTipSearchInEntireResume(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);

            boolean isToolTipVisible = tpp.checkSearchInEntireResumeTooltipVisible();
            Assert.assertTrue(isToolTipVisible, "Tooltip is not visible.");
            System.out.println("--- tooltip visible ---");

            String actualTooltipContent = tpp.getSearchInEntireResumeTooltipContent();
            Assert.assertEquals(actualTooltipContent, prop.getProperty("expectedSearchInEntireResumeTooltipContent"), "Tooltip content doesn't match.");
            System.out.println("--- tooltip content verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53773")
    @Test(description = "It checks tooltip structure of Expected Hike widget in Talent View.")
    public void TestSuite_TalentPulse_TC_11_FAQ_verifyToolTipExpectedHike(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            boolean isToolTipVisible = tpp.checkExpectedHikeTooltipVisible();
            Assert.assertTrue(isToolTipVisible, "Expected Hike tooltip is not visible.");
            System.out.println("--- Tooltip is visible ---");

            String actualTooltipContent = tpp.getExpectedHikeTooltipContent();
            Assert.assertEquals(actualTooltipContent, prop.getProperty("expectedHikeTooltipContent"), "Expected Hike tooltip content doesn't match.");
            System.out.println("--- Expected Hike tooltip content verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // Recent Search Story (NIR-45801) Test cases
    @Xray(test = "NITM-54028")
    @Test(description = "It checks the default search flow in the recent search dropdown.")
    public void TestSuite_TP_TC_01_RecentSearch_checkDefaultSearchFlow(){
        try {
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill2"));
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            String actualSkillsString = tpp.getSearchedSkillsString();
            Assert.assertEquals(actualSkillsString, tpp.modifySkillString(expectedSearch1), "Skills text doesn't match.");

            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualSearch,expectedSearch1, "Recent search doesn't match.");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkDefaultSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Default search state doesn't persist.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54029")
    @Test(description = "It checks non-boolean strong search flow in recent search dropdown")
    public void TestSuite_TP_TC_02_RecentSearch_checkNonBooleanStrongSearchFlow(){
        try {
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill3"));
            tpp.clickOnEntireResumeSearch();
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualSearch,expectedSearch2, "Recent search doesn't match.");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkNonBooleanStrongSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Non-boolean strong search state doesn't persist.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54030")
    @Test(description = "It checks non-boolean weak search flow in recent search dropdown")
    public void TestSuite_TP_TC_03_RecentSearch_checkNonBooleanWeakSearchFlow(){
        try {
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill4"));
            tpp.uncheckMandatorySkillsCheckbox();
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualSearch,expectedSearch3, "Recent search doesn't match.");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkNonBooleanWeakSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Non-boolean weak search state doesn't persist.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54031")
    @Test(description = "It verifies the flow of non-boolean search (with both unchecked) in recent search dropdown")
    public void TestSuite_TP_TC_04_RecentSearch_bothUncheckedNonBooleanSearchFlow(){
        try {
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill5"));
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill6"));
            tpp.clickOnEntireResumeSearch();
            tpp.uncheckMandatorySkillsCheckbox2();
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualSearch,expectedSearch4, "Recent search doesn't match.");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkBothUncheckedNonBooleanSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Both unchecked non-boolean search state doesn't persist.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54032")
    @Test(description = "It checks strong boolean search flow in recent search dropdown")
    public void TestSuite_TP_TC_05_RecentSearch_checkStrongBooleanSearchFlow(){
        try {
            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(expectedSkill7);
            tpp.clickOnBooleanOperators(booleanOR);
            tpp.talentViewWriteSkills(expectedSkill8);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualSearch,expectedSearch5, "Recent search doesn't match.");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkStrongBooleanSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Strong boolean search state doesn't persist.");

            boolean skillsFilled = tpp.checkSkillsFilledInSuggester(expectedSkill7, expectedSkill8);
            Assert.assertTrue(skillsFilled, "Skills are not filled correctly in the suggester input field.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54033")
    @Test(description = "It checks weak boolean search flow in recent search dropdown")
    public void TestSuite_TP_TC_06_RecentSearch_checkWeakBooleanSearchFlow(){
        try {
            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(expectedSkill7);
            tpp.clickOnBooleanOperators(booleanAND);
            tpp.talentViewWriteSkills(expectedSkill8);
            tpp.clickOnEntireResumeSearch();
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualSearch,expectedSearch6, "Recent search doesn't match.");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkWeakBooleanSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Weak boolean search state doesn't persist.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54037")
    @Test(description = "It checks that both boolean and non-boolean search appears in the recent searches dropdown.")
    public void TestSuite_TP_TC_07_RecentSearch_verifyBothBooleanAndNonBooleanSearchFlow(){
        try {
            // non-boolean search
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill9"));
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            // boolean search
            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill10"));
            tpp.clickOnBooleanOperators(booleanAND);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnBooleanOperators(booleanOR);
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            String actualMostRecentSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualMostRecentSearch,expectedSearch8, "Most Recent search doesn't match with boolean search.");
            System.out.println("--- most recent boolean search verified ---");

            String actualSecondMostRecentSearch = tpp.getRecentSearchFromDropdown(2);
            Assert.assertEquals(actualSecondMostRecentSearch,expectedSearch7, "Second Most Recent search doesn't match with non-boolean search.");
            System.out.println("--- non-boolean search visible ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54038")
    @Test(description = "It verifies that a single skill search in both boolean and non-boolean mode is not repeated in the dropdown.")
    public void TestSuite_TP_TC_08_RecentSearch_verifySingleSkillSearchInBothMode(){
        try {
            // non-boolean search
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            // boolean search
            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            boolean isSkillDuplicated = tpp.checkSkillRepetitionInDropdown(tpSkill1);
            Assert.assertTrue(isSkillDuplicated, "Skill is repeated in the recent search dropdown.");
            System.out.println("--- same single skill updated ---");

            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnMostRecentSearch();

            boolean isCheckBoxesStatePersisted = tpp.checkStrongBooleanSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Most recent boolean search state doesn't persist.");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54039")
    @Test(description = "It verifies the recent searches dropdown displays only the last 30 searches.")
    public void TestSuite_TP_TC_09_RecentSearch_verifyOnlyLastThirtySearchesVisible(){
        try {
            tpp.navigateToSearchDropdown2();

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            int beforeSearchesCount = tpp.getAllRecentSearchesList().count();
            Assert.assertTrue(beforeSearchesCount <= Integer.parseInt(prop.getProperty("expectedMostSearchesCount")), "Max searches count doesn't match");
            tpp.appendThirtySearchesIfNeeded(beforeSearchesCount, prop);

            tpp.talentViewWriteSkills(tpSkill1);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnSubmitButton();

            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            tpp.navigateToSearchDropdown();

            int afterMaxSearchesCount = tpp.getAllRecentSearchesList().count();
            Assert.assertEquals(afterMaxSearchesCount, Integer.parseInt(prop.getProperty("expectedMostSearchesCount")), "Max Searches are than more than possible.");
            System.out.println("--- max search count validated ---");

            String actualMostRecentSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualMostRecentSearch,prop.getProperty("expectedSearch9"), "Most Recent search doesn't match.");
            System.out.println("*** most recent search verified ***");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54043")
    @Test(description = "It checks if refreshing the page maintains the recent searches dropdown and shows the latest searches.")
    public void TestSuite_TP_TC_10_RecentSearch_checkSearchDropdownBehaviourOnRefresh(){
        try {
            tpp.navigateToSearchDropdown2();
            try {
                page.onResponse(response -> {
                    if (response.url().contains(prop.getProperty("searchAPIURL"))) {
                        System.out.println("search api response received...");
                        String responseBody = response.text();
                        JSONObject resObj = new JSONObject(responseBody);
                        JSONArray searchResponse = resObj.getJSONArray(prop.getProperty("searchAPIKey"));
                        boolean isValidSearchDataAndTime = tpp.validateRecentSearchDataAndTime(searchResponse);
                        Assert.assertTrue(isValidSearchDataAndTime, "API data doesn't match.");
                        System.out.println("--- Search API query data and time validated ---");
                    }
                });
            } catch (Exception e){
                Assert.fail("API verification failed: " + e.getMessage());
            }

            boolean isDropdownVisible = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisible, "Dropdown isn't visible.");

            boolean searchListsValid = tpp.verifySearchLists();
            Assert.assertTrue(searchListsValid, "Before and after searches doesn't match.");

            System.out.println("*** Search lists verified ***");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54045")
    @Test(description = "It checks if a search with invalid Boolean operators is handled correctly.")
    public void TestSuite_TP_TC_11_RecentSearch_verifyInvalidBooleanSearchHandling(){
        try {
            tpp.clickOnBooleanButton();
            tpp.talentViewWriteSkills(tpSkill1);
            tpp.clickOnBooleanOperators(booleanOR);
            tpp.talentViewWriteSkills(tpSkill2);
            tpp.clickOnBooleanOperators(booleanAND);
            tpp.clickOnSubmitButton();

            boolean isInvalidErrorVisible = tpp.checkInvalidSearchErrorVisible();
            Assert.assertTrue(isInvalidErrorVisible, "Invalid boolean query message isn't visible.");
            System.out.println("--- Invalid query error message visible ---");

            tpp.clickOnClearAll();
            tpp.navigateToSearchDropdown2();

            String actualMostRecentSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertNotEquals(actualMostRecentSearch, prop.getProperty("expectedInvalidSearch"), "Invalid search is visible in dropdown.");
            System.out.println("--- Recent search dropdown validated ---");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54047")
    @Test(description = "It verifies that a user can modify the search after clicking on a recent non-boolean search.")
    public void TestSuite_TP_TC_12_RecentSearch_verifyNonBooleanRecentSearchModification(){
        try {
            tpp.navigateToSearchDropdown2();
            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnRecentSearch(expectedSearch2);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            tpp.clickModifyButton();

            boolean isCheckBoxesStatePersisted = tpp.checkNonBooleanStrongSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Non-boolean strong search state doesn't persist.");
            System.out.println("--- non-boolean search state verified ---");

            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill9"));
            tpp.clickOnModifyKeySkillsButton();

            tpp.clickModifyButton();
            tpp.clickOnClearAll();
            tpp.navigateToSearchDropdown2();

            String actualMostRecentSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualMostRecentSearch, prop.getProperty("expectedSearch10"), "Most recent search doesn't match.");

            String secondMostRecentSearch = tpp.getRecentSearchFromDropdown(2);
            Assert.assertEquals(secondMostRecentSearch, expectedSearch2, "Second recent search doesn't match.");

            System.out.println("--- both searches visible after modification ---");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54048")
    @Test(description = "It verifies that a user can modify the search after clicking on a recent boolean search.")
    public void TestSuite_TP_TC_13_RecentSearch_verifyBooleanRecentSearchModification(){
        try {
            tpp.navigateToSearchDropdown2();
            network.setPage(page);
            network.startUBARecorder();
            tpp.clickOnRecentSearch(tpSkill1);
            tpp.clickOnSubmitButton();

            generic.waitForSelector(page, tpp.infoCard);
            tpp.clickModifyButton();

            boolean isCheckBoxesStatePersisted = tpp.checkStrongBooleanSearchPersistence();
            Assert.assertTrue(isCheckBoxesStatePersisted, "Strong boolean search state doesn't persist.");
            System.out.println("--- boolean search state verified ---");

            tpp.clickOnBooleanOperators(booleanAND);
            tpp.talentViewWriteSkills(prop.getProperty("expectedSkill11"));
            tpp.clickOnModifyKeySkillsButton();

            tpp.clickModifyButton();
            tpp.clickOnClearAll();
            tpp.navigateToSearchDropdown2();

            String actualMostRecentSearch = tpp.getRecentSearchFromDropdown(1);
            Assert.assertEquals(actualMostRecentSearch, prop.getProperty("expectedSearch11"), "Most recent search doesn't match.");

            String secondMostRecentSearch = tpp.getRecentSearchFromDropdown(2);
            Assert.assertEquals(secondMostRecentSearch, tpSkill1, "Second recent search doesn't match.");

            System.out.println("--- both searches visible after modification ---");

            try {
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("--- UBA data ---");
                System.out.println(data);

                UbaEventWriter ubaEventWriter = new UbaEventWriter();
                ubaEventWriter.verifyUBAEvents(data, "UBA\\TalentPulse.xls",tpp.getCurrentTestCaseName(), false).assertAll();
            } catch (Exception e){
                Assert.fail("UBA Validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54049")
    @Test(description = "It checks that recent search dropdown appears only when skills field is empty.")
    public void TestSuite_TP_TC_14_RecentSearch_verifyDefaultDropdownBehaviour(){
        try {
            tpp.navigateToSearchDropdown2();
            // suggester field is empty
            boolean isDropdownVisibleWhenEmpty = tpp.checkRecentSearchDropdownVisible();
            Assert.assertTrue(isDropdownVisibleWhenEmpty, "Dropdown isn't visible when suggester field is empty.");
            System.out.println("--- Dropdown visible when suggester is empty ---");

            tpp.talentViewWriteSkills(tpSkill1);
            // suggester field is not empty
            tpp.navigateToSearchDropdown2();
            boolean isDropdownVisibleWhenFilled = tpp.checkRecentSearchDropdownVisible();
            Assert.assertFalse(isDropdownVisibleWhenFilled, "Dropdown is visible when suggester field is filled.");
            System.out.println("--- Dropdown hidden when suggester is filled ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-54036")
    @Test(description = "It verifies that the time is correctly displayed in the recent searches dropdown.")
    public void TestSuite_TP_TC_15_RecentSearch_verifySearchExecutionTimeDisplayed(){
        try {
            tpp.navigateToSearchDropdown2();

            boolean isSearchExecutionExecutionValid = tpp.checkValidSearchExecutionTime();
            Assert.assertTrue(isSearchExecutionExecutionValid, "Search execution time doesn't match.");
            System.out.println("--- Search Query Execution time verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}