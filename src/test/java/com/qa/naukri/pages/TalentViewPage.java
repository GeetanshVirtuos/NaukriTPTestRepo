package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


public class TalentViewPage {
    GenericFunctionsLibrary generic;
    Page page;
    Properties prop;


    public TalentViewPage(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }
    private final String talentViewButton = "//button[text()='View Talent View']";

    private final String talentViewPopUpTitle = "//h1[text()='Find candidate insights based on skills']";
    private final String talentViewPopUpSubTitle = "//div[@class='skills-title-text']";
    private final String talentViewPopUpBooleanOption = "//span[@class ='toggle-switch-label']";
    private final String talentViewPopUpClearAll = "//button[text()='Clear all']";
    private final String talentViewButtonOption1 = "//div[@class='row-3']//label[text()='Search in entire resume']";
    private final String talentViewButtonOption2 = "//div[@class='row-3']//label[text()='Make all key skills mandatory']";//
    private final String talentViewButtonPopUpSubmitButton = "//button[not(@disabled) and (text()='Generate report' or text()='Continue')]";

    private final String booleanButtonOff = "//label[@class ='ts-switch boolean-toggle off']";
    private final String talentViewKeySkillsMandatoryChecked = "(//label[@class = '__left_label undefined checked'])[2]";
    private final String talentViewKeySkillsMandatoryChecked2 = "(//label[@class = '__left_label undefined checked'])[1]";
    private final String talentViewKeySkillsMandatoryUnChecked = "(//label[@class='__left_label undefined '])[2]";
    private final String talentViewKeySkillsMandatoryUnChecked2 = "(//label[@class='__left_label undefined '])[1]";

    private final String workExperienceTitle = "//p[text()='Work experience']";
    private final String talentViewSubmitButtonDisable = "//button[not(@disabled) and text()='Submit']";
    private final String talentViewAddKeySkills = "//input[@class = 'suggestor-input ']";
    private final String designationSearch = "//input[@data-testid='designation-input']";
    private final String talentViewAddLocations = "//input[@data-testid='landing-view-skills-location-input']";

    private final String talentViewAddMinExperience = "//input[@data-testid='experience-min-select']";

    private final String talentViewAddMaxExperience = "//input[@data-testid='experience-max-select']";
    private final String keyskillSelect = "//li/div[@title='%s']";//"//div[contains(@class,'suggestor-drop-layer')]//*[contains(text(),'%s')]";
    private final String locationSelect = "//li[@title='%s']";

    private final String minExpSelect = "//div[@id='sa-dd-scrollmin-exp']//span[text()='%s']";

    private final String maxExpSelect = "//div[@id='sa-dd-scrollmax-exp']//span[text()='%s']";
    private final String typedSkillVisible = "//div//span[@title='%s']";
    private final String typedLocationVisible = "//div[contains(@class, 'tag') and contains(text(), '%s')]";
    private final String typedMinExpVisible = "//input[@data-testid = 'experience-min-select' and @value='%s']";
    private final String typedMaxExpVisible = "//input[@data-testid = 'experience-max-select' and @value='%s']";
    private final String booleanButton = "//span[@class = 'ts-slider__button highlighter']";
    private final String keySkillsOffBoolean = "//label[@data-testid='landing-view-skills-all-skills-mandatory-checkbox-label']//span[@data-value='false']";
    private final String booleanSearchOption = "//span[text()='%s']";
    private final String booleanSearchOptionTitle = "//span[text()='Boolean Opetator']";
    private final String booleanOptionVisibleSearch = "//div[@class='focusable suggestor-tag operator']//span[text()='%s']";
    private final String notFoundResult = "//div[@class='custom-drop-layer-wrap no-suggestions direction-bottom']//b[text()='No result found,']";
    private final String booleanOperatorCheckSearch = "//div[@class='focusable suggestor-tag operator']//span[@title='%s']";
    private final String entireResumeUnCheck = "//label[@data-testid='landing-view-skills-search-entire-resume-checkbox-label']//span[@data-value='false']";
    private final String entireResumeChecked="//label[@data-testid='landing-view-skills-search-entire-resume-checkbox-label']//span[@data-value='true']";

    //Here Tags for Talent View Home Page Starts

    private final String talentViewHomePageTitle = "//div[@class= 'toggle-bar']//a[@class='heading']";
    private final String talentViewHomePageFilter = "//div[@id='%s']//span";
    private final String talentViewHomePageMoreFIlter ="//div[@class ='more-filters-badge ']";
    private final String talentViewLocationSearch = "//input[@placeholder= 'Search for Locations']";

    // Filters locators
    private final String talentViewExperienceFilterHistogram = "//div[@data-testid ='%s-absolute-bar']";

    // CTC filter panel locators (Salary section on overview page)
    private final String ctcMultiModeFilterBtn = "[data-testid='ctc-multi-mode-filter']";
    private final String ctcModeAbsoluteToggle  = "[data-testid='ctc-mode-absolute']";
    private final String ctcModePercentileToggle = "[data-testid='ctc-mode-percentile']";
    private final String ctcFilterPanelSalaryLabel =
            "//div[contains(@class,'shadow-filterListPanel')]"
                    + "//div[contains(@class,'text-text-xs') and contains(@class,'font-semibold')"
                    + " and contains(text(),'₹')]";
    // Percentile mode min/max dropdown inputs and scoped option locators
    private final String ctcMinPercentileInput = "[data-testid='ctc-min-select']";
    private final String ctcMaxPercentileInput = "[data-testid='experience-max-select']";
    private final String ctcMinDropdownOption  =
            "//input[@data-testid='ctc-min-select']"
                    + "/following-sibling::div[contains(@class,'dropDownPrimaryContainer')]"
                    + "//li[normalize-space()='%s percentile']";
    private final String ctcMaxDropdownOption  =
            "//input[@data-testid='experience-max-select']"
                    + "/following-sibling::div[contains(@class,'dropDownPrimaryContainer')]"
                    + "//li[normalize-space()='%s percentile']";
    private final String ctcFilterClearAllBtn  = "//button[@datatestid='ctc-filter-clear']";
    private final String ctcFilterApplyBtn     = "//button[@datatestid='ctc-filter-apply']";

    // Salary section Trends graph container (same pattern as PremiumXSalaryInsightsPage)
    private final String salarySectionTrendsContainerXpath =
            "//div[contains(@class,'graph-container')][.//span[normalize-space()='Trends']]";
    
    // Talent Matrix locators
    private final String talentMatrixFirstRow = "//div[text()='Location']/parent::*/div";

    private final String talentViewLocationSelect = "//li[@title= '%s']";
    private final String talentViewLocationSubmitButton = "//button[text()='Apply filter']";
    private final String talentViewSubmitButtonRange = "//button[text()='Apply filter']";
    private final String talentViewLocationList = "//div[@class= 'loc-distri-table']//li//span[@class='%s']";
    private final String talentViewIndustrySearch = "//input[@placeholder= 'Search for Industries']";
    private final String getListSubSectionInfo = "//li[@class='table-data-row list ']//div[@class='table-row-item'][%s]";

    private final String clickOnSubSection = "//div[@id='sideBar']//span[text()='%s']";
    private final String selectFromListInMoreFilter = "//ul//li[@title= '%s']";



    private final String industryHomePage = "//ul//div//span[@class = 'd-industry-small']";
    private final String industryHomePageCandidate = "//div/span[@class = 'd-candidates']";
    private final String industryHomePagePercentage = "//div/span[@class='d-candidates-dim']";

    private final String industryHomePageCTC = "//div[@class='ctc has-exp-ctc']";
    private final String industryMedianSalary = "//div[@id='industry-widget']//div[@class='ctc has-exp-ctc']";
    private final String instituteSearchOption = "//input[@placeholder= 'Search for Institutes']";
    private final String instituteSearchList= "//ul[@class= 'rec-list list']//li[@title='%s']";
    private final String insituteNameHomePage = "//div[@id='institute-widget']//div[@class='name']";
    private final String moreFilterButton = "//div[@class='more-filters-badge ']";
    private final String companySearchButton = "//input[@placeholder= 'Search for %s']";
    private final String moreFilterSubmitButton = "//button[text()='Apply Filters']";
    private final String companyHomePageList = "//div[@id='company-widget']//div[@class='%s']";

    private final String roleSearchButton = "//input[@placeholder= 'Search for Designations']";
    private final String designationHomePageList = "//div[@id= 'designation-widget']//span[@class='%s']";

    private final String departmentHomePageList = "//div[@id='farea-widget']//span[@class='%s']";

    private final String dropDownListTalentView = "//div[@class='row-2 ']//ul[@class='layer-wrap']";

    private final String DesignationdropDownListTalentView = "//div[@title='Java Developer']";
    private final String dropDownListLocationsTalentView = "//div[@class='scroller ']//ul[@class='rec-list list']";
    private final String dropdownListMinExpTalentView = "//div[@id='sa-dd-scrollmin-exp']//ul[@class='dropdown ']";
    private final String dropdownListMaxExpTalentview = "//div[@id='sa-dd-scrollmax-exp']//ul[@class='dropdown ']";
    public final String infoCard = "//div[@class='info-cards-talent']//div[@class='col-md-3']";
    private final String infoCardContent = "//div[@class='info-cards-talent']//h3";
    private final String companyNameWidget = "//div[@id='company-widget']//div[@class='row-1']";
    private final String designationNameWidget = "//div[@id='designation-widget']//span[@class='name']";
    private final String noticePeriodWidget = "//div[@class='chart-container widget']//span[@class='label']";
    private final String widgetContent = "//div[@id='experience-widget']//p[@class='text']";
    private final String courseWidgetSubtitle = "//div[@id='course-widget']//span[@class='marker-text']";
    private final String courseWidgetSubtitletest = "(//div[@id='course-widget']//span[@class='marker-text'])[3]";
    private final String widgetTitle = "//h2[text()='%s Distribution']";
    private final String courseHomePage = "//div[@id='course-widget']//div[@class='row-1']";
    private final String experienceMinSearchDropDown = "//div[@class='range-filter-min-input-field']//li[text()='%s']";
    private final String experienceMaxSearchDropDown = "//div[@class='range-filter-max-input-field ']//div[text()='%s']";

