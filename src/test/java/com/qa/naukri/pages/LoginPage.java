package com.qa.naukri.pages;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qa.naukri.Errors.AssertErrorMessages;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.LoadState;
import com.naukri.NaukriReadOTP;
import com.qa.naukri.Errors.UIErrors;
import com.qa.naukri.modals.LoginUser;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import lombok.Getter;
import lombok.Setter;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import javax.ws.rs.NotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

@SuppressWarnings("unused")
@Getter
@Setter
public class LoginPage {


    @Getter
    public enum LoginUserType{
        NORMAL_USER("normalUser"),
        ER_USER("erUser"),
        SUB_USER("subUser"),
        MOBILE_VERIFICATION_USER("mobileVerification"),
        MOBILE_VERIFICATION_ALTERNATE_USER("mobileVerificationAlternateUser"),
        MOBILE_VERIFICATION_RESEND_LIMIT_USER("mobileVerificationResendLimit"),
        MOBILE_VERIFICATION_VERIFICATION_LIMIT_USER("mobileVerificationVerificationLimit"),
        OTP_ENABLED_USER("otpLogin"),
        OTP_MOBILE_ONLY_USER("mobileOnlyOtp"),
        OTP_RESEND_LIMIT_BREACH_USER("otpLoginResendLimitBreach"),
        OTP_VERIFICATION_LIMIT_BREACH_USER("otpLoginVerificationLimitBreach"),
        LAUNCHER_MANDATORY_USER("launcherMandatoryUser"),
        LAUNCHER_OPTIONAL_USER("launcherOptionalUser"),
        PASSWORD_EXPIRED_USER("passwordExpiredUser"),
        USER_LEVEL_BLOCKED_USER("userLevelBlocked"),
        COMPANY_LEVEL_BLOCKED_USER("userLevelBlocked"),
        INCORRECT_PASSWORD_ERROR("incorrectPasswordUser");


        final String name;
        LoginUserType(String name){
            this.name = name;
        }
    }

    @Getter
    public enum LoginPageName{
        Rlogin("rlogin"),
        RloginPWA("rloginPWA"),
        RCommerce("rCommerce"),
        RCommercePWA("rCommercePWA"),
        ATSLogin("atsLogin");


        private final String name;


        LoginPageName(String name){
            this.name = name;
        }
    }


    static final String filePath = ".\\src\\test\\resources\\jsonData\\login.json";
    static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
    GenericFunctionsLibrary generic;
    Properties properties;
    Page page;
    OneClickPurchaseJourney oneClickPurchaseJourney;
    public final NaukriReadOTP naukriReadOTP;
    static Page.WaitForLoadStateOptions waitForLoadStateOptions = new Page.WaitForLoadStateOptions().setTimeout((double) 10000 * 5);
    static  Page.WaitForConditionOptions  waitForConditionOptions = new Page.WaitForConditionOptions().setTimeout((double)10000 * 5);
    Consumer<Void> ssoLoginWithAnotherAccountConsumer = null;
    /********** Url *****************/
    public final String rloginWebUrl;
    String rCommerceWebUrl;
    String erRloginWebUrl;
    String rCommerceWebLoginUrl;
    String atsLoginUrl;
    public final String buyOnlineUrl;
    String resdexUrl;
    public final String logoutUrl;
    boolean isWeb = false;
    boolean isRCommerce = false;
    boolean isSSO = false;
    boolean viaProductSelection = false;
    boolean deleteErCookie = true;
    /********* Variables ***********/
    int otpResendLimit = 5;
    int otpVerificationLimit = 10;
    int maxWaitTime = 2000;
    int minWaitTime = 2000;
    int resendTimer = 10000;
    int mobileVerificationResdexTime = 31000;
    String invalidOTPSample = "000000";
    String mnrUbaSheetData = ".//mnrUbaData.xls";
    String environment;
    String mnrAppName = "MNR_MNR";
    /********** Xpath **************/
    String errorWeb = "//div[@class='login_err_msg']";
    String errorATS = "//div[@id='login_err']";
    public static final String errorOnPwa = "//div[@class='error_text']";
    public static final String webUsernameXpath = "//input[@name='username']";
    public static final String webPasswordXpath = "//input[@name='password']";
    public static final String pwaUsernameXpath = "//input[@name='userName']";
    public static final String pwaPasswordXpath = "//input[@name='password']";
    public static final String atsUsernameXpath = "//input[@name='username']";
    public static final String atsPasswordXpath = "//input[@name='password']";
    public static final String atsHtmlUsernameFieldXpath = "//input[@id='vendorUserName']";
    String loginRegisterButton = "//li[@bind='login-container']";
    public static final String loginButtonWeb = "//*[@type='submit']";
    public static final String loginButtonPwa = "//*[@type='submit']";
    public static final String loginButtonAts = "//*[@type='submit']";
    public static final String linkYourAccountAtsLoginButton  = "//*[text()='Link your account']";
    String loginViaEmailOnRCommerceWeb = "//label[contains(text(),'an existing user')]";
    String loginViaEmailOnRCommercePwa = "//label[contains(text(),'an existing user')]";
    public static final String pwaRloginLoginButton = "//button[contains(text(),'Log in/Register')]";
    String pwaRloginExploreOurPlans = "//button[contains(text(),'Explore our plans')]";
    String currencyMisMatchButtonOnRCommerce = "//button[contains(text(),'Select another product')]";
    String currencyMisMatchButtonOnRCommercePwa = "//button[contains(text(),'Select another product')]";
    public static final String duplicateNumberForMobileVerificationWeb = "//p[contains(text(),'Sorry! This mobile number has already been verified within your company. Please try using a different number.')]";
    public static final String duplicateNumberForMobileVerificationPwa = "//p[contains(text(),'Sorry! This mobile number has already been verified within your company. Please try using a different number.')]";
    static final String passwordExpiredMessageWeb = "//strong[text() = 'Your password has expired. Please change your password to Login to your Account.']";
    static final String passwordExpiredMessageAts = "//strong[text()='Your password has expired. Please change your password to Login to your Account.']";
    static final String passwordExpiredMessagePWA = "//strong[text()='Your password has expired. Please change your password to Login to your Account.']";
    public static final String lockerUserErrorWeb = "//*[text()='You have been restricted from logging into your account at this time by your Super-User/Administrator. Please contact your Super-User for further details.']";
    public static final String lockerUserErrorPWA = "//*[text()='You have been restricted from logging into your account at this time by your Super-User/Administrator. Please contact your Super-User for further details.']";
    public static final String partialRegistrationErrorWeb = "//*[text()='This mobile number is already linked with an existing account. Try using a different mobile number.']";
    public static final String partialRegistrationErrorPWA = "//*[text()='This mobile number is already linked with an existing account. Try using a different mobile number.']";
    /******************** OTP Flow xpath *******************/

