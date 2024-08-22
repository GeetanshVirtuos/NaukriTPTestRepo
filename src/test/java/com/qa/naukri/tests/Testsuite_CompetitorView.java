package com.qa.naukri.tests;

import com.qa.naukri.base.Base;
import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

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


    String expectedTitleCVPopUP, expectedSubtitleCVPopUp;
    String competitorListCV, departmentCV, cvWrongCompany;

    String infoCardContent;
    String cvTalentFlowURL, cvCourseDistributionURL;
    String listOfContent;




    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.valueOf(prop.getProperty("setDefaultTimeOut")));

            tpp = new CompetitorView(generic, page);

            login = new LoginPage(generic, page);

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



        }
        catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(){
        login.logout();
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }

    @Xray(test = "NITM-19727")
    @Test(description = "It will test the default view Competitor View")
    public void Testsuite_TalentPulse_CompetitorViewPopUpWindowTest(){
        try{
            String actualTitle = tpp.getTitleCVPopUp();
            Assert.assertEquals(actualTitle, expectedTitleCVPopUP, "Titles doesn't match");

            String actualSubTitle = tpp.getCVSubtitlePopUp();
            Assert.assertEquals(actualSubTitle, expectedSubtitleCVPopUp, "Subtitle doesn't match");
        }catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }

    }

    @Xray(test = "NITM-19729")
    @Test(description = "It will add the department and the companies if not present in the Choose in theCompetitors list")
    public void Testsuite_TalentPulse_CompetitorViewAddCompetitorsTest(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);

            boolean res = tpp.checkCompetitorsInTheList(competitorListCV);
            Assert.assertTrue(res, "Competitor are not visible");

            tpp.clickOnSubmitButtonPopUp();
        }catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }

    }



    @Xray(test = "NITM-49869")
    @Test(description = "It will check and type the wrong company if it is showing not found or not")
    public void Testsuite_TalentPulse_CompetitorViewWrongCompanyTest(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            boolean res = tpp.checkWrongSkill(cvWrongCompany);
            Assert.assertTrue(res, "Wrong skill is selectable");
        }catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }

    }
    @Xray(test = "NITM-19730")
    @Test(description = "It will check modify button of Competitor View")
    public void Testsuite_TalentPulse_CompetitorViewModifyButtonFunctionality(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            boolean res1 = tpp.checkCompetitorsInTheList(competitorListCV);
            Assert.assertTrue(res1, "Competitor are not visible");

            tpp.clickOnSubmitButtonPopUp();

            boolean res = tpp.checkModifyButton();

            Assert.assertTrue(res, "Modify button is not working properly");

        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray(test = "NITM-49870")
    @Test(description = "It will check InfoCard of CV")
    public void Testsuite_TalentPulse_CompetitorViewInfoCardCheck(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            boolean res1 = tpp.infoCardLengthCheck();
            Assert.assertTrue(res1, "Info Card Length doesn't match");

            boolean res2 = tpp.infoCardContentCheck(infoCardContent);
            Assert.assertTrue(res2, "Content doesn't match");



        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }
    @Xray(test = "NITM-20044")
    @Test(description = "It will check Talent Flow Widget View Details test")
    public void Testsuite_TalentPulse_CompetitorViewTalentFlowViewDetailsTest(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            tpp.clickOnViewDetailButtonTF();

            generic.assertHasURL(page, cvTalentFlowURL);

        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray(test = "NITM-20033")
    @Test(description = "It will check Course Distribution View Details button")
    public void Testsuite_TalentPulse_CompetitorViewCourseDistributionViewDetailsButton(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            tpp.clickOnViewDetailButtonCD();
            generic.assertHasURL(page, cvCourseDistributionURL);
        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray(test = "NITM-49871")
    @Test(description = "It will check Talent Flow Widget")
    public void Testsuite_TalentPulse_CompetitorViewTalentFlowWidget(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            boolean res = tpp.talentFlowContentCheck();
            Assert.assertTrue(res, "Contents doesn't matched of Talent Flow");

            boolean res2 = tpp.checkContentOfCTC(listOfContent);
            Assert.assertTrue(res2, "Subtitles doesn't matched of Talent Flow");


        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray(test = "NITM-49872")
    @Test(description = "It will check Course distribution Widget")
    public void Testsuite_TalentPulse_CompetitorViewCourseDistributionWidget(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            boolean res = tpp.checkCourseDistributionLength();
            Assert.assertTrue(res, "Length doesn't match");

        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray(test = "NITM-20680")
    @Test(description = "It will check left pane button of Talent FLow")
    public void Testsuite_TalentPulse_CompetitorViewLeftPaneButtonTF(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            tpp.clickOnLeftPaneOption("1");
            generic.assertHasURL(page, cvTalentFlowURL);
        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray(test = "NITM-20681")
    @Test(description = "It will check left pane button of farea")
    public void Testsuite_TalentPulse_CompetitorViewLeftPaneButtonFarea(){
        try{
            tpp.selectIndustryInPopUp(departmentCV);
            tpp.addCompetitorsInTheList(competitorListCV);
            tpp.clickOnSubmitButtonPopUp();

            tpp.clickOnLeftPaneOption("2");
            generic.assertHasURL(page, cvCourseDistributionURL);
        }catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }










}
