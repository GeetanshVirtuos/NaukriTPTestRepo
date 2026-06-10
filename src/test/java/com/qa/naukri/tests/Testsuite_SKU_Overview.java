package com.qa.naukri.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.qa.naukri.base.Base;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.TalentViewPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.util.TalentPulseQuotaUtil;
import com.qa.naukri.util.TalentPulseQuotaUtil.TalentPulseQuota;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWeb;

public class Testsuite_SKU_Overview extends Base {
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    TalentViewPage tpp;
    Properties prop;
    LoginPage login;

    String _did, unid;

    ThreadLocal<Page> pageLocal = new ThreadLocal<>();

    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            pageLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageLocal.get();
            page.setDefaultTimeout(Double.parseDouble(prop.getProperty("setDefaultTimeOut")));

            tpp = new TalentViewPage(generic, page);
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

            // Properties used in tests
            _did = prop.getProperty("_did");
            unid = prop.getProperty("UNID");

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

    private TalentPulseQuota getTalentPulseQuota() throws Exception {
        return TalentPulseQuotaUtil.fetchTalentPulseQuota(_did, unid);
    }

    @Test(description = "Keywords")
    public void Testsuite_TalentPulse_001AutoSuggesterConceptBooleanOff() {
        try {
            TalentPulseQuota before = getTalentPulseQuota();
            System.out.println("Quota Before Test: " + before.getReportDownload().getCreditAvailable());
            System.out.println("Quota Before Test: " + before.getReportViews().getCreditAvailable());

            tpp.clickRemindMeLater();
            tpp.talentViewWriteSkills("Moment Js");
            tpp.pressEscape();

            tpp.talentViewWriteMinExperience("2");
            tpp.talentViewWriteMaxExperience("25");

            tpp.talentViewWriteLocation("Bengaluru");
            tpp.clickOnKeySkills();

            tpp.clickOnSubmitButton();
            page.waitForTimeout(10000);

            TalentPulseQuota after = getTalentPulseQuota();
            System.out.println("Quota After Test: " + after.getReportDownload().getCreditAvailable());
            System.out.println("Quota After Test: " + after.getReportViews().getCreditAvailable());
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}
