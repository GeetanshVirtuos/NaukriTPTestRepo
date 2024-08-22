package com.qa.naukri.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.LoadState;
import org.apache.commons.lang3.StringUtils;
import org.testng.Assert;

import java.beans.PropertyVetoException;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

public class CompetitorView {
    GenericFunctionsLibrary generic;
    Page page;


    public CompetitorView(GenericFunctionsLibrary generic, Page page){
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }
    private String competitorViewButton = "//button[@class='button-filter-modal-1 naukri-btn-primary naukri-btn-regular']";
    private String clickOnSelectIndustry = "//input[@placeholder = 'Select department']";
    private String selectFromDropDownOfCV = "//ul//li[text()='%s']";
    private String CVTitleCheck = "//div//h1[text()='Know your competitors in each department']";
    private String CVSubtitleCheck = "//div//span[text()='Choose Department']";
    private String disabledSubmitButton = "//button[@class='modify naukri-btn-primary naukri-btn-regular naukri-btn-disabled']";
    private String selectDepartmentFromList = "//div[@class='col2']//span[text()='%s']";
    private String searchBoxCVPopUp = "//input[@placeholder='Add competitor companies']";
    private String checkIfCompetitorVisible = "//div[@class='col2']//span[text()='%s']";
    private String selectCompetitorFromDropDown = "//ul//div[@title='%s']";
    private String clickOnSubmitButtonPopUp = "//button[@class='modify naukri-btn-primary naukri-btn-regular']";
    private String wrongSkillCheck = "//div[@class='col2']//div[text()=' not found']";
    private String infoCardTitle = "//div[@class='info-card-1']//p[@class='label']";

    private String modifyButton = "//p[@class='selected-farea']//span[@class='modify']";

    private String modifyFilterOptions = "//div[@class='ci-filter-body']//span[text()='Choose %s']";
    private String viewDetailsButtonTF = "//div[@id='sankeyCI-widget']//a";

    private String viewDetailsButtonCD = "//div[@id='courseCI-widget']//a";
    private String tfYourCompanyButton = "//div[@id='sankeyCI-widget']//div[@class='tab tab0 on']";
    private String tfYourCompetitorButton = "//div[@id='sankeyCI-widget']//div[@class='tab tab1 ']";
    private String CTCContents = "//div[@class='salary-dist widget']//p";
    private String listOfCourse = "//div[@id='courseCI-widget']//div[@class='label']";

    private String leftPaneOptions = "//a[@class='side-bar-click-option-%s option ']";




    public void clickOnCompetitorViewButton(){
        page.waitForLoadState();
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

    public void addCompetitorsInTheList(String list){
        String[] arr = list.split(",");
        for(String company: arr){
            if(!page.isVisible(String.format(checkIfCompetitorVisible, company))){
                generic.fill(page, searchBoxCVPopUp, company);
                generic.click(page, String.format(selectCompetitorFromDropDown, company));
            }
        }
    }

    public void clickOnSubmitButtonPopUp(){
        generic.click(page, clickOnSubmitButtonPopUp);
    }

    public boolean checkCompetitorsInTheList(String list){
        String[] arr = list.split(",");
        for(String company: arr){
            if(!page.isVisible(String.format(checkIfCompetitorVisible, company))){
                return false;
            }
        }
        return true;
    }

    public boolean checkWrongSkill(String wrongSkill){
        generic.fill(page, searchBoxCVPopUp, wrongSkill);
        return generic.isVisible(page, wrongSkillCheck);
    }
    public boolean checkModifyButton(){
        page.waitForCondition(()-> page.isVisible(modifyButton));
        page.click(modifyButton);
        boolean res1 = page.isVisible(String.format(modifyFilterOptions, "Department"));
        boolean res2 = page.isVisible(String.format(modifyFilterOptions, "Competitors"));


        return res1 && res2;
    }

    public boolean infoCardLengthCheck(){
        page.waitForCondition(()-> page.isVisible(infoCardTitle));
        List<String> arr = page.locator(infoCardTitle).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return arr.size()==3?true:false;
    }

    public boolean infoCardContentCheck(String list){
        List<String> contentList = new ArrayList<>(List.of(list.split(",")));

        page.waitForCondition(()-> page.isVisible(infoCardTitle));
        List<String> arr = page.locator(infoCardTitle).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));

        return contentList.equals(arr);

    }

    public void clickOnViewDetailButtonTF(){
        page.click(viewDetailsButtonTF);
    }

    public void clickOnViewDetailButtonCD(){
        page.click(viewDetailsButtonCD);
    }


    public boolean talentFlowContentCheck(){
        page.waitForCondition(()-> page.isVisible(tfYourCompanyButton));
        boolean res1 = page.isVisible(tfYourCompanyButton);

        page.waitForCondition(()-> page.isVisible(tfYourCompetitorButton));
        boolean res2 = page.isVisible(tfYourCompetitorButton);

        return res1 && res2;
    }


    public boolean checkContentOfCTC(String list){
        ArrayList<String> items = new ArrayList<>(List.of(list.split(",")));

        page.waitForCondition(()-> page.isVisible(CTCContents));
        List<String> arr = page.locator(CTCContents).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return items.equals(arr);
    }

    public boolean checkCourseDistributionLength(){
        page.waitForCondition(()-> page.isVisible(listOfCourse));
        List<String> list = page.locator(listOfCourse).all().stream()
                .map(Locator::innerText)
                .collect(Collectors.toCollection(ArrayList::new));
        return list.size()==5?true:false;
    }
    public void clickOnLeftPaneOption(String options){
        page.click(String.format(leftPaneOptions,options));
    }








}
