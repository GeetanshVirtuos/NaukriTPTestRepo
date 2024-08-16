package com.qa.naukri.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import org.apache.commons.lang3.StringUtils;
import org.testng.Assert;

import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;


public class TalentViewPage {
    GenericFunctionsLibrary generic;
    Page page;


    public TalentViewPage(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }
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
    private String talentViewHomePageFilter = "//div[@id='%s']//span";
    private String talentViewHomePageMoreFIlter ="//div[@class ='more-filters-badge ']";
    private String talentViewLocationSearch = "//input[@placeholder= 'Search for Locations']";


    private String talentViewLocationSelect = "//li[@title= '%s']";
    private String talentViewLocationSubmitButton = "//button[@class = 'filter-badge-apply-button naukri-btn-primary naukri-btn-regular']";
    private String talentViewSubmitButtonRange = "//button[@class = 'range-filter-apply-button naukri-btn-primary naukri-btn-regular']";//range-filter-apply-button naukri-btn-primary naukri-btn-regular
    private String talentViewLocationList = "//div[contains(@class, 'loc-distri-table')]//li//span[@class='%s']";
    private String talentViewIndustrySearch = "//input[@placeholder= 'Search for Industries']";
    private String filterSearchBox = "//input[@placeholder= 'Search for &s']";
    ////div[contains(@class, 'loc-distri-table')]//li//span[@class='%s']
    private String getListSubSectionInfo = "//li[@class='table-data-row list ']//div[@class='table-row-item'][%s]";

    private String clickOnSubSection = "//div[@id='sideBar']//span[text()='%s']";
    private String selectFromListInMoreFilter = "//ul//li[@title= '%s']";



    private String industryHomePage = "//ul//div//span[@class = 'd-industry-small']";
    private String industryHomePageCandidate = "//div/span[@class = 'd-candidates']";
//    private String industryHomePageCandidate2 = "//li[@id = 'industrywidget_112']//div/span[@class = 'd-candidates']";
    private String industryHomePagePercentage = "//div/span[@class='d-candidates-dim']";
//    private String industryHomePagePercentage2 = "//li[@id = 'industrywidget_112']//div/span[@class='d-candidates-dim']";
    private String industryHomePageCTC = "//div[@class='ctc has-exp-ctc']";
    private String industryMedianSalary = "//div[@id='industry-widget']//div[@class='ctc has-exp-ctc']";

    private String instituteSearchOption = "//input[@placeholder= 'Search for Institutes']";
    private String instituteSearchList= "//ul[@class= 'rec-list list']//li[@title='%s']";
    private String insituteNameHomePage = "//div[@id='institute-widget']//div[@class='name']";

    private String moreFilterButton = "//div[@class='more-filters-badge ']";
    private String companySearchButton = "//input[@placeholder= 'Search for %s']";
    private String moreFilterSubmitButton = "//button[@class='apply-but naukri-btn-primary naukri-btn-regular']";
    private String companyHomePageList = "//div[@id='company-widget']//div[@class='%s']";

    private String roleSearchButton = "//input[@placeholder= 'Search for Designations']";

    private String designationHomePageList = "//div[@id= 'designation-widget']//span[@class='%s']";

    //div[@id='farea-widget']//span[@class='%s']
    private String departmentHomePageList = "//div[@id='farea-widget']//span[@class='%s']";

    private String infoCard = "//div[@class='info-cards-talent']//div[@class='col-md-3']";

    private String infoCardContent = "//div[@class='info-cards-talent']//h3";

    private String companyNameWidget = "//div[@id='company-widget']//div[@class='row-1']";

    private String designationNameWidget = "//div[@id='designation-widget']//span[@class='name']";

    private String noticePeriodWidget = "//div[@class='chart-container widget']//span[@class='label']";

    private String widgetContent = "//div[@id='experience-widget']//p[@class='text']";

