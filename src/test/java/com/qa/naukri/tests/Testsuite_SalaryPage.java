package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.SalaryPage;
import com.qa.naukri.pages.UrlProviderPage;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.*;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_SalaryPage extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();
    SalaryPage sp;
    Properties prop;
    LoginPage login;
    String talentViewTabTitle, talentPulseText, talentViewText, competitorViewText;
    String tpSkill1, tpSkill2, tpSkill3, tpSkill4;
    String tpLocation1, tpLocation2, tpLocation3, tpLocation4, tpLocation5, location;
    String minExperience, maxExperience, minFilterExperience, maxFilterExperience, experience;
    String skillsLocationsExperienceList, skillsdesignationLocationsExperienceList;
    String designation,designation2;
    String expectedLocationFilter, expectedExperienceFilter;
    String copiedValue, copiedValue2;
    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            sp = new SalaryPage(generic, page);
            login = new LoginPage(generic, page);

            // Login
            String username = prop.getProperty("talentPulseUsername");
            String password = prop.getProperty("talentPulsePassword");
            login.login(RloginWeb, username, password);

            // Navigate to Pulse
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");

            // Load only the properties used in tests
            talentViewTabTitle = prop.getProperty("talentViewTabTitleText");

            tpSkill1 = prop.getProperty("tpSkill1");
            tpSkill2 = prop.getProperty("tpSkill2");
            tpSkill3 = prop.getProperty("tpSkill3");
            tpSkill4 = prop.getProperty("tpSkill4");

            tpLocation1 = prop.getProperty("tpLocation1");
            tpLocation2 = prop.getProperty("tpLocation2");
            tpLocation3 = prop.getProperty("tpLocation3");
            tpLocation4 = prop.getProperty("tpLocation4");
            tpLocation5 = prop.getProperty("tpLocation5");
            location = prop.getProperty("location");

            minExperience = prop.getProperty("minExperience");
            maxExperience = prop.getProperty("maxExperience");
            minFilterExperience = prop.getProperty("minFilterExperience");
            maxFilterExperience = prop.getProperty("maxFilterExperience");
            experience = prop.getProperty("experience");

            skillsLocationsExperienceList = prop.getProperty("skillsLocationsExperienceList");
            skillsdesignationLocationsExperienceList = prop.getProperty("skillsdesignationLocationsExperienceList");

            designation = prop.getProperty("designation");
            designation2 = prop.getProperty("designation2");

            expectedLocationFilter = prop.getProperty("expectedLocationFilter");
            expectedExperienceFilter = prop.getProperty("expectedExperienceFilter");

            copiedValue = prop.getProperty("copypasteskill1");
            copiedValue2 = prop.getProperty("copypasteskill2");

            talentPulseText = prop.getProperty("talentPulseText");
            talentViewText = prop.getProperty("talentViewText");
            competitorViewText = prop.getProperty("competitorViewText");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopDriver(ITestResult result) throws Exception {
        login.logout();
        playwrightFactory.getPage().close();
        playwrightFactory.getBrowser().close();
    }

    @Test(description = "Salary Page Top Insights")
    public void Testsuite_TalentPulse_001_SalaryPageTopInsights() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);

            Assert.assertTrue(sp.isTotalCandidatesLabelVisible(), "Label 'Total candidates' is not visible");
            Assert.assertTrue(sp.isMedianCTCLabelVisible(), "Label 'Median CTC' is not visible");
            Assert.assertTrue(sp.isExpectedHikeLabelVisible(), "Label 'Expected hike' is not visible");
            Assert.assertTrue(sp.isTopTenPercentSalaryLabelVisible(), "Label 'Top 10% Salary' is not visible");

            Assert.assertFalse(sp.getTotalCandidates().isEmpty(), "Total candidates value is empty");
            Assert.assertFalse(sp.getMedianCTC().isEmpty(), "Median CTC value is empty");
            Assert.assertFalse(sp.getExpectedHike().isEmpty(), "Expected hike value is empty");
            Assert.assertFalse(sp.getTopTenPercentSalary().isEmpty(), "Top 10% Salary value is empty");

        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Trends -> Expected Graph")
    public void Testsuite_TalentPulse_002_TrendsExpectedGraph() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);
            Assert.assertTrue(sp.isTrendsLabelVisible(), "'Trends' label is not visible");
            Assert.assertTrue(sp.isExpectedTabSelectedByDefault(), "'Expected' tab is not selected by default");
            Assert.assertTrue(sp.isDistributionTabVisible(), "'Distribution' tab is not visible");
            Assert.assertTrue(sp.isTrendsGraphPlotted(), "Trends graph is not plotted (no SVG / paths / dots found)");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Trends -> Expected Graph & Salary Curve not plotted if total candidates <20 based on Guardrails")
    public void Testsuite_TalentPulse_003_ExpectedGraphAndSalaryCurveGuardrails() {
        try {
            sp.setUpSalarySearchGuardrails(tpSkill1, designation, location, minExperience, experience);
            int totalCandidates = sp.getTotalCandidatesFromOverview();
            System.out.println("DEBUG: Total candidates in Overview = " + totalCandidates);
            page.waitForTimeout(2000);
            sp.clickSalaryTabLeftPane();
            if (totalCandidates < 20) {
                Assert.assertTrue(sp.isInsufficientInsightsVisible(), "Insufficient Insights UI must be shown when total candidates < 20");
            } else {
                System.out.println("INFO: Total candidates > 20. Guardrail does NOT apply; skipping validation.");
            }
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Trends -> Distribution Graph")
    public void Testsuite_TalentPulse_004_TrendDistributionGraph() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);
            Assert.assertTrue(sp.isTrendsLabelVisible(), "'Trends' label is not visible");
            sp.clickOnDistributionTab();
            Assert.assertTrue(sp.isDistributionTabSelected(), "'Distribution' tab is not selected after click");
            Assert.assertTrue(sp.isExpectedTabVisible(), "'Expected' tab is not visible after switching to Distribution");
            page.waitForTimeout(5000);
            Assert.assertTrue(sp.isDistributionGraphPlotted(), "Distribution graph is not plotted (no bars/median line found)");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Trends -> Distribution Graph not plotted if total candidates < 40 based on Guardrails")
    public void Testsuite_TalentPulse_005_DistributionGraphGuardrails() {
        try {
            sp.setUpSalarySearchGuardrailsDistribution(tpSkill1,designation,tpLocation2);
            int totalCandidates = sp.getTotalCandidatesFromOverview();
            System.out.println("DEBUG: Total candidates in Overview = " + totalCandidates);
            sp.clickSalaryTabLeftPane();
            sp.clickOnDistributionTab();
            Assert.assertTrue(sp.isInsufficientInsightsVisible(), "Insufficient Insights UI must be shown when total candidates < 40");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Salary Curve")
    public void Testsuite_TalentPulse_006_SalaryCurveGraph() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);
            Assert.assertTrue(sp.isSalaryCurveLabelVisible(), "'Salary curve' label is not visible");
            Assert.assertTrue(sp.areSalaryCurvePercentilesVisible(), "One or more Salary curve percentile labels (10th/25th/50th/75th/90th %) are not visible");
            Assert.assertTrue(sp.isSalaryCurveGraphPlotted(), "Salary curve graph is not plotted (no area/curve/dots found)");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Talent Matrix")
    public void Testsuite_TalentPulse_007_TalentMatrix() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);
            Assert.assertTrue(sp.isTalentMatrixVisible(), "Talent matrix is not visible");
            Assert.assertTrue(sp.isLocationSelectedInFirstDropdown(), "Location is not selected by default in the first Talent matrix dropdown");
            Assert.assertTrue(sp.isAddTooltipVisibleOnHover(), "Tooltip 'Add another column to compare the salary' is not visible on hovering Add");
            sp.clickOnAddDimension();
            page.waitForTimeout(5000);
            Assert.assertTrue(sp.isCompanySelectedInSecondDropdown(), "Company is not selected in the second dropdown after clicking Add");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Test(description = "Sorting")
    public void Testsuite_TalentPulse_008_Sorting() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);
            List<Integer> totals = sp.getTopRowCandidateTotals(10);
            System.out.println("Totals (UI order): " + totals);
            List<Integer> sorted = new ArrayList<>(totals);
            sorted.sort(Collections.reverseOrder());
            System.out.println("Totals (sorted desc): " + sorted);
            Assert.assertEquals(totals, sorted, "Talent Matrix rows are not sorted highest to lowest by total candidate count for top 10 rows");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    private Map<String, List<String>> getAllowedDimensionCombinations() {
        Map<String, List<String>> map = new LinkedHashMap<>();

        map.put("Company", Arrays.asList("Location", "Institute", "Course", "Department", "Designation"));

        map.put("Institute", Arrays.asList("Industry", "Department", "Designation", "Location"));

        map.put("Course", Arrays.asList("Location", "Industry", "Department", "Designation"));

        map.put("Location", Arrays.asList("Company", "Industry", "Department", "Designation"));

        map.put("Industry", Arrays.asList("Department", "Designation"));

        map.put("Designation", Collections.emptyList());

        map.put("Department", Arrays.asList("Designation"));

        return map;
    }

    @Test(description = "Dimension combinations")
    public void Testsuite_TalentPulse_009_DimensionCombinations() {
        try {
            sp.setUpSalarySearch(tpSkill1, designation);

            Map<String, List<String>> allowedMap = getAllowedDimensionCombinations();
            //D2 must be Location by default
            String defaultD2 = sp.getPrimaryDimensionLabel();
            Assert.assertEquals(defaultD2, "Location", "On landing, D2 default value must be 'Location'");
            //D2 must contain all 7 dimension options
            List<String> d2Options = sp.getPrimaryDimensionOptions();
            System.out.println("D2 options: " + d2Options);

            Set<String> expectedD2Set = new TreeSet<>(allowedMap.keySet());
            Set<String> actualD2Set = new TreeSet<>(d2Options);
            Assert.assertEquals(actualD2Set, expectedD2Set, "D2 dropdown options do not match expected dimension keys");

            // Add CTA should be visible
            if (!sp.isSecondaryDimensionVisible()) {
                Assert.assertTrue(sp.isAddCTAVisible(), "Add CTA must be visible when only Location is selected in D2");

                sp.clickAddCTA();
                page.waitForTimeout(5000);
            }

            Assert.assertTrue(sp.isSecondaryDimensionVisible(), "D3 dropdown should be visible after clicking Add CTA for Location");

            List<String> expectedForLocation = allowedMap.get("Location");
            Assert.assertNotNull(expectedForLocation, "No map entry found for D2 = Location");

            // Check all D3 options for D2=Location
            List<String> d3OptionsForLocation = sp.getSecondaryDimensionOptions();
            System.out.println("D3 options for Location: " + d3OptionsForLocation);

            Set<String> expectedForLocationSet = new TreeSet<>(expectedForLocation);
            Set<String> actualForLocationSet = new TreeSet<>(d3OptionsForLocation);

            Assert.assertEquals(actualForLocationSet, expectedForLocationSet, "D3 options for D2=Location do not match the map");

            // Iterate every D2 value and validate D3 behaviour
            for (String d2Value : d2Options) {
                System.out.println("\n=== Checking D2 = " + d2Value + " ===");
                sp.selectPrimaryDimension(d2Value);
                page.waitForTimeout(5000);

                Assert.assertEquals(sp.getPrimaryDimensionLabel(), d2Value, "D2 label did not update to " + d2Value);

                List<String> expectedD3List = allowedMap.get(d2Value);
                Assert.assertNotNull(expectedD3List, "No expected combination list found in map for D2 = " + d2Value);

                // CASE: Designation → no D3, no Add CTA
                if (expectedD3List.isEmpty()) {
                    Assert.assertFalse(sp.isAddCTAVisible(), "Add CTA must NOT be visible when D2 = Designation");

                    Assert.assertFalse(sp.isSecondaryDimensionVisible(), "D3 must NOT be visible when D2 = Designation");

                    continue;
                }

                // If Add CTA is visible → click -> D3 must appear
                if (sp.isAddCTAVisible()) {
                    sp.clickAddCTA();
                    page.waitForTimeout(5000);
                    Assert.assertTrue(sp.isSecondaryDimensionVisible(), "D3 should appear after clicking Add CTA for D2 = " + d2Value);
                }
                // If Add CTA not visible → D3 must already be there
                else {
                    Assert.assertTrue(sp.isSecondaryDimensionVisible(), "D3 must be visible when Add CTA is not visible for D2 = " + d2Value);
                }

                // Read all D3 options
                List<String> d3OptionsForCurrent = sp.getSecondaryDimensionOptions();
                System.out.println("D3 options for " + d2Value + " : " + d3OptionsForCurrent);

                Set<String> expectedD3Set = new TreeSet<>(expectedD3List);
                Set<String> actualD3Set = new TreeSet<>(d3OptionsForCurrent);

                Assert.assertEquals(actualD3Set, expectedD3Set, "D3 options for D2 = " + d2Value + " do not match map");

            }
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}

