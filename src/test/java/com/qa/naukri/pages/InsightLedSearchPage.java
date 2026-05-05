package com.qa.naukri.pages;

import com.microsoft.playwright.Page;

public class InsightLedSearchPage {
    GenericFunctionsLibrary generic;
    Page page;


    public InsightLedSearchPage (GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // Locators for Insight Led Search Form
    private final String keywordsInputBox = "//input[@data-testid=\"keyword-suggestor-input\"]";
    private final String minExperienceInput  = "//input[@data-testid=\"experience-min-select\"]";
    private final String maxExperienceInput  = "//input[@data-testid=\"experience-max-select\"]";
    private final String locationInput = "//input[@data-testid=\"landing-view-skills-location-input\"]";
    private final String searchProfilesBtn = "//button[@data-testid=\"keyword-suggestor-submit-button\"]";

    // Overview Page Locators
    private final String totalCandidateCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";

    // Actions
    public void fillForm(){
        // We have our own generic class in which we have written our own click, fill, press Enter methods.
        // Where needed, you can also use playwrights built-in methods!

        // Keywords
        generic.click(page, keywordsInputBox);
        generic.fill(page, keywordsInputBox, "Java");
        generic.pressEnter(page);

        generic.fill(page, keywordsInputBox, "Python");
        generic.pressEnter(page);

        // Min Experience
        generic.click(page, minExperienceInput);
        generic.fill(page, minExperienceInput, "5");
        generic.pressEnter(page);

        // Max Experience
        generic.click(page, maxExperienceInput);
        generic.fill(page, maxExperienceInput, "12");
        generic.pressEnter(page);

        // Location
        generic.click(page, locationInput);
        generic.fill(page, locationInput, "Bengaluru");
        generic.pressEnter(page);

        generic.fill(page, locationInput, "Mumbai");
        generic.pressEnter(page);

    }

    public void clickSearch(){
        generic.click(page, keywordsInputBox); // Click top of the form to make sure Submit button is not overlayed by some dropdown
        generic.click(page, searchProfilesBtn);
    }

    public String getTotalCandidateCount(){
        page.waitForSelector(totalCandidateCount);
        return page.locator(totalCandidateCount).innerText();
    }

    public boolean isCandidateCountValid(){
        String text = getTotalCandidateCount();
        return text.matches(".*\\d+.*"); // checks if any digit exists
    }

}

