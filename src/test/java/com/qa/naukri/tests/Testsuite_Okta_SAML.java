package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.modals.SSOUser;
import com.qa.naukri.pages.GenericFunctionsLibrary;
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

public class Testsuite_Okta_SAML extends Base {
    OktaSamlPage ssoPage;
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
            ssoPage = new OktaSamlPage(generic,page,softAssert);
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_loginViaSSOEnabledUser() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_loginViaSSOFromRComm() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_loginViaSSOFromERLogin() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_loginAfterAMRRedirection() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_passwordFirstRlogin() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, !isRCommerceTrue, !isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //***** Password first on RCommerce ****/

    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PasswordFirstRCommerce() {
        try{
            SSOUser user = ssoPage.getSSOUSer("normalUser");
            ssoPage.checkByEnteringPasswordFirst(user, isRCommerceTrue, !isPWATrue);
            softAssert.assertAll();
        }catch (Exception e){
            Assert.fail(UrlProviderPage.printReasonForFailureTestcase(e));
        }
    }


    //*********** Same Phone number in same company ********/
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PhoneNumberInSameCompany() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_verifyTwoUsersInACompanyCantUseSamePhNumberViaRComm() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_LoginTwiceWithSSO() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_LoginTwiceWithSSO_RCommerce() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_NonSSOAccount() {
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_NonSSOAccountRCommerce() {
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
    @Xray(test = "")
    @Test(priority = 1)
    public void Testsuite_Okta_SAML_LoginViaMobileVerification(){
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
    @Xray(test = "")
    @Test(priority = 2)
    public void Testsuite_Okta_SAML_LoginViaMobileVerificationRCommerce(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_BlockedUser(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_BlockedUserRCommerceAtCompanyLevel(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_BlockedUserAtCompanyLevel(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_BlockedUserRCommerce(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_SuperUserRCommerceByPass(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_SubUserRCommerceByPass(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_LauncherEnabledOnRlogin(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_ResendLimitBreach(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_VerificationLimitBreach(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_LockedUser(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_LockedUserRCommerce(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PartialUser(){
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
    @Xray(test = "")
    @Test
    public void Testsuite_Okta_SAML_PartialUserRCommerce(){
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
