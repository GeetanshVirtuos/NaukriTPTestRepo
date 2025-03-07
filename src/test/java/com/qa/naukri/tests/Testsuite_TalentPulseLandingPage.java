package com.qa.naukri.tests;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentPulsePage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


import java.util.List;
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
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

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
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }


    @Xray(test = "NITM-49890")
    @Test(description = "Talent Pulse Landing page Title Check")
    public void Testsuite_TalentPulse_001LandingPageTitleCheck() {

        try
        {
            String pageTitle = tpp.getPageTitle();
            Assert.assertEquals(pageTitle,pageTitleTalentPulse,"Title does not matched");
        } catch (Exception e)
        {

            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
            //Assert.assertTrue(false, e.getMessage());//assert.fail
        }

    }

    @Xray (test = "NITM-49891")
    @Test (description = "Talent Pulse Landing page Subtitle check")
    public void Testsuite_TalentPulse_002LandingPageSubTitleCheck(){
        try
        {
            String pageSubTitle = tpp.getPageSubTitle();
            Assert.assertEquals(pageSubTitle,pageSubTitleTalentPulse,"SubTitle does not matched");
        } catch (Exception e)
        {

            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    @Xray (test = "NITM-49892")
    @Test (description = "Talent Pulse Landing page Competitor View Card check")
    public void Testsuite_TalentPulse_003LandingPageCompetitorViewCard(){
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

            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }
    /// IN PROGRESS
    @Xray (test = "NITM-49893")
    @Test (description = "Talent Pulse Landing page Talent View Card check")
    public void Testsuite_TalentPulse_004LandingPageTalentViewCard(){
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

            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    // get Insights Section will Start
    @Xray (test = "NITM-49894")
    @Test (description = "Talent Pulse Landing page Get Insights section Check")
    public void Testsuite_TalentPulse_005LandingPageGetInsightsSection(){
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

            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    // Update: This section is removed in FAQ story (NIR-45802)
    //Have More Question Section starts from here.
    /* @Xray (test = "NITM-49895")
    @Test (description = "Talent Pulse Landing page Have More Question Section Test")
    public void Testsuite_TalentPulse_006LandingPageHaveMoreQuestionSection(){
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

            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }
    */

    // This section is added in FAQ story in place of Have More Question Section.
    @Xray(test = "NITM-53762")
    @Test(description = "It checks the default view of Talent Pulse Landing Page Frequently Asked Questions section")
    public void TestSuite_TalentPulse_TC_01_FAQ_DefaultViewFAQSection(){
        try{
            String actualFAQSectionTitle = tpp.getFaqSectionTitle();
            Assert.assertEquals(actualFAQSectionTitle, prop.getProperty("expectedFAQSectionTitle"), "FAQ section title doesn't match.");
            System.out.println("--- FAQ section title matched ---");

            boolean allCollapsed = tpp.checkAllFAQsCollapsed();
            Assert.assertTrue(allCollapsed, "all faq's are not collapsed in default view.");
            System.out.println("--- All FAQs are in collapsed state ---");

            boolean allVisible = tpp.checkAllFAQsVisible();
            Assert.assertTrue(allVisible, "all faq questions are not visible in default view.");
            System.out.println("--- All FAQ questions are visible ---");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53764")
    @Test(description = "It checks the content and count of all FAQs in expanded state.")
    public void TestSuite_TalentPulse_TC_02_FAQ_ExpandedViewFAQSection(){
        try {

            int actualFAQCount = tpp.getTotalFAQCount();
            Assert.assertEquals(String.valueOf(actualFAQCount), prop.getProperty("expectedFAQCount"),"FAQ count doesn't match.");
            System.out.println("--- faq count matched ---");

            List<Locator> faqList = tpp.getFaqQuestionsList();
            // expand all faqs
            for (int i = 0; i < faqList.size(); i++) {
                String actualFAQ = generic.getText(faqList.get(i)).trim();
                actualFAQ = actualFAQ.replace("‘","'").replace("’","'");
                Assert.assertEquals(actualFAQ, prop.getProperty("expectedFAQ" + (i+1)).trim(),"faq " + (i+1) + " doesn't match.");
                tpp.getFaqToggleButton(i).click();
            }
            System.out.println("*** All faqs verified. ***");

            List<String> answersList = tpp.getAnswersList();
            for (int i = 0; i < answersList.size(); i++) {
                String actualAnswer = answersList.get(i).trim();
                actualAnswer = actualAnswer.replace("‘","'").replace("’","'");
                Assert.assertEquals(actualAnswer, prop.getProperty("expectedAnswer" + (i+1)).trim(),"Answer " + (i+1) + " doesn't match.");
            }
            System.out.println("*** All answers verified. ***");

        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53765")
    @Test(description = "It checks the expand/collapse functionality of a FAQ")
    public void TestSuite_TalentPulse_TC_03_FAQ_FAQExpandCollapseFunctionality(){
        try {
            String actualExpandedDescription = tpp.verifyExpandedFAQ();
            Assert.assertEquals(actualExpandedDescription, prop.getProperty("expandedFAQDescription"));
            System.out.println("--- Expanded FAQ Description verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53772")
    @Test(description = "It verified ? FAQ help button is hidden on Talent Pulse page.")
    public void TestSuite_TalentPulse_TC_10_FAQ_helpButtonHiddenTalentPulsePage(){
        try {
            boolean isHelpButtonVisible = tpp.checkHelpBtnVisibility();
            Assert.assertFalse(isHelpButtonVisible, "FAQ help button is visible.");
            System.out.println("--- FAQ '?' Help button is hidden on home page ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-53775")
    @Test(description = "It checks FAQ section behaviour on consecutive expansion.")
    public void TestSuite_TalentPulse_TC_12_FAQ_verifyFAQBehaviourOnConsecutiveExpansion(){
        try {
            boolean allFAQsCollapsed = tpp.checkAllFAQsCollapsed();
            Assert.assertTrue(allFAQsCollapsed, "Not in default view.");

            Locator fourthFAQToggleButton = tpp.getFaqToggleButton(4);
            Locator sixthFAQToggleButton = tpp.getFaqToggleButton(6);

            // expand 4th faq
            fourthFAQToggleButton.click();
            System.out.println("--- 4th FAQ expanded ---");

            // expand 6th faq consecutively
            sixthFAQToggleButton.click();
            System.out.println("--- 6th FAQ expanded ---");

            // verify expanding 6th doesn't collapse 4th faq
            boolean isFourthFAQExpanded = generic.getText(fourthFAQToggleButton).equals("+");
            Assert.assertFalse(isFourthFAQExpanded, "4th FAQ is not expanded.");
            System.out.println("--- Expansion behaviour correctly verified ---");
        } catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}


