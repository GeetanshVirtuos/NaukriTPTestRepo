package com.qa.naukri.tests;
import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.modals.SSOUser;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.MicrosoftOpenIdPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import java.util.Properties;


public class Testsuite_Microsoft_OpenId_PWA extends Base {
    MicrosoftOpenIdPage ssoPage;
    GenericFunctionsLibrary generic;
    Properties prop;
    SoftAssert softAssert;
    ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
    boolean isRCommerceTrue = true;
    boolean isWebTrue = false;
    @BeforeMethod
    public void startMethod(){
        try{
            prop = UrlProviderPage.loadPropertiesFile();
            generic = new GenericFunctionsLibrary();
            pageThreadLocal.set(playwrightFactory.initBrowser(prop, null, true));
            page = pageThreadLocal.get();
            page.setDefaultTimeout(Integer.parseInt(prop.getProperty("browserTimeout")));
            softAssert = new SoftAssert();
            ssoPage = new MicrosoftOpenIdPage(generic, page, softAssert);
            page.context().clearCookies();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @AfterMethod
    public void stopMethod(ITestResult result){
        try{
            pageThreadLocal.get().context().clearCookies();
            PlaywrightFactory.getPage().close();
            PlaywrightFactory.getBrowser().close();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    //****************** Normal Login SSO ********************/
    @Xray(test = "NITM-44368")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_loginViaSSOEnabledUser() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue, !isWebTrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************** RComm login sso ********************/
    @Xray(test = "NITM-44369")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_loginViaSSOFromRComm() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue, !isWebTrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isWebTrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }



    //********* AMR Redirection Url *******************/
    @Xray(test = "NITM-44370")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_loginAfterAMRRedirection() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue, "companyProfileUrl");
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue, !isWebTrue, "companyProfileUrl");
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }

    }


    //******* Password first on RLogin **********/
    //@Xray(test = "NITM-44371")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_passwordFirstRlogin() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, !isRCommerceTrue, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //***** Password first on RCommerce ****/
    //@Xray(test = "NITM-44372")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_PasswordFirstRCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, isRCommerceTrue, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company ********/
    @Xray(test = "NITM-44373")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_PhoneNumberInSameCompany() {
        try{
            SSOUser user = ssoPage.getSSOUSer("duplicatePhoneNumber");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkForMobileVerificationError(user, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company RCommerce ********/
    @Xray(test = "NITM-44374")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_verifyTwoUsersInACompanyCantUseSamePhNumberViaRComm() {
        try{
            SSOUser user = ssoPage.getSSOUSer("duplicatePhoneNumberPWA" +
                    "");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkForMobileVerificationError(user, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************* Login Twice with SSO to check login preference cookie **********/
    @Xray(test = "NITM-44375")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_LoginTwiceWithSSO() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, false);
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue, "submit");
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue,!isWebTrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************* Login Twice with SSO to check login preference cookie RCommerce **********/
    @Xray(test = "NITM-44376")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_LoginTwiceWithSSO_RCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isWebTrue, true, false);
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue, "submit");
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue,!isWebTrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isWebTrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //*********** Login second time with non SSO account ***/
    @Xray(test = "NITM-44377")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_NonSSOAccount() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.loginWithNonSSOUser(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkIfLoginPreferenceCookieIsRemoved();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, true);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Login second time with non SSO account ***/
    @Xray(test = "NITM-44378")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_NonSSOAccountRCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isWebTrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.loginWithNonSSOUser(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkIfLoginPreferenceCookieIsRemoved();
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isWebTrue, true, true);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    /************ Mobile verification for SSO User **********/
    @Xray(test = "NITM-44379")
    @Test(priority = 1)
    public void Testsuite_Microsoft_OpenId_PWA_LoginViaMobileVerification(){
        try{
            SSOUser user = ssoPage.getSSOUSer("mobileVerificationUserWebPWA");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            boolean isMobileVerificationDone = ssoPage.completeMobileVerification(user, !isRCommerceTrue, !isWebTrue, false);
            if (!isMobileVerificationDone) {
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, !isRCommerceTrue, !isWebTrue, true);
                if (!isMobileVerificationDone) {
                    Assert.fail("Failed to relink Mobile number for sso user: " + user.username + " with alternate user: " + user.alternateUsername);
                }
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, !isRCommerceTrue, !isWebTrue, false);
            }
            Assert.assertTrue(isMobileVerificationDone, "Unable to login via Mobile verification for SSO User");
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue, !isWebTrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isWebTrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }

    }


    //************ Mobile verification for SSO User RCommerce **********/
    @Xray(test = "NITM-44380")
    @Test(priority = 2)
    public void Testsuite_Microsoft_OpenId_PWA_LoginViaMobileVerificationRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("mobileVerificationUserWebPWA");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            boolean isMobileVerificationDone = ssoPage.completeMobileVerification(user, isRCommerceTrue, !isWebTrue, false);
            if (!isMobileVerificationDone) {
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, isRCommerceTrue, !isWebTrue, true);
                if (!isMobileVerificationDone) {
                    Assert.fail("Failed to relink Mobile number for sso user: " + user.username + " with alternate user: " + user.alternateUsername);
                }
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, isRCommerceTrue, !isWebTrue, false);
            }
            Assert.assertTrue(isMobileVerificationDone, "Unable to login via Mobile verification for SSO User");
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue, !isWebTrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isWebTrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO Blocked User *******/
    @Xray(test = "NITM-44381")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_BlockedUser(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.blockedMessageIsShownForSSO(!isRCommerceTrue, isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO Blocked User RCommerce *******/
    @Xray(test = "NITM-44382")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_BlockedUserRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.blockedMessageIsShownForSSO(isRCommerceTrue, isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO Blocked User *******/
    @Xray(test = "")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_BlockedUserAtCompanyLevel(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedCompany");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.blockedMessageIsShownForSSO(!isRCommerceTrue, isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO Blocked User RCommerce at company level *******/
    @Xray(test = "")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_BlockedUserRCommerceAtCompanyLevel(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedCompany");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.blockedMessageIsShownForSSO(isRCommerceTrue, isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************* RComm by pass for SSO for SuperUser *********/
    @Xray(test = "NITM-44383")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_SuperUserRCommerceByPass(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSuperUser");
            ssoPage.navigateToSSOPage(user, false, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue, !isWebTrue);
            ssoPage.rCommerceByPassSuperUser();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }



    //************** RComm by pass for SSO for Sub User RCommerce *******/
    @Xray(test = "NITM-44384")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_SubUserRCommerceByPass(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSubUser");
            ssoPage.navigateToSSOPage(user, false, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.rCommerceByPassSubUser();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }



    /************ Launcher Enabled user on Rlogin ********/
    @Xray(test = "NITM-44385")
    @Test
    public void Testsuite_Microsoft_OpenId_PWA_LauncherEnabledOnRlogin(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSuperUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isWebTrue);
            ssoPage.isMandatoryPOPIsShownForSSOUser(isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

}
