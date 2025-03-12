package com.qa.naukri.pages;


import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Properties;

public class TalentPulsePage {


    GenericFunctionsLibrary generic;
    Page page;


    public TalentPulsePage(GenericFunctionsLibrary generic, Page page){

        this.generic = generic;
        this.page = page;
        generic.page = page;

    }


    //Locator for Naukri Talent Pulse landing page.
    private final String pageTitle = "//div[@class='page-title']";
    private final String pageSubTitle = "//div[@class='page-subtitle']";
    private final String talentViewCardTitle = "(//div[@class='product-card-title'])[1]";
    private final String competitorViewCardTitle = "(//div[@class='product-card-title'])[2]";
    private final String talentViewCardText1 = "(//div[@class='product-card-feature'])[1]";
    private final String talentViewCardText2 = "(//div[@class='product-card-feature'])[2]";
    private final String talentViewCardText3 = "(//div[@class='product-card-feature'])[3]";
    private final String competitorViewCardText1 = "(//div[@class='product-card-feature'])[4]";
    private final String competitorViewCardText2 = "(//div[@class='product-card-feature'])[5]";
    private final String competitorViewCardText3 = "(//div[@class='product-card-feature'])[6]";

    private final String talentViewCardSubtitle = "(//div[@class='product-card-subtitle'])[1]";
    private final String getInsightsTitle1 = "//div[@class='sales-pitch-section-title']";
    private final String getInsightsTitle2 = "//div[@class='sales-pitch-section-subtitle']";


    private final String insightsSubSection1Title = "(//div[@class='sales-pitch-title'])[1]";
    private final String insightsSubSection1Content = "(//div[@class='sales-pitch-content'])[1]";

    private final String insightsSubSection2Title = "(//div[@class='sales-pitch-title'])[2]";
    private final String insightsSubSection2Content = "(//div[@class='sales-pitch-content'])[2]";

    private final String insightsSubSection3Title = "(//div[@class='sales-pitch-title'])[3]";
    private final String insightsSubSection3Content = "(//div[@class='sales-pitch-content'])[3]";

    private final String haveMoreQuestionTitle = "//div[@class='about-card-title']";
    private final String haveMoreQuestionSubTitle = "//div[@class='about-card-subtitle']";

    private final String haveMoreQuesSubSectionTitle1 = "(//div[@class='about-text-title'])[1]";
    private final String haveMoreQuesSubSectionTitle2 = "(//div[@class='about-text-title'])[2]";
    private final String haveMoreQuesSubSectionTitle3 = "(//div[@class='about-text-title'])[3]";

    private final String haveMoreQuesSubSection1Content = "(//div[@class='about-text-content'])[1]"; //
    private final String haveMoreQuesSubSection2Content = "(//div[@class='about-text-content'])[2]"; //
    private final String haveMoreQuesSubSection3Content = "(//div[@class='about-text-content'])[3]"; //


    // Locators for FAQ Section Landing Page
    private final String faqSectionTitle = "//div[text()='Frequently asked questions']";
    private final String faqQuestions = "//div[@class='question']";
    private final String faqToggleButtons = "//div[@class='toggle-icon']";
    private final String faqToggleButtonsExpanded = "//div[@class='collapse']";
    private final String faqExpandedDescription = "//div[@class='answer expanded ']";

    //Function definition start from here

    //Function definition for talent pulse landing page

    // This will find Title of the Talent pulse
    public String getPageTitle() throws Exception{
        return generic.getText(page,pageTitle);
    }

    // This will find SubTitle of the Talent pulse
    public String getPageSubTitle() throws Exception{
        return generic.getText(page,pageSubTitle);
    }

    // This will find Title of Talent View Card in the landing page of the Talent pulse
    public String getTalentViewCardTitle() throws Exception{
        return generic.getText(page,talentViewCardTitle);
    }


    public String getCompetitorViewCardTitle() throws Exception{
        return generic.getText(page,competitorViewCardTitle);
    }


    public String getTalentViewCardText1(){

        return generic.getText(page, talentViewCardText1);
    }


    public String getTalentViewCardText2(){

        return generic.getText(page, talentViewCardText2);
    }


    public String getTalentViewCardText3(){

        return generic.getText(page, talentViewCardText3);
    }


    public String getCompetitorViewCardText1(){

        return generic.getText(page, competitorViewCardText1);
    }


    public String getCompetitorViewCardText2(){

        return generic.getText(page, competitorViewCardText2);
    }


    public String getCompetitorViewCardText3(){

        return generic.getText(page, competitorViewCardText3);
    }

    public String getTalentViewCardSubtitle(){
        return generic.getText(page, talentViewCardSubtitle);
    }

    public String getGetInsightsTitle1(){
        return generic.getText(page, getInsightsTitle1);
    }


    public String getGetInsightsTitle2(){
        return generic.getText(page, getInsightsTitle2);
    }

    public String getInsightsSubSection1Title() {
        return generic.getText(page, insightsSubSection1Title);
    }

    public String getInsightsSubSection1Content() {
        return generic.getText(page, insightsSubSection1Content);
    }

    public String getInsightsSubSection2Title(){
        return generic.getText(page, insightsSubSection2Title);
    }

