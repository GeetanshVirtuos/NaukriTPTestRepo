package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentPulseOverview;
import com.qa.naukri.pages.UrlProviderPage;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

/**
 * Talent Pulse overview test suite – extends Base, uses Playwright factory, LoginPage,
 * and {@link TalentPulseOverview} page object.
 */
public class Testsuite_TalentPulseOverview extends Base {

  // ==================== Framework ====================
  private static final String PULSE_URL = "https://recruit.naukri.com/pulse";

  GenericFunctionsLibrary generic = new GenericFunctionsLibrary();
  TalentPulseOverview talentPulseOverviewPage;
  Properties prop;
  Page page;
  LoginPage login;

  String mnrLoginUrl;
  String mnrLogoutUrl;
  String username;
  String password;

  ThreadLocal<Page> pageLocal = new ThreadLocal<>();

  // ==================== Test data from Config.properties ====================
  String talentViewTab;
  String competitorViewTab;
  String landingPageCardText1;
  String landingPageCardText2;
  String landingPageCardText3;

  String talentViewTabTitle;
  String expectedTalentViewTabKeySkills;
  String expectedTalentViewPopUpBooleanOption;
  String expectedTalentViewSearchCheckbox;
  String expectedTalentViewSkillsCheckbox;
  String expectedCandidateLocation;
  String expectedWorkExperience;
  String expectedTalentViewTabSubmitButton;
  String fillManuallyTab;

  String competitorViewTabTitle;
  String expectedDepartmentTile;
  String expectedCompanyTitle;

  String aiSearchAssistTab;
  String aiSearchAssistTitle;
  String aiSearchAssistSubTitle;
  String nlpQuery;

  String tpSkill1;
  String tpSkill2;
  String tpSkill3;
  String tpLocation1;
  String tpLocation2;
  String designation;
  String minExperience;
  String maxExperience;