    private String courseWidgetSubtitle = "//div[@id='course-widget']//span[@class='marker-text']";
    private String courseWidgetSubtitletest = "(//div[@id='course-widget']//span[@class='marker-text'])[3]";



    private String widgetTitle = "//h2[text()='%s Distribution']";

    private String courseHomePage = "//div[@id='course-widget']//div[@class='row-1']";

    private String experienceMinSearchDropDown = "//div[@class='range-filter-min-input-field']//li[text()='%s']";
    private String experienceMaxSearchDropDown = "//div[@class='range-filter-max-input-field ']//div[text()='%s']";

    private String absoluteMinCTC = "//div[@class='range-filter-min-input-field']//li[text()='%s']";
    private String absoluteMaxCTC = "//div[@class='range-filter-max-input-field ']//div[text()='%s']";

    private String percentileCTCButton = "//div[@class='filter-list-panel']//div[text()='CTC percentile']";

    private String percentileFrom = "//input[@id='fromPerc']";
    private String percentileTo = "//input[@id='toPerc']";

    private String skillCheckInSkillWidget = "//div[@id='skills-widget']//span[text()='%s']";

    private String viewDetailsButton = "//div[@class='%s-distribution widget']//a[@class='view-details']";
    ////div[@id='designation-widget']//a[@class='view-details']
    private String viewDetailsButton2 = "//div[@id='%s-widget']//a[@class='view-details']";





    public String getTalentViewButton(){
        return generic.getText(page, talentViewButton);
    }

    public void clickOnViewDetailsButton(String filter){
        filter = filter.toLowerCase();
        generic.click(page, String.format(viewDetailsButton, filter));
    }

