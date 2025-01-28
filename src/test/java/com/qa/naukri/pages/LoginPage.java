package com.qa.naukri.pages;
import com.qa.naukri.Errors.AssertErrorMessages;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.LoadState;
import lombok.Getter;
import lombok.Setter;
import org.testng.Assert;
import javax.ws.rs.NotFoundException;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

@SuppressWarnings("unused")
@Getter
@Setter
public class LoginPage {


    @Getter
    public enum LoginUserType {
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

        LoginUserType(String name) {
            this.name = name;
        }
    }

    @Getter
    public enum LoginPageName {
        Rlogin("rlogin"),
        RloginPWA("rloginPWA"),
        RCommerce("rCommerce"),
        RCommercePWA("rCommercePWA"),
        ATSLogin("atsLogin");


        private final String name;


        LoginPageName(String name) {
            this.name = name;
        }
    }


    static final String filePath = ".\\src\\test\\resources\\jsonData\\login.json";
    static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
    GenericFunctionsLibrary generic;
    Properties properties;
    Page page;
    static Page.WaitForLoadStateOptions waitForLoadStateOptions = new Page.WaitForLoadStateOptions().setTimeout((double) 10000 * 5);
    static Page.WaitForConditionOptions waitForConditionOptions = new Page.WaitForConditionOptions().setTimeout((double) 10000 * 5);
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
    String loginRegisterButton = "//div[text()='Register/Log in']";
    public static final String loginButtonWeb = "//*[@type='submit']";
    public static final String loginButtonPwa = "//*[@type='submit']";
    public static final String loginButtonAts = "//*[@type='submit']";
    public static final String linkYourAccountAtsLoginButton = "//*[text()='Link your account']";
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
        try {
            properties = UrlProviderPage.loadPropertiesFile();
        } catch (Exception e) {
            this.logMessage(e.getMessage());
        }
        rloginWebUrl = properties.getProperty("MNRLoginURL");
        logoutUrl = properties.getProperty("logoutURL");
        environment = properties.getProperty("TestorLive");
        buyOnlineUrl = properties.getProperty("rCommerceURL");

    }


    void deleteAllCookies() {
        try {
            page.context().clearCookies();
        } catch (Exception e) {
            this.logMessage(e.getMessage());
        }
    }

    public void waitForPage() {
        page.waitForTimeout(minWaitTime);
        page.waitForLoadState(LoadState.LOAD, waitForLoadStateOptions);
    }
    void logMessage(String message) {
        LOGGER.info(message);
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

    public boolean checkIfLoggedInRCommerce() {
        String companyId = "";
        try {
            companyId = page.evaluate("companyId").toString();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
        return companyId != null && !companyId.isEmpty() && !companyId.equals("null");

    }

    public boolean checkIfLoggedIn(String url) {
        waitForPage();
        String currentUrl = page.url();
        // this condition is added to stop un-necessary page reload , and added delay
        if (!(currentUrl.equalsIgnoreCase(rloginWebUrl)
                || currentUrl.equalsIgnoreCase(erRloginWebUrl))) {
            generic.navigateToURL(page, url);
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
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
        return isLoggedIn;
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









    public String getErrorMessageIfShownOnLoginForm() {
        String xpathForError = isWeb ? errorWeb : errorOnPwa;
        try {
            if (generic.isVisible(page, xpathForError)) {
                String errorMessageOnLoginPage = page.locator(xpathForError).textContent();
                waitForPage();
                return errorMessageOnLoginPage;
            }
        } catch (Exception e) {
            LOGGER.info("Failed to read login error message");
        }
        return "";
    }

    public void escapeAllPopUp() {
        try {
            page.keyboard().press("Escape");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
        }
    }


    private void loginWithOutHandling(String url, String username, String password, boolean checkForError, boolean... additionalBooleanChecks) throws NoSuchElementException, NotFoundException {
        if (!isRCommerce && deleteErCookie && !isSSO) {
            deleteCookieName("ER");
            generic.navigateToURL(page, url);
            generic.navigateToURL(page, url);
            generic.navigateToURL(page, url);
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

    private void loginFromWeb(String url, String username, String password, boolean... passwordFirst) {
        try {
            if (passwordFirst.length != 0) {
                loginWithOutHandling(url, username, password, true, passwordFirst[0]);
                return;
            } else {
                loginWithOutHandling(url, username, password, true);
            }

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, String.format(AssertErrorMessages.GENERAL_EXCEPTION_PREFIX.getValue(), e.getMessage()));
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

    void enterPasswordAndUsernameClickSubmit(String username, String password) throws NoSuchElementException, NotFoundException {
        String usernameXpath = isWeb ? webUsernameXpath : pwaUsernameXpath;
        String passwordXpath = isWeb ? webPasswordXpath : pwaPasswordXpath;
        String loginButtonXpath = isWeb ? loginButtonWeb : loginButtonPwa;
        waitForPage();
        if (isWeb) {
            if (isRCommerce) {
                clickOnLoginViaEmailViaRCommerce();
            } else {
                try {
                    if (generic.isVisible(page, loginRegisterButton)) {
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
                if (generic.isVisible(page, pwaRloginLoginButton)) {
                    page.click(pwaRloginLoginButton);
                }
            }
        }
        if (ssoLoginWithAnotherAccountConsumer != null) {
            ssoLoginWithAnotherAccountConsumer.accept(null);
        }
        if (!generic.isVisible(page, usernameXpath)) {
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


    public void clickOnLoginViaEmailViaRCommerce() {
        String loginViaEmailOnRCommerce = isWeb ? loginViaEmailOnRCommerceWeb : loginViaEmailOnRCommercePwa;
        if (generic.isVisible(page,loginViaEmailOnRCommerce)) {
            page.click(loginViaEmailOnRCommerce);
        }
    }


    public void logout(String... cookieToDelete) {
        try {
            if (cookieToDelete.length == 0) {
                try {
                    generic.navigateToURL(page, logoutUrl);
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
                generic.navigateToURL(page, logoutUrl);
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

            default:
                Assert.fail("Enter valid LoginFlow as 1st function argument");
        }
        return true;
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
    public void clickWithJs(String xpath) {
        page.evaluate("document.evaluate(\""+xpath+"\", document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue.click();");
    }

    public static boolean waitUntilVisible(Page page, String locator, int timeInSecs, int pollingTime)
    {
        if (timeInSecs == 0 || page.locator(locator).isVisible()) {
            return page.locator(locator).isVisible();
        }
        if(timeInSecs%pollingTime == 0) page.reload();
        page.waitForTimeout(1000.0);
        timeInSecs -= 1;
        return waitUntilVisible(page, locator, timeInSecs, pollingTime);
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
                    int[] timeout = {60};
                    if(waitUntilVisible(page, loginRegisterButton, timeout[0], 5)){
                        clickWithJs(loginRegisterButton);
                        System.out.println("waited for "+ timeout[0] + " secs for " + loginRegisterButton);
                    }
                    else throw new Exception("Element with xpath "+loginRegisterButton+" not found! ever after "+timeout[0]+" secs");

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
        page.waitForTimeout(1000.0);
        page.type(usernameXpath, username);
        if (isSSO) {
            page.keyboard().press("Tab");
            return;
        }
        page.waitForTimeout(1000.0);
        page.type(passwordXpath, password);
        page.waitForTimeout(1000.0);
        clickWithJs(loginButtonXpath);
        waitForPage();
    }
}