    String loginOTPLightBoxWeb = "//input[contains(@placeholder, 'Fill OTP received on mobile')]";
    String loginOTPLightBoxPwa = "//input[contains(@placeholder,  'Fill OTP received on mobile')]";
    String loginOTPLightBoxAts = "//input[contains(@placeholder,'Fill OTP received on mobile')]";
    String atsLoginConfirmButton = "//button[text()='Confirm']";
    String loginOTPResendLimitBreachMessageWeb = "//*[contains(text(),'Otp limit breached')]";
    String loginOTPResendLimitBreachMessagePwa = "//*[contains(text(),'Otp limit breached')]";
    String loginOTPResendLimitBreachMessageAts = "//*[contains(text(),'Otp limit breached')]";
    String otpResendButtonWeb = "//button[contains(text(),'Resend OTP')]";
    String otpResendButtonPwa = "//button[contains(text(),'Resend OTP')]";
    String otpResendButtonAts = "//button[contains(text(),'Resend OTP')]";
    String otpResendSuccessMessageWeb = "//*[contains(text(),'Otp re-sent successfully')]";
    String otpResendSuccessMessagePwa = "//*[contains(text(),'Otp re-sent successfully')]";
    String otpResendSuccessMessageAts = "//*[contains(text(),'Otp re-sent successfully')]";
    public static final String otpVerifyOTPButtonWeb = "//button[contains(text(),'Verify')]";
    public static final String otpVerifyOTPButtonPwa = "//button[contains(text(),'Verify')]";
    public static final String otpVerifyOTPButtonAts = "//button[contains(text(),'Verify')]";
    String incorrectOTPWeb = "//*[contains(text(),'Incorrect Otp')]";
    String incorrectOTPPWa = "//*[contains(text(),'Incorrect Otp')]";
    String incorrectOTPATS = "//*[contains(text(),'Incorrect Otp')]";
    String otpVerificationLimitBreachMessageWeb = "//*[contains(text(),'Otp limit breached.')]";
    String otpVerificationLimitBreachMessagePwa = "//*[contains(text(),'Otp limit breached.')]";
    String otpVerificationLimitBreachMessageAts = "//*[contains(text(),'Otp limit breached.')]";
    /******************  Download launcher *************/
    String naukriLauncherWeb = "//div[contains(@class,'download-secure-app')]";
    String naukriLauncherPwa = "//*[contains(text(),'To access your account')]";

    /******************* Mobile verification X-paths ************/
    String mobVerificationLightBoxIdentifierWeb = "//div[@class='otp__header-title' and contains(text(),'Verify your phone number')]";
    String mobVerificationLightBoxIdentifierPWA = "//div[@class='otp__header-title' and contains(text(),'Verify your phone number')]";
    public static final String mobileVerificationPhoneNumberInputWeb = "//input[@placeholder='Mobile number']";
    public static final String mobileVerificationPhoneNumberInputPwa = "//input[@placeholder='Mobile number']";
    public static final String mobileVerificationSendVerificationButtonWeb = "//button[contains(text(),'Send verification code')]";
    public static final String mobileVerificationSendVerificationButtonPwa = "//button[contains(text(),'Send verification code')]";
    public static final String mobileVerificationOTPScreenIdentifierWeb = "//div[contains(text(),'Enter code received on your registered number')]";
    public static final String mobileVerificationOTPScreenIdentifierPwa = "//div[contains(text(),'Enter code received on your registered number')]";
    String mobileVerificationOTPScreenResendOTPWeb = "//span[contains(text(),'Resend code')]";
    String mobileVerificationOTPScreenResendOTPPWA = "//span[contains(text(),'Resend code')]";
    String mobileVerificationOTPSendMessageWeb = "//p[contains(text(),'Verification code sent to your number. Resend code in')]";
    String mobileVerificationOTPSendMessagePWA = "//p[contains(text(),'Verification code sent to your number. Resend code in')]";
    String mobileVerificationOTPResendLimitBreachWeb = "//p[contains(text(),'OTP limit breached.')]";
    String mobileVerificationOTPResendLimitBreachPwa = "//p[contains(text(),'OTP limit breached.')]";
    public static final String mobileVerificationOTPFieldWeb = "//input[@data-digit='%s']";
    public static final String mobileVerificationOTPFieldPWA = "//input[@data-digit='%s']";
    String mobileVerificationIncorrectOTPWeb = "//p[contains(text(),'Incorrect Otp')]";
    String mobileVerificationIncorrectOTPPWA = "//p[contains(text(),'Incorrect Otp')]";
    public static final String mobileVerificationOtpVerifyOTPButtonWeb = "//button[contains(text(),'Verify')]";
    public static final String mobileVerificationOtpVerifyOTPButtonPwa = "//button[contains(text(),'Verify')]";
    String mobileVerificationOTPVerificationLimitBreachWeb = "//p[contains(text(),'Otp limit breached')]";
    String mobileVerificationOTPVerificationLimitBreachPwa = "//p[contains(text(),'Otp limit breached')]";

    /*********** SSO Login *****************************/

    public enum LoginFlow {
        OnlyEnterUserNameAndPassword,
        RloginIncorrectPassword,
        RloginWeb,
        RloginWebLoginWithoutCheck,
        RloginWithCustomUrl,
        RloginByCookieDelete,
        RloginWebWithOTP,
        RloginOTPLimitBreach,
        RloginOTPVerificationLimitBreach,
        RloginWebWithMobileVerification,
        RloginWebWithMobileVerificationResendLimitBreach,
        RloginWebWithMobileVerificationVerificationLimitBreach,
        RloginLauncherUser,
        RloginCaptcha,
        RloginPasswordExpired,
        RCommWeb,
        RCommWebByProductSelection,
        RloginWebPwa,
        RCommWebPwa,
        RLoginSSO,
        RLoginSSOPWA,
        RCommSSO,
        RCommSSOPWA,
        RLoginSSOPasswordFirst,
        RLoginSSOPWAPasswordFirst,
        RCommSSOPasswordFirst,
        RCommSSOPWAPasswordFirst,
        RloginWebWithMobileVerificationPWA,
        MobileVerificationVerificationLimitBreachWeb,
        MobileVerificationVerificationLimitBreachPWA,
        MobileVerificationResendLimitBreachWeb,
        MobileVerificationResendLimitBreachPWA,
        PartialRegistrationErrorWeb,
        PartialRegistrationErrorPWA,
        ATSNormalLogin,
        ATSNormalLoginPasswordExpired,
        ATSOTPLogin,
        ATSOTPSendLimitBreach,
        ATSOTPVerificationLimitBreach,
        ATSUserLevelBlocked,
        ATSCompanyLevelBlocked,
        ATSIncorrectPassword,
        ATSLauncherMandatoryUser,
        ATSLauncherOptionalUser,
    }

    public LoginPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        properties = new Properties();

