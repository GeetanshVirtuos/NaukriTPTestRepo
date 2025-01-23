package com.qa.naukri.tests;

import com.qa.naukri.base.Base;
import com.microsoft.playwright.Page;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import com.qa.naukri.util.UbaEventWriter;
import com.qa.naukri.xray.Xray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;
import static com.qa.naukri.pages.NetworkListener.payloadList;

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


    String expectedTitleCVPopUP, expectedSubtitleCVPopUp;
    String competitorListCV, departmentCV, cvWrongCompany;

    String infoCardContent;
    String cvTalentFlowURL, cvCourseDistributionURL;
    String listOfContent, listOfDepartment,listOfDepartment2, listOfContent2;




    @BeforeMethod
    public void startMethod() {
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

            login.login(RloginWeb, username,password);
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");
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

            boolean res2 = tpp.checkDepartmentName(listOfDepartment2);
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


}
