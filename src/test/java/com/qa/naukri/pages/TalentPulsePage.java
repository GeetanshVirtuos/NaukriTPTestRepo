package com.qa.naukri.pages;


import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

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


}
