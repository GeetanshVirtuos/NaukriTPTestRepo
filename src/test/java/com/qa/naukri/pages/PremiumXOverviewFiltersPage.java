package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * PremiumX Overview — top filter strip (Location, Industry, Company, …) and the
 * "More Filters" modal (Department, Current designation, Institute, Course),
 * plus verification helpers for individual distribution widgets after a filter is applied.
 *
 * <p>Common DOM patterns observed for every multi-select filter (top-strip and modal):
 * <ul>
 *   <li>Options live in {@code ul.rec-list li.option[title=...]} (sentinel rows {@code li.topmost-marker /
 *   li.top-marker / li.bottom-marker} are intentionally excluded by the {@code li.option} class).</li>
 *   <li>The actual scroll container is the {@code div.wrap} parent of the {@code ul} (not the {@code ul} itself).</li>
 *   <li>The list lazy-loads ~5 more rows each time the {@code div.wrap} is scrolled to its bottom; the
 *   list is exhausted when the option count remains unchanged for several consecutive scrolls.</li>
 * </ul>
 *
 * <p>Differences between filter types:
 * <ul>
 *   <li>Top-strip (Location/Industry/Company): the wrapper has a stable id ({@code #locationFilter},
 *   {@code #industryFilter}, {@code #compFilter}); each filter has its own per-filter Apply button
 *   ({@code button.filter-badge-apply-button}).</li>
 *   <li>"More Filters" modal: every section is wrapped in {@code div.multi-sel-panel.filter-xl} and
 *   identified by an {@code h2} text; a single bottom-of-modal {@code button.apply-but} commits and
 *   closes the modal.</li>
 * </ul>
 */
public class PremiumXOverviewFiltersPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXOverviewFiltersPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    // ---------- Top-strip filter wrappers ----------

    private static final String LOCATION_WRAPPER = "#locationFilter";
    private static final String INDUSTRY_WRAPPER = "#industryFilter";
    private static final String COMPANY_WRAPPER  = "#compFilter";

    private static final String MORE_FILTERS_BADGE       = "div.more-filters-badge";
    private static final String MORE_FILTERS_MODAL       = "div.filter-modal";
    private static final String MORE_FILTERS_APPLY_BTN   = "div.filter-modal button.apply-but";

    private static final String RESET_FILTERS_BUTTON =
            "//div[contains(@class,'filter-button') and normalize-space()='Reset Filters']";

    // ---------- Distribution widgets on Overview ----------

    private static final String LOCATION_WIDGET_NAMES =
            "//div[contains(@class,'location-distribution') and contains(@class,'widget')]"
                    + "//ul[contains(@class,'tab-data')]//span[contains(@class,'city')]";
    /**
     * Scoped to {@code div#industry-widget}. Use {@code d-industry-small}: the large label span is
     * present in DOM but not displayed (responsive layout); {@code scrollIntoViewIfNeeded} on the
     * large span times out. Small span is visible and carries the same {@code title} as the filter option.
     */
    private static final String INDUSTRY_WIDGET_NAMES =
            "//div[@id='industry-widget']//ul[contains(@class,'data')]"
                    + "//li[contains(@class,'tuple') and contains(@class,'info__')]"
                    + "//span[contains(@class,'d-industry-small')]";
    private static final String COMPANY_WIDGET_NAMES =
            "//div[contains(@class,'company-dist') and contains(@class,'widget')]"
                    + "//ul/li//div[contains(@class,'row-1')]";
    private static final String DEPARTMENT_WIDGET_NAMES =
            "//div[contains(@class,'farea-dist') and contains(@class,'widget')]"
                    + "//ul/li[contains(@class,'tuple') and contains(@class,'info')]"
                    + "//span[contains(@class,'name')]";
    private static final String DESIGNATION_WIDGET_NAMES =
            "//div[contains(@class,'desig-dist') and contains(@class,'widget')]"
                    + "//ul/li[contains(@class,'tuple') and contains(@class,'info')]"
                    + "//div[contains(@class,'name')]";
    private static final String INSTITUTE_WIDGET_NAMES =
            "//div[contains(@class,'institute-dist') and contains(@class,'widget')]"
                    + "//div[contains(@class,'cursor-pointer')]"
                    + "//div[contains(@class,'info-temp-text')]/div[contains(@class,'name')]";
    private static final String COURSE_WIDGET_NAMES =
            "//div[contains(@class,'course-dist') and contains(@class,'widget')]"
                    + "//ul/li//div[contains(@class,'row-1')]";

    // =====================================================================
    // Public API — top-strip filters (Location, Industry, Company)
    // =====================================================================

    public void openLocationFilterDropdown() { openTopStripDropdown(LOCATION_WRAPPER); }
    public void openIndustryFilterDropdown() { openTopStripDropdown(INDUSTRY_WRAPPER); }
    public void openCompanyFilterDropdown()  { openTopStripDropdown(COMPANY_WRAPPER); }

    public List<String> selectFirstTwoLocations() { return selectFirstTwoOptions(LOCATION_WRAPPER + " ul.rec-list li.option"); }
    public List<String> selectFirstTwoIndustries() { return selectFirstTwoOptions(INDUSTRY_WRAPPER + " ul.rec-list li.option"); }
    public List<String> selectFirstTwoCompanies()  { return selectFirstTwoOptions(COMPANY_WRAPPER  + " ul.rec-list li.option"); }

    public void scrollLocationDropdownToEnd() { scrollListToEnd(LOCATION_WRAPPER + " ul.rec-list"); }
    public void scrollIndustryDropdownToEnd() { scrollListToEnd(INDUSTRY_WRAPPER + " ul.rec-list"); }
    public void scrollCompanyDropdownToEnd()  { scrollListToEnd(COMPANY_WRAPPER  + " ul.rec-list"); }

    public List<String> selectLastTwoLocations() { return selectLastTwoOptions(LOCATION_WRAPPER + " ul.rec-list li.option"); }
    public List<String> selectLastTwoIndustries() { return selectLastTwoOptions(INDUSTRY_WRAPPER + " ul.rec-list li.option"); }
    public List<String> selectLastTwoCompanies()  { return selectLastTwoOptions(COMPANY_WRAPPER  + " ul.rec-list li.option"); }

    public void applyLocationFilter() { applyTopStripFilter(LOCATION_WRAPPER); }
    public void applyIndustryFilter() { applyTopStripFilter(INDUSTRY_WRAPPER); }
    public void applyCompanyFilter()  { applyTopStripFilter(COMPANY_WRAPPER); }

    /** Visible chip text (e.g. "Location" or "Location (4)keyboard_arrow_right"). */
    public String getLocationChipText() { return chipText(LOCATION_WRAPPER); }
    public String getIndustryChipText() { return chipText(INDUSTRY_WRAPPER); }
    public String getCompanyChipText()  { return chipText(COMPANY_WRAPPER); }

    // =====================================================================
    // Public API — More Filters modal sections
    // (Department, Current designation, Institute, Course)
    // =====================================================================

    public void openMoreFiltersModal() {
        generic.click(page, MORE_FILTERS_BADGE);
        page.locator(MORE_FILTERS_MODAL).waitFor();
        // Wait for at least one section to render its option list
        page.locator(MORE_FILTERS_MODAL + " ul.rec-list li.option").first().waitFor();
    }

    public List<String> selectFirstTwoOptionsInModalSection(String sectionH2Text) {
        return selectFirstTwoOptions(modalSectionOptionsCss(sectionH2Text));
    }

    public void scrollModalSectionToEnd(String sectionH2Text) {
        scrollListToEnd(modalSectionUlCss(sectionH2Text));
    }

    public List<String> selectLastTwoOptionsInModalSection(String sectionH2Text) {
        return selectLastTwoOptions(modalSectionOptionsCss(sectionH2Text));
    }

    public void applyMoreFiltersModal() {
        String urlBefore = page.url();
        generic.click(page, MORE_FILTERS_APPLY_BTN);
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
    }

    // =====================================================================
    // Public API — Reset Filters
    // =====================================================================

    public boolean isResetFiltersButtonVisible() {
        return page.locator("xpath=" + RESET_FILTERS_BUTTON).count() > 0
                && page.locator("xpath=" + RESET_FILTERS_BUTTON).first().isVisible();
    }

    public void clickResetFilters() {
        String urlBefore = page.url();
        page.locator("xpath=" + RESET_FILTERS_BUTTON).first().click();
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
    }

    // =====================================================================
    // Public API — read names from each distribution widget
    // =====================================================================

    public List<String> getLocationWidgetNames()    { return readNames("xpath=" + LOCATION_WIDGET_NAMES); }
    public List<String> getIndustryWidgetNames()    { return readNames("xpath=" + INDUSTRY_WIDGET_NAMES); }
    public List<String> getCompanyWidgetNames()     { return readNames("xpath=" + COMPANY_WIDGET_NAMES); }
    public List<String> getDepartmentWidgetNames()  { return readNames("xpath=" + DEPARTMENT_WIDGET_NAMES); }
    public List<String> getDesignationWidgetNames() { return readNames("xpath=" + DESIGNATION_WIDGET_NAMES); }
    public List<String> getInstituteWidgetNames()   { return readNames("xpath=" + INSTITUTE_WIDGET_NAMES); }
    public List<String> getCourseWidgetNames()      { return readNames("xpath=" + COURSE_WIDGET_NAMES); }

    // =====================================================================
    // Internals
    // =====================================================================

    private void openTopStripDropdown(String wrapperCss) {
        generic.click(page, wrapperCss + " > div");
        page.locator(wrapperCss + " ul.rec-list li.option").first().waitFor();
    }

    private void applyTopStripFilter(String wrapperCss) {
        String urlBefore = page.url();
        generic.click(page, wrapperCss + " button.filter-badge-apply-button");
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
    }

    private String chipText(String wrapperCss) {
        return page.locator(wrapperCss + " > div").first().textContent().trim();
    }

    /** Picks the first two non-marker options in the dropdown and returns their {@code title} attributes. */
    private List<String> selectFirstTwoOptions(String optionsCss) {
        Locator opts = page.locator(optionsCss);
        List<String> picked = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Locator opt = opts.nth(i);
            String title = opt.getAttribute("title");
            opt.click();
            picked.add(title == null ? "" : title.trim());
            page.waitForTimeout(150);
        }
        return picked;
    }

    /** Call after {@link #scrollListToEndJs(String)}; picks last two options currently in DOM. */
    private List<String> selectLastTwoOptions(String optionsCss) {
        Locator opts = page.locator(optionsCss);
        int total = opts.count();
        if (total < 4) {
            throw new IllegalStateException("Filter dropdown has fewer than 4 options after scrolling: " + total);
        }
        List<String> picked = new ArrayList<>();
        for (int idx : new int[]{total - 2, total - 1}) {
            Locator opt = opts.nth(idx);
            String title = opt.getAttribute("title");
            opt.scrollIntoViewIfNeeded();
            opt.click();
            picked.add(title == null ? "" : title.trim());
            page.waitForTimeout(150);
        }
        return picked;
    }

    /**
     * Browser-side scroll loop. Resolves the {@code ul.rec-list} via a Playwright {@link Locator}
     * (so it can accept either a CSS selector or an {@code xpath=...} expression — the modal
     * sections are addressed by XPath because they have to be picked by the section's {@code h2}
     * heading text), then in JS repeatedly scrolls its {@code div.wrap} parent to the bottom and
     * waits ~250ms for new rows to lazy-load. Stops once the option count remains unchanged for
     * several consecutive iterations (or after a hard cap).
     *
     * <p>Hard cap of 500 iterations safely covers the large lists (e.g. Company has 996,
     * Current designation caps at 1,000 server-side).
     */
    private void scrollListToEnd(String ulSelector) {
        page.locator(ulSelector).first().evaluate(
                "async (ul) => {\n" +
                        "  if (!ul) return;\n" +
                        "  const wrap = ul.parentElement;\n" +
                        "  let last = -1, stable = 0, iter = 0;\n" +
                        "  while (iter < 500 && stable < 5) {\n" +
                        "    wrap.scrollTop = wrap.scrollHeight;\n" +
                        "    await new Promise(r => setTimeout(r, 250));\n" +
                        "    const c = ul.querySelectorAll('li.option').length;\n" +
                        "    if (c === last) stable++; else { stable = 0; last = c; }\n" +
                        "    iter++;\n" +
                        "  }\n" +
                        "}"
        );
    }

    /**
     * Reads {@code title} (fallback: text) from every element matched by {@code selector}.
     * Uses {@link WaitForSelectorState#ATTACHED} only — no {@code scrollIntoViewIfNeeded}: several
     * widgets (e.g. industry) render a hidden {@code d-industry-large} sibling next to a visible
     * {@code d-industry-small}; scrolling the hidden node waits until "displayed" and hits the default timeout.
     */
    private List<String> readNames(String selector) {
        System.out.println("270: "+selector); // THIS LINE NOT TO BE REMOVED
        Locator items = page.locator(selector);
        items.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        List<String> names = items.all().stream()
                .map(l -> {
                    String t = l.getAttribute("title");
                    if (t != null && !t.isBlank()) {
                        return decodeBasicEntities(t.trim());
                    }
                    return decodeBasicEntities(l.textContent().trim());
                })
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        System.out.println("283: "+names); // THIS LINE NOT TO BE REMOVED
        return names;
    }

    /** Normalise {@code &amp;} etc. from {@code title} so widget labels compare to filter option strings. */
    private static String decodeBasicEntities(String s) {
        return s.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">");
    }

    /**
     * XPath -> CSS combo to scope inside a specific section of the More Filters modal,
     * keyed by its {@code h2} heading. Returns an XPath string consumed by Playwright.
     */
    private String modalSectionUlCss(String sectionH2Text) {
        return "xpath=//div[contains(@class,'filter-modal')]//div[contains(@class,'multi-sel-panel') "
                + "and contains(@class,'filter-xl')][.//h2[normalize-space()='" + sectionH2Text + "']]"
                + "//ul[contains(@class,'rec-list')]";
    }

    private String modalSectionOptionsCss(String sectionH2Text) {
        return modalSectionUlCss(sectionH2Text) + "//li[contains(@class,'option')]";
    }

    /** Convenience set-builder for assertions. */
    @SafeVarargs
    public static Set<String> asSet(List<String>... lists) {
        Set<String> out = new LinkedHashSet<>();
        for (List<String> l : lists) out.addAll(l);
        return out;
    }
}