        this.page = page;
        generic.page = page;
        naukriReadOTP = new NaukriReadOTP();
        oneClickPurchaseJourney  = new OneClickPurchaseJourney(page);
        try {
            properties = UrlProviderPage.loadPropertiesFile();
        } catch (Exception e) {
            this.logMessage(e.getMessage());
        }
        rloginWebUrl = properties.getProperty("MNRLoginURL");
        rCommerceWebUrl = properties.getProperty("");
        erRloginWebUrl = properties.getProperty("");
        logoutUrl = properties.getProperty("logoutURL");
        rCommerceWebLoginUrl = properties.getProperty("");
        buyOnlineUrl = properties.getProperty("rCommerceURL");
        resdexUrl = properties.getProperty("ResdexURL");
        atsLoginUrl = properties.getProperty("atsLoginUrl");
        environment = properties.getProperty("TestorLive");

    }

    public void logout(String... cookieToDelete) {
        try {
            if (cookieToDelete.length == 0) {
                try {
                    generic.navigateToURL(page,logoutUrl);
                    waitForPage();
                } catch (Exception e) {
                    try {
                        deleteAllCookies();
                    } catch (Exception exception) {
                        this.logMessage("Failed to delete cookies due:" + exception.getMessage());
                    }
                    this.logMessage("Failed to load Logout page due to  : " + e.getMessage());
                }
            } else if (cookieToDelete[0].equalsIgnoreCase("logout")) {
                for (String cookie : cookieToDelete) {
                    if (cookie.equalsIgnoreCase("all")) {
                        deleteAllCookies();
                        break;
                    }
                    deleteCookieName(cookie);
                }
                generic.navigateToURL(page,logoutUrl);
                waitForPage();
            } else {
                try {
                    for (String cookie : cookieToDelete) {
                        if (cookie.equalsIgnoreCase("all")) {
                            deleteAllCookies();
                            break;
                        }
                        deleteCookieName(cookie);
                    }
                    page.reload();
                    waitForPage();
                } catch (Exception e) {
                    this.logMessage("Failed to delete cookies due:" + e.getMessage());
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format("Exception occurred due to :  %s", e.getMessage()));
        }
    }


    @SuppressWarnings("unchecked")
    public Object login(LoginFlow loginFlow, String username, String password, Object... additionalInfo) {
        String phoneNumber;
        String companyId;
        String userId;
        switch (loginFlow) {
            case RloginWeb:
                isWeb = true;
                loginFromWeb(rloginWebUrl, username, password);
                break;

            case RloginWebLoginWithoutCheck:
                isWeb = true;
                try {
                    loginWithOutHandling(rloginWebUrl, username, password, false);
                } catch (Exception e) {
                    Assert.fail(e.getMessage());
                }
                break;
            case RloginWithCustomUrl:
                isWeb = true;
                String customUrl = additionalInfo[0].toString();
                loginFromWeb(customUrl, username, password);
                break;
            case RloginByCookieDelete:
                isWeb = true;
                String cookieName = additionalInfo[0].toString();
                try {
                    loginWithOutHandlingByDeletingCookieNamed(rloginWebUrl, username, password, cookieName);
                } catch (Exception e) {
                    Assert.fail(e.getMessage());
                }
                break;

            case RloginOTPLimitBreach:
                isWeb = true;
                loginAndCheckOTPSendLimitBreachRloginWeb(username, password);
                break;

            case RloginOTPVerificationLimitBreach:
                isWeb = true;
                loginAndCheckOTPVerificationLimitBreachRlogin(username, password);
                break;
            case RloginLauncherUser:
                isWeb = true;
                loginWithLauncherPopCheckRlogin(username, password);
                break;
            case RloginWebWithMobileVerificationResendLimitBreach:
                isWeb = true;
                phoneNumber = additionalInfo[0].toString();
                verificationSendLimitBreachRlogin(username, password, phoneNumber);
                break;
            case RloginWebWithOTP:
                isWeb = true;
                companyId = additionalInfo[0].toString();
                userId = additionalInfo[1].toString();
                if (additionalInfo.length > 2) {
                    deleteErCookie = !additionalInfo[2].toString().equalsIgnoreCase("er");
                }
                loginViaOtpOnRLogin(username, password, companyId, userId);
                break;
            case RloginWebWithMobileVerificationVerificationLimitBreach:
                isWeb = true;
                String phoneNumberLimitBreach = additionalInfo[0].toString();
                mobileVerificationVerificationLimitBreach(username, password, phoneNumberLimitBreach);
                break;
            case RloginCaptcha:
                isWeb = true;
                rloginWebCaptcha(username, password);
                break;

            case RloginWebWithMobileVerification:
                isWeb = true;
                isSSO = false;
                String phoneNumberMobileVerification = additionalInfo[0].toString();
                String companyIdMobileVerification = additionalInfo[1].toString();
                String userIdIdMobileVerification = additionalInfo[2].toString();
                return rloginMobileVerification(username, password, phoneNumberMobileVerification, companyIdMobileVerification, userIdIdMobileVerification);

            case RloginWebWithMobileVerificationPWA:
                isWeb = false;
                isSSO = false;
                String phoneNumberMobileVerificationPWA = additionalInfo[0].toString();
                String companyIdMobileVerificationPWA = additionalInfo[1].toString();
                String userIdIdMobileVerificationPWA = additionalInfo[2].toString();
                return rloginMobileVerification(username, password, phoneNumberMobileVerificationPWA, companyIdMobileVerificationPWA, userIdIdMobileVerificationPWA);

            case OnlyEnterUserNameAndPassword:
                isWeb = additionalInfo.length == 0 || additionalInfo[0].toString().equalsIgnoreCase("true");
                onlyEnterUsernameAndPassword(username, password);
                break;

            case RCommWeb:
                isWeb = true;
                isRCommerce = true;
                loginViaRCommercePage(username, password);
                break;
            case RCommWebByProductSelection:
                isWeb = true;
                isRCommerce = true;
                viaProductSelection = true;
                loginViaRCommercePage(username,password);
                break;
            case RloginWebPwa:
                isWeb = false;
                loginOnRloginWithPwa(username, password);
                break;
            case RCommWebPwa:
                isWeb = false;
                isRCommerce = true;
                loginOnRCommWithPwa(username, password);
                break;
            case RLoginSSO:
                isWeb = true;
                isRCommerce = false;
                isSSO = true;
                ssoLoginWithAnotherAccountConsumer =
                        (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginFromWeb(rloginWebUrl, username, password);
                break;
            case RCommSSO:
                isWeb = true;
                isRCommerce = true;
                isSSO = true;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginViaRCommercePage(username, password);
                break;
            case RLoginSSOPWA:
                isWeb = false;
                isRCommerce = false;
                isSSO = true;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginOnRloginWithPwa(username, password);
                break;
            case RCommSSOPWA:
                isWeb = false;
                isRCommerce = true;
                isSSO = true;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginOnRCommWithPwa(username, password);
                break;
            case RLoginSSOPasswordFirst:
                isWeb = true;
                isRCommerce = false;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginFromWeb(rloginWebUrl, username, password, true);
                break;
            case RCommSSOPasswordFirst:
                isWeb = true;
                isRCommerce = true;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginViaRCommercePage(username, password, true);
                break;
            case RLoginSSOPWAPasswordFirst:
                isWeb = false;
                isRCommerce = false;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginOnRloginWithPwa(username, password, true);
                break;
            case RCommSSOPWAPasswordFirst:
                isWeb = false;
                isRCommerce = true;
                ssoLoginWithAnotherAccountConsumer = (additionalInfo.length != 0 && additionalInfo[0] instanceof Consumer) ? (Consumer<Void>) additionalInfo[0] : null;
                loginOnRCommWithPwa(username, password, true);
                break;
            case RloginPasswordExpired:
                isWeb = true;
                isRCommerce = false;
                loginToCheckExpiredPassword(username, password);
                break;
            case MobileVerificationVerificationLimitBreachWeb:
                isWeb = true;
                isSSO = true;
                if (additionalInfo.length == 0) {
                    Assert.fail(AssertErrorMessages.PHONE_NUMBER_NOT_PASSED_IN_PARAMETER.getValue());
                }
                phoneNumber = additionalInfo[0].toString();
                mobileVerificationVerificationLimitBreach(username, password, phoneNumber);
                break;
            case MobileVerificationVerificationLimitBreachPWA:
                isWeb = false;
                isSSO = true;
                if (additionalInfo.length == 0) Assert.fail(AssertErrorMessages.PHONE_NUMBER_NOT_PASSED_IN_PARAMETER.getValue());
                phoneNumber = additionalInfo[0].toString();
                mobileVerificationVerificationLimitBreach(username, password, phoneNumber);
                break;
            case MobileVerificationResendLimitBreachWeb:
                isWeb = true;
                isSSO = true;
                if (additionalInfo.length == 0) Assert.fail(AssertErrorMessages.PHONE_NUMBER_NOT_PASSED_IN_PARAMETER.getValue());
                phoneNumber = additionalInfo[0].toString();
                verificationSendLimitBreachRlogin(username, password, phoneNumber);
                break;
            case MobileVerificationResendLimitBreachPWA:
                isWeb = false;
                isSSO = true;
                if (additionalInfo.length == 0) Assert.fail(AssertErrorMessages.PHONE_NUMBER_NOT_PASSED_IN_PARAMETER.getValue());
                phoneNumber = additionalInfo[0].toString();
                verificationSendLimitBreachRlogin(username, password, phoneNumber);
                break;
            case PartialRegistrationErrorWeb:
                isWeb = true;
                if (additionalInfo.length != 3) {
                    Assert.fail("Please pass phoneNumber,CompanyId & UserId in additional info");
                }
                phoneNumber = additionalInfo[0].toString();
                companyId = additionalInfo[1].toString();
                userId = additionalInfo[2].toString();
                return checkForPartialRegistrationError(phoneNumber, companyId, userId);
            case PartialRegistrationErrorPWA:
                isWeb = false;
                if (additionalInfo.length != 3) {
                    Assert.fail("Please pass phoneNumber,CompanyId & UserId in additional info");
                }
                phoneNumber = additionalInfo[0].toString();
                companyId = additionalInfo[0].toString();
                userId = additionalInfo[0].toString();
                return checkForPartialRegistrationError(phoneNumber, companyId, userId);
            case ATSNormalLogin:
            case ATSLauncherOptionalUser:
            case ATSLauncherMandatoryUser:
                loginWithAtsLogin(username,password,true,false);
                break;
            case ATSNormalLoginPasswordExpired:
                loginWithAtsLogin(username,password,false,true);
                break;
            case ATSOTPLogin:
                if(additionalInfo.length != 2){
                    Assert.fail(AssertErrorMessages.PASS_COMPANY_ID_USER_ID_IN_PARAMETERS_ERROR.getValue());
                }
                companyId = additionalInfo[0].toString();
                userId = additionalInfo[1].toString();
                loginWithOtpOnAtsLogin(username,password,companyId,userId);
                break;
            case ATSOTPSendLimitBreach:
                atsSendLimitBreach(username,password);
                break;
            case ATSOTPVerificationLimitBreach:
                atsVerificationLimitBreach(username,password);
                break;
            case ATSUserLevelBlocked:
                atsBlockedUser(username,password,true);
                break;
            case ATSCompanyLevelBlocked:
                atsBlockedUser(username,password,false);
                break;
            case ATSIncorrectPassword:
                checkForInCorrectPasswordError(username,password);
                break;
            case RloginIncorrectPassword:
                isWeb = true;
                loginWithOutHandling(rloginWebUrl,username,password,false);
                return getErrorMessageIfShownOnLoginForm();
            default:
                Assert.fail("Enter valid LoginFlow as 1st function argument");
        }
        return true;
    }
    private void checkForInCorrectPasswordError(String username,String password){
        loginWithAtsLogin(username,password,false,false);
        page = page.context().pages().get(1);
        waitForPage();
        boolean isIncorrectPasswordIsShown = getErrorMessageForAtsLogin().equals(UIErrors.INCORRECT_PASSWORD_ERROR.getValue());
        assertTrue(isIncorrectPasswordIsShown, AssertErrorMessages.INCORRECT_PASSWORD_ERROR_NOT_SHOWN.getValue());
        page = page.context().pages().get(0);
        assertFalse(checkIfLoggedIn()
                ,String.format(AssertErrorMessages.LOGGED_IN_ERROR.getValue(),LoginPageName.ATSLogin.getName()));
    }
    private void atsBlockedUser(String username,String password,boolean isUserLevelBlocked){
        loginWithAtsLogin(username,password,false,false);
        page = page.context().pages().get(1);
        waitForPage();
        if(isUserLevelBlocked){

            boolean isUserLevelBlockedErrorShown = getErrorMessageForAtsLogin().equals(UIErrors.USER_LEVEL_BLOCKER_ERROR.getValue());
            assertTrue(isUserLevelBlockedErrorShown, AssertErrorMessages.USER_LEVEL_BLOCKER_ERROR_NOT_SHOWN.getValue());
        }else{
            boolean isCompanyLevelBlockedErrorShown = getErrorMessageForAtsLogin().equals(UIErrors.COMPANY_LEVEL_BLOCKER_ERROR.getValue());
            assertTrue(isCompanyLevelBlockedErrorShown, AssertErrorMessages.COMPANY_LEVEL_BLOCKER_ERROR_NOT_SHOWN.getValue());
        }

        page = page.context().pages().get(0);
        assertFalse(checkIfLoggedIn()
                ,String.format(AssertErrorMessages.LOGGED_IN_ERROR.getValue(),LoginPageName.ATSLogin.getName()));

    }
    private void atsVerificationLimitBreach(String username,String password){
        loginWithAtsLogin(username,password,false,false);
        try{
            waitForPage();
            page = page.context().pages().get(1);
            page.waitForCondition(()->generic.isVisible(page,loginOTPLightBoxAts));
            String otp = invalidOTPSample;
            page.fill(loginOTPLightBoxAts,otp);
            for(int tryCount = 1; tryCount<=otpVerificationLimit; tryCount++){
                page.click(otpVerifyOTPButtonAts);
                assertTrue(generic.isVisible(page,incorrectOTPATS),String.format(AssertErrorMessages.INCORRECT_OTP_ERROR_NOT_SHOWN.getValue(),tryCount));
            }
            page.click(otpVerifyOTPButtonAts);
            assertTrue(generic.isVisible(page,otpVerificationLimitBreachMessageAts),String.format(AssertErrorMessages.RESEND_VERIFICATION_BREACH_ERROR_NOT_SHOWN.getValue(),otpResendLimit));
        }catch (Exception e){
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }

    }
    private void atsSendLimitBreach(String username,String password){
        loginWithAtsLogin(username,password,false,false);
        try{
            waitForPage();
            page = page.context().pages().get(1);
            page.waitForCondition(()->generic.isVisible(page,loginOTPLightBoxAts));
            for(int tryCount = 1; tryCount<=otpResendLimit-1; tryCount++){
                page.click(otpResendButtonAts);
                assertTrue(generic.isVisible(page,otpResendSuccessMessageAts),String.format(AssertErrorMessages.OTP_SEND_SUCCESS_MESSAGE_NOT_SHOWN_ERROR.getValue(),tryCount));
                page.waitForCondition(()->generic.isVisible(page,otpResendButtonAts));
            }
            page.click(otpResendButtonAts);
            assertTrue(generic.isVisible(page,loginOTPResendLimitBreachMessageAts),String.format(AssertErrorMessages.RESEND_LIMIT_BREACH_ERROR_NOT_SHOWN.getValue(),otpResendLimit));
        }catch (Exception e){
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }

    }


    private void loginWithOtpOnAtsLogin(String username,String password,String companyId,String userId){
        loginWithAtsLogin(username,password,false,false);
        try{
            waitForPage();
            page = page.context().pages().get(1);
            page.waitForCondition(()->generic.isVisible(page,loginOTPLightBoxAts));
            String otp = naukriReadOTP.fetchMobileOTPForRecruiterForRloginOnEmail(companyId,userId);
            page.fill(loginOTPLightBoxAts,otp);
            page.click(otpVerifyOTPButtonAts);
            page.waitForCondition(()->generic.isVisible(page,atsLoginConfirmButton));
            page.click(atsLoginConfirmButton);
            page = page.context().pages().get(0);
            page.waitForCondition(()->page.context().pages().size() == 1 || page.context().pages().get(1).isClosed(),waitForConditionOptions);
            assertTrue(checkIfLoggedIn(),String.format(AssertErrorMessages.NOT_LOGGED_IN_ERROR.getValue(), LoginPageName.ATSLogin.getName()));

        }catch (Exception e){
            Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }
    }

    private void loginWithAtsLogin(String username,String password,boolean checkIfUserLoggedIn,boolean checkIfPasswordExpired){
        generic.navigateToURL(page,atsLoginUrl);
        waitForPage();
        page.click(linkYourAccountAtsLoginButton);
        waitForPage();
        page = page.context().pages().get(1);
        page.waitForCondition(()->generic.isVisible(page,webUsernameXpath)
                ,waitForConditionOptions);
        page.fill(atsUsernameXpath,username);
        page.fill(atsPasswordXpath,password);
        page.click(loginButtonAts);
        waitForPage();
        if(generic.isVisible(page,atsLoginConfirmButton)){
            page.click(atsLoginConfirmButton);
        }
        page = page.context().pages().get(0);
        if(checkIfUserLoggedIn){
            page.waitForCondition(()->page.context().pages().size() == 1 || page.context().pages().get(1).isClosed(),waitForConditionOptions);
        }

        if(checkIfUserLoggedIn){
            assertTrue(checkIfLoggedIn(),String.format(AssertErrorMessages.NOT_LOGGED_IN_ERROR.getValue(), LoginPageName.ATSLogin.getName()));
        }else if(checkIfPasswordExpired){
            page = page.context().pages().get(1);
            waitForPage();
            assertTrue(generic.isVisible(page,passwordExpiredMessageAts),String.format(AssertErrorMessages.PASSWORD_EXPIRED_MESSAGE_NOT_SHOWN_ERROR.getValue(), LoginPageName.ATSLogin.getName()));
            page = page.context().pages().get(0);
            assertFalse(checkIfLoggedIn(),String.format(AssertErrorMessages.LOGGED_IN_ERROR.getValue(),LoginPageName.ATSLogin.getName()));
        }

    }

    private void loginToCheckExpiredPassword(String username, String password) {
        try {
            loginWithOutHandling(rloginWebUrl, username, password, false);
            waitForPage();
            String xpathForPasswordExpiry
                    = isWeb ? passwordExpiredMessageWeb : passwordExpiredMessagePWA;
            assertTrue(generic.isVisible(page,xpathForPasswordExpiry), "Password expired error is not shown to the user");
        } catch (Exception e) {
            LOGGER.info("Failed due to reason: " + e.getMessage());
            Assert.fail(e.getMessage());
        }
    }

    private void loginOnRCommWithPwa(String username, String password, boolean... passwordFirst) {
        clickOnLoginViaEmailViaRCommerce();
        try {
            if (passwordFirst.length != 0) {
                loginWithOutHandling(rCommerceWebLoginUrl, username, password, true, true);
            } else {
                loginWithOutHandling(rCommerceWebLoginUrl, username, password, true);
            }

        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }

    }

    private void loginOnRloginWithPwa(String username, String password, boolean... passwordFirst) {
        clickOnLoginRegisterButtonLogin();
        try {
            if (passwordFirst.length != 0 && passwordFirst[0]) {
                loginWithOutHandling(rloginWebUrl, username, password, true, true);
            } else {
                loginWithOutHandling(rloginWebUrl, username, password, true);
            }

        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    private void selectParticularSKUAndNavigateToLoginPage(){
        oneClickPurchaseJourney.buyAnySKU(!isWeb);
    }
    private void loginViaRCommercePage(String username, String password, boolean... passwordFirst) {
        if(viaProductSelection){
            selectParticularSKUAndNavigateToLoginPage();
        }
        waitForPage();
        clickOnLoginViaEmailViaRCommerce();
        try {
            if (passwordFirst.length != 0) {
                loginWithOutHandling(rCommerceWebUrl, username, password, false, passwordFirst[0]);
            } else {
                loginWithOutHandling(rCommerceWebUrl, username, password, false);
            }
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    private void onlyEnterUsernameAndPassword(String username, String password) {
        try {
            enterUserNamePasswordAndClickSubmit(username, password);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    private boolean rloginMobileVerification(String username, String password, String phoneNumber, String companyId, String userId) {
        String mobileVerificationPhoneNumberInputBox = isWeb ? mobileVerificationPhoneNumberInputWeb : mobileVerificationPhoneNumberInputPwa;
        String mobileVerificationSendVerificationButton = isWeb ? mobileVerificationSendVerificationButtonWeb : mobileVerificationSendVerificationButtonPwa;
        String mobileVerificationOTPScreenIdentifier = isWeb ? mobileVerificationOTPScreenIdentifierWeb : mobileVerificationOTPScreenIdentifierPwa;
        String mobileVerificationOTPField = isWeb ? mobileVerificationOTPFieldWeb : mobileVerificationOTPFieldPWA;
        String mobileVerificationOtpVerifyOTPButton = isWeb ? mobileVerificationOtpVerifyOTPButtonWeb : mobileVerificationOtpVerifyOTPButtonPwa;

        try {
            loginWithOutHandling(rloginWebUrl, username, password, false);
            if (checkIfMobileVerificationLightBoxIsShown()) {
                page.locator(mobileVerificationPhoneNumberInputBox).fill(phoneNumber);
                page.click(mobileVerificationSendVerificationButton);
                String otp = naukriReadOTP.fetchMobileOTPForRecruiterForMobileVerification(companyId, userId);
                if (!page.locator(mobileVerificationOTPScreenIdentifier).isVisible()) return false;
                for (int idx = 0; idx <= 5; idx++) {
                    page.locator(String.format(mobileVerificationOTPField, idx)).fill(String.valueOf(otp.charAt(idx)));
                }
                page.click(mobileVerificationOtpVerifyOTPButton);
                waitForPage();
                return checkIfLoggedIn(rloginWebUrl);
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }


    private boolean checkForPartialRegistrationError(String phoneNumber, String companyId, String userId) {
        String mobileVerificationPhoneNumberInputBox = isWeb ? mobileVerificationPhoneNumberInputWeb : mobileVerificationPhoneNumberInputPwa;
        String mobileVerificationSendVerificationButton = isWeb ? mobileVerificationSendVerificationButtonWeb : mobileVerificationSendVerificationButtonPwa;
        String mobileVerificationOTPScreenIdentifier = isWeb ? mobileVerificationOTPScreenIdentifierWeb : mobileVerificationOTPScreenIdentifierPwa;
        String mobileVerificationOTPField = isWeb ? mobileVerificationOTPFieldWeb : mobileVerificationOTPFieldPWA;
        String mobileVerificationOtpVerifyOTPButton = isWeb ? mobileVerificationOtpVerifyOTPButtonWeb : mobileVerificationOtpVerifyOTPButtonPwa;

        try {
            if (checkIfMobileVerificationLightBoxIsShown()) {
                page.locator(mobileVerificationPhoneNumberInputBox).fill(phoneNumber);
                page.click(mobileVerificationSendVerificationButton);
                String otp = naukriReadOTP.fetchMobileOTPForRecruiterForMobileVerification(companyId, userId);
                if (!page.locator(mobileVerificationOTPScreenIdentifier).isVisible()) return false;
                for (int idx = 0; idx <= 5; idx++) {
                    page.locator(String.format(mobileVerificationOTPField, idx)).fill(String.valueOf(otp.charAt(idx)));
                }
                page.click(mobileVerificationOtpVerifyOTPButton);
                waitForPage();
                return generic.isVisible(page,isWeb ? partialRegistrationErrorWeb : partialRegistrationErrorPWA);
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    private void rloginWebCaptcha(String username, String password) {
        String xpathForCaptcha = "";
        try {
            loginWithOutHandling(rloginWebUrl, username, password, false);
            loginWithOutHandling(rloginWebUrl, username, password, false);
            loginWithOutHandling(rloginWebUrl, username, password, false);
            loginWithOutHandling(rloginWebUrl, username, password, false);

        } catch (Exception e) {
            Assert.fail("Failed due to :" + e.getMessage());
        }
    }

    private void mobileVerificationVerificationLimitBreach(String username, String password, String phoneNumber) {
        try {
            waitForPage();
            String mobileVerificationPhoneNumberInputBox = isWeb ? mobileVerificationPhoneNumberInputWeb : mobileVerificationPhoneNumberInputPwa;
            String mobileVerificationSendVerificationButton = isWeb ? mobileVerificationSendVerificationButtonWeb : mobileVerificationSendVerificationButtonPwa;
            String mobileVerificationOTPScreenIdentifier = isWeb ? mobileVerificationOTPScreenIdentifierWeb : mobileVerificationOTPScreenIdentifierPwa;
            String mobileVerificationOTPField = isWeb ? mobileVerificationOTPFieldWeb : mobileVerificationOTPFieldPWA;
            String mobileVerificationIncorrectOTP = isWeb ? mobileVerificationIncorrectOTPWeb : mobileVerificationIncorrectOTPPWA;
            String mobileVerificationOtpVerifyOTPButton = isWeb ? mobileVerificationOtpVerifyOTPButtonWeb : mobileVerificationOtpVerifyOTPButtonPwa;
            String mobileVerificationOTPVerificationLimitBreach = isWeb ? mobileVerificationOTPVerificationLimitBreachWeb : mobileVerificationOTPVerificationLimitBreachPwa;
            if (!isSSO) {
                loginWithOutHandling(rloginWebUrl, username, password, false);
                waitForPage();
            }

            assertTrue(checkIfMobileVerificationLightBoxIsShown(), "Mobile verification Lightbox is not visible");
            page.fill(mobileVerificationPhoneNumberInputBox, phoneNumber);
            page.click(mobileVerificationSendVerificationButton);
            assertTrue(generic.isVisible(page,mobileVerificationOTPScreenIdentifier), "Otp screen for mobile verification LB not visible!");
            for (int idx = 0; idx <= 5; idx++) {
                page.fill(String.format(mobileVerificationOTPField, idx), "0");
            }
            for (int retry = 1; retry <= 10; retry++) {
                page.click(mobileVerificationOtpVerifyOTPButton);
                GoToSleep(maxWaitTime / 2);
                assertTrue(generic.isVisible(page,mobileVerificationIncorrectOTP), "invalid OTP msg not visible!");
            }
            page.click(mobileVerificationOtpVerifyOTPButton);
            waitForPage();
            assertTrue(generic.isVisible(page,mobileVerificationOTPVerificationLimitBreach)
                    , "Mobile verification verification limit breach error not shown");
        } catch (Exception e) {
            Assert.fail("Failed due to : " + e.getMessage());
        }
    }

    public boolean checkIfMobileVerificationLightBoxIsShown() {
        String mobileVerificationLightBoxIdentifier = isWeb ? mobVerificationLightBoxIdentifierWeb : mobVerificationLightBoxIdentifierPWA;
        return generic.isVisible(page,mobileVerificationLightBoxIdentifier);
    }

    private void loginViaOtpOnRLogin(String username, String password, String companyId, String userId) {
        try {
            String loginOTPLightBox = isWeb ? loginOTPLightBoxWeb : loginOTPLightBoxPwa;
            String verifyOtpButton = isWeb ? otpVerifyOTPButtonWeb : otpVerifyOTPButtonPwa;

            loginWithOutHandling(rloginWebUrl, username, password, false);
            assertTrue(checkIfOTPScreenIsShown(), "otp light box is not shown");
            String otp = naukriReadOTP.fetchMobileOTPForRecruiterForRlogin(companyId, userId);
            page.fill(loginOTPLightBox, otp);
            page.click(verifyOtpButton);
            waitForPage();
            assertTrue(checkIfLoggedIn(rloginWebUrl), "Not Logged in with otp user");

        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    private void GoToSleep(int timeLimit) {
        try {
            Thread.sleep(timeLimit);
        } catch (InterruptedException e) {
            UrlProviderPage.printReasonForFailureTestcase(e);
            Thread.currentThread().interrupt();
        }

    }

    private void verificationSendLimitBreachRlogin(String username, String password, String phoneNumber) {
        try {
            String mobileVerificationPhoneNumberInputBox = isWeb ? mobileVerificationPhoneNumberInputWeb : mobileVerificationPhoneNumberInputPwa;
            String mobileVerificationSendVerificationButton = isWeb ? mobileVerificationSendVerificationButtonWeb : mobileVerificationSendVerificationButtonPwa;
            String mobileVerificationOTPScreenIdentifier = isWeb ? mobileVerificationOTPScreenIdentifierWeb : mobileVerificationOTPScreenIdentifierPwa;
            String mobileVerificationOTPScreenResendOTP = isWeb ? mobileVerificationOTPScreenResendOTPWeb : mobileVerificationOTPScreenResendOTPPWA;
            String mobileVerificationOTPendMessage = isWeb ? mobileVerificationOTPSendMessageWeb : mobileVerificationOTPSendMessagePWA;
            String mobileVerificationOTPResendLimitBreach = isWeb ? mobileVerificationOTPResendLimitBreachWeb : mobileVerificationOTPResendLimitBreachPwa;
            if (!isSSO) {
                loginWithOutHandling(rloginWebUrl, username, password, false);
            }
            assertTrue(checkIfMobileVerificationLightBoxIsShown(), "Mobile verification Light box is not shown");
            page.fill(mobileVerificationPhoneNumberInputBox, phoneNumber);
            page.click(mobileVerificationSendVerificationButton);
            waitForPage();
            assertTrue(generic.isVisible(page,mobileVerificationOTPScreenIdentifier), "OTP Screen is not shown on mobile verification light box");
            for (int retry = 1; retry <= 4; retry++) {
                page.click(mobileVerificationOTPScreenResendOTP);
                assertTrue(generic.isVisible(page,mobileVerificationOTPendMessage));
                assertFalse(generic.isVisible(page,mobileVerificationOTPScreenResendOTP));
                GoToSleep(mobileVerificationResdexTime);// next otp can be sent after 30 secs.
            }
            page.click(mobileVerificationOTPScreenResendOTP);
            waitForPage();
            assertTrue(generic.isVisible(page,mobileVerificationOTPResendLimitBreach)
                    , "Mobile verification OTP Resend Limit breach");
        } catch (Exception e) {
            Assert.fail("Failed due to : " + e.getMessage());
        }
    }

    private void loginWithLauncherPopCheckRlogin(String username, String password) {
        String naukriLauncherPopUpXpath = isWeb ? naukriLauncherWeb : naukriLauncherPwa;
        try {
            loginWithOutHandling(rloginWebUrl, username, password, false);
            assertTrue(generic.isVisible(page,naukriLauncherPopUpXpath)
                    , "Download Launcher Modal is not shown on " + (isWeb ? "Web" : "Pwa"));
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }

    }

    public boolean checkIfOTPScreenIsShown() {
        String loginOTPLightBox = isWeb ? loginOTPLightBoxWeb : loginOTPLightBoxPwa;
        return generic.isVisible(page,loginOTPLightBox);

    }

    private void loginAndCheckOTPSendLimitBreachRloginWeb(String username, String password) {
        try {
            String resendOtpButton = isWeb ? otpResendButtonWeb : otpResendButtonPwa;
            String resendOTPSuccessMessage = isWeb ? otpResendSuccessMessageWeb : otpResendSuccessMessagePwa;
            String limitBreachError = isWeb ? loginOTPResendLimitBreachMessageWeb : loginOTPResendLimitBreachMessagePwa;
            loginWithOutHandling(rloginWebUrl, username, password, false);
            boolean isPass;
            if (!checkIfOTPScreenIsShown()) {
                if (!generic.isVisible(page,limitBreachError)) {
                    Assert.fail("Login OTP Lightbox is not visible");
                } else {
                    Assert.fail("OTP Limit send limit is exceeded");
                    return;
                }
            }
            for (int retry = 0; retry <= 4; retry++) {
                page.click(resendOtpButton);
                assertTrue(generic.isVisible(page,resendOTPSuccessMessage)
                        , "otp resend not successful.");
            }
            page.click(resendOtpButton);
            isPass = generic.isVisible(page,limitBreachError);
            assertTrue(isPass, "Limit breach error not shown for OTP where is web is:" + isWeb);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    private void loginAndCheckOTPVerificationLimitBreachRlogin(String username, String password) {
        try {
            String loginOTPLightBox = isWeb ? loginOTPLightBoxWeb : loginOTPLightBoxPwa;
            String verifyOtpButton = isWeb ? otpVerifyOTPButtonWeb : otpVerifyOTPButtonPwa;
            String invalidOTPErrorMessage = isWeb ? incorrectOTPWeb : incorrectOTPPWa;
            String otpVerificationLimitMessage = isWeb ? otpVerificationLimitBreachMessageWeb : otpVerificationLimitBreachMessagePwa;
            loginWithOutHandling(rloginWebUrl, username, password, false);
            boolean isVerificationBreachErrorShown;

            assertTrue(generic.isVisible(page,loginOTPLightBox), "Login OTP Light Box is not shown");
            page.fill(loginOTPLightBox, invalidOTPSample);
            for (int retryCount = 1; retryCount <= 10; retryCount++) {
                page.click(verifyOtpButton);
                assertTrue(generic.isVisible(page,invalidOTPErrorMessage)
                        , "Invalid otp error message not correct.");
                GoToSleep(3500);
            }
            page.click(verifyOtpButton);
            GoToSleep(maxWaitTime);
            isVerificationBreachErrorShown = generic.isVisible(page,otpVerificationLimitMessage);
            assertTrue(isVerificationBreachErrorShown, "Verification Limit Message Not Shown");

        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    private void loginFromWeb(String url, String username, String password, boolean... passwordFirst) {
        try {
            if (passwordFirst.length != 0) {
                loginWithOutHandling(url, username, password, true, passwordFirst[0]);
                return;
            } else {
                loginWithOutHandling(url, username, password, true);
            }

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
            this.logMessage(AssertErrorMessages.NOT_ABLE_TO_LOGIN_EXCEPTION.getValue()
                    + username + "\n  password: " + password + "\n with error:"
                    + e.getMessage() + "\n and stack trace" + Arrays.toString(e.getStackTrace()));
            try {
                loginWithOutHandling(url, username, password, true);
            } catch (Exception exception) {
                UrlProviderPage.printReasonForFailure(exception);
                Assert.fail(AssertErrorMessages.NOT_ABLE_TO_LOGIN_EXCEPTION.getValue()
                        + username + "\n  password: " + password + "\n  with error:"
                        + exception.getMessage() + "\n and stack trace" + Arrays.toString(exception.getStackTrace()));
            }

        }
        escapeAllPopUp();
    }


    //****************** utility functions here *************************/


    //*********************** Public ************************/
    public void waitForPage() {
        page.waitForTimeout(minWaitTime);
        page.waitForLoadState(LoadState.LOAD, waitForLoadStateOptions);
    }

    public String getCompanyIdForUserName() {
        String companyId = null;
        try {
            companyId = page.evaluate("baseGnbData.companyId").toString();
        } catch (Exception e) {
            UrlProviderPage.printReasonForFailureTestcase(e);
        }
        if (companyId == null) {
            waitForPage();
            try {
                companyId = page.evaluate("baseGnbData.companyId").toString();
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, String.format("Exception occurred due to : %s ", e.getMessage()));
            }
        }
        return companyId == null ? null : ":" + companyId;
    }

    public String getUserId() {
        String userId = null;
        try {
            userId = (String) page.evaluate("baseGnbData.userId");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format("Exception occurred due to : %s", e.getMessage()));
        }
        if (userId == null) {
            waitForPage();
            try {
                userId = page.evaluate("baseGnbData.userId").toString();
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, String.format("Exception occurred due to : %s", e.getMessage()));
            }
        }
        return userId == null ? null : ":" + userId;
    }

    public boolean checkIfLoggedIn() {
        generic.navigateToURL(page,rloginWebUrl);
        waitForPage();
        boolean isLoggedIn = true;
        String companyId;
        String userId = "";
        try {
            companyId = getCompanyIdForUserName();
            if (companyId == null) companyId = getCompanyIdForUserName();
            if (companyId == null) userId = getUserId();
            if (userId == null) userId = getUserId();
            if (userId == null) isLoggedIn = false;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }
        return isLoggedIn;
    }


    public boolean checkIfLoggedIn(String url) {
        waitForPage();
        String currentUrl = page.url();
        // this condition is added to stop un-necessary page reload , and added delay
        if (!(currentUrl.equalsIgnoreCase(rloginWebUrl)
                || currentUrl.equalsIgnoreCase(erRloginWebUrl))) {
            generic.navigateToURL(page,url);
            waitForPage();
        }
        boolean isLoggedIn = true;
        String companyId;
        String userId = "";
        try {
            companyId = getCompanyIdForUserName();
            if (companyId == null) companyId = getCompanyIdForUserName();
            if (companyId == null) userId = getUserId();
            if (userId == null) userId = getUserId();
            if (userId == null) isLoggedIn = false;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }
        return isLoggedIn;
    }

    public void escapeAllPopUp() {
        try {
            page.keyboard().press("Escape");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }
    }


    private String getErrorMessageForAtsLogin(){
        if (generic.isVisible(page,errorATS)){
            return page.locator(errorATS).innerText();
        }
        return "";
    }
    public String getErrorMessageIfShownOnLoginForm() {
        String xpathForError = isWeb ? errorWeb : errorOnPwa;
        try {
            if (generic.isVisible(page,xpathForError)) {
                String errorMessageOnLoginPage = page.locator(xpathForError).textContent();
                waitForPage();
                return errorMessageOnLoginPage;
            }
        } catch (Exception e) {
            LOGGER.info("Failed to read login error message");
        }
        return "";
    }


    /************************** Private ********************************/

    private void loginWithOutHandling(String url, String username, String password, boolean checkForError, boolean... additionalBooleanChecks) throws NoSuchElementException,NotFoundException {
        if (!isRCommerce && deleteErCookie && !isSSO) {
            deleteCookieName("ER");
            generic.navigateToURL(page,url);
            generic.navigateToURL(page,url);
            generic.navigateToURL(page,url);
            waitForPage();
        }
        if (additionalBooleanChecks.length == 1) {
            enterPasswordAndUsernameClickSubmit(username, password);
            return;
        }
        enterUserNamePasswordAndClickSubmit(username, password);
        if (isSSO) {
            return;
        }
        if (!isWeb) {
            if (!checkForError) return;
            if (isRCommerce) {
                if (!checkIfLoggedInRCommerce()) {
                    throw new NotFoundException("Not logged in via RComm for username: "
                            + username + "\n password: " + password);
                }
            } else {
                if (!checkIfLoggedIn(url)) {
                    throw new NoSuchElementException(AssertErrorMessages.NOT_ABLE_TO_LOGIN_EXCEPTION.getValue()
                            + username + "\n password: " + password);
                }
            }
        } else {
            if (!checkForError) return;
            if (isRCommerce) {
                if (!checkIfLoggedInRCommerce()) {
                    throw new NotFoundException("Not logged in via RComm for username: "
                            + username + "\npassword: " + password);
                }
            } else {
                String errorMessage = getErrorMessageIfShownOnLoginForm();
                if (!errorMessage.isEmpty()) throw new NotFoundException(errorMessage);
                if (!checkIfLoggedIn(url)) {
                    throw new NoSuchElementException(AssertErrorMessages.NOT_ABLE_TO_LOGIN_EXCEPTION.getValue()
                            + username + "\npassword: " + password);
                }
                escapeAllPopUp();
            }
        }
    }

    public boolean checkIfLoggedInRCommerce() {
        String companyId = "";
        try {
            companyId = page.evaluate("companyId").toString();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
        }
        return companyId != null && !companyId.isEmpty() && !companyId.equals("null");

    }

    private void loginWithOutHandlingByDeletingCookieNamed(String url, String username, String password, String cookieName) throws NoSuchElementException,NotFoundException {
        generic.navigateToURL(page,url);
        waitForPage();
        deleteCookieName(cookieName);
        enterUserNamePasswordAndClickSubmit(username, password);
    }


    public void clickOnLoginViaEmailViaRCommerce() {
        String loginViaEmailOnRCommerce = isWeb ? loginViaEmailOnRCommerceWeb : loginViaEmailOnRCommercePwa;
        if (generic.isVisible(page,loginViaEmailOnRCommerce)) {
            page.click(loginViaEmailOnRCommerce);
        }
    }

    void enterPasswordAndUsernameClickSubmit(String username, String password) throws NoSuchElementException,NotFoundException {
        String usernameXpath = isWeb ? webUsernameXpath : pwaUsernameXpath;
        String passwordXpath = isWeb ? webPasswordXpath : pwaPasswordXpath;
        String loginButtonXpath = isWeb ? loginButtonWeb : loginButtonPwa;
        waitForPage();
        if (isWeb) {
            if (isRCommerce) {
                clickOnLoginViaEmailViaRCommerce();
            } else {
                try {
                    if (generic.isVisible(page,loginRegisterButton)) {
                        page.click(loginRegisterButton);
                    }
                } catch (Exception e) {
                    throw new NotFoundException("Failed to click on login Register button due to:" + e.getMessage());
                }
            }
        } else {
            if (isRCommerce) {
                clickOnLoginViaEmailViaRCommerce();
            } else {
                if (generic.isVisible(page,pwaRloginLoginButton)) {
                    page.click(pwaRloginLoginButton);
                }
            }
        }
        if (ssoLoginWithAnotherAccountConsumer != null) {
            ssoLoginWithAnotherAccountConsumer.accept(null);
        }
        if (!generic.isVisible(page,usernameXpath)) {
            throw new NotFoundException("Username field is not shown on the login form");
        }
        page.fill(passwordXpath, password);
        page.fill(usernameXpath, username);
        if (isSSO) {
            page.keyboard().press("Tab");
            return;
        }
        page.click(loginButtonXpath);
        waitForPage();
    }


    void enterUserNamePasswordAndClickSubmit(String username, String password) throws NoSuchElementException {
        String usernameXpath = isWeb ? webUsernameXpath : pwaUsernameXpath;
        String passwordXpath = isWeb ? webPasswordXpath : pwaPasswordXpath;
        String loginButtonXpath = isWeb ? loginButtonWeb : loginButtonPwa;
        waitForPage();

        if (isWeb) {
            if (isRCommerce) {
                clickOnLoginViaEmailViaRCommerce();
            } else {
                try {
                    if (generic.isVisible(page,loginRegisterButton)) {
                        page.click(loginRegisterButton);
                    }
                } catch (Exception e) {
                    throw new NoSuchElementException("Failed to click on login Register button due to:" + e.getMessage());
                }
            }
        } else {
            if (isRCommerce) {
                clickOnLoginViaEmailViaRCommerce();
            } else {
                if (generic.isVisible(page,pwaRloginLoginButton)) {
                    page.click(pwaRloginLoginButton);
                }
            }
        }
        if (ssoLoginWithAnotherAccountConsumer != null) {
            ssoLoginWithAnotherAccountConsumer.accept(null);
        }
        if (!generic.isVisible(page,usernameXpath)) {
            throw new NoSuchElementException("Username field is not shown on the login form");
        }
        page.fill(usernameXpath, username);
        if (isSSO) {
            page.keyboard().press("Tab");
            return;
        }
        page.fill(passwordXpath, password);
        page.click(loginButtonXpath);
        waitForPage();
    }


    public void deleteCookieName(String name) {
        try {
            List<Cookie> cookies = page.context().cookies();
            List<Cookie> updatedCookie = new ArrayList<>();
            page.context().clearCookies();
            for (Cookie cookie : cookies) {
                if (cookie.name.equalsIgnoreCase(name)) {
                    continue;
                }
                updatedCookie.add(cookie);
            }
            page.context().addCookies(updatedCookie);
        } catch (Exception e) {
            this.logMessage(e.getMessage());
        }
    }

    void deleteAllCookies() {
        try {
            page.context().clearCookies();
        } catch (Exception e) {
            this.logMessage(e.getMessage());
        }
    }

    void logMessage(String message) {
        LOGGER.info(message);
    }


    boolean mobileVerificationAfterCredentials(String companyID, String userID, String phoneNumber) throws Exception {
        String mobileVerificationPhoneNumberInputBox = isWeb ? mobileVerificationPhoneNumberInputWeb : mobileVerificationPhoneNumberInputPwa;
        String mobileVerificationSendVerificationButton = isWeb ? mobileVerificationSendVerificationButtonWeb : mobileVerificationSendVerificationButtonPwa;
        String mobileVerificationOTPScreenIdentifier = isWeb ? mobileVerificationOTPScreenIdentifierWeb : mobileVerificationOTPScreenIdentifierPwa;
        String mobileVerificationOTPField = isWeb ? mobileVerificationOTPFieldWeb : mobileVerificationOTPFieldPWA;
        String mobileVerificationOtpVerifyOTPButton = isWeb ? mobileVerificationOtpVerifyOTPButtonWeb : mobileVerificationOtpVerifyOTPButtonPwa;
        waitForPage();
        if (checkIfMobileVerificationLightBoxIsShown()) {
            page.fill(mobileVerificationPhoneNumberInputBox, phoneNumber);
            page.click(mobileVerificationSendVerificationButton);
            String otp = naukriReadOTP.fetchMobileOTPForRecruiterForMobileVerification(companyID, userID);
            assertTrue(generic.isVisible(page,mobileVerificationOTPScreenIdentifier)
                    , "Otp screen for mobile verification Light box not visible!");
            for (int idx = 0; idx <= 5; idx++) {
                page.fill(String.format(mobileVerificationOTPField, idx), String.valueOf(otp.charAt(idx)));
            }
            page.click(mobileVerificationOtpVerifyOTPButton);
            waitForPage();
            return true;
        } else return false;
    }

    void clickOnLoginRegisterButtonLogin() {
        if (generic.isVisible(page,loginRegisterButton))
            page.click(loginRegisterButton);
    }

    public static List<LoginUser> getAllLoginUserDataForPasswordChange(String environment, LoginPageName flow){
        List<LoginUser>loginUsers = new ArrayList<>();
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonData = new JSONObject(new JSONParser().parse((new FileReader(filePath))).toString()).getJSONObject(environment);
            JSONObject usersData  = jsonData.getJSONObject(flow.getName());
            for (Object key : usersData.keySet()) {
                LoginUser loginUser =  objectMapper.readValue(usersData.getJSONObject(key.toString()).toString(),LoginUser.class);
                if(loginUser.isResetPassword()){
                    loginUsers.add(loginUser);
                }
            }

            return loginUsers;
        }catch (IOException | ParseException exception){
            Assert.fail(String.format(AssertErrorMessages.JSON_MAPPING_ERROR.getValue(),exception.getMessage()));
        }
        return loginUsers;
    }

    public LoginUser getLoginUser(String flow, String user) {
      try{
          ObjectMapper objectMapper = new ObjectMapper();
          JSONObject jsonData = new JSONObject(new JSONParser().parse((new FileReader(filePath))).toString()).getJSONObject(environment);
          String userData  = jsonData.getJSONObject(flow).getJSONObject(user).toString();
          return objectMapper.readValue(userData,LoginUser.class);
      }catch (IOException | ParseException exception){
          Assert.fail(String.format(AssertErrorMessages.JSON_MAPPING_ERROR.getValue(),exception.getMessage()));
      }
        return null;
    }


    public static Map<String, String> loginViaApiAndReturnCookiesProd(String username, String password){
        Map<String,String>responseCookies = Map.of();
        ObjectMapper objectMapper = new ObjectMapper();
        try{
           String baseUrl = "https://www.naukri.com/cloudgateway-mnr/recruiter-login-services/v0/login";
           String body = String.format("{\n" +
                   "    \"username\": \"%s\",\n" +
                   "    \"password\": \"%s\",\n" +
                   "    \"isIE7\": false,\n" +
                   "    \"URL\": \"https://recruit.naukri.com\",\n" +
                   "    \"source\": \"rLogin\"\n" +
                   "}",username,password);
           Map<String,String>headers = objectMapper.readValue("{\n" +
                   "    \"systemid\": \"naukriIndia\",\n" +
                   "    \"content-type\": \"application/json\",\n" +
                   "    \"appId\": 114,\n" +
                   "    \"User-Agent\": \"PostmanRuntime/7.40.0\"\n" +
                   "}", new TypeReference<Map<String, String>>() {});
           Response response = RestAssured.
                   given()
                    .headers(headers)
                    .body(body)
                   .when()
                   .post(baseUrl);

           if (response.getStatusCode() == 200) {
               responseCookies = response.getCookies();
               UrlProviderPage.logMessage(String.format("Logged in for the username: %s password: %s",username,password));
           }
       }catch (IOException e){
           UrlProviderPage.printReasonForFailureTestcase(e);
           Assert.fail(String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(),e.getMessage()));
       }

       return responseCookies;
    }


}
