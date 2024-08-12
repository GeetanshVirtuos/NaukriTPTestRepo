package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.modals.SSOUser;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.OktaOpenIdPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import java.util.Properties;

public class Testsuite_Okta_OpenId extends Base {
    OktaOpenIdPage ssoPage;
    GenericFunctionsLibrary generic;
    Properties prop;
    SoftAssert softAssert;
    ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
    boolean isRCommerceTrue = true;
    boolean isPWATrue = true;
    @BeforeMethod
    public void startMethod(){
        try{
            prop = UrlProviderPage.loadPropertiesFile();
            generic = new GenericFunctionsLibrary();
            pageThreadLocal.set(playwrightFactory.initBrowser(prop,null));
            page = pageThreadLocal.get();
            page.setDefaultTimeout(Integer.parseInt(prop.getProperty("browserTimeout")));
            softAssert = new SoftAssert();
            ssoPage = new OktaOpenIdPage(generic,page,softAssert);
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }
    @AfterMethod
    public void stopMethod(ITestResult result){
        try{
            PlaywrightFactory.getPage().close();
            PlaywrightFactory.getBrowser().close();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    //****************** Normal Login SSO ********************/
    @Xray(test = "NITM-49086")
    @Test
    public void Testsuite_Okta_OpenId_loginViaSSOEnabledUser() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user,true,!isRCommerceTrue,!isPWATrue);
            ssoPage.loginOnSSOPage(user,!isRCommerceTrue,!isPWATrue);
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue,!isPWATrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user,!isRCommerceTrue,!isPWATrue,true,false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************** RComm login sso ********************/
    @Xray(test = "NITM-49118")
    @Test
    public void Testsuite_Okta_OpenId_loginViaSSOFromRComm() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue, !isPWATrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isPWATrue, false, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************** ER Login SSO *************/
    @Xray(test = "NITM-49087")
    @Test
    public void Testsuite_Okta_OpenId_loginViaSSOFromERLogin() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue, "ERLoginUrl");
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue, !isPWATrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isPWATrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //********* AMR Redirection Url *******************/
    @Xray(test = "NITM-49088")
    @Test
    public void Testsuite_Okta_OpenId_loginAfterAMRRedirection() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue, "companyProfileUrl");
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue, !isPWATrue, "companyProfileUrl");
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isPWATrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }

    }


    //******* Password first on RLogin **********/
    @Xray(test = "NITM-49097,NITM-49098")
    @Test
    public void Testsuite_Okta_OpenId_passwordFirstRlogin() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, !isRCommerceTrue, !isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //***** Password first on RCommerce ****/

    @Xray(test = "NITM-49127,NITM-49128")
    @Test
    public void Testsuite_Okta_OpenId_PasswordFirstRCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, isRCommerceTrue, !isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company ********/
    @Xray(test = "NITM-49092")
    @Test
    public void Testsuite_Okta_OpenId_PhoneNumberInSameCompany() {
        try{
            SSOUser user = ssoPage.getSSOUSer("duplicatePhoneNumber");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkForMobileVerificationError(user, !isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company RCommerce ********/
    @Xray(test = "NITM-49122")
    @Test
    public void Testsuite_Okta_OpenId_verifyTwoUsersInACompanyCantUseSamePhNumberViaRComm() {
        try{
            SSOUser user = ssoPage.getSSOUSer("duplicatePhoneNumber");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.checkForMobileVerificationError(user, !isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************* Login Twice with SSO to check login preference cookie **********/
    @Xray(test = "NITM-49093")
    @Test
    public void Testsuite_Okta_OpenId_LoginTwiceWithSSO() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isPWATrue, true, false);
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue, "submit");
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue,!isPWATrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isPWATrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************* Login Twice with SSO to check login preference cookie RCommerce **********/
    @Xray(test = "NITM-49123")
    @Test
    public void Testsuite_Okta_OpenId_LoginTwiceWithSSO_RCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isPWATrue, true, false);
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue, "submit");
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue,!isPWATrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isPWATrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //*********** Login second time with non SSO account ***/
    @Xray(test = "NITM-49094")
    @Test
    public void Testsuite_Okta_OpenId_NonSSOAccount() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isPWATrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.loginWithNonSSOUser(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkIfLoginPreferenceCookieIsRemoved();
            ssoPage.checkLoginPageAfterSSOLogin(user, !isRCommerceTrue, !isPWATrue, true, true);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Login second time with non SSO account ***/
    @Xray(test = "NITM-49124")
    @Test
    public void Testsuite_Okta_OpenId_NonSSOAccountRCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isPWATrue, true, false);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.loginWithNonSSOUser(user, isRCommerceTrue, !isPWATrue);
            ssoPage.checkIfLoginPreferenceCookieIsRemoved();
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isPWATrue, true, true);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    /************ Mobile verification for SSO User **********/
    @Xray(test = "NITM-49089")
    @Test(priority = 1)
    public void Testsuite_Okta_OpenId_LoginViaMobileVerification(){
        try{
            SSOUser user = ssoPage.getSSOUSer("mobileVerificationUserWeb");
            ssoPage.navigateToSSOPage(user,true,!isRCommerceTrue,!isPWATrue);
            boolean isMobileVerificationDone = ssoPage.completeMobileVerification(user, !isRCommerceTrue,!isPWATrue, false);
            if (!isMobileVerificationDone){
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, !isRCommerceTrue,!isPWATrue, true);
                if(!isMobileVerificationDone){
                    Assert.fail("Failed to relink Mobile number for sso user: "+ user.username+" with alternate user: " + user.alternateUsername);
                }
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, !isRCommerceTrue,!isPWATrue, false);
            }
            Assert.assertTrue(isMobileVerificationDone,"Unable to login via Mobile verification for SSO User");
            ssoPage.checkIfUserIsLoggedIn(!isRCommerceTrue,!isPWATrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user,!isRCommerceTrue,!isPWATrue,true,false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ Mobile verification for SSO User **********/
    @Xray(test = "NITM-49119")
    @Test(priority = 2)
    public void Testsuite_Okta_OpenId_LoginViaMobileVerificationRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("mobileVerificationUserWeb");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            boolean isMobileVerificationDone = ssoPage.completeMobileVerification(user, isRCommerceTrue, !isPWATrue, false);
            if (!isMobileVerificationDone) {
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, isRCommerceTrue, !isPWATrue, true);
                if (!isMobileVerificationDone) {
                    Assert.fail("Failed to relink Mobile number for sso user: " + user.username + " with alternate user: " + user.alternateUsername);
                }
                isMobileVerificationDone = ssoPage.completeMobileVerification(user, isRCommerceTrue, !isPWATrue, false);
            }
            Assert.assertTrue(isMobileVerificationDone, "Unable to login via Mobile verification for SSO User");
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue, !isPWATrue);
            ssoPage.checkForLoginPreferenceCookie();
            ssoPage.checkLoginPageAfterSSOLogin(user, isRCommerceTrue, !isPWATrue, true, false);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO Blocked User *******/
    @Xray(test = "NITM-49095")
    @Test
    public void Testsuite_Okta_OpenId_BlockedUser(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedUser");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.blockedMessageIsShownForSSO(!isRCommerceTrue, isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO Blocked User RCommerce at company level*******/
    @Xray(test = "NITM-49126")
    @Test
    public void Testsuite_Okta_OpenId_BlockedUserRCommerceAtCompanyLevel(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedCompany");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.blockedMessageIsShownForSSO(isRCommerceTrue, isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO Blocked User at company level *******/
    @Xray(test = "NITM-49096")
    @Test
    public void Testsuite_Okta_OpenId_BlockedUserAtCompanyLevel(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedCompany");
            ssoPage.navigateToSSOPage(user, true, !isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, !isRCommerceTrue, !isPWATrue);
            ssoPage.blockedMessageIsShownForSSO(!isRCommerceTrue, isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO Blocked User RCommerce *******/
    @Xray(test = "NITM-49125")
    @Test
    public void Testsuite_Okta_OpenId_BlockedUserRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("blockedUser");
            ssoPage.navigateToSSOPage(user, true, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.blockedMessageIsShownForSSO(isRCommerceTrue, isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************* RComm by pass for SSO for SuperUser *********/
    @Xray(test = "NITM-49129")
    @Test
    public void Testsuite_Okta_OpenId_SuperUserRCommerceByPass(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSuperUser");
            ssoPage.navigateToSSOPage(user, false, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.checkIfUserIsLoggedIn(isRCommerceTrue, !isPWATrue);
            ssoPage.rCommerceByPassSuperUser();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }



    //************** RComm by pass for SSO for Sub User RCommerce *******/
    @Xray(test = "NITM-49130")
    @Test
    public void Testsuite_Okta_OpenId_SubUserRCommerceByPass(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSubUser");
            ssoPage.navigateToSSOPage(user, false, isRCommerceTrue, !isPWATrue);
            ssoPage.loginOnSSOPage(user, isRCommerceTrue, !isPWATrue);
            ssoPage.rCommerceByPassSubUser();
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }



    //************ Launcher Enabled user on Rlogin ********/
    @Xray(test = "NITM-49099")
    @Test
    public void Testsuite_Okta_OpenId_LauncherEnabledOnRlogin(){
        try{
            SSOUser user = ssoPage.getSSOUSer("launcherEnabledSuperUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.isMandatoryPOPIsShownForSSOUser(isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ Mobile verification Resend Limit Breach ********/
    @Xray(test = "NITM-49091,NITM-49121,NITM-49107,NITM-49136")
    @Test
    public void Testsuite_Okta_OpenId_ResendLimitBreach(){
        try{
            SSOUser user = ssoPage.getSSOUSer("resendLimitBreach");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.breachSendLimit(user,!isRCommerceTrue,!isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ Mobile verification Verification Limit Breach ********/
    @Xray(test = "NITM-49090,NITM-49120,NITM-49106,NITM-49135")
    @Test
    public void Testsuite_Okta_OpenId_VerificationLimitBreach(){
        try{
            SSOUser user = ssoPage.getSSOUSer("verificationLimitBreach");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.breachVerificationLimit(user,!isRCommerceTrue,!isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO Locked user ********/
    @Xray(test = "NITM-49101")
    @Test
    public void Testsuite_Okta_OpenId_LockedUser(){
        try{
            SSOUser user = ssoPage.getSSOUSer("lockerUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkForLockerUser(user,!isRCommerceTrue,!isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO Locked user ********/
    @Xray(test = "NITM-49131")
    @Test
    public void Testsuite_Okta_OpenId_LockedUserRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("lockerUser");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkForLockerUser(user,isRCommerceTrue,!isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }

    //************ SSO with phone number for a pending registration user ********/
    @Xray(test = "NITM-49102")
    @Test
    public void Testsuite_Okta_OpenId_PartialUser(){
        try{
            SSOUser user = ssoPage.getSSOUSer("oneClickPartialRegistrationCase");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkForPartialRegistrationError(user,!isRCommerceTrue,!isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //************ SSO with phone number for a pending registration user RCommerce ********/
    @Xray(test = "NITM-49132")
    @Test
    public void Testsuite_Okta_OpenId_PartialUserRCommerce(){
        try{
            SSOUser user = ssoPage.getSSOUSer("oneClickPartialRegistrationCase");
            ssoPage.navigateToSSOPage(user, false, !isRCommerceTrue, !isPWATrue);
            ssoPage.checkForPartialRegistrationError(user,isRCommerceTrue,!isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }
}
