package com.qa.naukri.pages;

import com.microsoft.playwright.Page;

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
        return Double.parseDouble(text.replace("%", "").replace(",", "").trim());
    }
}

