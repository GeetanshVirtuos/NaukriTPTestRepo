package com.qa.naukri.tests;

import com.microsoft.playwright.Page;
import com.qa.naukri.Errors.AssertErrorMessages;
import com.qa.naukri.Errors.UIErrors;
import com.qa.naukri.base.Base;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.modals.LoginUser;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.Properties;

import static com.qa.naukri.pages.LoginPage.LoginFlow.*;

public class Testsuite_Login extends Base {

    LoginPage loginPage;
    GenericFunctionsLibrary generic;
    Properties prop;
    SoftAssert softAssert;
    ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();
    String subUserUsername;
    String subUserPassword;
    String amrUrl;

    @BeforeMethod
    public void startMethod() {
        try {
            prop = UrlProviderPage.loadPropertiesFile();
            generic = new GenericFunctionsLibrary();
            pageThreadLocal.set(playwrightFactory.initBrowser(prop, null));
            page = pageThreadLocal.get();
            page.setDefaultTimeout(Integer.parseInt(prop.getProperty("browserTimeout")));
            softAssert = new SoftAssert();
            loginPage = new LoginPage(generic, page);
            amrUrl = prop.getProperty("amrUrl");
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @AfterMethod
    public void stopMethod(ITestResult result) {
        try {
            PlaywrightFactory.getPage().close();
            PlaywrightFactory.getBrowser().close();
        } catch (Exception e) {
            Assert.fail(UrlProviderPage.printReasonForFailure(e));
        }
    }

    @Xray(test = "NITM-5781")
    @Test
    public void Testsuite_Login_AMRUrl() {
        try {
            LoginUser normalUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.NORMAL_USER.getName());
            loginPage.login(RloginWithCustomUrl, normalUser.getUsername(), normalUser.getPassword(), amrUrl);
            UrlProviderPage.exactMatchUrl(page, amrUrl);
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-5770")
    @Test
    public void Testsuite_Login_LoginByDeletingDid() {
        try {
            LoginUser normalUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.NORMAL_USER.getName());
            loginPage.login(RloginByCookieDelete, normalUser.getUsername(), normalUser.getPassword(), "_did");
            UrlProviderPage.checkIfCookieExists(page, "_did");
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-5771")
    @Test
    public void Testsuite_Login_LoginByDeletingDidER() {
        try {
            LoginUser normalUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.NORMAL_USER.getName());
            loginPage.login(RloginWeb, normalUser.getUsername(), normalUser.getPassword());
            loginPage.logout("UNID");
            loginPage.login(RloginByCookieDelete, normalUser.getUsername(), normalUser.getPassword(), "_did");
            UrlProviderPage.checkIfCookieExists(page, "_did");
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    @Xray(test = "NITM-40142")
    @Test
    public void Testsuite_Login_NormalLoginFromSubUser() {
        try {
            LoginUser subUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.SUB_USER.getName());
            loginPage.login(RloginWeb, subUser.getUsername(), subUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "")
    @Test
    public void Testsuite_Login_ExpiredPassword() {
        try {
            LoginUser expiredPasswordUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.PASSWORD_EXPIRED_USER.getName());
            loginPage.login(RloginPasswordExpired, expiredPasswordUser.getUsername(), expiredPasswordUser.getPassword());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "")
    @Test
    public void Testsuite_Login_OTP_Enabled_User() {
        try {
            LoginUser otpEnabledUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.OTP_ENABLED_USER.getName());
            loginPage.login(RloginWebWithOTP, otpEnabledUser.getUsername(), otpEnabledUser.getPassword(), otpEnabledUser.getCompanyId(), otpEnabledUser.getUserId());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    @Xray(test = "")
    @Test
    public void Testsuite_Login_Mobile_Only_OTP_Enabled_User() {
        try {
            LoginUser otpEnabledUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.OTP_MOBILE_ONLY_USER.getName());
            loginPage.login(RloginWebWithOTP, otpEnabledUser.getUsername(), otpEnabledUser.getPassword(), otpEnabledUser.getCompanyId(), otpEnabledUser.getUserId());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    // Nauk - bug
    @Xray(test = "NITM-41038,NITM-41384")
    @Test
    public void Testsuite_Login_OTP_Enabled_User_Send_Limit() {
        try {
            LoginUser sendLimitBreachUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.OTP_RESEND_LIMIT_BREACH_USER.getName());
            loginPage.login(RloginOTPLimitBreach, sendLimitBreachUser.getUsername(), sendLimitBreachUser.getPassword());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-41385")
    @Test
    public void Testsuite_Login_OTP_Enabled_User_Verification_Limit() {
        try {
            LoginUser verificationLimitBreachUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.OTP_VERIFICATION_LIMIT_BREACH_USER.getName());
            loginPage.login(RloginOTPVerificationLimitBreach, verificationLimitBreachUser.getUsername(), verificationLimitBreachUser.getPassword());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-40301,NITM-40421")
    @Test
    public void Testsuite_Login_DownloadLauncherOnLauncherSuperUser() {
        try {
            LoginUser launcherMandatoryUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.LAUNCHER_MANDATORY_USER.getName());
            loginPage.login(RloginLauncherUser, launcherMandatoryUser.getUsername(), launcherMandatoryUser.getPassword());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-41704")
    @Test
    public void Testsuite_Login_MobileVerification() {
        try {
            LoginUser mobileVerificationUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.MOBILE_VERIFICATION_USER.getName());

            boolean result = (boolean) loginPage.login(RloginWebWithMobileVerification, mobileVerificationUser.getUsername(), mobileVerificationUser.getPassword(), mobileVerificationUser.getPhoneNumber(), mobileVerificationUser.getCompanyId(), mobileVerificationUser.getUserId());
            if (!result) {
                mobileVerificationUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.MOBILE_VERIFICATION_ALTERNATE_USER.getName());
                result = (boolean) loginPage.login(RloginWebWithMobileVerification, mobileVerificationUser.getUsername(), mobileVerificationUser.getPassword(), mobileVerificationUser.getPhoneNumber(), mobileVerificationUser.getCompanyId(), mobileVerificationUser.getUserId());
            }

            Assert.assertTrue(result, AssertErrorMessages.NOT_LOGGED_IN_ERROR.getValue());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }


    }


    // Nauk - bug
    @Xray(test="NITM-41058")
    @Test
    public void Testsuite_Login_MobileVerificationSendLimitBreach() {
        try {
            LoginUser resendLimitBreachUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.MOBILE_VERIFICATION_RESEND_LIMIT_USER.getName());
            loginPage.login(RloginWebWithMobileVerificationResendLimitBreach, resendLimitBreachUser.getUsername(), resendLimitBreachUser.getPassword(),resendLimitBreachUser.getPhoneNumber());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }
    @Xray(test="NITM-41054")
    @Test
    public void Testsuite_Login_MobileVerificationVerificationLimitBreach() {
        try {
            LoginUser verificationLimitBreachUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.MOBILE_VERIFICATION_VERIFICATION_LIMIT_USER.getName());
            loginPage.login(RloginWebWithMobileVerificationVerificationLimitBreach, verificationLimitBreachUser.getUsername(), verificationLimitBreachUser.getPassword(),verificationLimitBreachUser.getPhoneNumber());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }



    @Xray(test="NITM-41023")
    @Test
    public void Testsuite_Login_IncorrectPassword() {
        try {
            LoginUser incorrectUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.INCORRECT_PASSWORD_ERROR.getName());
            String errorMessage = (String) loginPage.login(RloginIncorrectPassword, incorrectUser.getUsername(), incorrectUser.getPassword());
            Assert.assertEquals(UIErrors.INCORRECT_PASSWORD_ERROR.getValue(), errorMessage, AssertErrorMessages.INCORRECT_PASSWORD_ERROR_NOT_SHOWN.getValue());
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test="NITM-41024,NITM-41302,NITM-41044")
    @Test
    public void Testsuite_Login_UsernameInCaps() {
        try {
            LoginUser subUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.SUB_USER.getName());
            loginPage.login(RloginWeb, subUser.getUsername().toUpperCase(), subUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }



    @Xray(test = "NITM-40148")
    @Test
    public void Testsuite_Login_NormalLoginFromSubUserRCommerce() {
        loginPage.login(RCommWebByProductSelection, subUserUsername, subUserPassword);
        loginPage.logout();
    }


//
//    //Secure Login for superuser
//    @Xray(test = "NITM-39002,NITM-39006")
//    @Test
//    public void Testsuite_Login_DownloadLauncherOnLauncherSubUser(){
//        login.login(RloginLauncherUser,secureLoginEnabledSubuser,secureLoginEnabledSubuserPassword);
//        Assert.assertTrue(generic.isVisible(NewrLogin.naukriLauncherDownloadBtn, "naukriLoginAppDownloadLayer")
//                , "Download button is not visible on app download layer for secure login enabled user");
//
//    }
//
//    @Xray(test = "NITM-48015,NITM-48082,NITM-48083,NITM-48084,NITM-48085,NITM-48086,NITM-48087,NITM-48088,NITM-48089,NITM-48100,NITM-48101,NITM-48102,NITM-48103,NITM-48104,NITM-48105,NITM-48106,NITM-48107")
//    @Test
//    public void Testsuite_Login_DownloadLauncherModalForOptionalSuperUser(){
//        login.login(RloginLauncherOptionalUser,optionalRolloutUser,optionalRolloutPassword);
//        softAssert.assertAll();
//    }
//
//
//    @Xray(test="NITM-41021")
//    @Test
//    public void Testsuite_Login_loginWithChangedUsername() {
//        generic.startUBARecorder();
//        login.login(RloginWeb, MNRERUsername, MNRERPassword);
//        newRlogin.checkUBACallOnRlogin("TC_rLogin_26","recruiterLoginClick",softAssert,0);
//        softAssert.assertAll();
//    }
//
//    @Xray(test="NITM-41022")
//    @Test
//    public void Testsuite_Login_loginWithOldUsernameWhenUserNameIsChanged() {
//        login.login(RloginWebLoginWithoutCheck, oldUsernameOfChangedUser, UPPassword);
//        assertTrue(login.getErrorMessageIfShownOnLoginForm().contains("Your username has got updated to himanshi.shakya@naukri.com. Please login again with the new username.Please check your email Inbox or contact your super user for more details.")
//                ,"Username changed error is not shown");
//    }
//
//
//
//    @Xray(test="NITM-41025")
//    @Test
//    public void Testsuite_Login_loginWithSuspiciousUser() throws  Exception{
//        login.login(RloginWebLoginWithoutCheck, suspiciousUser, rloginPassword);
//        assertTrue(driver.getCurrentUrl().contains(SuspectedUserRedirectionURL)
//                ,"Suspicious user mismatch");
//    }
//
//    @Xray(test="NITM-41026")
//    @Test
//    public void Testsuite_Login_loginWithBlockedUser(){
//        login.login(RloginWebLoginWithoutCheck, blockedUser, rloginPassword);
//        assertTrue(login.getErrorMessageIfShownOnLoginForm().contains("Your login has been blocked, please contact"),
//                "Blocked Error message not shown on login form");
//    }
//
//    @Xray(test="NITM-41033")
//    @Test
//    public void Testsuite_Login_loginWithRestrictedUser() {
//        login.login(RloginWebLoginWithoutCheck, restrictedSubuser, rloginPassword);
//        assertTrue(login.getErrorMessageIfShownOnLoginForm().contains("You have been restricted from logging into your account at this time by your Super-User/Administrator. Please contact your Super-User for further details.")
//                ,"Error for restricted error is not shown");
//    }
//

//
//
//    @Xray(test="NITM-41039")
//    @Test
//    public void Testsuite_Login_loginViaOTPOnRloginWeb() {
//        login.login(RloginWebWithOTP, loginOtpEnabledUser, rloginPassword,loginOtpEnabledUserCompanyID,loginOtpEnabledUserID);
//    }
//
//
//
//    @Xray(test="NITM-41046")
//    @Test
//    public void Testsuite_Login_loginOTPlbForMobileNoVerifiedSuperUser(){
//        login.login(RloginWebWithOTP, loginOtpMobileVerifiedSuperuser, rloginPassword,"123888279","123898335");
//    }
//
//    @Xray(test="NITM-41705")
//    @Test
//    public void Testsuite_Login_loginWithLoginOtpEnabledUserFromErLoginPage(){
//        sso.navigateToErLoginPage();
//        login.login(RloginWebWithOTP, loginOtpEnabledUser, rloginPassword,loginOtpEnabledUserCompanyID,loginOtpEnabledUserID,"ER");
//    }
//

//
//    @Xray(test="NITM-41030")
//    @Test
//    public void Testsuite_Login_captchaCheck(){
//        login.login(RloginCaptcha, captchaEnabledUser, rloginPassword);
//    }
//
//
//
//
//    @Xray(test="NITM-41706")
//    @Test
//    public void Testsuite_Login_verifyMobileNoEndToEndFromErLoginPage(){
//        generic.startUBARecorder();
//        generic.GoToSleep(2000);
//        sso.navigateToErLoginPage();
//        //newRlogin.checkUBACallOnRlogin("TC_rLogin_45","recruiterDashboardView",softAssert,0);
//        //newRlogin.checkUBACallOnRlogin("TC_rLogin_45_1","recruiterLoginView",softAssert,1);
//        boolean result = login.login(RloginWebWithMobileVerification,mobileVerificationEnabledUser1,rloginPassword,"8930000000",mobileVerificationEnabledUser1CompanyID, mobileVerificationEnabledUser1ID);
//        if(!result){
//            login.logout();
//            sso.navigateToErLoginPage();
//            result = login.login(RloginWebWithMobileVerification,mobileVerificationEnabledUser2,rloginPassword,"8930000000",mobileVerificationEnabledUser2CompanyID, mobileVerificationEnabledUser2ID);
//        }
//        assertTrue(result, "user not able to verify mobile and login via ER login page!");
//    }

    //******************** ATS Login ********************************/
    @Xray(test = "NITM-49437")
    @Test
    public void Testsuite_Login_AtsNormalLogin() {
        try {
            LoginUser normalUser = loginPage.getLoginUser(LoginPage.LoginPageName.Rlogin.getName(), LoginPage.LoginUserType.NORMAL_USER.getName());
            loginPage.login(ATSNormalLogin, normalUser.getUsername(), normalUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49447")
    @Test
    public void Testsuite_Login_AtsSubUserLogin() {
        try {
            LoginUser subUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.SUB_USER.getName());
            loginPage.login(ATSNormalLogin, subUser.getUsername(), subUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    @Xray(test = "NITM-49438")
    @Test
    public void Testsuite_Login_AtsErLogin() {
        try {
            LoginUser subUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.ER_USER.getName());
            loginPage.login(ATSNormalLogin, subUser.getUsername(), subUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    @Xray(test = "NITM-49448")
    @Test
    public void Testsuite_Login_AtsPasswordExpiredUser() {
        try {
            LoginUser expiredUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.PASSWORD_EXPIRED_USER.getName());
            loginPage.login(ATSNormalLoginPasswordExpired, expiredUser.getUsername(), expiredUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49449")
    @Test
    public void Testsuite_Login_AtsLoginViaOtp_EmailAndMobileOnlyOtp() {
        try {
            LoginUser mobileAndEmailOtp = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.OTP_MOBILE_ONLY_USER.getName());
            loginPage.login(ATSOTPLogin, mobileAndEmailOtp.getUsername(), mobileAndEmailOtp.getPassword(), mobileAndEmailOtp.getCompanyId(), mobileAndEmailOtp.getUserId());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49439")
    @Test
    public void Testsuite_Login_AtsLoginViaOtp() {
        try {
            LoginUser otpUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.OTP_ENABLED_USER.getName());
            loginPage.login(ATSOTPLogin, otpUser.getUsername(), otpUser.getPassword(), otpUser.getCompanyId(), otpUser.getUserId());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49440")
    @Test
    public void Testsuite_Login_AtsLoginViaOtpResendLimit() {
        try {
            LoginUser sendLimitBreachUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.OTP_RESEND_LIMIT_BREACH_USER.getName());
            loginPage.login(ATSOTPSendLimitBreach, sendLimitBreachUser.getUsername(), sendLimitBreachUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49441")
    @Test
    public void Testsuite_Login_AtsLoginViaOtpVerificationLimit() {
        try {
            LoginUser verificationLimitBreachUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.OTP_VERIFICATION_LIMIT_BREACH_USER.getName());
            loginPage.login(ATSOTPVerificationLimitBreach, verificationLimitBreachUser.getUsername(), verificationLimitBreachUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49442")
    @Test
    public void TestSuite_Login_AtsLoginUserLevelBlocked() {
        try {
            LoginUser userLevelBlocked = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.USER_LEVEL_BLOCKED_USER.getName());
            loginPage.login(ATSUserLevelBlocked, userLevelBlocked.getUsername(), userLevelBlocked.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49443")
    @Test
    public void TestSuite_Login_AtsLoginCompanyLevelBlocked() {
        try {
            LoginUser userLevelBlocked = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.COMPANY_LEVEL_BLOCKED_USER.getName());
            loginPage.login(ATSCompanyLevelBlocked, userLevelBlocked.getUsername(), userLevelBlocked.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    @Xray(test = "NITM-49444")
    @Test
    public void TestSuite_Login_AtsLoginIncorrectPassword() {
        try {
            LoginUser incorrectUser = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.INCORRECT_PASSWORD_ERROR.getName());
            loginPage.login(ATSIncorrectPassword, incorrectUser.getUsername(), incorrectUser.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }

    @Xray(test = "NITM-49445")
    @Test
    public void TestSuite_Login_AtsLoginLauncherMandatoryUser() {
        try {
            LoginUser userLevelBlocked = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.LAUNCHER_MANDATORY_USER.getName());
            loginPage.login(ATSLauncherMandatoryUser, userLevelBlocked.getUsername(), userLevelBlocked.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    @Xray(test = "NITM-49446")
    @Test
    public void TestSuite_Login_AtsLoginLauncherOptionalUser() {
        try {
            LoginUser optionalUserLogin = loginPage.getLoginUser(LoginPage.LoginPageName.ATSLogin.getName(), LoginPage.LoginUserType.LAUNCHER_OPTIONAL_USER.getName());
            loginPage.login(ATSLauncherOptionalUser, optionalUserLogin.getUsername(), optionalUserLogin.getPassword());
            softAssert.assertAll();
        } catch (Exception e) {
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


}
