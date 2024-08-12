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

//    public boolean checkInfoCardLength(){
//        List<String> list =
//    }






}