    private final String actualExperienceLabel = "//span[text()='Experience (1)']";
    private final String absoluteMinCTC = "//div[@class='range-filter-min-input-field']//li[text()='%s']";
    private final String absoluteMaxCTC = "//div[@class='range-filter-max-input-field ']//div[text()='%s']";    

    private final String skillCheckInSkillWidget = "//div[@id='skills-widget']//span[text()='%s']";
    private final String skillLocationExpWidget = "//div[@data-testid='selected-skills-text']";

    private final String viewDetailsButton = "//div[@class='%s-distribution widget']//a[@class='view-details']";

    private final String viewDetailsButton2 = "//div[@id='%s-widget']//a[@class='view-details']";

    private final String candidateSortingCheck = "//ul[@class='TableComponent']//div[@class='table-row-item'][2]";
    private final String leftPaneButton = "//div[@id='sideBar']//span[text()='%s']";

    private final String expListOfContent = "//ul[@class='TableComponent']//div[@class='table-row-item'][1]";

    private final String expListInRow= "//div[@class='cell']";
    private final String removeCallThisCandidateWidget= "//div[@id='gnb_reminders_parent']//a[2]";
    private final String getListInDropDown = "(//div[@class='wrap']//span[@class='label'])";
    public final String dropdownList = "//div[@class='wrap']";
    public final String dropdownListDynamic = "(//div[@class='wrap'])[%s]";

    // location details page locators - demand and supply
    public final String demandColumnHeading = "(//div[@class='colName'])[5]//span[text()='Hiring Demand']";
    public final String supplyColumnHeading = "(//div[@class='colName'])[4]";
    public final String totalCandidatesCount = "(//div[@class='table-row-item'][2])";
    public final String columnHeading = "//div[@class='colName']//span[text()='%s']";
    public final String supplyColumnData = "(//div[@class='table-row-item'][4])";
    public final String firstColumnList = "(//div[@class='table-row-item'][1])";
    public final String demandList = "(//div[@class='table-row-item'][5])";
    public final String supplyList = "(//div[@class='table-row-item'][4])//div";
    public final String searchInputField = "//input[@placeholder='Search %s']";
    public final String demandTooltip = "(//div[@class='info-tip']//i)[2]";
    public final String supplyTooltip = "(//div[@class='info-tip']//i)[1]";
    public final String demandTooltipContent = "(//div[@class='info-tip-panel'])[2]";
    public final String supplyTooltipContent = "(//div[@class='info-tip-panel'])[1]";
    private final String resetFilterBtn = "//div[text()='Reset Filters']";

    // FAQ story tooltip and model locators - candidates skill insights
    private final String searchInEntireResumeTooltip = "//div[@class='info-tip']//i";
    private final String searchInEntireResumeTooltipContent = "//div[text()='Look for keywords anywhere in a resume. If turned off, the search will be limited to key skills section only.']";
    private final String booleanOffTooltip = "//div[@class='trigger-icon-boolean-tooltip']//i";
    private final String booleanModel = "//div[@class='boolean-container']";
    private final String booleanModelHeading = "//div[text()='Boolean search']";
    private final String booleanModelCloseBtn = "//div[@class='close-btn']//i";
    public final static String faqHelpBtn = "//button[@class='faq']";
    public final static String faqHelpBtnTooltipContent = "//div[@class='faq-tip-panel']";
    private final String expectedHikeWidget = "//div[@class='expected_hike_row']";
    private final String expectedHikeTooltip = "//div[@class='expected_hike_row']//div";
    private final String expectedHikeTooltipContent = "//div[text()='Expected hike is based on job seeker data and salary trends for similar roles.']";

    // Recent Search locators - recent search dropdown
    private final String recentSearchHeader = "//div[text()='Recent search']";
    private final String recentSearch = "//li[@class='tuple-wrap recent-search-item']";
    private final String mostRecentSearch = "(//li[@class='tuple-wrap recent-search-item'])[%d]";
    private final String searchItem = "//div[text()='%s']";
    private final String errorMessage = "//div[text()='Please enter a valid boolean query.']";
    private final String modifyBtn = "//span[text()='Modify']";
    private final String modifyKeySkillsBtn = "//button[text()='Modify key skills']";
    private final String searchTime = "//div[@class='rsearch-date']";
    private final String searchedSkillString = "//p[@class='skills-selected-text']";
    private final String recentSearchList = "//div[@class='rsearch-query']";
    private final String talentViewTabTitle = "//p[text()='Get talent insights']";
    private final String toggleSwitch = "//button[@data-testid='toggle-button']";
    private final String locationTitle = "//h2[text()='Candidate location']";
    private final String workExperience = "//p[text()='Work experience']";
    private final String keySkills = "//div[text()='Keywords ']";
    private final String booleanOn = "//button[@data-testid='toggle-button' and @aria-pressed='true']";
    private final String aiSearchAssist = "//button[@data-testid = 'tab-1']//span[text()='AI search assist']";
    private final String designationTitle = "//div[contains(@class,'designation-input-wrapper')]//div[contains(@class,'font-semibold') and text()='Designation']";
    private final String searchCurrentDesignationLabel = "//label[@data-testid='landing-view-search-in-current-designation-checkbox-label']//span[contains(text(),'Search in current designation only')]";
    private final String searchCurrentDesignationCheckbox = "//label[@data-testid='landing-view-search-in-current-designation-checkbox-label']//span[@data-value='false']";
    private final String includeSimilarDesignationsLabel = "//label[@data-testid='landing-view-include-similar-designations-checkbox-label']//span[contains(text(),'Include similar designations')]";
    private final String includeSimilarDesignationsCheckbox = "//label[@data-testid='landing-view-include-similar-designations-checkbox-label']//span[@data-value='true']";
    private final String tryNowButton = "//button[@data-testid='try-now-btn' and normalize-space(text())='Try now']";
    private final String designationTabLeftPane = "//span[text()='Designation']";
    private final String remindMeLaterButton = "//button[@data-testid='search-education-modal-search-now-btn' and normalize-space(text())='Got it']";
    private final String talentPulseText = "//a[text()='Talent Pulse']";
    private final String talentViewText = "//span[text()='Talent insights']";
    private final String switchView = "//div[text()='Switch view']";
    private final String competitorView = "//a[text()='Competitor insights']";
    private final String downloadReport = "//span[text()='Download report']";
    private final String totalCandidates = "//p[contains(.,'Total candidates')]/following-sibling::p[1]";
    private final String medianCTC = "//p[contains(.,'Median CTC')]/following-sibling::p[1]";
    private final String mostCandidatesContainer = "//div[.//p[contains(.,'Most candidates')]]";
    private final String mostCandidatesNumberDesc = ".//p[contains(@class,'text-display-m')]";
    private final String mostCandidatesRole = "//div[p[contains(text(),'Most candidates')]]//p[@id='most-count-role-metric']";
    private final String mostInDemand = "//p[contains(.,'Most in-demand')]/following-sibling::p[1]";

    private final String lblTotalCandidates = "//p[contains(text(),'Total candidates')]";
    private final String lblMedianCTC = "//p[contains(text(),'Median CTC')]";
    private final String lblMostCandidates = "//p[contains(text(),'Most candidates')]";
    private final String lblMostInDemand = "//p[contains(text(),'Most in-demand')]";

    private final String candidatesColumnValues = "//li[contains(@class,'table-data-row')]//div[@class='table-row-item'][2]";
    private final String sortIcon = "//img[@alt='sort']";

    public void pressEscape(){
        generic.pressEscape(page);
    }

    public void clickSortIcon() {
        page.locator(sortIcon).first().click();
    }
    public void waitForSorting() {
        page.waitForTimeout(6000);
    }

