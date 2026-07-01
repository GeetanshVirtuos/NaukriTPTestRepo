package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PremiumX Talent Insights — Company tab ({@code /v3/premiumx/insights/company}).
 */
public class PremiumXCompanyInsightsPage {

    /** One row of data from the Company distribution table. */
    public static class CompanyRow {
        public final String name;
        public final double medianCtcLakhs;

        public CompanyRow(String name, double medianCtcLakhs) {
            this.name = name;
            this.medianCtcLakhs = medianCtcLakhs;
        }

        @Override
        public String toString() {
            return name + " (\u20b9" + medianCtcLakhs + "L)";
        }
    }

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXCompanyInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String totalProfilesAIText = "//span[contains(normalize-space(), \"+ Premium profiles\")]";
    private final String talentInsightsCompanyNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/company')]";
    /**
     * Company distribution uses {@code ul.TableComponent} with a header row mentioning Company.
     */
    private final String companyDistributionTable =
            "(//ul[contains(@class,'TableComponent')][.//li[contains(@class,'table-header-row')]"
                    + "//*[contains(normalize-space(.),'Company')]])[1]";
    private final String paginationPage10 = "//button[@data-testid='pagination-4']";

    // Sort-by dropdown and its options
    private final String sortByDropdownBtn =
            "//button[@data-testid='sort-by-menu-dropdown-button']";
    private final String sortByCandidatesOption =
            "//div[@role='listbox']//span[normalize-space()='Candidates']";
    private final String sortByAIRelevanceOption =
            "//div[@role='listbox']//span[normalize-space()='AI-relevance']";

    // Page-size dropdown and the 40 option
    private final String pageSizeDropdownBtn =
            "//button[@data-testid='pagination-menu-dropdown-button']";
    private final String pageSize40Option =
            "//ul//li[normalize-space()='40']";

    public void clickTalentInsightsCompanyNav() {
        generic.waitForSelector(page, overviewCount);
        generic.waitForSelector(page, talentInsightsCompanyNav);
        generic.click(page, talentInsightsCompanyNav);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /**
     * Total candidate pool on this tab comes from the top AI strip ("…+ Premium profiles"), not the overview summary card.
     */
    public int getTotalCandidatesFromAIHeader() {
        String text = page.locator(totalProfilesAIText).first().textContent();
        return extractNumber(text);
    }

    private Locator distributionTable() {
        return page.locator("xpath=" + companyDistributionTable);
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

    /** Opens the sort dropdown and selects "Candidates". Waits for table to re-render. */
    public void selectSortByCandidates() {
        generic.click(page, sortByDropdownBtn);
        generic.waitForSelector(page, sortByCandidatesOption);
        generic.click(page, sortByCandidatesOption);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /** Opens the sort dropdown and selects "AI-relevance". Waits for table to re-render. */
    public void selectSortByAIRelevance() {
        generic.click(page, sortByDropdownBtn);
        generic.waitForSelector(page, sortByAIRelevanceOption);
        generic.click(page, sortByAIRelevanceOption);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /** Opens the page-size dropdown and selects 40 results per page. Waits for table to re-render. */
    public void selectPageSize40() {
        generic.click(page, pageSizeDropdownBtn);
        generic.waitForSelector(page, pageSize40Option);
        generic.click(page, pageSize40Option);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /**
     * Reads the first {@code n} data rows from the company distribution table and returns each
     * row's company name and parsed Median CTC (in Lakhs). If fewer than {@code n} rows are
     * present, all visible rows are returned.
     */
    public List<CompanyRow> readTopNCompanyRows(int n) {
        Locator rows = distributionTable().locator("li.table-data-row");
        rows.first().waitFor();
        int total = rows.count();
        int limit = Math.min(n, total);
        List<CompanyRow> result = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            Locator row = rows.nth(i);
            Locator titled = row.locator("[title]").first();
            String title = titled.getAttribute("title");
            String name = (title != null && !title.isBlank()) ? title.trim() : titled.textContent().trim();
            double ctc = parseCtcToLakhs(row.innerText());
            result.add(new CompanyRow(name, ctc));
        }
        return result;
    }

    /**
     * Parses the first CTC value found in a row's inner text.
     * Handles both Lakh format (e.g. {@code \u20b9 40.0L}) and Crore format (e.g. {@code \u20b9 5.16Cr}),
     * converting Crores to Lakhs for uniform comparison.
     * Returns {@code 0.0} when no CTC is present (e.g. a dash).
     */
    private double parseCtcToLakhs(String rowText) {
        Matcher m = Pattern.compile("\u20b9\\s*([\\d.]+)\\s*(Cr|L)").matcher(rowText);
        if (m.find()) {
            double val = Double.parseDouble(m.group(1));
            return "Cr".equals(m.group(2)) ? val * 100.0 : val;
        }
        return 0.0;
    }

    // Utility to extract number
    static int extractNumber(String text) {
        text = text.trim().toUpperCase();

        // Keep only meaningful prefix like "2.4L+" or "37000+"
        text = text.split("\\+")[0];  // removes "+ Premium profiles"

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
