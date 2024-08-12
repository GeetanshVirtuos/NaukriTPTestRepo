package com.qa.naukri.pages;


import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.apache.commons.lang3.StringUtils;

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
    private String pageTitle = "//div[@class='page-title']";
    private String pageSubTitle = "//div[@class='page-subtitle']";
    private String talentViewCardTitle = "(//div[@class='product-card-title'])[1]";
    private String competitorViewCardTitle = "(//div[@class='product-card-title'])[2]";
    private String talentViewCardText1 = "(//div[@class='product-card-feature'])[1]";
    private String talentViewCardText2 = "(//div[@class='product-card-feature'])[2]";
    private String talentViewCardText3 = "(//div[@class='product-card-feature'])[3]";
    private String competitorViewCardText1 = "(//div[@class='product-card-feature'])[4]";
    private String competitorViewCardText2 = "(//div[@class='product-card-feature'])[5]";
    private String competitorViewCardText3 = "(//div[@class='product-card-feature'])[6]";

    private String talentViewCardSubtitle = "(//div[@class='product-card-subtitle'])[1]";
    private String getInsightsTitle1 = "//div[@class='sales-pitch-section-title']";
    private String getInsightsTitle2 = "//div[@class='sales-pitch-section-subtitle']";


    private String insightsSubSection1Title = "(//div[@class='sales-pitch-title'])[1]";
    private String insightsSubSection1Content = "(//div[@class='sales-pitch-content'])[1]";

    private String insightsSubSection2Title = "(//div[@class='sales-pitch-title'])[2]";
    private String insightsSubSection2Content = "(//div[@class='sales-pitch-content'])[2]";

    private String insightsSubSection3Title = "(//div[@class='sales-pitch-title'])[3]";
    private String insightsSubSection3Content = "(//div[@class='sales-pitch-content'])[3]";

    private String haveMoreQuestionTitle = "//div[@class='about-card-title']";
    private String haveMoreQuestionSubTitle = "//div[@class='about-card-subtitle']";

    private String haveMoreQuesSubSectionTitle1 = "(//div[@class='about-text-title'])[1]";
    private String haveMoreQuesSubSectionTitle2 = "(//div[@class='about-text-title'])[2]";
    private String haveMoreQuesSubSectionTitle3 = "(//div[@class='about-text-title'])[3]";

    private String haveMoreQuesSubSection1Content = "(//div[@class='about-text-content'])[1]"; //
    private String haveMoreQuesSubSection2Content = "(//div[@class='about-text-content'])[2]"; //
    private String haveMoreQuesSubSection3Content = "(//div[@class='about-text-content'])[3]"; //

    private String talentViewButton = "//button[@class='button-filter-modal-0 naukri-btn-primary naukri-btn-regular']";

    private String talentViewPopUpTitle = "//h1[text()='Find insights on candidates with below skills']";
    private String talentViewPopUpSubTitle = "//div[@class='skills-title-text']";
    private String talentViewPopUpBooleanOption = "//span[@class ='toggle-switch-label']";
    private String talentViewPopUpClearAll = "//button[@class ='cl-b in-modal ']";
    private String talentViewButtonOption1 = "(//div[@class ='__inner'])[1]";
    private String talentViewButtonOption2 = "(//div[@class ='__inner'])[2]";
    private String talentViewButtonPopUpSubmitButton = "//button[@class='keyskills-modify-button naukri-btn-primary naukri-btn-regular']";

    private String booleanButtonOff = "//label[@class ='ts-switch boolean-toggle off']";
    private String booleanButtonOn = "//label[@class ='ts-switch boolean-toggle on']";

    private String talentViewKeySkillsMandatoryChecked = "//label[@class = '__left_label undefined checked']";
    private String talentViewKeySkillsMandatoryUnchecked = "(//label[@class = '__left_label undefined '])[2]";
    private String talentViewSubmitButtonDisable = "//button[@class = 'keyskills-modify-button naukri-btn-primary naukri-btn-regular naukri-btn-disabled']";
    private String talentViewAddKeySkills = "//input[@class = 'suggestor-input ']";
    private String keyskillSelect = "//div[contains(@class,'drop-layer suggestor-drop-layer  direction-bottom ')]//ul/li/div[@title='%s']";//"//div[contains(@class,'suggestor-drop-layer')]//*[contains(text(),'%s')]";
    //focusable suggestor-tag
    private String typedSkillVisible = "//div[contains(@class,'focusable suggestor-tag  ')]//span[@title='%s']";

    private String booleanButton = "//span[@class = 'ts-slider__button highlighter']";
    private String keySkillsOffBoolean = "//div[@class = 'disabled-checkbox naukri-input naukri-input-normal naukri-input-normal naukri-input-checkbox']";
    private String booleanSearchOption = "//div[contains(@class,'operators-wrap')]//span[text()='%s']";
    private String booleanSearchOptionTitle = "//div[contains(@class, 'operators-wrap')]//span[1]";
    private String booleanOptionVisibleSearch = "//div[contains(@class,'focusable suggestor-tag operator')]//span[text()='%s']";
    private String notFoundResult = "//div[@class='custom-drop-layer-wrap no-suggestions direction-bottom']";//custom-drop-layer-wrap no-suggestions direction-bottom
    private String booleanOperatorCheckSearch = "//div[contains(@class, 'focusable suggestor-tag operator')]//span[@title='%s']";

    private String entireResumeUnCheck = "(//label[@class='__left_label undefined '])[1]";
    private String entireResumeChecked="(//label[@class='__left_label undefined checked'])[1]";
    private String homePageSkillsName = "//p[@class = 'skills-selected-text']/text()";

    //Here Tags for Talent View Home Page Starts

    private String talentViewHomePageTitle = "//div[contains(@class, 'toggle-bar')]//a[@class='heading']";
    private String talentViewHomePageFilter = "//div[contains(@id, '%s')]//span";
    private String talentViewHomePageMoreFIlter ="//div[@class ='more-filters-badge ']";
    private String talentViewLocationSearch = "//input[@placeholder= 'Search for Locations']";
    private String talentViewLocationSelect = "//li[@title= '%s']";
    private String talentViewLocationSubmitButton = "//button[@class = 'filter-badge-apply-button naukri-btn-primary naukri-btn-regular']";
    private String talentViewLocationList = "//li//span[@class='city']";
    private String talentViewIndustrySearch = "//input[@placeholder= 'Search for Industries']";
    private String filterSearchBox = "//input[@placeholder= 'Search for &s']";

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

    public String fixSpecialCharacter(String word){
        return StringUtils.toEncodedString(word.getBytes(Charset.forName("ISO-8859-1")), Charset.forName("UTF-8"));
    }

    public String getTalentViewButton(){
        return generic.getText(page, talentViewButton);
    }

    public String getTalentViewPopUpTitle() {
        return generic.getText(page, talentViewPopUpTitle);
    }

    public String getTalentViewPopUpSubTitle() {
        return generic.getText(page, talentViewPopUpSubTitle);
    }

    public String getTalentViewPopUpBooleanOption(){
        return generic.getText(page, talentViewPopUpBooleanOption);
    }

    public String getTalentViewPopUpClearAll(){
        return generic.getText(page, talentViewPopUpClearAll);
    }

    public String getTalentViewButtonOption1(){
        return generic.getText(page, talentViewButtonOption1);
    }

    public String getTalentViewButtonOption2(){
        return generic.getText(page, talentViewButtonOption2);
    }

    public String getTalentViewButtonPopUpSubmitButton(){
        return generic.getText(page, talentViewButtonPopUpSubmitButton);
    }

    public void clickOnTalentViewButton(){
        generic.click(page,talentViewButton);
    }

    public boolean TalentViewbooleanCheckOff(){
        return generic.isVisible(page,booleanButtonOff);
    }

    public boolean TalentViewbooleanCheckOn(){
        return generic.isVisible(page,booleanButtonOn);
    }

    public boolean TalentViewDefaultMandatoryCheck2(){
        return generic.isVisible(page, talentViewKeySkillsMandatoryChecked);
    }

    public boolean talentViewSubmitButtonDisable(){
        return generic.isVisible(page, talentViewSubmitButtonDisable);
    }

    public void talentViewWriteSkills(String skills){
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, skills);
        try{
            page.waitForCondition(()->generic.isVisible(page, String.format(keyskillSelect,skills)));
            //generic.isVisible(page, String.format(keyskillSelect,skills));
        }catch(Exception e){
            generic.clear(page,talentViewAddKeySkills);
            generic.click(page, talentViewAddKeySkills);
            generic.fill(page, talentViewAddKeySkills, skills);
            generic.isVisible(page, String.format(keyskillSelect,skills));

        }
        generic.click(page, String.format(keyskillSelect,skills));


    }

    public boolean isVisibleSkillPopUp(String skill){
        return generic.isVisible(page, String.format(typedSkillVisible, skill));
    }

    public void clickOnClearAll(){
        generic.click(page, talentViewPopUpClearAll);

    }
    public void clickOnBooleanButton(){
        generic.click(page, booleanButton);
    }

    public boolean isKeySkillsMandataryVisible(){
        return generic.isVisible(page,keySkillsOffBoolean);
    }
    public void checkBooleanBeforeState(){
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, "Python");
        page.waitForLoadState();
    }
    public boolean checkBooleanOperators(String operators){
//        generic.click(page, talentViewAddKeySkills);
//        generic.fill(page, talentViewAddKeySkills, "Python");
//        page.waitForLoadState();
        return generic.isVisible(page, String.format(booleanSearchOption,operators));//generic.isVisible(page, String.format(booleanSearchOption,Boolean));
    }
    public boolean checkBooleanSearchOptionTitle(){
        return generic.isVisible(page, booleanSearchOptionTitle);
    }

    public boolean checkNotFoundButton(String skill){
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, skill);
        return generic.isVisible(page, notFoundResult);
    }
    public boolean isSubmitButtonVisible(){
        return generic.isVisible(page, talentViewButtonPopUpSubmitButton);
    }
    public boolean checkBooleanOptionAvailble(String option){
        return generic.isVisible(page, String.format(booleanOperatorCheckSearch,option));
    }
    public boolean checkBooleanOperatorInSearch(String operator){
        return generic.isVisible(page, String.format(booleanOptionVisibleSearch,operator));
    }
    public void clickOnBooleanOperators(String operator){
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, operator);
        page.waitForLoadState();
        generic.pressEnter(page);
    }

    public void clickOnEntireResumeSearch(){
        generic.click(page, entireResumeUnCheck);
    }
    public boolean entireResumeCheckedVerify(){
        return generic.isVisible(page, entireResumeChecked);
    }

    public void clickOnSubmitButton(){
        generic.click(page, talentViewButtonPopUpSubmitButton);
    }
    public boolean verifyKeySkillsInHomePage(List<String> arr){
        page.waitForLoadState();
        String currKeySkills = generic.getText(page, homePageSkillsName);

        String[] words = currKeySkills.split(", | and ");
        for(int i = 0; i < words.length; i++){
            System.out.println(words[i]);
            if(!words[i].equals(arr.get(i))){
//                System.out.println("Expected ->" + words[i] + "-Actual ->"+arr.get(i));
                return false;
            }

        }
        return true;
    }

    public String talentViewHomePageTitleCheck(){
        return generic.getText(page, talentViewHomePageTitle);
    }
    public String talentViewHomePageFilterCheck(String filter){
        return generic.getText(page, String.format(talentViewHomePageFilter, filter));
    }

    public String checkMoreFilterButton(){
        return generic.getText(page, talentViewHomePageMoreFIlter);
    }
    public void clickOnFilter(String filter){
        generic.click(page, String.format(talentViewHomePageFilter, filter));
    }

    public void searchLocation(String locations){
        String[] location = locations.split(" ");
        generic.click(page, talentViewLocationSearch);
        for(String loc : location)
        {
            generic.fill(page, talentViewLocationSearch, loc);
            generic.click(page, String.format(talentViewLocationSelect, loc));
        }
//        generic.click(page, talentViewLocationSubmitButton);

    }
    public void clickOnLocationFilterSubmitButton(){
        generic.click(page, talentViewLocationSubmitButton);
        page.waitForLoadState();
    }

    public boolean checkLocationFilter(String locations){
        ArrayList<String> location = new ArrayList<>(List.of(locations.split(" ")));
        Collections.sort(location);
        page.waitForLoadState();
        ArrayList<String> list  = page.locator(talentViewLocationList)
                .all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.sort(list);
        return  list.equals(location);
     }
     public void searchIndustry(String industrys){
        String[] industry = industrys.split(" ");
         generic.click(page, String.format(filterSearchBox, "Industries"));
        for(String indus : industry) {
            generic.fill(page, String.format(filterSearchBox, "Industries"), indus);
            //generic.click(page, String.format(filterSearchBox, "Industries"));
        }
     }


}
