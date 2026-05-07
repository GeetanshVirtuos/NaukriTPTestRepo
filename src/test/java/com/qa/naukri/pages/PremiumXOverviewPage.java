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

