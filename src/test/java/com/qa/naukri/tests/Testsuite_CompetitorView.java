package com.qa.naukri.tests;

import com.qa.naukri.base.Base;
import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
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



        }
        catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(){
        login.logout();
        page.close();
    }

    @Xray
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

    @Xray
    @Test(description = "It will add the department and the companies if not present in the Choose Competitors list")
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


    @Xray
    @Test(description = "It will check and type the wrong skill if it is showing not found or not")
    public void Testsuite_TalentPulse_CompetitorViewWrongSkillTest(){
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











}
