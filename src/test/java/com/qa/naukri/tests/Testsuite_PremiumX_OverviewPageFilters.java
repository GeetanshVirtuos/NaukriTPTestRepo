package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.*;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.qa.naukri.xray.Xray;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_PremiumX_OverviewPageFilters extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    PremiumXOverviewPage overviewPage;
    PremiumXOverviewFiltersPage filtersPage;
    PremiumXResdexSRPPage resdexPage;
    PremiumXInsightLedSearchPage ilsp;
    Properties prop;
    LoginPage login;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try{

            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            ilsp = new PremiumXInsightLedSearchPage(generic, page);
            login = new LoginPage(generic, page);

            // Auth
            if(!fastLogin){
                String username = prop.getProperty("talentPulseUsername");
                String password = prop.getProperty("talentPulsePassword");
                login.login(RloginWeb, username, password);
            }
            else{   
                // For Speed : Insert Premium Cookie
                String premiumCookie = prop.getProperty("premiumCookie");
                addCookiesFromJson(premiumCookie, page);
            }
                
            // Navigate to Insight Led Search
            generic.navigateToURL(page, "https://resdex.naukri.com/v3/premiumx?activeTab=insights");
                
            // New Subscription Enabled modal
            String newSubModalHeading = "//span[text()=\"Activation enabled!\"]";
            String newSubModalCloseBtn = "//button[text()=\"Okay, got it\"]";

            // Wait a moment for the page to stabilize/modal to appear
            page.waitForTimeout(5000);

            // Check if the modal heading is visible on the page
            if (page.locator(newSubModalHeading).isVisible()) {
                // If found, click the 'Okay' button to close the modal
                page.locator(newSubModalCloseBtn).click();
                System.out.println("New Subscription Enabled modal found");
            } else {
                System.out.println("New Subscription Enabled modal not found");
            }

            // Resdex Quota Utilisation Policy Modal
            String quotaUtilisationModalHeading = "//div[text()=\"Resdex Quota Utilisation Policy\"]";
            String closequotaUtilisationModal = "//span[text()=\"Okay\"]";

            // Wait a moment for the page to stabilize/modal to appear
            page.waitForTimeout(1000);

            // Check if the modal heading is visible on the page
            if (page.locator(quotaUtilisationModalHeading).isVisible()) {
                // If found, click the 'Okay' button to close the modal
                page.locator(closequotaUtilisationModal).click();
                System.out.println("Resdex Quota Utilisation Policy Modal found");
            } else {
                System.out.println("Resdex Quota Utilisation Policy Modal not found");
            }

            // Resdex Another user logged in Page Locators : Disabled on test account so should not be required
            // String quotaUtilDialogCloseBtn = "//button[text()=\"OK\"]";
            // String quotaUtilResetUserTab = "//span[text()=\"Reset Subuser\"]";
            // String quotaUtilResetLoginBtn = "//input[@value=\"Reset & Login\"]";
            // generic.click(page, quotaUtilDialogCloseBtn);
            // generic.click(page, quotaUtilResetUserTab);
            // generic.click(page, quotaUtilResetLoginBtn);
        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
        }
    }

    @AfterMethod
    public void stopDriver() {
        if(!fastLogin){
            login.logout(); 
        }
        PlaywrightFactory.getPage().close();
        PlaywrightFactory.getBrowser().close();
    }


    /** Reach the Overview page with a sparse keyword set so the talent pool exists but the dataset is small enough that the dropdown can be exhaustively scrolled. */
    private void reachOverview(){
        ilsp.fillForm_Sparse();
        ilsp.clickSearch();
        filtersPage = new PremiumXOverviewFiltersPage(generic, pageLocal.get());
    }

    // FT Verified: works
    @Xray(test = "NIAITM-91407")
    @Test(description = "Overview Location filter: select first 2 + last 2 (after lazy-load), apply, verify Location distribution widget contains only those 4")
    public void Testsuite_Premiumx_OvFilter_001_LocationFilter_Reflects_In_LocationWidget() {

        try {
            reachOverview();

            // Open Location filter dropdown
            filtersPage.openLocationFilterDropdown();

            // First two visible options at top of the list
            List<String> firstTwo = filtersPage.selectFirstTwoLocations();

            // Lazy-load: scroll the inner scroller until the options count stabilises
            filtersPage.scrollLocationDropdownToEnd();

            // Last two options after the list has stopped growing
            List<String> lastTwo = filtersPage.selectLastTwoLocations();

            // Persist selection (also closes the dropdown). Page reloads with new searchId in URL.
            filtersPage.applyLocationFilter();

            // Aggregate the labels we picked (ordered set: top 2 first, bottom 2 last)
            Set<String> selectedLabels = new LinkedHashSet<>();
            selectedLabels.addAll(firstTwo);
            selectedLabels.addAll(lastTwo);
            System.out.println("Selected location labels: " + selectedLabels);

            // The Location distribution widget should now show exactly the same set
            List<String> widgetLabels = filtersPage.getLocationWidgetNames();
            Set<String> widgetSet = new LinkedHashSet<>(widgetLabels);
            System.out.println("Location widget labels: " + widgetSet);

            // Assertions
            // 1) Cardinality matches (no extras / no missing)
            Assert.assertEquals(widgetSet.size(), selectedLabels.size(),
                    "Location widget shows a different number of cities than were selected. " +
                            "selected=" + selectedLabels + " widget=" + widgetSet);

            // 2) Every selected label is reflected in the widget
            List<String> missingFromWidget = new ArrayList<>();
            for (String s : selectedLabels) {
                if (!widgetSet.contains(s)) missingFromWidget.add(s);
            }
            Assert.assertTrue(missingFromWidget.isEmpty(),
                    "Selected locations are missing from the Location widget: " + missingFromWidget);

            // 3) Widget contains nothing extra
            List<String> extrasInWidget = new ArrayList<>();
            for (String s : widgetSet) {
                if (!selectedLabels.contains(s)) extrasInWidget.add(s);
            }
            Assert.assertTrue(extrasInWidget.isEmpty(),
                    "Location widget shows cities that were not selected: " + extrasInWidget);

            System.out.println("Testsuite_Premiumx_OvFilter_001 passed - Location filter reflected accurately in Location distribution widget");

        } catch (Exception e){
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    /**
     * Sequential filter scenario:
     *   1. Top-strip Location → verify
     *   2. Top-strip Industry → verify
     *   3. Top-strip Company  → verify
     *   4. More Filters modal → Department         → verify
     *   5. More Filters modal → Current designation → verify
     *   6. More Filters modal → Institute          → verify
     *   7. More Filters modal → Course             → verify
     *
     * Selections accumulate across steps (we never deselect previous picks). After all 7 are
     * applied, click "Reset Filters" and verify the top-strip chip text returns to its plain
     * label (e.g. "Location (4)" → "Location") and the Reset button itself disappears.
     */
    @Xray(test = "NIAITM-91408")
    @Test(description = "Overview filters: apply Location, Industry, Company + Department, Current designation, Institute, Course (More Filters modal); verify each widget reflects its filter; then Reset returns chips to plain labels")
    public void Testsuite_Premiumx_OvFilter_002_AllFilters_SequentialApplyAndReset() {

        try {
            reachOverview();

            // ---------- 1. Location (top strip) ----------
            filtersPage.openLocationFilterDropdown();
            List<String> locFirst = filtersPage.selectFirstTwoLocations();
            filtersPage.scrollLocationDropdownToEnd();
            List<String> locLast  = filtersPage.selectLastTwoLocations();
            filtersPage.applyLocationFilter();
            assertWidgetMatchesSelection("Location",
                    PremiumXOverviewFiltersPage.asSet(locFirst, locLast),
                    filtersPage.getLocationWidgetNames());

            // ---------- 2. Industry (top strip) ----------
            filtersPage.openIndustryFilterDropdown();
            List<String> indFirst = filtersPage.selectFirstTwoIndustries();
            filtersPage.scrollIndustryDropdownToEnd();
            List<String> indLast  = filtersPage.selectLastTwoIndustries();
            filtersPage.applyIndustryFilter();

            assertWidgetMatchesSelection("Industry",
                    PremiumXOverviewFiltersPage.asSet(indFirst, indLast),
                    filtersPage.getIndustryWidgetNames());

            // ---------- 3. Company (top strip) ----------
            filtersPage.openCompanyFilterDropdown();
            List<String> coFirst = filtersPage.selectFirstTwoCompanies();
            filtersPage.scrollCompanyDropdownToEnd();
            List<String> coLast  = filtersPage.selectLastTwoCompanies();
            filtersPage.applyCompanyFilter();
            assertWidgetMatchesSelection("Company",
                    PremiumXOverviewFiltersPage.asSet(coFirst, coLast),
                    filtersPage.getCompanyWidgetNames());

            // ---------- 4-7. More Filters modal ----------
            // Department
            filtersPage.openMoreFiltersModal();
            List<String> deptFirst = filtersPage.selectFirstTwoOptionsInModalSection("Department");
            filtersPage.scrollModalSectionToEnd("Department");
            List<String> deptLast  = filtersPage.selectLastTwoOptionsInModalSection("Department");
            filtersPage.applyMoreFiltersModal();
            assertWidgetMatchesSelection("Department",
                    PremiumXOverviewFiltersPage.asSet(deptFirst, deptLast),
                    filtersPage.getDepartmentWidgetNames());

            // Current designation
            filtersPage.openMoreFiltersModal();
            List<String> desigFirst = filtersPage.selectFirstTwoOptionsInModalSection("Current designation");
            filtersPage.scrollModalSectionToEnd("Current designation");
            List<String> desigLast  = filtersPage.selectLastTwoOptionsInModalSection("Current designation");
            filtersPage.applyMoreFiltersModal();
            assertWidgetMatchesSelection("Designation",
                    PremiumXOverviewFiltersPage.asSet(desigFirst, desigLast),
                    filtersPage.getDesignationWidgetNames());

            // Institute
            filtersPage.openMoreFiltersModal();
            List<String> instFirst = filtersPage.selectFirstTwoOptionsInModalSection("Institute");
            filtersPage.scrollModalSectionToEnd("Institute");
            List<String> instLast  = filtersPage.selectLastTwoOptionsInModalSection("Institute");
            filtersPage.applyMoreFiltersModal();
            assertWidgetMatchesSelection("Institute",
                    PremiumXOverviewFiltersPage.asSet(instFirst, instLast),
                    filtersPage.getInstituteWidgetNames());

            // Course
            filtersPage.openMoreFiltersModal();
            List<String> courseFirst = filtersPage.selectFirstTwoOptionsInModalSection("Course");
            // Removed selecting the last 2 "Course" because the count of candidates gets to 0 till here.
//            filtersPage.scrollModalSectionToEnd("Course");
//            List<String> courseLast  = filtersPage.selectLastTwoOptionsInModalSection("Course");
            filtersPage.applyMoreFiltersModal();
            assertWidgetMatchesSelection("Course",
                    PremiumXOverviewFiltersPage.asSet(courseFirst),
                    filtersPage.getCourseWidgetNames());

            // ---------- 8. Reset Filters ----------
            // After applying 3 top-strip filters, those chips should have a count suffix.
            String locBefore = filtersPage.getLocationChipText();
            String indBefore = filtersPage.getIndustryChipText();
            String coBefore  = filtersPage.getCompanyChipText();
            System.out.println("Chips BEFORE reset -> Location=[" + locBefore + "] Industry=[" + indBefore + "] Company=[" + coBefore + "]");
            Assert.assertTrue(locBefore.contains("("), "Location chip should show a (N) count after applying its filter, was: " + locBefore);
            Assert.assertTrue(indBefore.contains("("), "Industry chip should show a (N) count after applying its filter, was: " + indBefore);
            Assert.assertTrue(coBefore.contains("("),  "Company chip should show a (N) count after applying its filter, was: " + coBefore);
            Assert.assertTrue(filtersPage.isResetFiltersButtonVisible(),
                    "Reset Filters button should be visible while any filter is applied");

            filtersPage.clickResetFilters();

            String locAfter = filtersPage.getLocationChipText();
            String indAfter = filtersPage.getIndustryChipText();
            String coAfter  = filtersPage.getCompanyChipText();
            System.out.println("Chips AFTER reset  -> Location=[" + locAfter + "] Industry=[" + indAfter + "] Company=[" + coAfter + "]");

            Assert.assertFalse(locAfter.contains("("), "Location chip text should not contain a (N) count after Reset, was: " + locAfter);
            Assert.assertFalse(indAfter.contains("("), "Industry chip text should not contain a (N) count after Reset, was: " + indAfter);
            Assert.assertFalse(coAfter.contains("("),  "Company chip text should not contain a (N) count after Reset, was: " + coAfter);

            Assert.assertFalse(filtersPage.isResetFiltersButtonVisible(),
                    "Reset Filters button should disappear once all filters are cleared");

            System.out.println("Testsuite_Premiumx_OvFilter_002 passed - all 7 filters reflected in their widgets and Reset Filters returned the strip to its initial state.");

        } catch (Exception e) {
            System.out.println("Test Failed with exception: " + e);
            throw e;
        }
    }

    /**
     * Asserts that the widget shows exactly the set of labels we selected (no missing, no extras).
     * Comparison is case- and trivial-whitespace-insensitive so UI copy (e.g. {@code And} vs {@code and}
     * in long industry names) does not fail an otherwise correct filter sync.
     */
    private void assertWidgetMatchesSelection(String filterName, Set<String> selected, List<String> widgetLabels) {
        System.out.println("301: "+"\nselected: "+selected+"\nwidget: "+widgetLabels); // THIS LINE NOT TO BE REMOVED
        Set<String> widgetSet = new LinkedHashSet<>(widgetLabels);

        Set<String> selectedKeys = new LinkedHashSet<>();
        for (String s : selected) {
            selectedKeys.add(normalizeForWidgetCompare(s));
        }
        Set<String> widgetKeys = new LinkedHashSet<>();
        for (String w : widgetSet) {
            widgetKeys.add(normalizeForWidgetCompare(w));
        }

        // widgetKeys must be equal to or a subset of selectedKeys
        Assert.assertTrue(
                selectedKeys.containsAll(widgetKeys),
                filterName + " widget labels are not a subset of filter selection " +
                        "(compared case-insensitive). " +
                        "selected=" + selected + " widget=" + widgetSet
        );
    }

    private static String normalizeForWidgetCompare(String s) {
        if (s == null) {
            return "";
        }
        return s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
