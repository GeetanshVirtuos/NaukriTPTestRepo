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

    // Action: Click Bengaluru
    public void clickBengaluruLocation(){
        generic.click(page, bengaluruRow);
    }

    // Get Overview Count
    public int getOverviewCandidateCount(){
        String text = page.locator(overviewCount).textContent();
        return extractNumber(text);
    }

    // Utility to extract number
    private int extractNumber(String text){
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }
}

