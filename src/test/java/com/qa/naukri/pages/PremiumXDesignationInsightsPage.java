package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PremiumX Talent Insights — Designation tab ({@code /v3/premiumx/insights/designation}).
 */
public class PremiumXDesignationInsightsPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXDesignationInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    private final String talentInsightsDesignationNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/designation')]";
    private final String totalCandidatesSummary = "//p[normalize-space()='Total candidates']/following-sibling::p[1]";
    private final String designationDistributionList =
            "//p[normalize-space()='Designation distribution']/following::ul[contains(.,'Current Designation')][1]";
    private final String paginationPage10 = "//button[@data-testid='pagination-10']";

    private Locator barChart() {
        return page.locator(".designation-bar-chart.designation-recharts-wrapper");
    }

    public void clickTalentInsightsDesignationNav() {
        page.waitForSelector(talentInsightsDesignationNav);
        generic.click(page, talentInsightsDesignationNav);
    }

    public int getTotalCandidatesFromSummaryCard() {
        page.waitForFunction(
                "selector => /\\d/.test(document.evaluate(selector, document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue?.textContent || '')",
                totalCandidatesSummary
        );
        String text = page.locator(totalCandidatesSummary).first().textContent();
        System.out.println("48: "+text);
        return extractNumber(text);
    }

    public void selectTopDesignationsCandidatesTab() {
        page.getByTestId("tab-0").click();
        page.waitForTimeout(400);
    }

    public void selectTopDesignationsSalaryTab() {
        page.getByTestId("tab-1").click();
        page.waitForTimeout(500);
    }

    public void hoverFirstTopDesignationsBar() {
        Locator wrap = barChart();
        wrap.scrollIntoViewIfNeeded();
        wrap.locator("g.recharts-bar-rectangle").first().hover();
        page.waitForTimeout(600);
    }

    public void clickFirstTopDesignationsBar() {
        Locator wrap = barChart();
        wrap.scrollIntoViewIfNeeded();
        wrap.locator("g.recharts-bar-rectangle").first().click();
    }

    /**
     * Tooltip after hovering a bar in Candidates mode — contains a {@code Candidates : X.XX%} line.
     */
    public double getBarChartTooltipCandidatesPercentage() {
        Locator tip = page.locator(".recharts-tooltip-wrapper").first();
        tip.waitFor(new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE));
        String text = tip.innerText();
        return extractPercentageFlexible(text);
    }

    /** Expected count using % read from Candidates-axis tooltip for the same bar order (used when Salary axis has no %). */
    public int getExpectedCountFromPercentage(int totalCandidates, double percentage) {
        return (int) Math.round((totalCandidates * percentage) / 100.0);
    }

    // --- Designation distribution table (list-based) ---

    private Locator distributionList() {
        return page.locator("xpath=" + designationDistributionList);
    }

    public String getDistributionTableFirstDataRowTitle() {
        Locator row = distributionList().locator(":scope > li").nth(1);
        Locator titled = row.locator("[title]").first();
        String title = titled.getAttribute("title");
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return titled.textContent().trim();
    }

    public double getDistributionTableFirstDataRowCandidatePercentage() {
        Locator row = distributionList().locator(":scope > li").nth(1);
        return extractPercentageFlexible(row.innerText());
    }

    public void clickDistributionTableFirstDataRow() {
        distributionList().locator(":scope > li").nth(1).click();
    }

    public String getDistributionTableLastDataRowTitleOnCurrentPage() {
        Locator row = distributionList().locator(":scope > li").last();
        Locator titled = row.locator("[title]").first();
        String title = titled.getAttribute("title");
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return titled.textContent().trim();
    }

    public double getDistributionTableLastDataRowCandidatePercentageOnCurrentPage() {
        Locator row = distributionList().locator(":scope > li").last();
        return extractPercentageFlexible(row.innerText());
    }

    public void clickDistributionTableLastDataRowOnCurrentPage() {
        distributionList().locator(":scope > li").last().click();
    }

    /**
     * Clicks the highest numbered pagination button next to "Showing …" (last page).
     */
    public void clickDistributionTableLastPaginationPage() {
        generic.click(page, paginationPage10);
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