    public void clickOnViewDetailsButtonNormal(String filter){
        filter = filter.toLowerCase();
        generic.click(page, String.format(viewDetailsButton2, filter));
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
        return generic.getText(page, talentViewSubmitButtonDisable);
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

    public void clickOnRangeSubmitButton(){
        generic.click(page, talentViewSubmitButtonRange);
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


    public boolean verifyKeySkillsInHomePage(String arr){
        String[] words = arr.split(",");
        page.waitForCondition(()-> page.isVisible(String.format(skillCheckInSkillWidget,words[0])));
        page.waitForCondition(()-> page.isVisible(String.format(skillCheckInSkillWidget,words[0])));
        for(int i = 0; i < words.length; i++){
            if(!page.isVisible(String.format(skillCheckInSkillWidget,words[i]))){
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
    public void clickOnFilterSubmitButton(){
        generic.click(page, talentViewLocationSubmitButton);
        page.waitForLoadState();
    }

    public boolean checkLocationFilter(String locations){
        try{
            ArrayList<String> location = new ArrayList<>(List.of(locations.split(" ")));

            page.waitForLoadState();
            page.waitForCondition(() -> page.isVisible(String.format(talentViewLocationList, "city")));
            ArrayList<String> list = page.locator(String.format(talentViewLocationList, "city"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            Collections.sort(location);
            return list.equals(location);
        } catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument provided: " + e.getMessage());
            return false;
        }
    }
    //page.waitForCondition(()->generic.isVisible(page, String.format(keyskillSelect,skills)));
    public List<List<String>> getListOfLocation(){
        try{
            page.waitForCondition(() -> page.isVisible(String.format(talentViewLocationList, "city")));

            ArrayList<String> locatorLocation = page.locator(String.format(talentViewLocationList, "city")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(talentViewLocationList, "cands")));
            ArrayList<String> locatorCandidate = page.locator(String.format(talentViewLocationList, "cands")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(talentViewLocationList, "perc")));
            ArrayList<String> locatorPercentage = page.locator(String.format(talentViewLocationList, "perc")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            List<List<String>> finalList = new ArrayList<>();
            finalList.add(locatorLocation);
            finalList.add(locatorCandidate);
            finalList.add(locatorPercentage);

            return finalList;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<List<String>> getListOfSubSectionInfo(String typeOfFilter){

        try{
            generic.click(page, String.format(clickOnSubSection, typeOfFilter));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "1")));
            ArrayList<String> locatorLocation = page.locator(String.format(getListSubSectionInfo, "1")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "2")));
            ArrayList<String> locatorCandidate = page.locator(String.format(getListSubSectionInfo, "2")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "3")));
            ArrayList<String> locatorPercentage = page.locator(String.format(getListSubSectionInfo, "3")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            //page.waitForLoadState();
            List<List<String>> finalList = new ArrayList<>();
            finalList.add(locatorLocation);
            finalList.add(locatorCandidate);
            finalList.add(locatorPercentage);

            return finalList;
        } catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean checkListEqual(List<List<String>> homePageCandidate, List<List<String>> subSectionCandidate){

        try{
            boolean locationTrue = homePageCandidate.get(0).equals(subSectionCandidate.get(0));
            boolean candidateTrue = false;
            boolean percentageTrue = homePageCandidate.get(2).equals(subSectionCandidate.get(2));

            for (int i = 0; i < homePageCandidate.get(1).size(); i++) {

                String number = subSectionCandidate.get(1).get(i).replaceAll(",", "");
                String roundOffValue = roundOffCandidateNumber(number);
                String homePageValue = homePageCandidate.get(1).get(i).trim();
                candidateTrue = roundOffValue.equals(homePageValue);
            }
            return locationTrue && candidateTrue && percentageTrue;
        } catch (IndexOutOfBoundsException e) {
            System.err.println("Index out of bounds: " + e.getMessage());
            return false;
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format: " + e.getMessage());
            return false;
        } catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        }
    }
    public boolean checkListEqualOfIndustry(List<List<String>> homePageCandidate, List<List<String>> subSectionCandidate){

        try{
            boolean locationTrue = homePageCandidate.get(0).equals(subSectionCandidate.get(0));
            boolean candidateTrue = true;
            boolean percentageTrue = homePageCandidate.get(2).equals(subSectionCandidate.get(2));
            boolean medianTrue = homePageCandidate.get(3).equals(subSectionCandidate.get(3));


            for (int i = 0; i < homePageCandidate.get(1).size(); i++) {

                String number = subSectionCandidate.get(1).get(i).replaceAll(",", "");
                String roundOffValue = roundOffCandidateNumber(number);
                String homePageValue = homePageCandidate.get(1).get(i).trim();
                if (!roundOffValue.equals(homePageValue)) return false;
//            candidateTrue = roundOffValue.equals(homePageValue);
            }

            return locationTrue && percentageTrue && medianTrue;
        } catch (IndexOutOfBoundsException e) {
            System.err.println("Index out of bounds: " + e.getMessage());
            return false;
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format: " + e.getMessage());
            return false;
        } catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        }
    }

    public String roundOffCandidateNumber(String subCandidate){
        int var = Integer.valueOf(subCandidate);
        if(var<1000) return subCandidate;
        double num = Double.valueOf(subCandidate);
        int n1 = (int) Math.round(num / 1000);
        subCandidate = String.valueOf(n1);
        subCandidate += "K";
        return subCandidate;
    }


    public void searchIndustry(String industry){
        String[] industries = industry.split(" ");
        page.waitForCondition(()-> page.isVisible(talentViewIndustrySearch));
        generic.click(page, talentViewIndustrySearch);
        for(String indus : industries) {

            generic.fill(page, talentViewIndustrySearch, indus);
            page.waitForCondition(()-> page.isVisible(String.format(talentViewLocationSelect, indus)));
            generic.click(page, String.format(talentViewLocationSelect, indus));
        }
    }

