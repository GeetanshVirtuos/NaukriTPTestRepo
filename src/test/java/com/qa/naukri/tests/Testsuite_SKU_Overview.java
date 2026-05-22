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

            // Login
            String username = prop.getProperty("talentPulseUsername");
            String password = prop.getProperty("talentPulsePassword");
            login.login(RloginWeb, username, password);

            // Navigate to Pulse
            generic.navigateToURL(page, "https://recruit.naukri.com/pulse");

            // Properties used in tests
            String _did = prop.getProperty("_did");
            System.out.println(_did);
            String unid = prop.getProperty("UNID");
            System.out.println(unid);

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

    @Test(description = "Key skills -> Auto Concept with Boolean off")
    public void Testsuite_TalentPulse_001AutoSuggesterConceptBooleanOff() {
        try {
            tpp.clickRemindMeLater();
            tpp.talentViewWriteSkills("Java");
            tpp.pressEscape();

            tpp.talentViewWriteMinExperience("2");
            tpp.talentViewWriteMaxExperience("25");

            tpp.talentViewWriteLocation("Bengaluru");
            tpp.clickOnKeySkills();

            tpp.clickOnSubmitButton();
            page.waitForTimeout(10000);
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
}
