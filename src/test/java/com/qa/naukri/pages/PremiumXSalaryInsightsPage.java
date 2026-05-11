package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PremiumX Talent Insights — Salary tab.
 */
public class PremiumXSalaryInsightsPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXSalaryInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // ---------------- Navigation ----------------

    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String talentInsightsSalaryNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/salary')]";

    public void clickTalentInsightsSalaryNav() {
        generic.waitForSelector(page, overviewCount);
        generic.waitForSelector(page, talentInsightsSalaryNav);
        generic.click(page, talentInsightsSalaryNav);
        salaryCurveContainer().locator("svg.recharts-surface").first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        trendsContainer().locator("svg.recharts-surface").first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        page.waitForTimeout(800);
    }

    // ---------------- Containers ----------------

    /** Outer card containing the "Salary curve" recharts widget. */
    private Locator salaryCurveContainer() {
        return page.locator(
                "xpath=//div[contains(@class,'graph-container')][.//span[normalize-space()='Salary curve']]");
    }

    /** Outer card containing the "Trends" recharts widget. */
    private Locator trendsContainer() {
        return page.locator(
                "xpath=//div[contains(@class,'graph-container')][.//span[normalize-space()='Trends']]");
    }

    // ---------------- Trends sub-tab toggles ----------------

    public void selectTrendsMedianCTCTab() {
        trendsContainer().locator("button", new Locator.LocatorOptions().setHasText("Median CTC"))
                .first().click();
        page.waitForTimeout(400);
    }

    public void selectTrendsDistributionTab() {
        trendsContainer().locator("button", new Locator.LocatorOptions().setHasText("Distribution"))
                .first().click();
        page.waitForTimeout(400);
    }

    // ---------------- Dots ----------------

    /**
     * Data dots for the "Salary curve" widget — the 5 plotted percentile points
     * (10%, 25%, 50%, 75%, 90%). The reference dot at the median CTC marker is excluded
     * because it lives under {@code recharts-reference-dot} rather than {@code recharts-area-dots}.
     */
    private Locator salaryCurveDots() {
        return salaryCurveContainer().locator(
                "xpath=.//*[name()='g' and contains(@class,'recharts-area-dots')]"
                        + "//*[name()='circle' and @r='8']");
    }

    /**
     * Data dots for the "Trends" widget. Each x-position (years bucket) has two stacked
     * dots (one per series); hovering any one of them surfaces the same tooltip for that bucket.
     *
     * The Median-CTC sub-view renders dots inside {@code g.recharts-area-dots} while the
     * Distribution sub-view uses {@code g.recharts-line-dots}, so this selector accepts either.
     */
    private Locator trendsDots() {
        return trendsContainer().locator(
                "xpath=.//*[name()='g'][contains(@class,'recharts-area-dots')"
                        + " or contains(@class,'recharts-line-dots')]"
                        + "//*[name()='circle' and @r='8']");
    }

    // ---------------- Hover helpers ----------------

    /**
     * Hovers a dot using a real mouse move (not just CSS hover). Recharts only renders the
     * tooltip in response to actual {@code mousemove} events received by the chart wrapper,
     * so synthetic events dispatched via JavaScript are unreliable.
     */
    private void hoverDot(Locator dot) {
        dot.scrollIntoViewIfNeeded();
        BoundingBox box = dot.boundingBox();
        if (box == null) {
            throw new IllegalStateException("Could not get bounding box for chart dot");
        }
        double cx = box.x + box.width / 2.0;
        double cy = box.y + box.height / 2.0;
        // Slide in from a nearby offset to make sure mousemove events fire on the chart wrapper.
        page.mouse().move(cx - 30, cy - 30);
        page.mouse().move(cx, cy, new Mouse.MoveOptions().setSteps(5));
        page.waitForTimeout(400);
    }

    /**
     * @param percentileIndex 0..4 — corresponds to the 10%, 25%, 50%, 75%, 90% dots in order.
     */
    public void hoverSalaryCurveDot(int percentileIndex) {
        Locator dots = salaryCurveDots();
        dots.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        hoverDot(dots.nth(percentileIndex));
    }

    /**
     * @param dotIndex within the trends dots collection (Median CTC and Distribution views
     *                 both expose one row of dots per series at the 7 experience buckets).
     */
    public void hoverTrendsDot(int dotIndex) {
        Locator dots = trendsDots();
        dots.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        hoverDot(dots.nth(dotIndex));
    }

    // ---------------- Tooltips ----------------

    /** Visible tooltip wrapper inside the Salary curve container. */
    private Locator salaryCurveVisibleTooltip() {
        return salaryCurveContainer().locator(
                "xpath=.//div[contains(@class,'recharts-tooltip-wrapper')"
                        + " and contains(@style,'visibility: visible')]");
    }

    /** Visible tooltip wrapper inside the Trends container. */
    private Locator trendsVisibleTooltip() {
        return trendsContainer().locator(
                "xpath=.//div[contains(@class,'recharts-tooltip-wrapper')"
                        + " and contains(@style,'visibility: visible')]");
    }

    public String getSalaryCurveTooltipText() {
        Locator tip = salaryCurveVisibleTooltip();
        tip.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        String text = tip.first().innerText().trim();
        return text;
    }

    public String getTrendsTooltipText() {
        Locator tip = trendsVisibleTooltip();
        tip.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return tip.first().innerText().trim();
    }

    // ---------------- View Candidates click → opens Resdex SRP in new tab ----------------

    /** Clicks the "View Candidates" button inside the visible Salary curve tooltip. */
    public void clickSalaryCurveViewCandidates() {
        Locator btn = salaryCurveVisibleTooltip().locator(
                "xpath=.//button[contains(normalize-space(.),'View Candidates')]");
        btn.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        btn.first().click();
    }

    /** Clicks the "View Candidates" button inside the visible Trends tooltip. */
    public void clickTrendsViewCandidates() {
        Locator btn = trendsVisibleTooltip().locator(
                "xpath=.//button[contains(normalize-space(.),'View Candidates')]");
        btn.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        btn.first().click();
    }

    // ---------------- Tooltip text validators ----------------

    /**
     * Validates the Salary curve tooltip matches the expected layout:
     * a percentage (e.g. {@code 25.0%}), the literal phrase
     * {@code of candidates earn less than}, a CTC value of the form
     * {@code ₹ <number> Lakhs}, and the {@code View Candidates} CTA.
     */
    public boolean isSalaryCurveTooltipFormatValid(String tooltipText) {
        if (tooltipText == null || tooltipText.isBlank()) {
            return false;
        }
        String normalized = tooltipText.replaceAll("\\s+", " ").trim();
        Pattern p = Pattern.compile(
                "(\\d+(\\.\\d+)?)\\s*%\\s*of\\s*candidates\\s*earn\\s*less\\s*than"
                        + ".*?₹\\s*\\d+(\\.\\d+)?\\s*Lakhs"
                        + ".*?View\\s*Candidates",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        return p.matcher(normalized).find();
    }

    /**
     * Validates that the Trends tooltip exposes a candidates percentage line and the
     * {@code View Candidates} CTA. Median CTC and Distribution sub-views differ in their
     * inner rows, so this check is intentionally lenient on the body.
     */
    public boolean isTrendsTooltipFormatValid(String tooltipText) {
        if (tooltipText == null || tooltipText.isBlank()) {
            return false;
        }
        String normalized = tooltipText.replaceAll("\\s+", " ").trim();
        Pattern p = Pattern.compile(
                "(\\d+(\\.\\d+)?)\\s*%\\s*candidates"
                        + ".*?₹\\s*\\d+(\\.\\d+)?\\s*Lakhs"
                        + ".*?View\\s*Candidates",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        return p.matcher(normalized).find();
    }

    /** Extracts the leading percentage value from a tooltip string. */
    public double extractTooltipPercentage(String tooltipText) {
        if (tooltipText == null) {
            throw new IllegalArgumentException("Empty tooltip text");
        }
        Matcher m = Pattern.compile("(\\d+(\\.\\d+)?)\\s*%").matcher(tooltipText);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        throw new IllegalArgumentException("No percentage found in tooltip: " + tooltipText);
    }

    // ============================================================
    // Talent matrix (heat map under #salary-matrix)
    // ============================================================

    /** Salary tab summary card → "Total candidates" value (e.g. {@code 19.50 L+}). */
    private final String totalCandidatesSummary =
            "//p[normalize-space()='Total candidates']/following-sibling::p[1]";

    /** Premium-only universe count exposed in the AI strip (e.g. {@code 40,000+ Premium profiles}). */
    private final String totalProfilesAIText =
            "//span[contains(normalize-space(), \"+ Premium profiles\")]";

    /** Outer "Talent matrix" heat-map container. */
    private final String talentMatrixContainer = "//div[@id='salary-matrix']";

    /** "Add" CTA that opens the secondary-dimension picker. */
    private final String addDimensionCta = talentMatrixContainer + "//div[@id='add-dimension-cta']";

    /** Dropdown shown after clicking {@link #addDimensionCta}; options are spans. */
    private final String addDimensionOptionByText =
            "//div[contains(@class,'shadow-dropdown')]//span[normalize-space()='%s']";

    /** Secondary-dimension dropdown shown only after a column has been added. */
    private final String secondaryDimensionDropdown = "//div[@data-testid='d3-dropdown']";

    /** All clickable data cells in the matrix (year buckets across each dimension row). */
    private final String talentMatrixDataCell =
            talentMatrixContainer + "//div[contains(@class,'data-rows')]//div[contains(@class,'data-cell')]";

    /** Inside a cell, the percentage span (always {@code N.NN%}). */
    private final String dataCellPercentSpan = "xpath=.//span[contains(.,'%')]";

    /**
     * Reads the AI-strip Premium-profiles total (matches the convention used by
     * the Department/Industry/Institute Talent Insights pages).
     */
    public int getTotalCandidatesFromAIHeader() {
        String text = page.locator(totalProfilesAIText).first().textContent();
        return extractNumber(text);
    }

    /**
     * Reads the Salary tab's own "Total candidates" summary card. This value is
     * the universe used to compute matrix-cell percentages and is typically
     * larger than the AI-strip Premium count (e.g. {@code 19.50 L+} vs
     * {@code 40,000+}).
     */
    public int getTotalCandidatesFromSalarySummary() {
        Locator card = page.locator(totalCandidatesSummary).first();
        card.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return extractNumber(card.textContent());
    }

    /** Computes the expected absolute count from a total and a percentage. */
    public int getExpectedCountFromPercentage(int totalCount, double percentage) {
        return (int) Math.round((totalCount * percentage) / 100.0);
    }

    /** Scrolls the Talent matrix into view. */
    public void scrollTalentMatrixIntoView() {
        Locator matrix = page.locator(talentMatrixContainer);
        matrix.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        matrix.scrollIntoViewIfNeeded();
        page.waitForTimeout(300);
    }

    /**
     * Adds a secondary dimension column to the Talent matrix.
     *
     * Clicks the "Add" CTA, picks the option matching {@code optionName} from the
     * exposed dropdown, and waits until the secondary-dimension dropdown
     * ({@code data-testid="d3-dropdown"}) is rendered.
     *
     * @param optionName one of {@code "Company"}, {@code "Industry"},
     *                   {@code "Department"}, {@code "Designation"} — must match
     *                   the visible label in the dropdown exactly.
     */
    public void addSalaryMatrixSecondaryColumn(String optionName) {
        scrollTalentMatrixIntoView();

        Locator addBtn = page.locator(addDimensionCta);
        addBtn.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        addBtn.scrollIntoViewIfNeeded();
        addBtn.click();
        page.waitForTimeout(300);

        Locator option = page.locator(String.format(addDimensionOptionByText, optionName));
        option.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        option.first().click();

        // Wait for the secondary dropdown to render — that's the visible signal
        // that the new column has been wired up and rows have re-rendered.
        page.locator(secondaryDimensionDropdown).first()
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        // Brief settle so the data cells fully repopulate (counts/percentages re-flow).
        page.waitForTimeout(800);
    }

    /** Number of clickable data cells in the matrix (rows × year-buckets). */
    public int getTalentMatrixDataCellCount() {
        Locator cells = page.locator(talentMatrixDataCell);
        cells.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        return cells.count();
    }

    /** Reads the percentage of candidates in the cell at the given index. */
    public double getTalentMatrixCellCandidatePercentage(int cellIndex) {
        Locator cell = page.locator(talentMatrixDataCell).nth(cellIndex);
        cell.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        Locator pct = cell.locator(dataCellPercentSpan).first();
        return extractPercentageFlexible(pct.textContent());
    }

    /**
     * Clicks a data cell. Playwright's {@link Locator#click()} performs an
     * implicit hover first, which is also what triggers the cell's "enlarged"
     * visual state — so no explicit hover step is needed.
     */
    public void clickTalentMatrixDataCell(int cellIndex) {
        Locator cell = page.locator(talentMatrixDataCell).nth(cellIndex);
        cell.scrollIntoViewIfNeeded();
        cell.click();
    }

    /** Convenience: percentage of the first (top-left) data cell. */
    public double getTalentMatrixFirstCellCandidatePercentage() {
        return getTalentMatrixCellCandidatePercentage(0);
    }

    /** Convenience: clicks the first (top-left) data cell. */
    public void clickTalentMatrixFirstDataCell() {
        clickTalentMatrixDataCell(0);
    }

    /** Convenience: percentage of the last (bottom-right) data cell. */
    public double getTalentMatrixLastCellCandidatePercentage() {
        return getTalentMatrixCellCandidatePercentage(getTalentMatrixDataCellCount() - 1);
    }

    /** Convenience: clicks the last (bottom-right) data cell. */
    public void clickTalentMatrixLastDataCell() {
        clickTalentMatrixDataCell(getTalentMatrixDataCellCount() - 1);
    }

    // ---------------- Number / percentage parsing ----------------

    /**
     * Parses values like {@code 40,000+}, {@code 19.50 L+}, or {@code 2.4 L+}
     * into an absolute integer count.
     */
    private static int extractNumber(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Empty count text");
        }
        text = text.trim().toUpperCase();
        // Drop any trailing label such as "Premium profiles" — we only need the leading number.
        text = text.split("\\s+")[0];
        if (text.contains("L")) {
            String numberPart = text.replaceAll("[^0-9.]", "");
            double value = Double.parseDouble(numberPart);
            return (int) (value * 100000);
        }
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    /** Parses {@code 6.89%}, {@code <1%}, etc. into a numeric percentage. */
    private static double extractPercentageFlexible(String raw) {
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
