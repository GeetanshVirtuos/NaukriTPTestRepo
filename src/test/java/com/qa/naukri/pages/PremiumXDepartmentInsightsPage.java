package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PremiumX Talent Insights — Department tab ({@code /v3/premiumx/insights/farea}).
 */
public class PremiumXDepartmentInsightsPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXDepartmentInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    /** Wait until overview widgets are ready before opening a Talent insights sub-tab. */
    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String totalProfilesAIText = "//span[contains(normalize-space(), \"+ Premium profiles\")]";
    private final String talentInsightsDepartmentNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/farea')]";
    /**
     * Department distribution uses {@code ul.TableComponent} with a header row mentioning Department.
     */
    private final String departmentDistributionTable =
            "(//ul[contains(@class,'TableComponent')][.//li[contains(@class,'table-header-row')]"
                    + "//*[contains(normalize-space(.),'Department')]])[1]";
    private final String paginationPage10 = "//button[@data-testid='pagination-4']";

    public void clickTalentInsightsDepartmentNav() {
        generic.waitForSelector(page, overviewCount);
        generic.waitForSelector(page, talentInsightsDepartmentNav);
        generic.click(page, talentInsightsDepartmentNav);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /**
     * Total candidate pool on this tab comes from the top AI strip ("…+ Premium profiles"), not the overview summary card.
     */
    public int getTotalCandidatesFromAIHeader() {
        String text = page.locator(totalProfilesAIText).first().textContent();
        System.out.println("53: "+extractNumber(text));
        return extractNumber(text);
    }

    private Locator distributionTable() {
        return page.locator("xpath=" + departmentDistributionTable);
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

        // Keep only meaningful prefix like "2.4L+" or "37000+"
        text = text.split("\\s+")[0];  // removes "+ Premium profiles"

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
