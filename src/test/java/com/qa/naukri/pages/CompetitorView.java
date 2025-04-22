package com.qa.naukri.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class CompetitorView {
    GenericFunctionsLibrary generic;
    Page page;


    public CompetitorView(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }
    private final String competitorViewButton = "//button[text()='View Competitor View']";
    private final String clickOnSelectIndustry = "//input[@placeholder = 'Select department']";
    private final String CVTitleCheck = "//div//h1[text()='Know your competitors in each department']";
    private final String CVSubtitleCheck = "//span[text()='Choose a department']";
    private final String disabledSubmitButton = "//button[@disabled and text()='Submit']";
    private final String clickOnDepartmentDropDown ="//input[@placeholder='Select department']";
    private final String selectDepartmentFromList = "//div[@class='col2']//span[text()='%s']";
    private final String searchBoxCVPopUp = "//input[@placeholder='Add competitor companies']";
    private final String checkIfCompetitorVisible = "//div[@class='col2']//span[text()='%s']";
    private final String selectCompetitorFromDropDown = "//ul//div[@title='%s']";
    private final String clickOnSubmitButtonPopUp = "//button[text()='Submit']";
    private final String wrongSkillCheck = "//div[@class='col2']//div[@class='message']";
    private final String infoCardTitle = "//div[@class='info-card-1']//p[@class='label']";
    private final String getCompetitorListDD= "(//div[@class='filter-row'])[2]//span[@class='txt ellipsis']";



    private final String modifyButton = "//p[@class='selected-farea']//span[@class='modify']";

    private final String modifyFilterOptions = "//div[@class='ci-filter-body']//span[text()='Choose %s']";
    private final String viewDetailsButtonTF = "//div[@id='sankeyCI-widget']//a";

    private final String viewDetailsButtonCD = "//div[@id='courseCI-widget']//a";
    private final String tfYourCompanyButton = "//div[@id='sankeyCI-widget']//div[@class='tab tab0 on']";
    private final String tfYourCompetitorButton = "//div[@id='sankeyCI-widget']//div[@class='tab tab1 ']";
    private final String CTCContents = "//div[@class='salary-dist widget']//p";
    private final String listOfCourse = "//div[@id='courseCI-widget']//div[@class='label']";

    private final String leftPaneOptions = "//a[@class='side-bar-click-option-%s option ']";
    private final String tfTitle = "//div[@id='sankeyCI-widget']//h2[text()='Talent Flow']";

    private final String departmentList = "//div[@class='dropdownPrimary']//li";
    private final String companyList = "//div[@class='drop-layer suggestor-drop-layer  direction-bottom ']//li";

    private final String fromCompainesListTFContent = "//*[@class='nodeName' and @x='-12']//*";
    private final String fromCompainesListTF = "//*[@class='nodeName' and @x='-12']";
    private final String toCompainesListTF = "//*[@class='nodeName' and @x='15']";
    private final String toCompainesListTFContent = "//*[@class='nodeName' and @x='15']//*";

    private final String getListFromSubSectionTF = "//li[@class='table-data-row list ']//div[@class='table-row-item'][%s]";
    private final String tfYCHeading1 = "//*[@class='node']//*[@class='mainNodeHeader' and @x='10']";
    private final String medianCTCTitle = "//div[@class='salary-dist widget']//h2[text()='Median CTC by Experience']";

    private final String expDistributionWidgetTitle= "//div[@class='ci-experience-dist widget']//h2[text()='Experience Distribution']";

    private final String expDistrubutionSubtitle = "//div[@class='ci-experience-dist widget']//p";

    private final String premierInsTitle = "//div[@class='premium-college-dist widget']//h2[text()='Premium Institute Graduates']";
    private final String PISubtitle1 = "//div[@class='data-container standard-view']//p[text()='Employees in your Company']";
    private final String PISubtitle2 = "//div[@class='data-container standard-view']//p[text()='Employees in your Competition']";

    // Competitor-only View Locators
    private final String covSubtitlePopup = "//div//span[text()='Choose your competitors']";

    // Subsidiary View Locators
    private final String subsidiaryLabel = "//div//span[text()='Choose a subsidiary']";
    private final String clickOnSubsidiaryDropdown = "//input[@placeholder='Select subsidiary']";
    private final String selectSubsidiaryFromList = "//li//span[text()='%s']";
    private final String subsidiaryDropdownList = "//div[@id='sa-dd-scrollsubsidiary']//li";
    private final String departmentDropdownList = "//div[@id='sa-dd-scrollfa']//li";
    private final String subsidiaryDepartmentTitle = "//p[@class='selected-farea']";
    private final String competitorsListInsightsPage = "//div[@class='selected-companies']//span[@class='name']";
    private final String notFoundListItem = "//li[@class='notFound']";

    public boolean isMedianCTCTitleVisible(){

        return generic.isVisible(page, medianCTCTitle);
    }


    public void clickOnCompetitorViewButton(){
        generic.waitForSelector(page, competitorViewButton);
        generic.click(page, competitorViewButton);
    }

    public void selectIndustryInPopUp(String industry){
        generic.click(page, clickOnSelectIndustry);
        generic.fill(page, clickOnSelectIndustry, industry);
        generic.click(page, String.format(selectDepartmentFromList, industry));
    }

    public String getTitleCVPopUp(){
        return generic.getText(page,CVTitleCheck);
    }

    public String getCVSubtitlePopUp(){
        return generic.getText(page, CVSubtitleCheck);
    }

    public boolean checkDisabledSubmitButton(){
        return generic.isVisible(page, disabledSubmitButton);
    }

//    public void addCompetitorsInTheList(String list){
//        String[] arr = list.split(",");
//        //get the list of company and check if it is present or not.
//        for(String company: arr){
//            if(!page.isVisible(String.format(checkIfCompetitorVisible, company))){
//                generic.fill(page, searchBoxCVPopUp, company);
//                generic.click(page, String.format(selectCompetitorFromDropDown, company));
//            }
//        }
//    }

    public void addCompetitorsInTheList(String list){
        String[] arr = list.split(",");
        //get the list of company and check if it is present or not.
        generic.waitForTimeout(page, 1000);
        generic.waitForSelector(page, searchBoxCVPopUp);
        List<String> l2 = page.locator(getCompetitorListDD).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

        for(String company : arr){
            if(!l2.contains(company)){
                generic.fill(page, searchBoxCVPopUp, company);
//                if(!generic.isVisible(page, String.format(checkIfCompetitorVisible, company))) {
//                    generic.click(page, String.format(selectCompetitorFromDropDown, company));
//                }else{
//                    generic.clear(page,searchBoxCVPopUp);
//                }
                if(generic.isVisible(page, String.format(selectCompetitorFromDropDown, company))) {
                    generic.click(page, String.format(selectCompetitorFromDropDown, company));
                }else{
                    generic.clear(page,searchBoxCVPopUp);
                    generic.click(page,CVTitleCheck);
                    generic.fill(page, searchBoxCVPopUp, company);
                    if(generic.isVisible(page, String.format(selectCompetitorFromDropDown, company))) {
                        generic.click(page, String.format(selectCompetitorFromDropDown, company));
                    }
                }

            }
        }
    }

    public void clickOnSubmitButtonPopUp(){
        generic.click(page, clickOnSubmitButtonPopUp);
    }

    public boolean checkCompetitorsInTheList(String list){
        String[] arr = list.split(",");
        for(String company: arr){
            if(!generic.isVisible(page, String.format(checkIfCompetitorVisible, company))){
                return false;
            }
        }
        return true;
    }

    public boolean checkExpDistributionCheck(){
        /*return page.isVisible(expDistributionWidgetTitle);*/
        //this return statement is not working
        generic.waitForSelector(page, expDistributionWidgetTitle);
        return generic.isVisible(page, expDistributionWidgetTitle);
    }

    public boolean checkWrongSkill(String wrongSkill){
        generic.fill(page, searchBoxCVPopUp, wrongSkill);
        return generic.isVisible(page, wrongSkillCheck);
    }
    public boolean checkModifyButton(){
        generic.waitForSelector(page, modifyButton);
        generic.click(page, modifyButton);
        boolean res1 = generic.isVisible(page,String.format(modifyFilterOptions, "a department"));
        boolean res2 = generic.isVisible(page,String.format(modifyFilterOptions, "your competitors"));

        return res1 && res2;
    }

    public boolean infoCardLengthCheck(){
        generic.waitForSelector(page,infoCardTitle );
        List<String> arr = page.locator(infoCardTitle).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return arr.size()==3;
    }

    public boolean infoCardContentCheck(String list){
        List<String> contentList = new ArrayList<>(List.of(list.split(",")));

        generic.waitForSelector(page,infoCardTitle );
        List<String> arr = page.locator(infoCardTitle).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));

        return contentList.equals(arr);

    }

    public void clickOnViewDetailButtonTF(){
        generic.click(page,viewDetailsButtonTF);
    }

    public void clickOnViewDetailButtonCD(){
        generic.click(page,viewDetailsButtonCD);
    }


    public boolean talentFlowContentCheck(){
        generic.waitForSelector(page,tfYourCompanyButton );
        boolean res1 = page.isVisible(tfYourCompanyButton);

        generic.waitForSelector(page,tfYourCompetitorButton );
        boolean res2 = page.isVisible(tfYourCompetitorButton);

        return res1 && res2;
    }


    public boolean checkContentOfCTC(String list){
        ArrayList<String> items = new ArrayList<>(List.of(list.split(",")));

        generic.waitForSelector(page, CTCContents);
        List<String> arr = page.locator(CTCContents).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return items.equals(arr);
    }

    public boolean checkCourseDistributionLength(){
        generic.waitForSelector(page, listOfCourse);
        List<String> list = page.locator(listOfCourse).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return list.size()==5;
    }
    public void clickOnLeftPaneOption(String options){
        generic.click(page, String.format(leftPaneOptions,options));
    }

    public boolean talentFlowTitle(){
        generic.waitForSelector(page,tfTitle );
        return generic.isVisible(page, tfTitle);
    }


    public boolean checkDepartmentLengthLP(){
        generic.waitForSelector(page, clickOnDepartmentDropDown);
        generic.click(page,clickOnDepartmentDropDown);
        List<String> list = page.locator(departmentList).all()
                .stream().map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return list.size()==20;

    }

    public boolean checkDepartmentName(String list){
        List<String> arr = new ArrayList<>(List.of(list.split("\\|")));
        generic.waitForSelector(page,clickOnDepartmentDropDown );
        generic.click(page, clickOnDepartmentDropDown);
        generic.waitForSelector(page,departmentList);
        List<String> depart = page.locator(departmentList).all()
                .stream().map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.sort(depart);
        Collections.sort(arr);
        for(int i = 0; i< depart.size();i++){
                System.out.println(depart.get(i) +" != "+ arr.get(i));
        }
        System.out.println(String.join("|", depart));
        return arr.equals(depart);
    }

    public boolean checkAllTheCompanyInitialsLetterPresent(){
        String comp ="HCL";
        generic.fill(page, searchBoxCVPopUp, comp);
        List<String> list = page.locator(companyList).all()
                .stream().map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));

        for(String company : list){
            company = company.toLowerCase();
            comp = comp.toLowerCase();
            if(!comp.equals(company.substring(0,comp.length()))){
                return false;
            }
        }
        return true;
    }

    public List<List<String>> getHomePageCompanyToFrom(){
        List<List<String>> finalList = new ArrayList<>();
        page.waitForCondition(()-> page.locator(fromCompainesListTF).all().get(0).isVisible());
        List<String> l1 = page.locator(fromCompainesListTFContent).all().stream().map((locator -> locator.allTextContents().get(0))).collect(Collectors.toCollection(ArrayList::new));




        page.waitForCondition(()-> page.locator(toCompainesListTF).all().get(0).isVisible());
        List<String> l2 = page.locator(toCompainesListTFContent).all().stream().map((locator -> locator.allTextContents().get(0))).collect(Collectors.toCollection(ArrayList::new));

        finalList.add(l1);
        finalList.add(l2);
        return finalList;
    }

    public List<List<String>> getSubsectionCompanyToFrom(){
        List<List<String>> finalList = new ArrayList<>();

        generic.waitForSelector(page,String.format(getListFromSubSectionTF,"1") );
        List<String> l1 = page.locator(String.format(getListFromSubSectionTF,"1")).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

        generic.waitForSelector(page,String.format(getListFromSubSectionTF,"3") );
        List<String> l2 = page.locator(String.format(getListFromSubSectionTF,"3")).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));

        finalList.add(l1);
        finalList.add(l2);
        return  finalList;

    }

    public boolean checkListEquals(List<List<String>> l1, List<List<String>> l2){
        return l1.equals(l2);
    }

    public String getTFYCHeading1(){
        return generic.getText(page, tfYCHeading1);
    }

    public boolean expDistributionSubtitleCheck(String list){
        List<String> arr = new ArrayList<>(List.of(list.split(",")));
        generic.waitForSelector(page,expDistrubutionSubtitle );
        List<String> l1 = page.locator(expDistrubutionSubtitle).all().stream().map(Locator::innerText).collect(Collectors.toCollection(ArrayList::new));
        return l1.equals(arr);

    }
    public boolean checkPremierInstituteTitleVisible(){
        return page.isVisible(premierInsTitle);
    }

    public boolean checkPremierInstituteSubtitleVisible(){
        generic.waitForSelector(page,PISubtitle1 );
        generic.waitForSelector(page, PISubtitle2);

        return page.isVisible(PISubtitle1) && page.isVisible(PISubtitle2);
    }

    public String getCurrentFunctionName() {
        // Get the stack trace
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

        // The calling method is at index 2
        // (Index 0 is getStackTrace itself, index 1 is getCurrentFunctionName)
        if (stackTrace.length > 2) {
            return stackTrace[2].getMethodName();
        }

        return "Unknown";
    }

    // FAQ methods
    public boolean checkHelpBtnVisibility(){
        return generic.isVisible(page, TalentViewPage.faqHelpBtn);
    }

    public String getFaqHelpBtnTooltipContent(){
        generic.hover(page, TalentViewPage.faqHelpBtn);
        return generic.getText(page, TalentViewPage.faqHelpBtnTooltipContent);
    }

    // Competitor-Only View Methods

    public String getCOVSubtitlePopup() {
        return generic.getText(page, covSubtitlePopup);
    }

    // Subsidiary View Methods
    public String getSubsidiaryLabel(){
        return generic.getText(page, subsidiaryLabel);
    }

    public void selectSubsidiaryInPopup(String subsidiary){
        generic.click(page, clickOnSubsidiaryDropdown);
        generic.fill(page, clickOnSubsidiaryDropdown, subsidiary);
        generic.click(page, String.format(selectSubsidiaryFromList, subsidiary));
    }

    public boolean checkInvalidSubsidiaryInPopup(String subsidiary){
        generic.click(page, clickOnSubsidiaryDropdown);
        generic.fill(page, clickOnSubsidiaryDropdown, subsidiary);
        return generic.isVisible(page, notFoundListItem);
    }

    public String getCompetitorsLabel() {
        return generic.getText(page, covSubtitlePopup);
    }

    public Locator getSubsidiaryList(){
        return generic.locateByXpath(page, subsidiaryDropdownList);
    }

    public boolean checkSubsidiaryName(String list) {
        List<String> arr = new ArrayList<>(List.of(list.split("\\|")));
        generic.waitForSelector(page,clickOnSubsidiaryDropdown );
        generic.click(page, clickOnSubsidiaryDropdown);
        generic.waitForSelector(page,subsidiaryDropdownList);
        List<String> subsidiaryList = getSubsidiaryList().allTextContents();
        for(int i = 0; i< subsidiaryList.size();i++){
            if(!subsidiaryList.get(i).trim().equals(arr.get(i).trim())){
                System.out.println(subsidiaryList.get(i) + " != " + arr.get(i));
                return false;
            }
        }
        return true;
    }

    public String getSubsidiaryDepartmentTitle(){
        generic.waitForSelector(page, subsidiaryDepartmentTitle);
        String title = generic.getText(page, subsidiaryDepartmentTitle);
        return title.substring(0, title.length()-6);
    }

    public boolean checkCompetitorsVisibleOnInsightsPage(String expectedCompetitors){
        List<String> list = generic.locateByXpath(page, competitorsListInsightsPage).allTextContents();
        for (int i=0;i<list.size();i++){
            String expectedCompetitor = expectedCompetitors.split(",")[i];
            if(!Objects.equals(list.get(i), expectedCompetitor)){
                System.out.println("Mismatch of competitor: " + expectedCompetitor + " as "  + list.get(i));
                return false;
            }
        }
        return true;
    }

    public boolean checkDepartmentDropdownHidden() {
        return generic.isHidden(page, departmentDropdownList);
    }

    public boolean validateSubsidiaryListWithAPI(Page page, String subsidiaryAPI, String key){
        generic.click(page, clickOnSubsidiaryDropdown);
        List<String> subsidiariesList = getSubsidiaryList().allTextContents();
        AtomicBoolean isValidData = new AtomicBoolean(true);
        try {
            page.onResponse(response -> {
                if (response.url().contains(subsidiaryAPI)) {
                    System.out.println("subsidiary api response received...");
                    String responseBody = response.text();
                    JSONObject resObj = new JSONObject(responseBody);
                    JSONArray res = resObj.getJSONArray(key);

                    for (int i = 0; i < subsidiariesList.size(); i++) {
                        JSONObject subsidiaryData = res.getJSONObject(i);
                        String subsidiary = subsidiaryData.getString("label");

                        System.out.println(subsidiary);
                        System.out.println(subsidiariesList);
                        if(!subsidiariesList.get(i).equals(subsidiary)){
                            System.out.println("UI is missing expected subsidiary: " + subsidiary);
                            isValidData.set(false);
                            break;
                        }
                    }
                }
            });
        } catch (Exception e){
            Assert.fail("API verification failed: " + e.getMessage());
        }
        return isValidData.get();
    }