    public List<Integer> getCandidateCounts() {
        page.waitForSelector(candidatesColumnValues, new Page.WaitForSelectorOptions().setTimeout(5000));
        Locator candidatesLocator = page.locator(candidatesColumnValues);

        return candidatesLocator.allTextContents()
                .stream()
                .map(text -> text.replaceAll("[^0-9]", "")) // keep only digits
                .filter(s -> !s.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }

    public boolean isTotalCandidatesLabelVisible() {
        return page.locator("xpath=" + lblTotalCandidates).isVisible();
    }

    public boolean isMedianCTCLabelVisible() {
        return page.locator("xpath=" + lblMedianCTC).isVisible();
    }

    public boolean isMostCandidatesLabelVisible() {
        return page.locator("xpath=" + lblMostCandidates).isVisible();
    }

    public boolean isMostInDemandLabelVisible() {
        return page.locator("xpath=" + lblMostInDemand).isVisible();
    }

    public String getTotalCandidates() {
        return generic.getText(page, totalCandidates).trim();
    }

    public String getMedianCTC() {
        return generic.getText(page, medianCTC).trim();
    }

    public String getMostCandidatesNumber() {
        Locator container = page.locator("xpath=" + mostCandidatesContainer);
        if (container.count() == 0) return "";
        Locator number = container.locator("xpath=" + mostCandidatesNumberDesc);
        return number.first().innerText().trim();
    }

    public String getMostCandidatesRole() {
        return generic.getText(page, mostCandidatesRole).trim();
    }

    public String getMostInDemand() {
        return generic.getText(page, mostInDemand).trim();
    }

    public void clickOnDownloadReport(){
        generic.click(page, downloadReport);
        page.waitForTimeout(5000);
    }
    public void clickOnCompetitorView(){
        generic.click(page, competitorView);
    }
    public String getTalentPulseText(){
        return generic.getText(page, talentPulseText);
    }

    public String getTalentViewText(){
        return generic.getText(page, talentViewText);
    }

    public void clickOnSwitchView(){
        generic.click(page, switchView);
    }

    public String getCompetitorViewText(){
        return generic.getText(page, competitorView);
    }
    public void clickDesignationTabLeftPane(){
        generic.click(page, designationTabLeftPane);
    }

    public void clickRemindMeLater() throws Exception {
        String expectedText = "Got it";
        String actualText = generic.getText(page, remindMeLaterButton).trim();
        Assert.assertEquals(actualText, expectedText, "'Got it' button text mismatch");
        generic.click(page, remindMeLaterButton);
    }

    public String getTalentViewButton(){
        return generic.getText(page, talentViewButton);
    }

    public String getSkillsLocationExp() {
        String fullText = generic.getText(page, skillLocationExpWidget);
        return fullText.replace("Modify", "").trim();
    }

    public boolean booleanOn(){
        return generic.isVisible(page,booleanOn);
    }
    public void clickOnViewDetailsButton(String filter){
        filter = filter.toLowerCase();
        generic.click(page, String.format(viewDetailsButton, filter));
    }

    public void clickOnViewDetailsButtonNormal(String filter){
        filter = filter.toLowerCase();
        generic.click(page, String.format(viewDetailsButton2, filter));
    }

    public void clickOnToggleSwitch(){
        generic.click(page,toggleSwitch);
    }

    public void clickOnCandidateLocation(){
        generic.click(page,locationTitle);
    }

    public void clickOnWorkExperience(){
        generic.click(page,workExperience);
    }

    public void clickOnKeySkills(){
        generic.click(page,keySkills);
    }


    public String getDropdownXpath(int i){
        return String.format(dropdownListDynamic, i);
    }

    public String getTalentViewPopUpTitle() {
        return generic.getText(page, talentViewPopUpTitle);
    }

    public String getTalentViewTabTitle() throws Exception{
        return generic.getText(page,talentViewTabTitle);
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

    public boolean talentViewBooleanCheckOff(){
        return generic.isVisible(page,booleanButtonOff);
    }


    public boolean talentViewDefaultMandatoryCheck2(){
        return generic.isVisible(page, talentViewKeySkillsMandatoryChecked);
    }

    public boolean talentViewMandatoryCheck3(){
        return generic.isVisible(page, talentViewKeySkillsMandatoryChecked2);
    }

    public void uncheckMandatorySkillsCheckbox(){
        generic.click(page, talentViewKeySkillsMandatoryChecked);
    }

    public void uncheckMandatorySkillsCheckbox2(){
        generic.click(page, talentViewKeySkillsMandatoryChecked2);
    }

    public boolean talentViewDefaultMandatoryUnCheck(){
        return generic.isVisible(page, talentViewKeySkillsMandatoryUnChecked);
    }

    public boolean talentViewDefaultMandatoryUnCheck2(){
        return generic.isVisible(page, talentViewKeySkillsMandatoryUnChecked2);
    }

    public boolean talentViewSubmitButtonDisable(){
        return generic.isVisible(page, talentViewSubmitButtonDisable);
    }

    public String getAiSearchAssist() throws Exception{
        return generic.getText(page,aiSearchAssist);
    }
    public void clickOnAISearchAssist() throws Exception{
        generic.click(page,aiSearchAssist);
    }

    public boolean isDesignationTitleVisible() {
        return page.locator(designationTitle).isVisible();
    }
    public String getDesignationTitleText() {
        return page.locator(designationTitle).textContent().trim();
    }

    public boolean isSearchCurrentDesignationLabelVisible() {
        return page.locator(searchCurrentDesignationLabel).isVisible();
    }
    public String getSearchCurrentDesignationLabelText() {
        return page.locator(searchCurrentDesignationLabel).textContent().trim();
    }
    public boolean isSearchCurrentDesignationCheckboxUnChecked() {
        return page.locator(searchCurrentDesignationCheckbox).isVisible();
    }

    // === Include similar designations ===
    public boolean isIncludeSimilarDesignationsLabelVisible() {
        return page.locator(includeSimilarDesignationsLabel).isVisible();
    }
    public String getIncludeSimilarDesignationsLabelText() {
        return page.locator(includeSimilarDesignationsLabel).textContent().trim();
    }
    public boolean isIncludeSimilarDesignationsCheckboxChecked() {
        return page.locator(includeSimilarDesignationsCheckbox).isVisible();
    }


    public void talentViewWriteSkills(String skills){
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, skills);
        generic.waitForSelector(page, "//div[@class='drop-layer suggestor-drop-layer  direction-bottom ']//ul[@class='layer-wrap']"); // original dropdown container
        try{
            generic.waitForSelector(page, String.format(keyskillSelect,skills));
        }catch(Exception e){
            generic.clear(page,talentViewAddKeySkills);
            generic.click(page, talentViewAddKeySkills);
            generic.fill(page, talentViewAddKeySkills, skills);
            generic.isVisible(page, String.format(keyskillSelect,skills));
        }
        generic.click(page, String.format(keyskillSelect,skills));
    }

    public void talentViewWriteDesignation(String designation) {
        generic.click(page, designationSearch);
        generic.fill(page, designationSearch, designation);
        generic.waitForSelector(page, DesignationdropDownListTalentView);

        try {
            generic.waitForSelector(page, String.format("//div[@title='%s']", designation));
        } catch (Exception e) {
            generic.clear(page, designationSearch);
            generic.click(page, designationSearch);
            generic.fill(page, designationSearch, designation);
            generic.isVisible(page, String.format("//div[@title='%s']", designation));
        }

        // Select the option
        generic.click(page, String.format("//div[@title='%s']", designation));
    }


    // ======= Location Actions =======
    public void talentViewWriteLocation(String location) {
        generic.click(page, talentViewAddLocations);
        generic.fill(page, talentViewAddLocations, location);
        generic.waitForSelector(page, dropDownListLocationsTalentView);
        try {
            generic.waitForSelector(page, String.format(locationSelect, location));
        } catch (Exception e) {
            // Retry logic if suggestion not loaded initially
            generic.clear(page, talentViewAddLocations);
            generic.click(page, talentViewAddLocations);
            generic.fill(page, talentViewAddLocations, location);
            generic.waitForSelector(page, String.format(locationSelect, location));
        }

        // Select the location from the dropdown
        generic.click(page, String.format(locationSelect, location));
    }

    public void talentViewWriteMinExperience(String minExperience) {
        generic.click(page, talentViewAddMinExperience);
        generic.fill(page, talentViewAddMinExperience, minExperience);
        generic.waitForSelector(page, dropdownListMinExpTalentView);
        try {
            generic.waitForSelector(page, String.format(minExpSelect, minExperience));
        } catch (Exception e) {
            // Retry logic if suggestion not loaded initially
            generic.clear(page, talentViewAddMinExperience);
            generic.click(page, talentViewAddMinExperience);
            generic.fill(page, talentViewAddMinExperience, minExperience);
            generic.waitForSelector(page, String.format(minExpSelect, minExperience));
        }

        // Select the location from the dropdown
        generic.click(page, String.format(minExpSelect, minExperience));
    }

    public void talentViewWriteMaxExperience(String maxExperience) {
        generic.click(page, talentViewAddMaxExperience);
        generic.fill(page, talentViewAddMaxExperience, maxExperience);
        generic.waitForSelector(page, dropdownListMaxExpTalentview);
        try {
            generic.waitForSelector(page, String.format(maxExpSelect, maxExperience));
        } catch (Exception e) {
            // Retry logic if suggestion not loaded initially
            generic.clear(page, talentViewAddMaxExperience);
            generic.click(page, talentViewAddMaxExperience);
            generic.fill(page, talentViewAddMaxExperience, maxExperience);
            generic.waitForSelector(page, String.format(maxExpSelect, maxExperience));
        }

        // Select the location from the dropdown
        generic.click(page, String.format(maxExpSelect, maxExperience));
    }

    private boolean isSkillPayload(Response response) {
        try {
            String body = response.text();
            return body.contains("\"name\""); // adjust if you have a better marker
        } catch (Exception e) {
            return false;
        }
    }





    public boolean isVisibleSkillPopUp(String skill){
        return generic.isVisible(page, String.format(typedSkillVisible, skill));
    }

    public boolean isVisibleLocationPopUp(String location) {
        return generic.isVisible(page, String.format(typedLocationVisible, location));
    }

    public boolean isVisibleMinExpPopUp(String location) {
        return generic.isVisible(page, String.format(typedMinExpVisible, location));
    }

    public boolean isVisibleMaxExpPopUp(String location) {
        return generic.isVisible(page, String.format(typedMaxExpVisible, location));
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
    }
    //    public boolean checkBooleanOperators(String operators){
////        generic.click(page, talentViewAddKeySkills);
////        generic.fill(page, talentViewAddKeySkills, "Python");
////        page.waitForLoadState();
//        return generic.isVisible(page, String.format(booleanSearchOption,operators));//generic.isVisible(page, String.format(booleanSearchOption,Boolean));
//    }
    public boolean checkBooleanOperators(String operatorText) {
        return generic.isVisible(page, String.format(booleanSearchOption, operatorText));
    }

    public boolean checkBooleanSearchOptionTitle(){
        return generic.isVisible(page, booleanSearchOptionTitle);
    }

    public boolean checkNotFoundButton(String skill){
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, skill);
        generic.waitForSelector(page, notFoundResult);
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
        generic.pressEnter(page);
    }