  @BeforeMethod
  public void startMethod() {
    try {
      prop = UrlProviderPage.loadPropertiesFile();

      pageLocal.set(playwrightFactory.initBrowser(prop, null));
      page = pageLocal.get();
      page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

      talentPulseOverviewPage = new TalentPulseOverview(generic, page);
      login = new LoginPage(generic, page);

      mnrLoginUrl = prop.getProperty("MNRLoginURL");
      mnrLogoutUrl = prop.getProperty("MNRLogoutURL");
      username = prop.getProperty("talentPulseUsername");
      password = prop.getProperty("talentPulsePassword");

      login.login(RloginWeb, username, password);
      generic.navigateToURL(page, PULSE_URL);

      loadTestDataFromProperties();

    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @AfterMethod
  public void stopDriver() {
    try {
      if (login != null) {
        login.logout();
      }
    } catch (Exception ignored) {
      // continue teardown
    }
    PlaywrightFactory.getPage().close();
    PlaywrightFactory.getBrowser().close();
  }

  private void loadTestDataFromProperties() {
    talentViewTab = normalizeTabLabel(prop.getProperty("talentViewTabTitle"));
    competitorViewTab = normalizeTabLabel(prop.getProperty("competitorViewTabTitle"));
    landingPageCardText1 = prop.getProperty("landingPageCardText1");
    landingPageCardText2 = prop.getProperty("landingPageCardText2");
    landingPageCardText3 = prop.getProperty("landingPageCardText3");

    talentViewTabTitle = prop.getProperty("talentViewTabTitleText");
    expectedTalentViewTabKeySkills = prop.getProperty("expectedTalentViewTabKeySkills");
    expectedTalentViewPopUpBooleanOption = prop.getProperty("expectedTalentViewPopUpBooleanOption");
    expectedTalentViewSearchCheckbox = prop.getProperty("expectedTalentViewSearchCheckbox");
    expectedTalentViewSkillsCheckbox = prop.getProperty("expectedTalentViewSkillsCheckbox");
    expectedCandidateLocation = prop.getProperty("expectedCandidateLocation");
    expectedWorkExperience = prop.getProperty("expectedWorkExperience");
    expectedTalentViewTabSubmitButton = prop.getProperty("expectedTalentViewTabSubmitButton");
    fillManuallyTab = prop.getProperty("fillManuallyTab");

    competitorViewTabTitle = prop.getProperty("competitorViewTabTitleText");
    expectedDepartmentTile = prop.getProperty("expectedDepartmentTile");
    expectedCompanyTitle = prop.getProperty("expectedCompanyTitle");

    aiSearchAssistTab = prop.getProperty("aiSearchAssist");
    aiSearchAssistTitle = prop.getProperty("aiSearchAssistTitle");
    aiSearchAssistSubTitle = prop.getProperty("aiSearchAssistSubTitle");
    nlpQuery = prop.getProperty("nlpquery");

    tpSkill1 = prop.getProperty("tpSkill1");
    tpSkill2 = prop.getProperty("tpSkill2");
    tpSkill3 = prop.getProperty("tpSkill3");
    tpLocation1 = prop.getProperty("tpLocation1");
    tpLocation2 = prop.getProperty("tpLocation2");
    designation = prop.getProperty("designation");
    minExperience = prop.getProperty("minExperience");
    maxExperience = prop.getProperty("maxExperience");
  }

  private String normalizeTabLabel(String label) {
    if (label != null && label.endsWith("New")) {
      return label.substring(0, label.length() - 3).trim();
    }
    return label;
  }

  private void dismissLandingModal() throws Exception {
    talentPulseOverviewPage.clickRemindMeLater();
  }

  private void openSearchForm() throws Exception {
    talentPulseOverviewPage.clickSearchFormTab();
  }

  private void openAiAssist() throws Exception {
    talentPulseOverviewPage.clickUseAIAssist();
  }

  @Test(description = "Talent Pulse Landing page Talent View Tab Check")
  public void Testsuite_TalentPulse_001LandingPageTalentViewTabCheck() {
    try {
      talentPulseOverviewPage.clickRemindMeLater();
      String talentView = talentPulseOverviewPage.getTalentViewTab();
      Assert.assertEquals(talentView, talentViewTab, "Talent View Tab is not present");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
    }
  }

  @Test(description = "Talent Pulse Landing page Competitor View Tab Check")
  public void Testsuite_TalentPulse_002LandingPageCompetitorViewTabCheck() {
    try {
      talentPulseOverviewPage.clickRemindMeLater();
      String competitorView = talentPulseOverviewPage.getCompetitorViewTab();
      Assert.assertEquals(competitorView, competitorViewTab, "Competitor View Tab is not present");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
    }
  }

  @Test(description = "Fill Keywords and Designation on Search form and click Continue")
  public void Testsuite_TalentPulse_003_KeywordsDesignationAndContinue() {
    try {
      talentPulseOverviewPage.fillKeywordsDesignationAndContinue("Java Developer", "Java Programmer");
      talentPulseOverviewPage.waitForTalentInsightsResultsPage();
      Assert.assertTrue(
              talentPulseOverviewPage.isOnTalentInsightsResultsPage(),
              "Talent insights results page did not load after Continue");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify overview metrics match UI, UBA selectedValue, and overview search API (count/ctc/hike/females)")
  public void Testsuite_TalentPulse_004_OverviewMetricsUiVsApiCheck() {
    try {
      boolean allMetricsMatched = talentPulseOverviewPage.verifyOverviewMetricsAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMetricsMatched,
              "Overview metrics mismatch across UI, UBA selectedValue, and overview search API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify location distribution UI matches talent/location API only (not UBA)")
  public void Testsuite_TalentPulse_005_LocationDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyLocationDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Location distribution table mismatch with talent/location API. See console logs.");

      boolean mapMarkersMatched = talentPulseOverviewPage.verifyLocationMapMarkersMatchLocationApi();
      Assert.assertTrue(
              mapMarkersMatched,
              "Location map marker hover popup mismatch with talent/location API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify company distribution UI matches talent/company API (label/value/percentage)")
  public void Testsuite_TalentPulse_006_CompanyDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyCompanyDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Company distribution mismatch between UI widget and talent/company API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify industry distribution UI matches talent/industry API (label/value/percentage/median/hike)")
  public void Testsuite_TalentPulse_007_IndustryDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyIndustryDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Industry distribution mismatch between UI widget and talent/industry API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify skill distribution UI matches talent/skills API (label/value)")
  public void Testsuite_TalentPulse_008_SkillDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifySkillDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Skill distribution mismatch between UI widget and talent/skills API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify notice period UI matches talent/noticeperiod API (label/value) and UI % sum ~100%")
  public void Testsuite_TalentPulse_009_NoticePeriodDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyNoticePeriodDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Notice period mismatch (UI vs talent/noticeperiod API) or UI percentage sum not ~100%. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify salary distribution chart tooltips match talent/exp/details API (label/value/median/hike)")
  public void Testsuite_TalentPulse_010_SalaryDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifySalaryDistributionAfterSearch("Java Developer");
      Assert.assertTrue(
              allMatched,
              "Salary distribution mismatch between chart tooltips and talent/exp/details API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Keyword-only search (Java Developer), Talent Matrix UI vs location/details API")
  public void Testsuite_TalentPulse_011_TalentMatrixUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyTalentMatrixAfterSearch("Java Developer");
      Assert.assertTrue(
              allMatched,
              "Talent Matrix mismatch between UI grid and location/details API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify designation distribution UI matches talent/role API (label/value/percentage/Median/hike)")
  public void Testsuite_TalentPulse_012_DesignationDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyDesignationDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Designation distribution mismatch between UI widget and talent/role API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify department distribution UI matches talent/functionalArea API (label/value/percentage)")
  public void Testsuite_TalentPulse_013_DepartmentDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyDepartmentDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Department distribution mismatch between UI widget and talent/functionalArea API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify institution distribution UI matches talent/college API (college/value/Median/hike)")
  public void Testsuite_TalentPulse_014_InstitutionDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyInstitutionDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Institution distribution mismatch between UI widget and talent/college API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Verify course distribution UI matches talent/course API (Education/value/percentage/Median/hike)")
  public void Testsuite_TalentPulse_015_CourseDistributionUiVsApiCheck() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyCourseDistributionAfterSearch(
              "Java Developer",
              "Java Programmer");
      Assert.assertTrue(
              allMatched,
              "Course distribution mismatch between UI widget and talent/course API. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Location filter (first 2 + last 2) then verify overview metrics + all widget UI vs API (004-015)")
  public void Testsuite_TalentPulse_016_LocationFilter_Reflects_In_LocationWidget() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyLocationFilterReflectsInLocationWidget();
      Assert.assertTrue(
              allMatched,
              "Post-filter verification failed (location filter widget and/or widget API checks). See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Industry filter (first 2 + last 2) then verify overview metrics + all widget UI vs API (004-015)")
  public void Testsuite_TalentPulse_017_IndustryFilter_Reflects_In_IndustryWidget() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyIndustryFilterReflectsInIndustryWidget();
      Assert.assertTrue(
              allMatched,
              "Post-filter verification failed (industry filter widget and/or widget API checks). See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Company filter (first 2 + last 2) then verify overview metrics + all widget UI vs API (004-015)")
  public void Testsuite_TalentPulse_018_CompanyFilter_Reflects_In_CompanyWidget() {
    try {
      boolean allMatched = talentPulseOverviewPage.verifyCompanyFilterReflectsInCompanyWidget();
      Assert.assertTrue(
              allMatched,
              "Post-filter verification failed (company filter widget and/or widget API checks). See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }

  @Test(description = "Pre-filters (Experience, CTC, More Filters) then company filter verify; Reset Filters; company filter verify again")
  public void Testsuite_TalentPulse_019_PreFilters_Then_CompanyFilter_Verify_And_Reset() {
    try {
      final String keyword = "Java Developer";

      talentPulseOverviewPage.landOnOverviewResultsWithKeyword(keyword);

      talentPulseOverviewPage.applyExperienceFilterOnResultsPage("3 years", "7 years");
      talentPulseOverviewPage.applyCtcFilterOnResultsPage("3 Lakh", "6 Lakh");
      talentPulseOverviewPage.applyMoreFiltersOnResultsPage(
              "Engineering - Software & QA",
              "Java Developer",
              "Pune University",
              "CS");

      boolean allMatchedAfterPrefilters =
              talentPulseOverviewPage.verifyCompanyFilterReflectsInCompanyWidget(true);
      Assert.assertTrue(
              allMatchedAfterPrefilters,
              "Post-filter verification failed after Experience/CTC/More Filters + company filter. See console logs.");

      talentPulseOverviewPage.clickResetFilters();

      boolean allMatchedAfterReset = talentPulseOverviewPage.verifyCompanyFilterReflectsInCompanyWidget();
      Assert.assertTrue(
              allMatchedAfterReset,
              "Post-filter verification failed after Reset Filters + company filter. See console logs.");
    } catch (Exception e) {
      Assert.fail(UrlProviderPage.printReasonForFailure(e));
    }
  }
}
