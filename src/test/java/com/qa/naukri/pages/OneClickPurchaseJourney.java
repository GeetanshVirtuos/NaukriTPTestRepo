package com.qa.naukri.pages;

import com.microsoft.playwright.Page;
import com.qa.naukri.Errors.AssertErrorMessages;
import org.testng.Assert;

import java.io.FileNotFoundException;
import java.util.Properties;

public class OneClickPurchaseJourney {
    String rCommercePageUrl;
    Page page;
    Properties properties;


    String buyNowWeb  = "(//*[text()='Buy now'])[1]";
    String buyNowPWA  = "(//*[text()='Buy now'])[1]";
    OneClickPurchaseJourney(Page page){
        try{
            this.properties  = UrlProviderPage.loadPropertiesFile();
        }catch (FileNotFoundException fileNotFoundException){
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),fileNotFoundException.getMessage()));
        }
        rCommercePageUrl = properties.getProperty("rCommerceURL");
        this.page = page;
    }



    public void buyAnySKU(boolean isPWA){
        page.navigate(rCommercePageUrl);
        UrlProviderPage.waitForPage(page);
        page.click(isPWA ? buyNowPWA : buyNowWeb);
        UrlProviderPage.waitForPage(page);
    }
}