    public void clickOnEntireResumeSearch(){
        generic.click(page, entireResumeChecked);
    }
    public boolean entireResumeCheckedVerify(){
        return generic.isVisible(page, entireResumeChecked);
    }

    public boolean entireResumeUncheckedVerify(){
        return generic.isVisible(page, entireResumeUnCheck);
    }

    public void clickOnSubmitButton(){
        generic.click(page, talentViewButtonPopUpSubmitButton);
    }
    public void clickTryNow() throws Exception {
        String expectedText = "Try now";
        String actualText = generic.getText(page, tryNowButton).trim();
        Assert.assertEquals(actualText, expectedText, "'Try now' button text mismatch");
        generic.click(page, tryNowButton);
    }


    public boolean verifyKeySkillsInHomePage(String arr){
        String[] words = arr.split(",");
        generic.waitForSelector(page,String.format(skillCheckInSkillWidget,words[0]) );
        for(int i = 0; i < words.length; i++){
            if(!generic.isVisible(page, String.format(skillCheckInSkillWidget,words[i]))){
                return false;
            }
        }
        return true;
    }

    public boolean verifyTagsInHomePage(String commaSeparatedValues) {
        String[] tags = commaSeparatedValues.split(",");
        String actualText = getSkillsLocationExp();
        System.out.println(actualText);
        for (String tag : tags) {
            String trimmedTag = tag.trim();
            if (!actualText.contains(trimmedTag)) {
                System.out.println("❌ Tag not found on homepage: " + trimmedTag);
                return false;
            }
        }
        return true;
    }

    private String normalizeExpression(String expression) {
        return expression
                .replaceAll("(?i)AND", " AND ")
                .replaceAll("(?i)OR", " OR ")
                .replaceAll("\\(", " ( ")
                .replaceAll("\\)", " ) ")
                .replaceAll("\\s+", " ") // clean extra spaces
                .trim();
    }