//
//    public boolean validateDepartmentListWithAPI(CompletableFuture<JSONObject> response, String departmentAPIKey) {
//        List<String> departmentsList = generic.locateByXpath(page, departmentDropdownList).allTextContents();
//        try{
//            JSONObject resObj = response.get();
//            JSONArray res = resObj.getJSONArray(departmentAPIKey);
//
//            for (int i = 0; i < res.length(); i++) {
//                JSONObject departmentData = res.getJSONObject(i);
//                String department = departmentData.getString("label");
//
//                if (departmentsList.get(i).equals(department)) {
//                    System.out.println("UI is missing expected department: " + department);
//                    return false;
//                }
//            }
//        } catch (Exception e){
//            Assert.fail("API Validation failed: " + e.getMessage());
//        }
//        return true;
//    }
//
//    public CompletableFuture<JSONObject> getDepartmentAPIResponse(Page page, Properties prop) {
//        try {
//            page.onResponse(response -> {
//                if (response.url().contains(prop.getProperty("departmentAPI"))) {
//                    String responseBody = response.text();
//                    JSONObject resObj = new JSONObject(responseBody);
//                    future.complete(resObj);
//                }
//            });
//        } catch (Exception e) {
//            e.printStackTrace();
//            future.completeExceptionally(new RuntimeException("API verification failed: " + e.getMessage()));
//        }
//
//        return future;
//    }
}
