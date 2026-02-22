package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class CompetitorView {
    GenericFunctionsLibrary generic;
    Page page;


    public CompetitorView(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    private final String competitorInsightsHeading = "//button[contains(@data-testid,'tab-1')][contains(.,'Competitor insights')]";
    private final String addCompetitorsLabel = "//div[contains(@class,'competitor-view-container')]//span[@class='label' and normalize-space(text())='Add competitors']";
    private final String competitorsInput = "//div[@data-testid='select-competitor']//input[contains(@class,'competitors-select')]";
    private final String competitorChipRemove = "//div[@data-testid='select-competitor']//button[contains(@aria-label,'Remove') or contains(@aria-label,'remove') or contains(@aria-label,'Delete')]";
    private final String competitorChipDeleteIcon = "//div[@data-testid='select-competitor']//*[contains(@class,'deleteIcon') or contains(@class,'clearIcon') or contains(@class,'MuiChip-deleteIcon')]";
    private final String selectCompetitorFromDropDown = "//ul//div[@title='%s']";
    private final String clickOnSelectIndustry = "//input[@placeholder = 'Select department']";
    private final String selectDepartmentFromList = "//div[@class='col2']//span[text()='%s']";
    private final String CVTitleCheck = "//div//h1[text()='Know your competitors']";
    private final String clickOnSubmitButtonPopUp = "//button[@data-testid='submit-competitor-query']";
    private final String tfTitle = "//div[@id='sankeyCI-widget']//h2[text()='Talent Flow']";
    private final String talentFlowSelectedCompaniesText = "//*[@data-testid='company-selected-text']";
    private final String departmentDropdown = "//*[@data-testid='departments-dropdown']";
    private final String departmentDropdownOptions = "//*[@role='listbox']//*[@role='option']";
    private final String competitorAverageDropdown = "//*[@data-testid='dropdown_view-dropdown']";
    private final String competitorAverageTooltip = "//*[@role='tooltip' and contains(.,'Feature coming soon')]";
    private final String competitorAverageTooltipByText = "//*[contains(text(),'Feature coming soon')]";
    private final String talentFlowSankeyGraph = "//*[@data-testid='talent-flow-sankey']";
    private final String talentFlowSankeyCompetitorsTab = "(//button[@data-testid='talent-flow-sankey-tab-competitors'])[1]";
    private final String talentFlowSankeyMyCompanyTab = "(//button[@data-testid='talent-flow-sankey-tab-my-company'])[1]";
    private final String clickOnTalentFlow = "//span[text()='Talent Flow']";
    private final String modifyButton = "//a[@data-testid='modify-companies-link']";

    // === Download report flow ===
    private final String downloadReport = "//span[text()='Download report']";
    private final String downloadNowButton = "//button[normalize-space(text())='Download report']";
    private final String preparingToDownloadText = "//*[contains(text(),'Preparing to download')]";
    private final String reportDownloadedText = "//*[contains(text(),'Report downloaded')]";

    private final String continueButton = "//button[@data-testid='submit-competitor-query']";

    public boolean isContinueButtonEnabled() {
        return page.locator(continueButton).isEnabled();
    }



    public void clickOnCompetitorViewButton() {
        generic.waitForSelector(page, competitorInsightsHeading);
        generic.click(page, competitorInsightsHeading);
    }

    public void clickTalentFlowCompetitorsTab() {
        generic.waitForSelector(page, talentFlowSankeyCompetitorsTab);
        generic.click(page, talentFlowSankeyCompetitorsTab);
    }

    public void clickTalentFlowMyCompanyTab() {
        generic.waitForSelector(page, talentFlowSankeyMyCompanyTab);
        generic.click(page, talentFlowSankeyMyCompanyTab);
    }

    /** Selected tab has text-blue-500 (or similar) in class; unselected has neutral/gray. */
    private boolean isTabSelectedByClass(Locator tab) {
        if (tab.count() == 0) return false;
        String ariaSelected = tab.getAttribute("aria-selected");
        if (ariaSelected != null) return "true".equalsIgnoreCase(ariaSelected.trim());
        String cls = tab.getAttribute("class");
        if (cls == null) return false;
        return cls.contains("text-blue-500") || cls.contains("text-blue-") || cls.contains("active") || cls.contains("selected") || cls.contains("is-selected");
    }

    public boolean isTalentFlowMyCompanyTabSelected() {
        return isTabSelectedByClass(page.locator(talentFlowSankeyMyCompanyTab).first());
    }

    public boolean isTalentFlowCompetitorsTabSelected() {
        return isTabSelectedByClass(page.locator(talentFlowSankeyCompetitorsTab).first());
    }

    /** Returns a stable snapshot string for the Sankey graph, used to verify it updates when switching tabs. */
    public String getTalentFlowSankeySnapshot() {
        generic.waitForSelector(page, talentFlowSankeyGraph);
        Locator sankey = page.locator(talentFlowSankeyGraph).first();
        if (sankey.count() == 0) return "";
        try {
            return sankey.innerText();
        } catch (Exception ignored) {
            try {
                return sankey.innerHTML();
            } catch (Exception ignored2) {
                return "";
            }
        }
    }

    private static boolean isSankeyResponse(Response r) {
        return r.url().contains("competition/v2/sankey") && r.status() == 200;
    }

    /** Wait for the sankey API response triggered by the given action and return its body. */
    public String waitForSankeyApiResponseBodyAfterAction(Runnable action) {
        Response response = page.waitForResponse(CompetitorView::isSankeyResponse, action);
        if (response == null) return "";
        try {
            return response.text();
        } catch (Exception ignored) {
            return "";
        }
    }

    /**
     * Sum of link "value" in inData.links (→ Hired talent %) and outData.links (→ Lost talent %).
     * My company tab: read ONLY primaryData.inData.links and primaryData.outData.links.
     * Competitors tab: read ONLY competitorData.inData.links and competitorData.outData.links.
     * Uses exact keys: primaryData / competitorData, then inData / outData, then links[].value.
     */
    public static double[] getSankeyInDataOutDataSums(String sankeyApiJson, boolean useCompetitorData) {
        double[] out = new double[]{0, 0};
        if (sankeyApiJson == null || sankeyApiJson.isEmpty()) return out;
        try {
            JSONObject root = new JSONObject(sankeyApiJson.trim());
            JSONObject payload = root.has("data") ? root.getJSONObject("data") : root;
            String sectionKey = useCompetitorData ? "competitorData" : "primaryData";
            if (!payload.has(sectionKey)) {
                if (payload.has("inData") && payload.has("outData")) {
                    out[0] = sumLinkValues(payload.getJSONObject("inData"));
                    out[1] = sumLinkValues(payload.getJSONObject("outData"));
                }
                return out;
            }
            JSONObject section = payload.getJSONObject(sectionKey);
            JSONObject inData = section.has("inData") ? section.getJSONObject("inData") : null;
            JSONObject outData = section.has("outData") ? section.getJSONObject("outData") : null;
            out[0] = sumLinkValues(inData);
            out[1] = sumLinkValues(outData);
        } catch (Exception ignored) { }
        return out;
    }

    private static double sumLinkValues(JSONObject inOrOutData) {
        if (inOrOutData == null || !inOrOutData.has("links")) return 0;
        JSONArray links = inOrOutData.getJSONArray("links");
        double sum = 0;
        for (int i = 0; i < links.length(); i++) {
            JSONObject link = links.getJSONObject(i);
            if (!link.has("value")) continue;
            Object v = link.get("value");
            if (v == null) continue;
            try {
                sum += Double.parseDouble(String.valueOf(v).trim());
            } catch (NumberFormatException ignored) { }
        }
        return sum;
    }

    /** Extract first number that is followed by % in the given text (e.g. "4.3%" or "8%"). */
    private static double parsePercentFromText(String text) {
        if (text == null || text.isEmpty()) return -1;
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("([0-9]+(?:\\.[0-9]+)?)\\s*%");
        java.util.regex.Matcher m = p.matcher(text);
        return m.find() ? Double.parseDouble(m.group(1)) : -1;
    }

    /**
     * Get "Hired talent" % and "Lost talent" % from UI.
     * UI: each [data-testid='sankey-target-node'] has label (Hired/Lost talent) and a &lt;p&gt; with the % (e.g. "4.3%").
     * We wait for the Sankey area, then read the &lt;p&gt; that contains "%" inside each node.
     * @return [hiredPct, lostPct] in that order; -1 if not found
     */
    public double[] getTalentFlowSankeyHiredAndLostPercentages() {
        double hired = -1;
        double lost = -1;
        try {
            generic.waitForSelector(page, talentFlowSankeyGraph);
            generic.waitForTimeout(page, 1500);
            Locator nodes = page.locator("[data-testid='talent-flow-sankey'] [data-testid='sankey-target-node']");
            if (nodes.count() == 0) nodes = page.locator("[data-testid='sankey-target-node']");
            if (nodes.count() > 0) nodes.first().waitFor(new Locator.WaitForOptions().setTimeout(10000));
            int count = nodes.count();
            for (int i = 0; i < count; i++) {
                Locator node = nodes.nth(i);
                String fullText = node.innerText();
                boolean isHired = fullText.toUpperCase().contains("HIRED TALENT");
                boolean isLost = fullText.toUpperCase().contains("LOST TALENT");
                Locator pElements = node.locator("p");
                for (int j = 0; j < pElements.count(); j++) {
                    String pText = pElements.nth(j).innerText().trim();
                    if (pText.contains("%")) {
                        double val = parsePercentFromText(pText);
                        if (val >= 0) {
                            if (isHired) hired = val;
                            else if (isLost) lost = val;
                        }
                        break;
                    }
                }
            }
        } catch (Exception ignored) { }
        return new double[]{hired, lost};
    }

    /** Compare API sums vs UI percentages with tolerance. */
    public static boolean sankeyPercentagesMatch(double apiInSum, double apiOutSum, double uiHired, double uiLost, double tolerance) {
        return Math.abs(apiInSum - uiHired) <= tolerance && Math.abs(apiOutSum - uiLost) <= tolerance;
    }

    public void waitForCompetitorInsightsVisible() {
        page.waitForSelector(competitorInsightsHeading);
    }

    /** Open Competitor insights tab (call after remind-me later / landing). */
    public void openCompetitorInsightsTab() {
        waitForCompetitorInsightsVisible();
        generic.waitForSelector(page, competitorInsightsHeading);
        generic.click(page, competitorInsightsHeading);
    }

    public String getCompetitorInsightsHeading() {
        return generic.getText(page, CVTitleCheck);
    }

    public boolean isAddCompetitorsLabelVisible() {
        return generic.isVisible(page, addCompetitorsLabel);
    }

    public boolean isCompetitorsInputVisible() {
        return generic.isVisible(page, competitorsInput);
    }

    public String getCompetitorsInputPlaceholder() {
        return page.locator(competitorsInput).first().getAttribute("placeholder");
    }

    public boolean isContinueButtonVisible() {
        return generic.isVisible(page, clickOnSubmitButtonPopUp);
    }

    public String getContinueButtonText() {
        return generic.getText(page, clickOnSubmitButtonPopUp);
    }

    public void selectIndustryInPopUp(String industry) {
        generic.click(page, clickOnSelectIndustry);
        generic.fill(page, clickOnSelectIndustry, industry);
        generic.click(page, String.format(selectDepartmentFromList, industry));
    }

    /** Remove anything in the field: chips first (click remove or Backspace), then clear the input. */
    public void clearCompetitorsInput() {
        generic.waitForSelector(page, competitorsInput);
        generic.waitForTimeout(page, 500);
        page.locator(competitorsInput).first().click();
        // Remove chips: click remove/delete icon on each until none left
        for (int i = 0; i < 20; i++) {
            if (generic.isVisible(page, competitorChipRemove)) {
                generic.click(page, competitorChipRemove);
                generic.waitForTimeout(page, 300);
            } else if (generic.isVisible(page, competitorChipDeleteIcon)) {
                generic.click(page, competitorChipDeleteIcon);
                generic.waitForTimeout(page, 300);
            } else {
                break;
            }
        }
        // Fallback: Backspace to remove chips (works in many multi-select UIs)
        for (int i = 0; i < 10; i++) {
            page.keyboard().press("Backspace");
            generic.waitForTimeout(page, 100);
        }
        generic.clear(page, competitorsInput);
    }

    /** Enter companies one by one (comma-separated list from config). Select from dropdown if shown. */
    public void enterCompanies(String list) {
        String[] arr = list.split(",");
        generic.waitForSelector(page, competitorsInput);
        for (String company : arr) {
            String name = company.trim();
            if (name.isEmpty()) continue;
            generic.fill(page, competitorsInput, name);
            generic.waitForTimeout(page, 500);
            if (generic.isVisible(page, String.format(selectCompetitorFromDropDown, name))) {
                generic.click(page, String.format(selectCompetitorFromDropDown, name));
            }
            generic.waitForTimeout(page, 300);
        }
    }

    /** Clear input and enter companies. Used by other tests (e.g. API automation). */
    public void addCompetitorsInTheList(String list) {
        clearCompetitorsInput();
        enterCompanies(list);
    }

    /** Enter company name, wait for dropdown, and select the first matching option (adds it as chip). */
    public void enterCompanyAndSelectFirst(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) return;
        generic.waitForSelector(page, competitorsInput);
        generic.fill(page, competitorsInput, companyName.trim());
        generic.waitForTimeout(page, 600);
        if (generic.isVisible(page, String.format(selectCompetitorFromDropDown, companyName.trim()))) {
            generic.click(page, String.format(selectCompetitorFromDropDown, companyName.trim()));
        }
        generic.waitForTimeout(page, 300);
    }

    /** Open competitor dropdown by focusing input and typing company name (to show duplicate option). */
    public void openCompetitorDropdownWithSearch(String companyName) {
        generic.waitForSelector(page, competitorsInput);
        page.locator(competitorsInput).first().click();
        generic.waitForTimeout(page, 200);
        generic.fill(page, competitorsInput, companyName != null ? companyName.trim() : "");
        generic.waitForTimeout(page, 600);
    }

    /**
     * Verify that the duplicate (already selected) company option in dropdown is disabled.
     * Expects dropdown to be open (e.g. after openCompetitorDropdownWithSearch(companyName)).
     * The disabled option has class "opt inactive-opt".
     */
    public boolean isCompanyOptionDisabled(String companyName) {
        String name = companyName != null ? companyName.trim() : "";
        if (name.isEmpty()) return false;
        String inactiveOptionWithCompany = "//div[contains(@class,'inactive-opt') and contains(.,'" + name + "')]";
        Locator inactiveOpt = page.locator(inactiveOptionWithCompany).first();
        if (inactiveOpt.count() == 0) return false;
        if (!inactiveOpt.isVisible()) return false;
        String cls = inactiveOpt.getAttribute("class");
        return cls != null && cls.contains("inactive-opt");
    }

    public void clickOnSubmitButtonPopUp() {
        generic.click(page, clickOnSubmitButtonPopUp);
    }

    public void clickOnModifyButton(){
        generic.click(page,modifyButton);
    }

    /** Clear input, enter companies, submit, and wait for "Comparing with" to be visible. */
    public void submitCompaniesAndWaitForComparingWith(String companies) {
        clearCompetitorsInput();
        enterCompanies(companies);
        clickOnSubmitButtonPopUp();
        waitForComparingWithCompaniesVisible();
    }

    public boolean talentFlowTitle() {
        generic.waitForSelector(page, tfTitle);
        return generic.isVisible(page, tfTitle);
    }

    public void waitForComparingWithCompaniesVisible() {
        generic.waitForSelector(page, talentFlowSelectedCompaniesText);
    }

    /** Verify department heading is visible in header. */
    public boolean isDepartmentHeadingVisible() {
        page.waitForTimeout(6000);
        generic.waitForSelector(page,departmentDropdown);
        return generic.isVisible(page, departmentDropdown);
    }

    /** Get department heading text (e.g. "Department"). */
    public String getDepartmentHeadingText() {
        return generic.getText(page, departmentDropdown);
    }

    /** Click department dropdown to open and show options. */
    public void clickDepartmentDropdown() {
        generic.waitForSelector(page, departmentDropdown);
        generic.click(page, departmentDropdown);
        generic.waitForTimeout(page, 500);
    }

    /** Get all department option texts from the open dropdown. Call after clickDepartmentDropdown(). */
    public List<String> getDepartmentDropdownOptionTexts() {
        generic.waitForSelector(page, departmentDropdownOptions);
        List<String> options = page.locator(departmentDropdownOptions).all().stream()
                .map(Locator::innerText)
                .map(String::trim)
                .collect(Collectors.toList());
        return options;
    }

    /** Verify competitor average dropdown is disabled. */
    public boolean isCompetitorAverageDropdownDisabled() {
        generic.waitForSelector(page, competitorAverageDropdown);
        return page.locator(competitorAverageDropdown).first().isDisabled();
    }

    /** Hover over competitor average dropdown to show tooltip. */
    public void hoverCompetitorAverageDropdown() {
        generic.waitForSelector(page, competitorAverageDropdown);
        generic.hover(page, competitorAverageDropdown);
        generic.waitForTimeout(page, 500);
    }

    /** Verify tooltip is visible with text like "Feature coming soon" after hover. */
    public boolean isCompetitorAverageTooltipVisibleWithText(String expectedText) {
        if (generic.isVisible(page, competitorAverageTooltip)) return true;
        if (generic.isVisible(page, competitorAverageTooltipByText)) return true;
        Locator tooltip = page.locator("//*[@role='tooltip']");
        if (tooltip.count() > 0 && tooltip.first().isVisible()) {
            String text = tooltip.first().innerText();
            return text != null && text.contains(expectedText);
        }
        Locator byText = page.locator("//*[contains(.,'" + expectedText + "')]");
        return byText.count() > 0 && byText.first().isVisible();
    }

    public static List<String> parseCompaniesListToSorted(String commaSeparated) {
        if (commaSeparated == null || commaSeparated.isEmpty()) return Collections.emptyList();
        List<String> list = Arrays.stream(commaSeparated.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        Collections.sort(list);
        return list;
    }

    /** Get "Comparing with" companies list sorted. */
    public List<String> getComparingWithCompaniesListSorted() {
        List<String> list = new ArrayList<>(getComparingWithCompaniesList());
        Collections.sort(list);
        return list;
    }

    /** Register a response listener that captures department labels from competitorview/farea (or farea) API. */
    public void registerFareaLabelsCollector(AtomicReference<List<String>> apiLabelsRef) {
        if (apiLabelsRef == null) return;
        page.onResponse(response -> {
            String url = response.url();
            if ((url.contains("competitorview/farea") || url.contains("farea")) && response.status() == 200) {
                try {
                    String body = response.text();
                    JSONObject json = new JSONObject(body);
                    JSONArray arr = json.optJSONArray("data");
                    if (arr == null) arr = json.optJSONArray("farea");
                    if (arr == null) arr = json.optJSONArray("list");
                    if (arr == null && json.has("label")) arr = new JSONArray().put(json);
                    List<String> labels = new ArrayList<>();
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject ob = arr.optJSONObject(i);
                            if (ob != null) {
                                String label = ob.optString("label", ob.optString("name", ""));
                                if (!label.isEmpty()) labels.add(label.trim());
                            }
                        }
                    }
                    if (!labels.isEmpty()) apiLabelsRef.set(labels);
                } catch (Exception ignored) { }
            }
        });
    }

    /** Click Talent Flow, open department dropdown, wait for options, return option texts. */
    public List<String> openTalentFlowAndDepartmentDropdownAndGetOptions() {
        clickOnTalentFlow();
        clickDepartmentDropdown();
        generic.waitForTimeout(page, 2000);
        return getDepartmentDropdownOptionTexts();
    }

    public String getComparingWithCompaniesText() {
        return generic.getText(page, talentFlowSelectedCompaniesText);
    }

    public List<String> getComparingWithCompaniesList() {
        String txt = getComparingWithCompaniesText();
        if (txt == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(txt.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }


    public void clickOnTalentFlow() {
        generic.click(page, clickOnTalentFlow);
    }

    // === Download report flow (click Download report → Preparing to download → Report downloaded) ===

    public boolean isDownloadReportVisible() {
        return page.locator(downloadReport).isVisible();
    }

    public boolean isDownloadReportEnabled() {
        page.waitForTimeout(5000);
        if (!page.locator(downloadReport).isVisible()) return false;
        Locator button = page.locator("//button[.//span[text()='Download report']]").first();
        if (button.count() > 0) return !button.isDisabled();
        Locator link = page.locator("//a[.//span[text()='Download report']]").first();
        return link.count() > 0;
    }

    public void clickOnDownloadReport() {
        page.waitForTimeout(5000);
        generic.waitForSelector(page, downloadReport);
        generic.click(page, downloadReport);
    }

    /** Wait for "Download now" button (modal) and click it if present. */
    public void waitForDownloadNowAndClickIfPresent() {
        try {
            page.locator(downloadNowButton).waitFor(new Locator.WaitForOptions().setTimeout(10000));
            if (page.locator(downloadNowButton).isVisible()) {
                generic.click(page, downloadNowButton);
            }
        } catch (Exception ignored) { /* modal may not appear */ }
    }

    public void waitForPreparingToDownloadMessage() {
        page.locator(preparingToDownloadText).waitFor(new Locator.WaitForOptions().setTimeout(15000));
    }

    public boolean isPreparingToDownloadVisible() {
        return page.locator(preparingToDownloadText).isVisible();
    }

    public void waitForReportDownloadedMessage() {
        page.locator(reportDownloadedText).waitFor(new Locator.WaitForOptions().setTimeout(60000));
    }

    public boolean isReportDownloadedVisible() {
        return page.locator(reportDownloadedText).isVisible();
    }
}
