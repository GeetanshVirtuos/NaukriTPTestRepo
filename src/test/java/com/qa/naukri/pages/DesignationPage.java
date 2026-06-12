package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class DesignationPage {
    GenericFunctionsLibrary generic;
    Page page;
    Properties prop;

    public DesignationPage(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // --- Locators used in the test suite ---
    private final String remindMeLaterButton = "//button[@data-testid='search-education-modal-search-now-btn' and normalize-space(text())='Got it']";
    private final String talentViewTabTitle = "//p[text()='Get talent insights']";

    private final String talentViewAddKeySkills = "//input[@class = 'suggestor-input ']";
    private final String keyskillSelect = "//li/div[@title='%s']";
    private final String typedSkillVisible = "//div//span[@title='%s']";

    private final String workExperience = "//p[text()='Work experience']";

    private final String designationSearch = "//input[@data-testid='designation-input']";
    private final String DesignationdropDownListTalentView = "//div[@title='Java Developer']"; // used to detect dropdown load

    private final String talentViewAddLocations = "//input[@data-testid='landing-view-skills-location-input']";
    private final String locationSelect = "//li[@title='%s']";
    private final String typedLocationVisible = "//div[contains(@class, 'tag') and contains(text(), '%s')]";

    private final String talentViewAddMinExperience = "//input[@data-testid='experience-min-select']";
    private final String minExpSelect = "//div[@id='sa-dd-scrollmin-exp']//span[text()='%s']";
    private final String typedMinExpVisible = "//input[@data-testid = 'experience-min-select' and @value='%s']";

    private final String talentViewAddMaxExperience = "//input[@data-testid='experience-max-select']";
    private final String maxExpSelect = "//div[@id='sa-dd-scrollmax-exp']//span[text()='%s']";
    private final String typedMaxExpVisible = "//input[@data-testid = 'experience-max-select' and @value='%s']";

    private final String talentViewButtonPopUpSubmitButton = "//button[not(@disabled) and text()='Continue']";
    private final String skillLocationExpWidget = "//div[@data-testid='selected-skills-text']";

    private final String designationTabLeftPane = "//span[text()='Designation']";

    private final String candidatesColumnValues = "//li[contains(@class,'table-data-row')]//div[@class='table-row-item'][2]";
    private final String sortIcon = "//img[@alt='sort']";

    private final String lblTotalCandidates = "//p[contains(text(),'Total candidates')]";
    private final String lblMedianCTC = "//p[contains(text(),'Median CTC')]";
    private final String lblMostCandidates = "//p[contains(text(),'Most candidates')]";
    private final String lblMostInDemand = "//p[contains(text(),'Most in-demand')]";

    private final String totalCandidates = "//p[contains(.,'Total candidates')]/following-sibling::p[1]";
    private final String medianCTC = "//p[contains(.,'Median CTC')]/following-sibling::p[1]";
    private final String mostCandidatesContainer = ".//div[@data-testid=\"chart-up-tile-designation-most-candidates\"]";
    private final String mostCandidatesNumberDesc = ".//p[contains(@class,'text-neutral-900')]";
    private final String mostCandidatesRole = "//div[p[contains(text(),'Most candidates')]]//p[@id='most-count-role-metric']";
    private final String mostInDemand = "//p[contains(.,'Most in-demand')]/following-sibling::p[1]";

    private final String rowCheckboxLabelByIndex = "(//label[contains(@data-testid,'row-')])[%d]";

    private final String mainSearchBox = "//input[@data-test-id='search-input-field']";
    private final String moreFilters = "//div[text()='More Filters']"; // provided
    private final String designationFilterSearchInput = "//input[@placeholder='Search for Current designation' and contains(@class,'ms-input')]"; // provided

    // rows' designation title (first column)
    private final String designationTitleCells = "//li[contains(@class,'table-data-row')]//div[@class='table-row-item'][1]";

    // ======================= NEW EXCLUDE XPATHS ==========================
    private final String excludeCTA = "//div[@id='exclude-items-cta']";
    private final String excludeConfirmYes = "//button[text()='Yes, exclude']";

    private final String similarDesignationBannerText = "//div[contains(@class,'similar-to-search-banner')]//span[contains(normalize-space(.), 'designations found similar to your search')]\n";

    private final String addSimilarDesignationCTA = "//div[contains(@class,'similar-to-search-banner')]//button[@data-testid='similar-search-banner-btn']\n";

    private final String addSimilarPopUpHeading = "//h2[normalize-space()='Similar designations']";

    private final String addSimilarPopUpSubHeading = "//p[contains(normalize-space(),'We have identified others designation similar to your input')]";
    private final String cancelCTA = "//button[normalize-space()='Cancel']";
    private final String addDesignationsCTA = "//button[normalize-space()='Add designations']";

    public String isModalVisible() {
        return generic.getText(page, addSimilarPopUpHeading);
    }

    public String getModalTitleText() {
        return generic.getText(page, addSimilarPopUpHeading);
    }

    public String getModalSubtitleText() {
        return generic.getText(page, addSimilarPopUpSubHeading);
    }

    public String isCancelButtonVisible() {
        return generic.getText(page,cancelCTA);
    }

    public String isAddDesignationsButtonVisible() {
        return generic.getText(page, addDesignationsCTA);
    }


    public void clickOnCancel() {
        generic.click(page, cancelCTA);
    }

    public void clickOnAddDesignations() {
        generic.click(page, addDesignationsCTA);
    }

    public String getSimilarDesignationsBannerText() {
        return generic.getText(page,similarDesignationBannerText);
    }

    public void clickOnAddSimilarDesignations() {
        generic.click(page, addSimilarDesignationCTA);
    }
    public void confirmExcludeSelections() {
        generic.click(page, excludeCTA);
        page.waitForTimeout(3000);
        generic.click(page, excludeConfirmYes);
        page.waitForTimeout(5000);
    }

    public void selectDesignationCheckboxByRowIndex(int zeroBasedIndex) {

        int oneBased = zeroBasedIndex + 1;
        String xpath = String.format(rowCheckboxLabelByIndex, oneBased);
        generic.click(page, xpath);
    }

    public void searchInMainSearchBox(String text) {
        Locator search = page.locator("xpath=" + mainSearchBox);
        search.fill("");
        search.fill(text);
        page.waitForTimeout(1000);
    }


    public void openMoreFilters() {
        generic.click(page, moreFilters);
        page.waitForTimeout(500);
    }

    public void searchInDesignationFilter(String text) {
        Locator filterSearch = page.locator("xpath=" + designationFilterSearchInput);
        filterSearch.fill("");
        filterSearch.fill(text);
        page.waitForTimeout(1000);
    }

    public boolean isDesignationPresentInTable(String designationName) {
        String xpath = "//li[contains(@class,'table-data-row')]//div[@class='table-row-item' and normalize-space()='" + designationName + "']";
        return page.locator("xpath=" + xpath).count() > 0;
    }

    public boolean isDesignationPresentInFilterResults(String designationName) {
        String xpath = "//input[@placeholder='Search for Current designation' and contains(@class,'ms-input')]/following::div[1]//div[normalize-space()='" + designationName + "']";
        return page.locator("xpath=" + xpath).count() > 0;
    }

    public void clickRemindMeLater() throws Exception {
        String expectedText = "Got it";
        String actualText = generic.getText(page, remindMeLaterButton).trim();
        Assert.assertEquals(actualText, expectedText, "'Got it' button text mismatch");
        generic.click(page, remindMeLaterButton);
    }

    public String getTalentViewTabTitle() throws Exception{
        return generic.getText(page,talentViewTabTitle);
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

    public boolean isVisibleSkillPopUp(String skill){
        return generic.isVisible(page, String.format(typedSkillVisible, skill));
    }

    public void clickOnWorkExperience(){
        generic.click(page,workExperience);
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
        generic.click(page, String.format("//div[@title='%s']", designation));
    }

    public void clickOnKeySkills(){
        generic.click(page,"//div[text()='Keywords ']");
    }

    public void talentViewWriteLocation(String location) {
        generic.click(page, talentViewAddLocations);
        generic.fill(page, talentViewAddLocations, location);
        generic.waitForSelector(page, "//div[@class='scroller ']//ul[@class='rec-list list']");
        try {
            generic.waitForSelector(page, String.format(locationSelect, location));
        } catch (Exception e) {
            generic.clear(page, talentViewAddLocations);
            generic.click(page, talentViewAddLocations);
            generic.fill(page, talentViewAddLocations, location);
            generic.waitForSelector(page, String.format(locationSelect, location));
        }
        generic.click(page, String.format(locationSelect, location));
    }

    public boolean isVisibleLocationPopUp(String location) {
        return generic.isVisible(page, String.format(typedLocationVisible, location));
    }

    public void talentViewWriteMinExperience(String minExperience) {
        generic.click(page, talentViewAddMinExperience);
        generic.fill(page, talentViewAddMinExperience, minExperience);
        generic.waitForSelector(page, "//div[@id='sa-dd-scrollmin-exp']//ul[@class='dropdown ']");
        try {
            generic.waitForSelector(page, String.format(minExpSelect, minExperience));
        } catch (Exception e) {
            generic.clear(page, talentViewAddMinExperience);
            generic.click(page, talentViewAddMinExperience);
            generic.fill(page, talentViewAddMinExperience, minExperience);
            generic.waitForSelector(page, String.format(minExpSelect, minExperience));
        }
        generic.click(page, String.format(minExpSelect, minExperience));
    }

    public boolean isVisibleMinExpPopUp(String location) {
        return generic.isVisible(page, String.format(typedMinExpVisible, location));
    }

    public void talentViewWriteMaxExperience(String maxExperience) {
        generic.click(page, talentViewAddMaxExperience);
        generic.fill(page, talentViewAddMaxExperience, maxExperience);
        generic.waitForSelector(page, "//div[@id='sa-dd-scrollmax-exp']//ul[@class='dropdown ']");
        try {
            generic.waitForSelector(page, String.format(maxExpSelect, maxExperience));
        } catch (Exception e) {
            generic.clear(page, talentViewAddMaxExperience);
            generic.click(page, talentViewAddMaxExperience);
            generic.fill(page, talentViewAddMaxExperience, maxExperience);
            generic.waitForSelector(page, String.format(maxExpSelect, maxExperience));
        }
        generic.click(page, String.format(maxExpSelect, maxExperience));
    }

    public boolean isVisibleMaxExpPopUp(String location) {
        return generic.isVisible(page, String.format(typedMaxExpVisible, location));
    }

    public void clickOnSubmitButton(){
        generic.click(page, talentViewButtonPopUpSubmitButton);
    }

    public String getSkillsLocationExp() {
        String fullText = generic.getText(page, skillLocationExpWidget);
        return fullText.replace("Modify", "").trim();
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

    public void clickDesignationTabLeftPane(){
        generic.click(page, designationTabLeftPane);
    }

    // Candidate counts & sorting (used in suite)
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

    public void clickSortIcon() {
        page.locator(sortIcon).first().click();
    }

    public void waitForSorting() {
        page.waitForTimeout(6000);
    }

    // Info card labels / values used in the suite assertions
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
    public void clickOnCandidateLocation(){
        generic.click(page, "//h2[text()='Candidate location']");
    }

    public void setupDesignationSearch(
            String skill1, String skill2,
            String... locations
    ) throws Exception {
        clickRemindMeLater();
        talentViewWriteSkills(skill1);
        talentViewWriteSkills(skill2);
        clickOnWorkExperience();

        if (locations != null) {
            for (String loc : locations) {
                talentViewWriteLocation(loc);
            }
        }
        clickOnCandidateLocation();
        clickOnSubmitButton();
        clickDesignationTabLeftPane();
        page.waitForTimeout(10000);
    }

    public void setUpSimilarDesignationSearch(
            String tpSkill1,
            String designation,
            String location,
            String minExperience,
            String experience
    ) throws Exception {
        clickRemindMeLater();
        talentViewWriteSkills(tpSkill1);

        clickOnKeySkills();
        talentViewWriteDesignation(designation);

        clickOnKeySkills();
        talentViewWriteMinExperience(minExperience);
        talentViewWriteMaxExperience(experience);

        clickOnKeySkills();
        talentViewWriteLocation(location);

        clickOnCandidateLocation();
        clickOnSubmitButton();

        clickDesignationTabLeftPane();
        page.waitForTimeout(10000);
    }

    private final String DESIGNATION_NAME_XPATH = "//li[contains(@class,'table-data-row')]//div[@class='table-row-item'][1]";

    public List<String> getDesignationNamesByRowIndex(int... indices) {
        List<String> names = new ArrayList<>();
        Locator namesLocator = page.locator(DESIGNATION_NAME_XPATH);

        for (int index : indices) {
            names.add(namesLocator.nth(index).innerText().trim());
        }
        return names;
    }


}
