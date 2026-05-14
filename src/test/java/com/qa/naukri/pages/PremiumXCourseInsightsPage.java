package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PremiumX Talent Insights — Course tab ({@code /v3/premiumx/insights/course}).
 */
public class PremiumXCourseInsightsPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXCourseInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String totalProfilesAIText = "//span[contains(normalize-space(), \"+ Premium profiles\")]";
    private final String talentInsightsCourseNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/course')]";
    /**
     * Course insights table is a {@code ul.TableComponent}; the sticky header row labels the first
     * column <b>Education</b> (course / degree names) — it does <em>not</em> contain the word "Course",
     * so matching on {@code Course} never resolves and navigation waits time out.
     */
    private final String courseDistributionTable =
            "(//ul[contains(@class,'TableComponent')][.//li[contains(@class,'table-header-row')]"
                    + "//*[contains(normalize-space(.),'Education')]])[1]";

    public void clickTalentInsightsCourseNav() {
        generic.waitForSelector(page, overviewCount);
        generic.waitForSelector(page, talentInsightsCourseNav);
        generic.click(page, talentInsightsCourseNav);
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
        return page.locator("xpath=" + courseDistributionTable);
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

    /**
     * Clicks the <b>highest</b> numbered {@code data-testid="pagination-N"} button (N integer only).
     * The Course tab exposes a variable page count (e.g. 6 or 8 pages); unlike Department, the last
     * page is not always {@code pagination-4}.
     */
    public void clickDistributionTableLastPaginationPage() {
        Locator buttons = page.locator("xpath=//button[starts-with(@data-testid,'pagination-')]");
        int count = buttons.count();
        int maxPageNum = -1;
        Locator best = null;
        for (int i = 0; i < count; i++) {
            Locator b = buttons.nth(i);
            String id = b.getAttribute("data-testid");
            if (id == null) {
                continue;
            }
            Matcher m = Pattern.compile("^pagination-(\\d+)$").matcher(id);
            if (m.matches()) {
                int n = Integer.parseInt(m.group(1));
                if (n > maxPageNum) {
                    maxPageNum = n;
                    best = b;
                }
            }
        }
        if (best == null || maxPageNum < 1) {
            throw new IllegalStateException("No numeric pagination button (pagination-N) found on Course tab");
        }
        best.scrollIntoViewIfNeeded();
        best.click();
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    public int getExpectedCountFromPercentage(int totalCandidates, double percentage) {
        return (int) Math.round((totalCandidates * percentage) / 100.0);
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
