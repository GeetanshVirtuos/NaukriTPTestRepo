package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PremiumXOverviewPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXOverviewPage(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // Locator: Bengaluru row in Location Distribution
    private final String bengaluruRow = "//li[contains(@class,'tuple')]//span[@class='city' and text()='Bengaluru']";

    // Locator: PremiumX Overview Count
    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String companyDistributionWidget = "//div[@id='company-widget']//div[@class='data'][.//span[@class='marker-text' and normalize-space()='Candidates'] and .//span[@class='marker-text' and normalize-space()='Median CTC'] and .//span[@class='marker-text' and normalize-space()='Expected CTC']]";
    private final String firstCompanyRow = "(" + companyDistributionWidget + "//ul/li[contains(@class,'cursor-pointer')])[1]";
    private final String firstCompanyName = firstCompanyRow + "//div[contains(@class,'row-1')]";
    private final String firstCompanyPercentage = firstCompanyRow + "//div[contains(@class,'candidates-bar')]//div[@class='value']";
    private final String firstCompanyCandidatesBar = firstCompanyRow;

    // Industry distribution widget (#industry-widget): table rows are li.tuple; header row uses heading__
    private final String industryDistributionWidget = "//div[@id='industry-widget']";
    private final String firstIndustryDataRow = "(" + industryDistributionWidget + "//ul[contains(@class,'data')]/li[contains(@class,'tuple') and not(contains(@class,'heading'))])[1]";
    private final String firstIndustryName = firstIndustryDataRow + "//div[contains(@class,'left')]";
    private final String firstIndustryCandidatesPct = firstIndustryDataRow
            + "//div[contains(@class,'right')]/div[contains(@class,'has-exp-ctc')][1]//span[@class=\"d-candidates\"]";

    // Notice Period / Availability (#np-card-heading): legend rows use span.label + span.per
    private final String npHeading = "//h1[@id='np-card-heading']";
    private final String npFirstRow = npHeading + "/following::ul[1]/li[1]";
    private final String npLastRow = npHeading + "/following::ul[1]/li[last()]";
    private final String npFirstLabel = npFirstRow + "//span[@class='label']";
    private final String npFirstPct = npFirstRow + "//span[@class='per']";
    private final String npLastLabel = npLastRow + "//span[@class='label']";
    private final String npLastPct = npLastRow + "//span[@class='per']";

    // Salary distribution matrix (Recharts): hover dot shows tooltip "X% candidates"
    private final String salaryMatrixFirstExpectedDot = "(//div[contains(@class,'salary-matrix-recharts-wrapper')]//*[name()='g'][contains(@class,'recharts-area-dots')]//*[name()='circle' and @r='8'])[1]";
    private final String salaryTooltipCandidatesLine = "//div[contains(@class,'recharts-tooltip-wrapper')]//p[contains(.,'candidates')]";

    // Talent matrix (heat map under #talent-matrix-card-heading): #talentMatrix-widget .data-cell
    private final String talentMatrixWidget = "//div[@id='talentMatrix-widget']";
    private final String talentMatrixFirstDataCell = "(" + talentMatrixWidget + "//div[contains(@class,'data-cell')])[1]";
    private final String talentMatrixLastDataCell = "(" + talentMatrixWidget + "//div[contains(@class,'data-cell')])[last()]";
    private final String dataCellCandidatePctSpan = "xpath=.//span[contains(.,'%')]";

    // Designation distribution #designation-widget (same row shape as company: li.tuple.info)
    private final String designationWidget = "//div[@id='designation-widget']";
    private final String designationFirstInfoRow = "(" + designationWidget
            + "//ul[@class='data']/li[contains(@class,'tuple') and contains(@class,'info')])[1]";
    private final String designationLastInfoRow = "(" + designationWidget
            + "//ul[@class='data']/li[contains(@class,'tuple') and contains(@class,'info')])[last()]";
    private final String designationRowNameRel = "//div[contains(@class,'name')]";
    private final String designationRowCandidatePctRel = "//div[contains(@class,'bar')]//span[contains(.,'%')]";

    // Department distribution #farea-widget: li.tuple.info, span.perc
    private final String fareaWidget = "//div[@id='farea-widget']";
    private final String departmentFirstInfoRow = "(" + fareaWidget
            + "//ul[@class='data']/li[contains(@class,'tuple') and contains(@class,'info')])[1]";
    private final String departmentLastInfoRow = "(" + fareaWidget
            + "//ul[@class='data']/li[contains(@class,'tuple') and contains(@class,'info')])[last()]";
    private final String departmentRowNameRel = "//span[contains(@class,'name')]";
    private final String departmentRowCandidatePctRel = "//span[contains(@class,'perc')]";

    // Institute distribution #institute-widget: grid of div.cursor-pointer.group boxes
    private final String instituteWidget = "//div[@id='institute-widget']";
    private final String instituteFirstBox = "(" + instituteWidget
            + "//div[contains(@class,'cursor-pointer') and contains(@class,'group')])[1]";
    private final String instituteFirstBoxName = instituteFirstBox + "//div[contains(@class,'name')]";
    private final String instituteFirstBoxCandidatePct = instituteFirstBox
            + "//p[contains(@class,'text')][contains(.,'Candidates')]/preceding-sibling::p[contains(@class,'value')]";

    // Course distribution #course-widget: same list pattern as company; % in div.value-count
    private final String courseWidgetData = "//div[@id='course-widget']//div[@class='data'][.//span[@class='marker-text' and normalize-space()='Candidates']"
            + " and .//span[@class='marker-text' and normalize-space()='Median CTC'] and .//span[@class='marker-text' and normalize-space()='Expected CTC']]";
    private final String courseFirstRow = "(" + courseWidgetData + "//ul/li[contains(@class,'cursor-pointer')])[1]";
    private final String courseLastRow = "(" + courseWidgetData + "//ul/li[contains(@class,'cursor-pointer')])[last()]";
    private final String courseRowNameRel = "//div[contains(@class,'row-1')]";
    private final String courseRowCandidatePctRel = "//div[contains(@class,'candidates-bar')]//div[contains(@class,'value-count')]";

    // Action: Click Bengaluru
    public void clickBengaluruLocation(){
        generic.click(page, bengaluruRow);
    }

    // Get Overview Count
    public int getOverviewCandidateCount(){
        String text = page.locator(overviewCount).textContent();
        return extractNumber(text);
    }

    // Get company name from first row of Company Distribution widget
    public String getFirstCompanyDistributionName(){
        page.waitForSelector(firstCompanyName);
        return page.locator(firstCompanyName).textContent().trim();
    }

    // Get percentage from first row of Company Distribution widget
    public double getFirstCompanyDistributionPercentage(){
        page.waitForSelector(firstCompanyPercentage);
        String text = page.locator(firstCompanyPercentage).textContent();
        return extractPercentage(text);
    }

    // Compute expected candidate count from total count and percentage
    public int getExpectedCountFromPercentage(int totalCount, double percentage){
        return (int) Math.round((totalCount * percentage) / 100.0);
    }

    // Click first Company Distribution candidate bar
    public void clickFirstCompanyDistributionCandidatesBar(){
        page.waitForSelector(firstCompanyCandidatesBar);
        generic.click(page, firstCompanyCandidatesBar);
    }

    public String getFirstIndustryDistributionName(){
        page.waitForSelector(firstIndustryName);
        return page.locator(firstIndustryName).textContent().trim();
    }

    public double getFirstIndustryDistributionPercentage(){
        page.waitForSelector(firstIndustryCandidatesPct);
        String text = page.locator(firstIndustryCandidatesPct).textContent();
        return extractPercentage(text);
    }

    public void clickFirstIndustryDistributionRow(){
        page.waitForSelector(firstIndustryDataRow);
        generic.click(page, firstIndustryDataRow);
    }

    public String getNoticePeriodFirstOptionLabel(){
        page.waitForSelector(npFirstLabel);
        return page.locator(npFirstLabel).textContent().trim();
    }

    public double getNoticePeriodFirstOptionPercentage(){
        page.waitForSelector(npFirstPct);
        String text = page.locator(npFirstPct).textContent();
        return extractPercentageFlexible(text);
    }

    public void clickNoticePeriodFirstOption(){
        page.waitForSelector(npFirstRow);
        generic.click(page, npFirstRow);
    }

    public String getNoticePeriodLastOptionLabel(){
        page.waitForSelector(npLastLabel);
        return page.locator(npLastLabel).textContent().trim();
    }

    public double getNoticePeriodLastOptionPercentage(){
        page.waitForSelector(npLastPct);
        String text = page.locator(npLastPct).textContent();
        return extractPercentageFlexible(text);
    }

    public void clickNoticePeriodLastOption(){
        page.waitForSelector(npLastRow);
        generic.click(page, npLastRow);
    }

    /** Hover first Expected CTC dot so tooltip shows candidate % (e.g. "8% candidates"). */
    public void hoverSalaryDistributionFirstExpectedCtcDot(){
        Locator dot = page.locator(salaryMatrixFirstExpectedDot);
        dot.scrollIntoViewIfNeeded();
        dot.hover();
        page.waitForTimeout(500);
    }

    /** Call after {@link #hoverSalaryDistributionFirstExpectedCtcDot()}. Parses tooltip line containing '% candidates'. */
    public double getSalaryDistributionTooltipCandidatePercentage(){
        page.waitForSelector(salaryTooltipCandidatesLine);
        String text = page.locator(salaryTooltipCandidatesLine).first().textContent();
        return extractPercentageFlexible(text);
    }

    public void clickSalaryDistributionFirstExpectedCtcDot(){
        Locator dot = page.locator(salaryMatrixFirstExpectedDot);
        dot.scrollIntoViewIfNeeded();
        dot.click();
    }

    public double getTalentMatrixFirstCellCandidatePercentage(){
        page.waitForSelector(talentMatrixFirstDataCell);
        Locator pct = page.locator(talentMatrixFirstDataCell).locator(dataCellCandidatePctSpan).first();
        return extractPercentageFlexible(pct.textContent());
    }

    public void clickTalentMatrixFirstDataCell(){
        Locator cell = page.locator(talentMatrixFirstDataCell);
        cell.scrollIntoViewIfNeeded();
        cell.click();
    }

    public double getTalentMatrixLastCellCandidatePercentage(){
        page.waitForSelector(talentMatrixLastDataCell);
        Locator pct = page.locator(talentMatrixLastDataCell).locator(dataCellCandidatePctSpan).first();
        return extractPercentageFlexible(pct.textContent());
    }

    public void clickTalentMatrixLastDataCell(){
        Locator cell = page.locator(talentMatrixLastDataCell);
        cell.scrollIntoViewIfNeeded();
        cell.click();
    }

    public String getDesignationFirstRowName(){
        page.waitForSelector(designationFirstInfoRow + designationRowNameRel);
        return page.locator(designationFirstInfoRow + designationRowNameRel).first().textContent().trim();
    }

    public double getDesignationFirstRowPercentage(){
        page.waitForSelector(designationFirstInfoRow + designationRowCandidatePctRel);
        return extractPercentageFlexible(page.locator(designationFirstInfoRow + designationRowCandidatePctRel).first().textContent());
    }

    public void clickDesignationFirstRow(){
        page.waitForSelector(designationFirstInfoRow);
        generic.click(page, designationFirstInfoRow);
    }

    public String getDesignationLastRowName(){
        page.waitForSelector(designationLastInfoRow + designationRowNameRel);
        return page.locator(designationLastInfoRow + designationRowNameRel).first().textContent().trim();
    }

    public double getDesignationLastRowPercentage(){
        page.waitForSelector(designationLastInfoRow + designationRowCandidatePctRel);
        return extractPercentageFlexible(page.locator(designationLastInfoRow + designationRowCandidatePctRel).first().textContent());
    }

    public void clickDesignationLastRow(){
        page.waitForSelector(designationLastInfoRow);
        generic.click(page, designationLastInfoRow);
    }

    public String getDepartmentFirstRowName(){
        page.waitForSelector(departmentFirstInfoRow + departmentRowNameRel);
        return page.locator(departmentFirstInfoRow + departmentRowNameRel).first().textContent().trim();
    }

    public double getDepartmentFirstRowPercentage(){
        page.waitForSelector(departmentFirstInfoRow + departmentRowCandidatePctRel);
        return extractPercentageFlexible(page.locator(departmentFirstInfoRow + departmentRowCandidatePctRel).first().textContent());
    }

    public void clickDepartmentFirstRow(){
        page.waitForSelector(departmentFirstInfoRow);
        generic.click(page, departmentFirstInfoRow);
    }

    public String getDepartmentLastRowName(){
        page.waitForSelector(departmentLastInfoRow + departmentRowNameRel);
        return page.locator(departmentLastInfoRow + departmentRowNameRel).first().textContent().trim();
    }

    public double getDepartmentLastRowPercentage(){
        page.waitForSelector(departmentLastInfoRow + departmentRowCandidatePctRel);
        return extractPercentageFlexible(page.locator(departmentLastInfoRow + departmentRowCandidatePctRel).first().textContent());
    }

    public void clickDepartmentLastRow(){
        page.waitForSelector(departmentLastInfoRow);
        generic.click(page, departmentLastInfoRow);
    }

    /** First institute tile (e.g. VTU on overview); layout differs from list widgets. */
    public String getInstituteFirstBoxName(){
        page.waitForSelector(instituteFirstBoxName);
        return page.locator(instituteFirstBoxName).first().textContent().trim();
    }

    public double getInstituteFirstBoxCandidatePercentage(){
        page.waitForSelector(instituteFirstBoxCandidatePct);
        return extractPercentageFlexible(page.locator(instituteFirstBoxCandidatePct).first().textContent());
    }

    public void clickInstituteFirstBox(){
        Locator box = page.locator(instituteFirstBox);
        box.scrollIntoViewIfNeeded();
        box.click();
    }

    public String getCourseFirstRowName(){
        page.waitForSelector(courseFirstRow + courseRowNameRel);
        return page.locator(courseFirstRow + courseRowNameRel).first().textContent().trim();
    }

    public double getCourseFirstRowPercentage(){
        page.waitForSelector(courseFirstRow + courseRowCandidatePctRel);
        return extractPercentageFlexible(page.locator(courseFirstRow + courseRowCandidatePctRel).first().textContent());
    }

    public void clickCourseFirstRow(){
        page.waitForSelector(courseFirstRow);
        generic.click(page, courseFirstRow);
    }

    public String getCourseLastRowName(){
        page.waitForSelector(courseLastRow + courseRowNameRel);
        return page.locator(courseLastRow + courseRowNameRel).first().textContent().trim();
    }

    public double getCourseLastRowPercentage(){
        page.waitForSelector(courseLastRow + courseRowCandidatePctRel);
        return extractPercentageFlexible(page.locator(courseLastRow + courseRowCandidatePctRel).first().textContent());
    }

    public void clickCourseLastRow(){
        page.waitForSelector(courseLastRow);
        generic.click(page, courseLastRow);
    }

    // Utility to extract number
    private int extractNumber(String text) {
        text = text.trim().toUpperCase();

        // Handle lakh format like "2.40 L+"
        if (text.contains("L")) {
            String numberPart = text.replaceAll("[^0-9.]", "");
            double value = Double.parseDouble(numberPart);
            return (int) (value * 100000);
        }

        // Handle normal numeric format like "37,000+"
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    private double extractPercentage(String text){
        return extractPercentageFlexible(text);
    }

    /**
     * Parses percentages from overview labels, tooltips, or {@code <1%} style values.
     */
    private double extractPercentageFlexible(String raw){
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Empty percentage text");
        }
        String text = raw.trim().replace(",", "");
        if (text.contains("<") && text.contains("%")) {
            Matcher lt = Pattern.compile("<\\s*(\\d+(\\.\\d+)?)\\s*%").matcher(text);
            if (lt.find()) {
                return Double.parseDouble(lt.group(1));
            }
            return 0.5; // Assumption: if "<" exists & "%" exists but parsing fails then assume "<1%" ≈ "0.5%"
        }
        Matcher m = Pattern.compile("(\\d+(\\.\\d+)?)\\s*%").matcher(text);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        throw new IllegalArgumentException("Could not parse percentage from: " + raw);
    }
}

