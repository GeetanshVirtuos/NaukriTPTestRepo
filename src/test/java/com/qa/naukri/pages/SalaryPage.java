package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class SalaryPage {
    GenericFunctionsLibrary generic;
    Page page;
    Properties prop;

    public SalaryPage(GenericFunctionsLibrary generic, Page page) {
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

    private final String salaryTabLeftPane = "//span[text()='Salary']";

    private final String overviewTabLeftPane = "(//span[normalize-space()='Overview'])[1]";

    // Label locators
    private final String lblTotalCandidates = "//p[contains(normalize-space(),'Total candidates')]";
    private final String lblMedianCTC = "//p[contains(normalize-space(),'Median CTC')]";
    private final String lblExpectedHike = "//p[contains(normalize-space(),'Expected hike')]";
    private final String lblTopTenPercentSalary = "//p[contains(normalize-space(),'Top 10% earn above')]";

    // Value locators
    private final String totalCandidates = "//p[contains(normalize-space(),'Total candidates')]/following-sibling::p[1]";
    private final String medianCTC = "//p[contains(normalize-space(),'Median CTC')]/following-sibling::p[1]";
    private final String expectedHike = "//p[contains(normalize-space(),'Expected hike')]/following-sibling::p[1]";
    private final String topTenPercentSalary = "//p[contains(normalize-space(),'Top 10% earn above')]/following-sibling::p[1]";

    public boolean isTotalCandidatesLabelVisible() {
        return page.locator("xpath=" + lblTotalCandidates).isVisible();
    }

    public boolean isMedianCTCLabelVisible() {
        return page.locator("xpath=" + lblMedianCTC).isVisible();
    }

    public boolean isExpectedHikeLabelVisible() {
        return page.locator("xpath=" + lblExpectedHike).isVisible();
    }

    public boolean isTopTenPercentSalaryLabelVisible() {
        return page.locator("xpath=" + lblTopTenPercentSalary).isVisible();
    }

    public String getTotalCandidates() {
        return generic.getText(page, totalCandidates).trim();
    }

    public String getMedianCTC() {
        return generic.getText(page, medianCTC).trim();
    }

    public String getExpectedHike() {
        return generic.getText(page, expectedHike).trim();
    }

    public String getTopTenPercentSalary() {
        return generic.getText(page, topTenPercentSalary).trim();
    }


    public void clickRemindMeLater() throws Exception {
        String expectedText = "Got it";
        String actualText = generic.getText(page, remindMeLaterButton).trim();
        Assert.assertEquals(actualText, expectedText, "'Got it' button text mismatch");
        generic.click(page, remindMeLaterButton);
    }

    public String getTalentViewTabTitle() throws Exception {
        return generic.getText(page, talentViewTabTitle);
    }

    public void talentViewWriteSkills(String skills) {
        generic.click(page, talentViewAddKeySkills);
        generic.fill(page, talentViewAddKeySkills, skills);
        generic.waitForSelector(page, "//div[@class='drop-layer suggestor-drop-layer  direction-bottom ']//ul[@class='layer-wrap']"); // original dropdown container
        try {
            generic.waitForSelector(page, String.format(keyskillSelect, skills));
        } catch (Exception e) {
            generic.clear(page, talentViewAddKeySkills);
            generic.click(page, talentViewAddKeySkills);
            generic.fill(page, talentViewAddKeySkills, skills);
            generic.isVisible(page, String.format(keyskillSelect, skills));
        }
        generic.click(page, String.format(keyskillSelect, skills));
    }

    public boolean isVisibleSkillPopUp(String skill) {
        return generic.isVisible(page, String.format(typedSkillVisible, skill));
    }

    public void clickOnWorkExperience() {
        generic.click(page, workExperience);
    }

    public void clickOnCandidateLocation() {
        generic.click(page, "//h2[text()='Candidate location']");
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

    public void clickOnKeySkills() {
        generic.click(page, "//div[text()='Keywords ']");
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

    public void clickOnSubmitButton() {
        generic.click(page, talentViewButtonPopUpSubmitButton);
    }

    public String getSkillsLocationExp() {
        String fullText = generic.getText(page, skillLocationExpWidget);
        return fullText.replace("Modify", "").trim();
    }

    public void clickSalaryTabLeftPane() {
        generic.click(page, salaryTabLeftPane);
        page.waitForTimeout(3000);
    }

    public void clickOverviewTabLeftPane() {
        generic.click(page, overviewTabLeftPane);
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

    public void setUpSalarySearch(
            String tpSkill1,
            String designation
    ) throws Exception {
        clickRemindMeLater();
        talentViewWriteSkills(tpSkill1);

        clickOnKeySkills();
        talentViewWriteDesignation(designation);

        clickOnKeySkills();

        clickOnSubmitButton();

        clickSalaryTabLeftPane();
        page.waitForTimeout(10000);
    }

    // ---------- Trends section locators ----------
    private final String trendsContainer =
            "//div[contains(@class,'graph-container')][.//span[normalize-space()='Trends']]";

    private final String tabExpected =
            trendsContainer + "//button[@data-testid='tab-0' and contains(.,'Median CTC')]";
    private final String tabDistribution =
            trendsContainer + "//button[@data-testid='tab-1' and contains(.,'Distribution')]";

    public boolean isTrendsLabelVisible() {
        return page.locator("xpath=" + trendsContainer + "//span[normalize-space()='Trends']").isVisible();
    }

    public void clickOnDistributionTab() {
        Locator distTab = page.locator("xpath=" + tabDistribution);
        distTab.click();
    }

    public boolean isDistributionTabSelected() {
        Locator distTab = page.locator("xpath=" + tabDistribution);
        if (!distTab.isVisible()) return false;

        String cls = distTab.getAttribute("class");

        return cls != null && cls.contains("text-blue-500");
    }

    public boolean isExpectedTabVisible() {
        return page.locator("xpath=" + tabExpected).isVisible();
    }

    private Locator getTrendsSvg() {
        Locator container = page.locator("xpath=" + trendsContainer);
        return container.locator("xpath=.//*[local-name()='svg' and contains(@class,'recharts-surface')]");
    }

    // ===== Distribution Graph =====
    public boolean isDistributionGraphPlotted() {
        Locator svg = getTrendsSvg();

        svg.waitFor(new Locator.WaitForOptions().setTimeout(3000));

        if (svg.count() == 0) {
            System.out.println("DEBUG: No SVG found inside Trends container (Distribution view)");
            return false;
        }

        Locator tierBars = svg.locator(
                "xpath=.//*[local-name()='path' and @name='Top and bottom tier CTC']"
        );

        Locator medianLine = svg.locator(
                "xpath=.//*[local-name()='path' and @name='Median CTC']"
        );

        int barCount = tierBars.count();
        int lineCount = medianLine.count();

        System.out.println("DEBUG: Distribution bars: " + barCount + ", median line: " + lineCount);

        return barCount > 0 || lineCount > 0;
    }

    // ===== Expected Graph =====
    public boolean isExpectedTabSelectedByDefault() {
        Locator expectedBtn = page.locator("xpath=" + tabExpected);
        if (!expectedBtn.isVisible()) return false;

        String cls = expectedBtn.getAttribute("class");
        return cls != null && cls.contains("text-blue-500");
    }

    public boolean isDistributionTabVisible() {
        return page.locator("xpath=" + tabDistribution).isVisible();
    }

    public boolean isTrendsGraphPlotted() {
        Locator container = page.locator("xpath=" + trendsContainer);

        // Look for the Recharts SVG inside the container
        Locator svg = container.locator(
                "xpath=.//*[local-name()='svg' and contains(@class,'recharts-surface')]"
        );

        // Small wait for graph to render (2–3 seconds is usually enough)
        svg.waitFor(new Locator.WaitForOptions().setTimeout(3000));

        if (svg.count() == 0) {
            System.out.println("DEBUG: No SVG found inside Trends container");
            return false;
        }

        // Points (dots) for Expected / Current salary
        Locator expectedDots = svg.locator(
                "xpath=.//*[local-name()='circle' and @name='Expected CTC']"
        );
        Locator currentDots = svg.locator(
                "xpath=.//*[local-name()='circle' and @name='Current CTC']"
        );

        int expectedDotCount = expectedDots.count();
        int currentDotCount = currentDots.count();

        System.out.println("DEBUG: Expected dots: " + expectedDotCount +
                ", Current dots: " + currentDotCount);

        return expectedDotCount > 0 || currentDotCount > 0;
    }

    // ===== Salary curve graph =====

    private final String salaryCurveContainer =
            "//div[contains(@class,'graph-container')][.//span[normalize-space()='Salary curve']]";

    // Label
    public boolean isSalaryCurveLabelVisible() {
        return page.locator("xpath=" + salaryCurveContainer + "//span[normalize-space()='Salary curve']").isVisible();
    }

    // X-axis percentile labels
    private Locator getSalaryCurvePercentileLabel(String text) {
        // foreignObject > div with text like "10th %", "25th %", etc.
        String xpath = salaryCurveContainer + "//div[normalize-space()='" + text + "']";
        return page.locator("xpath=" + xpath);
    }

    public boolean areSalaryCurvePercentilesVisible() {
        String[] labels = {"10%", "25%", "50%", "75%", "90%"};

        for (String label : labels) {
            Locator loc = getSalaryCurvePercentileLabel(label);
            if (!loc.isVisible()) {
                System.out.println("DEBUG: Percentile label not visible: " + label);
                return false;
            }
        }
        return true;
    }

    // SVG for Salary curve
    private Locator getSalaryCurveSvg() {
        Locator container = page.locator("xpath=" + salaryCurveContainer);
        return container.locator("xpath=.//*[local-name()='svg' and contains(@class,'recharts-surface')]"
        );
    }

    /**
     * Salary curve plotted = SVG present and at least one area/curve/path or active dot present.
     */
    public boolean isSalaryCurveGraphPlotted() {
        Locator svg = getSalaryCurveSvg();
        svg.waitFor(new Locator.WaitForOptions().setTimeout(3000));

        if (svg.count() == 0) {
            System.out.println("DEBUG: No SVG found inside Salary curve container");
            return false;
        }

        Locator areaPaths = svg.locator("xpath=.//*[local-name()='path' and contains(@class,'recharts-area-area')]");
        Locator curvePaths = svg.locator("xpath=.//*[local-name()='path' and contains(@class,'recharts-area-curve')]");
        Locator areaDots = svg.locator("xpath=.//*[local-name()='g' and contains(@class,'recharts-area-dots')]//*[local-name()='circle' and @r='8']");

        int areaCount = areaPaths.count();
        int curveCount = curvePaths.count();
        int dotCount = areaDots.count();

        System.out.println("DEBUG: Salary curve areas=" + areaCount +
                ", curves=" + curveCount + ", dots=" + dotCount);

        return areaCount > 0 || curveCount > 0 || dotCount > 0;
    }

    private final String talentMatrixContainer = "//div[@id='salary-matrix']";

    private final String firstDimensionLabel = talentMatrixContainer + "//div[contains(@class,'header-label')]//span";

    private final String addDimensionCta = talentMatrixContainer + "//div[@id='add-dimension-cta']";
    private final String companyOption = "//div[contains(@class,'hover:bg-blue-050')]//span[normalize-space()='Company']";

    private final String addTooltipText = "//div[text()='Add another column to compare the salary']";

    public boolean isTalentMatrixVisible() {
        return page.locator("xpath=" + talentMatrixContainer).isVisible();
    }

    public boolean isLocationSelectedInFirstDropdown() {
        Locator loc = page.locator("xpath=" + firstDimensionLabel +
                "[normalize-space()='Location']");
        return loc.isVisible();
    }

    public boolean isAddTooltipVisibleOnHover() {
        Locator addBtn = page.locator("xpath=" + addDimensionCta);
        if (!addBtn.isVisible()) return false;

        addBtn.hover();

        Locator tooltip = page.locator("xpath=" + addTooltipText);
        if (!tooltip.isVisible()) return false;

        tooltip.waitFor(new Locator.WaitForOptions().setTimeout(3000));

        return tooltip.isVisible();
    }

    public void clickOnAddDimension() {
        page.locator("xpath=" + addDimensionCta).click();
    }

    public void clickOnCompanyOption(){
        page.locator(companyOption).click();
    }

    public boolean isCompanySelectedInSecondDropdown() {

        Locator companyLabel = page.locator("xpath=" + talentMatrixContainer + "//div[contains(@class,'header-label')]//span[normalize-space()='Company']");

        companyLabel.waitFor(new Locator.WaitForOptions().setTimeout(5000));

        return companyLabel.isVisible();
    }

    private final String PRIMARY_DIMENSION_DROPDOWN_XPATH = "//div[@data-testid='d2-dropdown']";
    private final String PRIMARY_DIMENSION_LABEL_XPATH = "//div[@data-testid='d2-dropdown']//span";

    private final String SECONDARY_DIMENSION_DROPDOWN_XPATH = "//div[@data-testid='d3-dropdown']";
    private final String SECONDARY_DIMENSION_LABEL_XPATH = "//div[@data-testid='d3-dropdown']//span";

    private final String ADD_DIMENSION_CTA_XPATH = "//*[@id='add-dimension-cta']";

    private final String DIMENSION_OPTIONS_XPATH = "//div[contains(@class,'shadow-dropdown-shadow')]" + "//span[contains(@class,'text-text-m') and contains(@class,'cursor-pointer')]";

    public String getPrimaryDimensionLabel() {
        Locator loc = page.locator("xpath=" + PRIMARY_DIMENSION_LABEL_XPATH);
        if (!loc.isVisible()) return "";
        return loc.innerText().trim();
    }

    public String getSecondaryDimensionLabel() {
        Locator loc = page.locator("xpath=" + SECONDARY_DIMENSION_LABEL_XPATH);
        if (!loc.isVisible()) return "";
        return loc.innerText().trim();
    }

    public boolean isAddCTAVisible() {
        return page.locator("xpath=" + ADD_DIMENSION_CTA_XPATH).isVisible();
    }

    public boolean isSecondaryDimensionVisible() {
        return page.locator("xpath=" + SECONDARY_DIMENSION_LABEL_XPATH).isVisible();
    }

    public void clickAddCTA() {
        page.locator("xpath=" + ADD_DIMENSION_CTA_XPATH).click();
    }

    public void openPrimaryDimension() {
        page.locator("xpath=" + PRIMARY_DIMENSION_DROPDOWN_XPATH).click();
    }

    public void openSecondaryDimension() {
        page.locator("xpath=" + SECONDARY_DIMENSION_DROPDOWN_XPATH).click();
    }

    public List<String> getPrimaryDimensionOptions() {
        openPrimaryDimension();

        List<String> values = page.locator("xpath=" + DIMENSION_OPTIONS_XPATH)
                .allInnerTexts()
                .stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        page.mouse().click(5, 5);
        return values;
    }

    public List<String> getSecondaryDimensionOptions() {
        openSecondaryDimension();

        List<String> values = page.locator("xpath=" + DIMENSION_OPTIONS_XPATH)
                .allInnerTexts()
                .stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        page.mouse().click(5, 5);
        return values;
    }


    public void selectPrimaryDimension(String value) {
        openPrimaryDimension();

        page.locator("xpath=" + DIMENSION_OPTIONS_XPATH
                        + "[normalize-space()='" + value + "']")
                .first()
                .click();
    }

    private final String talentMatrixRows = "//div[contains(@class,'data-rows')]/div[contains(@class,'data-row')]";


    public List<Integer> getTopRowCandidateTotals(int maxRows) {
        Locator rows = page.locator("xpath=" + talentMatrixRows);
        int availableRows = rows.count();
        int rowCount = Math.min(availableRows, maxRows);

        List<Integer> totals = new ArrayList<>();

        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);

            Locator candidateSpans = row.locator(
                    "xpath=.//div[contains(@class,'data-cell')]//div[contains(@class,'text-text-xs')]//span" +
                            "[contains(@class,'group-hover:text-text-s') and not(contains(@class,'opacity-0'))]"
            );

            int spanCount = candidateSpans.count();
            int sum = 0;

            for (int j = 0; j < spanCount; j++) {
                String raw = candidateSpans.nth(j).innerText().trim(); // e.g. "2,133"
                String numeric = raw.replace(",", "");

                if (!numeric.isEmpty()) {
                    sum += Integer.parseInt(numeric);
                }
            }

            System.out.println("Row " + (i + 1) + " total candidates = " + sum);
            totals.add(sum);
        }

        return totals;
    }

    public void setUpSalarySearchGuardrails(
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
        talentViewWriteLocation(location);

        clickOnKeySkills();
        talentViewWriteMinExperience(minExperience);
        talentViewWriteMaxExperience(experience);

        clickOnCandidateLocation();
        clickOnSubmitButton();

        clickSalaryTabLeftPane();
        page.waitForTimeout(10000);
    }

    private final String totalCandidatesLabel = "//h3[text()='Total Candidates']";
    private final String totalCandidatesValue = totalCandidatesLabel + "/following-sibling::*[1]";
    private final String insufficientInsightsHeading = "//h2[normalize-space()='Insufficient data to generate insights']";

    public int getTotalCandidatesFromOverview() {
        clickOverviewTabLeftPane();

        Locator valueEl = page.locator("xpath=" + totalCandidatesValue);
        valueEl.waitFor(new Locator.WaitForOptions().setTimeout(5000));

        String text = valueEl.innerText();
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0;
        return Integer.parseInt(digits);
    }

    public boolean isInsufficientInsightsVisible() {
        Locator heading = page.locator("xpath=" + insufficientInsightsHeading);
        return heading.isVisible();
    }

    public void setUpSalarySearchGuardrailsDistribution(
            String tpSkill1,
            String designation,
            String tpLocation2

    ) throws Exception {
        clickRemindMeLater();
        talentViewWriteSkills(tpSkill1);

        clickOnKeySkills();
        talentViewWriteDesignation(designation);

        clickOnKeySkills();
        talentViewWriteLocation(tpLocation2);

        clickOnKeySkills();

        clickOnCandidateLocation();
        clickOnSubmitButton();
        applyIndustryFilter("Banking");
        page.waitForTimeout(10000);
    }


    public void applyIndustryFilter(String industryName) {
        page.locator("xpath=//div[@id='industryFilter']").click();

        page.locator("xpath= (//span[normalize-space()='" + industryName + "'])[1]").click();

        page.locator("//button[normalize-space()='Apply filter']").click();
    }


}