    public boolean verifyTagsInHomePage2(String commaSeparatedValues) {
        String[] tags = commaSeparatedValues.split(",");
        String actualText = normalizeExpression(getSkillsLocationExp());
        System.out.println("Final Text:" + actualText);
        for (String tag : tags) {
            String trimmedTag = tag.trim();
            if (!actualText.contains(trimmedTag)) {
                System.out.println("❌ Tag not found on homepage: " + trimmedTag);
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
    }

    public boolean checkLocationFilter(String locations){
        try{
            ArrayList<String> location = new ArrayList<>(Arrays.asList(locations.split(" ")));

            generic.waitForSelector(page, String.format(talentViewLocationList, "city"));
            ArrayList<String> list = page.locator(String.format(talentViewLocationList, "city"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            Collections.sort(location);
            return list.equals(location);
        } catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }
    //page.waitForCondition(()->generic.isVisible(page, String.format(keyskillSelect,skills)));
    public List<List<String>> getListOfLocation(){
        try{
            generic.waitForSelector(page, String.format(talentViewLocationList, "city"));
            ArrayList<String> locatorLocation = page.locator(String.format(talentViewLocationList, "city")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(talentViewLocationList, "cands"));
            ArrayList<String> locatorCandidate = page.locator(String.format(talentViewLocationList, "cands")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(talentViewLocationList, "perc"));
            ArrayList<String> locatorPercentage = page.locator(String.format(talentViewLocationList, "perc")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            List<List<String>> finalList = new ArrayList<>();
            finalList.add(locatorLocation);
            finalList.add(locatorCandidate);
            finalList.add(locatorPercentage);

            return finalList;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    public List<List<String>> getListOfSubSectionInfo(String typeOfFilter){

        try{
            generic.click(page, String.format(clickOnSubSection, typeOfFilter));

            generic.waitForSelector(page, String.format(getListSubSectionInfo, "1"));
            ArrayList<String> locatorLocation = page.locator(String.format(getListSubSectionInfo, "1")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(getListSubSectionInfo, "2"));
            ArrayList<String> locatorCandidate = page.locator(String.format(getListSubSectionInfo, "2")).all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(getListSubSectionInfo, "3"));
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
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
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
            throw new IndexOutOfBoundsException(e.getMessage());
        } catch (NumberFormatException e) {
            throw new NumberFormatException(e.getMessage());
        } catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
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
            throw new IndexOutOfBoundsException(e.getMessage());
        } catch (NumberFormatException e) {
            throw new NumberFormatException(e.getMessage());
        } catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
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
        String[] industries = industry.split(",");
        generic.waitForSelector(page, talentViewIndustrySearch);
        generic.click(page, talentViewIndustrySearch);
        for(String indus : industries) {

            generic.fill(page, talentViewIndustrySearch, indus);
            generic.waitForSelector(page,String.format(talentViewLocationSelect, indus) );
            generic.click(page, String.format(talentViewLocationSelect, indus));
        }
    }

    public boolean checkIndustryFilter(String industry){
        try{
            ArrayList<String> industries = new ArrayList<>(Arrays.asList(industry.split(",")));
            Collections.sort(industries);


            generic.waitForSelector(page, industryHomePage);
            ArrayList<String> list = page.locator(industryHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return industries.equals(list);
        } catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }

    }
    public List<List<String>> getIndustriesInfoHomePage() throws InterruptedException{
        try{
            List<List<String>> finalList = new ArrayList<>();

            generic.waitForSelector(page, industryHomePage);
            ArrayList<String> IndustryType = page.locator(industryHomePage).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));


            generic.waitForSelector(page, industryHomePageCandidate);
            ArrayList<String> IndustryCandidate = page.locator(industryHomePageCandidate).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));


            generic.waitForSelector(page, industryHomePagePercentage);
            ArrayList<String> IndustryPercentage = page.locator(industryHomePagePercentage).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));


            generic.waitForSelector(page, industryMedianSalary);
            ArrayList<String> IndustryMedian = page.locator(industryMedianSalary).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
            IndustryMedian.remove(0);


            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            finalList.add(IndustryMedian);
            return finalList;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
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
            ArrayList<String> institute = new ArrayList<>(Arrays.asList(institutes.split(",")));
            Collections.sort(institute);


            generic.waitForSelector(page,insituteNameHomePage );
            ArrayList<String> list = page.locator(insituteNameHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return institute.equals(list);
        } catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    public List<String> getListOfInstituteHomePage(){
        //insituteNameHomePage
        try{
            generic.waitForSelector(page, insituteNameHomePage);

            List<String> instituteName = page.locator(insituteNameHomePage).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));


            return instituteName;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        }
    }

    public boolean compareInstituteLists(List<String> homePage, List<List<String>> SubSectionPage){
        return homePage.equals(SubSectionPage.get(0));
    }

    public void clickOnMoreFilterButton(){
        if(generic.isVisible(page, removeCallThisCandidateWidget)) generic.click(page,removeCallThisCandidateWidget);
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


            generic.waitForSelector(page, String.format(companyHomePageList, "row-1"));
            ArrayList<String> IndustryType = page.locator(String.format(companyHomePageList, "row-1")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(companyHomePageList, "value"));
            ArrayList<String> IndustryCandidate = page.locator(String.format(companyHomePageList, "value")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(companyHomePageList, "percentage"));
            ArrayList<String> IndustryPercentage = page.locator(String.format(companyHomePageList, "percentage")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            return finalList;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }
    public boolean checkCompanyFilter(String companies){
        try{
            ArrayList<String> company = new ArrayList<>(Arrays.asList(companies.split(",")));
            Collections.sort(company);

            generic.waitForSelector(page, String.format(companyHomePageList, "row-1"));
            ArrayList<String> list = page.locator(String.format(companyHomePageList, "row-1"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return company.equals(list);
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }
    public List<List<String>> getDesignationInfoHomePage(){
        try{
            List<List<String>> finalList = new ArrayList<>();



            generic.waitForSelector(page, String.format(designationHomePageList, "name"));
            ArrayList<String> IndustryType = page.locator(String.format(designationHomePageList, "name")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(designationHomePageList, "cands"));
            ArrayList<String> IndustryCandidate = page.locator(String.format(designationHomePageList, "cands")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(designationHomePageList, "perc"));
            ArrayList<String> IndustryPercentage = page.locator(String.format(designationHomePageList, "perc")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            return finalList;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }
    public boolean checkDesignationFilter(String role){
        try{
            ArrayList<String> company = new ArrayList<>(Arrays.asList(role.split(",")));
            Collections.sort(company);

            generic.waitForSelector(page, String.format(designationHomePageList, "name"));
            ArrayList<String> list = page.locator(String.format(designationHomePageList, "name"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return company.equals(list);
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }


    public List<List<String>> getDepartmentInfoHomePage() throws InterruptedException{
        try{
            List<List<String>> finalList = new ArrayList<>();



            generic.waitForSelector(page, String.format(departmentHomePageList, "name"));
            ArrayList<String> IndustryType = page.locator(String.format(departmentHomePageList, "name")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(departmentHomePageList, "cands"));
            ArrayList<String> IndustryCandidate = page.locator(String.format(departmentHomePageList, "cands")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            generic.waitForSelector(page, String.format(departmentHomePageList, "perc"));
            ArrayList<String> IndustryPercentage = page.locator(String.format(departmentHomePageList, "perc")).all().stream()
                    .map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

            finalList.add(IndustryType);
            finalList.add(IndustryCandidate);
            finalList.add(IndustryPercentage);
            return finalList;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }
    public boolean checkDepartmentFilter(String Department){
        ArrayList<String> depart = new ArrayList<>(Arrays.asList(Department.split(",")));
        Collections.sort(depart);

        try{

            generic.waitForSelector(page, String.format(departmentHomePageList, "name"));
            ArrayList<String> list = page.locator(String.format(departmentHomePageList, "name"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            Collections.sort(list);
            return depart.equals(list);
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean checkInfoCardLength(){
        try{
            generic.waitForSelector(page,infoCard );
            ArrayList<String> list = page.locator(infoCard)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));

            return list.size() == 4;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean checkInfoCardContent(String listOfContent){


        try{
            ArrayList<String> listOfExpectedContent = new ArrayList<>(Arrays.asList(listOfContent.split(",")));
            generic.waitForSelector(page, infoCardContent);
            ArrayList<String> list = page.locator(infoCardContent)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(listOfExpectedContent);
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean checkLengthOfCompanyWidget(){

        try{
            generic.waitForSelector(page, companyNameWidget);
            ArrayList<String> list = page.locator(companyNameWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    //designationNameWidget

    public boolean checkLengthOfDesignationWidget(){

        try{
            generic.waitForSelector(page, designationNameWidget);
            ArrayList<String> list = page.locator(designationNameWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean noticePeriodContentCheck(String noticePeriodContent){
        ArrayList<String> arr = new ArrayList<>(Arrays.asList(noticePeriodContent.split(",")));

        try{
            generic.waitForSelector(page, noticePeriodWidget);
            ArrayList<String> list = page.locator(noticePeriodWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(arr);
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }

    }

    public boolean noticePeriodLengthCheck(){
        try{
            generic.waitForSelector(page,noticePeriodWidget );
            ArrayList<String> list = page.locator(noticePeriodWidget)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean widgetContentCheck(String listOfContent){
        ArrayList<String> arr = new ArrayList<>(Arrays.asList(listOfContent.split(",")));

        try{
            generic.waitForSelector(page, widgetContent);
            ArrayList<String> list = page.locator(widgetContent)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(arr);
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean departmentWidgetLengthCheck(){
        try{
            generic.waitForSelector(page, String.format(departmentHomePageList, "name"));
            ArrayList<String> list = page.locator(String.format(departmentHomePageList, "name"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean industryWidgetLengthCheck(){

        try{
            generic.waitForSelector(page,industryHomePage );
            ArrayList<String> list = page.locator(industryHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 7;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public String widgetTitleCheck(String widgetName){
        return Arrays.asList(generic.locateByXpath(page, String.format(widgetTitle, widgetName)).innerText().split("\n")).get(0);
    }

    public boolean courseLengthCheck(){
        try{
            generic.waitForSelector(page, courseHomePage);
            ArrayList<String> list = page.locator(courseHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }
    public boolean checkCompanyLength(){
        try{
            generic.waitForSelector(page, String.format(talentViewLocationList, "city"));
            ArrayList<String> list = page.locator(String.format(talentViewLocationList, "city"))
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5;
        }catch (NullPointerException e) {
            throw new NullPointerException(e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }



    public boolean checkCourseSubtitleWidget(String listOfContent){

        ArrayList<String> arr = new ArrayList<>(Arrays.asList(listOfContent.split(",")));

        try
        {
            generic.waitForSelector(page, courseWidgetSubtitletest);
            ArrayList<String> list = page.locator(courseWidgetSubtitle)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.equals(arr);
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public boolean instituteLengthCheck(){

//        page.waitForCondition(()-> page.isVisible(insituteNameHomePage));
        try{
            generic.waitForSelector(page, insituteNameHomePage);
            ArrayList<String> list = page.locator(insituteNameHomePage)
                    .all().stream()
                    .map(Locator::innerText)
                    .collect(Collectors.toCollection(ArrayList::new));
            return list.size() == 5;
        }catch(NullPointerException npe){
            throw new NullPointerException(npe.getMessage());
        }
    }

    public void searchOnExperienceFilter(String min, String max){
        generic.click(page, String.format(experienceMinSearchDropDown, min));
        generic.click(page, String.format(experienceMaxSearchDropDown,max));
    }

    public void clickOnExperienceFilterHistogram(String histogramNumber){
        generic.click(page, String.format(talentViewExperienceFilterHistogram, histogramNumber));
    }

    public void searchOnAbsoluteCTCFilter(String min, String max){
        generic.click(page, String.format(absoluteMinCTC, min));
        generic.click(page, String.format(absoluteMaxCTC,max));
    }

    public String getVisibleExperienceFilterText() {
        return page.locator("//div[@id='experienceFilter']//span").innerText().trim();
    }




    public boolean checkNormalFlowOfPage(){
        return courseLengthCheck() && checkInfoCardLength() && checkLengthOfCompanyWidget() && checkLengthOfDesignationWidget();
    }

//    public boolean checkCurrentPageURL(String url){
//        String currURL = generic.assertHasURL();
//    }

    public boolean verifyUbaEvents(JSONObject data, String path, String testcaseName, String eventName) throws InterruptedException {
        DataFormatter dataOps = new DataFormatter();
        JSONObject expecDataForTopKeywordsViewAllDate = dataOps.createExpectedData(path,testcaseName,eventName);
        String completeResults=dataOps.compareEventData(data, expecDataForTopKeywordsViewAllDate, testcaseName,path,eventName,"Staging", 0);
        String envir = getConfigProperties("TestorLive");
        String expected;
        if(envir.equals("live"))
            expected="|| collector service failed with the error message: nullstring expected but value coming of different type for key:searchParams";
        else
            expected="string expected but value coming of different type for key:searchParams";
        return completeResults.replace(expected,"").equals("");
    }

    public String getCurrentTestCaseName() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        return stackTrace[2].getMethodName().substring(0, 31); // testcaseName == ubaSheetName(can be only 31 char long hence trimmed).
    }

    public String getConfigProperties(String key)
    {
        InputStream input;
        prop = new Properties();
        try {
            input = TalentViewPage.class.getClassLoader().getResourceAsStream("Config.properties");
            if (input == null) {
                throw new FileNotFoundException("Config.properties not found in classpath");
            }
            prop.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        };
        return prop.getProperty(key);
    }

    public boolean checkSortingInDetailedPage(){
        generic.waitForSelector(page, candidateSortingCheck);

        List<Integer> originalList = removeComma(page.locator(candidateSortingCheck).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new)));
        List<Integer> expectedList = removeComma(page.locator(candidateSortingCheck).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new)));

        expectedList.sort(Collections.reverseOrder());

        List<Integer> wrongSortingIndex = new ArrayList<>();

        for(int i = 0; i < originalList.size(); i++){
            if(!expectedList.get(i).equals(originalList.get(i))){
                wrongSortingIndex.add(i);
            }
        }
        if(!wrongSortingIndex.isEmpty()){
            System.out.println("Sorting is wrong in the following index --> " + wrongSortingIndex);
        }

        return wrongSortingIndex.isEmpty();
    }

    public List<Integer> removeComma(List<String> arr){
        List<Integer> newArray = new ArrayList<>();
        for(String str : arr){
            StringBuilder sb = new StringBuilder();
            for(char ch : str.toCharArray()){
                if(ch!=','){
                    sb.append(ch);
                }
            }
            int number = Integer.parseInt(sb.toString());
            newArray.add(number);
        }
        return newArray;
    }

    public void clickOnLeftPaneButton(String filter){
        generic.waitForSelector(page, String.format(leftPaneButton, filter));
        generic.click(page, String.format(leftPaneButton, filter));
    }

    public boolean checkExpSorting(String listOfContent){
        generic.waitForSelector(page, expListOfContent);
        List<String> actualList = page.locator(expListOfContent).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

        List<String> expectedList = Arrays.asList(listOfContent.split(","));

        return Objects.equals(actualList,expectedList);
    }

    public boolean checkExpSortingRow(String list){
        generic.waitForSelector(page, expListInRow);
        List<String> actualList = page.locator(expListInRow).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
        actualList = actualList.subList(0,9);
        List<String> expectedList = Arrays.asList(list.split(","));

        return Objects.equals(actualList,expectedList);
    }

    public boolean checkNullInTheListOfDropdown(String dropdownListXpath){
        generic.waitForSelector(page, getListInDropDown);
        page.waitForSelector(getListInDropDown, new Page.WaitForSelectorOptions()
                .setState(WaitForSelectorState.VISIBLE));
//        Locator dropdown = page.locator(dropdownList);
        Locator dropdown = page.locator(dropdownListXpath);
        int previousItemCount = 0;
        int currentItemCount;

        do {
            currentItemCount = page.locator(getListInDropDown).count();

            dropdown.evaluate("dropdown => dropdown.scrollTop = dropdown.scrollHeight");

            page.waitForTimeout(1000);
        } while (currentItemCount > previousItemCount && (previousItemCount = currentItemCount) >= 0);

        List<String> l2 = page.locator(getListInDropDown).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
        return !l2.contains("");
    }

    public List<String> getLocationsInFilterDropdown() {
        return page.locator(getListInDropDown)
                .allTextContents()
                .stream()
                .map(String::trim)
                .collect(Collectors.toList());
    }

    public String getCurrentFunctionName() {
        // Get the stack trace
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

        // The calling method is at index 2
        // (Index 0 is getStackTrace itself, index 1 is getCurrentFunctionName)
        if (stackTrace.length > 2) {
            return stackTrace[2].getMethodName();
        }

        return "Unknown";
    }

    public String getPageUrl(){
        return generic.page.url();
    }

    public boolean checkDemandColumnVisibility(){
        generic.waitForLoadstate(page);
        System.out.println("waiting for demand column heading...");
        try{
            generic.waitForSelector(page, demandColumnHeading);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        return generic.isVisible(page, demandColumnHeading);
    }

    public boolean checkDemandColumnHidden(){
        generic.waitForLoadstate(page);
        return generic.isHidden(page, demandColumnHeading);
    }

    public boolean checkSupplyColumnHeadingVisibility(){
        System.out.println("waiting for supply column heading...");
        try{
            generic.waitForSelector(page, supplyColumnHeading);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return generic.isVisible(page, supplyColumnHeading);
    }

    public boolean checkColumnVisibility(String colName){
        System.out.println("waiting for " + colName + " column ....");
        try{
            generic.waitForSelector(page, String.format(columnHeading, colName));
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        return generic.isVisible(page, String.format(columnHeading, colName));
    }

    public String getDemandColumnHeading(){
        return generic.getText(page, demandColumnHeading);
    }

    public String getSupplyColumnHeading(){
        return generic.getText(page, supplyColumnHeading);
    }

    public String getColumnHeading(String colName) {
        return generic.getText(page, String.format(columnHeading, colName));
    }

    public boolean verifyTotalCandidatesCount(){
        int totalCount = 0;
        try {
            generic.waitForSelector(page,totalCandidatesCount);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        List<Locator> totalCandidates = generic.locateByXpath(page, totalCandidatesCount).all();
        for (Locator totalCandidate : totalCandidates) {
            int count = Integer.parseInt(totalCandidate.textContent().replaceAll(",", "").trim());
            totalCount += count;
            System.out.println("count: " + count);
            if (totalCount >= 10000) {
                System.out.println("Total count:" + totalCount);
                System.out.println("--- total count verified ---");
                return true;
            }
        }
        return false;
    }

    public boolean verifyTotalCandidatesCountHidden(){
        int totalCount = 0;
        try {
            generic.waitForSelector(page,totalCandidatesCount);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        List<Locator> totalCandidates = generic.locateByXpath(page, totalCandidatesCount).all();
        for (Locator totalCandidate : totalCandidates) {
            int count = Integer.parseInt(totalCandidate.textContent().replaceAll(",", "").trim());
            totalCount += count;
            if (totalCount >= 10000) {
                return false;
            }
        }

        System.out.println("Total count:" + totalCount);
        System.out.println("--- total count verified ---");
        return true;
    }

    public boolean verifySupplyDataCountVisible(){
        List<Locator> totalCandidates = generic.locateByXpath(page, totalCandidatesCount).all();
        List<Locator> growthData = generic.locateByXpath(page, supplyColumnData).all();
        for(int i=0;i<totalCandidates.size();i++){
            int count = Integer.parseInt(totalCandidates.get(i).textContent().replaceAll(",", "").trim());
            if(count >= 100){
                if(growthData.get(i).textContent().contains("-")){
                    System.out.println(i+1 + "th row: " + count + " -> " + growthData.get(i).textContent());
                    return false;
                }
            }
        }
        System.out.println("--- supply data verified ---");
        return true;
    }

    public boolean verifySupplyDataCountHidden(){
        List<Locator> totalCandidates = generic.locateByXpath(page, totalCandidatesCount).all();
        List<Locator> growthData = generic.locateByXpath(page, supplyColumnData).all();
        for(int i=totalCandidates.size()-1;i>=0;i--){
            int count = Integer.parseInt(totalCandidates.get(i).textContent().replaceAll(",", "").trim());
            if(count < 100){
                if(!growthData.get(i).textContent().contains("-")){
                    System.out.println(i+1 + "th row: " + count + " -> " + growthData.get(i).textContent());
                    return false;
                }
            }
        }
        System.out.println("--- supply data verified ---");
        return true;
    }

    public Map<String,String> getDemandData(){
        Map<String, String> demandData = new HashMap<>();

        try {
            generic.waitForSelector(page, firstColumnList);
        } catch (Exception e){
            throw new RuntimeException(e);
        }

        List<String> firstColumnDataList = generic.locateByXpath(page, firstColumnList).allTextContents();
        List<String> demandColumnDataList= generic.locateByXpath(page, demandList).allTextContents();

        for(int i=0;i<firstColumnDataList.size();i++){
            String key = firstColumnDataList.get(i).trim();
            String value = demandColumnDataList.get(i).trim();
            demandData.put(key.toUpperCase().trim(),value.toUpperCase());
        }

        return demandData;
    }

    public Map<String,String> getSupplyData(){
        Map<String, String> supplyData = new HashMap<>();

        try {
            generic.waitForSelector(page, firstColumnList);
        } catch (Exception e){
            throw new RuntimeException(e);
        }

        List<String> firstColumnDataList = generic.locateByXpath(page, firstColumnList).allTextContents();
        List<String> supplyColumnDataList = generic.locateByXpath(page, supplyList).allTextContents();
        List<Locator> totalCandidates = generic.locateByXpath(page, totalCandidatesCount).all();

        for(int i=0;i<firstColumnDataList.size();i++){
            String key = firstColumnDataList.get(i).trim();
            String value = supplyColumnDataList.get(i).trim();
            int count = Integer.parseInt(totalCandidates.get(i).textContent().replaceAll(",", "").trim());

            if(count > 100){
                if(value.endsWith("%")){
                    value = value.replace("%", "") + ".0";
                }
                supplyData.put(key.toUpperCase().trim(),value);
            }
        }

        return supplyData;
    }

    public void searchInputDashboard(String inputName, String location){
        generic.locateByXpath(page, String.format(searchInputField, inputName)).click();
        generic.fill(page, String.format(searchInputField, inputName), location);
    }

    public boolean verifySupplyData(){
        List<Locator> totalCandidates = generic.locateByXpath(page, totalCandidatesCount).all();
        List<Locator> growthData = generic.locateByXpath(page, supplyColumnData).all();
        for(int i=0;i<totalCandidates.size();i++){
            int count = Integer.parseInt(totalCandidates.get(i).textContent().replaceAll(",", "").trim());
            if(count >= 100){
                if(growthData.get(i).textContent().contains("-")){
                    System.out.println(i+1 + "th row: " + count + " -> " + growthData.get(i).textContent());
                    return false;
                }
            } else{
                if(!growthData.get(i).textContent().contains("-")){
                    System.out.println(i+1 + "th row: " + count + " -> " + growthData.get(i).textContent());
                    return false;
                }
            }
        }
        System.out.println("--- supply data verified ---");
        return true;
    }

    public boolean checkDemandColumnNotEmpty(){
        List<String> demandColumnData= generic.locateByXpath(page, demandList).allTextContents();
        boolean containsValidDemand = false;
        boolean allDash = true;
        for (String demand: demandColumnData){
            if(demand.trim().contains("Very High")
                    || demand.trim().contains("High") || demand.trim().contains("Medium") || demand.trim().contains("Low")){
                containsValidDemand = true;
            }
            if(!demand.trim().contains("-")){
                allDash = false;
            }
        }
        return containsValidDemand && !allDash;
    }

    public boolean verifyChildData(Map<String, String> apiDataMap, Map<String, String> dataMap, Map<String,String> supplyDataMap) {
        boolean isValid = true;

        for (String key : apiDataMap.keySet()) {
            if (dataMap.containsKey(key)) {
                String parentValue = dataMap.get(key);
                String childValue = apiDataMap.get(key);
                // String supplyDataValue = supplyDataMap.get(key);
                if (!parentValue.equals(childValue)) {
                    isValid = false;
                    System.out.println("Mismatch for key: " + key + ". Parent value: " + parentValue + ", Child value: " + childValue);
                }
            } else {
                isValid = false;
                System.out.println("Key not found in parent map: " + key);
            }
        }

        return isValid;
    }

    public boolean verifySupplyChildData(Map<String, String> apiDataMap, Map<String, String> dataMap) {
        boolean isValid = true;

        for (String key : apiDataMap.keySet()) {
            if (dataMap.containsKey(key)) {
                String parentValue = dataMap.get(key);
                String childValue = apiDataMap.get(key);
                if (!parentValue.equals(childValue)) {
                    isValid = false;
                    System.out.println("Mismatch for key: " + key + ". Parent value: " + parentValue + ", Child value: " + childValue);
                }
            }
        }

        return isValid;
    }

    public boolean checkRemainingParentKeys(Map<String, String> apiDataMap, Map<String, String> dataMap) {
        boolean isValid = true;

        for (String key : dataMap.keySet()) {
            if (!apiDataMap.containsKey(key)) {
                String parentValue = dataMap.get(key);
                if (!"-".equals(parentValue)) {
                    isValid = false;
                    System.out.println("Key " + key + " in parent map has a value other than '-': " + parentValue);
                }
            }
        }

        return isValid;
    }

    public String getSupplyTooltipContent(){
        try {
            generic.waitForSelector(page, totalCandidatesCount);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        generic.hover(page, supplyTooltip);
        String content = generic.getText(page, supplyTooltipContent);
        return content;
    }

    public String getDemandTooltipContent(){
        try {
            generic.waitForSelector(page, totalCandidatesCount);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        generic.hover(page, demandTooltip);
        String content = generic.getText(page, demandTooltipContent);
        return content;
    }

    public void clickOnResetFiltersButton(){
        try {
            generic.waitForSelector(page, resetFilterBtn);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        generic.click(page, resetFilterBtn);
    }

    // FAQ story: tooltip and help button methods

    public boolean checkSearchInEntireResumeTooltipVisible(){ return generic.isVisible(page, searchInEntireResumeTooltip); }

    public String getSearchInEntireResumeTooltipContent(){
        generic.hover(page, searchInEntireResumeTooltip);
        return generic.getText(page, searchInEntireResumeTooltipContent);
    }

    public String getBooleanModelHeading(){
        return generic.getText(page, booleanModelHeading);
    }

    public String getBooleanModelDescriptionContent(){
        return generic.getText(page, booleanModel).substring(19);
    }

    public boolean checkBooleanModelCrossVisible(){ return generic.isVisible(page, booleanModelCloseBtn); }

    public boolean checkBooleanModelVisible(){
        return generic.isVisible(page, booleanModel);
    }

    public void openBooleanTooltipModel(){
        generic.click(page, booleanOffTooltip);
    }

    public void closeBooleanTooltipModel(){
        generic.click(page, booleanModelCloseBtn);
    }

    public boolean checkHelpBtnVisibility(){
        generic.waitForTimeout(page, 1000);
        return generic.isVisible(page, faqHelpBtn);
    }

    public String getFaqHelpBtnTooltipContent(){
        generic.hover(page, faqHelpBtn);
        return generic.getText(page, faqHelpBtnTooltipContent);
    }

    public String getExpectedHikeTooltipContent(){
        try {
            generic.waitForSelector(page, expectedHikeTooltip);
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        generic.hover(page, expectedHikeTooltip);
        return generic.getText(page, expectedHikeTooltipContent);
    }

    public boolean checkExpectedHikeTooltipVisible(){
        try {
            generic.waitForSelector(page, expectedHikeWidget);
        } catch (Exception e){
            throw new NoSuchElementException("Experience widget not visible.");
        }
        return generic.isVisible(page, expectedHikeTooltip);
    }

    // Recent Search Methods
    public void navigateToSearchDropdown(){
        generic.click(page, talentViewButton);
        generic.click(page, talentViewAddKeySkills);
    }

    public void navigateToSearchDropdown2(){
        generic.click(page, talentViewAddKeySkills);
    }

    public String getRecentSearchFromDropdown(int searchIdx) {
        try {
            generic.waitForSelector(page, recentSearchHeader);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String recentSearchString = generic.getText(page, String.format(mostRecentSearch, searchIdx));
        return recentSearchString.substring(0, getSearchBreakPointIndex(recentSearchString));
    }

    public int getSearchBreakPointIndex(String recentSearchString) {
        Pattern pattern = Pattern.compile(".*?(just now|-?\\d+s ago|-?\\d+min ago|-?\\d+h ago|-?\\d+d ago)$");
        Matcher matcher = pattern.matcher(recentSearchString);
        if (matcher.find()) {
            return matcher.start(1);
        }
        return recentSearchString.length();
    }

    public boolean checkRecentSearchDropdownVisible(){
        return generic.isVisible(page, recentSearchHeader);
    }

    public void clickOnMostRecentSearch(){
        generic.click(generic.locateByXpath(page, recentSearch).first());
    }

    public void clickOnRecentSearch(String searchText){
        generic.click(generic.locateByXpath(page, String.format(searchItem, searchText)));
    }

    public boolean checkDefaultSearchPersistence(){
        return talentViewBooleanCheckOff() && entireResumeCheckedVerify() && talentViewDefaultMandatoryCheck2();
    }

    public boolean checkNonBooleanStrongSearchPersistence(){
        return talentViewBooleanCheckOff() && entireResumeUncheckedVerify() && talentViewMandatoryCheck3();
    }

    public boolean checkNonBooleanWeakSearchPersistence(){
        return talentViewBooleanCheckOff() && entireResumeCheckedVerify() && talentViewDefaultMandatoryUnCheck2();
    }

    public boolean checkBothUncheckedNonBooleanSearchPersistence(){
        return talentViewBooleanCheckOff() && entireResumeUncheckedVerify() && talentViewDefaultMandatoryUnCheck2();
    }

    public boolean checkStrongBooleanSearchPersistence(){
        System.out.println(!talentViewBooleanCheckOff());
        System.out.println(entireResumeCheckedVerify());
        System.out.println(talentViewMandatoryCheck3());
        return !talentViewBooleanCheckOff() && entireResumeCheckedVerify() && talentViewMandatoryCheck3();
    }

    public boolean checkWeakBooleanSearchPersistence(){
        return !talentViewBooleanCheckOff() && entireResumeUncheckedVerify() && talentViewDefaultMandatoryUnCheck();
    }

    public boolean checkSkillRepetitionInDropdown(String skill){
        return generic.locateByXpath(page, String.format(searchItem, skill)).count() == 1;
    }

    public Locator getAllRecentSearchesList(){
        return generic.locateByXpath(page, recentSearch);
    }

    public boolean verifySearchLists() {
        List<String> beforeReloadSearchList = getAllRecentSearchesList().allTextContents();
        generic.reload(page);

        navigateToSearchDropdown();
        List<String> afterReloadSearchList = getAllRecentSearchesList().allTextContents();
        for (int i=0;i<beforeReloadSearchList.size();i++){
            String beforeSearch = beforeReloadSearchList.get(i);
            String afterSearch = afterReloadSearchList.get(i);
            if(!beforeSearch.contains(afterSearch)){
                System.out.println(beforeSearch);
                System.out.println(afterSearch);
                return false;
            }
        }
        return true;
    }

    public boolean checkInvalidSearchErrorVisible(){
        return generic.isVisible(page, errorMessage);
    }

    public void clickModifyButton(){
        generic.click(page, modifyBtn);
    }

    public void clickOnModifyKeySkillsButton(){
        generic.click(page, modifyKeySkillsBtn);
    }

    public boolean checkValidSearchExecutionTime() {
        List<String> searchExecutionDates = generic.locateByXpath(page, searchTime).allTextContents();

        String validTimeRegex = "^(\\-?)(just now|[1-9]s ago|[1-5][0-9]s ago|[1-9]min ago|[1-5][0-9]min ago|[1-9]h ago|1[0-9]h ago|2[0-3]h ago|[1-6]d ago)$";

        for (String searchDate : searchExecutionDates) {
            if (!searchDate.trim().matches(validTimeRegex)) {
                return false;
            }
        }

        return true;
    }

    public boolean checkSkillsFilledInSuggester(String skill1, String skill2){
        return isVisibleSkillPopUp(skill1) && isVisibleSkillPopUp(skill2);
    }

    public String getSearchedSkillsString(){
        String skillsText = generic.getText(page, searchedSkillString);
        return skillsText.substring(0,skillsText.length()-6);
    }

    public String modifySkillString(String str){
        return str.replace(",", " and");
    }

    public boolean validateRecentSearchDataAndTime(JSONArray response) {
        boolean isValidQuery = true, isValidTime = true;
        navigateToSearchDropdown2();

        Set<String> searchSet = new LinkedHashSet<>(generic.locateByXpath(page, recentSearchList).allTextContents());
        Map<String, String> searchTimeMap = new HashMap<>();

        List<String> searchExecutionDates = generic.locateByXpath(page, searchTime).allTextContents();
        Iterator<String> uiTimeIterator = searchExecutionDates.iterator();

        for (String query : searchSet) {
            if (!uiTimeIterator.hasNext()) break;
            searchTimeMap.put(query, uiTimeIterator.next());
        }

        Map<String, String> latestApiQueries = new HashMap<>();

        for (int i = 0; i < response.length(); i++) {
            JSONObject searchData = response.getJSONObject(i);
            JSONArray queryArray = searchData.getJSONArray("query");
            String queryDate = searchData.getString("querySearchDate");

            String formattedQuery = joinQuery(queryArray).trim();

            queryDate = queryDate.replace("+0000", "+00:00");
            OffsetDateTime parsedQueryTime = OffsetDateTime.parse(queryDate, DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            if (!latestApiQueries.containsKey(formattedQuery) ||
                    parsedQueryTime.isAfter(OffsetDateTime.parse(latestApiQueries.get(formattedQuery), DateTimeFormatter.ISO_OFFSET_DATE_TIME))) {
                latestApiQueries.put(formattedQuery, queryDate);
            }
        }

        for (Map.Entry<String, String> entry : latestApiQueries.entrySet()) {
            String apiQuery = entry.getKey();
            String apiQueryTime = getRelativeTime(entry.getValue()).trim();

            if (!searchSet.contains(apiQuery)) {
                System.out.println("UI is missing expected query: " + apiQuery);
                isValidQuery = false;
                continue;
            }

            String uiQueryTime = searchTimeMap.get(apiQuery);
            if (!uiQueryTime.equals(apiQueryTime)) {
                System.out.println("Query date-time doesn't match.");
                System.out.println("API Query Time: " + apiQueryTime);
                System.out.println("UI Query Time: " + uiQueryTime);
                isValidTime = false;
            }
        }

        return isValidQuery && isValidTime;
    }

    private String getRelativeTime(String timeStamp){
        timeStamp = timeStamp.replace("+0000", "+00:00");
        OffsetDateTime searchTime = OffsetDateTime.parse(timeStamp, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        Instant now = Instant.now();
        Duration duration = Duration.between(searchTime.toInstant(),now);

        long seconds = duration.getSeconds();
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if(seconds < 60) return seconds + "s ago";
        if(minutes < 60) return minutes + "min ago";
        if(hours < 24) return hours + "h ago";
        if(days < 7) return days + "d ago";
        return "just now";
    }

    private String joinQuery(JSONArray query) {
        StringBuilder result = new StringBuilder();
        boolean hasOperator = false;

        for (int i = 0; i < query.length(); i++) {
            String word = query.getString(i);

            if ("AND".equals(word) || "OR".equals(word) || "NOT".equals(word) || "(".equals(word) || ")".equals(word)) {
                hasOperator = true;
            }
        }

        for (int i = 0; i < query.length(); i++) {
            String word = query.getString(i);

            if (result.length() > 0) {
                if (hasOperator || "(".equals(word) || ")".equals(word)) {
                    result.append(" ");
                } else {
                    result.append(", ");
                }
            }
            result.append(word);
        }

        return result.toString();
    }

    public void appendThirtySearchesIfNeeded(int beforeSearchesCount, Properties prop) {
        if(beforeSearchesCount < 30){
            int searchSize = 30 - beforeSearchesCount;
            for (int i = 0; i < searchSize; i++) {
                String[] randomQueries = prop.getProperty("randomSkills").split(",");
                generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
                navigateToSearchDropdown();
                talentViewWriteSkills(randomQueries[i]);
                clickOnSubmitButton();
            }
            generic.navigateToURL(page, prop.getProperty("PulseHomePageURL"));
            navigateToSearchDropdown();
        }
    }

    // Talent Matrix Actions
    public int getMinExperienceFromTalentMatrix() throws Exception {
        Locator leftMostCol = page.locator(talentMatrixFirstRow).nth(1);
        String text = leftMostCol.textContent(); // e.g., "14 - 16 yrs"
        String[] parts = text.split("-");
        if (parts.length > 0) {
            String leftValue = parts[0].replaceAll("\\D", ""); // remove non-digits
            if (!leftValue.isEmpty()) {
                return Integer.parseInt(leftValue);
            }
        }
        throw new RuntimeException("Unable to extract min experience from: " + text);
    }

    public int getMaxExperienceFromTalentMatrix() throws Exception {
        Locator rightMostCol = page.locator(talentMatrixFirstRow).last();
        String text = rightMostCol.textContent(); // e.g., "14 - 16 yrs"
        String[] parts = text.split("-");
        if (parts.length > 0) {
            String rightValue = parts[1].replaceAll("\\D", ""); // remove non-digits
            if (!rightValue.isEmpty()) {
                return Integer.parseInt(rightValue);
            }
        }
        throw new RuntimeException("Unable to extract max experience from: " + text);
    }

    // ============================================================
    // CTC Absolute Filter + Trends graph (Salary section, overview page)
    // ============================================================

    /** Clicks the "Salary" left-pane navigation item (first occurrence). */
    public void clickOnSalaryTab() {
        generic.click(page, "(//span[text()='Salary'])[1]");
        page.waitForTimeout(1000);
    }

    /** Opens the CTC multi-mode filter panel. */
    public void clickOnCTCMultiModeFilterButton() {
        page.locator(ctcMultiModeFilterBtn).first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.locator(ctcMultiModeFilterBtn).first().click();
        page.waitForTimeout(300);
    }

    /** Selects the "Absolute" radio toggle inside the CTC filter panel. */
    public void clickAbsoluteCTCToggle() {
        page.locator(ctcModeAbsoluteToggle).first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.locator(ctcModeAbsoluteToggle).first().click();
        page.waitForTimeout(200);
    }

    /** Clicks "Clear all" inside the CTC filter panel. */
    public void clickClearAllCTCFilter() {
        page.locator(ctcFilterClearAllBtn).first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.locator(ctcFilterClearAllBtn).first().click();
        page.waitForTimeout(200);
    }

    /** Clicks "Apply filter" inside the CTC filter panel and waits for the page to settle. */
    public void clickApplyCTCFilter() {
        page.locator(ctcFilterApplyBtn).first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.locator(ctcFilterApplyBtn).first().click();
        page.waitForTimeout(800);
    }

    /** The Current CTC (blue) dots inside the Salary section's Trends recharts widget. */
    private Locator salarySectionCurrentCTCTrendsDots() {
        return page.locator("xpath=" + salarySectionTrendsContainerXpath).locator(
                "xpath=.//*[name()='g'][contains(@class,'recharts-area-dots')]"
                        + "//*[name()='circle' and @r='8' and @name='Current CTC']");
    }

    /**
     * Hovers the nth Current CTC dot in the Salary section Trends graph using a real
     * mouse move so that Recharts fires its mousemove handler and reveals the tooltip.
     *
     * @param dotIndex 0-based index into the six experience-bucket dots.
     */
    public void hoverCurrentCTCTrendsDot(int dotIndex) {
        Locator dots = salarySectionCurrentCTCTrendsDots();
        dots.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        Locator dot = dots.nth(dotIndex);
        dot.scrollIntoViewIfNeeded();
        BoundingBox box = dot.boundingBox();
        if (box == null) {
            throw new IllegalStateException("No bounding box for Trends dot at index " + dotIndex);
        }
        double cx = box.x + box.width / 2.0;
        double cy = box.y + box.height / 2.0;
        page.mouse().move(cx - 30, cy - 30);
        page.mouse().move(cx, cy, new Mouse.MoveOptions().setSteps(5));
        page.waitForTimeout(400);
    }

    /**
     * Reads the "Current CTC" value from the visible Recharts tooltip inside the
     * Salary section Trends graph (e.g. {@code "₹ 3.6 Lakhs"}).
     */
    public String getCurrentCTCFromTrendsTooltip() {
        String visibleTooltipXpath =
                "xpath=" + salarySectionTrendsContainerXpath
                        + "//*[contains(@class,'recharts-tooltip-wrapper')"
                        + " and contains(@style,'visibility: visible')]";
        Locator tooltip = page.locator(visibleTooltipXpath).first();
        tooltip.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        Locator ctcValue = tooltip.locator(
                "xpath=.//span[text()='Current CTC']"
                        + "/following-sibling::span[contains(@class,'font-bold')]");
        return ctcValue.first().textContent().trim();
    }

    /**
     * Parses a CTC string such as {@code "₹ 3.6 Lakhs"}, {@code "₹ 5 Lakhs"}, or
     * the short panel-label form {@code "₹2.5L"} and returns the numeric value in Lakhs.
     */
    public double parseCTCInLakhs(String ctcText) {
        Matcher m = Pattern.compile("([\\d.]+)\\s*L(?:akhs?)?", Pattern.CASE_INSENSITIVE).matcher(ctcText);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        throw new IllegalArgumentException("Cannot parse CTC value from: " + ctcText);
    }

    // ============================================================
    // CTC Percentile Filter (Salary section, overview page)
    // ============================================================

    /** Selects the "Percentile" radio toggle inside the CTC filter panel. */
    public void clickPercentileCTCToggle() {
        page.locator(ctcModePercentileToggle).first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.locator(ctcModePercentileToggle).first().click();
        page.waitForTimeout(400);
    }

    /**
     * Reads the five salary-boundary labels (10th, 25th, 50th, 75th, 90th percentile)
     * from the open CTC filter panel in Percentile mode.
     *
     * @return double[5] in Lakhs — e.g. {2.5, 4.0, 10.0, 16.4, 28.6}
     */
    public double[] getPercentileSalaryBoundaries() {
        Locator labels = page.locator("xpath=" + ctcFilterPanelSalaryLabel);
        labels.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        int count = labels.count();
        double[] boundaries = new double[count];
        for (int i = 0; i < count; i++) {
            boundaries[i] = parseCTCInLakhs(labels.nth(i).textContent().trim());
        }
        return boundaries;
    }

    /**
     * Clicks a percentile segment box inside the CTC filter panel, applying the filter.
     * The panel closes automatically after the click.
     *
     * @param percentileTestId e.g. {@code "10th-percentile"}, {@code "25th-percentile"},
     *                         {@code "50th-percentile"}, or {@code "75th-percentile"}.
     */
    public void clickPercentileSegment(String percentileTestId) {
        Locator segment = page.locator("[data-testid='" + percentileTestId + "']").first();
        segment.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        segment.click();
        page.waitForTimeout(800);
    }

    /**
     * Opens the min-percentile dropdown and selects the option matching
     * {@code percentileLabel} (e.g. {@code "10th"}, {@code "25th"}).
     */
    public void selectCTCMinPercentile(String percentileLabel) {
        page.locator(ctcMinPercentileInput).first().click();
        page.waitForTimeout(300);
        Locator option = page.locator("xpath=" + String.format(ctcMinDropdownOption, percentileLabel));
        option.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        option.first().click();
        page.waitForTimeout(200);
    }

    /**
     * Opens the max-percentile dropdown and selects the option matching
     * {@code percentileLabel} (e.g. {@code "50th"}, {@code "75th"}).
     *
     * Note: the max input's actual {@code data-testid} in the DOM is
     * {@code "experience-max-select"}, not {@code "ctc-max-select"}.
     */
    public void selectCTCMaxPercentile(String percentileLabel) {
        page.locator(ctcMaxPercentileInput).first().click();
        page.waitForTimeout(300);
        Locator option = page.locator("xpath=" + String.format(ctcMaxDropdownOption, percentileLabel));
        option.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        option.first().click();
        page.waitForTimeout(200);
    }
}
