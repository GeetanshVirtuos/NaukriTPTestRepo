package com.qa.naukri.pages;

import com.microsoft.playwright.Page;

public class PremiumXResdexSRPPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXResdexSRPPage(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // Locator: Candidate Count
    private final String candidateCount = "//div[@class='ai-text']";

    // Applied Filters Section
    private final String filtersTabHeading = "//span[@class=\"filters-heading\"]";
    private final String moreFiltersButton = "//span[contains(@class,'more')]";
    private final String bengaluruFilterRemove1 = "//div[@class='applied-filters top-border']//div[contains(@class,'suggestor-tag')]//span[@title='Bengaluru']/following-sibling::i";
    private final String bengaluruFilterRemove2 = "//div[@class='all-applied-filters']//div[contains(@class,'suggestor-tag')]//span[@title='Bengaluru']/following-sibling::i";

    // Wait for SRP Load
    public void waitForSRPLoad(){
        generic.waitForLoadstate(page);
    }

    // Get Count
    public int getResdexCount(){
        String text = page.locator(candidateCount).textContent();
        return extractNumber(text);
    }

    // Remove Bengaluru Filter (handles both states)
    public void removeBengaluruFilterIfPresent(){

        // Wait for filters tab to load
        generic.waitForSelector(page, filtersTabHeading);

        // Check if directly visible
        if(page.locator(bengaluruFilterRemove1).count() > 0){
            generic.click(page, bengaluruFilterRemove1);
            return;
        }

        // Else click "more" to expand
        if(page.locator(moreFiltersButton).count() > 0){
            generic.click(page, moreFiltersButton);

            // After expansion
            if(page.locator(bengaluruFilterRemove2).count() > 0){
                generic.click(page, bengaluruFilterRemove2);
            }
        }
    }

    private int extractNumber(String text){
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    // Method to print the current URL: For Debugging purposes
    public void printCurrentUrl() {
        System.out.println(page.url());
    }
}