    public boolean checkIndustryFilter(String industry){
        try{
            ArrayList<String> industries = new ArrayList<>(List.of(industry.split(" ")));
            Collections.sort(industries);

            page.waitForCondition(() -> page.isVisible(industryHomePage));
            ArrayList<String> list = page.locator(industryHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return industries.equals(list);
        } catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument provided: " + e.getMessage());
            return false;
        }

    }
    public List<List<String>> getIndustriesInfoHomePage() throws InterruptedException{
        try{
            List<List<String>> finalList = new ArrayList<>();
            page.waitForCondition(() -> page.isVisible(industryHomePage));

            ArrayList<String> IndustryType = page.locator(industryHomePage).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
            page.waitForCondition(() -> page.isVisible(industryHomePageCandidate));
            ArrayList<String> IndustryCandidate = page.locator(industryHomePageCandidate).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
            page.waitForCondition(() -> page.isVisible(industryHomePagePercentage));
            ArrayList<String> IndustryPercentage = page.locator(industryHomePagePercentage).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
            page.waitForCondition(() -> page.isVisible(industryMedianSalary));
            ArrayList<String> IndustryMedian = page.locator(industryMedianSalary).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
            IndustryMedian.remove(0);


            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            finalList.add(IndustryMedian);
            return finalList;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<List<String>> getListOfIndustrySubSectionInfo(String typeOfFilter){

        try{
            generic.click(page, String.format(clickOnSubSection, typeOfFilter));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "1")));
            ArrayList<String> locatorLocation = page.locator(String.format(getListSubSectionInfo, "1")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "2")));
            ArrayList<String> locatorCandidate = page.locator(String.format(getListSubSectionInfo, "2")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "3")));
            ArrayList<String> locatorPercentage = page.locator(String.format(getListSubSectionInfo, "3")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(getListSubSectionInfo, "5")));
            ArrayList<String> locatorMedian = page.locator(String.format(getListSubSectionInfo, "5")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            //page.waitForLoadState();
            List<List<String>> finalList = new ArrayList<>();
            finalList.add(locatorLocation);
            finalList.add(locatorCandidate);
            finalList.add(locatorPercentage);
            finalList.add(locatorMedian);

            return finalList;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }

    }




    public void searchForInstitutes(String institute){
        String[] institutes = institute.split(",");

        generic.click(page, instituteSearchOption);
        for(String college : institutes) {

            generic.fill(page, instituteSearchOption, college);
            generic.click(page, String.format(instituteSearchList, college));
        }
    }

    public boolean checkInstituteFilter(String institutes){
        try{
            ArrayList<String> institute = new ArrayList<>(List.of(institutes.split(",")));
            Collections.sort(institute);

            page.waitForCondition(() -> page.isVisible(insituteNameHomePage));
            ArrayList<String> list = page.locator(insituteNameHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return institute.equals(list);
        } catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument provided: " + e.getMessage());
            return false;
        }
    }

    public List<String> getListOfInstituteHomePage(){
        //insituteNameHomePage
        try{
            page.waitForCondition(() -> page.isVisible(insituteNameHomePage));

            List<String> instituteName = page.locator(insituteNameHomePage).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));


            return instituteName;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void clickOnPercentileCTCButton(){
        generic.click(page, percentileCTCButton);
    }

    public boolean compareInstituteLists(List<String> homePage, List<List<String>> SubSectionPage){
        return homePage.equals(SubSectionPage.get(0));
    }

    public void clickOnMoreFilterButton(){
        generic.click(page, moreFilterButton);
    }

    public void searchInTheListMoreFilter(String listOfItem, String FilterName){
        String[] arr = listOfItem.split(",");
        generic.click(page, String.format(companySearchButton, FilterName));//companySearchButton

        for(String item : arr){
            generic.fill(page, String.format(companySearchButton, FilterName), item);
            generic.click(page, String.format(selectFromListInMoreFilter,item));
        }
    }

    public void clickOnMoreFilterSubmitButton(){
        generic.click(page, moreFilterSubmitButton);
    }

    public List<List<String>> getCompaniesInfoHomePage() throws InterruptedException{
        try{
            List<List<String>> finalList = new ArrayList<>();


            page.waitForCondition(() -> page.isVisible(String.format(companyHomePageList, "row-1")));
            ArrayList<String> IndustryType = page.locator(String.format(companyHomePageList, "row-1")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(companyHomePageList, "value")));
            ArrayList<String> IndustryCandidate = page.locator(String.format(companyHomePageList, "value")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(companyHomePageList, "percentage")));
            ArrayList<String> IndustryPercentage = page.locator(String.format(companyHomePageList, "percentage")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            return finalList;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    public boolean checkCompanyFilter(String companies){
        try{
            ArrayList<String> company = new ArrayList<>(List.of(companies.split(",")));
            Collections.sort(company);

            page.waitForCondition(() -> page.isVisible(String.format(companyHomePageList, "row-1")));
            ArrayList<String> list = page.locator(String.format(companyHomePageList, "row-1"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return company.equals(list);
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument provided: " + e.getMessage());
            return false;
        }
    }
    public List<List<String>> getDesignationInfoHomePage() throws InterruptedException{
        try{
            List<List<String>> finalList = new ArrayList<>();


            page.waitForCondition(() -> page.isVisible(String.format(designationHomePageList, "name")));
            ArrayList<String> IndustryType = page.locator(String.format(designationHomePageList, "name")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(designationHomePageList, "cands")));
            ArrayList<String> IndustryCandidate = page.locator(String.format(designationHomePageList, "cands")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(designationHomePageList, "perc")));
            ArrayList<String> IndustryPercentage = page.locator(String.format(designationHomePageList, "perc")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            return finalList;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    public boolean checkDesignationFilter(String role){
        try{
            ArrayList<String> company = new ArrayList<>(List.of(role.split(",")));
            Collections.sort(company);

            page.waitForCondition(() -> page.isVisible(String.format(designationHomePageList, "name")));
            ArrayList<String> list = page.locator(String.format(designationHomePageList, "name"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return company.equals(list);
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument provided: " + e.getMessage());
            return false;
        }
    }


    public List<List<String>> getDepartmentInfoHomePage() throws InterruptedException{
        try{
            List<List<String>> finalList = new ArrayList<>();


            page.waitForCondition(() -> page.isVisible(String.format(departmentHomePageList, "name")));
            ArrayList<String> IndustryType = page.locator(String.format(departmentHomePageList, "name")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(departmentHomePageList, "cands")));
            ArrayList<String> IndustryCandidate = page.locator(String.format(departmentHomePageList, "cands")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            page.waitForCondition(() -> page.isVisible(String.format(departmentHomePageList, "perc")));
            ArrayList<String> IndustryPercentage = page.locator(String.format(departmentHomePageList, "perc")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            return finalList;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument passed: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    public boolean checkDepartmentFilter(String Department){
        ArrayList<String> depart = new ArrayList<>(List.of(Department.split(",")));
        Collections.sort(depart);

        try{
            page.waitForCondition(() -> page.isVisible(String.format(departmentHomePageList, "name")));
            ArrayList<String> list = page.locator(String.format(departmentHomePageList, "name"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return depart.equals(list);
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean checkInfoCardLength(){
        page.waitForCondition(()-> page.isVisible(infoCard));
        try{
            ArrayList<String> list = page.locator(infoCard)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            return list.size() == 4 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean checkInfoCardContent(String listOfContent){
        ArrayList<String> listOfExpectedContent = new ArrayList<>(List.of(listOfContent.split(",")));

        try{
            page.waitForCondition(() -> page.isVisible(infoCardContent));
            ArrayList<String> list = page.locator(infoCardContent)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(listOfExpectedContent);
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean checkLengthOfCompanyWidget(){

        page.waitForCondition(()-> page.isVisible(companyNameWidget));
        try{
            ArrayList<String> list = page.locator(companyNameWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    //designationNameWidget

    public boolean checkLengthOfDesignationWidget(){

        try{
            page.waitForCondition(() -> page.isVisible(designationNameWidget));
            ArrayList<String> list = page.locator(designationNameWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean noticePeriodContentCheck(String noticePeriodContent){
        ArrayList<String> arr = new ArrayList<>(List.of(noticePeriodContent.split(",")));

        try{
            page.waitForCondition(() -> page.isVisible(noticePeriodWidget));
            ArrayList<String> list = page.locator(noticePeriodWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(arr);
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }

    }

    public boolean noticePeriodLengthCheck(){
        page.waitForCondition(()-> page.isVisible(noticePeriodWidget));
        try{
            ArrayList<String> list = page.locator(noticePeriodWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean widgetContentCheck(String listOfContent){
        ArrayList<String> arr = new ArrayList<>(List.of(listOfContent.split(",")));

        try{
            page.waitForCondition(() -> page.isVisible(widgetContent));
            ArrayList<String> list = page.locator(widgetContent)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(arr);
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean departmentWidgetLengthCheck(){
        page.waitForCondition(()-> page.isVisible(String.format(departmentHomePageList, "name")));
        try{
            ArrayList<String> list = page.locator(String.format(departmentHomePageList, "name"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean industryWidgetLengthCheck(){
        page.waitForCondition(()-> page.isVisible(industryHomePage));
        try{
            ArrayList<String> list = page.locator(industryHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public String widgetTitleCheck(String widgetName){
        return Arrays.asList(generic.locateByXpath(page, String.format(widgetTitle, widgetName)).innerText().split("\n")).get(0);
    }

    public boolean courseLengthCheck(){
        page.waitForCondition(()-> page.isVisible(courseHomePage));
        try{
            ArrayList<String> list = page.locator(courseHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }
    public boolean checkCompanyLength(){
        try{
            page.waitForCondition(() -> page.isVisible(String.format(talentViewLocationList, "city")));
            ArrayList<String> list = page.locator(String.format(talentViewLocationList, "city"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5 ? true : false;
        }catch (NullPointerException e) {
            System.err.println("Null value encountered: " + e.getMessage());
            return false;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument provided: " + e.getMessage());
            return false;
        }
    }



    public boolean checkCourseSubtitleWidget(String listOfContent){

        ArrayList<String> arr = new ArrayList<>(List.of(listOfContent.split(",")));

        page.waitForCondition(()-> page.isVisible(courseWidgetSubtitletest));
        try
        {
            ArrayList<String> list = page.locator(courseWidgetSubtitle)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(arr);
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public boolean instituteLengthCheck(){
        page.waitForCondition(()-> page.isVisible(insituteNameHomePage));
        try{
            ArrayList<String> list = page.locator(insituteNameHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5 ? true : false;
        }catch(NullPointerException npe){
            System.out.println(npe.getMessage());
            return false;
        }
    }

    public void searchOnExperienceFilter(String min, String max){
        generic.click(page, String.format(experienceMinSearchDropDown, min));
        generic.click(page, String.format(experienceMaxSearchDropDown,max));
    }

    public void searchOnAbsoluteCTCFilter(String min, String max){
        generic.click(page, String.format(absoluteMinCTC, min));
        generic.click(page, String.format(absoluteMaxCTC,max));
    }
    public void searchOnPercentileCTCFilter(String min, String max){

        generic.fill(page, percentileFrom, min);
        generic.fill(page, percentileTo, max);
    }

    public boolean checkNormalFlowOfPage(){
        return courseLengthCheck() && checkInfoCardLength() && checkLengthOfCompanyWidget() && checkLengthOfDesignationWidget();
    }

//    public boolean checkCurrentPageURL(String url){
//        String currURL = generic.assertHasURL();
//    }












}
