package com.qa.naukri.pages;

import com.microsoft.playwright.Page;
import org.testng.Assert;

import java.util.List;
import java.util.stream.Collectors;

public class TalentPulseLanding {

    GenericFunctionsLibrary generic;
    Page page;


    public TalentPulseLanding(GenericFunctionsLibrary generic, Page page){

        this.generic = generic;
        this.page = page;
        generic.page = page;

    }

    //Locators for Talent View Tab on Talent Pulse landing page
    private final String talentViewTab = "//button[text()='Talent insights']";
    private final String talentViewTabTitle = "//p[text()='Get talent insights']";
    private final String keySkillsTitle = "//div[text()='Keywords ']";
    private final String booleanOff = "//span[@data-testid='skills-boolean-toggle' and text()='Boolean off']";
    private final String toggleSwitch = "//button[@data-testid='toggle-button']";
    private final String talentViewTabBooleanOff = "//span[text()='Boolean off']";
    private final String talentViewTabBooleanOn = "//span[text()='Boolean on']";
    private final String talentViewCheckBox1 = "//span[text()='Search entire resume']";
    private final String talentViewCheckBox1Checked = "//label[@data-testid='landing-view-skills-search-entire-resume-checkbox-label']//span[@data-value='true']";
    private final String talentViewCheckBox1UnChecked = "label[@data-testid='landing-view-skills-search-entire-resume-checkbox-label']//span[@data-value='false']";
    private final String talentViewCheckBox2 = "//span[text()='Make all keywords mandatory']";
    private final String talentViewCheckBox2Checked = "//label[@data-testid='landing-view-skills-all-skills-mandatory-checkbox-label']//span[@data-value='true']";
    private final String talentViewCheckBox2UnChecked = "//label[@data-testid='landing-view-skills-all-skills-mandatory-checkbox-label']//span[@data-value='false']";

    private final String clearAllButton = "//button[@data-testid='landing-view-skills-clear-all-button']";
    private final String locationTitle = "//h2[text()='Candidate location']";
    private final String locationInputField = "//input[@data-testid='landing-view-skills-location-input']";
    private final String workExperienceTitle = "//p[text()='Work experience']";
    private final String minWorkExperienceInputField = "//input[@data-testid='experience-min-select']";
    private final String maxWorkExperienceInputField = "//input[@data-testid='experience-max-select']";
    private final String submitButton = "//button[@data-item-id='keyword-suggestor-submit-button']";

    private final String searchForm = "//button[@data-testid = 'tab-0' and text()='Search form']";

    private final String aiSearchAssist = "//button[@data-testid = 'nlp-search-form']//span[text()='AI assist']";

    //Locators for Competitor View Tab on Talent pulse Landing page
    private final String competitorViewTab = "//button[text()='Competitor insights']";
    private final String competitorViewTabTitle = "//h1[text()='Know your competitors']";
    private final String departmentTile = "//span[text()='Choose a department']";
    private final String departmentInputField = "//div[@data-testid='select-farea']";
    private final String companyTitle = "//span[text()='Add company']";
    private final String companyInputFieldDisabled = "//div[@data-testid='select-competitor']//input[@type='text' and @disabled]";

    //Locator of Insight Card on Right Side on Talent Pulse landing page

    private final String talentPulseCardText1 = "//span[text()='Analyze target talent pool’s distribution']";
    private final String talentPulseCardText2 = "//span[text()='Uncover supply-demand dynamics']";
    private final String talentPulseCardText3 = "//span[text()='Compare your talent with competitors']";
    private final String designationTitle = "//div[contains(@class,'designation-input-wrapper')]//div[contains(@class,'font-semibold') and text()='Designation']";
    private final String searchCurrentDesignationLabel = "//label[@data-testid='landing-view-search-in-current-designation-checkbox-label']//span[contains(text(),'Search in current designation only')]";
    private final String searchCurrentDesignationCheckbox = "//label[@data-testid='landing-view-search-in-current-designation-checkbox-label']//span[@data-value='true']";
    private final String includeSimilarDesignationsLabel = "//label[@data-testid='landing-view-include-similar-designations-checkbox-label']//span[contains(text(),'Include similar designations')]";
    private final String includeSimilarDesignationsCheckbox = "//label[@data-testid='landing-view-include-similar-designations-checkbox-label']//span[@data-value='false']";
    private final String remindMeLaterButton = "//button[@data-testid='search-education-modal-search-now-btn' and normalize-space(text())='Got it']";
    private final String tryNowButton = "//button[@data-testid='try-now-btn' and normalize-space(text())='Try now']";
    private final String aiSearchAssistTitle = "//span[text()='Planning made simple with AI']";
    private final String aiSearchAssistSubTitle = "//span[text()='Replace manual inputs with AI-powered insights to save time and plan better.']";
    private final String continueButtonDisable = "//button[@data-testid='prompt-ai-input-submit' and @disabled and (normalize-space(text())='Continue' or normalize-space(text())='Generate report')]\n";
    private final String continueButtonEnable = "//button[@data-testid='prompt-ai-input-submit' and not(@disabled) and (normalize-space(text())='Continue' or normalize-space(text())='Generate report')]\n";
    private final String nlpInputField = "//textarea[@data-testid='prompt-ai-input']";

