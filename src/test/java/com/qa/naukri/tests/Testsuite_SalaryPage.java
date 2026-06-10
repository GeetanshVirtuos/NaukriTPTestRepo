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
        if(!fastLogin){
            login.logout(); 
        }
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
            sp.clickOnAddDimension();
            page.waitForTimeout(5000);
            sp.clickOnCompanyOption();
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
}

