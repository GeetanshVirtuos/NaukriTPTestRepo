package com.qa.naukri.tests;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.qa.naukri.base.Base;
import com.microsoft.playwright.Page;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import com.qa.naukri.util.UbaEventWriter;
import com.qa.naukri.xray.Xray;
import io.restassured.internal.common.assertion.AssertionSupport;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;
import static com.qa.naukri.pages.NetworkListener.payloadList;
import static com.qa.naukri.pages.NetworkListener.responseBodywithBaseUrl;

public class Testsuite_CompetitorView extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();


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
    String competitorListCV, departmentCV, cvWrongCompany;

    String infoCardContent;
    String cvTalentFlowURL, cvCourseDistributionURL;
    String listOfContent, listOfDepartment,listOfDepartment2, listOfContent2;
    String departmentFAQ;

    // Competitor-Only View
    String usernameCOV, passwordCOV;
    String pulseHomePageURL;

    // Subsidiary View
    String expectedSubsidiary1, expectedSubsidiary2;
    String expectedDepartment1;
    String listOfDepartmentNaukri;
    String listOfSubsidiaries;
    String listOfCompetitorsDept1;
    String subsidiaryAPI, subsidiaryAPIKey, departmentAPI, departmentAPIKey, competitorsListAPI, competitorsAPIKey;
    private boolean isValidSubsidiaryData;

    @BeforeMethod
    public void startMethod(Method method) {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            tpp = new CompetitorView(generic, page);

            login = new LoginPage(generic, page);
            network = new NetworkListener();

            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("talentPulseUsername");
            password = prop.getProperty("talentPulsePassword");
            pulseHomePageURL = prop.getProperty("PulseHomePageURL");
            usernameCOV = prop.getProperty("talentPulseCOVUsername");
            passwordCOV = prop.getProperty("talentPulseCOVPassword");
            subsidiaryAPI = prop.getProperty("subsidiaryAPI");
            subsidiaryAPIKey = prop.getProperty("subsidiaryAPIKey");
            departmentAPI = prop.getProperty("departmentAPI");
            departmentAPIKey = prop.getProperty("departmentAPIKey");

            if (method.getName().startsWith("TP_COV_CV")) {
                login.login(RloginWeb, usernameCOV, passwordCOV);
            } else {
                login.login(RloginWeb, username, password);
            }

            if(method.getName().equals("TP_SV_CV_invalidSubsidiaryPopUpTest")){
                generic.navigateToURL(page, pulseHomePageURL);
                tpp.clickOnCompetitorViewButton();
                isValidSubsidiaryData = tpp.validateSubsidiaryListWithAPI(page, subsidiaryAPI, subsidiaryAPIKey);
            }
            generic.navigateToURL(page, pulseHomePageURL);

            tpp.clickOnCompetitorViewButton();


            expectedTitleCVPopUP = prop.getProperty("expectedTitleCVPopUP");
            expectedSubtitleCVPopUp = prop.getProperty("expectedSubtitleCVPopUp");
            competitorListCV = prop.getProperty("competitorListCV");
            departmentCV= prop.getProperty("departmentCV");

            cvWrongCompany = prop.getProperty("cvWrongCompany");

            infoCardContent = prop.getProperty("infoCardContent");
            cvTalentFlowURL = prop.getProperty("cvTalentFlowURL");
            cvCourseDistributionURL = prop.getProperty("cvCourseDistributionURL");

            listOfContent = prop.getProperty("listOfContent");
            listOfDepartment = prop.getProperty("listOfDepartment");
            listOfContent2 = prop.getProperty("listOfContent2");

            departmentFAQ = prop.getProperty("departmentFAQ");

            expectedSubsidiary1 = prop.getProperty("expectedSubsidiary1");
            expectedSubsidiary2 = prop.getProperty("expectedSubsidiary2");

            expectedDepartment1 = prop.getProperty("expectedDepartment1");
            listOfDepartmentNaukri = prop.getProperty("listOfDepartmentNaukri");

            listOfSubsidiaries = prop.getProperty("listOfSubsidiaries");
            listOfCompetitorsDept1 = prop.getProperty("listOfCompetitorsDept1");
        }
        catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(ITestResult result) throws Exception{
        login.logout();
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

    @Xray(test = "NITM-19727")
    @Test(description = "It will test the default view Competitor View")
    public void TP_CV_PopUpWindowTest(){
        try{
            String actualTitle = tpp.getTitleCVPopUp();
            Assert.assertEquals(actualTitle, expectedTitleCVPopUP, "Competitor view pop up title doesn't match");

            String actualSubTitle = tpp.getCVSubtitlePopUp();
            Assert.assertEquals(actualSubTitle, expectedSubtitleCVPopUp, "Subtitle doesn't match");
        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }
    @Xray(test = "NITM-49904")
    @Test(description = "It will check if the all department are present or not")
    public void TP_CV_DepartmentCheck(){
        try{
            listOfDepartment2 = prop.getProperty("listOfDepartment2");
            boolean res1 = tpp.checkDepartmentLengthLP();
            Assert.assertTrue(res1, "Length doesn't match");

            boolean res2 = tpp.checkDepartmentName(listOfDepartment);
            Assert.assertTrue(res2, "Department doesn't match doesn't match");


       }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-49905")
    @Test(description = "It will check if the typed company all the initials are present or not")
    public void TP_CV_CheckValidCompanyInTheDropDown(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);

            boolean res1 = tpp.checkAllTheCompanyInitialsLetterPresent();
            Assert.assertTrue(res1, "InValid company are showing up");


       }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "")
    @Test(description = "It will check all the companies are present in the homepage as well as in the subsection of TalentFLow")
    public void TP_CV_TalentFlowListCheckToFrom(){
        try{
            //done
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
            boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
            Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");


            List<List<String>> list1 = tpp.getHomePageCompanyToFrom();

            //UBA

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailButtonTF();


            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


                  ubaEventWriter.verifyUBAEvents(data, "UBA\\usagePulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            List<List<String>> list2 = tpp.getSubsectionCompanyToFrom();

            boolean res = tpp.checkListEquals(list2,list1);
            Assert.assertTrue(res, "List are not equal");



       }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }



    @Xray(test = "NITM-19729")
    @Test(description = "It will add the department and the companies and check if not present in the Competitors list")
    public void TP_CV_AddCompetitorsTest(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);

            boolean res = tpp.checkCompetitorsInTheList(competitorListCV);
            Assert.assertTrue(res, "Competitor are not visible");

            //UBA
            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnSubmitButtonPopUp();
            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


                  ubaEventWriter.verifyUBAEvents(data, "UBA\\CVPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");

        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }




    @Xray(test = "NITM-49869")
    @Test(description = "It will check and type the wrong company if it is showing not found or not")
    public void TP_CV_WrongCompanyTest(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            boolean res = tpp.checkWrongSkill(cvWrongCompany);
            Assert.assertTrue(res, "Wrong skill is selectable");
        }catch (Exception e)
        {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }

    }
    @Xray(test = "NITM-19730")
    @Test(description = "It will check modify button of Competitor View")
    public void TP_CV_ModifyButtonFunctionality(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            boolean res1 = tpp.checkCompetitorsInTheList(competitorListCV);
            Assert.assertTrue(res1, "Competitor are not visible");

            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");


            boolean res = tpp.checkModifyButton();

            Assert.assertTrue(res, "Modify button is not working properly");

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-49870")
    @Test(description = "It will check InfoCard of CV")
    public void TP_CV_InfoCardCheck(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");


            boolean res1 = tpp.infoCardLengthCheck();
            Assert.assertTrue(res1, "Info Card Length doesn't match");

            boolean res2 = tpp.infoCardContentCheck(infoCardContent);
            Assert.assertTrue(res2, "Content doesn't match");



        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test = "NITM-20044")
    @Test(description = "It will check Talent Flow Widget View Details test")
    public void TP_CV_TalentFlowViewDetailsTest(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");



            tpp.clickOnViewDetailButtonTF();

            generic.assertHasURL(page, cvTalentFlowURL);

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-20033")
    @Test(description = "It will check Course Distribution View Details button")
    public void TP_CV_CourseDistributionViewDetailsButton(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");

            //UBA

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnViewDetailButtonCD();
            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();


                  ubaEventWriter.verifyUBAEvents(data, "UBA\\CVPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
            generic.assertHasURL(page, cvCourseDistributionURL);
        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-49871")
    @Test(description = "It will check Talent Flow Widget")
    public void TP_CV_TalentFlowWidget(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");




            boolean res3 = tpp.talentFlowTitle();
            Assert.assertTrue(res3, "Title doesn't matched of Talent Flow");


            boolean res1 = tpp.talentFlowContentCheck();
            Assert.assertTrue(res1, "Contents doesn't matched of Talent Flow");




        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }


    @Xray(test = "NITM-49906")
    @Test(description = "It will check Median CTC Widget check")
    public void TP_CV_MedianCTCWidgetCheck(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");


            boolean res1 = tpp.isMedianCTCTitleVisible();
            Assert.assertTrue(res1, "Median CTC widget is not visible");

            boolean res2 = tpp.checkContentOfCTC(listOfContent);
            Assert.assertTrue(res2, "Subtitles doesn't matched of Median CTC widget");




       }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }





    @Xray(test = "NITM-49872")
    @Test(description = "It will check Course distribution Widget")
    public void TP_CV_CourseDistributionWidget(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");


            boolean res = tpp.checkCourseDistributionLength();
            Assert.assertTrue(res, "Length doesn't match");

        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }


    @Xray(test = "NITM-20680")
    @Test(description = "It will check left pane button of Talent FLow")
    public void TP_CV_LeftPaneButtonTF(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
    Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");

            //UBA

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneOption("1");

            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();

                  ubaEventWriter.verifyUBAEvents(data, "UBA\\CVPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, cvTalentFlowURL);
        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-20681")
    @Test(description = "It will check left pane button of farea")
    public void TP_CV_LeftPaneButtonFarea(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
                boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
            Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");

            //UBA

            network.setPage(page);
            network.startUBARecorder();

            tpp.clickOnLeftPaneOption("2");
            try{
                network.stopUBARecorder();

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();

                  ubaEventWriter.verifyUBAEvents(data, "UBA\\CVPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }

            generic.assertHasURL(page, cvCourseDistributionURL);
        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @Xray(test = "NITM-49907")
    @Test(description = "It will check Experience Distribution widget")
    public void TP_CV_CheckExperienceDistributionWidget(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
            boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
            Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");

            boolean res1 = tpp.checkExpDistributionCheck();
            Assert.assertTrue(res1, "Exp. Distribution title is not visible");

            boolean res2 = tpp.expDistributionSubtitleCheck(listOfContent2);
            Assert.assertTrue(res2, "Subtitle do not match");
       }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }


    @Xray(test = "NITM-49908")
    @Test(description = "It will check Premier Institute Widget")
    public void TP_CV_PremierInstituteWidget(){

        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();
            boolean competitorViewHomepageCheck = tpp.talentFlowTitle();
            Assert.assertTrue(competitorViewHomepageCheck, "Page doesn't land in the homepage");


            boolean res1 = tpp.checkPremierInstituteTitleVisible();
            Assert.assertTrue(res1, "PremierInstitute title is not visible");

            boolean res2 = tpp.checkPremierInstituteSubtitleVisible();
            Assert.assertTrue(res2, "PremierInstitute Subtitle is not visible");


       }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // FAQ Test cases
    @Xray(test = "NITM-53903")
    @Test(description = "It verifies ? help button and tooltip visibility in Competitor View.")
    public void TS_CV_TC_05_FAQ_verifyHelpButtonAndTooltipCompetitorView(){
        try {
            tpp.selectIndustryInPopUp(departmentFAQ);
            tpp.clickOnSubmitButtonPopUp();

            // verify help button in all reports page
            boolean helpButtonVisibleAllReportsPage = tpp.checkHelpBtnVisibility();
            Assert.assertTrue(helpButtonVisibleAllReportsPage, "Help button not visible in all reports page.");
            System.out.println("--- help button visible in all reports page ---");
            String actualHelpButtonTooltipContent = tpp.getFaqHelpBtnTooltipContent();
            Assert.assertEquals(actualHelpButtonTooltipContent, prop.getProperty("expectedHelpButtonTooltipContent"),
                    "Help button tooltip content doesn't match.");
            System.out.println("--- Help button tooltip verified ---");

            tpp.clickOnLeftPaneOption("1");

            // verify help button in talent flow dashboard
            boolean helpButtonVisibleTalentFlow = tpp.checkHelpBtnVisibility();
            Assert.assertTrue(helpButtonVisibleTalentFlow, "Help button not visible in Talent Flow dashboard.");
            System.out.println("--- help button visible in Talent Flow dashboard ---");
            String actualHelpButtonTooltipContentComponent = tpp.getFaqHelpBtnTooltipContent();
            Assert.assertEquals(actualHelpButtonTooltipContentComponent, prop.getProperty("expectedHelpButtonTooltipContent"),
                    "Help button tooltip content in component doesn't match.");
            System.out.println("--- Help button tooltip verified in component ---");

            network.setPage(page);
            network.startUBARecorder();
            generic.click(page, TalentViewPage.faqHelpBtn);
            generic.waitForTimeout(page, 1000);
            network.stopUBARecorder();

            try{

                JSONObject data = NetworkListener.getEventData();
                System.out.println("UBA data---------->  " + data);


                UbaEventWriter ubaEventWriter = new UbaEventWriter();

                ubaEventWriter.verifyUBAEvents(data, "UBA\\CVPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53768")
    @Test(description = "It checks FAQ section accessibility with ? help button from Competitor View.")
    public void TS_CV_TC_07_FAQ_checkFAQAccessibilityCompetitorView(){
        try {
            tpp.selectIndustryInPopUp(departmentFAQ);
            tpp.clickOnSubmitButtonPopUp();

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

                ubaEventWriter.verifyUBAEvents(data, "UBA\\CVPulse.xls", tpp.getCurrentFunctionName(), false).assertAll();

            } catch (Exception e) {
                Assert.fail("UBA validation failed for testcase: " + tpp.getCurrentFunctionName() + " with error: " + e.getMessage());
            }
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // Competitor-Only View Test Cases

    @Test(description = "It will test the competitor-only default view in Competitor View")
    public void TP_COV_CV_PopupDefaultFlowTest(){
        try{
            String actualTitle = tpp.getTitleCVPopUp();
            Assert.assertEquals(actualTitle, expectedTitleCVPopUP, "Competitor-only view pop up title doesn't match");

            String actualSubTitle = tpp.getCOVSubtitlePopup();
            Assert.assertEquals(actualSubTitle, prop.getProperty("expectedSubtitleCOVPopUp"), "Competitor-only view subtitle doesn't match");
        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "It will check if the all department are present or not")
    public void TP_COV_CV_DepartmentCheck(){
        try{
            listOfDepartment2 = prop.getProperty("listOfDepartment2");
            tpp.addCompetitorsInTheList("Amazon");

            boolean res1 = tpp.checkDepartmentLengthLP();
            Assert.assertTrue(res1, "Length doesn't match");

            boolean res2 = tpp.checkDepartmentName(listOfDepartment);
            Assert.assertTrue(res2, "Department doesn't match doesn't match");
        }catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // Conglomerate Dropdown (Subsidiary View) Test cases
    @Xray(test = "NITM-54352")
    @Test(description = "It verifies the default flow of subsidiary view")
    public void TP_SV_CV_defaultSubsidiaryViewTest(){
        try {
            String actualSVHeader = tpp.getTitleCVPopUp();
            Assert.assertEquals(actualSVHeader, expectedTitleCVPopUP, "Main header doesn't match.");

            String actualSubsidiaryLabel = tpp.getSubsidiaryLabel();
            Assert.assertEquals(actualSubsidiaryLabel, prop.getProperty("expectedSubsidiaryLabel"), "Subsidiary label doesn't match.");

            boolean res1 = tpp.checkSubsidiaryName(listOfSubsidiaries);
            Assert.assertTrue(res1, "Subsidiary doesn't match");

            tpp.selectSubsidiaryInPopup(expectedSubsidiary1);

            String actualDepartmentLabel = tpp.getCVSubtitlePopUp();
            Assert.assertEquals(actualDepartmentLabel, expectedSubtitleCVPopUp, "Department label doesn't match.");

            boolean res2 = tpp.checkDepartmentName(listOfDepartmentNaukri);
            Assert.assertTrue(res2, "Department doesn't match");

            tpp.selectIndustryInPopUp(expectedDepartment1);

            String actualCompetitorsLabel = tpp.getCompetitorsLabel();
            Assert.assertEquals(actualCompetitorsLabel, prop.getProperty("expectedSubtitleCOVPopUp"), "Competitors label doesn't match.");

            boolean res3 = tpp.checkCompetitorsInTheList(listOfCompetitorsDept1);
            Assert.assertTrue(res3, "Competitors doesn't match in prefilled list");

            tpp.clickOnSubmitButtonPopUp();

            String actualSubsidiaryDeptTitle = tpp.getSubsidiaryDepartmentTitle();
            Assert.assertEquals(actualSubsidiaryDeptTitle, prop.getProperty("expectedSVTitle"), "Header text doesn't match.");

            boolean isValidCompetitorList = tpp.checkCompetitorsVisibleOnInsightsPage(listOfCompetitorsDept1);
            Assert.assertTrue(isValidCompetitorList, "Competitors doesn't match on insights page");

            System.out.println("--- Default Subsidiary View verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // It validates subsidiary API data with UI
    @Xray(test = "NITM-54353")
    @Test(description = "It verifies the subsidiary flow with an invalid subsidiary")
    public void TP_SV_CV_invalidSubsidiaryPopUpTest(){
        try{
            // Subsidiary API data validation
            Assert.assertTrue(isValidSubsidiaryData, "Subsidiary API data doesn't match with FED.");
            System.out.println("--- Subsidiary API data validated ---");

            boolean isNotFoundErrorVisible = tpp.checkInvalidSubsidiaryInPopup(prop.getProperty("invalidSubsidiary"));
            Assert.assertTrue(isNotFoundErrorVisible, "Invalid subsidiary visible in dropdown.");
            System.out.println("--- Not Found message visible ---");

            boolean isDepartmentDropdownHidden = tpp.checkDepartmentDropdownHidden();
            Assert.assertTrue(isDepartmentDropdownHidden, "Department dropdown is visible");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    // It validates department API data with UI
    @Xray(test = "NITM-54354")
    @Test(description = "It verifies the subsidiary flow with an invalid department")
    public void TP_SV_CV_invalidDepartmentPopUpTest(){
        try{
            // Subsidiary API data validation
            Assert.assertTrue(isValidSubsidiaryData, "Subsidiary API data doesn't match with FED.");
            System.out.println("--- Subsidiary API data validated ---");

            boolean isNotFoundErrorVisible = tpp.checkInvalidSubsidiaryInPopup(prop.getProperty("invalidSubsidiary"));
            Assert.assertTrue(isNotFoundErrorVisible, "Invalid subsidiary visible in dropdown.");
            System.out.println("--- Not Found message visible ---");

            boolean isDepartmentDropdownHidden = tpp.checkDepartmentDropdownHidden();
            Assert.assertTrue(isDepartmentDropdownHidden, "Department dropdown is visible");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}
