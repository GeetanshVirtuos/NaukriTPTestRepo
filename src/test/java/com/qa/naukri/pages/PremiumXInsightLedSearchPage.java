package com.qa.naukri.pages;

import com.microsoft.playwright.Page;

public class PremiumXInsightLedSearchPage {
    GenericFunctionsLibrary generic;
    Page page;


    public PremiumXInsightLedSearchPage(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // Locators for Insight Led Search Form : Non-boolean
    private final String keywordsInputBox = "//input[@data-testid=\"keyword-suggestor-input\"]";
    private final String minExperienceInput  = "//input[@data-testid=\"experience-min-select\"]";
    private final String maxExperienceInput  = "//input[@data-testid=\"experience-max-select\"]";
    private final String locationInput = "//input[@data-testid=\"landing-view-skills-location-input\"]";
    private final String searchProfilesBtn = "//button[@data-testid=\"keyword-suggestor-submit-button\"]";

    // Locators for Insight Led Search Form : Boolean
    // Boolean Toggle
    private final String booleanToggleButton = "//button[@data-testid='toggle-button']";

    // Boolean Operators
    private final String andOperatorButton = "//span[@data-testid='operator-AND']";
    private final String orOperatorButton = "//span[@data-testid='operator-OR']";
    private final String notOperatorButton = "//span[@data-testid='operator-NOT']";

    // Recent Searches Section
    private final String recentSearchItems = "//div[contains(@class,'recent-searches')]//ul/li";
    private final String recentSearchText = "xpath=.//p";

    // Buttons inside each recent search item
    private final String fillSearchButton = "xpath=.//button[contains(text(),'Fill this search')]";
    private final String searchProfilesButton = "xpath=.//button[contains(text(),'Search profiles')]";

    // Overview Page Locators
    private final String totalCandidateCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";

    // Actions : Non-boolean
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

        // Commented out for now because of a UI Bug
//        generic.fill(page, locationInput, "Mumbai");
//        generic.pressEnter(page);

    }

    public void fillForm_Sparse(){
        // Keywords
        generic.click(page, keywordsInputBox);
        generic.fill(page, keywordsInputBox, "Golang");
        generic.pressEnter(page);

        generic.fill(page, keywordsInputBox, "Golang");
        generic.pressEnter(page);

        generic.fill(page, keywordsInputBox, "Company Secretary");
        generic.pressEnter(page);

        generic.fill(page, keywordsInputBox, "Chief Executive Officer");
        generic.pressEnter(page);

        generic.fill(page, keywordsInputBox, "Chief Financial Officer");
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

    // Actions : Boolean
    public void enableBooleanSearch(){
        generic.click(page, booleanToggleButton);
    }

    public void enterKeyword(String keyword){
        generic.click(page, keywordsInputBox);
        generic.fill(page, keywordsInputBox, keyword);
        generic.pressEnter(page);
    }

    public void clickAndOperator(){
        generic.click(page, andOperatorButton);
    }

    public void clickOrOperator(){
        generic.click(page, orOperatorButton);
    }

    public void clickNotOperator(){
        generic.click(page, notOperatorButton);
    }

    public void performBooleanAndSearch(){
        // Ensure Boolean is ON
        enableBooleanSearch();

        // Enter first keyword
        enterKeyword("Java");

        // Click AND
        clickAndOperator();

        // Enter second keyword
        enterKeyword("Javascript");
    }

    // Check if at least one recent search exists
    public boolean isRecentSearchAvailable(){
        int count = page.locator(recentSearchItems).count();
        return count > 0;
    }

    // Validate structure of each recent search item
    public boolean validateRecentSearchStructure(){
        int count = page.locator(recentSearchItems).count();

        if(count == 0){
            System.out.println("No recent searches found.");
            return false;
        }

        for(int i = 0; i < count; i++){
            // Get nth item
            var item = page.locator(recentSearchItems).nth(i);

            // Validate text exists
            boolean hasText = item.locator(recentSearchText).count() > 0;

            // Validate buttons
            boolean hasFillBtn = item.locator(fillSearchButton).count() > 0;
            boolean hasSearchBtn = item.locator(searchProfilesButton).count() > 0;

            if(!(hasText && hasFillBtn && hasSearchBtn)){
                System.out.println("Structure issue in recent search index: " + i);
                return false;
            }
        }

        return true;
    }

    public void clickSearchProfilesFromRecent(int index){
        String dynamicSearchBtn = "(" + recentSearchItems + ")[" + (index + 1) + "]" + "//button[contains(text(),'Search profiles')]";
        generic.click(page, dynamicSearchBtn);
    }

    public void clickFillSearchFromRecent(int index){
        String dynamicFillBtn = "(" + recentSearchItems + ")[" + (index + 1) + "]" + "//button[contains(text(),'Fill this search')]";
        generic.click(page, dynamicFillBtn);
    }

}

