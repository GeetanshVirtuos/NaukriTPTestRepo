package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PremiumX Talent Insights — Institute tab ({@code /v3/premiumx/insights/institute}).
 */
public class PremiumXInstituteInsightsPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXInstituteInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String totalProfilesAIText = "//span[contains(normalize-space(), \"+ Premium profiles\")]";
    private final String talentInsightsInstituteNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/institute')]";
    private final String instituteDistributionTable =
            "(//ul[contains(@class,'TableComponent')][.//li[contains(@class,'table-header-row')]"
                    + "//*[contains(normalize-space(.),'Institute')]])[1]";
    private final String paginationPage10 = "//button[@data-testid='pagination-10']";

    public void clickTalentInsightsInstituteNav() {
        generic.waitForSelector(page, overviewCount);
        generic.waitForSelector(page, talentInsightsInstituteNav);
        generic.click(page, talentInsightsInstituteNav);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    public int getTotalCandidatesFromAIHeader() {
        String text = page.locator(totalProfilesAIText).first().textContent();
        return extractNumber(text);
    }

    private Locator distributionTable() {
        return page.locator("xpath=" + instituteDistributionTable);
    }

    public String getDistributionTableFirstDataRowTitle() {
        Locator row = distributionTable().locator("li.table-data-row").first();
        Locator titled = row.locator("[title]").first();
        String title = titled.getAttribute("title");
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return titled.textContent().trim();
    }

    public double getDistributionTableFirstDataRowCandidatePercentage() {
        Locator row = distributionTable().locator("li.table-data-row").first();
        return extractPercentageFlexible(row.innerText());
    }

    public void clickDistributionTableFirstDataRow() {
        distributionTable().locator("li.table-data-row").first().click();
    }

    public String getDistributionTableLastDataRowTitleOnCurrentPage() {
        Locator row = distributionTable().locator("li.table-data-row").last();
        Locator titled = row.locator("[title]").first();
        String title = titled.getAttribute("title");
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return titled.textContent().trim();
    }

    public double getDistributionTableLastDataRowCandidatePercentageOnCurrentPage() {
        Locator row = distributionTable().locator("li.table-data-row").last();
        return extractPercentageFlexible(row.innerText());
    }

    public void clickDistributionTableLastDataRowOnCurrentPage() {
        distributionTable().locator("li.table-data-row").last().click();
    }

    public void clickDistributionTableLastPaginationPage() {
        generic.click(page, paginationPage10);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    public int getExpectedCountFromPercentage(int totalCandidates, double percentage) {
        return (int) Math.round((totalCandidates * percentage) / 100.0);
    }

    static int extractNumber(String text) {
        text = text.trim().toUpperCase();
        text = text.split("\\s+")[0];

        if (text.contains("L")) {
            String numberPart = text.replaceAll("[^0-9.]", "");
            double value = Double.parseDouble(numberPart);
            return (int) (value * 100000);
        }

        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    private double extractPercentageFlexible(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Empty percentage text");
        }
        String text = raw.trim().replace(",", "");
        if (text.contains("<") && text.contains("%")) {
            Matcher lt = Pattern.compile("<\\s*(\\d+(\\.\\d+)?)\\s*%").matcher(text);
            if (lt.find()) {
                return Double.parseDouble(lt.group(1));
            }
            return 0.5;
        }
        Matcher m = Pattern.compile("(\\d+(\\.\\d+)?)\\s*%").matcher(text);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        throw new IllegalArgumentException("Could not parse percentage from: " + raw);
    }
}
