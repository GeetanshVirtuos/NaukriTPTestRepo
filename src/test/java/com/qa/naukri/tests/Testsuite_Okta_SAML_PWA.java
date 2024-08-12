package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.modals.SSOUser;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.OktaOpenIdPage;
import com.qa.naukri.pages.OktaSamlPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import java.util.Properties;

public class Testsuite_Okta_SAML_PWA extends Base {
    OktaSamlPage ssoPage;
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
            ssoPage = new OktaSamlPage(generic, page, softAssert);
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_loginViaSSOEnabledUser() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_loginViaSSOFromRComm() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_loginAfterAMRRedirection() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_passwordFirstRlogin() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, !isRCommerceTrue, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //***** Password first on RCommerce ****/

    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_PasswordFirstRCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, isRCommerceTrue, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_PhoneNumberInSameCompany() {
        try{
            SSOUser user = ssoPage.getSSOUSer("duplicatePhoneNumberPWA");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkForMobileVerificationError(user, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company RCommerce ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_verifyTwoUsersInACompanyCantUseSamePhNumberViaRComm() {
        try{
            SSOUser user = ssoPage.getSSOUSer("duplicatePhoneNumberPWA");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isWebTrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isWebTrue);
            ssoPage.checkForMobileVerificationError(user, !isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************* Login Twice with SSO to check login preference cookie **********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_LoginTwiceWithSSO() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_LoginTwiceWithSSO_RCommerce() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_NonSSOAccount() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_NonSSOAccountRCommerce() {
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
    @Xray(test = "")
    @Test(priority = 1)
    public void Testsuite_Okta_SAML_PWA_LoginViaMobileVerification(){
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


    //************ Mobile verification for SSO User **********/
    @Xray(test = "")
    @Test(priority = 2)
    public void Testsuite_Okta_SAML_PWA_LoginViaMobileVerificationRCommerce(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_BlockedUser(){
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
    //************ SSO Blocked User at company level *******/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_BlockedUserAtCompanyLevel(){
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


    //************ SSO Blocked User RCommerce *******/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_BlockedUserRCommerce(){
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
    //************ SSO Blocked User at company level  RCommerce *******/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_BlockedUserAtCompanyLevelRCommerce(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_SuperUserRCommerceByPass(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_SubUserRCommerceByPass(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PWA_LauncherEnabledOnRlogin(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSuperUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isWebTrue);
            ssoPage.isMandatoryPOPIsShownForSSOUser(isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO Locked user ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_OpenId_LockedUser(){
        try{
            SSOUser user = ssoPage.getSSOUSer("lockerUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkForLockerUser(user,!isRCommerceTrue,!isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO Locked user ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_OpenId_LockedUserRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("lockerUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkForLockerUser(user,isRCommerceTrue,!isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO with phone number for a pending registration user ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_OpenId_PartialUser(){
        try{
            SSOUser user = ssoPage.getSSOUSer("oneClickPartialRegistrationCasePWA");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkForPartialRegistrationError(user,!isRCommerceTrue,!isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO with phone number for a pending registration user RCommerce ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_OpenId_PartialUserRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("oneClickPartialRegistrationCasePWA");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isWebTrue);
            ssoPage.checkForPartialRegistrationError(user,isRCommerceTrue,!isWebTrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }
}