    private final String nlpQueryLocator = "//span[@data-testid='nlp-query-text']";

    private final String popularQueriesTitle = "//span[normalize-space(text())='Popular queries']";

    private final String popularQuery = "//div[contains(@class,'suggestion-content')][1]";

    private final String modifyButton = "//a[text()='Modify']";

    private final String bannerText = "//div[contains(@class,'ai-skills-info-banner')]";

    private final String downloadReport = "//span[text()='Download report']";

    // === AI Assist - Suggestions and Recent Searches ===
    private final String recentSearchText = "//span[@data-testid='recent-search-text']";
    private final String suggestionContent = "//div[contains(@class,'suggestion-content')]";

    // === Download flow ===
    private final String downloadNowButton = "//button[normalize-space(text())='Download now']";
    private final String preparingToDownloadText = "//*[contains(text(),'Preparing download...')]";
    private final String reportDownloadedText = "//*[contains(text(),'Report downloaded')]";

    public void clickOnDownloadReport(){
        generic.click(page, downloadReport);
    }

    public void clickOnModifyButton(){
        page.waitForSelector(modifyButton);
        generic.click(page,modifyButton);
    }

    public void waitForRecentSearchesVisible() {
        page.waitForSelector(recentSearchText);
    }

    public void waitForNlpSuggestionsVisible() {
        page.waitForSelector(suggestionContent);
    }

    public List<String> getRecentSearchesTexts() {
        return page.locator(recentSearchText)
                .allTextContents()
                .stream()
                .map(String::trim)
                .collect(Collectors.toList());
    }

    public List<String> getNlpSuggestionsTexts() {
        return page.locator(suggestionContent)
                .allTextContents()
                .stream()
                .map(String::trim)
                .collect(Collectors.toList());
    }

    public void waitForDownloadNowVisible() {
        page.waitForSelector(downloadNowButton);
    }

    public boolean isDownloadNowVisible() {
        return page.locator(downloadNowButton).isVisible();
    }

    public void clickDownloadNow() {
        generic.click(page, downloadNowButton);
    }

    public void waitForPreparingToDownloadMessage() {
        page.locator(preparingToDownloadText).waitFor();
    }

    public boolean isPreparingToDownloadVisible() {
        return page.locator(preparingToDownloadText).isVisible();
    }

    public void waitForReportDownloadedMessage() {
        page.locator(reportDownloadedText).waitFor();
    }

    public boolean isReportDownloadedVisible() {
        return page.locator(reportDownloadedText).isVisible();
    }


    public boolean verifyBannerText(String expectedMsg) {
        String actualMsg = generic.getText(page, bannerText).trim();

        String normalizedActual = actualMsg.replace("\u00A0", " ").replaceAll("\\s+", " ").trim();
        String normalizedExpected = expectedMsg.replace("\u00A0", " ").replaceAll("\\s+", " ").trim();

        System.out.println("🔍 Expected: [" + normalizedExpected + "]");
        System.out.println("✅ Actual:   [" + normalizedActual + "]");

        return normalizedActual.equalsIgnoreCase(normalizedExpected);
    }



    public boolean verifyPopularQueriesTitle() {
        String actualTitle = generic.getText(page, popularQueriesTitle).trim();
        System.out.println("Popular Queries Title: " + actualTitle);
        return actualTitle.equalsIgnoreCase("Popular queries");
    }

    public void clickFirstPopularQuery() {
        generic.click(page, popularQuery);
        System.out.println("Clicked on the first Popular Query");
    }

    public String getFirstPopularQueryText() {
        String queryText = page.locator(popularQuery).textContent().trim();
        System.out.println("First Popular Query Text: " + queryText);
        return queryText;
    }

    public boolean verifyPopularQueryInInput(String expectedQuery) {
        String actualValue = page.locator(nlpInputField).inputValue().trim();
        System.out.println("Actual Input Field Value: " + actualValue);
        return actualValue.equals(expectedQuery);
    }

    public boolean verifyQueryInInputBox(String expectedQuery) {
        String actualValue = page.locator(nlpInputField).inputValue().trim();
        System.out.println("Expected Query in Input Box: " + expectedQuery);
        System.out.println("Actual Query in Input Box: " + actualValue);
        return actualValue.equals(expectedQuery);
    }


    public String getTalentPulseCardText1() throws Exception{
        return generic.getText(page,talentPulseCardText1);
    }

    public String getTalentPulseCardText2() throws Exception{
        return generic.getText(page,talentPulseCardText2);
    }

    public String getTalentPulseCardText3() throws Exception{
        return generic.getText(page,talentPulseCardText3);
    }
    public String getTalentViewTab() throws Exception{
        return generic.getText(page,talentViewTab);
    }