    public String getInsightsSubSection2Content() {
        return generic.getText(page, insightsSubSection2Content);
    }

    public String getInsightsSubSection3Title(){
        return generic.getText(page, insightsSubSection3Title);
    }

    public String getInsightsSubSection3Content() {
        return generic.getText(page, insightsSubSection3Content);
    }

    public String getHaveMoreQuestionTitle(){
        return generic.getText(page, haveMoreQuestionTitle);
    }

    public String getHaveMoreQuestionSubTitle(){
        return  generic.getText(page, haveMoreQuestionSubTitle);
    }

    public String getHaveMoreQuesSubSectionTitle1(){
        return generic.getText(page, haveMoreQuesSubSectionTitle1);
    }

    public String getHaveMoreQuesSubSectionTitle2(){
        return generic.getText(page, haveMoreQuesSubSectionTitle2);
    }

    public String getHaveMoreQuesSubSectionTitle3(){
        return generic.getText(page, haveMoreQuesSubSectionTitle3);
    }

    public String getHaveMoreQuesSubSection1Content() {
        return generic.getText(page, haveMoreQuesSubSection1Content);
    }

    public String getHaveMoreQuesSubSection2Content() {
        return generic.getText(page, haveMoreQuesSubSection2Content);

    }

    public String getHaveMoreQuesSubSection3Content() {
        return generic.getText(page, haveMoreQuesSubSection3Content);

    }

    public String getFaqSectionTitle(){
        try {
            generic.waitForSelector(page, faqSectionTitle);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        return generic.getText(page, faqSectionTitle);
    }

    public String getFaqExpandedDescription(){
        return generic.getText(page, faqExpandedDescription);
    }

    public List<String> getAnswersList(){
        return generic.locateByXpath(page, faqExpandedDescription).allTextContents();
    }

    public List<Locator> getFaqQuestionsList(){
        return generic.locateByXpath(page, faqQuestions).all();
    }

    public List<String> getFaqToggleButtonsList() {
        return generic.locateByXpath(page, faqToggleButtons).allTextContents();
    }

    public Locator getFaqToggleButton(int button){
        return generic.locateByXpath(page, faqToggleButtons).nth(button-1);
    }

    public boolean checkAllFAQsCollapsed(){
        List<String> toggleButtonsList = getFaqToggleButtonsList();
        boolean allCollapsed = false;
        for(String toggleButton : toggleButtonsList){
            allCollapsed = toggleButton.equals("+");
        }
        return allCollapsed;
    }

    public boolean checkAllFAQsVisible(){
        List<Locator> faqQuestionsList = getFaqQuestionsList();
        boolean allVisible = false;
        for (Locator faqQues: faqQuestionsList){
            allVisible = generic.isVisible(faqQues);
        }
        return allVisible;
    }

    public String verifyExpandedFAQ(){
        Locator secondFAQToggleBtn = generic.locateByXpath(page,faqToggleButtons).nth(1);
        Locator secondFAQToggleBtnExpanded = generic.locateByXpath(page, faqToggleButtonsExpanded);

        // expand 2nd faq
        generic.click(secondFAQToggleBtn);
        System.out.println("--- 2nd FAQ expanded ---");
        if(!generic.isVisible(secondFAQToggleBtnExpanded)) {
            throw new NoSuchElementException("- toggle button doesn't show when expanded.");
        }
        System.out.println("--- Expanded state toggle button verified ---");

        // expanded faq description
        String actualExpandedFAQDescription = getFaqExpandedDescription();

        // collapse same 2nd faq
        generic.click(secondFAQToggleBtnExpanded);
        System.out.println("--- 2nd FAQ collapsed ---");
        if(!generic.isVisible(secondFAQToggleBtn)) {
            throw new NoSuchElementException("+ toggle button doesn't show when collapsed.");
        }
        System.out.println("--- Collapsed state toggle button verified ---");

        return actualExpandedFAQDescription;
    }

    public boolean verifyAllFAQQuestions(Properties prop){
        List<Locator> faqList = getFaqQuestionsList();
        // expand all faqs
        for (int i = 0; i < faqList.size(); i++) {
            String actualFAQ = generic.getText(faqList.get(i)).trim();
            actualFAQ = actualFAQ.replace("‘","'").replace("’","'");
            if(!actualFAQ.equals(prop.getProperty("expectedFAQ" + (i+1)).trim())){
                throw new NoSuchElementException("faq " + (i+1) + " doesn't match.");
            }
            generic.click(getFaqToggleButton(i));
        }

        return true;
    }

    public boolean verifyAllAnswers(Properties prop) {
        List<String> answersList = getAnswersList();
        for (int i = 0; i < answersList.size(); i++) {
            String actualAnswer = answersList.get(i).trim();
            actualAnswer = actualAnswer.replace("‘","'").replace("’","'");
            if(!actualAnswer.equals(prop.getProperty("expectedAnswer" + (i+1)).trim())) {
                throw new NoSuchElementException("Answer " + (i + 1) + " doesn't match.");
            }
        }
        return true;
    }

    public int getTotalFAQCount(){
        return getFaqQuestionsList().size();
    }

    public boolean checkHelpBtnVisibility(){
        return generic.isVisible(page, TalentViewPage.faqHelpBtn);
    }
}
