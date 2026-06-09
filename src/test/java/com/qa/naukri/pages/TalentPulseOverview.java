package com.qa.naukri.pages;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import org.testng.Assert;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Page object for Naukri Talent Pulse overview and related flows.
 * Add new locators in the LOCATORS section and matching methods in the ACTIONS / GETTERS sections.
 */
public class TalentPulseOverview {

    // ==================== Framework ====================
    GenericFunctionsLibrary generic;
    Page page;

    private static final String PULSE_LANDING_URL = "https://recruit.naukri.com/pulse";

    // ==================== LOCATORS - Talent View ====================
    /** Top-level landing tab (label may be in child span). */
    private final String talentViewTab =
            "(//button[contains(.,'Talent insights') and not(contains(.,'Search form'))"
                    + " and not(contains(.,'Competitor'))])[1]";
    private final String talentViewTabExact = "//button[text()='Talent insights']";
    private final String talentViewTabTitle = "//p[contains(text(),'Get talent')]";
    private final String keySkillsTitle = "//div[text()='Keywords ']";
    private final String booleanOff = "//span[@data-testid='skills-boolean-toggle' and text()='Boolean off']";
    private final String toggleSwitch = "//button[@data-testid='toggle-button']";
    private final String talentViewTabBooleanOff = "//span[text()='Boolean off']";
    private final String talentViewTabBooleanOn = "//span[text()='Boolean on']";
    private final String talentViewCheckBox1 = "//span[text()='Search entire resume']";
    private final String talentViewCheckBox1Checked =
            "//label[@data-testid='landing-view-skills-search-entire-resume-checkbox-label']//span[@data-value='true']";
    private final String talentViewCheckBox1UnChecked =
            "//label[@data-testid='landing-view-skills-search-entire-resume-checkbox-label']//span[@data-value='false']";
    private final String talentViewCheckBox2 = "//span[text()='Make all keywords mandatory']";
    private final String talentViewCheckBox2Checked =
            "//label[@data-testid='landing-view-skills-all-skills-mandatory-checkbox-label']//span[@data-value='true']";
    private final String talentViewCheckBox2UnChecked =
            "//label[@data-testid='landing-view-skills-all-skills-mandatory-checkbox-label']//span[@data-value='false']";
    private final String clearAllButton = "//button[@data-testid='landing-view-skills-clear-all-button']";
    private final String locationTitle = "//h2[text()='Candidate location']";
    private final String locationInputField = "//input[@data-testid='landing-view-skills-location-input']";
    private final String workExperienceTitle = "//p[text()='Work experience']";
    private final String minWorkExperienceInputField = "//input[@data-testid='experience-min-select']";
    private final String maxWorkExperienceInputField = "//input[@data-testid='experience-max-select']";
    private final String searchFormTab =
            "//button[@data-testid='keyword-search-form']";
    private final String designationTitle =
            "//div[contains(@class,'designation-input-wrapper')]//div[contains(@class,'font-semibold') and text()='Designation']";
    private final String searchCurrentDesignationLabel =
            "//label[@data-testid='landing-view-search-in-current-designation-checkbox-label']//span[contains(text(),'Search in current designation only')]";
    private final String searchCurrentDesignationCheckbox =
            "//label[@data-testid='landing-view-search-in-current-designation-checkbox-label']//span[@data-value='true']";
    private final String includeSimilarDesignationsLabel =
            "//label[@data-testid='landing-view-include-similar-designations-checkbox-label']//span[contains(text(),'Include similar designations')]";
    private final String includeSimilarDesignationsCheckbox =
            "//label[@data-testid='landing-view-include-similar-designations-checkbox-label']//span[@data-value='false']";
    private final String keywordsInput = "//input[@data-testid='keyword-suggestor-input']";
    private final String designationInput = "//input[@data-testid='designation-input']";
    private final String continueButton = "//button[@data-testid='keyword-suggestor-submit-button']";
    private final String keyskillSelect = "//li/div[@title='%s']";
    private final String designationSelect = "//div[@title='%s']";
    private final String suggestorDropdown =
            "//div[contains(@class,'suggestor-drop-layer')]//ul[@class='layer-wrap']";
    private final String typedSkillTag = "//div//span[@title='%s']";

    // ==================== LOCATORS - Competitor View ====================
    private final String competitorViewTab =
            "//button[contains(@data-testid,'tab-1')][contains(.,'Competitor insights')]";
    private final String competitorViewTabTitle = "//h1[text()='Know your competitors']";
    private final String departmentTile = "//span[text()='Choose a department']";
    private final String departmentInputField = "//div[@data-testid='select-farea']";
    private final String companyTitle = "//span[text()='Add company']";
    private final String companyInputFieldDisabled =
            "//div[@data-testid='select-competitor']//input[@type='text' and @disabled]";

    // ==================== LOCATORS - Insight cards & modals ====================
    private final String talentPulseCardText1 = "//span[text()='Analyze target talent pool’s distribution']";
    private final String talentPulseCardText2 = "//span[text()='Uncover supply-demand dynamics']";
    private final String talentPulseCardText3 = "//span[text()='Compare your talent with competitors']";
    private final String remindMeLaterButton =
            "//button[@data-testid='search-education-modal-search-now-btn' and normalize-space(text())='Got it']";
    private final String tryNowButton =
            "//button[@data-testid='try-now-btn' and normalize-space(text())='Try now']";

    // ==================== LOCATORS - AI Assist ====================
    private final String aiSearchAssist =
            "//button[@data-testid='nlp-search-form']//span[text()='AI assist']";
    private final String aiSearchAssistTitle = "//span[text()='Planning made simple with AI']";
    private final String aiSearchAssistSubTitle =
            "//span[text()='Replace manual inputs with AI-powered insights to save time and plan better.']";
    private final String continueButtonDisable =
            "//button[@data-testid='prompt-ai-input-submit' and @disabled and normalize-space(text())='Continue']";
    private final String continueButtonEnable =
            "//button[@data-testid='prompt-ai-input-submit' and not(@disabled) and normalize-space(text())='Continue']";
    private final String nlpInputField = "//textarea[@data-testid='prompt-ai-input']";
    private final String nlpQueryLocator = "//span[@data-testid='nlp-query-text']";
    private final String popularQueriesTitle = "//span[normalize-space(text())='Popular queries']";
    private final String popularQuery = "//div[contains(@class,'suggestion-content')][1]";
    private final String modifyButton = "//a[text()='Modify']";
    private final String bannerText = "//div[contains(@class,'ai-skills-info-banner')]";
    private final String downloadReport = "//span[text()='Download report']";
    private final String recentSearchText = "//span[@data-testid='recent-search-text']";
    private final String suggestionContent = "//div[contains(@class,'suggestion-content')]";
    private final String downloadNowButton = "//button[normalize-space(text())='Download now']";
    private final String preparingToDownloadText = "//*[contains(text(),'Report downloaded!')]";
    private final String reportDownloadedText = "//*[contains(text(),'Report downloaded')]";

    // ==================== LOCATORS - Overview metrics (results page) ====================
    /** Count values in order: [0] Total candidates, [1] Median CTC, [2] Expected hike, [3] Female Emp. */
    private final String overviewMetricCounts = "//div[@class='col-md-3']//h1";

    // ==================== LOCATORS - Location distribution (results page) ====================
    private final String locationDistributionWidget =
            "//div[contains(@class,'location-distribution') and contains(@class,'widget')]";
    private final String locationDistributionRow =
            locationDistributionWidget + "//li[contains(@class,'tuple')]";
    /** Location map widget – hover each {@code .marker} and read tooltip city / willing-to-move. */
    private final String locationWidget = "//div[@id='location-widget']";
    private final String locationMapMarkerAll = locationWidget + "//*[@class='marker']";
    private final String locationMapMarkerByLetter =
            locationWidget + "//*[@class='marker'][.//*[text()='%s']]";
    private final String locationMapTooltipData = "//div[@class='tooltip-data']";
    /** Willing to move count shown on map marker hover (2nd row in tooltip). */
    private final String locationMapTooltipWillingToMoveValue =
            "//div[@class='tooltip-data']//p[2]//span[@class='value']";

    // ==================== LOCATORS - Overview filter strip (results page) ====================
    private static final String LOCATION_FILTER_WRAPPER = "#locationFilter";
    private static final String LOCATION_FILTER_OPTIONS = LOCATION_FILTER_WRAPPER + " ul.rec-list li.option";
    private static final String LOCATION_FILTER_LIST = LOCATION_FILTER_WRAPPER + " ul.rec-list";
    private static final String LOCATION_FILTER_APPLY_BTN =
            LOCATION_FILTER_WRAPPER + " button.filter-badge-apply-button";
    private static final String LOCATION_WIDGET_FILTER_NAMES =
            "//div[contains(@class,'location-distribution') and contains(@class,'widget')]"
                    + "//ul[contains(@class,'tab-data')]//span[contains(@class,'city')]";

    private static final String INDUSTRY_FILTER_WRAPPER = "#industryFilter";
    private static final String INDUSTRY_FILTER_OPTIONS = INDUSTRY_FILTER_WRAPPER + " ul.rec-list li.option";
    private static final String INDUSTRY_FILTER_LIST = INDUSTRY_FILTER_WRAPPER + " ul.rec-list";
    private static final String INDUSTRY_FILTER_APPLY_BTN =
            INDUSTRY_FILTER_WRAPPER + " button.filter-badge-apply-button";
    private static final String INDUSTRY_WIDGET_FILTER_NAMES =
            "//div[@id='industry-widget']//ul[contains(@class,'data')]"
                    + "//li[contains(@class,'tuple') and contains(@class,'info__')]"
                    + "//span[contains(@class,'d-industry-small')]";

    private static final String COMPANY_FILTER_WRAPPER = "#compFilter";
    private static final String COMPANY_FILTER_OPTIONS = COMPANY_FILTER_WRAPPER + " ul.rec-list li.option";
    private static final String COMPANY_FILTER_LIST = COMPANY_FILTER_WRAPPER + " ul.rec-list";
    private static final String COMPANY_FILTER_APPLY_BTN =
            COMPANY_FILTER_WRAPPER + " button.filter-badge-apply-button";
    private static final String COMPANY_WIDGET_FILTER_NAMES =
            "//div[contains(@class,'company-dist') and contains(@class,'widget')]"
                    + "//ul/li//div[contains(@class,'row-1')]";

    private static final String EXPERIENCE_FILTER_WRAPPER = "#experienceFilter";
    private static final String CTC_FILTER_WRAPPER = "#ctcFilter";
    private static final String MORE_FILTERS_BADGE = "div.more-filters-badge";
    private static final String MORE_FILTERS_MODAL = "div.filter-modal";
    private static final String MORE_FILTERS_APPLY_BTN = "div.filter-modal button.apply-but";
    private static final String RESET_FILTERS_BUTTON =
            "//div[contains(@class,'filter-button') and normalize-space()='Reset Filters']";
    private static final String RANGE_FILTER_MIN_FIELD = "div.range-filter-min-input-field";
    private static final String RANGE_FILTER_MAX_FIELD = "div.range-filter-max-input-field ";
    private static final String RANGE_FILTER_APPLY_BTN = "button.filter-badge-apply-button";
    private static final String RANGE_FILTER_APPLY_XPATH = "//button[text()='Apply filter']";
    private static final String EXPERIENCE_FILTER_APPLY_XPATH =
            "//div[@id='experienceFilter']//button[text()='Apply filter']";

    // ==================== LOCATORS - Company distribution (results page) ====================
    private final String companyWidget = "//div[@id='company-widget']";
    private final String companyWidgetRowName = companyWidget + "//div[@class='row-1']";
    private final String companyWidgetValue = companyWidget + "//div[@class='value']";
    private final String companyWidgetPercentage = companyWidget + "//div[@class='percentage']";

    // ==================== LOCATORS - Industry distribution (results page) ====================
    private final String industryWidget = "//div[@id='industry-widget']";
    private final String industryDistributionRow =
            industryWidget + "//li[contains(@class,'tuple')]";
    /** Row-scoped XPath (must use {@code xpath=} prefix when chained from a parent locator). */
    private final String industryRowName = "xpath=.//span[contains(@class,'d-industry-small')]";
    private final String industryRowNameLarge = "xpath=.//span[contains(@class,'d-industry-large')]";
    /** Exact {@code @class} — avoid {@code contains(@class,'ctc')} matching {@code has-exp-ctc}. */
    private final String industryRowHasExpCtcValueSpan = "xpath=.//div[@class='has-exp-ctc']//span[1]";
    private final String industryRowHasExpCtcPercentSpan = "xpath=.//div[@class='has-exp-ctc']//span[2]";
    private final String industryRowMedianCtc = "xpath=.//div[@class='ctc has-exp-ctc']";
    private final String industryRowExpectedCtc = "xpath=.//div[@class='exp-ctc']";

    // ==================== LOCATORS - Designation distribution (results page) ====================
    private final String designationWidget = "//div[@id='designation-widget']";
    /** Same list shape as industry widget: {@code ul.data} + {@code li.tuple.info}. */
    private final String designationDistributionRow =
            designationWidget + "//ul[contains(@class,'data')]/li[contains(@class,'tuple')][contains(@class,'info')]"
                    + " | " + designationWidget
                    + "//li[contains(@class,'tuple') and contains(@class,'info') and not(contains(@class,'heading'))]";
    private final String designationRowName = "xpath=.//span[@class='name']";
    private final String designationRowNameDiv = "xpath=.//div[contains(@class,'name')]";
    private final String designationRowDCandidates =
            "xpath=.//span[contains(@class,'d-candidates') and not(contains(@class,'d-candidates-dim'))]";
    private final String designationRowPercentDim = "xpath=.//span[contains(@class,'d-candidates-dim')]";
    private final String designationRowCands = "xpath=.//span[@class='cands']";
    private final String designationRowPerc = "xpath=.//span[@class='perc']";
    /** Percentage beside bar — {@code flex absolute left-full ml-1}. */
    private final String designationRowPercentFlex =
            "xpath=.//div[contains(@class,'flex') and contains(@class,'absolute')"
                    + " and contains(@class,'left-full') and contains(@class,'ml-1')]//span[2]";
    private final String designationRowPercentBar =
            "xpath=.//div[contains(@class,'bar')]//span[contains(.,'%')]";
    private final String designationRowBar = "xpath=.//div[contains(@class,'bar')]";
    private final String designationRowHasExpCtcValueSpan = "xpath=.//div[@class='has-exp-ctc']//span[1]";
    private final String designationRowHasExpCtcPercentSpan = "xpath=.//div[@class='has-exp-ctc']//span[2]";
    private final String designationRowMedianCtc = "xpath=.//div[@class='ctc has-exp-ctc']";
    private final String designationRowExpectedCtc = "xpath=.//div[@class='exp-ctc']";
    private final String designationWidgetTooltip =
            designationWidget + "//div[contains(@class,'recharts-tooltip-wrapper')"
                    + " and not(contains(@style,'visibility: hidden'))]";

    // ==================== LOCATORS - Department distribution (results page) ====================
    private final String departmentCardHeading = "//h2[@id='farea-card-heading']";
    private final String departmentWidget = "//div[@id='farea-widget']";
    private final String departmentDistributionRow =
            departmentWidget + "//li[contains(@class,'tuple') and contains(@class,'info')]";
    private final String departmentRowName = "xpath=.//span[@class='name']";
    private final String departmentRowCount = "xpath=.//div[@class='right']//span[1]";
    private final String departmentRowPercent = "xpath=.//div[@class='right']//span[2]";

    // ==================== LOCATORS - Institution distribution (results page) ====================
    private final String instituteWidget = "//div[@id='institute-widget']";
    private final String instituteTile =
            instituteWidget + "//div[contains(@class,'cursor-pointer') and contains(@class,'group')]";
    private final String instituteWidgetName = instituteWidget + "//div[@class='name']";
    private final String instituteWidgetContent = instituteWidget + "//div[@class='content']";
    private final String instituteTileNameRel = "xpath=.//div[@class='name']";
    private final String instituteTileContentRel = "xpath=.//div[@class='content']";
    private final String instituteTileCandidateCountRel =
            "xpath=.//p[contains(@class,'text')][contains(translate(.,'CANDIDATES','candidates'),'candidates')]"
                    + "/preceding-sibling::p[contains(@class,'value')][1]";
    private final String instituteTileCtcValueRel = "xpath=.//p[contains(@class,'value')][contains(.,'L')]";

    // ==================== LOCATORS - Course distribution (results page) ====================
    private final String courseWidget = "//div[@id='course-widget']";
    private final String courseWidgetData = courseWidget + "//div[@class='data']";
    private final String courseWidgetDataFiltered = courseWidgetData
            + "[.//span[@class='marker-text' and normalize-space()='Candidates']"
            + " and .//span[@class='marker-text' and normalize-space()='Median CTC']"
            + " and .//span[@class='marker-text' and normalize-space()='Expected CTC']]";
    private final String courseDistributionRow =
            courseWidgetDataFiltered + "//ul/li[contains(@class,'cursor-pointer')]"
                    + " | " + courseWidgetData + "//ul/li[contains(@class,'cursor-pointer')]";
    private final String courseWidgetCourseName =
            courseWidgetData + "//div[@style='flex-grow: 1;']//div[@class='row-1']";
    private final String courseWidgetCoursePercent =
            courseWidgetData + "//div[@class='candidates-bar']//div[@class='digits']//div[2]";
    private final String courseRowNameFlex =
            "xpath=.//div[@style='flex-grow: 1;']//div[@class='row-1']";
    private final String courseRowNameFallback = "xpath=.//div[@class='row-1']";
    private final String courseRowCandidateCount =
            "xpath=.//div[contains(@class,'candidates-bar')]//div[@class='digits']//div[1]";
    private final String courseRowPercentDigits =
            "xpath=.//div[contains(@class,'candidates-bar')]//div[@class='digits']//div[2]";
    private final String courseRowPercentFallback =
            "xpath=.//div[contains(@class,'candidates-bar')]//div[contains(@class,'value-count')]";
    private final String courseRowBar = "xpath=.//div[contains(@class,'candidates-bar')]";
    private final String courseRowMedianColumn = "xpath=.//div[@class='row-2']";
    private final String courseRowExpectedColumn = "xpath=.//div[@class='row-3']";
    private final String courseRowHasExpCtcValueSpan = "xpath=.//div[@class='has-exp-ctc']//span[1]";
    private final String courseRowHasExpCtcPercentSpan = "xpath=.//div[@class='has-exp-ctc']//span[2]";
    private final String courseRowMedianCtc = "xpath=.//div[@class='ctc has-exp-ctc']";
    private final String courseRowExpectedCtc = "xpath=.//div[@class='exp-ctc']";
    private final String courseWidgetTooltip =
            courseWidget + "//div[contains(@class,'recharts-tooltip-wrapper')"
                    + " and not(contains(@style,'visibility: hidden'))]";

    // ==================== LOCATORS - Skill distribution (results page) ====================
    private final String skillsWidget = "//div[@id='skills-widget']";
    private final String skillsDistributionRow =
            skillsWidget + "//li[.//span[@class='name']][.//span[@class='count']]";
    private final String skillsWidgetName = "xpath=.//span[@class='name']";
    private final String skillsWidgetCount = "xpath=.//span[@class='count']";

    // ==================== LOCATORS - Notice period distribution (results page) ====================
    /** Notice period card: {@code #np-card-heading} inside chart widget. */
    private final String noticePeriodWidget =
            "//div[@class='chart-container widget grow'][.//h1[@id='np-card-heading']]";
    private final String noticePeriodDistributionRow =
            noticePeriodWidget + "//li[.//span[@class='label']][.//div[@class='counts']]";
    private final String noticePeriodLabel = "xpath=.//span[@class='label']";
    private final String noticePeriodCount = "xpath=.//div[@class='counts']//span[1]";
    private final String noticePeriodPercent = "xpath=.//div[@class='counts']//span[2]";
    private final String noticePeriodWidgetLabel =
            noticePeriodWidget + "//span[@class='label']";
    private final String noticePeriodWidgetCount =
            noticePeriodWidget + "//div[@class='counts']//span[1]";
    private final String noticePeriodWidgetPercent =
            noticePeriodWidget + "//div[@class='counts']//span[2]";

    // ==================== LOCATORS - Salary distribution (results page) ====================
    private final String salaryDistributionHeading = "//h2[@id='salary-distribution-heading']";
    private final String salaryDistributionWidget =
            salaryDistributionHeading + "/ancestor::div[contains(@class,'widget')][1]";
    private final String salaryDistributionExpectedCtcDot =
            salaryDistributionWidget + "//*[@name='Expected CTC']";
    private final String salaryDistributionCurrentCtcDot =
            salaryDistributionWidget + "//*[@name='Current CTC']";
    private static final double SALARY_DOT_X_CLUSTER_PX = 35.0;

    // ==================== LOCATORS - Talent matrix (results page) ====================
    private final String talentMatrixHeading = "//h2[@id='talent-matrix-card-heading']";
    private final String talentMatrixWidget = "//div[@id='talentMatrix-widget']";
    private final String talentMatrixFirstDimensionLabel =
            talentMatrixWidget + "//div[contains(@class,'header-label')]//span";
    private final String talentMatrixAddDimensionCta =
            talentMatrixWidget + "//div[@id='add-dimension-cta']";
    private final String talentMatrixDataRowsContainer =
            talentMatrixWidget + "//div[contains(@class,'data-rows')]";
    private final String talentMatrixDataRow =
            talentMatrixDataRowsContainer + "//div[contains(@class,'data-row')]";
    private final String talentMatrixCityNameRel = "xpath=.//p";
    private final String talentMatrixYearPeriodHeader =
            talentMatrixWidget + "//div[contains(@class,'py-4') and contains(@class,'text-center')"
                    + " and contains(@class,'font-semibold') and contains(@class,'cell')]";
    private final String talentMatrixCellCtcRel =
            "xpath=.//span[contains(@class,'text-text-m') and contains(@class,'text-neutral-900')"
                    + " and contains(@class,'font-medium')]";
    private final String talentMatrixCellCandidatesRel =
            "xpath=.//span[contains(@class,'group-hover:text-text-s')]";
    private final String talentMatrixCellCandidatesFallbackRel =
            "xpath=.//div[contains(@class,'data-cell')]//div[contains(@class,'text-text-xs')]//span"
                    + "[contains(@class,'group-hover:text-text-s')]";
    private final String talentMatrixDataCellRel =
            "xpath=.//div[contains(@class,'data-cell')]";

    private static final String UBA_API_PATH = "uba";
    private static final String TALENT_OVERVIEW_API = "talent/overview";
    private static final String TALENT_LOCATION_API = "talent/location";
    private static final String TALENT_COMPANY_API = "talent/company";
    private static final String TALENT_INDUSTRY_API = "talent/industry";
    private static final String TALENT_ROLE_API = "talent/role";
    private static final String TALENT_FUNCTIONAL_AREA_API = "talent/functionalarea";
    private static final String TALENT_COLLEGE_API = "talent/college";
    private static final String TALENT_COURSE_API = "talent/course";
    private static final String TALENT_SKILLS_API = "talent/skills";
    private static final String TALENT_NOTICE_PERIOD_API = "talent/noticeperiod";
    private static final String TALENT_SALARY_DETAILS_API = "talent/exp/details";
    private static final long TALENT_MATRIX_API_CAPTURE_WAIT_MS = 15_000;
    private static final long LOCATION_API_CAPTURE_WAIT_MS = 15_000;
    private static final long COMPANY_API_CAPTURE_WAIT_MS = 15_000;
    private static final long INDUSTRY_API_CAPTURE_WAIT_MS = 15_000;
    private static final long DESIGNATION_API_CAPTURE_WAIT_MS = 15_000;
    private static final long DEPARTMENT_API_CAPTURE_WAIT_MS = 15_000;
    private static final long INSTITUTION_API_CAPTURE_WAIT_MS = 15_000;
    private static final long COURSE_API_CAPTURE_WAIT_MS = 15_000;
    private static final long SKILLS_API_CAPTURE_WAIT_MS = 15_000;
    private static final long NOTICE_PERIOD_API_CAPTURE_WAIT_MS = 15_000;
    private static final long SALARY_DETAILS_API_CAPTURE_WAIT_MS = 15_000;
    private static final double NOTICE_PERIOD_PERCENT_SUM_MIN = 98.0;
    private static final double NOTICE_PERIOD_PERCENT_SUM_MAX = 102.0;
    private static final String SELECTED_VALUE_KEY = "selectedValue";
    private static final String TOTAL_CANDIDATES_MARKER = "Total Candidates";
    private static final long OVERVIEW_API_CAPTURE_WAIT_MS = 15_000;
    private static final String EXPECTED_PULSE_URL_PART = "recruit.naukri.com/pulse";
    private static final int OVERVIEW_METRIC_COUNT = 4;
    private static final long UBA_CAPTURE_WAIT_MS = 15_000;
    private static final long UBA_CAPTURE_WAIT_AFTER_RELOAD_MS = 30_000;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** Last captured {@code talent/location?searchId=} rows — used for map hover comparison. */
    private List<LocationDistributionEntry> lastLocationApiSnapshot = new ArrayList<>();

    /** Cities selected in Location filter (or read from widget/API) — drives dynamic map marker letters. */
    private List<String> lastSelectedLocationCities = new ArrayList<>();

    /** True during post-filter composite tests (016/017) — gates filter-only leniency. */
    private boolean postFilterVerificationContext = false;

    /** Holds overview metric values from UI or API. */
    public static class OverviewMetricsSnapshot {
        public String totalCandidates = "";
        public String medianCtc = "";
        public String expectedHike = "";
        public String femaleEmp = "";

        @Override
        public String toString() {
            return "OverviewMetricsSnapshot{"
                    + "totalCandidates='" + totalCandidates + '\''
                    + ", medianCtc='" + medianCtc + '\''
                    + ", expectedHike='" + expectedHike + '\''
                    + ", femaleEmp='" + femaleEmp + '\''
                    + '}';
        }

        public boolean isEmpty() {
            return isBlank(totalCandidates) && isBlank(medianCtc) && isBlank(expectedHike) && isBlank(femaleEmp);
        }

        private static boolean isBlank(String value) {
            return value == null || value.trim().isEmpty();
        }
    }

    /** City row from location distribution widget or {@code talent/location} API. */
    public static class LocationDistributionEntry {
        public final String city;
        public final String candidateCount;
        public final String percentage;
        /** {@code Willing To Move} from location API; map tooltip {@code p[2] span.value}. */
        public final String willingToMove;

        public LocationDistributionEntry(String city, String candidateCount, String percentage) {
            this(city, candidateCount, percentage, "");
        }

        public LocationDistributionEntry(String city, String candidateCount, String percentage, String willingToMove) {
            this.city = city == null ? "" : city.trim();
            this.candidateCount = candidateCount == null ? "" : candidateCount.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
            this.willingToMove = willingToMove == null ? "" : willingToMove.trim();
        }

        @Override
        public String toString() {
            if (!willingToMove.isEmpty()) {
                return city + " | count=" + candidateCount + " | perc=" + percentage + " | willingToMove=" + willingToMove;
            }
            return city + " | count=" + candidateCount + " | perc=" + percentage;
        }
    }

    /** Company row from {@code #company-widget} or {@code talent/company?searchId=} API. */
    public static class CompanyDistributionEntry {
        public final String companyName;
        public final String value;
        public final String percentage;

        public CompanyDistributionEntry(String companyName, String value, String percentage) {
            this.companyName = companyName == null ? "" : companyName.trim();
            this.value = value == null ? "" : value.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
        }

        @Override
        public String toString() {
            return companyName + " | value=" + value + " | perc=" + percentage;
        }
    }

    /** Department row from {@code #farea-widget} or {@code talent/functionalArea?searchId=} API. */
    public static class DepartmentDistributionEntry {
        public final String departmentName;
        public final String value;
        public final String percentage;

        public DepartmentDistributionEntry(String departmentName, String value, String percentage) {
            this.departmentName = departmentName == null ? "" : departmentName.trim();
            this.value = value == null ? "" : value.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
        }

        @Override
        public String toString() {
            return departmentName + " | value=" + value + " | perc=" + percentage;
        }
    }

    /** Institute row from {@code #institute-widget} or {@code talent/college?searchId=} API. */
    public static class InstitutionDistributionEntry {
        public final String collegeName;
        public final String value;
        public final String medianSalary;
        public final String expectedCtc;
        public final String hikePercent;

        public InstitutionDistributionEntry(
                String collegeName,
                String value,
                String medianSalary,
                String expectedCtc,
                String hikePercent) {
            this.collegeName = collegeName == null ? "" : collegeName.trim();
            this.value = value == null ? "" : value.trim();
            this.medianSalary = medianSalary == null ? "" : medianSalary.trim();
            this.expectedCtc = expectedCtc == null ? "" : expectedCtc.trim();
            this.hikePercent = hikePercent == null ? "" : hikePercent.trim();
        }

        @Override
        public String toString() {
            return collegeName + " | value=" + value + " | median=" + medianSalary
                    + " | expCtc=" + expectedCtc + " | hike%=" + hikePercent;
        }
    }

    /** Course row from {@code #course-widget} or {@code talent/course?searchId=} API. */
    public static class CourseDistributionEntry {
        public final String courseName;
        public final String value;
        public final String percentage;
        public final String medianSalary;
        public final String expectedCtc;
        public final String hikePercent;

        public CourseDistributionEntry(
                String courseName,
                String value,
                String percentage,
                String medianSalary,
                String expectedCtc,
                String hikePercent) {
            this.courseName = courseName == null ? "" : courseName.trim();
            this.value = value == null ? "" : value.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
            this.medianSalary = medianSalary == null ? "" : medianSalary.trim();
            this.expectedCtc = expectedCtc == null ? "" : expectedCtc.trim();
            this.hikePercent = hikePercent == null ? "" : hikePercent.trim();
        }

        @Override
        public String toString() {
            return courseName + " | value=" + value + " | perc=" + percentage
                    + " | median=" + medianSalary + " | expCtc=" + expectedCtc + " | hike%=" + hikePercent;
        }
    }

    /** Skill row from {@code #skills-widget} or {@code talent/skills?searchId=} API. */
    public static class SkillDistributionEntry {
        public final String skillName;
        public final String value;

        public SkillDistributionEntry(String skillName, String value) {
            this.skillName = skillName == null ? "" : skillName.trim();
            this.value = value == null ? "" : value.trim();
        }

        @Override
        public String toString() {
            return skillName + " | value=" + value;
        }
    }

    /** Notice period row from chart widget or {@code talent/noticeperiod?searchId=} API. */
    public static class NoticePeriodDistributionEntry {
        public final String label;
        public final String value;
        public final String percentage;

        public NoticePeriodDistributionEntry(String label, String value, String percentage) {
            this.label = label == null ? "" : label.trim();
            this.value = value == null ? "" : value.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
        }

        public NoticePeriodDistributionEntry(String label, String value) {
            this(label, value, "");
        }

        @Override
        public String toString() {
            if (!percentage.isEmpty()) {
                return label + " | value=" + value + " | perc=" + percentage;
            }
            return label + " | value=" + value;
        }
    }

    /** Experience bucket from salary distribution chart or {@code talent/exp/details?searchId=} API. */
    public static class SalaryDistributionEntry {
        public final String label;
        /** Candidate count; API {@code value}. */
        public final String value;
        /** UI Current CTC; API {@code Median Salary}. */
        public final String medianSalary;
        /** UI Expected CTC from chart tooltip. */
        public final String expectedCtc;
        /** API {@code hike} % — expected CTC = median × (1 + hike/100). */
        public final String hikePercent;

        public SalaryDistributionEntry(
                String label,
                String value,
                String medianSalary,
                String expectedCtc,
                String hikePercent) {
            this.label = label == null ? "" : label.trim();
            this.value = value == null ? "" : value.trim();
            this.medianSalary = medianSalary == null ? "" : medianSalary.trim();
            this.expectedCtc = expectedCtc == null ? "" : expectedCtc.trim();
            this.hikePercent = hikePercent == null ? "" : hikePercent.trim();
        }

        @Override
        public String toString() {
            return label + " | value=" + value + " | median=" + medianSalary
                    + " | expectedCtc=" + expectedCtc + " | hike%=" + hikePercent;
        }
    }

    /** One city row from Talent Matrix API ({@code label} + {@code buckets[]}). */
    public static class TalentMatrixCityEntry {
        public final String id;
        public final String cityName;
        public final List<TalentMatrixBucketEntry> buckets;

        public TalentMatrixCityEntry(String id, String cityName, List<TalentMatrixBucketEntry> buckets) {
            this.id = id == null ? "" : id.trim();
            this.cityName = cityName == null ? "" : cityName.trim();
            this.buckets = buckets == null ? new ArrayList<>() : buckets;
        }

        @Override
        public String toString() {
            return cityName + " (id=" + id + ") | buckets=" + buckets.size();
        }
    }

    /** Experience-period cell under a city in Talent Matrix UI or API {@code buckets}. */
    public static class TalentMatrixBucketEntry {
        public final String periodLabel;
        public final String candidates;
        public final String ctc;

        public TalentMatrixBucketEntry(String periodLabel, String candidates, String ctc) {
            this.periodLabel = periodLabel == null ? "" : periodLabel.trim();
            this.candidates = candidates == null ? "" : candidates.trim();
            this.ctc = ctc == null ? "" : ctc.trim();
        }

        @Override
        public String toString() {
            return periodLabel + " | candidates=" + candidates + " | ctc=" + ctc;
        }
    }

    /** Flattened city × period cell for UI/API comparison. */
    public static class TalentMatrixCellEntry {
        public final String cityName;
        public final String periodLabel;
        public final String candidates;
        public final String ctc;

        public TalentMatrixCellEntry(String cityName, String periodLabel, String candidates, String ctc) {
            this.cityName = cityName == null ? "" : cityName.trim();
            this.periodLabel = periodLabel == null ? "" : periodLabel.trim();
            this.candidates = candidates == null ? "" : candidates.trim();
            this.ctc = ctc == null ? "" : ctc.trim();
        }

        @Override
        public String toString() {
            return cityName + " | " + periodLabel + " | candidates=" + candidates + " | ctc=" + ctc;
        }
    }

    /** Industry row from {@code #industry-widget} or {@code talent/industry?searchId=} API. */
    public static class IndustryDistributionEntry {
        public final String industryName;
        public final String value;
        public final String percentage;
        public final String medianSalary;
        /** UI {@code div.exp-ctc}; API {@code Expected CTC} when present. */
        public final String expectedCtc;
        /** API {@code hike} — expected hike % used with median to derive expected CTC. */
        public final String hikePercent;

        public IndustryDistributionEntry(
                String industryName,
                String value,
                String percentage,
                String medianSalary,
                String expectedCtc,
                String hikePercent) {
            this.industryName = industryName == null ? "" : industryName.trim();
            this.value = value == null ? "" : value.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
            this.medianSalary = medianSalary == null ? "" : medianSalary.trim();
            this.expectedCtc = expectedCtc == null ? "" : expectedCtc.trim();
            this.hikePercent = hikePercent == null ? "" : hikePercent.trim();
        }

        @Override
        public String toString() {
            return industryName + " | value=" + value + " | perc=" + percentage
                    + " | median=" + medianSalary + " | expCtc=" + expectedCtc + " | hike%=" + hikePercent;
        }
    }

    /** Designation row from {@code #designation-widget} or {@code talent/role?searchId=} API. */
    public static class DesignationDistributionEntry {
        public final String designationName;
        public final String value;
        public final String percentage;
        public final String medianSalary;
        public final String expectedCtc;
        public final String hikePercent;

        public DesignationDistributionEntry(
                String designationName,
                String value,
                String percentage,
                String medianSalary,
                String expectedCtc,
                String hikePercent) {
            this.designationName = designationName == null ? "" : designationName.trim();
            this.value = value == null ? "" : value.trim();
            this.percentage = percentage == null ? "" : percentage.trim();
            this.medianSalary = medianSalary == null ? "" : medianSalary.trim();
            this.expectedCtc = expectedCtc == null ? "" : expectedCtc.trim();
            this.hikePercent = hikePercent == null ? "" : hikePercent.trim();
        }

        @Override
        public String toString() {
            return designationName + " | value=" + value + " | perc=" + percentage
                    + " | median=" + medianSalary + " | expCtc=" + expectedCtc + " | hike%=" + hikePercent;
        }
    }

    // ==================== Constructor ====================
    public TalentPulseOverview(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    public Page getPage() {
        return page;
    }

    public GenericFunctionsLibrary getGeneric() {
        return generic;
    }

    public String getPulseLandingUrl() {
        return PULSE_LANDING_URL;
    }

    public void navigateToPulseLanding() throws Exception {
        generic.navigateToURL(page, PULSE_LANDING_URL);
    }

    // ==================== ACTIONS - Navigation & tabs ====================
    public void clickRemindMeLater() throws Exception {
        try {
            page.waitForSelector(remindMeLaterButton,
                    new Page.WaitForSelectorOptions().setTimeout(15000));
            String actualText = generic.getText(page, remindMeLaterButton).trim();
            Assert.assertEquals(actualText, "Got it", "'Got it' button text mismatch");
            generic.click(page, remindMeLaterButton);
        } catch (Exception ignored) {
            // Education modal not shown for this session
        }
        waitForLandingTabsReady();
    }

    /** Waits until Talent / Competitor landing tabs are loaded after login. */
    public void waitForLandingTabsReady() {
        Page.WaitForSelectorOptions options = new Page.WaitForSelectorOptions().setTimeout(60000);
        try {
            page.waitForSelector(talentViewTab, options);
        } catch (Exception first) {
            try {
                page.waitForSelector(talentViewTabExact, options);
            } catch (Exception second) {
                page.waitForSelector(competitorViewTab, options);
            }
        }
    }

    private String readTalentViewTabText() {
        if (page.locator(talentViewTab).count() > 0) {
            return page.locator(talentViewTab).first().innerText().trim();
        }
        return page.locator(talentViewTabExact).first().innerText().trim();
    }

    public void clickTryNow() throws Exception {
        page.waitForSelector(tryNowButton);
        String actualText = generic.getText(page, tryNowButton).trim();
        Assert.assertEquals(actualText, "Try now", "'Try now' button text mismatch");
        generic.click(page, tryNowButton);
    }

    public void clickSearchFormTab() throws Exception {
        page.waitForSelector(searchFormTab);
        generic.click(page, searchFormTab);
        page.waitForSelector(talentViewTabTitle);
    }

    public void clickOnCompetitorViewTab() {
        generic.click(page, competitorViewTab);
    }

    public void clickUseAIAssist() throws Exception {
        page.waitForSelector(aiSearchAssist);
        generic.click(page, aiSearchAssist);
    }

    public void clickOnToggleSwitch() {
        generic.click(page, toggleSwitch);
    }

    public void clickContinueButton() throws Exception {
        generic.click(page, continueButtonEnable);
    }

    public void clickOnDownloadReport() {
        generic.click(page, downloadReport);
    }

    public void clickOnModifyButton() {
        page.waitForSelector(modifyButton);
        generic.click(page, modifyButton);
    }

    public void clickDownloadNow() {
        generic.click(page, downloadNowButton);
    }

    public void clickFirstPopularQuery() {
        generic.click(page, popularQuery);
    }

    public void talentViewEnterNlpQuery(String query) {
        try {
            generic.click(page, nlpInputField);
            generic.clear(page, nlpInputField);
            generic.fill(page, nlpInputField, query);
        } catch (Exception e) {
            generic.click(page, nlpInputField);
            generic.clear(page, nlpInputField);
            generic.fill(page, nlpInputField, query);
        }
    }

    /** Clicks Keywords input, types value, and selects from suggestor dropdown. */
    public void enterKeyword(String keyword) {
        generic.click(page, keywordsInput);
        generic.fill(page, keywordsInput, keyword);
        page.waitForSelector(suggestorDropdown);
        try {
            generic.waitForSelector(page, String.format(keyskillSelect, keyword));
        } catch (Exception e) {
            generic.clear(page, keywordsInput);
            generic.click(page, keywordsInput);
            generic.fill(page, keywordsInput, keyword);
            generic.isVisible(page, String.format(keyskillSelect, keyword));
        }
        generic.click(page, String.format(keyskillSelect, keyword));
    }

    /** Clicks Designation input, types value, and selects from dropdown. */
    public void enterDesignation(String designation) {
        generic.click(page, designationInput);
        generic.fill(page, designationInput, designation);
        try {
            generic.waitForSelector(page, String.format(designationSelect, designation));
        } catch (Exception e) {
            generic.clear(page, designationInput);
            generic.click(page, designationInput);
            generic.fill(page, designationInput, designation);
            generic.isVisible(page, String.format(designationSelect, designation));
        }
        generic.click(page, String.format(designationSelect, designation));
    }

    /** Clicks Continue on Search form (Talent insights landing). */
    public void clickOnContinueButton() {
        page.waitForSelector(continueButton);
        generic.click(page, continueButton);
    }

    /**
     * On Talent Pulse landing: dismiss modal, open Search form, enter keyword & designation, click Continue.
     */
    public void fillKeywordsDesignationAndContinue(String keyword, String designation) throws Exception {
        clickRemindMeLater();
        clickSearchFormTab();
        enterKeyword(keyword);
        enterDesignation(designation);
        clickOnContinueButton();
    }

    /**
     * On Talent Pulse landing: dismiss modal, open Search form, enter keyword only (no designation), Continue.
     * Mirror of {@link #fillKeywordsDesignationAndContinue} without {@link #enterDesignation(String)}.
     */
    public void fillKeywordsOnlyAndContinue(String keyword) throws Exception {
        clickRemindMeLater();
        clickSearchFormTab();
        enterKeyword(keyword);
        clickOnContinueButton();
    }

    public boolean isSkillTagVisible(String skill) {
        return generic.isVisible(page, String.format(typedSkillTag, skill));
    }

    public void waitForTalentInsightsResultsPage() {
        page.waitForSelector(downloadReport, new Page.WaitForSelectorOptions().setTimeout(60000));
    }

    public boolean isOnTalentInsightsResultsPage() {
        return page.locator(downloadReport).isVisible();
    }

    /**
     * Fills search form, lands on results, compares overview metrics across UI, UBA {@code selectedValue},
     * and overview search API response ({@code count}, {@code ctc}, {@code hike}, {@code females}).
     *
     * @return true when all four metrics align across UI, UBA, and overview API
     */
    public boolean verifyOverviewMetricsAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef = new AtomicReference<>();
        AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef = new AtomicReference<>();
        registerMetricsApiCollectors(ubaMetricsRef, overviewApiMetricsRef, keyword, designation);

        System.out.println("\n========== Talent Pulse Overview Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(3000);

        return verifyOverviewMetricsOnCurrentPage(
                ubaMetricsRef, overviewApiMetricsRef, keyword, designation, currentUrl);
    }

    private boolean needsMetricsRecapture(OverviewMetricsSnapshot uba, OverviewMetricsSnapshot overviewApi) {
        return uba == null || uba.isEmpty() || overviewApi == null || overviewApi.isEmpty();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to location distribution widget,
     * and compares UI city rows with {@code talent/location?searchId=} API response.
     */
    public boolean verifyLocationDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<LocationDistributionEntry>> locationApiRef = new AtomicReference<>();
        registerLocationApiCollector(locationApiRef);

        System.out.println("\n========== Talent Pulse Location Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyLocationDistributionOnCurrentPage(locationApiRef, currentUrl);
    }

    /**
     * Hovers each SVG map marker, reads the popup layer, and compares with the last
     * {@code talent/location?searchId=} API snapshot (table comparison must run first).
     */
    public boolean verifyLocationMapMarkersMatchLocationApi() {
        System.out.println("\n========== Location Map Marker Hover Verification START ==========");
        if (lastLocationApiSnapshot == null || lastLocationApiSnapshot.isEmpty()) {
            System.out.println("FAIL -> Location API snapshot missing. Run table verification first.");
            System.out.println("========== Location Map Marker Hover Verification END | Match=false ==========\n");
            return false;
        }
        List<LocationDistributionEntry> mapHoverData = captureMapMarkerHoverData();
        boolean allMatched = compareMapWillingToMoveDistribution(
                mapHoverData, lastLocationApiSnapshot, page.url());
        System.out.println("========== Location Map Marker Hover Verification END | Match=" + allMatched + " ==========\n");
        return allMatched;
    }

    /**
     * Keyword-only search ({@code Java Developer}), apply Location filter (first 2 + last 2 after lazy-load),
     * verify filter chips match the Location widget, then run full UI-vs-API checks for overview metrics and
     * all distribution widgets (004–015) on the filtered results page.
     */
    public boolean verifyLocationFilterReflectsInLocationWidget() throws Exception {
        final String keyword = "Java Developer";
        beginPostFilterVerificationContext();
        try {
        AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef = new AtomicReference<>();
        AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef = new AtomicReference<>();
        AtomicReference<List<LocationDistributionEntry>> locationApiRef = new AtomicReference<>();
        AtomicReference<List<CompanyDistributionEntry>> companyApiRef = new AtomicReference<>();
        AtomicReference<List<IndustryDistributionEntry>> industryApiRef = new AtomicReference<>();
        AtomicReference<List<SkillDistributionEntry>> skillsApiRef = new AtomicReference<>();
        AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef = new AtomicReference<>();
        AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef = new AtomicReference<>();
        AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef = new AtomicReference<>();
        AtomicReference<List<DesignationDistributionEntry>> designationApiRef = new AtomicReference<>();
        AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef = new AtomicReference<>();
        AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef = new AtomicReference<>();
        AtomicReference<List<CourseDistributionEntry>> courseApiRef = new AtomicReference<>();

        registerMetricsApiCollectors(ubaMetricsRef, overviewApiMetricsRef, keyword, null);
        registerLocationApiCollector(locationApiRef);
        registerCompanyApiCollector(companyApiRef);
        registerIndustryApiCollector(industryApiRef);
        registerSkillsApiCollector(skillsApiRef);
        registerNoticePeriodApiCollector(noticePeriodApiRef);
        registerSalaryDetailsApiCollector(salaryDetailsApiRef);
        registerTalentMatrixDetailsApiCollector(talentMatrixApiRef);
        registerRoleApiCollector(designationApiRef);
        registerFunctionalAreaApiCollector(departmentApiRef);
        registerCollegeApiCollector(institutionApiRef);
        registerCourseApiCollector(courseApiRef);

        System.out.println("\n========== Talent Pulse Location Filter + All Widgets Verification START ==========");
        System.out.println("Keyword: " + keyword);

        fillKeywordsOnlyAndContinue(keyword);
        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));
        page.waitForTimeout(2000);

        openLocationFilterDropdown();
        List<String> firstTwo = selectFirstTwoLocations();
        scrollLocationDropdownToEnd();
        List<String> lastTwo = selectLastTwoLocations();
        applyLocationFilter();

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(3000);

        String currentUrl = page.url();
        System.out.println("Current URL (after location filter): " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        boolean filterWidgetMatch = verifyLocationFilterSelectionMatchesWidget(firstTwo, lastTwo);
        boolean metricsMatch = verifyOverviewMetricsOnCurrentPage(
                ubaMetricsRef, overviewApiMetricsRef, keyword, null, currentUrl);
        boolean locationMatch = verifyLocationDistributionOnCurrentPage(locationApiRef, currentUrl);
        boolean mapMarkersMatch = verifyLocationMapMarkersMatchLocationApi();
        boolean companyMatch = verifyCompanyDistributionOnCurrentPage(companyApiRef, currentUrl);
        boolean industryMatch = verifyIndustryDistributionOnCurrentPage(industryApiRef, currentUrl);
        boolean skillMatch = verifySkillDistributionOnCurrentPage(skillsApiRef, currentUrl);
        boolean noticeMatch = verifyNoticePeriodDistributionOnCurrentPage(noticePeriodApiRef, currentUrl);
        boolean salaryMatch = verifySalaryDistributionOnCurrentPage(salaryDetailsApiRef, currentUrl);
        boolean matrixMatch = verifyTalentMatrixOnCurrentPage(talentMatrixApiRef, currentUrl);
        boolean designationMatch = verifyDesignationDistributionOnCurrentPage(designationApiRef, currentUrl);
        boolean departmentMatch = verifyDepartmentDistributionOnCurrentPage(departmentApiRef, currentUrl);
        boolean institutionMatch = verifyInstitutionDistributionOnCurrentPage(institutionApiRef, currentUrl);
        boolean courseMatch = verifyCourseDistributionOnCurrentPage(courseApiRef, currentUrl);

        boolean allMatched = filterWidgetMatch && metricsMatch && locationMatch && mapMarkersMatch
                && companyMatch && industryMatch && skillMatch && noticeMatch && salaryMatch
                && matrixMatch && designationMatch && departmentMatch && institutionMatch && courseMatch;

        System.out.println("========== Location Filter + All Widgets Verification SUMMARY ==========");
        System.out.println("  Location filter -> widget     : " + filterWidgetMatch);
        System.out.println("  Overview metrics (004)        : " + metricsMatch);
        System.out.println("  Location distribution (005)   : " + locationMatch);
        System.out.println("  Location map markers (005)    : " + mapMarkersMatch);
        System.out.println("  Company distribution (006)    : " + companyMatch);
        System.out.println("  Industry distribution (007)   : " + industryMatch);
        System.out.println("  Skill distribution (008)      : " + skillMatch);
        System.out.println("  Notice period (009)           : " + noticeMatch);
        System.out.println("  Salary distribution (010)     : " + salaryMatch);
        System.out.println("  Talent matrix (011)           : " + matrixMatch);
        System.out.println("  Designation distribution (012): " + designationMatch);
        System.out.println("  Department distribution (013) : " + departmentMatch);
        System.out.println("  Institution distribution (014): " + institutionMatch);
        System.out.println("  Course distribution (015)     : " + courseMatch);
        System.out.println("========== END | Match=" + allMatched + " ==========\n");
        return allMatched;
        } finally {
            endPostFilterVerificationContext();
        }
    }

    /**
     * Keyword-only search ({@code Java Developer}), apply Industry filter (first 2 + last 2 after lazy-load),
     * verify filter chips match the Industry widget, then run full UI-vs-API checks for overview metrics and
     * all distribution widgets (004–015) on the filtered results page.
     */
    public boolean verifyIndustryFilterReflectsInIndustryWidget() throws Exception {
        final String keyword = "Java Developer";
        beginPostFilterVerificationContext();
        try {
        AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef = new AtomicReference<>();
        AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef = new AtomicReference<>();
        AtomicReference<List<LocationDistributionEntry>> locationApiRef = new AtomicReference<>();
        AtomicReference<List<CompanyDistributionEntry>> companyApiRef = new AtomicReference<>();
        AtomicReference<List<IndustryDistributionEntry>> industryApiRef = new AtomicReference<>();
        AtomicReference<List<SkillDistributionEntry>> skillsApiRef = new AtomicReference<>();
        AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef = new AtomicReference<>();
        AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef = new AtomicReference<>();
        AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef = new AtomicReference<>();
        AtomicReference<List<DesignationDistributionEntry>> designationApiRef = new AtomicReference<>();
        AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef = new AtomicReference<>();
        AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef = new AtomicReference<>();
        AtomicReference<List<CourseDistributionEntry>> courseApiRef = new AtomicReference<>();

        registerMetricsApiCollectors(ubaMetricsRef, overviewApiMetricsRef, keyword, null);
        registerLocationApiCollector(locationApiRef);
        registerCompanyApiCollector(companyApiRef);
        registerIndustryApiCollector(industryApiRef);
        registerSkillsApiCollector(skillsApiRef);
        registerNoticePeriodApiCollector(noticePeriodApiRef);
        registerSalaryDetailsApiCollector(salaryDetailsApiRef);
        registerTalentMatrixDetailsApiCollector(talentMatrixApiRef);
        registerRoleApiCollector(designationApiRef);
        registerFunctionalAreaApiCollector(departmentApiRef);
        registerCollegeApiCollector(institutionApiRef);
        registerCourseApiCollector(courseApiRef);

        System.out.println("\n========== Talent Pulse Industry Filter + All Widgets Verification START ==========");
        System.out.println("Keyword: " + keyword);

        fillKeywordsOnlyAndContinue(keyword);
        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));
        page.waitForTimeout(2000);

        openIndustryFilterDropdown();
        List<String> firstTwo = selectFirstTwoIndustries();
        scrollIndustryDropdownToEnd();
        List<String> lastTwo = selectLastTwoIndustries();
        applyIndustryFilter();

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(3000);

        String currentUrl = page.url();
        System.out.println("Current URL (after industry filter): " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        boolean filterWidgetMatch = verifyIndustryFilterSelectionMatchesWidget(firstTwo, lastTwo);
        boolean metricsMatch = verifyOverviewMetricsOnCurrentPage(
                ubaMetricsRef, overviewApiMetricsRef, keyword, null, currentUrl);
        boolean locationMatch = verifyLocationDistributionOnCurrentPage(locationApiRef, currentUrl);
        boolean mapMarkersMatch = verifyLocationMapMarkersMatchLocationApi();
        boolean companyMatch = verifyCompanyDistributionOnCurrentPage(companyApiRef, currentUrl);
        boolean industryMatch = verifyIndustryDistributionOnCurrentPage(industryApiRef, currentUrl);
        boolean skillMatch = verifySkillDistributionOnCurrentPage(skillsApiRef, currentUrl);
        boolean noticeMatch = verifyNoticePeriodDistributionOnCurrentPage(noticePeriodApiRef, currentUrl);
        boolean salaryMatch = verifySalaryDistributionOnCurrentPage(salaryDetailsApiRef, currentUrl);
        boolean matrixMatch = verifyTalentMatrixOnCurrentPage(talentMatrixApiRef, currentUrl);
        boolean designationMatch = verifyDesignationDistributionOnCurrentPage(designationApiRef, currentUrl);
        boolean departmentMatch = verifyDepartmentDistributionOnCurrentPage(departmentApiRef, currentUrl);
        boolean institutionMatch = verifyInstitutionDistributionOnCurrentPage(institutionApiRef, currentUrl);
        boolean courseMatch = verifyCourseDistributionOnCurrentPage(courseApiRef, currentUrl);

        boolean allMatched = filterWidgetMatch && metricsMatch && locationMatch && mapMarkersMatch
                && companyMatch && industryMatch && skillMatch && noticeMatch && salaryMatch
                && matrixMatch && designationMatch && departmentMatch && institutionMatch && courseMatch;

        System.out.println("========== Industry Filter + All Widgets Verification SUMMARY ==========");
        System.out.println("  Industry filter -> widget     : " + filterWidgetMatch);
        System.out.println("  Overview metrics (004)        : " + metricsMatch);
        System.out.println("  Location distribution (005)   : " + locationMatch);
        System.out.println("  Location map markers (005)    : " + mapMarkersMatch);
        System.out.println("  Company distribution (006)    : " + companyMatch);
        System.out.println("  Industry distribution (007)   : " + industryMatch);
        System.out.println("  Skill distribution (008)      : " + skillMatch);
        System.out.println("  Notice period (009)           : " + noticeMatch);
        System.out.println("  Salary distribution (010)     : " + salaryMatch);
        System.out.println("  Talent matrix (011)           : " + matrixMatch);
        System.out.println("  Designation distribution (012): " + designationMatch);
        System.out.println("  Department distribution (013) : " + departmentMatch);
        System.out.println("  Institution distribution (014): " + institutionMatch);
        System.out.println("  Course distribution (015)     : " + courseMatch);
        System.out.println("========== END | Match=" + allMatched + " ==========\n");
        return allMatched;
        } finally {
            endPostFilterVerificationContext();
        }
    }

    /**
     * Keyword-only search ({@code Java Developer}), apply Company filter (first 2 + last 2 after lazy-load),
     * verify filter chips match the Company widget, then run full UI-vs-API checks for overview metrics and
     * all distribution widgets (004–015) on the filtered results page.
     */
    public boolean verifyCompanyFilterReflectsInCompanyWidget() throws Exception {
        return verifyCompanyFilterReflectsInCompanyWidget(false);
    }

    /**
     * Same as {@link #verifyCompanyFilterReflectsInCompanyWidget()} but can skip the landing search when the
     * caller has already applied other filters on the current results page.
     */
    public boolean verifyCompanyFilterReflectsInCompanyWidget(boolean skipLandingSearch) throws Exception {
        final String keyword = "Java Developer";
        beginPostFilterVerificationContext();
        try {
        AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef = new AtomicReference<>();
        AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef = new AtomicReference<>();
        AtomicReference<List<LocationDistributionEntry>> locationApiRef = new AtomicReference<>();
        AtomicReference<List<CompanyDistributionEntry>> companyApiRef = new AtomicReference<>();
        AtomicReference<List<IndustryDistributionEntry>> industryApiRef = new AtomicReference<>();
        AtomicReference<List<SkillDistributionEntry>> skillsApiRef = new AtomicReference<>();
        AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef = new AtomicReference<>();
        AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef = new AtomicReference<>();
        AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef = new AtomicReference<>();
        AtomicReference<List<DesignationDistributionEntry>> designationApiRef = new AtomicReference<>();
        AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef = new AtomicReference<>();
        AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef = new AtomicReference<>();
        AtomicReference<List<CourseDistributionEntry>> courseApiRef = new AtomicReference<>();

        registerMetricsApiCollectors(ubaMetricsRef, overviewApiMetricsRef, keyword, null);
        registerLocationApiCollector(locationApiRef);
        registerCompanyApiCollector(companyApiRef);
        registerIndustryApiCollector(industryApiRef);
        registerSkillsApiCollector(skillsApiRef);
        registerNoticePeriodApiCollector(noticePeriodApiRef);
        registerSalaryDetailsApiCollector(salaryDetailsApiRef);
        registerTalentMatrixDetailsApiCollector(talentMatrixApiRef);
        registerRoleApiCollector(designationApiRef);
        registerFunctionalAreaApiCollector(departmentApiRef);
        registerCollegeApiCollector(institutionApiRef);
        registerCourseApiCollector(courseApiRef);

        System.out.println("\n========== Talent Pulse Company Filter + All Widgets Verification START ==========");
        System.out.println("Keyword: " + keyword);
        System.out.println("Skip landing search: " + skipLandingSearch);

        if (!skipLandingSearch) {
            fillKeywordsOnlyAndContinue(keyword);
            waitForTalentInsightsResultsPage();
            page.waitForURL(
                    url -> url.contains("/pulse/talent"),
                    new Page.WaitForURLOptions().setTimeout(60000));
            page.waitForTimeout(2000);
        } else {
            waitForTalentInsightsResultsPage();
            page.waitForURL(
                    url -> url.contains("/pulse/talent"),
                    new Page.WaitForURLOptions().setTimeout(60000));
            page.waitForTimeout(2000);
        }

        openCompanyFilterDropdown();
        List<String> firstTwo = selectFirstTwoCompanies();
        scrollCompanyDropdownToEnd();
        List<String> lastTwo = selectLastTwoCompanies();
        applyCompanyFilter();

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(3000);

        String currentUrl = page.url();
        System.out.println("Current URL (after company filter): " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        boolean filterWidgetMatch = verifyCompanyFilterSelectionMatchesWidget(firstTwo, lastTwo);
        boolean metricsMatch = verifyOverviewMetricsOnCurrentPage(
                ubaMetricsRef, overviewApiMetricsRef, keyword, null, currentUrl);
        boolean locationMatch = verifyLocationDistributionOnCurrentPage(locationApiRef, currentUrl);
        boolean mapMarkersMatch = verifyLocationMapMarkersMatchLocationApi();
        boolean companyMatch = verifyCompanyDistributionOnCurrentPage(companyApiRef, currentUrl);
        boolean industryMatch = verifyIndustryDistributionOnCurrentPage(industryApiRef, currentUrl);
        boolean skillMatch = verifySkillDistributionOnCurrentPage(skillsApiRef, currentUrl);
        boolean noticeMatch = verifyNoticePeriodDistributionOnCurrentPage(noticePeriodApiRef, currentUrl);
        boolean salaryMatch = verifySalaryDistributionOnCurrentPage(salaryDetailsApiRef, currentUrl);
        boolean matrixMatch = verifyTalentMatrixOnCurrentPage(talentMatrixApiRef, currentUrl);
        boolean designationMatch = verifyDesignationDistributionOnCurrentPage(designationApiRef, currentUrl);
        boolean departmentMatch = verifyDepartmentDistributionOnCurrentPage(departmentApiRef, currentUrl);
        boolean institutionMatch = verifyInstitutionDistributionOnCurrentPage(institutionApiRef, currentUrl);
        boolean courseMatch = verifyCourseDistributionOnCurrentPage(courseApiRef, currentUrl);

        boolean allMatched = filterWidgetMatch && metricsMatch && locationMatch && mapMarkersMatch
                && companyMatch && industryMatch && skillMatch && noticeMatch && salaryMatch
                && matrixMatch && designationMatch && departmentMatch && institutionMatch && courseMatch;

        System.out.println("========== Company Filter + All Widgets Verification SUMMARY ==========");
        System.out.println("  Company filter -> widget      : " + filterWidgetMatch);
        System.out.println("  Overview metrics (004)        : " + metricsMatch);
        System.out.println("  Location distribution (005)   : " + locationMatch);
        System.out.println("  Location map markers (005)    : " + mapMarkersMatch);
        System.out.println("  Company distribution (006)    : " + companyMatch);
        System.out.println("  Industry distribution (007)   : " + industryMatch);
        System.out.println("  Skill distribution (008)      : " + skillMatch);
        System.out.println("  Notice period (009)           : " + noticeMatch);
        System.out.println("  Salary distribution (010)     : " + salaryMatch);
        System.out.println("  Talent matrix (011)           : " + matrixMatch);
        System.out.println("  Designation distribution (012): " + designationMatch);
        System.out.println("  Department distribution (013) : " + departmentMatch);
        System.out.println("  Institution distribution (014): " + institutionMatch);
        System.out.println("  Course distribution (015)     : " + courseMatch);
        System.out.println("========== END | Match=" + allMatched + " ==========\n");
        return allMatched;
        } finally {
            endPostFilterVerificationContext();
        }
    }

    /** Opens the Location filter dropdown on the overview results page. */
    public void openLocationFilterDropdown() {
        generic.click(page, LOCATION_FILTER_WRAPPER + " > div");
        page.locator(LOCATION_FILTER_OPTIONS).first().waitFor();
    }

    /** Picks the first two location options and returns their {@code title} attributes. */
    public List<String> selectFirstTwoLocations() {
        return selectFirstTwoFilterOptions(LOCATION_FILTER_OPTIONS);
    }

    /** Scrolls the location dropdown list until lazy-loaded options stop growing. */
    public void scrollLocationDropdownToEnd() {
        scrollFilterListToEnd(LOCATION_FILTER_LIST);
    }

    /** Picks the last two location options after scrolling and returns their {@code title} attributes. */
    public List<String> selectLastTwoLocations() {
        return selectLastTwoFilterOptions(LOCATION_FILTER_OPTIONS);
    }

    /** Applies the Location filter (closes dropdown; page reloads with new searchId in URL). */
    public void applyLocationFilter() {
        String urlBefore = page.url();
        generic.click(page, LOCATION_FILTER_APPLY_BTN);
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
    }

    /** Reads city names from the Location distribution widget after a filter is applied. */
    public List<String> getLocationWidgetNames() {
        return readFilterWidgetNames("xpath=" + LOCATION_WIDGET_FILTER_NAMES);
    }

    /** Opens the Industry filter dropdown on the overview results page. */
    public void openIndustryFilterDropdown() {
        generic.click(page, INDUSTRY_FILTER_WRAPPER + " > div");
        page.locator(INDUSTRY_FILTER_OPTIONS).first().waitFor();
    }

    /** Picks the first two industry options and returns their {@code title} attributes. */
    public List<String> selectFirstTwoIndustries() {
        return selectFirstTwoFilterOptions(INDUSTRY_FILTER_OPTIONS);
    }

    /** Scrolls the industry dropdown list until lazy-loaded options stop growing. */
    public void scrollIndustryDropdownToEnd() {
        scrollFilterListToEnd(INDUSTRY_FILTER_LIST);
    }

    /** Picks the last two industry options after scrolling and returns their {@code title} attributes. */
    public List<String> selectLastTwoIndustries() {
        return selectLastTwoFilterOptions(INDUSTRY_FILTER_OPTIONS);
    }

    /** Applies the Industry filter (closes dropdown; page reloads with new searchId in URL). */
    public void applyIndustryFilter() {
        String urlBefore = page.url();
        generic.click(page, INDUSTRY_FILTER_APPLY_BTN);
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
    }

    /** Reads industry names from the Industry distribution widget after a filter is applied. */
    public List<String> getIndustryWidgetNames() {
        return readFilterWidgetNames("xpath=" + INDUSTRY_WIDGET_FILTER_NAMES);
    }

    /** Opens the Company filter dropdown on the overview results page. */
    public void openCompanyFilterDropdown() {
        generic.click(page, COMPANY_FILTER_WRAPPER + " > div");
        page.locator(COMPANY_FILTER_OPTIONS).first().waitFor();
    }

    /** Picks the first two company options and returns their {@code title} attributes. */
    public List<String> selectFirstTwoCompanies() {
        return selectFirstTwoFilterOptions(COMPANY_FILTER_OPTIONS);
    }

    /** Scrolls the company dropdown list until lazy-loaded options stop growing. */
    public void scrollCompanyDropdownToEnd() {
        scrollFilterListToEnd(COMPANY_FILTER_LIST);
    }

    /** Picks the last two company options after scrolling and returns their {@code title} attributes. */
    public List<String> selectLastTwoCompanies() {
        return selectLastTwoFilterOptions(COMPANY_FILTER_OPTIONS);
    }

    /** Applies the Company filter (closes dropdown; page reloads with new searchId in URL). */
    public void applyCompanyFilter() {
        String urlBefore = page.url();
        generic.click(page, COMPANY_FILTER_APPLY_BTN);
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
    }

    /** Reads company names from the Company distribution widget after a filter is applied. */
    public List<String> getCompanyWidgetNames() {
        return readFilterWidgetNames("xpath=" + COMPANY_WIDGET_FILTER_NAMES);
    }

    /** Lands on Talent Pulse overview results with a keyword-only search. */
    public void landOnOverviewResultsWithKeyword(String keyword) throws Exception {
        fillKeywordsOnlyAndContinue(keyword);
        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));
        page.waitForTimeout(2000);
    }

    /** Opens the Experience filter panel on the results page (chip click + wait for min/max lists). */
    public void openExperienceFilterDropdown() {
        generic.click(page, "//div[@id='experienceFilter']//span");
        page.locator(EXPERIENCE_FILTER_WRAPPER + " " + RANGE_FILTER_MIN_FIELD).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(10000));
        page.waitForTimeout(300);
    }

    /**
     * Opens Experience, clicks {@code 3 years} in the min list and {@code 7 years} in the max list,
     * then applies the filter (same UI pattern as {@code TalentViewPage#searchOnExperienceFilter}).
     */
    public void applyExperienceFilterOnResultsPage(String minExperience, String maxExperience) {
        String minLabel = normalizeExperienceYearsLabel(minExperience);
        String maxLabel = normalizeExperienceYearsLabel(maxExperience);

        openExperienceFilterDropdown();
        clickExperienceListOption(true, minLabel);
        clickExperienceListOption(false, maxLabel);
        clickExperienceFilterApplyButton();
        System.out.println("Applied Experience filter: min=" + minLabel + " max=" + maxLabel);
    }

    /** Opens the CTC filter on the results page top strip. */
    public void openCtcFilterDropdown() {
        openTopStripFilterDropdown(CTC_FILTER_WRAPPER);
    }

    /** Sets min/max absolute CTC on the open CTC filter panel and applies it. */
    public void applyCtcFilterOnResultsPage(String minCtc, String maxCtc) {
        openCtcFilterDropdown();
        selectRangeFilterMinMax(minCtc, maxCtc);
        applyOpenTopStripRangeFilter(CTC_FILTER_WRAPPER);
        System.out.println("Applied CTC filter: min=" + minCtc + " max=" + maxCtc);
    }

    /** Opens the More Filters modal on the results page. */
    public void openMoreFiltersModal() {
        generic.click(page, MORE_FILTERS_BADGE);
        page.locator(MORE_FILTERS_MODAL).waitFor();
        page.locator(MORE_FILTERS_MODAL + " ul.rec-list li.option").first().waitFor();
    }

    /**
     * Applies Department, Current designation, Institute, and Course selections from the More Filters modal.
     */
    public void applyMoreFiltersOnResultsPage(
            String department,
            String designation,
            String institute,
            String course) {
        openMoreFiltersModal();
        selectMoreFiltersModalOption("Department", department);
        selectMoreFiltersModalOption("Current designation", designation);
        selectMoreFiltersModalOption("Institute", institute);
        selectMoreFiltersModalOption("Course", course);
        applyMoreFiltersModal();
        System.out.println("Applied More Filters -> department=" + department
                + ", designation=" + designation + ", institute=" + institute + ", course=" + course);
    }

    /** Applies the More Filters modal (page reloads with new searchId in URL). */
    public void applyMoreFiltersModal() {
        String urlBefore = page.url();
        generic.click(page, MORE_FILTERS_APPLY_BTN);
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(2000);
    }

    /** Clears all applied top-strip and modal filters on the results page. */
    public void clickResetFilters() {
        String urlBefore = page.url();
        page.locator("xpath=" + RESET_FILTERS_BUTTON).first().click();
        page.waitForURL(u -> !u.equals(urlBefore));
        page.waitForLoadState();
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(2000);
        System.out.println("Reset Filters clicked; URL now: " + page.url());
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #company-widget},
     * and compares UI company rows with {@code talent/company?searchId=} API ({@code label}/{@code value}/{@code percentage}).
     */
    public boolean verifyCompanyDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<CompanyDistributionEntry>> companyApiRef = new AtomicReference<>();
        registerCompanyApiCollector(companyApiRef);

        System.out.println("\n========== Talent Pulse Company Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyCompanyDistributionOnCurrentPage(companyApiRef, currentUrl);
    }

    /** Listens for {@code talent/company?searchId=} API and stores parsed company rows. */
    public void registerCompanyApiCollector(AtomicReference<List<CompanyDistributionEntry>> companyApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isCompanySearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Company API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureCompanyApiResponse(response.text(), url, companyApiRef);
            } catch (Exception e) {
                System.out.println("Company API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureCompanyApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<CompanyDistributionEntry>> companyApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<CompanyDistributionEntry> parsed = parseCompanyDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::companyEntryHasRequiredApiFields)) {
                companyApiRef.set(parsed);
                System.out.println("Company API captured from: " + requestUrl);
                System.out.println("Company API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Company API parsed but missing fields on some rows: " + parsed);
                System.out.println("Company API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse company API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isCompanySearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains("company/demand") || lower.contains("company/supply")) {
            return false;
        }
        if (lower.contains(TALENT_COMPANY_API)) {
            return true;
        }
        // e.g. .../dp-tp-insights/company?searchId= (without talent segment in path)
        return lower.contains("/company?") || lower.contains("/company&");
    }

    /** Parses {@code talent/company?searchId=} response ({@code id}, {@code label}, {@code value}, {@code percentage}). */
    private List<CompanyDistributionEntry> parseCompanyDistributionFromApi(JsonNode root) {
        List<CompanyDistributionEntry> parsed = new ArrayList<>();
        collectCompanyEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::companyEntryHasRequiredApiFields)) {
            return selectBestCompanyRows(parsed);
        }
        collectCompanyEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::companyEntryHasRequiredApiFields)) {
            return selectBestCompanyRows(parsed);
        }
        List<CompanyDistributionEntry> parallel = new ArrayList<>();
        collectCompanyEntriesFromParallelArrays(root, parallel);
        if (!parallel.isEmpty()) {
            return selectBestCompanyRows(parallel);
        }
        List<CompanyDistributionEntry> best = new ArrayList<>();
        findBestCompanyArrayInTree(root, best);
        return selectBestCompanyRows(best);
    }

    /** Prefer arrays under keys such as {@code companies}, {@code data}, {@code companyDistribution}. */
    private void collectCompanyEntriesFromNamedArrays(JsonNode root, List<CompanyDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{"companies", "company", "companyDistribution", "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectCompanyEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry -> collectCompanyEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectCompanyEntriesFromArray(root, out);
        }
    }

    private List<CompanyDistributionEntry> selectBestCompanyRows(List<CompanyDistributionEntry> rows) {
        List<CompanyDistributionEntry> complete = rows.stream()
                .filter(this::companyEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectCompanyEntriesFromNode(JsonNode node, List<CompanyDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectCompanyEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            CompanyDistributionEntry row = parseCompanyEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectCompanyEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectCompanyEntriesFromArray(JsonNode array, List<CompanyDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            CompanyDistributionEntry row = parseCompanyEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void collectCompanyEntriesFromParallelArrays(JsonNode node, List<CompanyDistributionEntry> out) {
        if (node == null || !node.isObject()) {
            return;
        }
        JsonNode labels = findFirstArrayChild(node, "label", "labels", "companies", "company", "names");
        JsonNode values = findFirstArrayChild(node, "value", "values", "count", "counts", "candidates");
        JsonNode percents = findFirstArrayChild(node, "percentage", "percentages", "perc", "percs", "percent");
        if (labels == null || values == null || percents == null) {
            return;
        }
        int size = labels.size();
        for (int i = 0; i < size; i++) {
            String company = labels.get(i).asText().trim();
            String value = i < values.size() ? jsonNodeToPlainText(values.get(i)) : "";
            String percent = i < percents.size() ? jsonNodeToPlainText(percents.get(i)) : "";
            if (!company.isEmpty()) {
                out.add(new CompanyDistributionEntry(company, value, formatApiPercentage(percent)));
            }
        }
    }

    private void findBestCompanyArrayInTree(JsonNode node, List<CompanyDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<CompanyDistributionEntry> candidate = new ArrayList<>();
            collectCompanyEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::companyEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::companyEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestCompanyArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestCompanyArrayInTree(entry.getValue(), best));
        }
    }

    private CompanyDistributionEntry parseCompanyEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "company", "name", "companyName", "locationName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        String percent = firstJsonFieldTextIgnoreCase(item, "percentage");
        if (isBlank(percent)) {
            percent = firstJsonFieldText(item, "perc", "percent", "share", "pct");
        }
        if (isBlank(label)) {
            return null;
        }
        return new CompanyDistributionEntry(label, value, formatApiPercentage(percent));
    }

    private boolean companyEntryHasRequiredApiFields(CompanyDistributionEntry api) {
        return api != null && !isBlank(api.companyName) && !isBlank(api.value) && !isBlank(api.percentage);
    }

    private List<CompanyDistributionEntry> waitForCompanyApiDistribution(
            AtomicReference<List<CompanyDistributionEntry>> companyApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<CompanyDistributionEntry> snap = companyApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return companyApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureCompany(
            AtomicReference<List<CompanyDistributionEntry>> companyApiRef) {
        companyApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for company API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToCompanyWidget();
    }

    public void scrollToCompanyWidget() {
        Locator widget = page.locator(companyWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(companyWidgetRowName).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to company widget (#company-widget).");
    }

    /** Reads company name, value, and percentage from {@code #company-widget}. */
    public List<CompanyDistributionEntry> captureUiCompanyDistribution() {
        scrollToCompanyWidget();

        Locator nameLocators = page.locator(companyWidgetRowName);
        Locator valueLocators = page.locator(companyWidgetValue);
        Locator percentLocators = page.locator(companyWidgetPercentage);

        int nameCount = nameLocators.count();
        int valueCount = valueLocators.count();
        int percentCount = percentLocators.count();
        int rowCount = Math.min(nameCount, Math.min(valueCount, percentCount));

        if (nameCount != valueCount || nameCount != percentCount) {
            System.out.println("WARNING: Company widget row counts differ — names="
                    + nameCount + ", values=" + valueCount + ", percentages=" + percentCount);
        }

        List<CompanyDistributionEntry> entries = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            String company = nameLocators.nth(i).innerText().trim();
            String value = valueLocators.nth(i).innerText().trim();
            String percent = percentLocators.nth(i).innerText().trim();
            entries.add(new CompanyDistributionEntry(company, value, percent));
        }
        System.out.println("UI company distribution (" + entries.size() + " companies): " + entries);
        return entries;
    }

    public boolean compareCompanyDistribution(
            List<CompanyDistributionEntry> uiCompanies,
            List<CompanyDistributionEntry> apiCompanies,
            String currentUrl) {
        printCompanyDistributionComparison(uiCompanies, apiCompanies, currentUrl);

        if (uiCompanies.isEmpty()) {
            System.out.println("FAIL -> UI company distribution is empty.");
            return false;
        }
        if (apiCompanies.isEmpty()) {
            System.out.println("FAIL -> Company API distribution is empty.");
            return false;
        }
        if (uiCompanies.size() != apiCompanies.size()) {
            System.out.println("WARNING: Company count differs UI=" + uiCompanies.size()
                    + " API=" + apiCompanies.size());
        }

        Map<String, CompanyDistributionEntry> apiByCompany = new LinkedHashMap<>();
        for (CompanyDistributionEntry apiEntry : apiCompanies) {
            apiByCompany.put(normalizeCompanyName(apiEntry.companyName), apiEntry);
        }

        boolean allMatched = true;
        for (CompanyDistributionEntry uiEntry : uiCompanies) {
            String key = normalizeCompanyName(uiEntry.companyName);
            CompanyDistributionEntry apiEntry = apiByCompany.get(key);
            boolean rowMatch = apiEntry != null && companyEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.companyName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (CompanyDistributionEntry apiEntry : apiCompanies) {
            String key = normalizeCompanyName(apiEntry.companyName);
            boolean foundInUi = uiCompanies.stream()
                    .anyMatch(ui -> normalizeCompanyName(ui.companyName).equals(key));
            if (!foundInUi) {
                System.out.println("FAIL -> API company missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiCompanies.size() == apiCompanies.size();
    }

    private void printCompanyDistributionComparison(
            List<CompanyDistributionEntry> uiCompanies,
            List<CompanyDistributionEntry> apiCompanies,
            String currentUrl) {
        System.out.println("\n----- Company Distribution Comparison (UI vs API) -----");
        System.out.println(String.format("%-24s | %-10s | %-10s | %-10s | %-10s | %s",
                "Company", "UI Value", "API Value", "UI %", "API %", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------");

        Map<String, CompanyDistributionEntry> apiByCompany = new LinkedHashMap<>();
        for (CompanyDistributionEntry apiEntry : apiCompanies) {
            apiByCompany.put(normalizeCompanyName(apiEntry.companyName), apiEntry);
        }

        for (CompanyDistributionEntry uiEntry : uiCompanies) {
            CompanyDistributionEntry apiEntry = apiByCompany.get(normalizeCompanyName(uiEntry.companyName));
            boolean match = apiEntry != null && companyEntryMatches(uiEntry, apiEntry);
            System.out.println(String.format("%-24s | %-10s | %-10s | %-10s | %-10s | %s",
                    uiEntry.companyName,
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "(missing)",
                    safeDisplay(uiEntry.percentage),
                    apiEntry != null ? safeDisplay(apiEntry.percentage) : "(missing)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("----------------------------------------------------------------------------------\n");
    }

    private boolean companyEntryMatches(CompanyDistributionEntry ui, CompanyDistributionEntry api) {
        if (!companyEntryHasRequiredApiFields(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.value, api.value)
                && metricValuesMatchFemalePercent(ui.percentage, api.percentage);
    }

    private String normalizeCompanyName(String company) {
        if (company == null) {
            return "";
        }
        return company.trim().toLowerCase();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #farea-card-heading},
     * and compares UI department rows with {@code talent/functionalArea?searchId=} API.
     */
    public boolean verifyDepartmentDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef = new AtomicReference<>();
        registerFunctionalAreaApiCollector(departmentApiRef);

        System.out.println("\n========== Talent Pulse Department Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyDepartmentDistributionOnCurrentPage(departmentApiRef, currentUrl);
    }

    /** Listens for {@code talent/functionalArea?searchId=} API and stores parsed department rows. */
    public void registerFunctionalAreaApiCollector(
            AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isFunctionalAreaSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("functionalArea API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureFunctionalAreaApiResponse(response.text(), url, departmentApiRef);
            } catch (Exception e) {
                System.out.println("functionalArea API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureFunctionalAreaApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<DepartmentDistributionEntry> parsed = parseDepartmentDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::departmentEntryHasRequiredApiFields)) {
                departmentApiRef.set(parsed);
                System.out.println("functionalArea API captured from: " + requestUrl);
                System.out.println("functionalArea API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("functionalArea API parsed but missing fields on some rows: " + parsed);
                System.out.println("functionalArea API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse functionalArea API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isFunctionalAreaSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains(TALENT_FUNCTIONAL_AREA_API)) {
            return true;
        }
        return lower.contains("functionalarea?") || lower.contains("functionalarea&");
    }

    private List<DepartmentDistributionEntry> parseDepartmentDistributionFromApi(JsonNode root) {
        List<DepartmentDistributionEntry> parsed = new ArrayList<>();
        collectDepartmentEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::departmentEntryHasRequiredApiFields)) {
            return selectBestDepartmentRows(parsed);
        }
        collectDepartmentEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::departmentEntryHasRequiredApiFields)) {
            return selectBestDepartmentRows(parsed);
        }
        List<DepartmentDistributionEntry> parallel = new ArrayList<>();
        collectDepartmentEntriesFromParallelArrays(root, parallel);
        if (!parallel.isEmpty()) {
            return selectBestDepartmentRows(parallel);
        }
        List<DepartmentDistributionEntry> best = new ArrayList<>();
        findBestDepartmentArrayInTree(root, best);
        return selectBestDepartmentRows(best);
    }

    private void collectDepartmentEntriesFromNamedArrays(JsonNode root, List<DepartmentDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{
                    "functionalAreas", "functionalArea", "farea", "fareas", "departments", "department",
                    "departmentDistribution", "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectDepartmentEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry ->
                    collectDepartmentEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectDepartmentEntriesFromArray(root, out);
        }
    }

    private List<DepartmentDistributionEntry> selectBestDepartmentRows(
            List<DepartmentDistributionEntry> rows) {
        List<DepartmentDistributionEntry> complete = rows.stream()
                .filter(this::departmentEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectDepartmentEntriesFromNode(JsonNode node, List<DepartmentDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectDepartmentEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            DepartmentDistributionEntry row = parseDepartmentEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectDepartmentEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectDepartmentEntriesFromArray(JsonNode array, List<DepartmentDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            DepartmentDistributionEntry row = parseDepartmentEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void collectDepartmentEntriesFromParallelArrays(
            JsonNode node, List<DepartmentDistributionEntry> out) {
        if (node == null || !node.isObject()) {
            return;
        }
        JsonNode labels = findFirstArrayChild(node, "label", "labels", "farea", "fareas", "departments", "names");
        JsonNode values = findFirstArrayChild(node, "value", "values", "count", "counts", "candidates");
        JsonNode percents = findFirstArrayChild(node, "percentage", "percentages", "perc", "percs", "percent");
        if (labels == null || values == null || percents == null) {
            return;
        }
        int size = labels.size();
        for (int i = 0; i < size; i++) {
            String department = labels.get(i).asText().trim();
            String value = i < values.size() ? jsonNodeToPlainText(values.get(i)) : "";
            String percent = i < percents.size() ? jsonNodeToPlainText(percents.get(i)) : "";
            if (!department.isEmpty()) {
                out.add(new DepartmentDistributionEntry(department, value, formatApiPercentage(percent)));
            }
        }
    }

    private void findBestDepartmentArrayInTree(JsonNode node, List<DepartmentDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<DepartmentDistributionEntry> candidate = new ArrayList<>();
            collectDepartmentEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::departmentEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::departmentEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestDepartmentArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestDepartmentArrayInTree(entry.getValue(), best));
        }
    }

    private DepartmentDistributionEntry parseDepartmentEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "department", "farea", "functionalArea", "name", "departmentName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        String percent = firstJsonFieldTextIgnoreCase(item, "percentage");
        if (isBlank(percent)) {
            percent = firstJsonFieldText(item, "perc", "percent", "share", "pct");
        }
        if (isBlank(label)) {
            return null;
        }
        return new DepartmentDistributionEntry(label, value, formatApiPercentage(percent));
    }

    private boolean departmentEntryHasRequiredApiFields(DepartmentDistributionEntry api) {
        return api != null && !isBlank(api.departmentName) && !isBlank(api.value) && !isBlank(api.percentage);
    }

    private List<DepartmentDistributionEntry> waitForDepartmentApiDistribution(
            AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<DepartmentDistributionEntry> snap = departmentApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return departmentApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureDepartment(
            AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef) {
        departmentApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for functionalArea API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToDepartmentWidget();
    }

    public void scrollToDepartmentWidget() {
        Locator heading = page.locator(departmentCardHeading);
        heading.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        heading.scrollIntoViewIfNeeded();
        Locator widget = page.locator(departmentWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.locator(departmentDistributionRow).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to department widget (#farea-widget / #farea-card-heading).");
    }

    /** Reads department name, candidate count, and % from {@code #farea-widget} rows. */
    public List<DepartmentDistributionEntry> captureUiDepartmentDistribution() {
        scrollToDepartmentWidget();

        Locator rows = page.locator(departmentDistributionRow);
        int rowCount = rows.count();
        List<DepartmentDistributionEntry> entries = new ArrayList<>();

        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);
            String departmentName = readDepartmentNameFromRow(row);
            String valueRaw = readLocatorTextIfPresent(row.locator(departmentRowCount));
            String value = extractCandidateCountFromTooltip(valueRaw.replaceAll("\\s+", " "));
            if (isBlank(value) && !isBlank(valueRaw)) {
                value = normalizeCandidateCountToken(valueRaw);
            }
            String percentage = normalizeUiPercentage(readLocatorTextIfPresent(row.locator(departmentRowPercent)));

            if (!isBlank(departmentName)) {
                entries.add(new DepartmentDistributionEntry(departmentName, value, percentage));
            }
        }
        System.out.println("UI department distribution (" + entries.size() + " departments): " + entries);
        return entries;
    }

    private String readDepartmentNameFromRow(Locator row) {
        Locator nameSpan = row.locator(departmentRowName);
        if (nameSpan.count() > 0) {
            return readTitleOrText(nameSpan.first());
        }
        return "";
    }

    public boolean compareDepartmentDistribution(
            List<DepartmentDistributionEntry> uiDepartments,
            List<DepartmentDistributionEntry> apiDepartments,
            String currentUrl) {
        printDepartmentDistributionComparison(uiDepartments, apiDepartments, currentUrl);

        if (uiDepartments.isEmpty()) {
            System.out.println("FAIL -> UI department distribution is empty.");
            return false;
        }
        if (apiDepartments.isEmpty()) {
            System.out.println("FAIL -> functionalArea API distribution is empty.");
            return false;
        }
        if (uiDepartments.size() != apiDepartments.size()) {
            System.out.println("WARNING: Department count differs UI=" + uiDepartments.size()
                    + " API=" + apiDepartments.size());
        }

        Map<String, DepartmentDistributionEntry> apiByDepartment = buildDepartmentApiLookup(apiDepartments);

        boolean allMatched = true;
        for (DepartmentDistributionEntry uiEntry : uiDepartments) {
            DepartmentDistributionEntry apiEntry = findApiDepartmentEntry(uiEntry, apiByDepartment);
            boolean rowMatch = apiEntry != null && departmentEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.departmentName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (DepartmentDistributionEntry apiEntry : apiDepartments) {
            boolean foundInUi = uiDepartments.stream()
                    .anyMatch(ui -> departmentsMatchByName(ui.departmentName, apiEntry.departmentName));
            if (!foundInUi) {
                System.out.println("FAIL -> API department missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiDepartments.size() == apiDepartments.size();
    }

    private Map<String, DepartmentDistributionEntry> buildDepartmentApiLookup(
            List<DepartmentDistributionEntry> apiDepartments) {
        Map<String, DepartmentDistributionEntry> apiByDepartment = new LinkedHashMap<>();
        for (DepartmentDistributionEntry apiEntry : apiDepartments) {
            apiByDepartment.put(normalizeDepartmentName(apiEntry.departmentName), apiEntry);
        }
        return apiByDepartment;
    }

    private DepartmentDistributionEntry findApiDepartmentEntry(
            DepartmentDistributionEntry uiEntry,
            Map<String, DepartmentDistributionEntry> apiByDepartment) {
        if (uiEntry == null) {
            return null;
        }
        DepartmentDistributionEntry exact =
                apiByDepartment.get(normalizeDepartmentName(uiEntry.departmentName));
        if (exact != null) {
            return exact;
        }
        for (DepartmentDistributionEntry apiEntry : apiByDepartment.values()) {
            if (departmentsMatchByName(uiEntry.departmentName, apiEntry.departmentName)) {
                return apiEntry;
            }
        }
        return null;
    }

    private boolean departmentsMatchByName(String uiName, String apiName) {
        String ui = normalizeDepartmentName(uiName);
        String api = normalizeDepartmentName(apiName);
        return ui.equals(api) || api.startsWith(ui) || ui.startsWith(api);
    }

    private void printDepartmentDistributionComparison(
            List<DepartmentDistributionEntry> uiDepartments,
            List<DepartmentDistributionEntry> apiDepartments,
            String currentUrl) {
        System.out.println("\n----- Department Distribution Comparison (UI vs functionalArea API) -----");
        System.out.println(String.format("%-36s | %-10s | %-10s | %-8s | %-8s | %s",
                "Department", "UI Value", "API Value", "UI %", "API %", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------------");

        Map<String, DepartmentDistributionEntry> apiByDepartment = buildDepartmentApiLookup(apiDepartments);

        for (DepartmentDistributionEntry uiEntry : uiDepartments) {
            DepartmentDistributionEntry apiEntry = findApiDepartmentEntry(uiEntry, apiByDepartment);
            boolean match = apiEntry != null && departmentEntryMatches(uiEntry, apiEntry);
            System.out.println(String.format("%-36s | %-10s | %-10s | %-8s | %-8s | %s",
                    truncateForTable(uiEntry.departmentName, 36),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "(missing)",
                    safeDisplay(uiEntry.percentage),
                    apiEntry != null ? safeDisplay(apiEntry.percentage) : "(missing)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("--------------------------------------------------------------------------------------------------------\n");
    }

    private boolean departmentEntryMatches(DepartmentDistributionEntry ui, DepartmentDistributionEntry api) {
        if (!departmentEntryHasRequiredApiFields(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.value, api.value)
                && metricValuesMatchFemalePercent(ui.percentage, api.percentage);
    }

    private String normalizeDepartmentName(String department) {
        if (department == null) {
            return "";
        }
        return department.trim().toLowerCase();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #institute-widget},
     * and compares UI institute tiles with {@code talent/college?searchId=} API.
     */
    public boolean verifyInstitutionDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef = new AtomicReference<>();
        registerCollegeApiCollector(institutionApiRef);

        System.out.println("\n========== Talent Pulse Institution Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyInstitutionDistributionOnCurrentPage(institutionApiRef, currentUrl);
    }

    /** Listens for {@code talent/college?searchId=} API and stores parsed institute rows. */
    public void registerCollegeApiCollector(AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isCollegeSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("college API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureCollegeApiResponse(response.text(), url, institutionApiRef);
            } catch (Exception e) {
                System.out.println("college API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureCollegeApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<InstitutionDistributionEntry> parsed = parseInstitutionDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::institutionEntryHasRequiredApiFields)) {
                institutionApiRef.set(parsed);
                System.out.println("college API captured from: " + requestUrl);
                System.out.println("college API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("college API parsed but missing fields on some rows: " + parsed);
                System.out.println("college API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse college API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isCollegeSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains(TALENT_COLLEGE_API)) {
            return true;
        }
        return lower.contains("/college?") || lower.contains("/college&");
    }

    private List<InstitutionDistributionEntry> parseInstitutionDistributionFromApi(JsonNode root) {
        List<InstitutionDistributionEntry> parsed = new ArrayList<>();
        collectInstitutionEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::institutionEntryHasRequiredApiFields)) {
            return selectBestInstitutionRows(parsed);
        }
        collectInstitutionEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::institutionEntryHasRequiredApiFields)) {
            return selectBestInstitutionRows(parsed);
        }
        List<InstitutionDistributionEntry> best = new ArrayList<>();
        findBestInstitutionArrayInTree(root, best);
        return selectBestInstitutionRows(best);
    }

    private void collectInstitutionEntriesFromNamedArrays(JsonNode root, List<InstitutionDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{
                    "colleges", "college", "institutes", "institute", "institutions", "institution",
                    "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectInstitutionEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry ->
                    collectInstitutionEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectInstitutionEntriesFromArray(root, out);
        }
    }

    private List<InstitutionDistributionEntry> selectBestInstitutionRows(
            List<InstitutionDistributionEntry> rows) {
        List<InstitutionDistributionEntry> complete = rows.stream()
                .filter(this::institutionEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectInstitutionEntriesFromNode(JsonNode node, List<InstitutionDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectInstitutionEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            InstitutionDistributionEntry row = parseInstitutionEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectInstitutionEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectInstitutionEntriesFromArray(JsonNode array, List<InstitutionDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            InstitutionDistributionEntry row = parseInstitutionEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void findBestInstitutionArrayInTree(JsonNode node, List<InstitutionDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<InstitutionDistributionEntry> candidate = new ArrayList<>();
            collectInstitutionEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::institutionEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::institutionEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestInstitutionArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestInstitutionArrayInTree(entry.getValue(), best));
        }
    }

    private InstitutionDistributionEntry parseInstitutionEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String college = firstJsonFieldTextIgnoreCase(item, "college");
        if (isBlank(college)) {
            college = firstJsonFieldText(item, "label", "institute", "institution", "name", "collegeName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        String medianSalary = firstJsonFieldTextIgnoreCase(item,
                "Median Salary", "medianSalary", "median_salary", "medianCTC", "medianCtc", "Median", "ctc");
        String expectedCtc = firstJsonFieldTextIgnoreCase(item,
                "Expected CTC", "expectedCtc", "expectedCTC", "expCtc", "expectedSalary", "Expected Salary");
        String hikePercent = firstJsonFieldTextIgnoreCase(item,
                "hike", "expectedHike", "expected_hike", "expectedHikePercent");
        if (isBlank(college)) {
            return null;
        }
        return new InstitutionDistributionEntry(college, value, medianSalary, expectedCtc, hikePercent);
    }

    private boolean institutionEntryHasRequiredApiFields(InstitutionDistributionEntry api) {
        if (api == null || isBlank(api.collegeName) || isBlank(api.value)) {
            return false;
        }
        if (isMedianCtcUnavailable(api.medianSalary)) {
            return true;
        }
        return !isBlank(api.hikePercent);
    }

    private List<InstitutionDistributionEntry> waitForInstitutionApiDistribution(
            AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<InstitutionDistributionEntry> snap = institutionApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return institutionApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureInstitution(
            AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef) {
        institutionApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for college API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToInstituteWidget();
    }

    public void scrollToInstituteWidget() {
        Locator widget = page.locator(instituteWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(instituteWidgetName).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to institute widget (#institute-widget).");
    }

    /**
     * Reads institute tiles: {@code div.name} + {@code div.content} (candidate count, median CTC, expected CTC).
     */
    public List<InstitutionDistributionEntry> captureUiInstitutionDistribution() {
        scrollToInstituteWidget();

        List<InstitutionDistributionEntry> entries = new ArrayList<>();
        Locator tiles = page.locator(instituteTile);
        int tileCount = tiles.count();

        if (tileCount > 0) {
            for (int i = 0; i < tileCount; i++) {
                Locator tile = tiles.nth(i);
                String collegeName = readInstituteNameFromTile(tile);
                InstitutionDistributionEntry metrics = parseInstituteContentFromTile(tile);
                if (!isBlank(collegeName)) {
                    entries.add(new InstitutionDistributionEntry(
                            collegeName, metrics.value, metrics.medianSalary, metrics.expectedCtc, ""));
                }
            }
        } else {
            Locator names = page.locator(instituteWidgetName);
            Locator contents = page.locator(instituteWidgetContent);
            int rowCount = Math.min(names.count(), contents.count());
            if (names.count() != contents.count()) {
                System.out.println("WARNING: Institute name/content counts differ — names="
                        + names.count() + ", contents=" + contents.count());
            }
            for (int i = 0; i < rowCount; i++) {
                String collegeName = readTitleOrText(names.nth(i));
                InstitutionDistributionEntry metrics =
                        parseInstituteContentText(contents.nth(i).innerText().trim(), null);
                if (!isBlank(collegeName)) {
                    entries.add(new InstitutionDistributionEntry(
                            collegeName, metrics.value, metrics.medianSalary, metrics.expectedCtc, ""));
                }
            }
        }

        System.out.println("UI institution distribution (" + entries.size() + " institutes): " + entries);
        return entries;
    }

    private String readInstituteNameFromTile(Locator tile) {
        Locator nameDiv = tile.locator(instituteTileNameRel);
        if (nameDiv.count() > 0) {
            return readTitleOrText(nameDiv.first());
        }
        return "";
    }

    private InstitutionDistributionEntry parseInstituteContentFromTile(Locator tile) {
        String contentText = readLocatorTextIfPresent(tile.locator(instituteTileContentRel));
        List<String> ctcFromParagraphs = readInstituteCtcValuesFromTile(tile);
        InstitutionDistributionEntry parsed = parseInstituteContentText(contentText, ctcFromParagraphs);

        String value = parsed.value;
        String fromTile = readInstituteCandidateCountFromTile(tile);
        if (!isBlank(fromTile)) {
            value = fromTile;
        }
        return new InstitutionDistributionEntry("", value, parsed.medianSalary, parsed.expectedCtc, "");
    }

    /** Reads institute tile count from {@code p.value} lines that are not CTC ({@code L}) amounts. */
    private String readInstituteCandidateCountFromTile(Locator tile) {
        String fromCandidatesLabel = readLocatorTextIfPresent(tile.locator(instituteTileCandidateCountRel));
        if (!isBlank(fromCandidatesLabel)) {
            String fromTooltip = extractCandidateCountFromTooltip(fromCandidatesLabel.replaceAll("\\s+", " ").trim());
            if (!isBlank(fromTooltip)) {
                return fromTooltip;
            }
            String fromToken = normalizeCandidateCountToken(fromCandidatesLabel);
            if (!isBlank(fromToken)) {
                return fromToken;
            }
        }
        Locator valuePs = tile.locator("xpath=.//p[contains(@class,'value')]");
        for (int i = 0; i < valuePs.count(); i++) {
            String text = valuePs.nth(i).innerText().trim();
            if (isBlank(text) || text.toUpperCase().contains("L")) {
                continue;
            }
            if (text.matches("(?i)[\\d,.]+K?")) {
                return normalizeCandidateCountToken(text);
            }
        }
        return "";
    }

    private String extractInstituteCandidateCountFromText(String normalized) {
        Matcher explicit = Pattern.compile("(?i)([\\d,.]+)\\s*K?\\s*candidates?").matcher(normalized);
        if (explicit.find()) {
            String fragment = normalized.substring(explicit.start(), explicit.end());
            String fromTooltip = extractCandidateCountFromTooltip(fragment);
            if (!isBlank(fromTooltip)) {
                return fromTooltip;
            }
            return normalizeCandidateCountToken(fragment);
        }
        Matcher kCount = Pattern.compile("(?i)\\b([\\d.]+)K\\b").matcher(normalized);
        if (kCount.find()) {
            return kCount.group(1) + "K";
        }
        return "";
    }

    /** Preserves {@code K} abbreviation for downstream count matching ({@code 26K} → {@code 26K}, not {@code 26}). */
    private String normalizeCandidateCountToken(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String trimmed = raw.replaceAll("\\s+", "").trim();
        Matcher kSuffix = Pattern.compile("(?i)^([\\d.]+)K$").matcher(trimmed);
        if (kSuffix.matches()) {
            return kSuffix.group(1) + "K";
        }
        Matcher kInline = Pattern.compile("(?i)([\\d.]+)K").matcher(trimmed);
        if (kInline.find()) {
            return kInline.group(1) + "K";
        }
        return normalizeCommaSeparatedInteger(trimmed.replaceAll("[^0-9,]", ""));
    }

    private List<String> readInstituteCtcValuesFromTile(Locator tile) {
        List<String> ctcValues = new ArrayList<>();
        Locator ctcPs = tile.locator(instituteTileCtcValueRel);
        int count = ctcPs.count();
        for (int i = 0; i < count; i++) {
            String text = ctcPs.nth(i).innerText().trim();
            if (!isBlank(text) && !isMedianCtcUnavailable(text)) {
                ctcValues.add(text);
            }
        }
        return ctcValues;
    }

    /**
     * Parses {@code div.content}: candidate count, then median CTC and expected CTC (often two {@code p.value} lines with L).
     */
    private InstitutionDistributionEntry parseInstituteContentText(
            String contentText, List<String> orderedCtcFromTile) {
        if (isBlank(contentText) && (orderedCtcFromTile == null || orderedCtcFromTile.isEmpty())) {
            return new InstitutionDistributionEntry("", "", "", "", "");
        }
        String normalized = isBlank(contentText) ? "" : contentText.replaceAll("\\s+", " ").trim();

        String value = extractCandidateCountFromTooltip(normalized);
        if (isBlank(value)) {
            value = extractInstituteCandidateCountFromText(normalized);
        }

        String medianSalary = extractCtcFromTooltip(normalized,
                "(?i)(?:median\\s*(?:salary|ctc))[^₹\\d]*([₹\\s]*[\\d.]+\\s*(?:L|Lakhs)?)");
        if (isBlank(medianSalary)) {
            medianSalary = extractLooseCtcTokenAfterLabel(normalized, "median");
        }
        String expectedCtc = extractExpectedCtcFromTooltip(normalized);
        if (isBlank(expectedCtc)) {
            expectedCtc = extractLooseCtcTokenAfterLabel(normalized, "expected");
        }

        List<String> ctcTokens = orderedCtcFromTile != null && !orderedCtcFromTile.isEmpty()
                ? orderedCtcFromTile
                : extractAllCtcTokensFromText(normalized);
        String[] medianAndExpected = resolveInstituteMedianAndExpected(medianSalary, expectedCtc, ctcTokens);
        return new InstitutionDistributionEntry("", value, medianAndExpected[0], medianAndExpected[1], "");
    }

    private String[] resolveInstituteMedianAndExpected(
            String labelMedian, String labelExpected, List<String> orderedCtc) {
        String medianSalary = sanitizeInstituteCtcDisplay(labelMedian);
        String expectedCtc = sanitizeInstituteCtcDisplay(labelExpected);
        List<String> distinctCtc = dedupeConsecutiveCtcTokens(orderedCtc);

        if (distinctCtc.isEmpty()) {
            return new String[] { medianSalary, expectedCtc };
        }

        if (distinctCtc.size() == 1) {
            // Tiles often show only expected CTC — do not map a single ₹…L line to median.
            if (isBlank(expectedCtc)) {
                expectedCtc = distinctCtc.get(0);
            }
            if (isBlank(medianSalary) || metricValuesMatchCtc(medianSalary, expectedCtc)) {
                medianSalary = "";
            }
            return new String[] { medianSalary, expectedCtc };
        }

        if (isBlank(medianSalary)) {
            medianSalary = distinctCtc.get(0);
        }
        if (isBlank(expectedCtc)) {
            expectedCtc = distinctCtc.get(1);
        }
        return new String[] { medianSalary, expectedCtc };
    }

    /** Collapses duplicate {@code p.value} lines (e.g. two identical expected CTC rows). */
    private List<String> dedupeConsecutiveCtcTokens(List<String> orderedCtc) {
        List<String> distinct = new ArrayList<>();
        if (orderedCtc == null) {
            return distinct;
        }
        for (String ctc : orderedCtc) {
            String sanitized = sanitizeInstituteCtcDisplay(ctc);
            if (isBlank(sanitized)) {
                continue;
            }
            if (distinct.isEmpty() || !metricValuesMatchCtc(distinct.get(distinct.size() - 1), sanitized)) {
                distinct.add(sanitized);
            }
        }
        return distinct;
    }

    private List<String> extractAllCtcTokensFromText(String text) {
        List<String> tokens = new ArrayList<>();
        if (isBlank(text)) {
            return tokens;
        }
        Matcher matcher = Pattern.compile("([₹\\s]*[\\d.]+\\s*L)", Pattern.CASE_INSENSITIVE).matcher(text);
        while (matcher.find()) {
            String token = matcher.group(1).replaceAll("\\s+", " ").trim();
            if (!isMedianCtcUnavailable(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    private String sanitizeInstituteCtcDisplay(String ctc) {
        if (isMedianCtcUnavailable(ctc)) {
            return "";
        }
        return ctc.trim();
    }

    public boolean compareInstitutionDistribution(
            List<InstitutionDistributionEntry> uiInstitutions,
            List<InstitutionDistributionEntry> apiInstitutions,
            String currentUrl) {
        printInstitutionDistributionComparison(uiInstitutions, apiInstitutions, currentUrl);

        if (uiInstitutions.isEmpty()) {
            System.out.println("FAIL -> UI institution distribution is empty.");
            return false;
        }
        if (apiInstitutions.isEmpty()) {
            System.out.println("FAIL -> college API institution distribution is empty.");
            return false;
        }
        if (uiInstitutions.size() != apiInstitutions.size()) {
            System.out.println("WARNING: Institute count differs UI=" + uiInstitutions.size()
                    + " API=" + apiInstitutions.size());
        }

        Map<String, InstitutionDistributionEntry> apiByCollege = buildInstitutionApiLookup(apiInstitutions);

        boolean allMatched = true;
        for (InstitutionDistributionEntry uiEntry : uiInstitutions) {
            InstitutionDistributionEntry apiEntry = findApiInstitutionEntry(uiEntry, apiByCollege);
            boolean rowMatch = apiEntry != null && institutionEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.collegeName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (InstitutionDistributionEntry apiEntry : apiInstitutions) {
            boolean foundInUi = uiInstitutions.stream()
                    .anyMatch(ui -> collegesMatchByName(ui.collegeName, apiEntry.collegeName));
            if (!foundInUi) {
                System.out.println("FAIL -> API college missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiInstitutions.size() == apiInstitutions.size();
    }

    private Map<String, InstitutionDistributionEntry> buildInstitutionApiLookup(
            List<InstitutionDistributionEntry> apiInstitutions) {
        Map<String, InstitutionDistributionEntry> apiByCollege = new LinkedHashMap<>();
        for (InstitutionDistributionEntry apiEntry : apiInstitutions) {
            apiByCollege.put(normalizeCollegeName(apiEntry.collegeName), apiEntry);
        }
        return apiByCollege;
    }

    private InstitutionDistributionEntry findApiInstitutionEntry(
            InstitutionDistributionEntry uiEntry,
            Map<String, InstitutionDistributionEntry> apiByCollege) {
        if (uiEntry == null) {
            return null;
        }
        InstitutionDistributionEntry exact = apiByCollege.get(normalizeCollegeName(uiEntry.collegeName));
        if (exact != null) {
            return exact;
        }
        for (InstitutionDistributionEntry apiEntry : apiByCollege.values()) {
            if (collegesMatchByName(uiEntry.collegeName, apiEntry.collegeName)) {
                return apiEntry;
            }
        }
        return null;
    }

    private boolean collegesMatchByName(String uiName, String apiName) {
        String ui = normalizeCollegeName(uiName);
        String api = normalizeCollegeName(apiName);
        return ui.equals(api) || api.startsWith(ui) || ui.startsWith(api);
    }

    private void printInstitutionDistributionComparison(
            List<InstitutionDistributionEntry> uiInstitutions,
            List<InstitutionDistributionEntry> apiInstitutions,
            String currentUrl) {
        System.out.println("\n----- Institution Distribution Comparison (UI vs college API) -----");
        System.out.println(String.format("%-32s | %-8s | %-8s | %-10s | %-10s | %-10s | %-8s | %s",
                "College", "UI Val", "API Val", "UI Median", "API Median", "UI ExpCTC", "API Hike%", "Match"));
        System.out.println("----------------------------------------------------------------------------------------------------------------");

        Map<String, InstitutionDistributionEntry> apiByCollege = buildInstitutionApiLookup(apiInstitutions);

        for (InstitutionDistributionEntry uiEntry : uiInstitutions) {
            InstitutionDistributionEntry apiEntry = findApiInstitutionEntry(uiEntry, apiByCollege);
            boolean skipMedianAndHike = apiEntry != null
                    && isMedianCtcUnavailable(uiEntry.medianSalary)
                    && isMedianCtcUnavailable(apiEntry.medianSalary);
            boolean match = apiEntry != null && institutionEntryMatches(uiEntry, apiEntry);
            String expCtcDisplay = skipMedianAndHike ? "SKIP" : safeDisplay(uiEntry.expectedCtc);
            String apiHikeDisplay = skipMedianAndHike ? "SKIP"
                    : (apiEntry != null ? safeDisplay(apiEntry.hikePercent) : "-");
            System.out.println(String.format("%-32s | %-8s | %-8s | %-10s | %-10s | %-10s | %-8s | %s",
                    truncateForTable(uiEntry.collegeName, 32),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "-",
                    safeDisplay(uiEntry.medianSalary),
                    apiEntry != null ? safeDisplay(apiEntry.medianSalary) : "-",
                    expCtcDisplay,
                    apiHikeDisplay,
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("----------------------------------------------------------------------------------------------------------------\n");
    }

    private boolean institutionEntryMatches(
            InstitutionDistributionEntry ui, InstitutionDistributionEntry api) {
        if (!institutionEntryHasRequiredApiFields(api)) {
            return false;
        }
        boolean countMatches = metricValuesMatchTotalCandidates(ui.value, api.value);
        if (!countMatches && postFilterVerificationContext && instituteUiShowsOnlyExpectedCtc(ui)) {
            System.out.println("INFO -> Institute tile shows expected CTC only for " + ui.collegeName
                    + " — comparing expected vs API median/hike (count UI=" + ui.value + " API=" + api.value + ")");
            return institutionExpectedCtcMatches(ui.expectedCtc, ui.medianSalary, api);
        }
        if (!countMatches) {
            return false;
        }
        if (isMedianCtcUnavailable(ui.medianSalary) && isMedianCtcUnavailable(api.medianSalary)) {
            System.out.println("INFO -> Skipping median/hike for " + ui.collegeName
                    + " (median CTC is '-' or empty on UI and API)");
            return true;
        }
        if (instituteUiShowsOnlyExpectedCtc(ui)) {
            System.out.println("INFO -> Institute tile shows expected CTC only for " + ui.collegeName
                    + " — comparing count + expected vs API median/hike");
            return institutionExpectedCtcMatches(ui.expectedCtc, ui.medianSalary, api);
        }
        return institutionMedianSalaryMatches(ui.medianSalary, api.medianSalary)
                && institutionExpectedCtcMatches(ui.expectedCtc, ui.medianSalary, api);
    }

    /**
     * Institute grid often omits median on the tile and shows only expected CTC (or duplicates the same value).
     */
    private boolean instituteUiShowsOnlyExpectedCtc(InstitutionDistributionEntry ui) {
        if (isBlank(ui.expectedCtc) && !isBlank(ui.medianSalary)) {
            return true;
        }
        return !isBlank(ui.medianSalary) && !isBlank(ui.expectedCtc)
                && metricValuesMatchCtc(ui.medianSalary, ui.expectedCtc);
    }

    private boolean institutionMedianSalaryMatches(String uiMedian, String apiMedian) {
        if (isMedianCtcUnavailable(uiMedian) && isMedianCtcUnavailable(apiMedian)) {
            return true;
        }
        return metricValuesMatchCtc(uiMedian, apiMedian);
    }

    private boolean institutionExpectedCtcMatches(
            String uiExpectedCtc, String uiMedianFallback, InstitutionDistributionEntry api) {
        if (!isBlank(api.expectedCtc) && !isMedianCtcUnavailable(api.expectedCtc)) {
            return metricValuesMatchCtc(uiExpectedCtc, api.expectedCtc);
        }
        if (industryExpectedCtcMatchesDerived(uiExpectedCtc, api.medianSalary, api.hikePercent)) {
            return true;
        }
        // Tile sometimes exposes only expected CTC in the sole ₹…L line (mis-read as median during capture).
        return industryExpectedCtcMatchesDerived(uiMedianFallback, api.medianSalary, api.hikePercent);
    }

    private String normalizeCollegeName(String college) {
        if (college == null) {
            return "";
        }
        return college.trim().toLowerCase();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #course-widget},
     * and compares UI course rows with {@code talent/course?searchId=} API.
     */
    public boolean verifyCourseDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<CourseDistributionEntry>> courseApiRef = new AtomicReference<>();
        registerCourseApiCollector(courseApiRef);

        System.out.println("\n========== Talent Pulse Course Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyCourseDistributionOnCurrentPage(courseApiRef, currentUrl);
    }

    /** Listens for {@code talent/course?searchId=} API and stores parsed course rows. */
    public void registerCourseApiCollector(AtomicReference<List<CourseDistributionEntry>> courseApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isCourseSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("course API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureCourseApiResponse(response.text(), url, courseApiRef);
            } catch (Exception e) {
                System.out.println("course API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureCourseApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<CourseDistributionEntry>> courseApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<CourseDistributionEntry> parsed = parseCourseDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::courseEntryHasRequiredApiFields)) {
                courseApiRef.set(parsed);
                System.out.println("course API captured from: " + requestUrl);
                System.out.println("course API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("course API parsed but missing fields on some rows: " + parsed);
                System.out.println("course API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse course API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isCourseSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains(TALENT_COURSE_API)) {
            return true;
        }
        return lower.contains("/course?") || lower.contains("/course&");
    }

    private List<CourseDistributionEntry> parseCourseDistributionFromApi(JsonNode root) {
        List<CourseDistributionEntry> parsed = new ArrayList<>();
        collectCourseEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::courseEntryHasRequiredApiFields)) {
            return selectBestCourseRows(parsed);
        }
        collectCourseEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::courseEntryHasRequiredApiFields)) {
            return selectBestCourseRows(parsed);
        }
        List<CourseDistributionEntry> best = new ArrayList<>();
        findBestCourseArrayInTree(root, best);
        return selectBestCourseRows(best);
    }

    private void collectCourseEntriesFromNamedArrays(JsonNode root, List<CourseDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{
                    "courses", "course", "education", "educations", "courseDistribution",
                    "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectCourseEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry -> collectCourseEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectCourseEntriesFromArray(root, out);
        }
    }

    private List<CourseDistributionEntry> selectBestCourseRows(List<CourseDistributionEntry> rows) {
        List<CourseDistributionEntry> complete = rows.stream()
                .filter(this::courseEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectCourseEntriesFromNode(JsonNode node, List<CourseDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectCourseEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            CourseDistributionEntry row = parseCourseEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectCourseEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectCourseEntriesFromArray(JsonNode array, List<CourseDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            CourseDistributionEntry row = parseCourseEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void findBestCourseArrayInTree(JsonNode node, List<CourseDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<CourseDistributionEntry> candidate = new ArrayList<>();
            collectCourseEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::courseEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::courseEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestCourseArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestCourseArrayInTree(entry.getValue(), best));
        }
    }

    private CourseDistributionEntry parseCourseEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String courseName = firstJsonFieldTextIgnoreCase(item, "Education");
        if (isBlank(courseName)) {
            courseName = firstJsonFieldText(item, "label", "course", "education", "name", "courseName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        String percent = firstJsonFieldTextIgnoreCase(item, "percentage");
        if (isBlank(percent)) {
            percent = firstJsonFieldText(item, "perc", "percent", "share", "pct");
        }
        String medianSalary = firstJsonFieldTextIgnoreCase(item,
                "Median Salary", "medianSalary", "median_salary", "medianCTC", "medianCtc", "Median", "ctc");
        String expectedCtc = firstJsonFieldTextIgnoreCase(item,
                "Expected CTC", "expectedCtc", "expectedCTC", "expCtc", "expectedSalary", "Expected Salary");
        String hikePercent = firstJsonFieldTextIgnoreCase(item,
                "hike", "expectedHike", "expected_hike", "expectedHikePercent");
        if (isBlank(courseName)) {
            return null;
        }
        return new CourseDistributionEntry(
                courseName, value, formatApiPercentage(percent), medianSalary, expectedCtc, hikePercent);
    }

    private boolean courseEntryHasRequiredApiFields(CourseDistributionEntry api) {
        if (api == null || isBlank(api.courseName) || isBlank(api.value) || isBlank(api.percentage)) {
            return false;
        }
        if (isMedianCtcUnavailable(api.medianSalary)) {
            return true;
        }
        return !isBlank(api.hikePercent);
    }

    private List<CourseDistributionEntry> waitForCourseApiDistribution(
            AtomicReference<List<CourseDistributionEntry>> courseApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<CourseDistributionEntry> snap = courseApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return courseApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureCourse(
            AtomicReference<List<CourseDistributionEntry>> courseApiRef) {
        courseApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for course API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToCourseWidget();
    }

    public void scrollToCourseWidget() {
        Locator widget = page.locator(courseWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(courseWidgetCourseName).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to course widget (#course-widget).");
    }

    /**
     * Reads course rows: name + % from list; candidate count from {@code digits} col 1;
     * median / expected CTC from row columns or bar-hover tooltip.
     */
    public List<CourseDistributionEntry> captureUiCourseDistribution() {
        scrollToCourseWidget();

        List<CourseDistributionEntry> entries = new ArrayList<>();
        Locator names = page.locator(courseWidgetCourseName);
        int rowCount = names.count();
        for (int i = 0; i < rowCount; i++) {
            dismissCourseRowTooltip();
            Locator nameLoc = names.nth(i);
            Locator row = resolveCourseRowFromElement(nameLoc);
            entries.add(buildCourseEntryFromRow(
                    row.count() > 0 ? row.first() : nameLoc, nameLoc));
        }

        System.out.println("UI course distribution (" + entries.size() + " courses): " + entries);
        return entries;
    }

    private CourseDistributionEntry buildCourseEntryFromRow(Locator row, Locator nameFallback) {
        String courseName = readCourseNameFromRow(row);
        if (isBlank(courseName) && nameFallback != null) {
            courseName = readTitleOrText(nameFallback);
        }
        if (isBlank(courseName)) {
            return new CourseDistributionEntry("", "", "", "", "", "");
        }

        String percentage = readCoursePercentFromRow(row);
        CourseDistributionEntry metrics = readCourseMetricsFromRowHover(row);
        return new CourseDistributionEntry(
                courseName,
                metrics.value,
                isBlank(percentage) ? metrics.percentage : percentage,
                metrics.medianSalary,
                metrics.expectedCtc,
                "");
    }

    private Locator resolveCourseRowFromElement(Locator element) {
        Locator liRow = element.locator(
                "xpath=ancestor::li[.//div[contains(@class,'candidates-bar')]][1]");
        if (liRow.count() > 0) {
            return liRow.first();
        }
        Locator pointerRow = element.locator(
                "xpath=ancestor::*[contains(@class,'cursor-pointer')]"
                        + "[.//div[contains(@class,'candidates-bar')]][1]");
        if (pointerRow.count() > 0) {
            return pointerRow.first();
        }
        return element;
    }

    private String readCourseNameFromRow(Locator row) {
        Locator flexName = row.locator(courseRowNameFlex);
        if (flexName.count() > 0) {
            return readTitleOrText(flexName.first());
        }
        Locator rowName = row.locator(courseRowNameFallback);
        if (rowName.count() > 0) {
            return readTitleOrText(rowName.first());
        }
        return "";
    }

    private String readCoursePercentFromRow(Locator row) {
        String fromDigits = readLocatorTextIfPresent(row.locator(courseRowPercentDigits));
        if (!isBlank(fromDigits)) {
            return normalizeUiPercentage(fromDigits);
        }
        String fromBar = readLocatorTextIfPresent(row.locator(courseRowPercentFallback));
        if (!isBlank(fromBar)) {
            return normalizeUiPercentage(fromBar);
        }
        return "";
    }

    private String readCourseCandidateCountFromRow(Locator row) {
        String fromDigits = readLocatorTextIfPresent(row.locator(courseRowCandidateCount));
        if (!isBlank(fromDigits)) {
            return normalizeCandidateCountToken(fromDigits);
        }
        String fromBarValue = readLocatorTextIfPresent(row.locator(
                "xpath=.//div[contains(@class,'candidates-bar')]//div[@class='value']"));
        if (!isBlank(fromBarValue) && !fromBarValue.contains("%")) {
            return normalizeCandidateCountToken(fromBarValue);
        }
        return "";
    }

    private boolean looksLikeCourseCtcValue(String value) {
        if (isBlank(value) || isMedianCtcUnavailable(value)) {
            return false;
        }
        return Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*L", Pattern.CASE_INSENSITIVE).matcher(value).find();
    }

    private List<String> extractOrderedCourseCtcTokens(String text) {
        List<String> tokens = new ArrayList<>();
        if (isBlank(text)) {
            return tokens;
        }
        Matcher matcher = Pattern.compile("(?:₹\\s*)?(\\d+(?:\\.\\d+)?)\\s*L", Pattern.CASE_INSENSITIVE)
                .matcher(text);
        while (matcher.find()) {
            String token = matcher.group(1) + "L";
            if (!tokens.contains(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    /** First ₹…L token = median; last distinct token = expected (tooltip shows both on hover). */
    private String[] resolveCourseMedianAndExpectedFromText(String text) {
        List<String> tokens = extractOrderedCourseCtcTokens(text);
        return resolveMedianAndExpectedFromCtcTokenList(tokens);
    }

    private String[] resolveMedianAndExpectedFromCtcTokenList(List<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return new String[] { "", "" };
        }
        if (tokens.size() == 1) {
            return new String[] { tokens.get(0), "" };
        }
        return new String[] { tokens.get(0), tokens.get(tokens.size() - 1) };
    }

    private void appendCourseCtcTokens(List<String> target, String text) {
        for (String token : extractOrderedCourseCtcTokens(text)) {
            if (!target.contains(token)) {
                target.add(token);
            }
        }
    }

    private String normalizeCourseMedianForCompare(String median) {
        if (!looksLikeCourseCtcValue(median)) {
            return "";
        }
        List<String> tokens = extractOrderedCourseCtcTokens(median);
        return tokens.isEmpty() ? "" : tokens.get(0);
    }

    private String normalizeCourseExpectedForCompare(String expected) {
        if (!looksLikeCourseCtcValue(expected)) {
            return "";
        }
        List<String> tokens = extractOrderedCourseCtcTokens(expected);
        if (tokens.isEmpty()) {
            return "";
        }
        return tokens.size() > 1 ? tokens.get(tokens.size() - 1) : tokens.get(0);
    }

    private CourseDistributionEntry readCourseMetricsFromRowHover(Locator row) {
        row.scrollIntoViewIfNeeded();

        String value = readCourseCandidateCountFromRow(row);
        String percentage = readCoursePercentFromRow(row);

        hoverCourseRowForTooltip(row);
        String[] ctcCols = resolveCourseMedianAndExpectedFromRow(row);
        dismissCourseRowTooltip();

        return new CourseDistributionEntry(
                "",
                value,
                normalizeUiPercentage(percentage),
                ctcCols[0],
                ctcCols[1],
                "");
    }

    /** Reads median/expected CTC from the hovered row only (not widget-wide columns). */
    private String[] resolveCourseMedianAndExpectedFromRow(Locator row) {
        String medianColText = readLocatorTextIfPresent(row.locator(courseRowMedianColumn));
        String expectedColText = readLocatorTextIfPresent(row.locator(courseRowExpectedColumn));
        String medianCtcText = readLocatorTextIfPresent(row.locator(courseRowMedianCtc));
        String expectedCtcText = readLocatorTextIfPresent(row.locator(courseRowExpectedCtc));

        List<String> medianColTokens = extractOrderedCourseCtcTokens(medianColText);
        List<String> expectedColTokens = extractOrderedCourseCtcTokens(expectedColText);
        List<String> rowTokens = extractOrderedCourseCtcTokens(row.innerText());

        String median = "";
        String expected = "";

        if (expectedColTokens.size() >= 2) {
            median = expectedColTokens.get(0);
            expected = expectedColTokens.get(expectedColTokens.size() - 1);
        } else {
            if (!medianColTokens.isEmpty()) {
                median = medianColTokens.get(0);
            }
            if (!expectedColTokens.isEmpty()) {
                expected = expectedColTokens.get(0);
            }
        }

        if (isBlank(median) && !isBlank(medianCtcText)) {
            List<String> fromMedianNode = extractOrderedCourseCtcTokens(medianCtcText);
            if (!fromMedianNode.isEmpty()) {
                median = fromMedianNode.get(0);
            }
        }
        if (isBlank(expected) && !isBlank(expectedCtcText)) {
            List<String> fromExpectedNode = extractOrderedCourseCtcTokens(expectedCtcText);
            if (!fromExpectedNode.isEmpty()) {
                expected = fromExpectedNode.get(fromExpectedNode.size() - 1);
            }
        }

        if (isBlank(median) && !rowTokens.isEmpty()) {
            median = rowTokens.get(0);
        }
        if (isBlank(expected) && rowTokens.size() > 1) {
            expected = rowTokens.get(rowTokens.size() - 1);
        } else if (isBlank(expected) && rowTokens.size() == 1
                && !isBlank(median) && !rowTokens.get(0).equals(median)) {
            expected = rowTokens.get(0);
        }

        if (!isBlank(median) && !isBlank(expected) && metricValuesMatchCtc(median, expected)) {
            expected = "";
        }

        return new String[] { median, expected };
    }

    /** Hovers in-row targets only (bar + name). Widget-level columns may sit off-screen horizontally. */
    private void hoverCourseRowForTooltip(Locator row) {
        row.scrollIntoViewIfNeeded();
        page.waitForTimeout(200);
        safeHoverCourseLocator(row.locator(courseRowBar));
        Locator name = row.locator(courseRowNameFlex);
        if (name.count() == 0) {
            name = row.locator(courseRowNameFallback);
        }
        if (name.count() > 0) {
            safeHoverCourseLocator(name);
        } else {
            safeHoverCourseLocator(row);
        }
        try {
            BoundingBox box = row.boundingBox();
            if (box != null) {
                page.mouse().move(box.x + box.width / 2, box.y + box.height / 2);
            }
        } catch (Exception ignored) {
            // keep hover from locator
        }
        page.waitForTimeout(900);
    }

    private void safeHoverCourseLocator(Locator locator) {
        if (locator == null || locator.count() == 0) {
            return;
        }
        try {
            Locator target = locator.first();
            target.scrollIntoViewIfNeeded();
            page.waitForTimeout(150);
            target.hover(new Locator.HoverOptions().setForce(true));
            page.waitForTimeout(300);
        } catch (Exception e) {
            System.out.println("INFO -> Course hover skipped: " + e.getMessage());
            try {
                BoundingBox box = locator.first().boundingBox();
                if (box != null) {
                    page.mouse().move(
                            box.x + Math.max(1, box.width / 2),
                            box.y + Math.max(1, box.height / 2));
                    page.waitForTimeout(300);
                }
            } catch (Exception ignored) {
                // non-fatal — CTC may still be readable from row text after partial hover
            }
        }
    }

    private String readCourseWidgetTooltipText() {
        Locator tip = page.locator(courseWidgetTooltip);
        if (tip.count() > 0) {
            try {
                tip.first().waitFor(new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(3000));
                return tip.first().innerText().trim();
            } catch (Exception ignored) {
                if (tip.first().isVisible()) {
                    return tip.first().innerText().trim();
                }
            }
        }
        Locator roleTip = page.locator("[role='tooltip']");
        if (roleTip.count() > 0 && roleTip.first().isVisible()) {
            return roleTip.first().innerText().trim();
        }
        Locator visible = page.locator(
                "//div[contains(@class,'recharts-tooltip-wrapper') and contains(@style,'visibility: visible')]");
        if (visible.count() > 0) {
            return visible.first().innerText().trim();
        }
        Locator widgetPopup = page.locator(
                courseWidget + "//div[contains(@class,'tooltip') or contains(@class,'popover')]");
        if (widgetPopup.count() > 0 && widgetPopup.first().isVisible()) {
            return widgetPopup.first().innerText().trim();
        }
        return "";
    }

    private void dismissCourseRowTooltip() {
        page.mouse().move(5, 5);
        page.waitForTimeout(350);
    }

    public boolean compareCourseDistribution(
            List<CourseDistributionEntry> uiCourses,
            List<CourseDistributionEntry> apiCourses,
            String currentUrl) {
        printCourseDistributionComparison(uiCourses, apiCourses, currentUrl);

        if (uiCourses.isEmpty()) {
            System.out.println("FAIL -> UI course distribution is empty.");
            return false;
        }
        if (apiCourses.isEmpty()) {
            System.out.println("FAIL -> course API distribution is empty.");
            return false;
        }
        if (uiCourses.size() != apiCourses.size()) {
            System.out.println("WARNING: Course count differs UI=" + uiCourses.size()
                    + " API=" + apiCourses.size());
        }

        Map<String, CourseDistributionEntry> apiByCourse = buildCourseApiLookup(apiCourses);

        boolean allMatched = true;
        for (CourseDistributionEntry uiEntry : uiCourses) {
            CourseDistributionEntry apiEntry = findApiCourseEntry(uiEntry, apiByCourse);
            boolean rowMatch = apiEntry != null && courseEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.courseName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (CourseDistributionEntry apiEntry : apiCourses) {
            boolean foundInUi = uiCourses.stream()
                    .anyMatch(ui -> coursesMatchByName(ui.courseName, apiEntry.courseName));
            if (!foundInUi) {
                System.out.println("FAIL -> API course missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiCourses.size() == apiCourses.size();
    }

    private Map<String, CourseDistributionEntry> buildCourseApiLookup(
            List<CourseDistributionEntry> apiCourses) {
        Map<String, CourseDistributionEntry> apiByCourse = new LinkedHashMap<>();
        for (CourseDistributionEntry apiEntry : apiCourses) {
            apiByCourse.put(normalizeCourseName(apiEntry.courseName), apiEntry);
        }
        return apiByCourse;
    }

    private CourseDistributionEntry findApiCourseEntry(
            CourseDistributionEntry uiEntry,
            Map<String, CourseDistributionEntry> apiByCourse) {
        if (uiEntry == null) {
            return null;
        }
        CourseDistributionEntry exact = apiByCourse.get(normalizeCourseName(uiEntry.courseName));
        if (exact != null) {
            return exact;
        }
        for (CourseDistributionEntry apiEntry : apiByCourse.values()) {
            if (coursesMatchByName(uiEntry.courseName, apiEntry.courseName)) {
                return apiEntry;
            }
        }
        return null;
    }

    private boolean coursesMatchByName(String uiName, String apiName) {
        String ui = normalizeCourseName(uiName);
        String api = normalizeCourseName(apiName);
        return ui.equals(api) || api.startsWith(ui) || ui.startsWith(api);
    }

    private void printCourseDistributionComparison(
            List<CourseDistributionEntry> uiCourses,
            List<CourseDistributionEntry> apiCourses,
            String currentUrl) {
        System.out.println("\n----- Course Distribution Comparison (UI vs course API) -----");
        System.out.println(String.format("%-28s | %-6s | %-6s | %-6s | %-6s | %-10s | %-10s | %-10s | %-8s | %s",
                "Course", "UI Val", "API Val", "UI %", "API %", "UI Median", "API Median", "UI ExpCTC", "API Hike%", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------------------------------");

        Map<String, CourseDistributionEntry> apiByCourse = buildCourseApiLookup(apiCourses);

        for (CourseDistributionEntry uiEntry : uiCourses) {
            CourseDistributionEntry apiEntry = findApiCourseEntry(uiEntry, apiByCourse);
            boolean skipMedianAndHike = apiEntry != null
                    && isMedianCtcUnavailable(uiEntry.medianSalary)
                    && isMedianCtcUnavailable(apiEntry.medianSalary);
            boolean match = apiEntry != null && courseEntryMatches(uiEntry, apiEntry);
            String expCtcDisplay = skipMedianAndHike ? "SKIP" : safeDisplay(uiEntry.expectedCtc);
            String apiHikeDisplay = skipMedianAndHike ? "SKIP"
                    : (apiEntry != null ? safeDisplay(apiEntry.hikePercent) : "-");
            System.out.println(String.format("%-28s | %-6s | %-6s | %-6s | %-6s | %-10s | %-10s | %-10s | %-8s | %s",
                    truncateForTable(uiEntry.courseName, 28),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "-",
                    safeDisplay(uiEntry.percentage),
                    apiEntry != null ? safeDisplay(apiEntry.percentage) : "-",
                    safeDisplay(uiEntry.medianSalary),
                    apiEntry != null ? safeDisplay(apiEntry.medianSalary) : "-",
                    expCtcDisplay,
                    apiHikeDisplay,
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("--------------------------------------------------------------------------------------------------------------------------\n");
    }

    private boolean courseEntryMatches(CourseDistributionEntry ui, CourseDistributionEntry api) {
        if (!courseEntryHasRequiredApiFields(api)) {
            return false;
        }
        if (!metricValuesMatchTotalCandidates(ui.value, api.value)
                || !metricValuesMatchFemalePercent(ui.percentage, api.percentage)) {
            return false;
        }
        String uiMedian = normalizeCourseMedianForCompare(ui.medianSalary);
        String uiExpected = normalizeCourseExpectedForCompare(ui.expectedCtc);
        if (isMedianCtcUnavailable(uiMedian) && isMedianCtcUnavailable(api.medianSalary)) {
            System.out.println("INFO -> Skipping median/hike for " + ui.courseName
                    + " (median CTC is '-' or empty on UI and API)");
            return true;
        }
        return courseMedianSalaryMatches(uiMedian, api.medianSalary)
                && courseExpectedCtcMatches(uiExpected, uiMedian, api);
    }

    private boolean courseMedianSalaryMatches(String uiMedian, String apiMedian) {
        if (isMedianCtcUnavailable(uiMedian) && isMedianCtcUnavailable(apiMedian)) {
            return true;
        }
        return metricValuesMatchCtc(uiMedian, apiMedian);
    }

    private boolean courseExpectedCtcMatches(
            String uiExpectedCtc, String uiMedianFallback, CourseDistributionEntry api) {
        if (!isBlank(api.expectedCtc) && !isMedianCtcUnavailable(api.expectedCtc)) {
            return metricValuesMatchCtc(uiExpectedCtc, api.expectedCtc);
        }
        for (String candidate : extractOrderedCourseCtcTokens(uiExpectedCtc)) {
            if (industryExpectedCtcMatchesDerived(candidate, api.medianSalary, api.hikePercent)) {
                return true;
            }
        }
        if (industryExpectedCtcMatchesDerived(uiExpectedCtc, api.medianSalary, api.hikePercent)) {
            return true;
        }
        return industryExpectedCtcMatchesDerived(uiMedianFallback, api.medianSalary, api.hikePercent);
    }

    private String normalizeCourseName(String course) {
        if (course == null) {
            return "";
        }
        return course.replace("…", "")
                .replace("...", "")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #skills-widget},
     * and compares UI skill rows with {@code talent/skills?searchId=} API ({@code label}/{@code value}).
     */
    public boolean verifySkillDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<SkillDistributionEntry>> skillsApiRef = new AtomicReference<>();
        registerSkillsApiCollector(skillsApiRef);

        System.out.println("\n========== Talent Pulse Skill Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifySkillDistributionOnCurrentPage(skillsApiRef, currentUrl);
    }

    /** Listens for {@code talent/skills?searchId=} API and stores parsed skill rows. */
    public void registerSkillsApiCollector(AtomicReference<List<SkillDistributionEntry>> skillsApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isSkillsSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Skills API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureSkillsApiResponse(response.text(), url, skillsApiRef);
            } catch (Exception e) {
                System.out.println("Skills API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureSkillsApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<SkillDistributionEntry>> skillsApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<SkillDistributionEntry> parsed = parseSkillDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::skillEntryHasRequiredApiFields)) {
                skillsApiRef.set(parsed);
                System.out.println("Skills API captured from: " + requestUrl);
                System.out.println("Skills API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Skills API parsed but missing fields on some rows: " + parsed);
                System.out.println("Skills API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse skills API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isSkillsSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains(TALENT_SKILLS_API)) {
            return true;
        }
        return lower.contains("/skills?") || lower.contains("/skills&");
    }

    private List<SkillDistributionEntry> parseSkillDistributionFromApi(JsonNode root) {
        List<SkillDistributionEntry> parsed = new ArrayList<>();
        collectSkillEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty()) {
            return selectBestSkillRows(parsed);
        }
        collectSkillEntriesFromNode(root, parsed);
        if (!parsed.isEmpty()) {
            return selectBestSkillRows(parsed);
        }
        List<SkillDistributionEntry> best = new ArrayList<>();
        findBestSkillArrayInTree(root, best);
        return selectBestSkillRows(best);
    }

    private void collectSkillEntriesFromNamedArrays(JsonNode root, List<SkillDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{"skills", "skill", "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectSkillEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry -> collectSkillEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectSkillEntriesFromArray(root, out);
        }
    }

    private List<SkillDistributionEntry> selectBestSkillRows(List<SkillDistributionEntry> rows) {
        List<SkillDistributionEntry> complete = rows.stream()
                .filter(this::skillEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectSkillEntriesFromNode(JsonNode node, List<SkillDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectSkillEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            SkillDistributionEntry row = parseSkillEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectSkillEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectSkillEntriesFromArray(JsonNode array, List<SkillDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            SkillDistributionEntry row = parseSkillEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void findBestSkillArrayInTree(JsonNode node, List<SkillDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<SkillDistributionEntry> candidate = new ArrayList<>();
            collectSkillEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::skillEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::skillEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestSkillArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestSkillArrayInTree(entry.getValue(), best));
        }
    }

    private SkillDistributionEntry parseSkillEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "skill", "name", "skillName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        if (isBlank(label)) {
            return null;
        }
        return new SkillDistributionEntry(label, value);
    }

    private boolean skillEntryHasRequiredApiFields(SkillDistributionEntry api) {
        return api != null && !isBlank(api.skillName) && !isBlank(api.value);
    }

    private List<SkillDistributionEntry> waitForSkillsApiDistribution(
            AtomicReference<List<SkillDistributionEntry>> skillsApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<SkillDistributionEntry> snap = skillsApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return skillsApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureSkills(
            AtomicReference<List<SkillDistributionEntry>> skillsApiRef) {
        skillsApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for skills API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToSkillsWidget();
    }

    public void scrollToSkillsWidget() {
        Locator widget = page.locator(skillsWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(skillsWidgetName).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to skills widget (#skills-widget).");
    }

    /** Reads skill name and count from {@code #skills-widget} (per row, then fallback by index). */
    public List<SkillDistributionEntry> captureUiSkillDistribution() {
        scrollToSkillsWidget();

        List<SkillDistributionEntry> entries = captureUiSkillDistributionByRow();
        if (entries.isEmpty()) {
            entries = captureUiSkillDistributionByIndex();
        }
        System.out.println("UI skill distribution (" + entries.size() + " skills): " + entries);
        return entries;
    }

    private List<SkillDistributionEntry> captureUiSkillDistributionByRow() {
        Locator rows = page.locator(skillsDistributionRow);
        int rowCount = rows.count();
        List<SkillDistributionEntry> entries = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);
            String skillName = readSkillNameFromLocator(row.locator(skillsWidgetName));
            String value = readLocatorTextIfPresent(row.locator(skillsWidgetCount));
            if (!isBlank(skillName)) {
                entries.add(new SkillDistributionEntry(skillName, value));
            }
        }
        return entries;
    }

    private List<SkillDistributionEntry> captureUiSkillDistributionByIndex() {
        Locator nameLocators = page.locator(skillsWidget + "//span[@class='name']");
        Locator countLocators = page.locator(skillsWidget + "//span[@class='count']");
        int rowCount = Math.min(nameLocators.count(), countLocators.count());
        List<SkillDistributionEntry> entries = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            String skillName = readSkillNameFromLocator(nameLocators.nth(i));
            String value = countLocators.nth(i).innerText().trim();
            if (!isBlank(skillName)) {
                entries.add(new SkillDistributionEntry(skillName, value));
            }
        }
        return entries;
    }

    private String readSkillNameFromLocator(Locator nameLocator) {
        for (String attr : new String[]{"title", "data-title", "data-original-title", "aria-label"}) {
            String attrValue = nameLocator.getAttribute(attr);
            if (!isBlank(attrValue)) {
                return decodeHtmlBasicEntities(attrValue.trim());
            }
        }
        Locator row = nameLocator.locator("xpath=ancestor::li[1]");
        if (row.count() > 0) {
            for (String attr : new String[]{"title", "data-title", "data-original-title"}) {
                String attrValue = row.getAttribute(attr);
                if (!isBlank(attrValue)) {
                    return decodeHtmlBasicEntities(attrValue.trim());
                }
            }
        }
        String text = nameLocator.textContent();
        return text == null ? "" : decodeHtmlBasicEntities(text.trim());
    }

    public boolean compareSkillDistribution(
            List<SkillDistributionEntry> uiSkills,
            List<SkillDistributionEntry> apiSkills,
            String currentUrl) {
        printSkillDistributionComparison(uiSkills, apiSkills, currentUrl);

        if (uiSkills.isEmpty()) {
            System.out.println("FAIL -> UI skill distribution is empty.");
            return false;
        }
        if (apiSkills.isEmpty()) {
            System.out.println("FAIL -> Skills API distribution is empty.");
            return false;
        }
        if (uiSkills.size() != apiSkills.size()) {
            System.out.println("WARNING: Skill count differs UI=" + uiSkills.size()
                    + " API=" + apiSkills.size());
        }

        Map<String, SkillDistributionEntry> apiBySkill = buildSkillApiLookup(apiSkills);
        Set<SkillDistributionEntry> matchedApiRows = new LinkedHashSet<>();

        boolean allMatched = true;
        for (SkillDistributionEntry uiEntry : uiSkills) {
            SkillDistributionEntry apiEntry = findApiSkillEntry(uiEntry, apiSkills, apiBySkill);
            boolean rowMatch = apiEntry != null && skillEntryMatches(uiEntry, apiEntry);
            if (apiEntry != null) {
                matchedApiRows.add(apiEntry);
            }
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.skillName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (SkillDistributionEntry apiEntry : apiSkills) {
            boolean foundInUi = matchedApiRows.contains(apiEntry)
                    || findUiSkillEntry(apiEntry, uiSkills) != null;
            if (!foundInUi) {
                System.out.println("FAIL -> API skill missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiSkills.size() == apiSkills.size();
    }

    private Map<String, SkillDistributionEntry> buildSkillApiLookup(List<SkillDistributionEntry> apiSkills) {
        Map<String, SkillDistributionEntry> apiBySkill = new LinkedHashMap<>();
        for (SkillDistributionEntry apiEntry : apiSkills) {
            apiBySkill.put(normalizeSkillName(apiEntry.skillName), apiEntry);
        }
        return apiBySkill;
    }

    private SkillDistributionEntry findApiSkillEntry(
            SkillDistributionEntry uiEntry,
            List<SkillDistributionEntry> apiSkills,
            Map<String, SkillDistributionEntry> apiBySkill) {
        if (uiEntry == null) {
            return null;
        }
        SkillDistributionEntry exact = apiBySkill.get(normalizeSkillName(uiEntry.skillName));
        if (exact != null) {
            return exact;
        }

        List<SkillDistributionEntry> nameCandidates = apiSkills.stream()
                .filter(api -> skillsMatchByName(uiEntry.skillName, api.skillName))
                .collect(Collectors.toList());
        if (nameCandidates.size() == 1) {
            return nameCandidates.get(0);
        }
        if (!nameCandidates.isEmpty()) {
            List<SkillDistributionEntry> valueAligned = nameCandidates.stream()
                    .filter(api -> metricValuesMatchTotalCandidates(uiEntry.value, api.value))
                    .collect(Collectors.toList());
            if (valueAligned.size() == 1) {
                return valueAligned.get(0);
            }
            if (!valueAligned.isEmpty()) {
                return valueAligned.stream()
                        .max(Comparator.comparingInt(api -> api.skillName.length()))
                        .orElse(valueAligned.get(0));
            }
            return nameCandidates.stream()
                    .max(Comparator.comparingInt(api -> api.skillName.length()))
                    .orElse(nameCandidates.get(0));
        }

        List<SkillDistributionEntry> valueOnly = apiSkills.stream()
                .filter(api -> metricValuesMatchTotalCandidates(uiEntry.value, api.value))
                .collect(Collectors.toList());
        if (valueOnly.size() == 1) {
            return valueOnly.get(0);
        }

        SkillDistributionEntry truncated = findApiSkillByTruncatedUiPrefix(uiEntry, apiSkills);
        if (truncated != null) {
            return truncated;
        }
        return null;
    }

    /** UI widget truncates long skill names; API returns the full label with the same count. */
    private SkillDistributionEntry findApiSkillByTruncatedUiPrefix(
            SkillDistributionEntry uiEntry,
            List<SkillDistributionEntry> apiSkills) {
        String ui = normalizeSkillName(uiEntry.skillName);
        if (ui.length() < 5) {
            return null;
        }
        List<SkillDistributionEntry> matches = apiSkills.stream()
                .filter(api -> metricValuesMatchTotalCandidates(uiEntry.value, api.value))
                .filter(api -> normalizeSkillName(api.skillName).startsWith(ui))
                .collect(Collectors.toList());
        if (matches.isEmpty()) {
            return null;
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        return matches.stream()
                .max(Comparator.comparingInt(api -> api.skillName.length()))
                .orElse(null);
    }

    private SkillDistributionEntry findUiSkillEntry(
            SkillDistributionEntry apiEntry,
            List<SkillDistributionEntry> uiSkills) {
        if (apiEntry == null) {
            return null;
        }
        for (SkillDistributionEntry uiEntry : uiSkills) {
            if (normalizeSkillName(uiEntry.skillName).equals(normalizeSkillName(apiEntry.skillName))) {
                return uiEntry;
            }
        }
        for (SkillDistributionEntry uiEntry : uiSkills) {
            if (skillsMatchByName(uiEntry.skillName, apiEntry.skillName)
                    && skillEntryMatches(uiEntry, apiEntry)) {
                return uiEntry;
            }
        }
        SkillDistributionEntry truncated = findUiSkillByTruncatedPrefix(apiEntry, uiSkills);
        if (truncated != null) {
            return truncated;
        }
        for (SkillDistributionEntry uiEntry : uiSkills) {
            if (skillsMatchByName(uiEntry.skillName, apiEntry.skillName)) {
                return uiEntry;
            }
        }
        return null;
    }

    private SkillDistributionEntry findUiSkillByTruncatedPrefix(
            SkillDistributionEntry apiEntry,
            List<SkillDistributionEntry> uiSkills) {
        String api = normalizeSkillName(apiEntry.skillName);
        List<SkillDistributionEntry> matches = uiSkills.stream()
                .filter(ui -> metricValuesMatchTotalCandidates(ui.value, apiEntry.value))
                .filter(ui -> {
                    String uiNorm = normalizeSkillName(ui.skillName);
                    return uiNorm.length() >= 5 && api.startsWith(uiNorm);
                })
                .collect(Collectors.toList());
        if (matches.isEmpty()) {
            return null;
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        return matches.stream()
                .max(Comparator.comparingInt(ui -> ui.skillName.length()))
                .orElse(null);
    }

    private boolean skillsMatchByName(String uiName, String apiName) {
        String ui = normalizeSkillName(uiName);
        String api = normalizeSkillName(apiName);
        if (ui.equals(api)) {
            return true;
        }
        if (ui.length() <= 2 || api.length() <= 2) {
            return ui.equals(api);
        }
        String shorter = ui.length() <= api.length() ? ui : api;
        String longer = ui.length() > api.length() ? ui : api;
        if (!longer.startsWith(shorter)) {
            return false;
        }
        if (shorter.length() == longer.length()) {
            return true;
        }
        char nextChar = longer.charAt(shorter.length());
        return !Character.isLetter(nextChar);
    }

    private void printSkillDistributionComparison(
            List<SkillDistributionEntry> uiSkills,
            List<SkillDistributionEntry> apiSkills,
            String currentUrl) {
        System.out.println("\n----- Skill Distribution Comparison (UI vs API) -----");
        System.out.println(String.format("%-28s | %-10s | %-10s | %s",
                "Skill", "UI Count", "API Count", "Match"));
        System.out.println("------------------------------------------------------------------");

        Map<String, SkillDistributionEntry> apiBySkill = buildSkillApiLookup(apiSkills);

        for (SkillDistributionEntry uiEntry : uiSkills) {
            SkillDistributionEntry apiEntry = findApiSkillEntry(uiEntry, apiSkills, apiBySkill);
            boolean match = apiEntry != null && skillEntryMatches(uiEntry, apiEntry);
            System.out.println(String.format("%-28s | %-10s | %-10s | %s",
                    truncateForTable(uiEntry.skillName, 28),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "(missing)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("------------------------------------------------------------------\n");
    }

    private boolean skillEntryMatches(SkillDistributionEntry ui, SkillDistributionEntry api) {
        if (!skillEntryHasRequiredApiFields(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.value, api.value);
    }

    private String normalizeSkillName(String skill) {
        if (skill == null) {
            return "";
        }
        return skill.replace("…", "")
                .replace("...", "")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }

    /**
     * Runs keyword/designation search, scrolls to the notice period widget, compares UI rows
     * ({@code label}/{@code value}) with {@code talent/noticeperiod?searchId=} API, and verifies
     * UI notice-period percentages sum to approximately 100%.
     */
    public boolean verifyNoticePeriodDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef = new AtomicReference<>();
        registerNoticePeriodApiCollector(noticePeriodApiRef);

        System.out.println("\n========== Talent Pulse Notice Period Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyNoticePeriodDistributionOnCurrentPage(noticePeriodApiRef, currentUrl);
    }

    /** Listens for {@code talent/noticeperiod?searchId=} API and stores parsed rows. */
    public void registerNoticePeriodApiCollector(
            AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isNoticePeriodSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Notice period API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureNoticePeriodApiResponse(response.text(), url, noticePeriodApiRef);
            } catch (Exception e) {
                System.out.println("Notice period API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureNoticePeriodApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<NoticePeriodDistributionEntry> parsed = parseNoticePeriodDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::noticePeriodApiEntryHasRequiredFields)) {
                noticePeriodApiRef.set(parsed);
                System.out.println("Notice period API captured from: " + requestUrl);
                System.out.println("Notice period API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Notice period API parsed but missing fields on some rows: " + parsed);
                System.out.println("Notice period API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse notice period API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isNoticePeriodSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        return lower.contains(TALENT_NOTICE_PERIOD_API)
                || lower.contains("noticeperiod?")
                || lower.contains("noticeperiod&");
    }

    /** Parses {@code talent/noticeperiod?searchId=} ({@code label}, {@code value}, optional {@code percentage}). */
    private List<NoticePeriodDistributionEntry> parseNoticePeriodDistributionFromApi(JsonNode root) {
        return parseCompanyDistributionFromApi(root).stream()
                .map(row -> new NoticePeriodDistributionEntry(row.companyName, row.value, row.percentage))
                .collect(Collectors.toList());
    }

    private boolean noticePeriodApiEntryHasRequiredFields(NoticePeriodDistributionEntry api) {
        return api != null && !isBlank(api.label) && !isBlank(api.value);
    }

    private List<NoticePeriodDistributionEntry> waitForNoticePeriodApiDistribution(
            AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<NoticePeriodDistributionEntry> snap = noticePeriodApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return noticePeriodApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureNoticePeriod(
            AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef) {
        noticePeriodApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for notice period API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToNoticePeriodWidget();
    }

    public void scrollToNoticePeriodWidget() {
        Locator widget = page.locator(noticePeriodWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(noticePeriodWidgetLabel).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to notice period widget (chart-container widget grow).");
    }

    /** Reads notice period label, count, and percentage from the notice period chart widget. */
    public List<NoticePeriodDistributionEntry> captureUiNoticePeriodDistribution() {
        scrollToNoticePeriodWidget();

        List<NoticePeriodDistributionEntry> entries = captureUiNoticePeriodDistributionByRow();
        if (entries.isEmpty()) {
            entries = captureUiNoticePeriodDistributionByIndex();
        }
        System.out.println("UI notice period distribution (" + entries.size() + " rows): " + entries);
        return entries;
    }

    private List<NoticePeriodDistributionEntry> captureUiNoticePeriodDistributionByRow() {
        Locator rows = page.locator(noticePeriodDistributionRow);
        int rowCount = rows.count();
        List<NoticePeriodDistributionEntry> entries = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);
            String label = readLocatorTextIfPresent(row.locator(noticePeriodLabel));
            String value = readLocatorTextIfPresent(row.locator(noticePeriodCount));
            String percentage = readLocatorTextIfPresent(row.locator(noticePeriodPercent));
            if (!isBlank(label)) {
                entries.add(new NoticePeriodDistributionEntry(label, value, percentage));
            }
        }
        return entries;
    }

    private List<NoticePeriodDistributionEntry> captureUiNoticePeriodDistributionByIndex() {
        Locator labelLocators = page.locator(noticePeriodWidgetLabel);
        Locator countLocators = page.locator(noticePeriodWidgetCount);
        Locator percentLocators = page.locator(noticePeriodWidgetPercent);
        int rowCount = Math.min(labelLocators.count(),
                Math.min(countLocators.count(), percentLocators.count()));
        List<NoticePeriodDistributionEntry> entries = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            String label = labelLocators.nth(i).innerText().trim();
            String value = countLocators.nth(i).innerText().trim();
            String percentage = percentLocators.nth(i).innerText().trim();
            if (!isBlank(label)) {
                entries.add(new NoticePeriodDistributionEntry(label, value, percentage));
            }
        }
        return entries;
    }

    public boolean compareNoticePeriodDistribution(
            List<NoticePeriodDistributionEntry> uiRows,
            List<NoticePeriodDistributionEntry> apiRows,
            String currentUrl) {
        printNoticePeriodDistributionComparison(uiRows, apiRows, currentUrl);

        if (uiRows.isEmpty()) {
            System.out.println("FAIL -> UI notice period distribution is empty.");
            return false;
        }
        if (apiRows.isEmpty()) {
            System.out.println("FAIL -> Notice period API distribution is empty.");
            return false;
        }
        if (uiRows.size() != apiRows.size()) {
            System.out.println("WARNING: Notice period row count differs UI=" + uiRows.size()
                    + " API=" + apiRows.size());
        }

        Map<String, NoticePeriodDistributionEntry> apiByLabel = new LinkedHashMap<>();
        for (NoticePeriodDistributionEntry apiEntry : apiRows) {
            apiByLabel.put(normalizeNoticePeriodLabel(apiEntry.label), apiEntry);
        }

        boolean allMatched = true;
        for (NoticePeriodDistributionEntry uiEntry : uiRows) {
            NoticePeriodDistributionEntry apiEntry =
                    apiByLabel.get(normalizeNoticePeriodLabel(uiEntry.label));
            boolean rowMatch = apiEntry != null && noticePeriodEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.label
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (NoticePeriodDistributionEntry apiEntry : apiRows) {
            String key = normalizeNoticePeriodLabel(apiEntry.label);
            boolean foundInUi = uiRows.stream()
                    .anyMatch(ui -> normalizeNoticePeriodLabel(ui.label).equals(key));
            if (!foundInUi) {
                System.out.println("FAIL -> API notice period missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiRows.size() == apiRows.size();
    }

    /**
     * Sums UI notice-period percentages ({@code div.counts} 2nd span) and expects ~100%.
     */
    public boolean verifyUiNoticePeriodPercentagesSumToHundred(
            List<NoticePeriodDistributionEntry> uiRows) {
        if (uiRows == null || uiRows.isEmpty()) {
            System.out.println("FAIL -> Cannot verify percentage sum: UI notice period rows are empty.");
            return false;
        }
        double sum = 0.0;
        for (NoticePeriodDistributionEntry row : uiRows) {
            Double percent = parsePercentAsDouble(row.percentage);
            if (percent == null) {
                System.out.println("FAIL -> Invalid UI percentage for '" + row.label + "': " + row.percentage);
                return false;
            }
            sum += percent;
        }
        boolean ok = sum >= NOTICE_PERIOD_PERCENT_SUM_MIN && sum <= NOTICE_PERIOD_PERCENT_SUM_MAX;
        System.out.println(String.format(
                "Notice period UI percentage sum: %.2f%% | expected ~100%% (%.0f–%.0f) | %s",
                sum, NOTICE_PERIOD_PERCENT_SUM_MIN, NOTICE_PERIOD_PERCENT_SUM_MAX, ok ? "PASS" : "FAIL"));
        return ok;
    }

    private void printNoticePeriodDistributionComparison(
            List<NoticePeriodDistributionEntry> uiRows,
            List<NoticePeriodDistributionEntry> apiRows,
            String currentUrl) {
        System.out.println("\n----- Notice Period Distribution Comparison (UI vs API) -----");
        System.out.println(String.format("%-22s | %-10s | %-10s | %-10s | %s",
                "Notice Period", "UI Count", "API Count", "UI %", "Match"));
        System.out.println("------------------------------------------------------------------------------");

        Map<String, NoticePeriodDistributionEntry> apiByLabel = new LinkedHashMap<>();
        for (NoticePeriodDistributionEntry apiEntry : apiRows) {
            apiByLabel.put(normalizeNoticePeriodLabel(apiEntry.label), apiEntry);
        }

        for (NoticePeriodDistributionEntry uiEntry : uiRows) {
            NoticePeriodDistributionEntry apiEntry =
                    apiByLabel.get(normalizeNoticePeriodLabel(uiEntry.label));
            boolean match = apiEntry != null && noticePeriodEntryMatches(uiEntry, apiEntry);
            System.out.println(String.format("%-22s | %-10s | %-10s | %-10s | %s",
                    truncateForTable(uiEntry.label, 22),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "(missing)",
                    safeDisplay(uiEntry.percentage),
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("------------------------------------------------------------------------------\n");
    }

    private boolean noticePeriodEntryMatches(
            NoticePeriodDistributionEntry ui,
            NoticePeriodDistributionEntry api) {
        if (!noticePeriodApiEntryHasRequiredFields(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.value, api.value);
    }

    private String normalizeNoticePeriodLabel(String label) {
        if (label == null) {
            return "";
        }
        return label.replaceAll("\\s+", " ").trim().toLowerCase();
    }

    /**
     * Keyword-only search, scrolls to salary distribution, hovers chart dots, compares UI with
     * {@code talent/exp/details} API ({@code label}, {@code value}, {@code Median Salary}, {@code hike}).
     */
    public boolean verifySalaryDistributionAfterSearch(String keyword) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef = new AtomicReference<>();
        registerSalaryDetailsApiCollector(salaryDetailsApiRef);

        System.out.println("\n========== Talent Pulse Salary Distribution Verification START ==========");
        System.out.println("Keyword: " + keyword);

        fillKeywordsOnlyAndContinue(keyword);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifySalaryDistributionOnCurrentPage(salaryDetailsApiRef, currentUrl);
    }

    /**
     * {@link #fillKeywordsOnlyAndContinue(String)} (no designation) → Talent Pulse results → scroll to
     * {@code #talent-matrix-card-heading} → read cities / CTC / candidates per experience period → compare with
     * {@code talent/v1/location/details?searchId=} API ({@code label}, {@code buckets[]}).
     */
    public boolean verifyTalentMatrixAfterSearch(String keyword) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef = new AtomicReference<>();
        registerTalentMatrixDetailsApiCollector(talentMatrixApiRef);

        System.out.println("\n========== Talent Pulse Talent Matrix Verification START ==========");
        System.out.println("Keyword (designation skipped): " + keyword);

        fillKeywordsOnlyAndContinue(keyword);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyTalentMatrixOnCurrentPage(talentMatrixApiRef, currentUrl);
    }

    public void scrollToTalentMatrixWidget() {
        Locator heading = page.locator(talentMatrixHeading);
        heading.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        heading.scrollIntoViewIfNeeded();
        page.locator(talentMatrixWidget).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.locator(talentMatrixDataRowsContainer).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1500);
        System.out.println("Scrolled to Talent Matrix widget (#talent-matrix-card-heading).");
    }

    public boolean isTalentMatrixWidgetVisible() {
        return page.locator(talentMatrixWidget).first().isVisible();
    }

    public boolean isLocationSelectedInTalentMatrixFirstDropdown() {
        Locator loc = page.locator(talentMatrixFirstDimensionLabel + "[normalize-space()='Location']");
        return loc.first().isVisible();
    }

    public int getTalentMatrixDataRowCount() {
        return page.locator(talentMatrixDataRow).count();
    }

    /** Listens for {@code talent/location/details?searchId=} (or matrix details) API with city {@code buckets}. */
    public void registerTalentMatrixDetailsApiCollector(
            AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isTalentMatrixDetailsApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Talent Matrix details API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureTalentMatrixDetailsApiResponse(response.text(), url, talentMatrixApiRef);
            } catch (Exception e) {
                System.out.println("Talent Matrix API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureTalentMatrixDetailsApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<TalentMatrixCityEntry> parsed = parseTalentMatrixDetailsFromApi(root);
            if (!parsed.isEmpty()) {
                talentMatrixApiRef.set(parsed);
                System.out.println("Talent Matrix details API captured from: " + requestUrl);
                System.out.println("Talent Matrix API cities (" + parsed.size() + "): " + parsed);
                for (TalentMatrixCityEntry city : parsed) {
                    System.out.println("  " + city.cityName + " -> " + city.buckets);
                }
            }
        } catch (Exception e) {
            System.out.println("Failed to parse Talent Matrix API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isTalentMatrixDetailsApiUrl(String url) {
        if (url == null || !url.toLowerCase().contains("searchid")) {
            return false;
        }
        String lower = url.toLowerCase();
        if (lower.contains("exp/details") || lower.contains("talent/noticeperiod")) {
            return false;
        }
        return lower.contains("v1/location/details")
                || lower.contains("location/details")
                || lower.contains("matrix/details");
    }

    private List<TalentMatrixCityEntry> parseTalentMatrixDetailsFromApi(JsonNode root) {
        List<TalentMatrixCityEntry> parsed = new ArrayList<>();
        collectTalentMatrixCitiesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::talentMatrixCityHasBuckets)) {
            return parsed;
        }
        List<TalentMatrixCityEntry> best = new ArrayList<>();
        findBestTalentMatrixCityArrayInTree(root, best);
        return best.stream().filter(this::talentMatrixCityHasBuckets).collect(Collectors.toList());
    }

    private boolean talentMatrixCityHasBuckets(TalentMatrixCityEntry city) {
        return city != null && !isBlank(city.cityName) && !city.buckets.isEmpty();
    }

    private void collectTalentMatrixCitiesFromNode(JsonNode node, List<TalentMatrixCityEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            for (JsonNode item : node) {
                TalentMatrixCityEntry row = parseTalentMatrixCityFromObject(item);
                if (row != null) {
                    out.add(row);
                }
            }
            return;
        }
        if (node.isObject()) {
            TalentMatrixCityEntry row = parseTalentMatrixCityFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectTalentMatrixCitiesFromNode(entry.getValue(), out));
        }
    }

    private void findBestTalentMatrixCityArrayInTree(JsonNode node, List<TalentMatrixCityEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<TalentMatrixCityEntry> candidate = new ArrayList<>();
            for (JsonNode item : node) {
                TalentMatrixCityEntry row = parseTalentMatrixCityFromObject(item);
                if (row != null) {
                    candidate.add(row);
                }
            }
            long candidateWithBuckets = candidate.stream().filter(this::talentMatrixCityHasBuckets).count();
            long bestWithBuckets = best.stream().filter(this::talentMatrixCityHasBuckets).count();
            if (candidateWithBuckets > bestWithBuckets
                    || (candidateWithBuckets == bestWithBuckets && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestTalentMatrixCityArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestTalentMatrixCityArrayInTree(entry.getValue(), best));
        }
    }

    private TalentMatrixCityEntry parseTalentMatrixCityFromObject(JsonNode item) {
        if (item == null || !item.isObject() || !item.has("buckets")) {
            return null;
        }
        JsonNode bucketsNode = item.get("buckets");
        if (bucketsNode == null || !bucketsNode.isArray() || bucketsNode.size() == 0) {
            return null;
        }
        String id = firstJsonFieldTextIgnoreCase(item, "id");
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "city", "name", "location");
        }
        List<TalentMatrixBucketEntry> buckets = new ArrayList<>();
        for (JsonNode bucket : bucketsNode) {
            TalentMatrixBucketEntry parsedBucket = parseTalentMatrixBucketFromObject(bucket);
            if (parsedBucket != null) {
                buckets.add(parsedBucket);
            }
        }
        if (isBlank(label) || buckets.isEmpty()) {
            return null;
        }
        return new TalentMatrixCityEntry(id, label, buckets);
    }

    private TalentMatrixBucketEntry parseTalentMatrixBucketFromObject(JsonNode bucket) {
        if (bucket == null || !bucket.isObject()) {
            return null;
        }
        String period = firstJsonFieldTextIgnoreCase(bucket, "label");
        String candidates = firstJsonFieldTextIgnoreCase(bucket, "candidates", "candidateCount", "value", "count");
        if (isBlank(candidates) && bucket.has("candidates") && bucket.get("candidates").isNumber()) {
            candidates = bucket.get("candidates").asText();
        }
        String ctc = firstJsonFieldTextIgnoreCase(bucket, "ctc", "medianSalary", "medianCTC", "Median Salary");
        if (isBlank(period)) {
            return null;
        }
        return new TalentMatrixBucketEntry(period, candidates, ctc);
    }

    private List<TalentMatrixCityEntry> waitForTalentMatrixApiDistribution(
            AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<TalentMatrixCityEntry> snap = talentMatrixApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return talentMatrixApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureTalentMatrix(
            AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef) {
        talentMatrixApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for Talent Matrix details API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToTalentMatrixWidget();
    }

    /**
     * Reads city names, year-period columns, CTC and candidate count per cell from the Talent Matrix widget.
     */
    public List<TalentMatrixCellEntry> captureUiTalentMatrixGrid(List<TalentMatrixCityEntry> apiOrderHint) {
        Locator widget = page.locator(talentMatrixWidget);
        Locator rows = page.locator(talentMatrixDataRow);
        int rowCount = rows.count();
        if (rowCount == 0) {
            rows = page.locator(
                    "//div[@id='talentMatrix-widget']//div[contains(@class,'data-rows')]"
                            + "//div[contains(@class,'data-row')]");
            rowCount = rows.count();
        }
        if (rowCount == 0) {
            rows = page.locator("//div[contains(@class,'data-row')]");
            rowCount = rows.count();
            System.out.println("WARNING: Using page-wide data-row locator, count=" + rowCount);
        }
        System.out.println("Talent Matrix UI data rows found: " + rowCount);

        List<String> periodLabels = readTalentMatrixYearPeriodLabels(widget, apiOrderHint);
        System.out.println("Talent Matrix UI year periods (" + periodLabels.size() + "): " + periodLabels);

        List<TalentMatrixCellEntry> cells = new ArrayList<>();
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            Locator row = rows.nth(rowIndex);
            String cityName = readTalentMatrixCityNameFromRow(row);
            if (isBlank(cityName)) {
                System.out.println("WARNING: Skipping Talent Matrix row " + rowIndex + " — city name empty.");
                continue;
            }

            Locator dataCells = row.locator(talentMatrixDataCellRel);
            int cellCount = dataCells.count();
            for (int cellIndex = 0; cellIndex < cellCount; cellIndex++) {
                Locator cell = dataCells.nth(cellIndex);
                cell.scrollIntoViewIfNeeded();
                cell.hover();
                page.waitForTimeout(250);
                String ctc = readTalentMatrixCtcFromCell(cell);
                String candidates = readTalentMatrixCandidatesFromCell(cell);
                String period = cellIndex < periodLabels.size() ? periodLabels.get(cellIndex) : "";
                TalentMatrixBucketEntry apiBucket =
                        findTalentMatrixApiBucketByCityMetrics(apiOrderHint, cityName, candidates, ctc);
                if (apiBucket != null) {
                    period = apiBucket.periodLabel;
                }
                TalentMatrixCellEntry entry = new TalentMatrixCellEntry(cityName, period, candidates, ctc);
                cells.add(entry);
                System.out.println("UI Talent Matrix cell: " + entry);
            }
        }

        System.out.println("UI Talent Matrix flattened cells: " + cells.size());
        return cells;
    }

    private List<String> readTalentMatrixYearPeriodLabels(
            Locator widget,
            List<TalentMatrixCityEntry> apiOrderHint) {
        List<String> labels = new ArrayList<>();

        Locator headerCells = widget.locator(talentMatrixYearPeriodHeader);
        collectTalentMatrixPeriodLabelsFromLocators(headerCells, labels);

        if (labels.isEmpty()) {
            Locator altHeaders = widget.locator(
                    "xpath=.//div[contains(@class,'border-b-neutral-200') and contains(@class,'cell')]");
            collectTalentMatrixPeriodLabelsFromLocators(altHeaders, labels);
        }

        if (labels.isEmpty() && apiOrderHint != null && !apiOrderHint.isEmpty()) {
            TalentMatrixCityEntry sample = apiOrderHint.get(0);
            for (TalentMatrixBucketEntry bucket : sample.buckets) {
                if (!isBlank(bucket.periodLabel) && !labels.contains(bucket.periodLabel)) {
                    labels.add(bucket.periodLabel);
                }
            }
            System.out.println("Talent Matrix period labels from API bucket order: " + labels);
        }
        return labels;
    }

    private TalentMatrixBucketEntry findTalentMatrixApiBucketByCityMetrics(
            List<TalentMatrixCityEntry> apiCities,
            String cityName,
            String candidates,
            String ctc) {
        if (apiCities == null || isBlank(cityName)) {
            return null;
        }
        String cityKey = normalizeTalentMatrixCityName(cityName);
        for (TalentMatrixCityEntry city : apiCities) {
            if (!normalizeTalentMatrixCityName(city.cityName).equals(cityKey)) {
                continue;
            }
            List<TalentMatrixBucketEntry> matches = city.buckets.stream()
                    .filter(b -> metricValuesMatchTotalCandidates(candidates, b.candidates)
                            && metricValuesMatchCtc(ctc, b.ctc))
                    .collect(Collectors.toList());
            if (matches.size() == 1) {
                return matches.get(0);
            }
        }
        return null;
    }

    private void collectTalentMatrixPeriodLabelsFromLocators(Locator headers, List<String> labels) {
        int count = headers.count();
        for (int i = 0; i < count; i++) {
            String text = headers.nth(i).innerText().replaceAll("\\s+", " ").trim();
            if (!isBlank(text) && looksLikeTalentMatrixExperiencePeriod(text) && !labels.contains(text)) {
                labels.add(text);
            }
        }
    }

    private boolean looksLikeTalentMatrixExperiencePeriod(String text) {
        String normalized = text.replace('–', '-').toLowerCase();
        return normalized.matches(".*\\d+\\s*-\\s*\\d+.*")
                || normalized.contains("& above")
                || normalized.matches("\\d+\\s*\\+.*");
    }

    private String readTalentMatrixCityNameFromRow(Locator row) {
        Locator city = row.locator(talentMatrixCityNameRel).first();
        if (city.count() > 0) {
            String fromTitle = city.getAttribute("title");
            if (!isBlank(fromTitle)) {
                return fromTitle.replaceAll("\\s+", " ").trim();
            }
            return city.innerText().replaceAll("\\s+", " ").trim();
        }
        Locator labelCol = row.locator("xpath=.//div[contains(@class,'header-label')]//span").first();
        if (labelCol.count() > 0) {
            return labelCol.innerText().replaceAll("\\s+", " ").trim();
        }
        return "";
    }

    private String readTalentMatrixCtcFromCell(Locator cell) {
        Locator ctc = cell.locator(talentMatrixCellCtcRel);
        for (int i = 0; i < ctc.count(); i++) {
            String text = ctc.nth(i).innerText().replaceAll("\\s+", " ").trim();
            if (!isBlank(text) && text.matches(".*\\d.*")) {
                return text;
            }
        }
        return "";
    }

    private String readTalentMatrixCandidatesFromCell(Locator cell) {
        Locator count = cell.locator(talentMatrixCellCandidatesRel);
        int spanCount = count.count();
        for (int i = 0; i < spanCount; i++) {
            Locator span = count.nth(i);
            String classAttr = span.getAttribute("class");
            if (classAttr != null && classAttr.contains("opacity-0")) {
                continue;
            }
            String text = span.innerText().replaceAll("\\s+", " ").trim();
            if (!isBlank(text) && text.matches(".*\\d.*")) {
                return normalizeCommaSeparatedInteger(text);
            }
        }

        Locator fallback = cell.locator(talentMatrixCellCandidatesFallbackRel);
        for (int i = 0; i < fallback.count(); i++) {
            Locator span = fallback.nth(i);
            String classAttr = span.getAttribute("class");
            if (classAttr != null && classAttr.contains("opacity-0")) {
                continue;
            }
            String text = span.innerText().replaceAll("\\s+", " ").trim();
            if (!isBlank(text) && text.matches(".*\\d.*")) {
                return normalizeCommaSeparatedInteger(text);
            }
        }
        return "";
    }

    public boolean compareTalentMatrixGrid(
            List<TalentMatrixCellEntry> uiCells,
            List<TalentMatrixCityEntry> apiCities,
            String currentUrl) {
        List<TalentMatrixCellEntry> apiCells = flattenTalentMatrixApiCities(apiCities);
        printTalentMatrixComparison(uiCells, apiCells, currentUrl);

        if (uiCells.isEmpty()) {
            System.out.println("FAIL -> UI Talent Matrix grid is empty.");
            return false;
        }
        if (apiCells.isEmpty()) {
            System.out.println("FAIL -> Talent Matrix details API has no city/bucket data.");
            return false;
        }

        Map<String, TalentMatrixCellEntry> apiByKey = new LinkedHashMap<>();
        for (TalentMatrixCellEntry apiCell : apiCells) {
            apiByKey.put(talentMatrixCellKey(apiCell.cityName, apiCell.periodLabel), apiCell);
        }

        boolean allMatched = true;
        for (TalentMatrixCellEntry uiCell : uiCells) {
            TalentMatrixCellEntry apiCell = findApiCellForUiTalentMatrix(uiCell, apiCells, apiByKey);
            boolean rowMatch = apiCell != null && talentMatrixCellMatches(uiCell, apiCell);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiCell
                    + (apiCell != null ? " | API: " + apiCell : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (TalentMatrixCellEntry apiCell : apiCells) {
            String key = talentMatrixCellKey(apiCell.cityName, apiCell.periodLabel);
            boolean foundInUi = uiCells.stream()
                    .anyMatch(ui -> talentMatrixCellKey(ui.cityName, ui.periodLabel).equals(key));
            if (!foundInUi) {
                System.out.println("FAIL -> API Talent Matrix cell missing on UI: " + apiCell);
                allMatched = false;
            }
        }

        if (uiCells.size() != apiCells.size()) {
            System.out.println("WARNING: UI/API Talent Matrix cell count differs UI="
                    + uiCells.size() + " API=" + apiCells.size());
        }

        return allMatched && uiCells.size() == apiCells.size();
    }

    private List<TalentMatrixCellEntry> flattenTalentMatrixApiCities(List<TalentMatrixCityEntry> apiCities) {
        List<TalentMatrixCellEntry> flat = new ArrayList<>();
        if (apiCities == null) {
            return flat;
        }
        for (TalentMatrixCityEntry city : apiCities) {
            for (TalentMatrixBucketEntry bucket : city.buckets) {
                flat.add(new TalentMatrixCellEntry(
                        city.cityName, bucket.periodLabel, bucket.candidates, bucket.ctc));
            }
        }
        return flat;
    }

    private void printTalentMatrixComparison(
            List<TalentMatrixCellEntry> uiCells,
            List<TalentMatrixCellEntry> apiCells,
            String currentUrl) {
        System.out.println("\n----- Talent Matrix Comparison (UI grid vs API buckets) -----");
        System.out.println(String.format("%-14s | %-10s | %-8s | %-8s | %-10s | %-10s | %s",
                "City", "Period", "UI Cnt", "API Cnt", "UI CTC", "API CTC", "Match"));
        System.out.println("--------------------------------------------------------------------------------");

        Map<String, TalentMatrixCellEntry> apiByKey = new LinkedHashMap<>();
        for (TalentMatrixCellEntry apiCell : apiCells) {
            apiByKey.put(talentMatrixCellKey(apiCell.cityName, apiCell.periodLabel), apiCell);
        }

        for (TalentMatrixCellEntry uiCell : uiCells) {
            TalentMatrixCellEntry apiCell = findApiCellForUiTalentMatrix(uiCell, apiCells, apiByKey);
            boolean match = apiCell != null && talentMatrixCellMatches(uiCell, apiCell);
            System.out.println(String.format("%-14s | %-10s | %-8s | %-8s | %-10s | %-10s | %s",
                    truncateForTable(uiCell.cityName, 14),
                    truncateForTable(uiCell.periodLabel, 10),
                    safeDisplay(uiCell.candidates),
                    apiCell != null ? safeDisplay(apiCell.candidates) : "(miss)",
                    truncateForTable(uiCell.ctc, 10),
                    apiCell != null ? truncateForTable(apiCell.ctc, 10) : "(miss)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("--------------------------------------------------------------------------------\n");
    }

    private TalentMatrixCellEntry findApiCellForUiTalentMatrix(
            TalentMatrixCellEntry uiCell,
            List<TalentMatrixCellEntry> apiCells,
            Map<String, TalentMatrixCellEntry> apiByKey) {
        if (!isBlank(uiCell.periodLabel)) {
            TalentMatrixCellEntry byKey = apiByKey.get(
                    talentMatrixCellKey(uiCell.cityName, uiCell.periodLabel));
            if (byKey != null) {
                return byKey;
            }
        }
        String cityKey = normalizeTalentMatrixCityName(uiCell.cityName);
        List<TalentMatrixCellEntry> matches = apiCells.stream()
                .filter(api -> normalizeTalentMatrixCityName(api.cityName).equals(cityKey)
                        && metricValuesMatchTotalCandidates(uiCell.candidates, api.candidates)
                        && metricValuesMatchCtc(uiCell.ctc, api.ctc))
                .collect(Collectors.toList());
        return matches.size() == 1 ? matches.get(0) : null;
    }

    private boolean talentMatrixCellMatches(TalentMatrixCellEntry ui, TalentMatrixCellEntry api) {
        return metricValuesMatchTotalCandidates(ui.candidates, api.candidates)
                && metricValuesMatchCtc(ui.ctc, api.ctc);
    }

    private String talentMatrixCellKey(String cityName, String periodLabel) {
        return normalizeTalentMatrixCityName(cityName) + "|" + normalizeTalentMatrixPeriodLabel(periodLabel);
    }

    private String normalizeTalentMatrixCityName(String city) {
        if (city == null) {
            return "";
        }
        return city.replaceAll("\\s+", " ").trim().toLowerCase();
    }

    private String normalizeTalentMatrixPeriodLabel(String label) {
        if (label == null) {
            return "";
        }
        return label.replace('–', '-').replaceAll("\\s+", " ").trim().toLowerCase();
    }

    /** Listens for {@code talent/details?searchId=} API and stores parsed experience buckets. */
    public void registerSalaryDetailsApiCollector(
            AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isSalaryDetailsSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Salary details API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureSalaryDetailsApiResponse(response.text(), url, salaryDetailsApiRef);
            } catch (Exception e) {
                System.out.println("Salary details API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureSalaryDetailsApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<SalaryDistributionEntry> parsed = parseSalaryDetailsDistributionFromApi(root);
            if (!parsed.isEmpty()) {
                salaryDetailsApiRef.set(parsed);
                System.out.println("Salary details API captured from: " + requestUrl);
                System.out.println("Salary details API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Salary details API parsed but missing fields on some rows: " + parsed);
                System.out.println("Salary details API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse salary details API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isSalaryDetailsSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains("location/details")) {
            return false;
        }
        return lower.contains(TALENT_SALARY_DETAILS_API)
                || (lower.contains("talent/exp/details"))
                || (lower.contains("/exp/details?"))
                || (lower.contains("/details?") && lower.contains("/exp/") && !lower.contains("v1/location"));
    }

    private List<SalaryDistributionEntry> parseSalaryDetailsDistributionFromApi(JsonNode root) {
        List<SalaryDistributionEntry> parsed = new ArrayList<>();
        collectSalaryDetailsEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::salaryDistributionApiEntryHasRequiredFields)) {
            return selectBestSalaryDetailsRows(parsed);
        }
        collectSalaryDetailsEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::salaryDistributionApiEntryHasRequiredFields)) {
            return selectBestSalaryDetailsRows(parsed);
        }
        List<SalaryDistributionEntry> best = new ArrayList<>();
        findBestSalaryDetailsArrayInTree(root, best);
        return selectBestSalaryDetailsRows(best);
    }

    private void collectSalaryDetailsEntriesFromNamedArrays(JsonNode root, List<SalaryDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{
                    "details", "salaryDistribution", "salaryDetails", "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectSalaryDetailsEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry -> collectSalaryDetailsEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectSalaryDetailsEntriesFromArray(root, out);
        }
    }

    private List<SalaryDistributionEntry> selectBestSalaryDetailsRows(List<SalaryDistributionEntry> rows) {
        List<SalaryDistributionEntry> complete = rows.stream()
                .filter(this::salaryDistributionApiEntryHasRequiredFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectSalaryDetailsEntriesFromNode(JsonNode node, List<SalaryDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectSalaryDetailsEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            SalaryDistributionEntry row = parseSalaryDetailsEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectSalaryDetailsEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectSalaryDetailsEntriesFromArray(JsonNode array, List<SalaryDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            SalaryDistributionEntry row = parseSalaryDetailsEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void findBestSalaryDetailsArrayInTree(JsonNode node, List<SalaryDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<SalaryDistributionEntry> candidate = new ArrayList<>();
            collectSalaryDetailsEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream()
                    .filter(this::salaryDistributionApiEntryHasRequiredFields).count();
            long bestComplete = best.stream().filter(this::salaryDistributionApiEntryHasRequiredFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestSalaryDetailsArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestSalaryDetailsArrayInTree(entry.getValue(), best));
        }
    }

    private SalaryDistributionEntry parseSalaryDetailsEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "experience", "years", "yearLabel", "name");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "candidateCount", "cands");
        }
        String medianSalary = firstJsonFieldTextIgnoreCase(item,
                "Median Salary", "medianSalary", "median_salary", "medianCTC", "medianCtc", "currentCtc");
        String hikePercent = firstJsonFieldTextIgnoreCase(item,
                "hike", "expectedHike", "expected_hike", "expectedHikePercent");
        if (isBlank(label)) {
            return null;
        }
        return new SalaryDistributionEntry(label, value, medianSalary, "", hikePercent);
    }

    private boolean salaryDistributionApiEntryHasRequiredFields(SalaryDistributionEntry api) {
        return api != null && !isBlank(api.label) && !isBlank(api.value)
                && !isBlank(api.medianSalary) && !isBlank(api.hikePercent);
    }

    /** Experience bucket plotted on chart (API median and hike are available). */
    private boolean salaryDistributionApiHasChartData(SalaryDistributionEntry api) {
        return api != null && !isBlank(api.label) && !isBlank(api.value)
                && !isDashOrUnavailable(api.medianSalary)
                && !isBlank(api.hikePercent);
    }

    private static final class SalaryChartDot {
        final Locator locator;
        final double centerX;
        final double centerY;

        SalaryChartDot(Locator locator, double centerX, double centerY) {
            this.locator = locator;
            this.centerX = centerX;
            this.centerY = centerY;
        }
    }

    private List<SalaryDistributionEntry> waitForSalaryDetailsApiDistribution(
            AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<SalaryDistributionEntry> snap = salaryDetailsApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return salaryDetailsApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureSalaryDetails(
            AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef) {
        salaryDetailsApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for salary details API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToSalaryDistributionWidget();
    }

    public void scrollToSalaryDistributionWidget() {
        Locator heading = page.locator(salaryDistributionHeading);
        heading.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        heading.scrollIntoViewIfNeeded();
        page.locator(salaryDistributionWidget).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to salary distribution widget (#salary-distribution-heading).");
    }

    /**
     * Hovers {@code @name='Expected CTC'} dots (and {@code Current CTC} when needed), clusters by X-axis,
     * reads tooltip candidate count / median / expected CTC values, and aligns buckets to API.
     */
    public List<SalaryDistributionEntry> captureUiSalaryDistributionFromDotHover(
            List<SalaryDistributionEntry> apiOrderHint) {
        scrollToSalaryDistributionWidget();
        List<SalaryDistributionEntry> apiHint =
                apiOrderHint == null ? new ArrayList<>() : apiOrderHint;
        List<SalaryDistributionEntry> chartApiBuckets = apiHint.stream()
                .filter(this::salaryDistributionApiHasChartData)
                .collect(Collectors.toList());

        Locator widget = page.locator(salaryDistributionWidget);
        List<SalaryChartDot> expectedDots = toSalaryChartDots(widget.locator(salaryDistributionExpectedCtcDot));
        List<SalaryChartDot> currentDots = toSalaryChartDots(widget.locator(salaryDistributionCurrentCtcDot));

        System.out.println("Salary chart dots | expected=" + expectedDots.size()
                + ", current=" + currentDots.size());

        // Current-line dots align 1:1 with experience buckets; expected line may have extra dots at same X.
        List<List<SalaryChartDot>> clusters = !currentDots.isEmpty()
                ? clusterSalaryDotsByX(currentDots)
                : clusterSalaryDotsByX(expectedDots);

        List<SalaryDistributionEntry> rawRows = new ArrayList<>();
        for (int clusterIndex = 0; clusterIndex < clusters.size(); clusterIndex++) {
            List<SalaryChartDot> cluster = clusters.get(clusterIndex);
            double clusterX = cluster.stream().mapToDouble(d -> d.centerX).average().orElse(0);

            SalaryDistributionEntry merged = readSalaryTooltipForCluster(
                    widget, cluster, "Current CTC");

            if (isBlank(merged.medianSalary) || isBlank(merged.value) || isBlank(merged.expectedCtc)) {
                List<SalaryChartDot> expectedInCluster =
                        findExpectedDotsNearX(expectedDots, clusterX, SALARY_DOT_X_CLUSTER_PX);
                if (!expectedInCluster.isEmpty()) {
                    merged = mergeSalaryDistributionEntries(
                            merged, readSalaryTooltipForCluster(widget, expectedInCluster, "Expected CTC"));
                }
            }

            if (isBlank(merged.value) && isBlank(merged.medianSalary)) {
                continue;
            }

            SalaryDistributionEntry apiMatch = findApiBucketForUiSalary(chartApiBuckets, merged);
            if (apiMatch == null) {
                System.out.println("WARNING: No API bucket matched UI cluster " + clusterIndex
                        + " | UI: " + merged);
                continue;
            }

            SalaryDistributionEntry row = new SalaryDistributionEntry(
                    apiMatch.label,
                    merged.value,
                    merged.medianSalary,
                    merged.expectedCtc,
                    "");
            rawRows.add(row);
            System.out.println("UI salary bucket [" + apiMatch.label + "]: " + row);
        }

        List<SalaryDistributionEntry> rows = dedupeSalaryUiRowsAgainstApi(rawRows, chartApiBuckets);
        System.out.println("UI salary distribution (" + rows.size() + " chart buckets): " + rows);
        return rows;
    }

    private SalaryDistributionEntry readSalaryTooltipForCluster(
            Locator widget,
            List<SalaryChartDot> cluster,
            String lineLabel) {
        SalaryDistributionEntry merged = new SalaryDistributionEntry("", "", "", "", "");
        if (cluster.isEmpty()) {
            return merged;
        }
        SalaryChartDot dot = cluster.get(0);
        hoverSalaryDistributionDot(dot.locator);
        String tooltip = readVisibleSalaryDistributionTooltip(widget);
        System.out.println("Salary " + lineLabel + " tooltip [x=" + dot.centerX + "]: " + tooltip);
        merged = mergeSalaryDistributionEntries(merged, parseSalaryTooltipFromHover(tooltip));
        dismissSalaryChartTooltip();
        return merged;
    }

    /** Keeps the best-matching UI row per API experience label (avoids duplicate/wrong buckets). */
    private List<SalaryDistributionEntry> dedupeSalaryUiRowsAgainstApi(
            List<SalaryDistributionEntry> uiRows,
            List<SalaryDistributionEntry> chartApiBuckets) {
        Map<String, SalaryDistributionEntry> bestByLabel = new LinkedHashMap<>();
        Map<String, Integer> bestScoreByLabel = new LinkedHashMap<>();

        for (SalaryDistributionEntry ui : uiRows) {
            SalaryDistributionEntry api = findApiBucketForUiSalary(chartApiBuckets, ui);
            if (api == null) {
                continue;
            }
            String key = normalizeSalaryExperienceLabel(api.label);
            int score = salaryUiRowMatchScore(ui, api);
            Integer prevScore = bestScoreByLabel.get(key);
            if (prevScore == null || score > prevScore) {
                bestByLabel.put(key, new SalaryDistributionEntry(
                        api.label, ui.value, ui.medianSalary, ui.expectedCtc, ""));
                bestScoreByLabel.put(key, score);
            }
        }

        List<SalaryDistributionEntry> ordered = new ArrayList<>();
        for (SalaryDistributionEntry api : chartApiBuckets) {
            SalaryDistributionEntry ui = bestByLabel.get(normalizeSalaryExperienceLabel(api.label));
            if (ui != null) {
                ordered.add(ui);
            }
        }
        return ordered;
    }

    private int salaryUiRowMatchScore(SalaryDistributionEntry ui, SalaryDistributionEntry api) {
        int score = 0;
        if (metricValuesMatchTotalCandidates(ui.value, api.value)) {
            score += 4;
        }
        if (metricValuesMatchCtc(ui.medianSalary, api.medianSalary)) {
            score += 2;
        }
        if (salaryExpectedCtcMatches(ui.expectedCtc, api.medianSalary, api.hikePercent)) {
            score += 1;
        }
        return score;
    }

    private SalaryDistributionEntry parseSalaryTooltipFromHover(String tooltipText) {
        if (isBlank(tooltipText)) {
            return new SalaryDistributionEntry("", "", "", "", "");
        }
        String normalized = tooltipText.replaceAll("\\s+", " ").trim();
        String label = extractExperienceLabelFromTooltip(normalized);
        String candidates = extractCandidateCountFromTooltip(normalized);
        String currentCtc = extractCtcFromTooltip(normalized,
                "(?i)(?:current\\s*ctc|median\\s*(?:salary|ctc))[^₹\\d]*([₹\\s]*[\\d.]+\\s*(?:L|Lakhs)?)");
        String expectedCtc = extractExpectedCtcFromTooltip(normalized);
        return new SalaryDistributionEntry(label, candidates, currentCtc, expectedCtc, "");
    }

    private List<SalaryChartDot> toSalaryChartDots(Locator dots) {
        List<SalaryChartDot> result = new ArrayList<>();
        int count = dots.count();
        for (int i = 0; i < count; i++) {
            Locator dot = dots.nth(i);
            BoundingBox box = dot.boundingBox();
            if (box == null) {
                continue;
            }
            result.add(new SalaryChartDot(dot, box.x + box.width / 2.0, box.y + box.height / 2.0));
        }
        return result;
    }

    private List<List<SalaryChartDot>> clusterSalaryDotsByX(List<SalaryChartDot> dots) {
        if (dots.isEmpty()) {
            return new ArrayList<>();
        }
        List<SalaryChartDot> sorted = new ArrayList<>(dots);
        sorted.sort(Comparator.comparingDouble(d -> d.centerX));
        List<List<SalaryChartDot>> clusters = new ArrayList<>();
        List<SalaryChartDot> current = new ArrayList<>();
        current.add(sorted.get(0));
        for (int i = 1; i < sorted.size(); i++) {
            SalaryChartDot dot = sorted.get(i);
            double prevX = current.get(current.size() - 1).centerX;
            if (Math.abs(dot.centerX - prevX) <= SALARY_DOT_X_CLUSTER_PX) {
                current.add(dot);
            } else {
                clusters.add(new ArrayList<>(current));
                current.clear();
                current.add(dot);
            }
        }
        if (!current.isEmpty()) {
            clusters.add(current);
        }
        return clusters;
    }

    private List<SalaryChartDot> findExpectedDotsNearX(
            List<SalaryChartDot> expectedDots,
            double clusterX,
            double tolerancePx) {
        return expectedDots.stream()
                .filter(d -> Math.abs(d.centerX - clusterX) <= tolerancePx)
                .collect(Collectors.toList());
    }

    private List<String> extractAllCtcValuesFromTooltip(String tooltipText) {
        if (isBlank(tooltipText)) {
            return new ArrayList<>();
        }
        List<String> ctcs = new ArrayList<>();
        Matcher matcher = Pattern.compile("(?i)₹\\s*([\\d.]+)\\s*(?:L|Lakhs?)").matcher(tooltipText);
        while (matcher.find()) {
            ctcs.add("₹ " + matcher.group(1) + " L");
        }
        return ctcs;
    }

    /** Hovers inside the salary widget so Recharts receives {@code mousemove} on the chart surface. */
    private void hoverChartAtPosition(Locator widget, double clientX, double clientY) {
        BoundingBox box = widget.boundingBox();
        if (box != null) {
            double relX = Math.max(1, Math.min(box.width - 1, clientX - box.x));
            double relY = Math.max(1, Math.min(box.height - 1, clientY - box.y));
            widget.hover(new Locator.HoverOptions().setPosition(relX, relY));
            page.waitForTimeout(550);
            return;
        }
        page.mouse().move(clientX - 25, clientY - 25);
        page.mouse().move(clientX, clientY, new Mouse.MoveOptions().setSteps(6));
        page.waitForTimeout(550);
    }

    private String extractExpectedCtcFromTooltip(String tooltipText) {
        if (isBlank(tooltipText)) {
            return "";
        }
        String normalized = tooltipText.replaceAll("\\s+", " ").trim();
        return extractCtcFromTooltip(normalized, "(?i)expected\\s*ctc[^₹\\d]*([₹\\s]*[\\d.]+\\s*(?:L|Lakhs)?)");
    }

    private SalaryDistributionEntry findApiBucketForUiSalary(
            List<SalaryDistributionEntry> chartApiBuckets,
            SalaryDistributionEntry uiRow) {
        if (!isBlank(uiRow.label)) {
            String key = normalizeSalaryExperienceLabel(uiRow.label);
            List<SalaryDistributionEntry> byLabel = chartApiBuckets.stream()
                    .filter(api -> normalizeSalaryExperienceLabel(api.label).equals(key))
                    .collect(Collectors.toList());
            if (byLabel.size() == 1) {
                return byLabel.get(0);
            }
        }
        List<SalaryDistributionEntry> matches = chartApiBuckets.stream()
                .filter(api -> metricValuesMatchTotalCandidates(uiRow.value, api.value)
                        && metricValuesMatchCtc(uiRow.medianSalary, api.medianSalary))
                .collect(Collectors.toList());
        if (matches.size() == 1) {
            return matches.get(0);
        }
        return null;
    }

    private void dismissSalaryChartTooltip() {
        page.mouse().move(5, 5);
        page.waitForTimeout(200);
    }

    private double parseCtcToDouble(String ctc) {
        Double val = parseNumericFromCtc(ctc);
        return val == null ? 0.0 : val;
    }

    private void hoverSalaryDistributionDot(Locator dot) {
        dot.scrollIntoViewIfNeeded();
        BoundingBox box = dot.boundingBox();
        if (box == null) {
            throw new IllegalStateException("Could not get bounding box for salary distribution chart dot");
        }
        double cx = box.x + box.width / 2.0;
        double cy = box.y + box.height / 2.0;
        Locator widget = page.locator(salaryDistributionWidget);
        hoverChartAtPosition(widget, cx, cy);
    }

    private String readVisibleSalaryDistributionTooltip(Locator widget) {
        Locator tip = widget.locator(
                "xpath=.//div[contains(@class,'recharts-tooltip-wrapper')"
                        + " and contains(@style,'visibility: visible')]");
        tip.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return tip.first().innerText().trim();
    }

    private SalaryDistributionEntry mergeSalaryDistributionEntries(
            SalaryDistributionEntry existing,
            SalaryDistributionEntry partial) {
        return new SalaryDistributionEntry(
                !isBlank(existing.label) ? existing.label : partial.label,
                !isBlank(existing.value) ? existing.value : partial.value,
                !isBlank(existing.medianSalary) ? existing.medianSalary : partial.medianSalary,
                !isBlank(existing.expectedCtc) ? existing.expectedCtc : partial.expectedCtc,
                !isBlank(existing.hikePercent) ? existing.hikePercent : partial.hikePercent);
    }

    private String extractExperienceLabelFromTooltip(String text) {
        Matcher matcher = Pattern.compile("(\\d+\\s*[-–]\\s*\\d+)").matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        matcher = Pattern.compile("(\\d+\\s*\\+)").matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }

    private String extractCandidateCountFromTooltip(String text) {
        if (isBlank(text)) {
            return "";
        }
        // Tooltip uses thousands separators, e.g. "49,324 candidates" (not "324 candidates").
        Matcher matcher = Pattern.compile(
                "(?i)([\\d,]+)\\s*(?:%\\s*)?candidates?").matcher(text);
        if (matcher.find()) {
            return normalizeCommaSeparatedInteger(matcher.group(1));
        }
        matcher = Pattern.compile("(?i)candidates?[^\\d]*([\\d,]+)").matcher(text);
        if (matcher.find()) {
            return normalizeCommaSeparatedInteger(matcher.group(1));
        }
        matcher = Pattern.compile("(?i)candidate\\s*count[^\\d]*([\\d,]+)").matcher(text);
        if (matcher.find()) {
            return normalizeCommaSeparatedInteger(matcher.group(1));
        }
        return "";
    }

    /** Strips comma thousands separators so {@code 49,324} becomes {@code 49324}. */
    private String normalizeCommaSeparatedInteger(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        return raw.replace(",", "").trim();
    }

    private String extractCtcFromTooltip(String text, String pattern) {
        Matcher matcher = Pattern.compile(pattern).matcher(text);
        if (matcher.find()) {
            return matcher.group(1).replaceAll("\\s+", " ").trim();
        }
        return "";
    }

    public boolean compareSalaryDistribution(
            List<SalaryDistributionEntry> uiRows,
            List<SalaryDistributionEntry> apiRows,
            String currentUrl) {
        List<SalaryDistributionEntry> chartApiRows = apiRows.stream()
                .filter(this::salaryDistributionApiHasChartData)
                .collect(Collectors.toList());
        printSalaryDistributionComparison(uiRows, chartApiRows, currentUrl);

        if (uiRows.isEmpty()) {
            System.out.println("FAIL -> UI salary distribution is empty (no chart buckets captured).");
            return false;
        }
        if (chartApiRows.isEmpty()) {
            System.out.println("FAIL -> Salary details API has no chart buckets with median/hike data.");
            return false;
        }
        if (uiRows.size() != chartApiRows.size()) {
            System.out.println("WARNING: Chart bucket count differs UI=" + uiRows.size()
                    + " API(with chart data)=" + chartApiRows.size());
        }

        Map<String, SalaryDistributionEntry> apiByLabel = new LinkedHashMap<>();
        for (SalaryDistributionEntry apiEntry : chartApiRows) {
            apiByLabel.put(normalizeSalaryExperienceLabel(apiEntry.label), apiEntry);
        }

        boolean allMatched = true;
        for (SalaryDistributionEntry uiEntry : uiRows) {
            SalaryDistributionEntry apiEntry =
                    apiByLabel.get(normalizeSalaryExperienceLabel(uiEntry.label));
            boolean rowMatch = apiEntry != null && salaryDistributionEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.label
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (SalaryDistributionEntry apiEntry : chartApiRows) {
            String key = normalizeSalaryExperienceLabel(apiEntry.label);
            boolean foundInUi = uiRows.stream()
                    .anyMatch(ui -> normalizeSalaryExperienceLabel(ui.label).equals(key));
            if (!foundInUi) {
                System.out.println("FAIL -> API chart bucket missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        for (SalaryDistributionEntry apiEntry : apiRows) {
            if (!salaryDistributionApiHasChartData(apiEntry)) {
                System.out.println("SKIP -> No chart plotted for API bucket (median/hike unavailable): "
                        + apiEntry.label + " | value=" + apiEntry.value);
            }
        }

        return allMatched && uiRows.size() == chartApiRows.size();
    }

    private void printSalaryDistributionComparison(
            List<SalaryDistributionEntry> uiRows,
            List<SalaryDistributionEntry> apiRows,
            String currentUrl) {
        System.out.println("\n----- Salary Distribution Comparison (UI tooltip vs API) -----");
        System.out.println(String.format("%-10s | %-8s | %-8s | %-10s | %-10s | %-10s | %-10s | %-8s | %s",
                "Years", "UI Cnt", "API Cnt", "UI Median", "API Median", "UI ExpCTC", "API Exp*",
                "API Hike", "Match"));
        System.out.println("----------------------------------------------------------------------------------------------");

        Map<String, SalaryDistributionEntry> apiByLabel = new LinkedHashMap<>();
        for (SalaryDistributionEntry apiEntry : apiRows) {
            apiByLabel.put(normalizeSalaryExperienceLabel(apiEntry.label), apiEntry);
        }

        for (SalaryDistributionEntry uiEntry : uiRows) {
            SalaryDistributionEntry apiEntry =
                    apiByLabel.get(normalizeSalaryExperienceLabel(uiEntry.label));
            boolean match = apiEntry != null && salaryDistributionEntryMatches(uiEntry, apiEntry);
            String apiDerivedExpected = apiEntry != null
                    ? formatDerivedExpectedCtc(apiEntry.medianSalary, apiEntry.hikePercent) : "(miss)";
            System.out.println(String.format("%-10s | %-8s | %-8s | %-10s | %-10s | %-10s | %-10s | %-8s | %s",
                    truncateForTable(uiEntry.label, 10),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "(miss)",
                    truncateForTable(uiEntry.medianSalary, 10),
                    apiEntry != null ? truncateForTable(apiEntry.medianSalary, 10) : "(miss)",
                    truncateForTable(uiEntry.expectedCtc, 10),
                    truncateForTable(apiDerivedExpected, 10),
                    apiEntry != null ? safeDisplay(apiEntry.hikePercent) : "(miss)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("  * API Exp = Median Salary × (1 + hike%/100)");
        System.out.println("----------------------------------------------------------------------------------------------\n");
    }

    private String formatDerivedExpectedCtc(String medianSalary, String hikePercent) {
        Double median = parseNumericFromCtc(medianSalary);
        Double hike = parsePercentAsDouble(formatApiPercentage(hikePercent));
        if (median == null || hike == null) {
            return "-";
        }
        return String.format("₹ %.1fL", median * (1.0 + hike / 100.0));
    }

    private boolean salaryDistributionEntryMatches(
            SalaryDistributionEntry ui,
            SalaryDistributionEntry api) {
        if (!salaryDistributionApiHasChartData(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.value, api.value)
                && metricValuesMatchCtc(ui.medianSalary, api.medianSalary)
                && salaryExpectedCtcMatches(ui.expectedCtc, api.medianSalary, api.hikePercent);
    }

    /**
     * UI Expected CTC vs API: median × (1 + hike%/100), same formula as industry widget.
     */
    private boolean salaryExpectedCtcMatches(String uiExpectedCtc, String apiMedian, String apiHikePercent) {
        return industryExpectedCtcMatchesDerived(uiExpectedCtc, apiMedian, apiHikePercent);
    }

    private String normalizeSalaryExperienceLabel(String label) {
        if (label == null) {
            return "";
        }
        return label.replace('–', '-').replaceAll("\\s+", " ").trim().toLowerCase();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #industry-widget},
     * and compares UI industry rows with {@code talent/industry?searchId=} API.
     */
    public boolean verifyIndustryDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<IndustryDistributionEntry>> industryApiRef = new AtomicReference<>();
        registerIndustryApiCollector(industryApiRef);

        System.out.println("\n========== Talent Pulse Industry Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyIndustryDistributionOnCurrentPage(industryApiRef, currentUrl);
    }

    /** Listens for {@code talent/industry?searchId=} API and stores parsed industry rows. */
    public void registerIndustryApiCollector(AtomicReference<List<IndustryDistributionEntry>> industryApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isIndustrySearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Industry API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureIndustryApiResponse(response.text(), url, industryApiRef);
            } catch (Exception e) {
                System.out.println("Industry API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureIndustryApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<IndustryDistributionEntry>> industryApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<IndustryDistributionEntry> parsed = parseIndustryDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::industryEntryHasRequiredApiFields)) {
                industryApiRef.set(parsed);
                System.out.println("Industry API captured from: " + requestUrl);
                System.out.println("Industry API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Industry API parsed but missing fields on some rows: " + parsed);
                System.out.println("Industry API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse industry API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isIndustrySearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains(TALENT_INDUSTRY_API)) {
            return true;
        }
        return lower.contains("/industry?") || lower.contains("/industry&");
    }

    private List<IndustryDistributionEntry> parseIndustryDistributionFromApi(JsonNode root) {
        List<IndustryDistributionEntry> parsed = new ArrayList<>();
        collectIndustryEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::industryEntryHasRequiredApiFields)) {
            return selectBestIndustryRows(parsed);
        }
        collectIndustryEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::industryEntryHasRequiredApiFields)) {
            return selectBestIndustryRows(parsed);
        }
        List<IndustryDistributionEntry> best = new ArrayList<>();
        findBestIndustryArrayInTree(root, best);
        return selectBestIndustryRows(best);
    }

    private void collectIndustryEntriesFromNamedArrays(JsonNode root, List<IndustryDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{"industries", "industry", "industryDistribution", "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectIndustryEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry -> collectIndustryEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectIndustryEntriesFromArray(root, out);
        }
    }

    private List<IndustryDistributionEntry> selectBestIndustryRows(List<IndustryDistributionEntry> rows) {
        List<IndustryDistributionEntry> complete = rows.stream()
                .filter(this::industryEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectIndustryEntriesFromNode(JsonNode node, List<IndustryDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectIndustryEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            IndustryDistributionEntry row = parseIndustryEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectIndustryEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectIndustryEntriesFromArray(JsonNode array, List<IndustryDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            IndustryDistributionEntry row = parseIndustryEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void findBestIndustryArrayInTree(JsonNode node, List<IndustryDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<IndustryDistributionEntry> candidate = new ArrayList<>();
            collectIndustryEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::industryEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::industryEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestIndustryArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestIndustryArrayInTree(entry.getValue(), best));
        }
    }

    private IndustryDistributionEntry parseIndustryEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "industry", "name", "industryName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        String percent = firstJsonFieldTextIgnoreCase(item, "percentage");
        if (isBlank(percent)) {
            percent = firstJsonFieldText(item, "perc", "percent", "share", "pct");
        }
        String medianSalary = firstJsonFieldTextIgnoreCase(item,
                "Median Salary", "medianSalary", "median_salary", "medianCTC", "medianCtc", "ctc");
        String expectedCtc = firstJsonFieldTextIgnoreCase(item,
                "Expected CTC", "expectedCtc", "expectedCTC", "expCtc", "expectedSalary", "Expected Salary");
        String hikePercent = firstJsonFieldTextIgnoreCase(item,
                "hike", "expectedHike", "expected_hike", "expectedHikePercent");
        if (isBlank(label)) {
            return null;
        }
        return new IndustryDistributionEntry(
                label, value, formatApiPercentage(percent), medianSalary, expectedCtc, hikePercent);
    }

    private boolean industryEntryHasRequiredApiFields(IndustryDistributionEntry api) {
        if (api == null || isBlank(api.industryName) || isBlank(api.value) || isBlank(api.percentage)) {
            return false;
        }
        // When median CTC is unavailable, expected CTC/hike is not shown on UI — do not require hike on API.
        if (isMedianCtcUnavailable(api.medianSalary)) {
            return true;
        }
        return !isBlank(api.hikePercent);
    }

    private List<IndustryDistributionEntry> waitForIndustryApiDistribution(
            AtomicReference<List<IndustryDistributionEntry>> industryApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<IndustryDistributionEntry> snap = industryApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return industryApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureIndustry(
            AtomicReference<List<IndustryDistributionEntry>> industryApiRef) {
        industryApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for industry API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToIndustryWidget();
    }

    public void scrollToIndustryWidget() {
        Locator widget = page.locator(industryWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(industryDistributionRow).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to industry widget (#industry-widget).");
    }

    /** Reads industry rows from {@code #industry-widget} (name, count, %, median CTC, expected hike). */
    public List<IndustryDistributionEntry> captureUiIndustryDistribution() {
        scrollToIndustryWidget();

        Locator rows = page.locator(industryDistributionRow);
        int rowCount = rows.count();
        List<IndustryDistributionEntry> entries = new ArrayList<>();

        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);
            String industryName = readIndustryNameFromRow(row);
            String value = readLocatorTextIfPresent(row.locator(industryRowHasExpCtcValueSpan));
            String percentage = readLocatorTextIfPresent(row.locator(industryRowHasExpCtcPercentSpan));
            String medianSalary = readLocatorTextIfPresent(row.locator(industryRowMedianCtc));
            String expectedCtc = readLocatorTextIfPresent(row.locator(industryRowExpectedCtc));

            if (!isBlank(industryName)) {
                entries.add(new IndustryDistributionEntry(
                        industryName, value, percentage, medianSalary, expectedCtc, ""));
            }
        }
        System.out.println("UI industry distribution (" + entries.size() + " industries): " + entries);
        return entries;
    }

    public boolean compareIndustryDistribution(
            List<IndustryDistributionEntry> uiIndustries,
            List<IndustryDistributionEntry> apiIndustries,
            String currentUrl) {
        printIndustryDistributionComparison(uiIndustries, apiIndustries, currentUrl);

        if (uiIndustries.isEmpty()) {
            System.out.println("FAIL -> UI industry distribution is empty.");
            return false;
        }
        if (apiIndustries.isEmpty()) {
            System.out.println("FAIL -> Industry API distribution is empty.");
            return false;
        }
        if (uiIndustries.size() != apiIndustries.size()) {
            System.out.println("WARNING: Industry count differs UI=" + uiIndustries.size()
                    + " API=" + apiIndustries.size());
        }

        Map<String, IndustryDistributionEntry> apiByIndustry = buildIndustryApiLookup(apiIndustries);

        boolean allMatched = true;
        for (IndustryDistributionEntry uiEntry : uiIndustries) {
            IndustryDistributionEntry apiEntry = findApiIndustryEntry(uiEntry, apiByIndustry);
            boolean rowMatch = apiEntry != null && industryEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.industryName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (IndustryDistributionEntry apiEntry : apiIndustries) {
            boolean foundInUi = uiIndustries.stream()
                    .anyMatch(ui -> industriesMatchByName(ui.industryName, apiEntry.industryName));
            if (!foundInUi) {
                System.out.println("FAIL -> API industry missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiIndustries.size() == apiIndustries.size();
    }

    private Map<String, IndustryDistributionEntry> buildIndustryApiLookup(
            List<IndustryDistributionEntry> apiIndustries) {
        Map<String, IndustryDistributionEntry> apiByIndustry = new LinkedHashMap<>();
        for (IndustryDistributionEntry apiEntry : apiIndustries) {
            apiByIndustry.put(normalizeIndustryName(apiEntry.industryName), apiEntry);
        }
        return apiByIndustry;
    }

    private IndustryDistributionEntry findApiIndustryEntry(
            IndustryDistributionEntry uiEntry,
            Map<String, IndustryDistributionEntry> apiByIndustry) {
        if (uiEntry == null) {
            return null;
        }
        IndustryDistributionEntry exact = apiByIndustry.get(normalizeIndustryName(uiEntry.industryName));
        if (exact != null) {
            return exact;
        }
        for (IndustryDistributionEntry apiEntry : apiByIndustry.values()) {
            if (industriesMatchByName(uiEntry.industryName, apiEntry.industryName)) {
                return apiEntry;
            }
        }
        return null;
    }

    private boolean industriesMatchByName(String uiName, String apiName) {
        String ui = normalizeIndustryName(uiName);
        String api = normalizeIndustryName(apiName);
        return ui.equals(api) || api.startsWith(ui) || ui.startsWith(api);
    }

    private void printIndustryDistributionComparison(
            List<IndustryDistributionEntry> uiIndustries,
            List<IndustryDistributionEntry> apiIndustries,
            String currentUrl) {
        System.out.println("\n----- Industry Distribution Comparison (UI vs API) -----");
        System.out.println(String.format("%-28s | %-6s | %-6s | %-6s | %-6s | %-10s | %-10s | %-10s | %-8s | %s",
                "Industry", "UI Val", "API Val", "UI %", "API %", "UI Median", "API Median", "UI ExpCTC", "API Hike%", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------------------------------");

        Map<String, IndustryDistributionEntry> apiByIndustry = buildIndustryApiLookup(apiIndustries);

        for (IndustryDistributionEntry uiEntry : uiIndustries) {
            IndustryDistributionEntry apiEntry = findApiIndustryEntry(uiEntry, apiByIndustry);
            boolean skipMedianAndHike = apiEntry != null
                    && isMedianCtcUnavailable(uiEntry.medianSalary)
                    && isMedianCtcUnavailable(apiEntry.medianSalary);
            boolean match = apiEntry != null && industryEntryMatches(uiEntry, apiEntry);
            String expCtcDisplay = skipMedianAndHike ? "SKIP" : safeDisplay(uiEntry.expectedCtc);
            String apiHikeDisplay = skipMedianAndHike ? "SKIP"
                    : (apiEntry != null ? safeDisplay(apiEntry.hikePercent) : "-");
            System.out.println(String.format("%-28s | %-6s | %-6s | %-6s | %-6s | %-10s | %-10s | %-10s | %-8s | %s",
                    truncateForTable(uiEntry.industryName, 28),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "-",
                    safeDisplay(uiEntry.percentage),
                    apiEntry != null ? safeDisplay(apiEntry.percentage) : "-",
                    safeDisplay(uiEntry.medianSalary),
                    apiEntry != null ? safeDisplay(apiEntry.medianSalary) : "-",
                    expCtcDisplay,
                    apiHikeDisplay,
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("--------------------------------------------------------------------------------------------------------------------------\n");
    }

    private String truncateForTable(String text, int maxLen) {
        if (text == null || text.length() <= maxLen) {
            return text == null ? "" : text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }

    private boolean industryEntryMatches(IndustryDistributionEntry ui, IndustryDistributionEntry api) {
        if (!industryEntryHasRequiredApiFields(api)) {
            return false;
        }
        if (!metricValuesMatchTotalCandidates(ui.value, api.value)
                || !metricValuesMatchFemalePercent(ui.percentage, api.percentage)) {
            return false;
        }
        // No median CTC on UI or API — expected hike/CTC is not applicable; compare count and % only.
        if (isMedianCtcUnavailable(ui.medianSalary) && isMedianCtcUnavailable(api.medianSalary)) {
            System.out.println("INFO -> Skipping median/hike for " + ui.industryName
                    + " (median CTC is '-' or empty on UI and API)");
            return true;
        }
        return industryMedianSalaryMatches(ui.medianSalary, api.medianSalary)
                && industryExpectedCtcMatches(ui.expectedCtc, api);
    }

    private String readLocatorTextIfPresent(Locator locator) {
        if (locator.count() == 0) {
            return "";
        }
        return locator.first().innerText().trim();
    }

    /** Full industry label from {@code title} (visible text is often truncated). */
    private String readIndustryNameFromRow(Locator row) {
        Locator small = row.locator(industryRowName);
        if (small.count() > 0) {
            String fromTitle = readTitleOrText(small.first());
            if (!isBlank(fromTitle)) {
                return fromTitle;
            }
        }
        Locator large = row.locator(industryRowNameLarge);
        if (large.count() > 0) {
            return readTitleOrText(large.first());
        }
        return "";
    }

    private String readTitleOrText(Locator locator) {
        String title = locator.getAttribute("title");
        if (!isBlank(title)) {
            return decodeHtmlBasicEntities(title.trim());
        }
        String text = locator.textContent();
        return text == null ? "" : decodeHtmlBasicEntities(text.trim());
    }

    private String decodeHtmlBasicEntities(String value) {
        return value.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">");
    }

    /** Median CTC may be {@code -} when unavailable (UI and API). */
    private boolean industryMedianSalaryMatches(String uiMedian, String apiMedian) {
        if (isMedianCtcUnavailable(uiMedian) && isMedianCtcUnavailable(apiMedian)) {
            return true;
        }
        return metricValuesMatchCtc(uiMedian, apiMedian);
    }

    /**
     * UI {@code div.exp-ctc} is expected CTC (e.g. ₹ 11.8L). API {@code hike} is expected hike % (e.g. 17).
     * When API has no explicit expected CTC, derive: median × (1 + hike%/100) and compare to UI.
     */
    private boolean industryExpectedCtcMatches(String uiExpectedCtc, IndustryDistributionEntry api) {
        if (!isBlank(api.expectedCtc) && !isMedianCtcUnavailable(api.expectedCtc)) {
            return metricValuesMatchCtc(uiExpectedCtc, api.expectedCtc);
        }
        return industryExpectedCtcMatchesDerived(uiExpectedCtc, api.medianSalary, api.hikePercent);
    }

    private boolean industryExpectedCtcMatchesDerived(
            String uiExpectedCtc, String apiMedian, String apiHikePercent) {
        Double median = parseNumericFromCtc(apiMedian);
        Double hike = parsePercentAsDouble(formatApiPercentage(apiHikePercent));
        Double ui = parseNumericFromCtc(uiExpectedCtc);
        if (median == null || hike == null || ui == null) {
            return false;
        }
        double derivedExpectedCtc = median * (1.0 + hike / 100.0);
        boolean match = Math.abs(ui - derivedExpectedCtc) <= 0.25;
        if (!match) {
            System.out.println("INFO -> Expected CTC derive check: UI=" + uiExpectedCtc
                    + " | median=" + apiMedian + " | hike%=" + apiHikePercent
                    + " | derived=" + String.format("%.2f", derivedExpectedCtc)
                    + " | uiNumeric=" + ui);
        }
        return match;
    }

    private Double parseNumericFromCtc(String value) {
        if (isBlank(value) || isMedianCtcUnavailable(value)) {
            return null;
        }
        return parseNumericValue(ctcComparableValue(value));
    }

    private boolean isMedianCtcUnavailable(String value) {
        return isDashOrUnavailable(value);
    }

    private boolean isDashOrUnavailable(String value) {
        if (isBlank(value)) {
            return true;
        }
        String trimmed = value.trim();
        if ("-".equals(trimmed) || "—".equals(trimmed) || "n/a".equalsIgnoreCase(trimmed)
                || "null".equalsIgnoreCase(trimmed)) {
            return true;
        }
        // Institute tiles use "." when median / expected CTC is not shown.
        return ".".equals(trimmed) || "..".equals(trimmed) || "…".equals(trimmed);
    }

    private String normalizeIndustryName(String industry) {
        if (industry == null) {
            return "";
        }
        return industry.trim().toLowerCase();
    }

    /**
     * Runs keyword/designation search, verifies results URL, scrolls to {@code #designation-widget},
     * and compares UI designation rows with {@code talent/role?searchId=} API.
     */
    public boolean verifyDesignationDistributionAfterSearch(String keyword, String designation) throws Exception {
        resetStandardVerificationState();
        AtomicReference<List<DesignationDistributionEntry>> designationApiRef = new AtomicReference<>();
        registerRoleApiCollector(designationApiRef);

        System.out.println("\n========== Talent Pulse Designation Distribution Verification START ==========");
        System.out.println("Keyword   : " + keyword);
        System.out.println("Designation: " + designation);

        fillKeywordsDesignationAndContinue(keyword, designation);

        waitForTalentInsightsResultsPage();
        page.waitForURL(
                url -> url.contains("/pulse/talent"),
                new Page.WaitForURLOptions().setTimeout(60000));

        String currentUrl = page.url();
        System.out.println("Current URL: " + currentUrl);
        verifyTalentPulseResultsUrl(currentUrl);

        page.waitForTimeout(3000);
        return verifyDesignationDistributionOnCurrentPage(designationApiRef, currentUrl);
    }

    /** Listens for {@code talent/role?searchId=} API and stores parsed designation rows. */
    public void registerRoleApiCollector(AtomicReference<List<DesignationDistributionEntry>> designationApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (!isRoleSearchApiUrl(url)) {
                    return;
                }
                if (response.status() != 200) {
                    System.out.println("Role API non-200 (" + response.status() + "): " + url);
                    return;
                }
                tryCaptureRoleApiResponse(response.text(), url, designationApiRef);
            } catch (Exception e) {
                System.out.println("Role API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureRoleApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<DesignationDistributionEntry>> designationApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<DesignationDistributionEntry> parsed = parseDesignationDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::designationEntryHasRequiredApiFields)) {
                designationApiRef.set(parsed);
                System.out.println("Role API captured from: " + requestUrl);
                System.out.println("Role API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Role API parsed but missing fields on some rows: " + parsed);
                System.out.println("Role API raw sample: "
                        + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse role API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isRoleSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        if (!lower.contains("searchid")) {
            return false;
        }
        if (lower.contains(TALENT_ROLE_API)) {
            return true;
        }
        return lower.contains("/role?") || lower.contains("/role&");
    }

    private List<DesignationDistributionEntry> parseDesignationDistributionFromApi(JsonNode root) {
        List<DesignationDistributionEntry> parsed = new ArrayList<>();
        collectDesignationEntriesFromNamedArrays(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::designationEntryHasRequiredApiFields)) {
            return selectBestDesignationRows(parsed);
        }
        collectDesignationEntriesFromNode(root, parsed);
        if (!parsed.isEmpty() && parsed.stream().anyMatch(this::designationEntryHasRequiredApiFields)) {
            return selectBestDesignationRows(parsed);
        }
        List<DesignationDistributionEntry> best = new ArrayList<>();
        findBestDesignationArrayInTree(root, best);
        return selectBestDesignationRows(best);
    }

    private void collectDesignationEntriesFromNamedArrays(JsonNode root, List<DesignationDistributionEntry> out) {
        if (root == null) {
            return;
        }
        if (root.isObject()) {
            for (String key : new String[]{
                    "roles", "role", "designations", "designation", "designationDistribution",
                    "data", "result", "results"}) {
                if (root.has(key) && root.get(key).isArray()) {
                    collectDesignationEntriesFromArray(root.get(key), out);
                }
            }
            root.fields().forEachRemaining(entry ->
                    collectDesignationEntriesFromNamedArrays(entry.getValue(), out));
        } else if (root.isArray()) {
            collectDesignationEntriesFromArray(root, out);
        }
    }

    private List<DesignationDistributionEntry> selectBestDesignationRows(
            List<DesignationDistributionEntry> rows) {
        List<DesignationDistributionEntry> complete = rows.stream()
                .filter(this::designationEntryHasRequiredApiFields)
                .collect(Collectors.toList());
        if (!complete.isEmpty()) {
            return complete;
        }
        return rows;
    }

    private void collectDesignationEntriesFromNode(JsonNode node, List<DesignationDistributionEntry> out) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            collectDesignationEntriesFromArray(node, out);
            return;
        }
        if (node.isObject()) {
            DesignationDistributionEntry row = parseDesignationEntryFromObject(node);
            if (row != null) {
                out.add(row);
            }
            node.fields().forEachRemaining(entry -> collectDesignationEntriesFromNode(entry.getValue(), out));
        }
    }

    private void collectDesignationEntriesFromArray(JsonNode array, List<DesignationDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            DesignationDistributionEntry row = parseDesignationEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private void findBestDesignationArrayInTree(JsonNode node, List<DesignationDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<DesignationDistributionEntry> candidate = new ArrayList<>();
            collectDesignationEntriesFromArray(node, candidate);
            long candidateComplete = candidate.stream().filter(this::designationEntryHasRequiredApiFields).count();
            long bestComplete = best.stream().filter(this::designationEntryHasRequiredApiFields).count();
            if (candidateComplete > bestComplete
                    || (candidateComplete == bestComplete && candidate.size() > best.size())) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestDesignationArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> findBestDesignationArrayInTree(entry.getValue(), best));
        }
    }

    private DesignationDistributionEntry parseDesignationEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        String label = firstJsonFieldTextIgnoreCase(item, "label");
        if (isBlank(label)) {
            label = firstJsonFieldText(item, "designation", "role", "name", "designationName", "roleName");
        }
        String value = firstJsonFieldTextIgnoreCase(item, "value");
        if (isBlank(value)) {
            value = firstJsonFieldText(item, "count", "candidates", "cands", "candidateCount");
        }
        String percent = firstJsonFieldTextIgnoreCase(item, "percentage");
        if (isBlank(percent)) {
            percent = firstJsonFieldText(item, "perc", "percent", "share", "pct");
        }
        String medianSalary = firstJsonFieldTextIgnoreCase(item,
                "Median", "Median Salary", "medianSalary", "median_salary", "medianCTC", "medianCtc", "ctc");
        String expectedCtc = firstJsonFieldTextIgnoreCase(item,
                "Expected CTC", "expectedCtc", "expectedCTC", "expCtc", "expectedSalary", "Expected Salary");
        String hikePercent = firstJsonFieldTextIgnoreCase(item,
                "hike", "expectedHike", "expected_hike", "expectedHikePercent");
        if (isBlank(label)) {
            return null;
        }
        return new DesignationDistributionEntry(
                label, value, formatApiPercentage(percent), medianSalary, expectedCtc, hikePercent);
    }

    private boolean designationEntryHasRequiredApiFields(DesignationDistributionEntry api) {
        if (api == null || isBlank(api.designationName) || isBlank(api.value) || isBlank(api.percentage)) {
            return false;
        }
        if (isMedianCtcUnavailable(api.medianSalary)) {
            return true;
        }
        return !isBlank(api.hikePercent);
    }

    private List<DesignationDistributionEntry> waitForDesignationApiDistribution(
            AtomicReference<List<DesignationDistributionEntry>> designationApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<DesignationDistributionEntry> snap = designationApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return designationApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureDesignation(
            AtomicReference<List<DesignationDistributionEntry>> designationApiRef) {
        designationApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for role API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToDesignationWidget();
    }

    public void scrollToDesignationWidget() {
        Locator widget = page.locator(designationWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(designationDistributionRow).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        page.waitForTimeout(1000);
        System.out.println("Scrolled to designation widget (#designation-widget).");
    }

    /**
     * Reads designation rows from {@code #designation-widget}: name, count, %, median CTC, expected CTC.
     * Uses industry-style row DOM ({@code d-candidates}, {@code has-exp-ctc}) and bar-hover tooltip fallback.
     */
    public List<DesignationDistributionEntry> captureUiDesignationDistribution() {
        scrollToDesignationWidget();

        Locator rows = page.locator(designationDistributionRow);
        int rowCount = rows.count();
        List<DesignationDistributionEntry> entries = new ArrayList<>();

        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);
            String designationName = readDesignationNameFromRow(row);
            if (isBlank(designationName)) {
                continue;
            }

            String percentage = readDesignationPercentFromRow(row);
            DesignationDistributionEntry fromHover = readDesignationMetricsFromRowHover(row);
            String value = fromHover.value;
            String medianSalary = fromHover.medianSalary;
            String expectedCtc = fromHover.expectedCtc;
            if (isBlank(percentage)) {
                percentage = fromHover.percentage;
            }

            entries.add(new DesignationDistributionEntry(
                    designationName, value, percentage, medianSalary, expectedCtc, ""));
        }
        System.out.println("UI designation distribution (" + entries.size() + " rows): " + entries);
        return entries;
    }

    private DesignationDistributionEntry readDesignationMetricsFromRowHover(Locator row) {
        String value = "";
        String percentage = "";
        String medianSalary = "";
        String expectedCtc = "";

        row.scrollIntoViewIfNeeded();
        hoverDesignationRowForTooltip(row);
        page.waitForTimeout(900);

        value = readLocatorTextIfPresent(row.locator(designationRowHasExpCtcValueSpan));
        if (isBlank(value)) {
            value = readDesignationCandidateCountFromRow(row);
        }
        percentage = readLocatorTextIfPresent(row.locator(designationRowHasExpCtcPercentSpan));
        if (isBlank(percentage)) {
            percentage = readDesignationPercentFromRow(row);
        }
        medianSalary = readLocatorTextIfPresent(row.locator(designationRowMedianCtc));
        expectedCtc = readLocatorTextIfPresent(row.locator(designationRowExpectedCtc));

        String tooltipText = readDesignationWidgetTooltipText();
        if (!isBlank(tooltipText)) {
            DesignationDistributionEntry fromTip = parseDesignationRowTooltip(tooltipText);
            if (isBlank(value)) {
                value = fromTip.value;
            }
            if (isBlank(percentage)) {
                percentage = fromTip.percentage;
            }
            if (isBlank(medianSalary)) {
                medianSalary = fromTip.medianSalary;
            }
            if (isBlank(expectedCtc)) {
                expectedCtc = fromTip.expectedCtc;
            }
        }

        if (isBlank(value) || isBlank(medianSalary) || isBlank(expectedCtc)) {
            String rowText = row.innerText().replaceAll("\\s+", " ");
            DesignationDistributionEntry fromRowText = parseDesignationRowTooltip(rowText);
            if (isBlank(value)) {
                value = fromRowText.value;
            }
            if (isBlank(percentage)) {
                percentage = fromRowText.percentage;
            }
            if (isBlank(medianSalary)) {
                medianSalary = fromRowText.medianSalary;
            }
            if (isBlank(expectedCtc)) {
                expectedCtc = fromRowText.expectedCtc;
            }
        }

        dismissDesignationRowTooltip();
        return new DesignationDistributionEntry("", value, percentage, medianSalary, expectedCtc, "");
    }

    /** Hovers {@code li.tuple.info} row (and its bar) to reveal count / median / expected CTC. */
    private void hoverDesignationRowForTooltip(Locator row) {
        Locator bar = row.locator(designationRowBar);
        if (bar.count() > 0) {
            bar.first().hover(new Locator.HoverOptions().setForce(true));
        } else {
            row.hover(new Locator.HoverOptions().setForce(true));
        }
    }

    private String readDesignationWidgetTooltipText() {
        Locator tip = page.locator(designationWidgetTooltip);
        if (tip.count() > 0) {
            try {
                tip.first().waitFor(new Locator.WaitForOptions()
                        .setState(WaitForSelectorState.VISIBLE)
                        .setTimeout(3000));
                return tip.first().innerText().trim();
            } catch (Exception ignored) {
                if (tip.first().isVisible()) {
                    return tip.first().innerText().trim();
                }
            }
        }
        Locator roleTip = page.locator("[role='tooltip']");
        if (roleTip.count() > 0 && roleTip.first().isVisible()) {
            return roleTip.first().innerText().trim();
        }
        Locator visible = page.locator(
                "//div[contains(@class,'recharts-tooltip-wrapper') and contains(@style,'visibility: visible')]");
        if (visible.count() > 0) {
            return visible.first().innerText().trim();
        }
        Locator widgetPopup = page.locator(
                designationWidget + "//div[contains(@class,'tooltip') or contains(@class,'popover')]");
        if (widgetPopup.count() > 0 && widgetPopup.first().isVisible()) {
            return widgetPopup.first().innerText().trim();
        }
        return "";
    }

    private void dismissDesignationRowTooltip() {
        page.mouse().move(5, 5);
        page.waitForTimeout(200);
    }

    private DesignationDistributionEntry parseDesignationRowTooltip(String tooltipText) {
        if (isBlank(tooltipText)) {
            return new DesignationDistributionEntry("", "", "", "", "", "");
        }
        String normalized = tooltipText.replaceAll("\\s+", " ").trim();
        String candidates = extractCandidateCountFromTooltip(normalized);
        if (isBlank(candidates)) {
            Matcher countMatcher = Pattern.compile("(?i)(?:^|\\s)([\\d,]+)\\s*(?:candidates?|$)").matcher(normalized);
            if (countMatcher.find()) {
                candidates = normalizeCommaSeparatedInteger(countMatcher.group(1));
            }
        }
        String percentRaw = "";
        Matcher pctMatcher = Pattern.compile("(?i)([\\d.]+)\\s*%").matcher(normalized);
        if (pctMatcher.find()) {
            percentRaw = pctMatcher.group(1) + "%";
        }
        String medianSalary = extractCtcFromTooltip(normalized,
                "(?i)(?:median\\s*(?:salary|ctc)|current\\s*ctc)[^₹\\d]*([₹\\s]*[\\d.]+\\s*(?:L|Lakhs)?)");
        if (isBlank(medianSalary)) {
            medianSalary = extractCtcFromTooltip(normalized,
                    "(?i)median[^₹\\d]*([₹\\s]*[\\d.]+\\s*(?:L|Lakhs)?)");
        }
        if (isBlank(medianSalary)) {
            medianSalary = extractLooseCtcTokenAfterLabel(normalized, "median");
        }
        String expectedCtc = extractExpectedCtcFromTooltip(normalized);
        if (isBlank(expectedCtc)) {
            expectedCtc = extractLooseCtcTokenAfterLabel(normalized, "expected");
        }
        return new DesignationDistributionEntry(
                "", candidates, normalizeUiPercentage(percentRaw), medianSalary, expectedCtc, "");
    }

    /** Finds values like {@code 5.7L} near {@code median} / {@code expected} labels in row or tooltip text. */
    private String extractLooseCtcTokenAfterLabel(String text, String labelKeyword) {
        if (isBlank(text)) {
            return "";
        }
        Matcher matcher = Pattern.compile(
                "(?i)" + labelKeyword + "[^\\d₹]*([₹\\s]*[\\d.]+\\s*L)",
                Pattern.CASE_INSENSITIVE).matcher(text);
        if (matcher.find()) {
            return matcher.group(1).replaceAll("\\s+", " ").trim();
        }
        return "";
    }

    private String readDesignationCandidateCountFromRow(Locator row) {
        String fromDCandidates = readLocatorTextIfPresent(row.locator(designationRowDCandidates));
        if (!isBlank(fromDCandidates)) {
            return extractNumericCountFromDesignationText(fromDCandidates);
        }
        String fromCands = readLocatorTextIfPresent(row.locator(designationRowCands));
        if (!isBlank(fromCands)) {
            return extractNumericCountFromDesignationText(fromCands);
        }
        String fromHasExp = readLocatorTextIfPresent(row.locator(designationRowHasExpCtcValueSpan));
        if (!isBlank(fromHasExp)) {
            return extractNumericCountFromDesignationText(fromHasExp);
        }
        return "";
    }

    private String extractNumericCountFromDesignationText(String text) {
        if (isBlank(text)) {
            return "";
        }
        String fromTooltip = extractCandidateCountFromTooltip(text.replaceAll("\\s+", " "));
        if (!isBlank(fromTooltip)) {
            return fromTooltip;
        }
        return normalizeCommaSeparatedInteger(text.replaceAll("[^0-9,]", "").trim());
    }

    private String readDesignationNameFromRow(Locator row) {
        Locator nameSpan = row.locator(designationRowName);
        if (nameSpan.count() > 0) {
            String fromTitle = readTitleOrText(nameSpan.first());
            if (!isBlank(fromTitle)) {
                return fromTitle;
            }
        }
        Locator nameDiv = row.locator(designationRowNameDiv);
        if (nameDiv.count() > 0) {
            return readTitleOrText(nameDiv.first());
        }
        return "";
    }

    private String readDesignationPercentFromRow(Locator row) {
        String fromDim = readLocatorTextIfPresent(row.locator(designationRowPercentDim));
        if (!isBlank(fromDim)) {
            return normalizeUiPercentage(fromDim);
        }
        String fromHasExp = readLocatorTextIfPresent(row.locator(designationRowHasExpCtcPercentSpan));
        if (!isBlank(fromHasExp)) {
            return normalizeUiPercentage(fromHasExp);
        }
        String fromPerc = readLocatorTextIfPresent(row.locator(designationRowPerc));
        if (!isBlank(fromPerc)) {
            return normalizeUiPercentage(fromPerc);
        }
        String fromFlex = readLocatorTextIfPresent(row.locator(designationRowPercentFlex));
        if (!isBlank(fromFlex)) {
            return normalizeUiPercentage(fromFlex);
        }
        String fromBar = readLocatorTextIfPresent(row.locator(designationRowPercentBar));
        if (!isBlank(fromBar)) {
            return normalizeUiPercentage(fromBar);
        }
        return "";
    }

    /** Strips parentheses and normalizes UI percent text, e.g. {@code (74%)} → {@code 74%}. */
    private String normalizeUiPercentage(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String cleaned = raw.replace("(", "").replace(")", "").trim();
        return formatApiPercentage(cleaned);
    }

    public boolean compareDesignationDistribution(
            List<DesignationDistributionEntry> uiDesignations,
            List<DesignationDistributionEntry> apiDesignations,
            String currentUrl) {
        printDesignationDistributionComparison(uiDesignations, apiDesignations, currentUrl);

        if (uiDesignations.isEmpty()) {
            System.out.println("FAIL -> UI designation distribution is empty.");
            return false;
        }
        if (apiDesignations.isEmpty()) {
            System.out.println("FAIL -> Role API designation distribution is empty.");
            return false;
        }
        if (uiDesignations.size() != apiDesignations.size()) {
            System.out.println("WARNING: Designation count differs UI=" + uiDesignations.size()
                    + " API=" + apiDesignations.size());
        }

        Map<String, DesignationDistributionEntry> apiByDesignation =
                buildDesignationApiLookup(apiDesignations);

        boolean allMatched = true;
        for (DesignationDistributionEntry uiEntry : uiDesignations) {
            DesignationDistributionEntry apiEntry = findApiDesignationEntry(uiEntry, apiByDesignation);
            boolean rowMatch = apiEntry != null && designationEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.designationName
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (DesignationDistributionEntry apiEntry : apiDesignations) {
            boolean foundInUi = uiDesignations.stream()
                    .anyMatch(ui -> designationsMatchByName(ui.designationName, apiEntry.designationName));
            if (!foundInUi) {
                System.out.println("FAIL -> API designation missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiDesignations.size() == apiDesignations.size();
    }

    private Map<String, DesignationDistributionEntry> buildDesignationApiLookup(
            List<DesignationDistributionEntry> apiDesignations) {
        Map<String, DesignationDistributionEntry> apiByDesignation = new LinkedHashMap<>();
        for (DesignationDistributionEntry apiEntry : apiDesignations) {
            apiByDesignation.put(normalizeDesignationName(apiEntry.designationName), apiEntry);
        }
        return apiByDesignation;
    }

    private DesignationDistributionEntry findApiDesignationEntry(
            DesignationDistributionEntry uiEntry,
            Map<String, DesignationDistributionEntry> apiByDesignation) {
        if (uiEntry == null) {
            return null;
        }
        DesignationDistributionEntry exact =
                apiByDesignation.get(normalizeDesignationName(uiEntry.designationName));
        if (exact != null) {
            return exact;
        }
        for (DesignationDistributionEntry apiEntry : apiByDesignation.values()) {
            if (designationsMatchByName(uiEntry.designationName, apiEntry.designationName)) {
                return apiEntry;
            }
        }
        return null;
    }

    private boolean designationsMatchByName(String uiName, String apiName) {
        String ui = normalizeDesignationName(uiName);
        String api = normalizeDesignationName(apiName);
        return ui.equals(api) || api.startsWith(ui) || ui.startsWith(api);
    }

    private void printDesignationDistributionComparison(
            List<DesignationDistributionEntry> uiDesignations,
            List<DesignationDistributionEntry> apiDesignations,
            String currentUrl) {
        System.out.println("\n----- Designation Distribution Comparison (UI vs talent/role API) -----");
        System.out.println(String.format("%-28s | %-8s | %-8s | %-6s | %-6s | %-10s | %-10s | %-10s | %-8s | %s",
                "Designation", "UI Val", "API Val", "UI %", "API %", "UI Median", "API Median", "UI ExpCTC", "API Hike%", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------------------------------");

        Map<String, DesignationDistributionEntry> apiByDesignation =
                buildDesignationApiLookup(apiDesignations);

        for (DesignationDistributionEntry uiEntry : uiDesignations) {
            DesignationDistributionEntry apiEntry = findApiDesignationEntry(uiEntry, apiByDesignation);
            boolean skipMedianAndHike = apiEntry != null
                    && isMedianCtcUnavailable(uiEntry.medianSalary)
                    && isMedianCtcUnavailable(apiEntry.medianSalary);
            boolean match = apiEntry != null && designationEntryMatches(uiEntry, apiEntry);
            String expCtcDisplay = skipMedianAndHike ? "SKIP" : safeDisplay(uiEntry.expectedCtc);
            String apiHikeDisplay = skipMedianAndHike ? "SKIP"
                    : (apiEntry != null ? safeDisplay(apiEntry.hikePercent) : "-");
            System.out.println(String.format("%-28s | %-8s | %-8s | %-6s | %-6s | %-10s | %-10s | %-10s | %-8s | %s",
                    truncateForTable(uiEntry.designationName, 28),
                    safeDisplay(uiEntry.value),
                    apiEntry != null ? safeDisplay(apiEntry.value) : "-",
                    safeDisplay(uiEntry.percentage),
                    apiEntry != null ? safeDisplay(apiEntry.percentage) : "-",
                    safeDisplay(uiEntry.medianSalary),
                    apiEntry != null ? safeDisplay(apiEntry.medianSalary) : "-",
                    expCtcDisplay,
                    apiHikeDisplay,
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("--------------------------------------------------------------------------------------------------------------------------\n");
    }

    private boolean designationEntryMatches(
            DesignationDistributionEntry ui, DesignationDistributionEntry api) {
        if (!designationEntryHasRequiredApiFields(api)) {
            return false;
        }
        if (!metricValuesMatchTotalCandidates(ui.value, api.value)
                || !metricValuesMatchFemalePercent(ui.percentage, api.percentage)) {
            return false;
        }
        if (isMedianCtcUnavailable(ui.medianSalary) && isMedianCtcUnavailable(api.medianSalary)) {
            System.out.println("INFO -> Skipping median/hike for " + ui.designationName
                    + " (median CTC is '-' or empty on UI and API)");
            return true;
        }
        return designationMedianSalaryMatches(ui.medianSalary, api.medianSalary)
                && designationExpectedCtcMatches(ui.expectedCtc, api);
    }

    private boolean designationMedianSalaryMatches(String uiMedian, String apiMedian) {
        if (isMedianCtcUnavailable(uiMedian) && isMedianCtcUnavailable(apiMedian)) {
            return true;
        }
        return metricValuesMatchCtc(uiMedian, apiMedian);
    }

    private boolean designationExpectedCtcMatches(String uiExpectedCtc, DesignationDistributionEntry api) {
        if (!isBlank(api.expectedCtc) && !isMedianCtcUnavailable(api.expectedCtc)) {
            return metricValuesMatchCtc(uiExpectedCtc, api.expectedCtc);
        }
        return industryExpectedCtcMatchesDerived(uiExpectedCtc, api.medianSalary, api.hikePercent);
    }

    private String normalizeDesignationName(String designation) {
        if (designation == null) {
            return "";
        }
        return designation.trim().toLowerCase();
    }

    /** Listens for {@code talent/location?searchId=} API and stores parsed city rows. */
    public void registerLocationApiCollector(AtomicReference<List<LocationDistributionEntry>> locationApiRef) {
        page.context().onResponse(response -> {
            try {
                String url = response.url();
                if (isLocationSearchApiUrl(url) && response.status() == 200) {
                    tryCaptureLocationApiResponse(response.text(), url, locationApiRef);
                }
            } catch (Exception e) {
                System.out.println("Location API onResponse handler skipped: " + e.getMessage());
            }
        });
    }

    private void tryCaptureLocationApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<List<LocationDistributionEntry>> locationApiRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            List<LocationDistributionEntry> parsed = parseLocationDistributionFromApi(root);
            if (!parsed.isEmpty() && parsed.stream().allMatch(this::locationEntryHasRequiredApiFields)) {
                locationApiRef.set(parsed);
                lastLocationApiSnapshot = new ArrayList<>(parsed);
                System.out.println("Location API captured from: " + requestUrl);
                System.out.println("Location API rows (" + parsed.size() + "): " + parsed);
            } else if (!parsed.isEmpty()) {
                System.out.println("Location API parsed but count missing on some rows: " + parsed);
                System.out.println("Location API raw sample: " + root.toString().substring(0, Math.min(500, root.toString().length())));
            }
        } catch (Exception e) {
            System.out.println("Failed to parse location API from " + requestUrl + ": " + e.getMessage());
        }
    }

    private boolean isLocationSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.contains(TALENT_LOCATION_API) && lower.contains("searchid");
    }

    /** Parses {@code talent/location?searchId=} response (UI comparison only — not UBA). */
    private List<LocationDistributionEntry> parseLocationDistributionFromApi(JsonNode root) {
        List<LocationDistributionEntry> parsed = new ArrayList<>();
        collectLocationEntriesFromNode(root, parsed);
        if (!parsed.isEmpty()) {
            parsed = enrichWithParallelCountArray(root, parsed);
            parsed = enrichWithParallelWillingToMoveArray(root, parsed);
            if (parsed.stream().noneMatch(e -> isBlank(e.candidateCount))) {
                return parsed;
            }
        }
        List<LocationDistributionEntry> parallel = new ArrayList<>();
        collectLocationEntriesFromParallelArrays(root, parallel);
        if (!parallel.isEmpty() && parallel.stream().noneMatch(e -> isBlank(e.candidateCount))) {
            return parallel;
        }
        List<LocationDistributionEntry> best = new ArrayList<>();
        findBestLocationArrayInTree(root, best);
        if (!best.isEmpty()) {
            best = enrichWithParallelCountArray(root, best);
            best = enrichWithParallelWillingToMoveArray(root, best);
        }
        return best;
    }

    /** Merges a sibling {@code count[]}/{@code candidates[]} array when row objects only have city + percent. */
    private List<LocationDistributionEntry> enrichWithParallelCountArray(
            JsonNode root, List<LocationDistributionEntry> entries) {
        JsonNode counts = findFirstArrayChild(root, "count", "counts", "candidates", "cands", "values");
        if (counts == null || entries.isEmpty()) {
            return entries;
        }
        List<LocationDistributionEntry> enriched = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            LocationDistributionEntry entry = entries.get(i);
            String count = entry.candidateCount;
            if (isBlank(count) && i < counts.size()) {
                count = jsonNodeToPlainText(counts.get(i));
            }
            enriched.add(new LocationDistributionEntry(entry.city, count, entry.percentage, entry.willingToMove));
        }
        return enriched;
    }

    /** Merges a sibling {@code Willing To Move[]} array when row objects only have city + count + percent. */
    private List<LocationDistributionEntry> enrichWithParallelWillingToMoveArray(
            JsonNode root, List<LocationDistributionEntry> entries) {
        JsonNode willingArray = findWillingToMoveArrayInTree(root);
        if (willingArray == null || entries.isEmpty()) {
            return entries;
        }
        List<LocationDistributionEntry> enriched = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            LocationDistributionEntry entry = entries.get(i);
            String willing = entry.willingToMove;
            if (isBlank(willing) && i < willingArray.size()) {
                willing = jsonNodeToPlainText(willingArray.get(i));
            }
            enriched.add(new LocationDistributionEntry(
                    entry.city, entry.candidateCount, entry.percentage, willing));
        }
        return enriched;
    }

    private JsonNode findWillingToMoveArrayInTree(JsonNode node) {
        if (node == null) {
            return null;
        }
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                String key = entry.getKey();
                JsonNode value = entry.getValue();
                if (value.isArray() && key.toLowerCase().contains("willing")) {
                    return value;
                }
            }
            fields = node.fields();
            while (fields.hasNext()) {
                JsonNode found = findWillingToMoveArrayInTree(fields.next().getValue());
                if (found != null) {
                    return found;
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                JsonNode found = findWillingToMoveArrayInTree(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void findBestLocationArrayInTree(JsonNode node, List<LocationDistributionEntry> best) {
        if (node == null) {
            return;
        }
        if (node.isArray()) {
            List<LocationDistributionEntry> candidate = new ArrayList<>();
            collectLocationEntriesFromArray(node, candidate);
            if (candidate.size() > best.size()) {
                best.clear();
                best.addAll(candidate);
            }
            for (JsonNode child : node) {
                findBestLocationArrayInTree(child, best);
            }
            return;
        }
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                findBestLocationArrayInTree(fields.next().getValue(), best);
            }
        }
    }

    private void collectLocationEntriesFromNode(JsonNode node, List<LocationDistributionEntry> out) {
        if (node == null) {
            return;
        }
        collectLocationEntriesFromParallelArrays(node, out);
        if (!out.isEmpty()) {
            return;
        }
        if (!node.isObject()) {
            return;
        }
        for (String key : new String[]{"data", "locations", "locationDistribution", "list", "result", "locationList"}) {
            if (!node.has(key)) {
                continue;
            }
            JsonNode child = node.get(key);
            if (child.isArray()) {
                collectLocationEntriesFromArray(child, out);
            } else if (child.isObject()) {
                if (looksLikeCityMetricsMap(child)) {
                    collectLocationEntriesFromCityMap(child, out);
                } else {
                    collectLocationEntriesFromNode(child, out);
                }
            }
            if (!out.isEmpty()) {
                return;
            }
        }
    }

    private boolean looksLikeCityMetricsMap(JsonNode obj) {
        if (!obj.isObject() || obj.size() == 0) {
            return false;
        }
        var fields = obj.fields();
        if (!fields.hasNext()) {
            return false;
        }
        JsonNode firstValue = fields.next().getValue();
        return firstValue.isObject();
    }

    private void collectLocationEntriesFromCityMap(JsonNode mapNode, List<LocationDistributionEntry> out) {
        mapNode.fields().forEachRemaining(entry -> {
            LocationDistributionEntry row = buildLocationEntryFromMetrics(entry.getKey(), entry.getValue());
            if (row != null) {
                out.add(row);
            }
        });
    }

    /** Zips parallel arrays e.g. {@code locations[]}, {@code count[]}, {@code percentage[]}. */
    private void collectLocationEntriesFromParallelArrays(JsonNode node, List<LocationDistributionEntry> out) {
        if (node == null || !node.isObject()) {
            return;
        }
        JsonNode cities = findFirstArrayChild(node, "locations", "location", "cities", "city", "labels", "names");
        JsonNode counts = findFirstArrayChild(node, "count", "counts", "candidates", "cands", "values");
        JsonNode percents = findFirstArrayChild(node, "percentage", "percentages", "perc", "percs", "percent");
        if (cities == null || percents == null) {
            return;
        }
        int size = cities.size();
        for (int i = 0; i < size; i++) {
            String city = cities.get(i).asText().trim();
            String count = counts != null && i < counts.size() ? jsonNodeToPlainText(counts.get(i)) : "";
            String percent = i < percents.size() ? jsonNodeToPlainText(percents.get(i)) : "";
            if (!city.isEmpty()) {
                out.add(new LocationDistributionEntry(city, count, formatApiPercentage(percent)));
            }
        }
    }

    private JsonNode findFirstArrayChild(JsonNode node, String... keys) {
        for (String key : keys) {
            if (node.has(key) && node.get(key).isArray()) {
                return node.get(key);
            }
        }
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                JsonNode child = fields.next().getValue();
                if (child.isObject()) {
                    JsonNode found = findFirstArrayChild(child, keys);
                    if (found != null) {
                        return found;
                    }
                }
            }
        }
        return null;
    }

    private void collectLocationEntriesFromArray(JsonNode array, List<LocationDistributionEntry> out) {
        if (array == null || !array.isArray()) {
            return;
        }
        for (JsonNode item : array) {
            LocationDistributionEntry row = parseLocationEntryFromObject(item);
            if (row != null) {
                out.add(row);
            }
        }
    }

    private LocationDistributionEntry parseLocationEntryFromObject(JsonNode item) {
        if (item == null || !item.isObject()) {
            return null;
        }
        if (item.size() == 1) {
            var it = item.fields();
            var entry = it.next();
            if (entry.getValue().isObject() && looksLikeMetricsObject(entry.getValue())) {
                return buildLocationEntryFromMetrics(entry.getKey(), entry.getValue());
            }
        }
        String city = firstJsonFieldText(item, "city", "location", "label", "name", "locationName");
        return buildLocationEntryFromMetrics(city, item);
    }

    private boolean looksLikeMetricsObject(JsonNode node) {
        return node.has("perc") || node.has("percentage") || node.has("percent")
                || node.has("count") || node.has("candidates") || node.has("cands") || node.has("value")
                || jsonObjectHasFieldIgnoreCase(node, "Willing To Move", "willingToMove", "willing_to_move");
    }

    private LocationDistributionEntry buildLocationEntryFromMetrics(String city, JsonNode metrics) {
        if (isBlank(city) || metrics == null || !metrics.isObject()) {
            return null;
        }
        String percent = firstJsonFieldText(metrics,
                "percentage", "perc", "percent", "percValue", "share", "pct", "percentageValue", "weight");
        String count = firstJsonFieldText(metrics,
                "count", "candidates", "cands", "candidateCount", "value", "volume", "absolute",
                "absoluteValue", "total", "size", "noOfCandidates", "candidate", "profileCount",
                "profiles", "freq", "talentCount", "noOfCand", "y", "absoluteCount");
        String willingToMove = firstJsonFieldTextIgnoreCase(metrics,
                "Willing To Move", "willingToMove", "willing_to_move", "willingToMoveCount");
        if (isBlank(count)) {
            count = findAlternateNumericCount(metrics, percent);
        }
        if (isBlank(percent) && isBlank(count) && isBlank(willingToMove)) {
            return null;
        }
        return new LocationDistributionEntry(city, count, formatApiPercentage(percent), willingToMove);
    }

    /**
     * When count is not under a known key, use the other numeric field that is not the percentage.
     */
    private String findAlternateNumericCount(JsonNode metrics, String knownPercent) {
        Double percVal = parsePercentAsDouble(formatApiPercentage(knownPercent));
        List<JsonNode> nodes = new ArrayList<>();
        nodes.add(metrics);
        if (metrics.isObject()) {
            metrics.fields().forEachRemaining(e -> {
                if (e.getValue().isObject()) {
                    nodes.add(e.getValue());
                }
            });
        }
        for (JsonNode node : nodes) {
            if (!node.isObject()) {
                continue;
            }
            var fields = node.fields();
            while (fields.hasNext()) {
                var field = fields.next();
                String key = field.getKey().toLowerCase();
                if (key.contains("perc") || key.contains("percent") || key.contains("share")
                        || key.contains("city") || key.contains("location") || key.contains("label")
                        || key.contains("name") || key.contains("willing")) {
                    continue;
                }
                String numeric = jsonNodeToPlainText(field.getValue());
                Double value = parseNumericValue(numeric);
                if (value == null) {
                    continue;
                }
                if (percVal != null && Math.round(value) == Math.round(percVal)) {
                    continue;
                }
                if (value >= 0 && value < 1_000_000) {
                    return String.valueOf(Math.round(value));
                }
            }
        }
        return "";
    }

    private String jsonNodeToPlainText(JsonNode node) {
        if (node == null || node.isNull()) {
            return "";
        }
        if (node.isNumber() || node.isBoolean()) {
            return node.asText().trim();
        }
        if (node.isTextual()) {
            return node.asText().trim();
        }
        return node.toString().trim();
    }

    private String formatApiPercentage(String percent) {
        if (isBlank(percent)) {
            return "";
        }
        if (percent.contains("%")) {
            return percent;
        }
        return percent + "%";
    }

    private String firstJsonFieldText(JsonNode obj, String... keys) {
        for (String key : keys) {
            if (obj.has(key) && !obj.get(key).isNull()) {
                JsonNode value = obj.get(key);
                if (value.isValueNode()) {
                    return value.asText().trim();
                }
            }
        }
        return "";
    }

    private boolean jsonObjectHasFieldIgnoreCase(JsonNode obj, String... keys) {
        if (obj == null || !obj.isObject()) {
            return false;
        }
        for (String key : keys) {
            if (obj.has(key)) {
                return true;
            }
        }
        var fields = obj.fields();
        while (fields.hasNext()) {
            String fieldName = fields.next().getKey();
            for (String key : keys) {
                if (fieldName.equalsIgnoreCase(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String firstJsonFieldTextIgnoreCase(JsonNode obj, String... keys) {
        if (obj == null || !obj.isObject()) {
            return "";
        }
        for (String key : keys) {
            if (obj.has(key) && !obj.get(key).isNull()) {
                return jsonNodeToPlainText(obj.get(key));
            }
        }
        var fields = obj.fields();
        while (fields.hasNext()) {
            var entry = fields.next();
            for (String key : keys) {
                if (entry.getKey().equalsIgnoreCase(key) && !entry.getValue().isNull()) {
                    return jsonNodeToPlainText(entry.getValue());
                }
            }
        }
        return "";
    }

    private boolean locationEntryHasRequiredApiFields(LocationDistributionEntry api) {
        return api != null && !isBlank(api.city) && !isBlank(api.candidateCount) && !isBlank(api.percentage);
    }

    private List<LocationDistributionEntry> waitForLocationApiDistribution(
            AtomicReference<List<LocationDistributionEntry>> locationApiRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            List<LocationDistributionEntry> snap = locationApiRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return locationApiRef.get();
    }

    private void reloadTalentPulsePageAndRecaptureLocation(
            AtomicReference<List<LocationDistributionEntry>> locationApiRef) {
        locationApiRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page for location API: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        scrollToLocationDistributionWidget();
    }

    public void scrollToLocationDistributionWidget() {
        Locator widget = page.locator(locationDistributionWidget);
        widget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        widget.scrollIntoViewIfNeeded();
        page.locator(locationDistributionRow).first()
                .waitFor(new Locator.WaitForOptions().setTimeout(60000));
        scrollToLocationMapWidget();
        page.waitForTimeout(1000);
        System.out.println("Scrolled to location distribution widget.");
    }

    /** Scrolls the location map ({@code #location-widget}) into view for marker hover. */
    public void scrollToLocationMapWidget() {
        Locator mapWidget = page.locator(locationWidget);
        mapWidget.waitFor(new Locator.WaitForOptions().setTimeout(60000));
        mapWidget.scrollIntoViewIfNeeded();
        Locator markers = page.locator(locationMapMarkerAll);
        markers.first().waitFor(new Locator.WaitForOptions().setTimeout(60000));
        System.out.println("Scrolled to location map widget (#location-widget); markers found: " + markers.count());
    }

    /** Reads all city rows: city name, candidate count ({@code span.cands}), percentage ({@code span.perc}). */
    public List<LocationDistributionEntry> captureUiLocationDistribution() {
        scrollToLocationDistributionWidget();
        List<LocationDistributionEntry> entries = new ArrayList<>();
        Locator rows = page.locator(locationDistributionRow);
        int rowCount = rows.count();
        for (int i = 0; i < rowCount; i++) {
            Locator row = rows.nth(i);
            String cityTitle = row.locator("span.city").getAttribute("title");
            String cityText = row.locator("span.city").innerText().trim();
            String city = !isBlank(cityTitle) ? cityTitle.trim() : cityText;
            String count = row.locator("span.cands").innerText().trim();
            String percent = row.locator("span.perc").innerText().trim();
            entries.add(new LocationDistributionEntry(city, count, percent));
        }
        System.out.println("UI location distribution (" + entries.size() + " cities): " + entries);
        return entries;
    }

    /**
     * Hovers every {@code .marker} in {@code #location-widget}, reads each tooltip's city and
     * willing-to-move count, then keeps rows that match the current location API snapshot.
     */
    public List<LocationDistributionEntry> captureMapMarkerHoverData() {
        scrollToLocationMapWidget();

        Map<String, LocationDistributionEntry> byCity = new LinkedHashMap<>();
        Locator markers = page.locator(locationMapMarkerAll);
        int markerCount = markers.count();
        if (markerCount == 0) {
            System.out.println("WARNING: No map markers found under #location-widget.");
            return new ArrayList<>();
        }

        System.out.println("Hovering all map markers (" + markerCount + ") under: xpath=" + locationMapMarkerAll);
        Set<String> seenTooltipCities = new LinkedHashSet<>();
        for (int i = 0; i < markerCount; i++) {
            Locator marker = markers.nth(i);
            String markerLetter = readMapMarkerLetter(marker);
            dismissMapTooltip();

            LocationDistributionEntry entry = hoverMapMarkerAndReadTooltip(marker, i, markerLetter);
            System.out.println("Map marker [" + i + "] letter=" + markerLetter + " tooltip: " + readTooltipDataText());
            System.out.println("Map marker [" + i + "] willing to move: " + readWillingToMoveCountFromTooltip());
            System.out.println("Map marker [" + i + "] parsed          : " + entry);

            if (isBlank(entry.willingToMove)) {
                System.out.println("INFO -> Empty tooltip on marker [" + i + "]; retrying hover.");
                dismissMapTooltip();
                entry = hoverMapMarkerAndReadTooltip(marker, i, markerLetter);
                System.out.println("Map marker [" + i + "] retry parsed : " + entry);
            }

            if (!isBlank(entry.willingToMove)) {
                String cityKey = resolveMapMarkerCityKey(entry);
                if (!cityKey.isEmpty() && seenTooltipCities.contains(cityKey)) {
                    System.out.println("INFO -> Duplicate/stale tooltip city [" + entry.city
                            + "] on marker [" + i + "]; retrying hover once.");
                    dismissMapTooltip();
                    entry = hoverMapMarkerAndReadTooltip(marker, i, markerLetter);
                    cityKey = resolveMapMarkerCityKey(entry);
                    System.out.println("Map marker [" + i + "] duplicate retry parsed : " + entry);
                }
                cityKey = resolveMapMarkerCityKey(entry);
                if (!cityKey.isEmpty()) {
                    byCity.put(cityKey, entry);
                    seenTooltipCities.add(cityKey);
                } else {
                    storeMapMarkerEntryByWillingToMove(byCity, entry);
                }
            } else {
                System.out.println("WARNING: Could not parse map popup for marker index [" + i + "]");
            }

            dismissMapTooltip();
        }

        captureMissingMapCitiesByLetter(byCity);
        captureMissingMapCitiesFromAllMarkers(byCity);

        List<LocationDistributionEntry> entries = filterMapHoverEntriesToApiCities(byCity);
        System.out.println("Map hover distribution (" + entries.size() + " cities): " + entries);
        return entries;
    }

    private String readMapMarkerLetter(Locator marker) {
        try {
            Locator letterNode = marker.locator("xpath=.//*[string-length(normalize-space(text()))=1]");
            if (letterNode.count() > 0) {
                return letterNode.first().innerText().trim().toUpperCase();
            }
        } catch (Exception ignored) {
            // fall through
        }
        return "";
    }

    private LocationDistributionEntry hoverMapMarkerAndReadTooltip(
            Locator marker, int index, String markerLetter) {
        for (Locator hoverTarget : resolveMapMarkerHoverTargets(marker)) {
            LocationDistributionEntry entry = hoverMarkerTarget(hoverTarget, index, markerLetter);
            if (!isBlank(entry.willingToMove)) {
                return entry;
            }
            dismissMapTooltip();
        }
        return new LocationDistributionEntry("", "", "", "");
    }

    private LocationDistributionEntry hoverMarkerTarget(
            Locator hoverTarget, int index, String markerLetter) {
        hoverTarget.scrollIntoViewIfNeeded();
        System.out.println("Hovering map marker index [" + index + "]"
                + (markerLetter.isEmpty() ? "" : " letter=" + markerLetter));
        hoverTarget.hover(new Locator.HoverOptions().setForce(true));
        page.waitForTimeout(1500);
        return captureMapMarkerTooltipEntryFromHover();
    }

    private List<Locator> resolveMapMarkerHoverTargets(Locator marker) {
        List<Locator> targets = new ArrayList<>();
        if (marker.locator("circle").count() > 0) {
            targets.add(marker.locator("circle").first());
        }
        Locator letterNode = marker.locator("xpath=.//*[string-length(normalize-space(text()))=1]");
        if (letterNode.count() > 0) {
            targets.add(letterNode.first());
        }
        targets.add(marker);
        return targets;
    }

    private String resolveMapMarkerCityKey(LocationDistributionEntry entry) {
        if (entry == null || isBlank(entry.city)) {
            return "";
        }
        return normalizeCityName(entry.city);
    }

    /** When tooltip city is missing, bind marker row to API city via unique willing-to-move count. */
    private void storeMapMarkerEntryByWillingToMove(
            Map<String, LocationDistributionEntry> byCity,
            LocationDistributionEntry entry) {
        if (lastLocationApiSnapshot == null || isBlank(entry.willingToMove)) {
            return;
        }
        for (LocationDistributionEntry apiEntry : lastLocationApiSnapshot) {
            String cityKey = normalizeCityName(apiEntry.city);
            if (byCity.containsKey(cityKey)) {
                continue;
            }
            if (metricValuesMatchTotalCandidates(entry.willingToMove, apiEntry.willingToMove)) {
                byCity.put(cityKey, new LocationDistributionEntry(
                        apiEntry.city, "", "", entry.willingToMove));
                System.out.println("Bound marker tooltip to " + apiEntry.city
                        + " by willingToMove=" + entry.willingToMove);
                return;
            }
        }
    }

    /** Second pass: hover letter-specific markers for API cities still missing after the all-marker sweep. */
    private void captureMissingMapCitiesByLetter(Map<String, LocationDistributionEntry> byCity) {
        if (lastLocationApiSnapshot == null || lastLocationApiSnapshot.isEmpty()) {
            return;
        }
        for (LocationDistributionEntry apiEntry : lastLocationApiSnapshot) {
            String cityKey = normalizeCityName(apiEntry.city);
            if (byCity.containsKey(cityKey)) {
                continue;
            }
            String letter = firstLetterMapMarkerForCity(apiEntry.city);
            if (letter.isEmpty()) {
                continue;
            }
            String markerXpath = String.format(locationMapMarkerByLetter, letter);
            Locator letterMarkers = page.locator(markerXpath);
            int count = letterMarkers.count();
            System.out.println("Fallback hover for missing city " + apiEntry.city
                    + " | letter=" + letter + " | markers=" + count);
            for (int i = 0; i < count; i++) {
                dismissMapTooltip();
                LocationDistributionEntry entry =
                        hoverMapMarkerAndReadTooltip(letterMarkers.nth(i), i, letter);
                if (!isBlank(entry.willingToMove)
                        && metricValuesMatchTotalCandidates(entry.willingToMove, apiEntry.willingToMove)) {
                    String resolvedCity = !isBlank(entry.city) ? entry.city : apiEntry.city;
                    byCity.put(cityKey, new LocationDistributionEntry(
                            resolvedCity, "", "", entry.willingToMove));
                    System.out.println("Fallback captured " + apiEntry.city + " from letter marker [" + letter + "]");
                    break;
                }
                if (!isBlank(entry.city)
                        && normalizeCityName(entry.city).equals(cityKey)
                        && !isBlank(entry.willingToMove)) {
                    byCity.put(cityKey, entry);
                    System.out.println("Fallback captured " + apiEntry.city + " from letter marker [" + letter + "]");
                    break;
                }
            }
        }
    }

    /** Final pass: re-hover every marker and match missing API cities by willing-to-move count. */
    private void captureMissingMapCitiesFromAllMarkers(Map<String, LocationDistributionEntry> byCity) {
        if (lastLocationApiSnapshot == null || lastLocationApiSnapshot.isEmpty()) {
            return;
        }
        Locator markers = page.locator(locationMapMarkerAll);
        int markerCount = markers.count();
        if (markerCount == 0) {
            return;
        }

        for (LocationDistributionEntry apiEntry : lastLocationApiSnapshot) {
            String cityKey = normalizeCityName(apiEntry.city);
            if (byCity.containsKey(cityKey)) {
                continue;
            }
            System.out.println("Final pass for missing city " + apiEntry.city
                    + " | API willingToMove=" + apiEntry.willingToMove);

            for (int i = 0; i < markerCount; i++) {
                dismissMapTooltip();
                Locator marker = markers.nth(i);
                String markerLetter = readMapMarkerLetter(marker);
                LocationDistributionEntry entry = hoverMapMarkerAndReadTooltip(marker, i, markerLetter);
                if (isBlank(entry.willingToMove)) {
                    continue;
                }
                if (!metricValuesMatchTotalCandidates(entry.willingToMove, apiEntry.willingToMove)) {
                    continue;
                }
                boolean willingAlreadyUsed = false;
                for (LocationDistributionEntry existing : byCity.values()) {
                    if (metricValuesMatchTotalCandidates(existing.willingToMove, entry.willingToMove)) {
                        willingAlreadyUsed = true;
                        break;
                    }
                }
                if (willingAlreadyUsed) {
                    continue;
                }
                String resolvedCity = !isBlank(entry.city) ? entry.city : apiEntry.city;
                byCity.put(cityKey, new LocationDistributionEntry(
                        resolvedCity, "", "", entry.willingToMove));
                System.out.println("Final pass captured " + apiEntry.city + " from marker [" + i
                        + "] willingToMove=" + entry.willingToMove);
                break;
            }
        }
    }

    private Locator resolveMapMarkerHoverTarget(Locator marker) {
        List<Locator> targets = resolveMapMarkerHoverTargets(marker);
        return targets.isEmpty() ? marker : targets.get(0);
    }

    private void dismissMapTooltip() {
        try {
            Locator mapWidget = page.locator(locationWidget);
            if (mapWidget.count() > 0) {
                mapWidget.hover(new Locator.HoverOptions().setPosition(8, 8).setForce(true));
            } else {
                page.mouse().move(0, 0);
            }
            waitForMapTooltipHidden();
        } catch (Exception ignored) {
            // continue to next marker
        }
    }

    private void waitForMapTooltipHidden() {
        try {
            page.locator(locationMapTooltipData).waitFor(
                    new Locator.WaitForOptions()
                            .setState(WaitForSelectorState.HIDDEN)
                            .setTimeout(2500));
        } catch (Exception ignored) {
            page.waitForTimeout(250);
        }
    }

    /** Reads city and willing-to-move count from {@code div.tooltip-data} after marker hover. */
    private LocationDistributionEntry captureMapMarkerTooltipEntryFromHover() {
        try {
            waitForMapTooltipVisible();
        } catch (Exception e) {
            return new LocationDistributionEntry("", "", "", "");
        }

        String willingToMoveCount = readWillingToMoveCountFromTooltip();
        String tooltipText = readTooltipDataText();
        String city = extractCityNameFromPopup(tooltipText);
        return new LocationDistributionEntry(city, "", "", willingToMoveCount);
    }

    private List<LocationDistributionEntry> filterMapHoverEntriesToApiCities(
            Map<String, LocationDistributionEntry> byCity) {
        if (lastLocationApiSnapshot == null || lastLocationApiSnapshot.isEmpty()) {
            return new ArrayList<>(byCity.values());
        }
        List<LocationDistributionEntry> filtered = new ArrayList<>();
        for (LocationDistributionEntry apiEntry : lastLocationApiSnapshot) {
            LocationDistributionEntry uiEntry = byCity.get(normalizeCityName(apiEntry.city));
            if (uiEntry != null) {
                filtered.add(uiEntry);
            }
        }
        return filtered;
    }

    private void waitForMapTooltipVisible() {
        page.locator(locationMapTooltipData)
                .waitFor(new Locator.WaitForOptions().setTimeout(10000));
        page.locator(locationMapTooltipWillingToMoveValue)
                .waitFor(new Locator.WaitForOptions().setTimeout(10000));
    }

    private String readWillingToMoveCountFromTooltip() {
        Locator value = page.locator(locationMapTooltipWillingToMoveValue);
        if (value.isVisible()) {
            return value.innerText().trim();
        }
        return "";
    }

    private String readTooltipDataText() {
        Locator tooltip = page.locator(locationMapTooltipData);
        if (tooltip.isVisible()) {
            return tooltip.innerText().trim();
        }
        return "";
    }

    private String extractCityNameFromPopup(String popupText) {
        if (isBlank(popupText)) {
            return "";
        }
        for (String line : popupText.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.matches("^[A-Za-z][A-Za-z\\s.]{1,40}$") && !trimmed.contains("%")) {
                return trimmed;
            }
        }
        for (String knownCity : getCitiesForMapMarkerHover()) {
            if (popupText.toLowerCase().contains(knownCity.toLowerCase())) {
                return knownCity;
            }
        }
        if (popupText.toLowerCase().contains("vishakhapatnam") || popupText.toLowerCase().contains("visakhapatnam")) {
            return "Visakhapatnam";
        }
        return "";
    }

    private static final class LocationMapMarkerTarget {
        private final String letter;
        private final String city;

        private LocationMapMarkerTarget(String letter, String city) {
            this.letter = letter;
            this.city = city;
        }

        @Override
        public String toString() {
            return letter + "->" + city;
        }
    }

    /** First uppercase letter of the city name — used as the map marker text (e.g. Bengaluru → B). */
    private String firstLetterMapMarkerForCity(String city) {
        String normalized = normalizeLocationFilterLabel(city);
        if (normalized.isEmpty()) {
            return "";
        }
        return String.valueOf(Character.toUpperCase(normalized.charAt(0)));
    }

    /**
     * Resolves map marker xpaths from active cities: filter selection, location widget/API snapshot,
     * or distribution rows captured on the current page.
     */
    private List<LocationMapMarkerTarget> resolveLocationMapMarkerTargets() {
        List<LocationMapMarkerTarget> targets = new ArrayList<>();
        Set<String> seenLetters = new LinkedHashSet<>();
        for (String city : getCitiesForMapMarkerHover()) {
            String letter = firstLetterMapMarkerForCity(city);
            if (letter.isEmpty()) {
                continue;
            }
            if (seenLetters.contains(letter)) {
                System.out.println("WARNING: Duplicate map marker letter [" + letter + "] for city " + city
                        + " — using first occurrence only.");
                continue;
            }
            seenLetters.add(letter);
            targets.add(new LocationMapMarkerTarget(letter, city));
        }
        return targets;
    }

    private List<String> getCitiesForMapMarkerHover() {
        if (lastSelectedLocationCities != null && !lastSelectedLocationCities.isEmpty()) {
            return new ArrayList<>(lastSelectedLocationCities);
        }
        if (lastLocationApiSnapshot != null && !lastLocationApiSnapshot.isEmpty()) {
            List<String> fromApi = new ArrayList<>();
            for (LocationDistributionEntry entry : lastLocationApiSnapshot) {
                if (!isBlank(entry.city)) {
                    fromApi.add(entry.city.trim());
                }
            }
            if (!fromApi.isEmpty()) {
                return fromApi;
            }
        }
        return new ArrayList<>(normalizeLocationLabelSet(getLocationWidgetNames()));
    }

    private void refreshSelectedLocationCitiesFromDistribution(
            List<LocationDistributionEntry> uiLocations,
            List<LocationDistributionEntry> apiLocations) {
        if (lastSelectedLocationCities != null && !lastSelectedLocationCities.isEmpty()) {
            return;
        }
        LinkedHashSet<String> cities = new LinkedHashSet<>();
        if (uiLocations != null) {
            for (LocationDistributionEntry entry : uiLocations) {
                if (!isBlank(entry.city)) {
                    cities.add(normalizeLocationFilterLabel(entry.city));
                }
            }
        }
        if (cities.isEmpty() && apiLocations != null) {
            for (LocationDistributionEntry entry : apiLocations) {
                if (!isBlank(entry.city)) {
                    cities.add(normalizeLocationFilterLabel(entry.city));
                }
            }
        }
        lastSelectedLocationCities = new ArrayList<>(cities);
        System.out.println("Active location cities for map markers: " + lastSelectedLocationCities);
    }

    public boolean compareLocationDistribution(
            List<LocationDistributionEntry> uiLocations,
            List<LocationDistributionEntry> apiLocations,
            String currentUrl) {
        printLocationDistributionComparison(uiLocations, apiLocations, currentUrl);

        if (uiLocations.isEmpty()) {
            System.out.println("FAIL -> UI location distribution is empty.");
            return false;
        }
        if (apiLocations.isEmpty()) {
            System.out.println("FAIL -> Location API distribution is empty.");
            return false;
        }
        if (uiLocations.size() != apiLocations.size()) {
            System.out.println("WARNING: City count differs UI=" + uiLocations.size() + " API=" + apiLocations.size());
        }

        Map<String, LocationDistributionEntry> apiByCity = new LinkedHashMap<>();
        for (LocationDistributionEntry apiEntry : apiLocations) {
            apiByCity.put(normalizeCityName(apiEntry.city), apiEntry);
        }

        boolean allMatched = true;
        for (LocationDistributionEntry uiEntry : uiLocations) {
            String key = normalizeCityName(uiEntry.city);
            LocationDistributionEntry apiEntry = apiByCity.get(key);
            boolean rowMatch = apiEntry != null && locationEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.city
                    + " | UI: " + uiEntry + (apiEntry != null ? " | API: " + apiEntry : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (LocationDistributionEntry apiEntry : apiLocations) {
            String key = normalizeCityName(apiEntry.city);
            boolean foundInUi = uiLocations.stream()
                    .anyMatch(ui -> normalizeCityName(ui.city).equals(key));
            if (!foundInUi) {
                System.out.println("FAIL -> API city missing on UI: " + apiEntry);
                allMatched = false;
            }
        }

        return allMatched && uiLocations.size() == apiLocations.size();
    }

    private void printLocationDistributionComparison(
            List<LocationDistributionEntry> uiLocations,
            List<LocationDistributionEntry> apiLocations,
            String currentUrl) {
        System.out.println("\n----- Location Distribution Comparison (UI vs API) -----");
        System.out.println(String.format("%-20s | %-12s | %-12s | %-12s | %-12s | %s",
                "City", "UI Count", "API Count", "UI %", "API %", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------");

        Map<String, LocationDistributionEntry> apiByCity = new LinkedHashMap<>();
        for (LocationDistributionEntry apiEntry : apiLocations) {
            apiByCity.put(normalizeCityName(apiEntry.city), apiEntry);
        }

        for (LocationDistributionEntry uiEntry : uiLocations) {
            LocationDistributionEntry apiEntry = apiByCity.get(normalizeCityName(uiEntry.city));
            boolean match = apiEntry != null && locationEntryMatches(uiEntry, apiEntry);
            System.out.println(String.format("%-20s | %-12s | %-12s | %-12s | %-12s | %s",
                    uiEntry.city,
                    safeDisplay(uiEntry.candidateCount),
                    apiEntry != null ? safeDisplay(apiEntry.candidateCount) : "(missing)",
                    safeDisplay(uiEntry.percentage),
                    apiEntry != null ? safeDisplay(apiEntry.percentage) : "(missing)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("----------------------------------------------------------------------------------\n");
    }

    private boolean locationEntryMatches(LocationDistributionEntry ui, LocationDistributionEntry api) {
        if (!locationEntryHasRequiredApiFields(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.candidateCount, api.candidateCount)
                && metricValuesMatchFemalePercent(ui.percentage, api.percentage);
    }

    /**
     * Map tooltip: compares UI {@code willing to move} count with API {@code Willing To Move} only.
     */
    public boolean compareMapWillingToMoveDistribution(
            List<LocationDistributionEntry> mapUiLocations,
            List<LocationDistributionEntry> apiLocations,
            String currentUrl) {
        printMapWillingToMoveComparison(mapUiLocations, apiLocations, currentUrl);

        if (mapUiLocations.isEmpty()) {
            System.out.println("FAIL -> Map hover willing-to-move data is empty.");
            return false;
        }
        if (apiLocations.isEmpty()) {
            System.out.println("FAIL -> Location API distribution is empty.");
            return false;
        }

        Map<String, LocationDistributionEntry> apiByCity = new LinkedHashMap<>();
        for (LocationDistributionEntry apiEntry : apiLocations) {
            apiByCity.put(normalizeCityName(apiEntry.city), apiEntry);
        }

        boolean allMatched = true;
        for (LocationDistributionEntry uiEntry : mapUiLocations) {
            String key = normalizeCityName(uiEntry.city);
            LocationDistributionEntry apiEntry = apiByCity.get(key);
            boolean rowMatch = apiEntry != null && mapWillingToMoveEntryMatches(uiEntry, apiEntry);
            System.out.println((rowMatch ? "PASS" : "FAIL") + " -> " + uiEntry.city
                    + " | UI willingToMove=" + uiEntry.willingToMove
                    + (apiEntry != null ? " | API willingToMove=" + apiEntry.willingToMove : " | API: (missing)"));
            if (!rowMatch) {
                allMatched = false;
            }
        }

        for (LocationDistributionEntry apiEntry : apiLocations) {
            String key = normalizeCityName(apiEntry.city);
            boolean foundInUi = mapUiLocations.stream()
                    .anyMatch(ui -> normalizeCityName(ui.city).equals(key));
            if (!foundInUi) {
                System.out.println("FAIL -> API city missing on map: " + apiEntry.city);
                allMatched = false;
            }
        }

        return allMatched;
    }

    private void printMapWillingToMoveComparison(
            List<LocationDistributionEntry> mapUiLocations,
            List<LocationDistributionEntry> apiLocations,
            String currentUrl) {
        System.out.println("\n----- Map Willing To Move Comparison (UI tooltip vs API) -----");
        System.out.println(String.format("%-20s | %-14s | %-14s | %s",
                "City", "UI Willing", "API Willing", "Match"));
        System.out.println("--------------------------------------------------------------------------------------------------");

        Map<String, LocationDistributionEntry> apiByCity = new LinkedHashMap<>();
        for (LocationDistributionEntry apiEntry : apiLocations) {
            apiByCity.put(normalizeCityName(apiEntry.city), apiEntry);
        }

        for (LocationDistributionEntry uiEntry : mapUiLocations) {
            LocationDistributionEntry apiEntry = apiByCity.get(normalizeCityName(uiEntry.city));
            boolean match = apiEntry != null && mapWillingToMoveEntryMatches(uiEntry, apiEntry);
            System.out.println(String.format("%-20s | %-14s | %-14s | %s",
                    uiEntry.city,
                    safeDisplay(uiEntry.willingToMove),
                    apiEntry != null ? safeDisplay(apiEntry.willingToMove) : "(missing)",
                    match ? "PASS" : "FAIL"));
        }
        System.out.println("Page URL: " + currentUrl);
        System.out.println("----------------------------------------------------------------------------------\n");
    }

    private boolean mapWillingToMoveEntryMatches(LocationDistributionEntry ui, LocationDistributionEntry api) {
        if (!locationEntryHasWillingToMoveApiField(api)) {
            return false;
        }
        return metricValuesMatchTotalCandidates(ui.willingToMove, api.willingToMove);
    }

    private boolean locationEntryHasWillingToMoveApiField(LocationDistributionEntry api) {
        return api != null && !isBlank(api.city) && !isBlank(api.willingToMove);
    }

    private String normalizeCityName(String city) {
        if (city == null) {
            return "";
        }
        String normalized = city.trim().toLowerCase();
        if (normalized.equals("vishakhapatnam") || normalized.equals("vizag")) {
            return "visakhapatnam";
        }
        return normalized;
    }

    /**
     * Captures UBA {@code selectedValue} and overview search API ({@code count}, {@code ctc}, {@code hike}, {@code females}).
     */
    public void registerMetricsApiCollectors(
            AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef,
            AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef,
            String keyword,
            String designation) {
        BrowserContext context = page.context();

        context.onRequest(request -> {
            try {
                tryCaptureUbaSelectedValue(
                        extractRequestPayload(request), request.url(), ubaMetricsRef, keyword, designation);
            } catch (Exception e) {
                System.out.println("UBA onRequest handler skipped: " + e.getMessage());
            }
        });

        context.onResponse(response -> {
            try {
                String url = response.url();
                tryCaptureUbaSelectedValue(
                        extractRequestPayload(response.request()), url, ubaMetricsRef, keyword, designation);
                if (isUbaRequestUrl(url) && isAcceptedUbaStatus(response.status())) {
                    try {
                        tryCaptureUbaSelectedValue(response.text(), url, ubaMetricsRef, keyword, designation);
                    } catch (Exception ignored) {
                        // response body may not be available for beacon calls
                    }
                }
                if (isOverviewSearchApiUrl(url) && response.status() == 200) {
                    tryCaptureOverviewSearchApiResponse(response.text(), url, overviewApiMetricsRef);
                }
            } catch (Exception e) {
                System.out.println("Metrics onResponse handler skipped: " + e.getMessage());
            }
        });

        // Route hook reliably exposes POST body for UBA collector calls
        context.route("**/*", route -> {
            try {
                com.microsoft.playwright.Request request = route.request();
                tryCaptureUbaSelectedValue(
                        extractRequestPayload(request), request.url(), ubaMetricsRef, keyword, designation);
            } catch (Exception ignored) {
                // ignore parse/capture errors during routing
            } finally {
                route.resume();
            }
        });
    }

    private void tryCaptureOverviewSearchApiResponse(
            String responseBody,
            String requestUrl,
            AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef) {
        if (responseBody == null || responseBody.isEmpty()) {
            return;
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            OverviewMetricsSnapshot parsed = parseOverviewSearchApiResponse(root);
            if (!parsed.isEmpty()) {
                overviewApiMetricsRef.set(parsed);
                System.out.println("Overview search API captured from: " + requestUrl);
                System.out.println("Overview API metrics (count/ctc/hike/females): " + parsed);
            }
        } catch (Exception e) {
            System.out.println("Failed to parse overview search API from " + requestUrl + ": " + e.getMessage());
        }
    }

    /** Parses overview search API: {@code count}, {@code ctc}, {@code hike}, {@code females}. */
    private OverviewMetricsSnapshot parseOverviewSearchApiResponse(JsonNode root) {
        OverviewMetricsSnapshot api = new OverviewMetricsSnapshot();
        if (root == null) {
            return api;
        }
        api.totalCandidates = findFirstJsonText(root, "count");
        api.medianCtc = findFirstJsonText(root, "ctc");
        api.expectedHike = findFirstJsonText(root, "hike");
        api.femaleEmp = findFirstJsonText(root, "females");
        return api;
    }

    private boolean isOverviewSearchApiUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.contains(TALENT_OVERVIEW_API)
                || (lower.contains("overview") && lower.contains("searchid"));
    }

    private void tryCaptureUbaSelectedValue(
            String payload,
            String requestUrl,
            AtomicReference<OverviewMetricsSnapshot> apiMetricsRef,
            String keyword,
            String designation) {
        if (payload == null || payload.isEmpty()) {
            return;
        }
        if (!payloadContainsOverviewSelectedValue(payload)) {
            return;
        }
        if (!payloadMatchesSearch(payload, keyword, designation)) {
            return;
        }

        OverviewMetricsSnapshot parsed = parseOverviewMetricsFromPayload(payload);
        if (!parsed.isEmpty()) {
            apiMetricsRef.set(parsed);
            System.out.println("UBA API captured from: " + requestUrl);
            System.out.println("UBA selectedValue metrics: " + parsed);
        }
    }

    /** Parses {@code selectedValue} from JSON payload; falls back to regex on raw text. */
    private OverviewMetricsSnapshot parseOverviewMetricsFromPayload(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            OverviewMetricsSnapshot parsed = parseOverviewMetricsFromSelectedValue(root);
            if (!parsed.isEmpty()) {
                return parsed;
            }
        } catch (Exception ignored) {
            // payload may be URL-encoded or partial JSON — try raw text extraction
        }
        return parseOverviewMetricsFromRawText(payload);
    }

    /** Extracts overview metrics from strings like {@code "Total Candidates: 27"} in UBA payloads. */
    private OverviewMetricsSnapshot parseOverviewMetricsFromRawText(String text) {
        OverviewMetricsSnapshot api = new OverviewMetricsSnapshot();
        if (text == null || !text.contains(TOTAL_CANDIDATES_MARKER)) {
            return api;
        }
        api.totalCandidates = extractMetricLabelValue(text, "Total Candidates");
        api.medianCtc = extractMetricLabelValue(text, "Median CTC");
        api.expectedHike = extractMetricLabelValue(text, "Expected Hike");
        api.femaleEmp = extractMetricLabelValue(text, "Female Emp");
        return api;
    }

    private String extractMetricLabelValue(String text, String label) {
        Pattern pattern = Pattern.compile(
                Pattern.quote(label) + "\\.?\\s*:\\s*([^\"\\],\\}]+)",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1).trim() : "";
    }

    /** Reads POST body, JSON body, or URL-encoded query that contains UBA event data. */
    private String extractRequestPayload(com.microsoft.playwright.Request request) {
        if (request == null) {
            return "";
        }
        String postData = safeRequestPostData(request);
        if (!postData.isEmpty() && payloadContainsOverviewSelectedValue(postData)) {
            return postData;
        }

        try {
            byte[] buffer = request.postDataBuffer();
            if (buffer != null && buffer.length > 0) {
                String fromBuffer = new String(buffer, StandardCharsets.UTF_8);
                if (payloadContainsOverviewSelectedValue(fromBuffer)) {
                    return fromBuffer;
                }
            }
        } catch (Exception ignored) {
        }

        return extractPayloadFromUrl(request.url());
    }

    private String extractPayloadFromUrl(String url) {
        if (url == null || !url.contains("?")) {
            return "";
        }
        String query = url.substring(url.indexOf('?') + 1);
        try {
            String decoded = URLDecoder.decode(query, StandardCharsets.UTF_8.name());
            if (payloadContainsOverviewSelectedValue(decoded)) {
                return decoded;
            }
            for (String param : query.split("&")) {
                int eq = param.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String value = URLDecoder.decode(param.substring(eq + 1), StandardCharsets.UTF_8.name());
                if (payloadContainsOverviewSelectedValue(value)) {
                    return value;
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    private boolean isUbaRequestUrl(String url) {
        if (url == null) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.contains(UBA_API_PATH) || lower.contains("/collector");
    }

    private boolean isAcceptedUbaStatus(int status) {
        return status == 200 || status == 201 || status == 204;
    }

    private String safeRequestPostData(com.microsoft.playwright.Request request) {
        if (request == null) {
            return "";
        }
        try {
            String postData = request.postData();
            return postData == null ? "" : postData;
        } catch (Exception ignored) {
            return "";
        }
    }

    private boolean payloadContainsOverviewSelectedValue(String payload) {
        if (payload == null || payload.isEmpty()) {
            return false;
        }
        String normalized = payload.replace("%20", " ").replace("\\u0022", "\"");
        return (normalized.contains(SELECTED_VALUE_KEY) || normalized.contains("\"selectedValue\""))
                && normalized.contains(TOTAL_CANDIDATES_MARKER);
    }

    /** Polls until metrics are captured in the ref, or timeout. */
    private OverviewMetricsSnapshot waitForCapturedMetrics(
            AtomicReference<OverviewMetricsSnapshot> metricsRef,
            long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            OverviewMetricsSnapshot snap = metricsRef.get();
            if (snap != null && !snap.isEmpty()) {
                return snap;
            }
            page.waitForTimeout(500);
        }
        return metricsRef.get();
    }

    /** Reloads results page so UBA and overview search API calls fire again. */
    private void reloadTalentPulsePageAndRecaptureMetrics(
            AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef,
            AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef,
            String keyword,
            String designation) {
        ubaMetricsRef.set(null);
        overviewApiMetricsRef.set(null);
        String urlBeforeReload = page.url();
        System.out.println("Reloading page: " + urlBeforeReload);
        page.reload(new Page.ReloadOptions()
                .setWaitUntil(WaitUntilState.NETWORKIDLE)
                .setTimeout(60000));
        System.out.println("Page reloaded. Listening for UBA selectedValue and overview API (keyword="
                + keyword + ", designation=" + designation + ")...");
    }

    /**
     * Compares UI h1 metrics with UBA {@code selectedValue} and overview API ({@code count}/{@code ctc}/{@code hike}/{@code females}).
     */
    private boolean compareOverviewMetricsAcrossSources(
            OverviewMetricsSnapshot ui,
            OverviewMetricsSnapshot uba,
            OverviewMetricsSnapshot overviewApi,
            String currentUrl) {
        printTripleOverviewMetricsComparison(ui, uba, overviewApi, currentUrl);

        boolean uiVsUba = compareOverviewMetrics(ui, uba);
        boolean uiVsOverview = compareOverviewMetrics(ui, overviewApi);
        boolean ubaVsOverview = compareOverviewMetrics(uba, overviewApi);

        System.out.println("Pairwise results -> UI vs UBA: " + uiVsUba
                + " | UI vs Overview API: " + uiVsOverview
                + " | UBA vs Overview API: " + ubaVsOverview);

        return uiVsUba && uiVsOverview && ubaVsOverview;
    }

    private void printTripleOverviewMetricsComparison(
            OverviewMetricsSnapshot ui,
            OverviewMetricsSnapshot uba,
            OverviewMetricsSnapshot overviewApi,
            String currentUrl) {
        System.out.println("\n----- Overview Metrics Comparison (UI | UBA | Overview API) -----");
        System.out.println(String.format("%-18s | %-16s | %-16s | %-16s | %s",
                "Metric", "UI", "UBA", "Overview API", "All match"));
        System.out.println("-----------------------------------------------------------------------------------------------");
        printTripleMetricRow("Total candidates", ui.totalCandidates, uba.totalCandidates, overviewApi.totalCandidates, "total");
        printTripleMetricRow("Median CTC", ui.medianCtc, uba.medianCtc, overviewApi.medianCtc, "ctc");
        printTripleMetricRow("Expected hike", ui.expectedHike, uba.expectedHike, overviewApi.expectedHike, "percent");
        printTripleMetricRow("Female Emp.", ui.femaleEmp, uba.femaleEmp, overviewApi.femaleEmp, "female");
        System.out.println("Page URL: " + currentUrl);
        System.out.println("-------------------------------------------------------------------------------\n");
    }

    private void printTripleMetricRow(
            String label, String uiValue, String ubaValue, String overviewValue, String metricType) {
        boolean uiUba = metricsMatchByType(uiValue, ubaValue, metricType);
        boolean uiOverview = metricsMatchByType(uiValue, overviewValue, metricType);
        boolean ubaOverview = metricsMatchByType(ubaValue, overviewValue, metricType);
        boolean allMatch = uiUba && uiOverview && ubaOverview;
        System.out.println(String.format("%-18s | %-16s | %-16s | %-16s | %s",
                label,
                safeDisplay(uiValue),
                safeDisplay(ubaValue),
                safeDisplay(overviewValue),
                allMatch ? "PASS" : "FAIL"));
    }

    private boolean metricsMatchByType(String left, String right, String metricType) {
        switch (metricType) {
            case "total":
                return metricValuesMatchTotalCandidates(left, right);
            case "ctc":
                return metricValuesMatchCtc(left, right);
            case "female":
                return metricValuesMatchFemalePercent(left, right);
            case "percent":
            default:
                return metricValuesMatchPercent(left, right);
        }
    }

    private boolean payloadMatchesSearch(String postData, String keyword, String designation) {
        if (postData == null || postData.isEmpty()) {
            return true;
        }
        // Overview-metric UBA events are identified by selectedValue content, not always by keyword text
        if (payloadContainsOverviewSelectedValue(postData)) {
            return true;
        }
        boolean hasKeyword = !isBlank(keyword) && containsIgnoreCase(postData, keyword);
        boolean hasDesignation = !isBlank(designation) && containsIgnoreCase(postData, designation);
        return hasKeyword || hasDesignation;
    }

    private String extractSelectedValueForLog(JsonNode root) {
        JsonNode selectedValue = findSelectedValueArray(root);
        if (selectedValue != null) {
            return selectedValue.toString();
        }
        return "(selectedValue not found)";
    }

    /** Finds {@code selectedValue} array anywhere in UBA JSON (root or nested under events/data). */
    private JsonNode findSelectedValueArray(JsonNode root) {
        if (root == null) {
            return null;
        }
        if (root.has(SELECTED_VALUE_KEY)) {
            JsonNode selectedValue = root.get(SELECTED_VALUE_KEY);
            if (selectedValue.isArray() && selectedValue.size() > 0) {
                return selectedValue;
            }
        }
        if (root.isObject()) {
            var fields = root.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                JsonNode found = findSelectedValueArray(entry.getValue());
                if (found != null) {
                    return found;
                }
            }
        } else if (root.isArray()) {
            for (JsonNode child : root) {
                JsonNode found = findSelectedValueArray(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    public void verifyTalentPulseResultsUrl(String currentUrl) {
        Assert.assertTrue(
                currentUrl.contains(EXPECTED_PULSE_URL_PART),
                "URL should contain '" + EXPECTED_PULSE_URL_PART + "' but was: " + currentUrl);
        Assert.assertTrue(
                currentUrl.contains("/pulse/talent"),
                "URL should be Talent Pulse results page (/pulse/talent) but was: " + currentUrl);
        System.out.println("URL verification PASSED");
    }

    public void waitForOverviewMetricsOnResultsPage() {
        page.waitForSelector(overviewMetricCounts, new Page.WaitForSelectorOptions().setTimeout(60000));
        page.locator(overviewMetricCounts).nth(OVERVIEW_METRIC_COUNT - 1)
                .waitFor(new com.microsoft.playwright.Locator.WaitForOptions().setTimeout(60000));
    }

    /**
     * Reads overview counts from UI in fixed order:
     * index 0 = Total candidates, 1 = Median CTC, 2 = Expected hike, 3 = Female Emp.
     */
    public OverviewMetricsSnapshot captureUiOverviewMetrics() {
        OverviewMetricsSnapshot ui = new OverviewMetricsSnapshot();
        List<String> counts = page.locator(overviewMetricCounts).allTextContents().stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        System.out.println("UI h1 counts found (" + counts.size() + "): " + counts);

        if (counts.size() >= 1) {
            ui.totalCandidates = counts.get(0);
        }
        if (counts.size() >= 2) {
            ui.medianCtc = counts.get(1);
        }
        if (counts.size() >= 3) {
            ui.expectedHike = counts.get(2);
        }
        if (counts.size() >= 4) {
            ui.femaleEmp = counts.get(3);
        }

        System.out.println("UI metrics   : " + ui);
        return ui;
    }

    public void printOverviewMetricsComparison(
            OverviewMetricsSnapshot ui,
            OverviewMetricsSnapshot api,
            String currentUrl) {
        System.out.println("\n----- Overview Metrics Comparison -----");
        System.out.println(String.format("%-18s | %-22s | %-22s | %s",
                "Metric", "UI Value", "API Value", "Match"));
        System.out.println("-------------------------------------------------------------------------------------");
        printMetricRow("Total candidates", ui.totalCandidates, api.totalCandidates, "total");
        printMetricRow("Median CTC", ui.medianCtc, api.medianCtc, "ctc");
        printMetricRow("Expected hike", ui.expectedHike, api.expectedHike, "percent");
        printMetricRow("Female Emp.", ui.femaleEmp, api.femaleEmp, "female");
        System.out.println("Page URL: " + currentUrl);
        System.out.println("---------------------------------------\n");
    }

    private void printMetricRow(String label, String uiValue, String apiValue, String metricType) {
        boolean match;
        switch (metricType) {
            case "total":
                match = metricValuesMatchTotalCandidates(uiValue, apiValue);
                break;
            case "ctc":
                match = metricValuesMatchCtc(uiValue, apiValue);
                break;
            case "percent":
                match = metricValuesMatchPercent(uiValue, apiValue);
                break;
            case "female":
                match = metricValuesMatchFemalePercent(uiValue, apiValue);
                break;
            default:
                match = metricValuesMatch(uiValue, apiValue);
        }
        System.out.println(String.format("%-18s | %-22s | %-22s | %s",
                label,
                safeDisplay(uiValue),
                safeDisplay(apiValue),
                match ? "PASS" : "FAIL"));
    }

    private String safeDisplay(String value) {
        return (value == null || value.isEmpty()) ? "(empty)" : value;
    }

    public boolean compareOverviewMetrics(OverviewMetricsSnapshot ui, OverviewMetricsSnapshot api) {
        Map<String, Boolean> results = new LinkedHashMap<>();
        results.put("Total candidates", metricValuesMatchTotalCandidates(ui.totalCandidates, api.totalCandidates));
        results.put("Median CTC", metricValuesMatchCtc(ui.medianCtc, api.medianCtc));
        results.put("Expected hike", metricValuesMatchPercent(ui.expectedHike, api.expectedHike));
        results.put("Female Emp.", metricValuesMatchFemalePercent(ui.femaleEmp, api.femaleEmp));

        boolean allMatched = results.values().stream().allMatch(Boolean::booleanValue);
        results.forEach((metric, matched) ->
                System.out.println((matched ? "PASS" : "FAIL") + " -> " + metric));
        return allMatched;
    }

    public boolean metricValuesMatch(String uiValue, String apiValue) {
        if (isBlank(apiValue)) {
            return false;
        }
        if (isBlank(uiValue)) {
            return false;
        }
        String normalizedUi = normalizeMetricValue(uiValue);
        String normalizedApi = normalizeMetricValue(apiValue);
        return normalizedUi.equals(normalizedApi)
                || normalizedUi.contains(normalizedApi)
                || normalizedApi.contains(normalizedUi);
    }

    /** Dynamic match for Total candidates (UI {@code 26K} vs API {@code 25722}, or {@code 36} vs {@code 36486}). */
    public boolean metricValuesMatchTotalCandidates(String uiValue, String apiValue) {
        Double ui = parseCandidateCountNumeric(uiValue);
        Double api = parseCandidateCountNumeric(apiValue);
        if (ui == null || api == null) {
            return false;
        }
        if (Math.round(ui) == Math.round(api)) {
            return true;
        }
        if (candidateCountsMatchWithThousandsAbbreviation(ui, api)) {
            return true;
        }
        // UI K labels expand to thousands (26K -> 26000); compare rounded K units (26 vs 25.7).
        if (ui >= 1000 && api >= 1000) {
            double uiK = ui / 1000.0;
            double apiK = api / 1000.0;
            if (Math.round(uiK) == Math.round(apiK)) {
                return true;
            }
            if (Math.abs(uiK - apiK) < 0.55) {
                return true;
            }
        }
        return false;
    }

    /**
     * UI widgets often abbreviate counts ({@code 26K}, {@code 2K}) while APIs return exact integers.
     * Also handles UI reading {@code 36} when the widget displays {@code 36K}.
     */
    private boolean candidateCountsMatchWithThousandsAbbreviation(double ui, double api) {
        if (api >= 1000 && ui > 0 && ui < 10000) {
            double apiInK = api / 1000.0;
            if (Math.round(apiInK) == Math.round(ui)) {
                return true;
            }
            if (Math.abs(apiInK - ui) < 0.55) {
                return true;
            }
        }
        if (ui >= 1000 && api > 0 && api < 10000) {
            double uiInK = ui / 1000.0;
            if (Math.round(uiInK) == Math.round(api)) {
                return true;
            }
            if (Math.abs(uiInK - api) < 0.55) {
                return true;
            }
        }
        return false;
    }

    private Double parseCandidateCountNumeric(String value) {
        if (isBlank(value)) {
            return null;
        }
        String normalized = value.replace(",", "").replaceAll("\\s+", "").trim();
        Matcher kSuffix = Pattern.compile("(?i)^([\\d.]+)K$").matcher(normalized);
        if (kSuffix.matches()) {
            try {
                return Double.parseDouble(kSuffix.group(1)) * 1000;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (normalized.toUpperCase().contains("L")) {
            return null;
        }
        return parseNumericValue(normalized);
    }

    private Double parseNumericValue(String value) {
        if (isBlank(value)) {
            return null;
        }
        String num = value.replace(",", "").replaceAll("[^0-9.]", "").trim();
        if (isBlank(num)) {
            return null;
        }
        try {
            return Double.parseDouble(num);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Dynamic match for percentage metrics (Expected hike). */
    public boolean metricValuesMatchPercent(String uiValue, String apiValue) {
        String ui = percentNumber(uiValue);
        String api = percentNumber(apiValue);
        return !isBlank(ui) && ui.equals(api);
    }

    /**
     * Female % on UI is rounded (e.g. 41%) while overview API may return decimals (e.g. 40.74).
     * Compare using rounded whole-number percent.
     */
    public boolean metricValuesMatchFemalePercent(String uiValue, String apiValue) {
        Double api = parsePercentAsDouble(apiValue);
        if (api == null) {
            return false;
        }
        // UI shows "(<1%)" / "<1%" for any share below 1%.
        if (uiValue != null && uiValue.contains("<")) {
            return api < 1.0;
        }
        Double ui = parsePercentAsDouble(uiValue);
        if (ui == null) {
            return false;
        }
        return Math.round(ui) == Math.round(api);
    }

    private Double parsePercentAsDouble(String value) {
        if (isBlank(value)) {
            return null;
        }
        String trimmed = value.trim().toLowerCase();
        if (trimmed.contains("<")) {
            return 0.0;
        }
        String num = percentNumber(value);
        if (isBlank(num)) {
            return null;
        }
        try {
            return Double.parseDouble(num);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Dynamic match for CTC metric (handles spaces, currency symbols, and API numeric-only values). */
    public boolean metricValuesMatchCtc(String uiValue, String apiValue) {
        Double uiNum = parseNumericFromCtc(uiValue);
        Double apiNum = parseNumericFromCtc(apiValue);
        if (uiNum != null && apiNum != null) {
            return Math.abs(uiNum - apiNum) <= 0.05;
        }
        String ui = ctcComparableValue(uiValue);
        String api = ctcComparableValue(apiValue);
        return !isBlank(ui) && ui.equals(api);
    }

    private String ctcComparableValue(String value) {
        if (isBlank(value)) {
            return "";
        }
        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)?)").matcher(value);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return normalizeCtc(value);
    }

    /** Parses UBA {@code selectedValue} (object map or "Label: value" string array). */
    private OverviewMetricsSnapshot parseOverviewMetricsFromSelectedValue(JsonNode root) {
        OverviewMetricsSnapshot api = new OverviewMetricsSnapshot();
        JsonNode selectedValue = findSelectedValueArray(root);
        if (selectedValue == null) {
            return api;
        }
        if (selectedValue.size() == 0) {
            return api;
        }

        JsonNode first = selectedValue.get(0);

        // Format A: selectedValue[0] is object { "Total Candidates": 27, "Median CTC": "5.8 L", ... }
        if (first.isObject()) {
            api.totalCandidates = getJsonValueAsText(first, "Total Candidates");
            api.medianCtc = getJsonValueAsText(first, "Median CTC");
            api.expectedHike = getJsonValueAsText(first, "Expected Hike");
            api.femaleEmp = first.has("Female Emp.") ? getJsonValueAsText(first, "Female Emp.")
                    : getJsonValueAsText(first, "Female Emp");
            return api;
        }

        // Format B: selectedValue is ["Total Candidates: 27", "Median CTC: 5.8 L", ...] (UBA payload)
        if (first.isTextual()) {
            if (selectedValue.size() > 0) {
                api.totalCandidates = extractValueFromLabelPair(selectedValue.get(0).asText());
            }
            if (selectedValue.size() > 1) {
                api.medianCtc = extractValueFromLabelPair(selectedValue.get(1).asText());
            }
            if (selectedValue.size() > 2) {
                api.expectedHike = extractValueFromLabelPair(selectedValue.get(2).asText());
            }
            if (selectedValue.size() > 3) {
                api.femaleEmp = extractValueFromLabelPair(selectedValue.get(3).asText());
            }
        }
        return api;
    }

    /** Extracts value from strings like "Total Candidates: 27" or "Female Emp.: 41%". */
    private String extractValueFromLabelPair(String labelValuePair) {
        if (labelValuePair == null) {
            return "";
        }
        int colonIdx = labelValuePair.indexOf(':');
        if (colonIdx < 0) {
            return labelValuePair.trim();
        }
        return labelValuePair.substring(colonIdx + 1).trim();
    }

    private OverviewMetricsSnapshot parseOverviewMetricsFallback(JsonNode root) {
        OverviewMetricsSnapshot api = new OverviewMetricsSnapshot();
        if (root == null) {
            return api;
        }
        api.totalCandidates = findFirstJsonText(root,
                "count", "totalCandidates", "totalCount", "candidateCount", "total_candidates");
        api.medianCtc = findFirstJsonText(root,
                "ctc", "medianCTC", "medianCtc", "annualMedianCTC", "annualMedianCtc", "median_ctc");
        api.expectedHike = findFirstJsonText(root,
                "hike", "expectedHike", "expectedHikePercent", "expected_hike", "expectedHikePercentage");
        api.femaleEmp = findFirstJsonText(root,
                "females", "femaleComposition", "femaleEmployees", "femaleEmp", "female_employees", "femalePercentage");
        return api;
    }

    private String getJsonValueAsText(JsonNode obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isNull()) {
            return "";
        }
        JsonNode v = obj.get(key);
        if (v.isTextual()) {
            return v.asText().trim();
        }
        if (v.isNumber()) {
            return v.asText().trim();
        }
        // sometimes metrics can be nested objects; stringify defensively
        return v.toString().trim();
    }

    private String findFirstJsonText(JsonNode node, String... keys) {
        for (String key : keys) {
            JsonNode found = findNodeByKey(node, key);
            if (found != null && !found.isNull() && !found.asText().trim().isEmpty()) {
                return found.asText().trim();
            }
        }
        return "";
    }

    private JsonNode findNodeByKey(JsonNode node, String key) {
        if (node == null) {
            return null;
        }
        if (node.has(key) && node.get(key).isValueNode()) {
            return node.get(key);
        }
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                JsonNode childResult = findNodeByKey(entry.getValue(), key);
                if (childResult != null) {
                    return childResult;
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                JsonNode childResult = findNodeByKey(child, key);
                if (childResult != null) {
                    return childResult;
                }
            }
        }
        return null;
    }

    private String normalizeMetricValue(String value) {
        return value.replace("\u00A0", " ")
                .replaceAll("[,]", "")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String percentNumber(String value) {
        if (value == null) return "";
        // Keep digits and '.' only (so "68%" -> "68", "41 %" -> "41")
        String num = value.replaceAll("[^0-9.]", "").trim();
        return num;
    }

    private String normalizeCtc(String value) {
        if (value == null) return "";
        // Keep numeric + unit markers; normalize "₹ 5.8 L" == "5.8L"
        String v = value.replace("\u00A0", " ").trim().toLowerCase();
        v = v.replaceAll("[₹,\\s]", "");
        return v;
    }

    private boolean containsIgnoreCase(String haystack, String needle) {
        if (haystack == null || needle == null) return false;
        return haystack.toLowerCase().contains(needle.toLowerCase());
    }

    // ==================== WAITS ====================
    public void waitForRecentSearchesVisible() {
        page.waitForSelector(recentSearchText);
    }

    public void waitForNlpSuggestionsVisible() {
        page.waitForSelector(suggestionContent);
    }

    public void waitForDownloadNowVisible() {
        page.waitForSelector(downloadNowButton);
    }

    public void waitForPreparingToDownloadMessage() {
        page.locator(preparingToDownloadText).waitFor();
    }

    public void waitForReportDownloadedMessage() {
        page.locator(reportDownloadedText).waitFor();
    }

    // ==================== GETTERS - Tabs & titles ====================
    public String getTalentViewTab() throws Exception {
        waitForLandingTabsReady();
        String tabText = readTalentViewTabText();
        if (tabText.endsWith("New")) {
            return tabText.substring(0, tabText.length() - 3).trim();
        }
        return tabText;
    }

    public String getCompetitorViewTab() throws Exception {
        String tabText = generic.getText(page, competitorViewTab).trim();
        if (tabText.endsWith("New")) {
            return tabText.substring(0, tabText.length() - 3).trim();
        }
        return tabText;
    }

    public String getTalentViewTabTitle() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, talentViewTabTitle).trim();
    }

    public String getCompetitorViewTabTitle() throws Exception {
        return generic.getText(page, competitorViewTabTitle).trim();
    }

    public String getSearchFormTab() throws Exception {
        return generic.getText(page, searchFormTab).trim();
    }

    public String getAiSearchAssistTab() throws Exception {
        return generic.getText(page, aiSearchAssist).trim();
    }

    public String getAiSearchAssistTitle() throws Exception {
        return generic.getText(page, aiSearchAssistTitle);
    }

    public String getAiSearchAssistSubTitle() throws Exception {
        return generic.getText(page, aiSearchAssistSubTitle);
    }

    // ==================== GETTERS - Talent view form ====================
    public String getKeySkillsTitle() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, keySkillsTitle);
    }

    public String getTalentViewTabBooleanOff() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, talentViewTabBooleanOff);
    }

    public String getTalentViewCheckBox1() throws Exception {
        return generic.getText(page, talentViewCheckBox1);
    }

    public String getTalentViewCheckBox2() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, talentViewCheckBox2);
    }

    public String getLocationTitle() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, locationTitle);
    }

    public String getWorkExperienceTitle() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, workExperienceTitle);
    }

    public String getSubmitButton() throws Exception {
        clickSearchFormTab();
        return generic.getText(page, continueButton);
    }

    public String getDepartmentTile() throws Exception {
        return generic.getText(page, departmentTile);
    }

    public String getCompanyTitle() throws Exception {
        return generic.getText(page, companyTitle);
    }

    // ==================== GETTERS - Insight cards ====================
    public String getTalentPulseCardText1() throws Exception {
        return generic.getText(page, talentPulseCardText1);
    }

    public String getTalentPulseCardText2() throws Exception {
        return generic.getText(page, talentPulseCardText2);
    }

    public String getTalentPulseCardText3() throws Exception {
        return generic.getText(page, talentPulseCardText3);
    }

    // ==================== GETTERS - Designation ====================
    public String getDesignationTitleText() {
        clickSearchFormTabSilently();
        return page.locator(designationTitle).textContent().trim();
    }

    public String getIncludeSimilarDesignationsLabelText() {
        return page.locator(includeSimilarDesignationsLabel).textContent().trim();
    }

    public String getSearchCurrentDesignationLabelText() {
        return page.locator(searchCurrentDesignationLabel).textContent().trim();
    }

    public List<String> getRecentSearchesTexts() {
        return page.locator(recentSearchText).allTextContents().stream()
                .map(String::trim).collect(Collectors.toList());
    }

    public List<String> getNlpSuggestionsTexts() {
        return page.locator(suggestionContent).allTextContents().stream()
                .map(String::trim).collect(Collectors.toList());
    }

    public String getFirstPopularQueryText() {
        return page.locator(popularQuery).textContent().trim();
    }

    // ==================== VISIBILITY / STATE ====================
    public boolean isTalentViewTabVisible() {
        try {
            waitForLandingTabsReady();
            return page.locator(talentViewTab).first().isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isCompetitorViewTabVisible() {
        return page.locator(competitorViewTab).isVisible();
    }

    public boolean isDesignationTitleVisible() {
        clickSearchFormTabSilently();
        return page.locator(designationTitle).isVisible();
    }

    public boolean isSearchCurrentDesignationLabelVisible() {
        return page.locator(searchCurrentDesignationLabel).isVisible();
    }

    public boolean isSearchCurrentDesignationCheckboxChecked() {
        return page.locator(searchCurrentDesignationCheckbox).isVisible();
    }

    public boolean isIncludeSimilarDesignationsLabelVisible() {
        return page.locator(includeSimilarDesignationsLabel).isVisible();
    }

    public boolean isIncludeSimilarDesignationsCheckboxUnChecked() {
        return page.locator(includeSimilarDesignationsCheckbox).isVisible();
    }

    public boolean talentViewBooleanCheckOff() {
        clickSearchFormTabSilently();
        page.waitForSelector(booleanOff);
        return generic.isVisible(page, booleanOff);
    }

    public boolean talentViewResumeCheckboxChecked() {
        return generic.isVisible(page, talentViewCheckBox1Checked);
    }

    public boolean isSkillMandatoryCheckboxDisabled() throws Exception {
        clickSearchFormTabSilently();
        return generic.isVisible(page, talentViewCheckBox2UnChecked);
    }

    public boolean isContinueButtonDisabledWithText() throws Exception {
        String actualText = generic.getText(page, continueButtonDisable).trim();
        boolean isDisabled = page.locator(continueButtonDisable).isDisabled();
        return isDisabled && "Continue".equals(actualText);
    }

    public boolean isContinueButtonEnabledWithText() throws Exception {
        String actualText = generic.getText(page, continueButtonEnable).trim();
        boolean isEnabled = page.locator(continueButtonEnable).isEnabled();
        return isEnabled && "Continue".equals(actualText);
    }

    public boolean isDownloadNowVisible() {
        return page.locator(downloadNowButton).isVisible();
    }

    public boolean isPreparingToDownloadVisible() {
        return page.locator(preparingToDownloadText).isVisible();
    }

    public boolean isReportDownloadedVisible() {
        return page.locator(reportDownloadedText).isVisible();
    }

    // ==================== VERIFICATIONS ====================
    public boolean verifyBannerText(String expectedMsg) {
        String actualMsg = generic.getText(page, bannerText).trim();
        String normalizedActual = actualMsg.replace("\u00A0", " ").replaceAll("\\s+", " ").trim();
        String normalizedExpected = expectedMsg.replace("\u00A0", " ").replaceAll("\\s+", " ").trim();
        return normalizedActual.equalsIgnoreCase(normalizedExpected);
    }

    public boolean verifyPopularQueriesTitle() {
        String actualTitle = generic.getText(page, popularQueriesTitle).trim();
        return actualTitle.equalsIgnoreCase("Popular queries");
    }

    public boolean verifyPopularQueryInInput(String expectedQuery) {
        return page.locator(nlpInputField).inputValue().trim().equals(expectedQuery);
    }

    public boolean verifyQueryInInputBox(String expectedQuery) {
        return page.locator(nlpInputField).inputValue().trim().equals(expectedQuery);
    }

    public boolean verifyNlpQueryVisible(String expectedQuery) {
        return generic.getText(page, nlpQueryLocator).trim().equals(expectedQuery);
    }

    // ==================== PRIVATE HELPERS ====================
    private void clickSearchFormTabSilently() {
        try {
            if (page.locator(searchFormTab).isVisible() && !page.locator(talentViewTabTitle).isVisible()) {
                generic.click(page, searchFormTab);
                page.waitForSelector(talentViewTabTitle);
            }
        } catch (Exception ignored) {
            // Search form may already be active
        }
    }

    /** Clears post-filter state so tests 004–015 run with standard (non-filter) behaviour. */
    private void resetStandardVerificationState() {
        postFilterVerificationContext = false;
        lastSelectedLocationCities = new ArrayList<>();
    }

    private void beginPostFilterVerificationContext() {
        resetStandardVerificationState();
        postFilterVerificationContext = true;
    }

    private void endPostFilterVerificationContext() {
        postFilterVerificationContext = false;
        lastSelectedLocationCities = new ArrayList<>();
    }

    /** Strips candidate-count suffix from filter option labels, e.g. {@code Bengaluru(26K)} → {@code Bengaluru}. */
    private String normalizeFilterOptionLabel(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String decoded = decodeBasicHtmlEntities(raw.trim());
        int parenIdx = decoded.indexOf('(');
        if (parenIdx > 0) {
            return decoded.substring(0, parenIdx).trim();
        }
        return decoded;
    }

    private String normalizeLocationFilterLabel(String raw) {
        return normalizeFilterOptionLabel(raw);
    }

    private Set<String> normalizeLocationLabelSet(List<String> labels) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String label : labels) {
            String city = normalizeFilterOptionLabel(label);
            if (!city.isEmpty()) {
                normalized.add(city);
            }
        }
        return normalized;
    }

    private Set<String> normalizeIndustryLabelSet(List<String> labels) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String label : labels) {
            String industry = normalizeFilterOptionLabel(label);
            if (!industry.isEmpty()) {
                normalized.add(normalizeIndustryName(industry));
            }
        }
        return normalized;
    }

    private Set<String> normalizeCompanyLabelSet(List<String> labels) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String label : labels) {
            String company = normalizeFilterOptionLabel(label);
            if (!company.isEmpty()) {
                normalized.add(normalizeCompanyName(company));
            }
        }
        return normalized;
    }

    private boolean verifyLocationFilterSelectionMatchesWidget(List<String> firstTwo, List<String> lastTwo) {
        System.out.println("\n--- Location filter selection vs widget ---");
        List<String> rawSelected = new ArrayList<>();
        rawSelected.addAll(firstTwo);
        rawSelected.addAll(lastTwo);
        System.out.println("Selected location labels (raw): " + rawSelected);

        Set<String> selectedLabels = normalizeLocationLabelSet(rawSelected);
        System.out.println("Selected location labels (normalized): " + selectedLabels);

        scrollToLocationDistributionWidget();
        Set<String> widgetSet = normalizeLocationLabelSet(getLocationWidgetNames());
        System.out.println("Location widget labels (normalized): " + widgetSet);

        boolean sizeMatch = widgetSet.size() == selectedLabels.size();
        if (!sizeMatch) {
            System.out.println("FAIL -> Location widget shows a different number of cities than were selected. "
                    + "selected=" + selectedLabels + " widget=" + widgetSet);
        }

        List<String> missingFromWidget = new ArrayList<>();
        for (String label : selectedLabels) {
            if (!widgetSet.contains(label)) {
                missingFromWidget.add(label);
            }
        }
        if (!missingFromWidget.isEmpty()) {
            System.out.println("FAIL -> Selected locations missing from Location widget: " + missingFromWidget);
        }

        List<String> extrasInWidget = new ArrayList<>();
        for (String label : widgetSet) {
            if (!selectedLabels.contains(label)) {
                extrasInWidget.add(label);
            }
        }
        if (!extrasInWidget.isEmpty()) {
            System.out.println("FAIL -> Location widget shows cities that were not selected: " + extrasInWidget);
        }

        if (postFilterVerificationContext) {
            lastSelectedLocationCities = new ArrayList<>(widgetSet);
            System.out.println("Map marker letters from filtered cities: "
                    + resolveLocationMapMarkerTargets());
        }

        boolean matched = sizeMatch && missingFromWidget.isEmpty() && extrasInWidget.isEmpty();
        System.out.println("Location filter -> widget match: " + matched);
        return matched;
    }

    private boolean verifyIndustryFilterSelectionMatchesWidget(List<String> firstTwo, List<String> lastTwo) {
        System.out.println("\n--- Industry filter selection vs widget ---");
        List<String> rawSelected = new ArrayList<>();
        rawSelected.addAll(firstTwo);
        rawSelected.addAll(lastTwo);
        System.out.println("Selected industry labels (raw): " + rawSelected);

        Set<String> selectedLabels = normalizeIndustryLabelSet(rawSelected);
        System.out.println("Selected industry labels (normalized): " + selectedLabels);

        scrollToIndustryWidget();
        Set<String> widgetSet = normalizeIndustryLabelSet(getIndustryWidgetNames());
        System.out.println("Industry widget labels (normalized): " + widgetSet);

        boolean sizeMatch = widgetSet.size() == selectedLabels.size();
        if (!sizeMatch) {
            System.out.println("FAIL -> Industry widget shows a different number of industries than were selected. "
                    + "selected=" + selectedLabels + " widget=" + widgetSet);
        }

        List<String> missingFromWidget = new ArrayList<>();
        for (String label : selectedLabels) {
            if (!widgetSet.contains(label)) {
                missingFromWidget.add(label);
            }
        }
        if (!missingFromWidget.isEmpty()) {
            System.out.println("FAIL -> Selected industries missing from Industry widget: " + missingFromWidget);
        }

        List<String> extrasInWidget = new ArrayList<>();
        for (String label : widgetSet) {
            if (!selectedLabels.contains(label)) {
                extrasInWidget.add(label);
            }
        }
        if (!extrasInWidget.isEmpty()) {
            System.out.println("FAIL -> Industry widget shows industries that were not selected: " + extrasInWidget);
        }

        boolean matched = sizeMatch && missingFromWidget.isEmpty() && extrasInWidget.isEmpty();
        System.out.println("Industry filter -> widget match: " + matched);
        return matched;
    }

    private boolean verifyCompanyFilterSelectionMatchesWidget(List<String> firstTwo, List<String> lastTwo) {
        System.out.println("\n--- Company filter selection vs widget ---");
        List<String> rawSelected = new ArrayList<>();
        rawSelected.addAll(firstTwo);
        rawSelected.addAll(lastTwo);
        System.out.println("Selected company labels (raw): " + rawSelected);

        Set<String> selectedLabels = normalizeCompanyLabelSet(rawSelected);
        System.out.println("Selected company labels (normalized): " + selectedLabels);

        scrollToCompanyWidget();
        Set<String> widgetSet = normalizeCompanyLabelSet(getCompanyWidgetNames());
        System.out.println("Company widget labels (normalized): " + widgetSet);

        boolean sizeMatch = widgetSet.size() == selectedLabels.size();
        if (!sizeMatch) {
            System.out.println("FAIL -> Company widget shows a different number of companies than were selected. "
                    + "selected=" + selectedLabels + " widget=" + widgetSet);
        }

        List<String> missingFromWidget = new ArrayList<>();
        for (String label : selectedLabels) {
            if (!widgetSet.contains(label)) {
                missingFromWidget.add(label);
            }
        }
        if (!missingFromWidget.isEmpty()) {
            System.out.println("FAIL -> Selected companies missing from Company widget: " + missingFromWidget);
        }

        List<String> extrasInWidget = new ArrayList<>();
        for (String label : widgetSet) {
            if (!selectedLabels.contains(label)) {
                extrasInWidget.add(label);
            }
        }
        if (!extrasInWidget.isEmpty()) {
            System.out.println("FAIL -> Company widget shows companies that were not selected: " + extrasInWidget);
        }

        boolean matched = sizeMatch && missingFromWidget.isEmpty() && extrasInWidget.isEmpty();
        System.out.println("Company filter -> widget match: " + matched);
        return matched;
    }

    private boolean verifyOverviewMetricsOnCurrentPage(
            AtomicReference<OverviewMetricsSnapshot> ubaMetricsRef,
            AtomicReference<OverviewMetricsSnapshot> overviewApiMetricsRef,
            String keyword,
            String designation,
            String currentUrl) throws Exception {
        System.out.println("\n========== Overview Metrics Verification START ==========");
        OverviewMetricsSnapshot uiMetrics = captureUiOverviewMetrics();
        OverviewMetricsSnapshot ubaMetrics = waitForCapturedMetrics(ubaMetricsRef, UBA_CAPTURE_WAIT_MS);
        OverviewMetricsSnapshot overviewApiMetrics =
                waitForCapturedMetrics(overviewApiMetricsRef, OVERVIEW_API_CAPTURE_WAIT_MS);

        if (needsMetricsRecapture(ubaMetrics, overviewApiMetrics)) {
            System.out.println("WARNING: UBA and/or overview API metrics not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureMetrics(ubaMetricsRef, overviewApiMetricsRef, keyword, designation);
            waitForOverviewMetricsOnResultsPage();
            page.waitForTimeout(2000);
            uiMetrics = captureUiOverviewMetrics();
            ubaMetrics = waitForCapturedMetrics(ubaMetricsRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            overviewApiMetrics = waitForCapturedMetrics(overviewApiMetricsRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (ubaMetrics == null || ubaMetrics.isEmpty()) {
            ubaMetrics = new OverviewMetricsSnapshot();
            System.out.println("WARNING: UBA selectedValue still not captured after page reload.");
        }
        if (overviewApiMetrics == null || overviewApiMetrics.isEmpty()) {
            overviewApiMetrics = new OverviewMetricsSnapshot();
            System.out.println("WARNING: Overview search API (count/ctc/hike/females) still not captured.");
        }

        boolean matched = compareOverviewMetricsAcrossSources(uiMetrics, ubaMetrics, overviewApiMetrics, currentUrl);
        System.out.println("========== Overview Metrics Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyLocationDistributionOnCurrentPage(
            AtomicReference<List<LocationDistributionEntry>> locationApiRef,
            String currentUrl) {
        System.out.println("\n========== Location Distribution Verification START ==========");
        List<LocationDistributionEntry> uiLocations = captureUiLocationDistribution();
        List<LocationDistributionEntry> apiLocations =
                waitForLocationApiDistribution(locationApiRef, LOCATION_API_CAPTURE_WAIT_MS);

        if (apiLocations == null || apiLocations.isEmpty()) {
            System.out.println("WARNING: Location API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureLocation(locationApiRef);
            page.waitForTimeout(2000);
            scrollToLocationDistributionWidget();
            uiLocations = captureUiLocationDistribution();
            apiLocations = waitForLocationApiDistribution(locationApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiLocations == null) {
            apiLocations = new ArrayList<>();
        }
        if (!apiLocations.isEmpty()) {
            lastLocationApiSnapshot = new ArrayList<>(apiLocations);
        }
        refreshSelectedLocationCitiesFromDistribution(uiLocations, apiLocations);

        boolean matched = compareLocationDistribution(uiLocations, apiLocations, currentUrl);
        System.out.println("========== Location Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyCompanyDistributionOnCurrentPage(
            AtomicReference<List<CompanyDistributionEntry>> companyApiRef,
            String currentUrl) {
        System.out.println("\n========== Company Distribution Verification START ==========");
        List<CompanyDistributionEntry> uiCompanies = captureUiCompanyDistribution();
        List<CompanyDistributionEntry> apiCompanies =
                waitForCompanyApiDistribution(companyApiRef, COMPANY_API_CAPTURE_WAIT_MS);

        if (apiCompanies == null || apiCompanies.isEmpty()) {
            System.out.println("WARNING: Company API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureCompany(companyApiRef);
            page.waitForTimeout(2000);
            scrollToCompanyWidget();
            uiCompanies = captureUiCompanyDistribution();
            apiCompanies = waitForCompanyApiDistribution(companyApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiCompanies == null) {
            apiCompanies = new ArrayList<>();
        }

        boolean matched = compareCompanyDistribution(uiCompanies, apiCompanies, currentUrl);
        System.out.println("========== Company Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyIndustryDistributionOnCurrentPage(
            AtomicReference<List<IndustryDistributionEntry>> industryApiRef,
            String currentUrl) {
        System.out.println("\n========== Industry Distribution Verification START ==========");
        List<IndustryDistributionEntry> uiIndustries = captureUiIndustryDistribution();
        List<IndustryDistributionEntry> apiIndustries =
                waitForIndustryApiDistribution(industryApiRef, INDUSTRY_API_CAPTURE_WAIT_MS);

        if (apiIndustries == null || apiIndustries.isEmpty()) {
            System.out.println("WARNING: Industry API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureIndustry(industryApiRef);
            page.waitForTimeout(2000);
            scrollToIndustryWidget();
            uiIndustries = captureUiIndustryDistribution();
            apiIndustries = waitForIndustryApiDistribution(industryApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiIndustries == null) {
            apiIndustries = new ArrayList<>();
        }

        boolean matched = compareIndustryDistribution(uiIndustries, apiIndustries, currentUrl);
        System.out.println("========== Industry Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifySkillDistributionOnCurrentPage(
            AtomicReference<List<SkillDistributionEntry>> skillsApiRef,
            String currentUrl) {
        System.out.println("\n========== Skill Distribution Verification START ==========");
        List<SkillDistributionEntry> uiSkills = captureUiSkillDistribution();
        List<SkillDistributionEntry> apiSkills =
                waitForSkillsApiDistribution(skillsApiRef, SKILLS_API_CAPTURE_WAIT_MS);

        if (apiSkills == null || apiSkills.isEmpty()) {
            System.out.println("WARNING: Skills API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureSkills(skillsApiRef);
            page.waitForTimeout(2000);
            scrollToSkillsWidget();
            uiSkills = captureUiSkillDistribution();
            apiSkills = waitForSkillsApiDistribution(skillsApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiSkills == null) {
            apiSkills = new ArrayList<>();
        }

        boolean matched = compareSkillDistribution(uiSkills, apiSkills, currentUrl);
        System.out.println("========== Skill Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyNoticePeriodDistributionOnCurrentPage(
            AtomicReference<List<NoticePeriodDistributionEntry>> noticePeriodApiRef,
            String currentUrl) {
        System.out.println("\n========== Notice Period Distribution Verification START ==========");
        List<NoticePeriodDistributionEntry> uiNoticePeriods = captureUiNoticePeriodDistribution();
        List<NoticePeriodDistributionEntry> apiNoticePeriods =
                waitForNoticePeriodApiDistribution(noticePeriodApiRef, NOTICE_PERIOD_API_CAPTURE_WAIT_MS);

        if (apiNoticePeriods == null || apiNoticePeriods.isEmpty()) {
            System.out.println("WARNING: Notice period API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureNoticePeriod(noticePeriodApiRef);
            page.waitForTimeout(2000);
            scrollToNoticePeriodWidget();
            uiNoticePeriods = captureUiNoticePeriodDistribution();
            apiNoticePeriods = waitForNoticePeriodApiDistribution(
                    noticePeriodApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiNoticePeriods == null) {
            apiNoticePeriods = new ArrayList<>();
        }

        boolean uiApiMatched = compareNoticePeriodDistribution(uiNoticePeriods, apiNoticePeriods, currentUrl);
        boolean percentSumOk = verifyUiNoticePeriodPercentagesSumToHundred(uiNoticePeriods);
        boolean matched = uiApiMatched && percentSumOk;
        System.out.println("========== Notice Period Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifySalaryDistributionOnCurrentPage(
            AtomicReference<List<SalaryDistributionEntry>> salaryDetailsApiRef,
            String currentUrl) {
        System.out.println("\n========== Salary Distribution Verification START ==========");
        List<SalaryDistributionEntry> apiSalary =
                waitForSalaryDetailsApiDistribution(salaryDetailsApiRef, SALARY_DETAILS_API_CAPTURE_WAIT_MS);

        if (apiSalary == null || apiSalary.isEmpty()) {
            System.out.println("WARNING: Salary details API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureSalaryDetails(salaryDetailsApiRef);
            page.waitForTimeout(2000);
            apiSalary = waitForSalaryDetailsApiDistribution(
                    salaryDetailsApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiSalary == null) {
            apiSalary = new ArrayList<>();
        }

        List<SalaryDistributionEntry> uiSalary = captureUiSalaryDistributionFromDotHover(apiSalary);
        if (uiSalary.isEmpty() && !apiSalary.isEmpty()) {
            System.out.println("WARNING: UI salary distribution empty after dot hover. Retrying capture...");
            scrollToSalaryDistributionWidget();
            page.waitForTimeout(1500);
            uiSalary = captureUiSalaryDistributionFromDotHover(apiSalary);
        }

        boolean matched = compareSalaryDistribution(uiSalary, apiSalary, currentUrl);
        System.out.println("========== Salary Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyTalentMatrixOnCurrentPage(
            AtomicReference<List<TalentMatrixCityEntry>> talentMatrixApiRef,
            String currentUrl) {
        System.out.println("\n========== Talent Matrix Verification START ==========");
        scrollToTalentMatrixWidget();

        if (!isTalentMatrixWidgetVisible()) {
            System.out.println("FAIL -> Talent Matrix widget (#talentMatrix-widget) is not visible.");
            System.out.println("========== Talent Matrix Verification END | Match=false ==========");
            return false;
        }

        List<TalentMatrixCityEntry> apiCities =
                waitForTalentMatrixApiDistribution(talentMatrixApiRef, TALENT_MATRIX_API_CAPTURE_WAIT_MS);

        if (apiCities == null || apiCities.isEmpty()) {
            System.out.println("WARNING: Talent Matrix details API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureTalentMatrix(talentMatrixApiRef);
            page.waitForTimeout(2000);
            scrollToTalentMatrixWidget();
            apiCities = waitForTalentMatrixApiDistribution(
                    talentMatrixApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        List<TalentMatrixCellEntry> uiCells = captureUiTalentMatrixGrid(apiCities);
        if (uiCells.isEmpty() && apiCities != null && !apiCities.isEmpty()) {
            System.out.println("WARNING: UI Talent Matrix empty. Retrying capture after scroll...");
            page.waitForTimeout(2000);
            scrollToTalentMatrixWidget();
            uiCells = captureUiTalentMatrixGrid(apiCities);
        }

        if (apiCities == null) {
            apiCities = new ArrayList<>();
        }

        boolean matched = compareTalentMatrixGrid(uiCells, apiCities, currentUrl);
        System.out.println("========== Talent Matrix Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyDesignationDistributionOnCurrentPage(
            AtomicReference<List<DesignationDistributionEntry>> designationApiRef,
            String currentUrl) {
        System.out.println("\n========== Designation Distribution Verification START ==========");
        List<DesignationDistributionEntry> uiDesignations = captureUiDesignationDistribution();
        List<DesignationDistributionEntry> apiDesignations =
                waitForDesignationApiDistribution(designationApiRef, DESIGNATION_API_CAPTURE_WAIT_MS);

        if (apiDesignations == null || apiDesignations.isEmpty()) {
            System.out.println("WARNING: Designation (role) API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureDesignation(designationApiRef);
            page.waitForTimeout(2000);
            scrollToDesignationWidget();
            uiDesignations = captureUiDesignationDistribution();
            apiDesignations = waitForDesignationApiDistribution(
                    designationApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiDesignations == null) {
            apiDesignations = new ArrayList<>();
        }

        boolean matched = compareDesignationDistribution(uiDesignations, apiDesignations, currentUrl);
        System.out.println("========== Designation Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyDepartmentDistributionOnCurrentPage(
            AtomicReference<List<DepartmentDistributionEntry>> departmentApiRef,
            String currentUrl) {
        System.out.println("\n========== Department Distribution Verification START ==========");
        List<DepartmentDistributionEntry> uiDepartments = captureUiDepartmentDistribution();
        List<DepartmentDistributionEntry> apiDepartments =
                waitForDepartmentApiDistribution(departmentApiRef, DEPARTMENT_API_CAPTURE_WAIT_MS);

        if (apiDepartments == null || apiDepartments.isEmpty()) {
            System.out.println("WARNING: functionalArea API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureDepartment(departmentApiRef);
            page.waitForTimeout(2000);
            scrollToDepartmentWidget();
            uiDepartments = captureUiDepartmentDistribution();
            apiDepartments = waitForDepartmentApiDistribution(
                    departmentApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiDepartments == null) {
            apiDepartments = new ArrayList<>();
        }

        boolean matched = compareDepartmentDistribution(uiDepartments, apiDepartments, currentUrl);
        System.out.println("========== Department Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyInstitutionDistributionOnCurrentPage(
            AtomicReference<List<InstitutionDistributionEntry>> institutionApiRef,
            String currentUrl) {
        System.out.println("\n========== Institution Distribution Verification START ==========");
        List<InstitutionDistributionEntry> uiInstitutions = captureUiInstitutionDistribution();
        List<InstitutionDistributionEntry> apiInstitutions =
                waitForInstitutionApiDistribution(institutionApiRef, INSTITUTION_API_CAPTURE_WAIT_MS);

        if (apiInstitutions == null || apiInstitutions.isEmpty()) {
            System.out.println("WARNING: college API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureInstitution(institutionApiRef);
            page.waitForTimeout(2000);
            scrollToInstituteWidget();
            uiInstitutions = captureUiInstitutionDistribution();
            apiInstitutions = waitForInstitutionApiDistribution(
                    institutionApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiInstitutions == null) {
            apiInstitutions = new ArrayList<>();
        }

        boolean matched = compareInstitutionDistribution(uiInstitutions, apiInstitutions, currentUrl);
        System.out.println("========== Institution Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private boolean verifyCourseDistributionOnCurrentPage(
            AtomicReference<List<CourseDistributionEntry>> courseApiRef,
            String currentUrl) {
        System.out.println("\n========== Course Distribution Verification START ==========");
        List<CourseDistributionEntry> uiCourses = captureUiCourseDistribution();
        List<CourseDistributionEntry> apiCourses =
                waitForCourseApiDistribution(courseApiRef, COURSE_API_CAPTURE_WAIT_MS);

        if (apiCourses == null || apiCourses.isEmpty()) {
            System.out.println("WARNING: course API not captured. Reloading page...");
            reloadTalentPulsePageAndRecaptureCourse(courseApiRef);
            page.waitForTimeout(2000);
            scrollToCourseWidget();
            uiCourses = captureUiCourseDistribution();
            apiCourses = waitForCourseApiDistribution(courseApiRef, UBA_CAPTURE_WAIT_AFTER_RELOAD_MS);
            currentUrl = page.url();
        }

        if (apiCourses == null) {
            apiCourses = new ArrayList<>();
        }

        boolean matched = compareCourseDistribution(uiCourses, apiCourses, currentUrl);
        System.out.println("========== Course Distribution Verification END | Match=" + matched + " ==========");
        return matched;
    }

    private void openTopStripFilterDropdown(String wrapperCss) {
        generic.click(page, wrapperCss + " > div");
        page.waitForTimeout(500);
    }

    /**
     * Focuses min/max column, then clicks the years row ({@code TalentViewPage#searchOnExperienceFilter} pattern).
     */
    private void clickExperienceListOption(boolean minSide, String yearsLabel) {
        Locator field = page.locator(EXPERIENCE_FILTER_WRAPPER + " "
                + (minSide ? RANGE_FILTER_MIN_FIELD : RANGE_FILTER_MAX_FIELD)).first();
        field.waitFor();
        field.click();
        page.waitForTimeout(400);

        if (!minSide) {
            scrollExperienceMaxListToOption(yearsLabel);
        }

        for (String labelVariant : experienceLabelVariants(yearsLabel)) {
            String optionXpath = buildExperienceOptionXpath(minSide, labelVariant);
            Locator option = page.locator("xpath=" + optionXpath);
            if (option.count() == 0) {
                continue;
            }
            option.first().scrollIntoViewIfNeeded();
            generic.click(page, optionXpath);
            page.waitForTimeout(400);
            System.out.println("Selected experience " + (minSide ? "min" : "max") + " option: " + labelVariant);
            return;
        }

        throw new IllegalStateException("Experience option not found for "
                + (minSide ? "min" : "max") + ": " + yearsLabel);
    }

    private String buildExperienceOptionXpath(boolean minSide, String yearsLabel) {
        String fieldClass = minSide ? "range-filter-min-input-field" : "range-filter-max-input-field ";
        String tag = minSide ? "li" : "div";
        String normalized = yearsLabel.toLowerCase();
        return String.format(
                "//div[@id='experienceFilter']//div[@class='%s']//%s"
                        + "[translate(normalize-space(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz')='%s']",
                fieldClass, tag, normalized);
    }

    private List<String> experienceLabelVariants(String yearsLabel) {
        String base = normalizeExperienceYearsLabel(yearsLabel);
        List<String> variants = new ArrayList<>();
        variants.add(base);
        if (base.endsWith("years")) {
            variants.add(base.replace("years", "year"));
        } else if (base.endsWith("year")) {
            variants.add(base.replace("year", "years"));
        }
        return variants;
    }

    /** Scrolls the max-experience column until the target label (e.g. {@code 7 years}) is in view. */
    private void scrollExperienceMaxListToOption(String yearsLabel) {
        Locator maxField = page.locator(
                EXPERIENCE_FILTER_WRAPPER + " " + RANGE_FILTER_MAX_FIELD).first();
        if (maxField.count() == 0) {
            return;
        }
        Locator wrap = maxField.locator("xpath=./..");
        for (int i = 0; i < 30; i++) {
            if (page.locator("xpath=" + buildExperienceOptionXpath(false, yearsLabel)).count() > 0) {
                return;
            }
            wrap.evaluate("el => { el.scrollTop = el.scrollTop + 120; }");
            page.waitForTimeout(200);
        }
    }

    /** Clicks Apply filter inside the open Experience panel ({@code TalentViewPage#clickOnRangeSubmitButton}). */
    private void clickExperienceFilterApplyButton() {
        String urlBefore = page.url();
        Locator applyBtn = page.locator("xpath=" + EXPERIENCE_FILTER_APPLY_XPATH);
        if (applyBtn.count() == 0) {
            applyBtn = page.locator("xpath=" + RANGE_FILTER_APPLY_XPATH);
        }
        applyBtn.first().waitFor(new Locator.WaitForOptions().setTimeout(10000));
        applyBtn.first().scrollIntoViewIfNeeded();
        page.waitForTimeout(300);
        generic.click(page, applyBtn.count() > 0 && page.locator("xpath=" + EXPERIENCE_FILTER_APPLY_XPATH).count() > 0
                ? EXPERIENCE_FILTER_APPLY_XPATH
                : RANGE_FILTER_APPLY_XPATH);
        page.waitForURL(u -> !u.equals(urlBefore), new Page.WaitForURLOptions().setTimeout(60000));
        page.waitForLoadState();
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(1500);
        System.out.println("Clicked Experience Apply filter; URL now: " + page.url());
    }

    private String normalizeExperienceYearsLabel(String value) {
        if (isBlank(value)) {
            return value;
        }
        String trimmed = value.trim();
        if (trimmed.toLowerCase().endsWith("years")) {
            return trimmed;
        }
        return trimmed + " years";
    }

    private void selectRangeFilterMinMax(String minValue, String maxValue) {
        selectRangeFilterSide(RANGE_FILTER_MIN_FIELD, minValue, true);
        selectRangeFilterSide(RANGE_FILTER_MAX_FIELD, maxValue, false);
    }

    private void selectRangeFilterSide(String fieldCss, String value, boolean minSide) {
        Locator field = page.locator(fieldCss).first();
        field.waitFor();
        Locator input = field.locator("input");
        if (input.count() > 0) {
            input.first().click();
            input.first().fill(value);
            page.waitForTimeout(300);
            Locator suggestions = page.locator(
                    "xpath=//div[contains(@class,'range-filter')]"
                            + "//*[self::li or self::div][normalize-space()='"
                            + value + "' or contains(normalize-space(),'" + value + "')]");
            if (suggestions.count() > 0) {
                suggestions.first().click();
            } else {
                page.keyboard().press("Enter");
            }
            return;
        }
        if (minSide) {
            field.locator("xpath=.//li[normalize-space()='" + value
                    + "' or contains(normalize-space(),'" + value + "')]").first().click();
        } else {
            field.locator("xpath=.//div[normalize-space()='" + value
                    + "' or contains(normalize-space(),'" + value + "')]").first().click();
        }
    }

    private void applyOpenTopStripRangeFilter(String wrapperCss) {
        String urlBefore = page.url();
        String filterId = wrapperCss.startsWith("#") ? wrapperCss.substring(1) : wrapperCss;
        String scopedApplyXpath = "//div[@id='" + filterId + "']//button[text()='Apply filter']";
        if (page.locator("xpath=" + scopedApplyXpath).count() > 0) {
            Locator btn = page.locator("xpath=" + scopedApplyXpath).first();
            btn.scrollIntoViewIfNeeded();
            generic.click(page, scopedApplyXpath);
        } else if (page.locator("xpath=" + RANGE_FILTER_APPLY_XPATH).count() > 0) {
            generic.click(page, RANGE_FILTER_APPLY_XPATH);
        } else {
            page.locator(wrapperCss + " " + RANGE_FILTER_APPLY_BTN).first().click();
        }
        page.waitForURL(u -> !u.equals(urlBefore), new Page.WaitForURLOptions().setTimeout(60000));
        page.waitForLoadState();
        waitForOverviewMetricsOnResultsPage();
        page.waitForTimeout(1500);
    }

    private String modalSectionPanelXpath(String sectionH2Text) {
        return "//div[contains(@class,'filter-modal')]//div[contains(@class,'multi-sel-panel') "
                + "and contains(@class,'filter-xl')][.//h2[normalize-space()='" + sectionH2Text + "']]";
    }

    private String modalSectionOptionsXpath(String sectionH2Text) {
        return modalSectionPanelXpath(sectionH2Text)
                + "//ul[contains(@class,'rec-list')]//li[contains(@class,'option')]";
    }

    private String modalSectionListUlXpath(String sectionH2Text) {
        return modalSectionPanelXpath(sectionH2Text) + "//ul[contains(@class,'rec-list')]";
    }

    private void selectMoreFiltersModalOption(String sectionH2Text, String optionTitle) {
        page.locator("xpath=" + modalSectionPanelXpath(sectionH2Text)).first().scrollIntoViewIfNeeded();
        page.waitForTimeout(200);

        if (clickMoreFiltersModalOptionIfPresent(sectionH2Text, optionTitle)) {
            return;
        }

        searchMoreFiltersModalSection(sectionH2Text, optionTitle);
        if (clickMoreFiltersModalOptionIfPresent(sectionH2Text, optionTitle)) {
            return;
        }

        scrollModalSectionList(sectionH2Text);
        if (clickMoreFiltersModalOptionIfPresent(sectionH2Text, optionTitle)) {
            return;
        }

        throw new IllegalStateException("More Filters option not found in section [" + sectionH2Text
                + "]: " + optionTitle + ". Sample titles: "
                + sampleMoreFiltersModalOptionTitles(sectionH2Text, 8));
    }

    private boolean clickMoreFiltersModalOptionIfPresent(String sectionH2Text, String optionTitle) {
        Locator options = page.locator("xpath=" + modalSectionOptionsXpath(sectionH2Text));
        if (options.count() == 0) {
            return false;
        }

        Locator byTitle = options.filter(new Locator.FilterOptions()
                .setHas(page.locator("[title='" + optionTitle + "']")));
        if (byTitle.count() > 0) {
            clickMoreFiltersModalOption(byTitle.first());
            return true;
        }

        Locator byText = options.filter(new Locator.FilterOptions().setHasText(optionTitle));
        if (byText.count() > 0) {
            clickMoreFiltersModalOption(byText.first());
            return true;
        }

        Locator byPartialTitle = findMoreFiltersModalOptionByPartialMatch(options, optionTitle);
        if (byPartialTitle != null) {
            clickMoreFiltersModalOption(byPartialTitle);
            return true;
        }
        return false;
    }

    private void clickMoreFiltersModalOption(Locator option) {
        option.scrollIntoViewIfNeeded();
        option.click();
        page.waitForTimeout(150);
    }

    private Locator findMoreFiltersModalOptionByPartialMatch(Locator options, String optionTitle) {
        String needle = optionTitle == null ? "" : optionTitle.trim().toLowerCase();
        if (needle.isEmpty()) {
            return null;
        }
        int count = options.count();
        for (int i = 0; i < count; i++) {
            Locator opt = options.nth(i);
            String title = opt.getAttribute("title");
            if (title != null && title.toLowerCase().contains(needle)) {
                return opt;
            }
            String text = opt.textContent();
            if (text != null && text.toLowerCase().contains(needle)) {
                return opt;
            }
        }
        return null;
    }

    private void searchMoreFiltersModalSection(String sectionH2Text, String query) {
        if (isBlank(query)) {
            return;
        }
        String panelXpath = modalSectionPanelXpath(sectionH2Text);
        Locator searchInput = page.locator("xpath=" + panelXpath
                + "//input[contains(@placeholder,'Search') or contains(@class,'ms-input')]");
        if (searchInput.count() == 0) {
            return;
        }
        searchInput.first().click();
        searchInput.first().fill("");
        searchInput.first().fill(query);
        page.waitForTimeout(600);
    }

    private void scrollModalSectionList(String sectionH2Text) {
        scrollFilterListToEnd("xpath=" + modalSectionListUlXpath(sectionH2Text));
        page.waitForTimeout(300);
    }

    private List<String> sampleMoreFiltersModalOptionTitles(String sectionH2Text, int max) {
        Locator options = page.locator("xpath=" + modalSectionOptionsXpath(sectionH2Text));
        List<String> samples = new ArrayList<>();
        int count = Math.min(options.count(), max);
        for (int i = 0; i < count; i++) {
            String title = options.nth(i).getAttribute("title");
            if (title == null || title.isBlank()) {
                title = options.nth(i).textContent();
            }
            if (title != null && !title.isBlank()) {
                samples.add(title.trim());
            }
        }
        return samples;
    }

    private List<String> selectFirstTwoFilterOptions(String optionsCss) {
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

    private List<String> selectLastTwoFilterOptions(String optionsCss) {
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

    private void scrollFilterListToEnd(String ulSelector) {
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

    private List<String> readFilterWidgetNames(String selector) {
        Locator items = page.locator(selector);
        items.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        return items.all().stream()
                .map(l -> {
                    String title = l.getAttribute("title");
                    if (title != null && !title.isBlank()) {
                        return decodeBasicHtmlEntities(title.trim());
                    }
                    return decodeBasicHtmlEntities(l.textContent().trim());
                })
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private static String decodeBasicHtmlEntities(String value) {
        return value.replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">");
    }

    // ==================== ADD NEW PAGE METHODS BELOW ====================
}