    public String getTalentViewTabTitle() throws Exception{
        return generic.getText(page,talentViewTabTitle);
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
    public boolean isSearchCurrentDesignationCheckboxChecked() {
        return page.locator(searchCurrentDesignationCheckbox).isVisible();
    }

    // === Include similar designations ===
    public boolean isIncludeSimilarDesignationsLabelVisible() {
        return page.locator(includeSimilarDesignationsLabel).isVisible();
    }
    public String getIncludeSimilarDesignationsLabelText() {
        return page.locator(includeSimilarDesignationsLabel).textContent().trim();
    }
    public boolean isIncludeSimilarDesignationsCheckboxUnChecked() {
        return page.locator(includeSimilarDesignationsCheckbox).isVisible();
    }

    public String getSearchFormTab() throws Exception{
        return generic.getText(page,searchForm);
    }

    public String getAiSearchAssistTitle() throws Exception{
        return generic.getText(page,aiSearchAssistTitle);
    }

    public String getAiSearchAssistSubTitle() throws Exception{
        return generic.getText(page, aiSearchAssistSubTitle);
    }

    public void clickRemindMeLater() throws Exception {
        String expectedText = "Got it";
        page.waitForSelector(remindMeLaterButton);
        String actualText = generic.getText(page, remindMeLaterButton).trim();
        Assert.assertEquals(actualText, expectedText, "'Got it' button text mismatch");
        generic.click(page, remindMeLaterButton);
    }

    public void clickTryNow() throws Exception {
        String expectedText = "Try now";
        page.waitForSelector(tryNowButton);
        String actualText = generic.getText(page, tryNowButton).trim();
        Assert.assertEquals(actualText, expectedText, "'Try now' button text mismatch");
        generic.click(page, tryNowButton);
    }

    public void talentViewEnterNlpQuery(String query){
        try {
            generic.click(page, nlpInputField);
            generic.clear(page, nlpInputField);
            generic.fill(page, nlpInputField, query);
        } catch (Exception e) {
            generic.click(page, nlpInputField);
            generic.clear(page, nlpInputField);
            generic.fill(page, nlpInputField, query);
        }
    }


    public boolean isContinueButtonDisabledWithText() throws Exception {
        String expectedText = "Continue";
        String actualText = generic.getText(page, continueButtonDisable).trim();
        boolean isDisabled = page.locator(continueButtonDisable).isDisabled();
        return isDisabled && expectedText.equals(actualText);
    }

    public boolean isContinueButtonEnabledWithText() throws Exception {
        String expectedText1 = "Continue";
        String expectedText2 = "Generate report";
        String actualText = generic.getText(page, continueButtonEnable).trim();
        boolean isEnabled = page.locator(continueButtonEnable).isEnabled();
        return isEnabled && (expectedText1.equals(actualText) || expectedText2.equals(actualText));
    }


    public String getAiSearchAssist() throws Exception{
        return generic.getText(page,aiSearchAssist);
    }

    public void clickUseAIAssist() throws Exception{
        page.waitForSelector(aiSearchAssist);
        generic.click(page,aiSearchAssist);
    }

    public void clickContinueButton() throws Exception{
        generic.click(page, continueButtonEnable);
    }

    public boolean verifyNlpQueryVisible(String expectedQuery) {
        String actualQuery = generic.getText(page, nlpQueryLocator).trim();
        System.out.println("🔍 Expected NLP Query: " + expectedQuery);
        System.out.println("✅ Actual NLP Query: " + actualQuery);

        return actualQuery.equals(expectedQuery);
    }


    public String getKeySkillsTitle() throws Exception{
        return generic.getText(page,keySkillsTitle);
    }

    public String getTalentViewTabBooleanOff() throws Exception {
        return generic.getText(page, talentViewTabBooleanOff);
    }

    public boolean talentViewBooleanCheckOff(){
        page.waitForSelector(booleanOff);
        return generic.isVisible(page,booleanOff);
    }

    public void clickOnToggleSwitch(){
        generic.click(page,toggleSwitch);
    }

    public String getTalentViewCheckBox1() throws Exception {
        return generic.getText(page, talentViewCheckBox1);
    }
    public boolean talentViewResumeCheckboxChecked(){
        return generic.isVisible(page, talentViewCheckBox1Checked);
    }

    public String getTalentViewCheckBox2() throws Exception {
        return generic.getText(page, talentViewCheckBox2);
    }

    public boolean isSkillMandatoryCheckboxDisabled() throws Exception{
        return generic.isVisible(page,talentViewCheckBox2UnChecked);
    }

    public String getLocationTitle() throws Exception {
        return generic.getText(page, locationTitle);
    }

    public String getWorkExperienceTitle() throws Exception {
        return generic.getText(page, workExperienceTitle);
    }

    public String getSubmitButton() throws Exception {
        return generic.getText(page, submitButton);
    }

    public void clickOnCompetitorViewButton(){
        generic.click(page,competitorViewTab);
    }

    public String getCompetitorViewTab() throws Exception{
        return generic.getText(page,competitorViewTab);
    }

    public String getCompetitorViewTabTitle() throws Exception{
        return generic.getText(page,competitorViewTabTitle);
    }

    public String getDepartmentTile() throws Exception{
        return generic.getText(page,departmentTile);
    }

    public String getCompanyTitle() throws Exception{
        return generic.getText(page, companyTitle);
    }
}
