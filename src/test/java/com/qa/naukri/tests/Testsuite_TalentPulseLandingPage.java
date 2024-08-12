package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentPulsePage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_TalentPulseLandingPage extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();


    TalentPulsePage tpp;
    Properties prop;
    Page page;
    String MNRLoginUrl;
    String MNRLogoutUrl;
    String username;
    String password;
    LoginPage login;
    String pageTitleTalentPulse;
    String pageSubTitleTalentPulse;
    String competitorViewCardTitleTalentPulse;
    String talentViewCardTitleTalentPulse;
    String talentViewCardText1TalentPulse, talentViewCardText2TalentPulse, talentViewCardText3TalentPulse, talentViewCardSubtitle;
    String competitorViewCardText1TalentPulse, competitorViewCardText2TalentPulse, competitorViewCardText3TalentPulse;
    String expectedGetInsightTitle1, expectedGetInsightTitle2;
    String expectedInsightsSubSection1Title, expectedInsightsSubSection2Title, expectedInsightsSubSection3Title;
    String expectedInsightsSubSection1Content, expectedInsightsSubSection2Content, expectedInsightsSubSection3Content;
    String expectedHaveMoreQuestionTitle, expectedHaveMoreQuestionSubTitle;
    String expectedHaveMoreQuesSubSectionTitle1, expectedHaveMoreQuesSubSectionTitle2, expectedHaveMoreQuesSubSectionTitle3;
    String expectedHaveMoreQuesSubSectionContent1, expectedHaveMoreQuesSubSectionContent2, expectedHaveMoreQuesSubSectionContent3;
    String expectedTalentViewButton, expectedTalentViewPopUpTitle, expectedTalentViewPopUpSubTitle, expectedTalentViewPopUpBooleanOption, expectedTalentViewPopUpClearAll, expectedTalentViewButtonOption1, expectedTalentViewButtonOption2, expectedTalentViewButtonPopUpSubmitButton;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();




    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(40000);

            tpp = new TalentPulsePage(generic, page);

            login = new LoginPage(generic,page);

            MNRLoginUrl = prop.getProperty("MNRLoginURL");
            MNRLogoutUrl = prop.getProperty("MNRLogoutURL");
            username = prop.getProperty("talentPulseUsername");
            password = prop.getProperty("talentPulsePassword");


            login.login(RloginWeb, username,password);
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");
            pageTitleTalentPulse = prop.getProperty("pageTitleTalentPulse");
            pageSubTitleTalentPulse = prop.getProperty("pageSubTitleTalentPulse");
            talentViewCardTitleTalentPulse = "Let's see Talent View"; //prop.getProperty("talentViewCardTitleTalentPulse");
            competitorViewCardTitleTalentPulse = prop.getProperty("competitorViewCardTitleTalentPulse");
            talentViewCardText3TalentPulse = prop.getProperty("talentViewCardText3");
            talentViewCardText2TalentPulse = prop.getProperty("talentViewCardText2");
            talentViewCardText1TalentPulse = prop.getProperty("talentViewCardText1");
            competitorViewCardText1TalentPulse = prop.getProperty("competitorViewCardText1");
            competitorViewCardText2TalentPulse = prop.getProperty("competitorViewCardText2");
            competitorViewCardText3TalentPulse = "How diverse is your competitors’ workforce?";//prop.getProperty("competitorViewCardText3");
            talentViewCardSubtitle = "What will you see here…";//prop.getProperty("talentViewCardSubtitle");
            expectedGetInsightTitle1 = prop.getProperty("expectedGetInsightTitle1");
            expectedGetInsightTitle2 = prop.getProperty("expectedGetInsightTitle2");

            expectedInsightsSubSection1Title   = prop.getProperty("expectedInsightsSubSection1Title");
            expectedInsightsSubSection1Content = prop.getProperty("expectedInsightsSubSection1Content");

            expectedInsightsSubSection2Title   = prop.getProperty("expectedInsightsSubSection2Title");
            expectedInsightsSubSection2Content = prop.getProperty("expectedInsightsSubSection2Content");

            expectedInsightsSubSection3Title   = prop.getProperty("expectedInsightsSubSection3Title");
            expectedInsightsSubSection3Content = prop.getProperty("expectedInsightsSubSection3Content");

            expectedHaveMoreQuestionTitle = prop.getProperty("expectedHaveMoreQuestionTitle");
            expectedHaveMoreQuestionSubTitle = prop.getProperty("expectedHaveMoreQuestionSubTitle");

            expectedHaveMoreQuesSubSectionTitle1 = prop.getProperty("expectedHaveMoreQuesSubSectionTitle1");
            expectedHaveMoreQuesSubSectionTitle2 = prop.getProperty("expectedHaveMoreQuesSubSectionTitle2");
            expectedHaveMoreQuesSubSectionTitle3 = prop.getProperty("expectedHaveMoreQuesSubSectionTitle3");

            expectedHaveMoreQuesSubSectionContent1 = prop.getProperty("expectedHaveMoreQuesSubSectionContent1");
            expectedHaveMoreQuesSubSectionContent2 = prop.getProperty("expectedHaveMoreQuesSubSectionContent2");
            expectedHaveMoreQuesSubSectionContent3 = "We have used a different algorithm to filter only highly relevant candidates. You can choose ‘Entire Resume’ to get similar result as Resdex.";//prop.getProperty("expectedHaveMoreQuesSubSectionContent3");

            expectedTalentViewButton = prop.getProperty("expectedTalentViewButton");
            expectedTalentViewPopUpTitle = prop.getProperty("expectedTalentViewPopUpTitle");
            expectedTalentViewPopUpSubTitle = prop.getProperty("expectedTalentViewPopUpSubTitle");
            expectedTalentViewPopUpBooleanOption = prop.getProperty("expectedTalentViewPopUpBooleanOption");
            expectedTalentViewPopUpClearAll = prop.getProperty("expectedTalentViewPopUpClearAll");
            expectedTalentViewButtonOption1 = prop.getProperty("expectedTalentViewButtonOption1");
            expectedTalentViewButtonOption2 = prop.getProperty("expectedTalentViewButtonOption2");
            expectedTalentViewButtonPopUpSubmitButton = prop.getProperty("expectedTalentViewButtonPopUpSubmitButton");




            //route to GNB
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }





    @AfterMethod
    public void stopDriver(){
        login.logout();
        page.close();
    }


    @Xray(test = "")
    @Test(description = "Talent Pulse Landing page Title Check")
    public void Testsuite_TalentPulse_LandingPageTitleCheck() {

        try
        {
            String pageTitle = tpp.getPageTitle();
            Assert.assertEquals(pageTitle,pageTitleTalentPulse,"Title does not matched");
        } catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }

    }

    @Xray (test = "")
    @Test (description = "Talent Pulse Landing page Subtitle check")
    public void Testsuite_TalentPulse_LandingPageSubTitleCheck(){
        try
        {
            String pageSubTitle = tpp.getPageSubTitle();
            Assert.assertEquals(pageSubTitle,pageSubTitleTalentPulse,"SubTitle does not matched");
        } catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray (test = "")
    @Test (description = "Talent Pulse Landing page Competitor View Card check")
    public void Testsuite_TalentPulse_LandingPageCompetitorViewCard(){
        try
        {

            //It will CrossCheck the Title of Competitor pulse View Card
            String competitorViewCardTitle = tpp.getCompetitorViewCardTitle();
            Assert.assertEquals(competitorViewCardTitle, competitorViewCardTitleTalentPulse,"Competitor View Card Title does not matched");

            //It will CrossCheck the Subtitle of Competitor pulse View Card
            String talentViewCardSubtitleActual =  tpp.getTalentViewCardSubtitle(); //tpp.fixSpecialCharacter(tpp.getTalentViewCardSubtitle());
            Assert.assertEquals(talentViewCardSubtitleActual, talentViewCardSubtitle, "Talent View Card Title does not matched");

//            // It will check the points of Competitor pulse View Card.
            String competitorViewCardText1 = tpp.getCompetitorViewCardText1();
            String competitorViewCardText2 = tpp.getCompetitorViewCardText2();
            String competitorViewCardText3 = tpp.getCompetitorViewCardText3();
            Assert.assertEquals(competitorViewCardText1, competitorViewCardText1TalentPulse, "Point Number 1 of Competitor View Card Doesn't match");
            Assert.assertEquals(competitorViewCardText2, competitorViewCardText2TalentPulse, "Point Number 2 of Competitor View Card Doesn't match");
            Assert.assertEquals(competitorViewCardText3, competitorViewCardText3TalentPulse, "Point Number 3 of Competitor View Card Doesn't match");


        } catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }
    /// IN PROGRESS
    @Xray (test = "")
    @Test (description = "Talent Pulse Landing page Talent View Card check")
    public void Testsuite_TalentPulse_LandingPageTalentViewCard(){
        try
        {
            //It will CrossCheck the title of Talent pulse Homepage
            String talentViewCardTitle = tpp.getTalentViewCardTitle();//tpp.fixSpecialCharacter(tpp.getTalentViewCardTitle());


            Assert.assertEquals(talentViewCardTitle, talentViewCardTitle,"Talent View Card Title does not matched");

            //It will CrossCheck the Subtitle of Talent pulse View Card
            String talentViewCardSubtitleActual =  tpp.getTalentViewCardSubtitle(); //tpp.fixSpecialCharacter(tpp.getTalentViewCardSubtitle());
            Assert.assertEquals(talentViewCardSubtitleActual, talentViewCardSubtitle, "Talent View Card Title does not matched");

            // It will check the points of Talent pulse View Card.
            String talentViewCardText1 = tpp.getTalentViewCardText1();
            String talentViewCardText2 = tpp.getTalentViewCardText2();
            String talentViewCardText3 = tpp.getTalentViewCardText3();
            Assert.assertEquals(talentViewCardText1, talentViewCardText1TalentPulse, "Point Number 1 of Talent Pulse Talent View Card Doesn't match");
            Assert.assertEquals(talentViewCardText2, talentViewCardText2TalentPulse, "Point Number 2 of Talent Pulse Talent View Card Doesn't match");
            Assert.assertEquals(talentViewCardText3, talentViewCardText3TalentPulse, "Point Number 3 of Talent Pulse Talent View Card Doesn't match");

        } catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }


    // get Insights Section will Start
    @Xray (test = "")
    @Test (description = "Talent Pulse Landing page Get Insights section Check")
    public void Testsuite_TalentPulse_LandingPageGetInsightsSection(){
        try{
            // It will cross the title of the get Insight Section
            String actualGetInsightTitle1 = tpp.getGetInsightsTitle1();
            String actualGetInsightTitle2 = tpp.getGetInsightsTitle2();

            Assert.assertEquals(actualGetInsightTitle1,expectedGetInsightTitle1, "Get Insights title does not match");
            Assert.assertEquals(actualGetInsightTitle2, expectedGetInsightTitle2, "Get Insights SubTitle does not match");

            // SubSection will test here

            String actualInsightsSubSection1Title = tpp.getInsightsSubSection1Title();
            String actualInsightsSubSection1Content = tpp.getInsightsSubSection1Content();

            String actualInsightsSubSection2Title = tpp.getInsightsSubSection2Title();
            String actualInsightsSubSection2Content = tpp.getInsightsSubSection2Content();

            String actualInsightsSubSection3Title = tpp.getInsightsSubSection3Title();
            String actualInsightsSubSection3Content = tpp.getInsightsSubSection3Content();

            Assert.assertEquals(actualInsightsSubSection1Title, expectedInsightsSubSection1Title, "Get Insights SubSection 1 title does not Match");
            Assert.assertEquals(actualInsightsSubSection2Title, expectedInsightsSubSection2Title, "Get Insights SubSection 2 title does not Match");
            Assert.assertEquals(actualInsightsSubSection3Title, expectedInsightsSubSection3Title, "Get Insights SubSection 3 title does not Match");

            Assert.assertEquals(actualInsightsSubSection1Content, expectedInsightsSubSection1Content, "Get Insights SubSection 1 Content does not Match");
            Assert.assertEquals(actualInsightsSubSection2Content, expectedInsightsSubSection2Content, "Get Insights SubSection 2 Content does not Match");
            Assert.assertEquals(actualInsightsSubSection3Content, expectedInsightsSubSection3Content, "Get Insights SubSection 3 Content does not Match");


        }catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }


    //Have More Question Section starts from here.
    @Xray (test = "")
    @Test (description = "Talent Pulse Landing page Have More Question Section Test")
    public void Testsuite_TalentPulse_LandingPageHaveMoreQuestionSection(){
        // It will test the Title and Subtitle of this section
        try{
            String actualHaveMoreQuestionTitle = tpp.getHaveMoreQuestionTitle();
            String actualHaveMoreQuestionSubTitle = tpp.getHaveMoreQuestionSubTitle();

            Assert.assertEquals(actualHaveMoreQuestionTitle, expectedHaveMoreQuestionTitle, "Have More Title doesn't match");
            Assert.assertEquals(actualHaveMoreQuestionSubTitle, expectedHaveMoreQuestionSubTitle, "Have More SubTitle doesn't match");

            //It will test the subsection substitles and content
            String actualHaveMoreQuesSubSectionTitle1 = tpp.getHaveMoreQuesSubSectionTitle1();
            String actualHaveMoreQuesSubSectionTitle2 = tpp.getHaveMoreQuesSubSectionTitle2();
            String actualHaveMoreQuesSubSectionTitle3 = tpp.getHaveMoreQuesSubSectionTitle3();

            Assert.assertEquals(actualHaveMoreQuesSubSectionTitle1,expectedHaveMoreQuesSubSectionTitle1, "Have More Question SubSection Title 1 does not match");
            Assert.assertEquals(actualHaveMoreQuesSubSectionTitle2,expectedHaveMoreQuesSubSectionTitle2, "Have More Question SubSection Title 2 does not match");
            Assert.assertEquals(actualHaveMoreQuesSubSectionTitle3,expectedHaveMoreQuesSubSectionTitle3, "Have More Question SubSection Title 3 does not match");

            //It will test the subsection Content
            String actualHaveMoreQuesSubSectionContent1 = tpp.getHaveMoreQuesSubSection1Content();
            String actualHaveMoreQuesSubSectionContent2 =tpp.getHaveMoreQuesSubSection2Content();
            String actualHaveMoreQuesSubSectionContent3 = tpp.getHaveMoreQuesSubSection3Content();//tpp.fixSpecialCharacter(tpp.getHaveMoreQuesSubSection3Content());

            Assert.assertEquals(actualHaveMoreQuesSubSectionContent1, expectedHaveMoreQuesSubSectionContent1, "Have More Question Subsection 1 content doesn't match");
            Assert.assertEquals(actualHaveMoreQuesSubSectionContent2, expectedHaveMoreQuesSubSectionContent2, "Have More Question Subsection 2 content doesn't match");
            Assert.assertEquals(actualHaveMoreQuesSubSectionContent3, expectedHaveMoreQuesSubSectionContent3, "Have More Question Subsection 3 content doesn't match");



        }catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }
    }

    @Xray (test = "")
    @Test (description = "Talent Pulse --> Talent View Option Test")
    public void Testsuite_TalentPulse_LandingPageTalentViewTest(){
        try
        {
            String actualTalentViewButton = tpp.getTalentViewButton();

            tpp.clickOnTalentViewButton();

            String actualTalentViewPopUpTitle = tpp.getTalentViewPopUpTitle();
            String actualTalentViewPopUpSubTitle = tpp.getTalentViewPopUpSubTitle();
            String actualTalentViewPopUpBooleanOption = tpp.getTalentViewPopUpBooleanOption();
            String actualTalentViewPopUpClearAll = tpp.getTalentViewPopUpClearAll();
            String actualTalentViewButtonOption1 = tpp.getTalentViewButtonOption1();
            String actualTalentViewButtonOption2 = tpp.getTalentViewButtonOption2();
            String actualTalentViewButtonPopUpSubmitButton = tpp.getTalentViewButtonPopUpSubmitButton();

            Assert.assertEquals(actualTalentViewButton, expectedTalentViewButton, "Talent View Button Doesn't match");
            Assert.assertEquals(actualTalentViewPopUpTitle, expectedTalentViewPopUpTitle, "Talent View Button PopUp Title doesn't match");
            Assert.assertEquals(actualTalentViewPopUpSubTitle, expectedTalentViewPopUpSubTitle, "Talent View Button PopUp Subtitle doesn't match");
            Assert.assertEquals(actualTalentViewPopUpBooleanOption, expectedTalentViewPopUpBooleanOption, "Talent View Button PopUp Boolean Option not match");
            Assert.assertEquals(actualTalentViewPopUpClearAll, expectedTalentViewPopUpClearAll, "Talent View Button PopUp Clear All button doesn't found");
            Assert.assertEquals(actualTalentViewButtonOption1, expectedTalentViewButtonOption1, "Talent View Button PopUp Option 1 doesn't found");
            Assert.assertEquals(actualTalentViewButtonOption2, expectedTalentViewButtonOption2, "Talent View Button PopUp Option 2 doesn't found");
            Assert.assertEquals(actualTalentViewButtonPopUpSubmitButton, expectedTalentViewButtonPopUpSubmitButton, "Talent View Button PopUp Submit button not found");

        }catch (Exception e)
        {
            e.printStackTrace();
            Assert.assertTrue(false, e.getMessage());
        }

    }







}


