package com.qa.naukri.interfaceModal;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.qa.naukri.Utility.ChangePassword;
import com.qa.naukri.modals.SSOUser;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import lombok.Getter;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;
import java.io.FileReader;
import java.nio.file.FileSystems;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import static com.qa.naukri.pages.LoginPage.LoginFlow.*;
import static com.qa.naukri.pages.LoginPage.LoginFlow.RloginWebWithMobileVerification;
import static org.testng.Assert.assertTrue;

@SuppressWarnings("unused")
public interface  SSO {
    // *************** SSO Specific data **********************/
    ThreadLocal<String> vendorId = new ThreadLocal<>();
    ThreadLocal<String> vendorName = new ThreadLocal<>();
    ThreadLocal<String> loginPreferenceCookieName =  new ThreadLocal<>();
    ThreadLocal<String> ssoPageUrl =  new ThreadLocal<>();
    ThreadLocal<List<String>>usernameXpathList =  new ThreadLocal<>();
    ThreadLocal<List<String>>nextButtonXpathList =  new ThreadLocal<>();
    ThreadLocal<List<String>>passwordXpathList =  new ThreadLocal<>();
    ThreadLocal<List<String>>submitButtonXpathList =  new ThreadLocal<>();
    ThreadLocal<List<String>>ssoSelectorsAfterLogin = new ThreadLocal<>();
    ThreadLocal<List<String>>ssoSelectorsPWA = new ThreadLocal<>();
    ThreadLocal<List<String>>ssoSelectorsPWAAfterLogin = new ThreadLocal<>();
    ThreadLocal<List<String>> ssoSelectors = new ThreadLocal<>();

            // ******************** Common variables in sso ****************************/
    List<String>ssoVendorsWithNoUsername  = List.of(SSOType.MICROSOFT_OPENID.name);
    List<String>ssoVendorsWithNoNextButton  = List.of(SSOType.MICROSOFT_OPENID.name,"Okta");
    String currencyMisMatchButtonOnRCommerce = "//button[contains(text(),'Select another product')]";
    String currencyMisMatchButtonOnRCommercePWA = "//button[contains(text(),'Select another product')]";
    String subTotalOnCheckoutPage = "//div[contains(text(),'Sub total')]";
    String subTotalOnCheckoutPagePWA = "//div[contains(text(),'Sub total')]";
    String buyNowCta = "(//button[text()='Buy now'])[1]";
    String buyNowPWACta = "(//button//span[text()='Buy Now'])[1]";
    List<String>errorMessagesXpathForSSOUser = List.of("//div//*[contains(text(),'User account blocked for violation ')]","//div//*[contains(text(),'Your login has been blocked, please contact')]");
    List<String>errorForSubUserIfLauncherIsEnabled  = List.of("//*[@id='error-message']//*[contains(text(),'Sorry, you are required to login through Naukri Login desktop app as per your company policy')]");
    List<String> launcherEnabledPopForRlogin =  List.of( "//*[contains(text(),'To access your account on mobile, you have to use Naukri Re')]","//*[contains(@class,'download-secure-app')]");

    //*************** Common variables For interface functions***************/
    ThreadLocal<String> nonERUrl = new ThreadLocal<>();
    ThreadLocal<String> erUrl = new ThreadLocal<>();
    ThreadLocal<String> resdexUrl = new ThreadLocal<>();
    ThreadLocal<Boolean> isStaging = new ThreadLocal<>();

    String filePath = "."
            + FileSystems.getDefault().getSeparator()
            +"src"
            + FileSystems.getDefault().getSeparator()
            +"test"
            + FileSystems.getDefault().getSeparator()
            +"resources"
            + FileSystems.getDefault().getSeparator()
            +"jsonData"
            + FileSystems.getDefault().getSeparator()
            +"ssoData.json";

    ThreadLocal<LoginPage> loginPage = new ThreadLocal<>();
    ThreadLocal<GenericFunctionsLibrary> generic = new ThreadLocal<>();
    ThreadLocal<Page> page = new ThreadLocal<>();
    ThreadLocal<SoftAssert> softAssert = new ThreadLocal<>();
    ThreadLocal<Properties> prop = new ThreadLocal<>();
    ThreadLocal<ChangePassword>changePassword = new ThreadLocal<>();


    // ADD additional vendors here
    @Getter
    enum SSOType{
        GOOGLE_SAML("google_saml","Google","google_saml","google"),
        MICROSOFT_OPENID("microsoft_openId","Microsoft","microsoft_openid","login.microsoftonline.com/common/"),
        OKTA_OPENID("okta_openId","Okta","okta_openid","https://dev-92599258.okta.com/oauth2/v1"),
        OKTA_SAML("okta_saml","Okta","okta_saml","");
        final String id;
        final String name;
        final String cookieName;
        final String redirectUrl;
        SSOType(String id,String name,String cookieName,String redirectUrl) {
            this.id = id;
            this.name = name;
            this.cookieName = cookieName;
            this.redirectUrl = redirectUrl;
        }

    }




    default void loginOnSSOPage(SSOUser ssoUser, boolean isRCommerce,boolean isPWA) {
        String xpathForSubmitButtonOnRecruiterLogin = isPWA ?
                ssoSelectorsPWA.get().get(0).split(":")[1] :
                ssoSelectors.get().get(0).split(":")[1];
        if(page.get().isVisible(xpathForSubmitButtonOnRecruiterLogin)){
            page.get().click(xpathForSubmitButtonOnRecruiterLogin);
        }else {
            Assert.fail("SSO vendor button is not in Recruiter login page isRComm is :" + isRCommerce + " and is PWA is:" + false);
        }

        page.get().waitForCondition(() -> !page.get().isVisible(xpathForSubmitButtonOnRecruiterLogin));
        loginPage.get().waitForPage();
        Assert.assertTrue(page.get().url().contains(ssoPageUrl.get())
                ,"Not proper redirection to SSO vendor : " + vendorName.get() + "login page, current url is:"+page.get().url());
        Optional<String> usernameXpath  = usernameXpathList.get()
                .stream()
                .filter(xpath -> page.get().isVisible(xpath))
                .findFirst();
        Optional<String> nextButtonXpath = nextButtonXpathList.get().stream()
                .filter(xpath -> page.get().isVisible(xpath))
                .findFirst();

        if(usernameXpath.isPresent()){
            page.get().fill(usernameXpath.get(),ssoUser.username);
        }else{
            if(!ssoVendorsWithNoUsername.contains(vendorName.get())) {
                Assert.fail("Username field is not present for sso vendor page : " + vendorName.get());
            }
        }

        if(nextButtonXpath.isPresent()){
            page.get().click(nextButtonXpath.get());
        }else{
            if(!ssoVendorsWithNoNextButton.contains(vendorName.get())) {
                Assert.fail("Next field is not present for sso vendor page : " + vendorName.get());
            }
        }
        page.get().waitForLoadState(LoadState.NETWORKIDLE);

        Optional<String> passwordButton  = passwordXpathList.get()
                .stream()
                .filter(xpath -> page.get().isVisible(xpath))
                .findFirst();

        Optional<String>submitButton = submitButtonXpathList.get()
                .stream()
                .filter(xpath -> page.get().isVisible(xpath))
                .findFirst();

        if(passwordButton.isPresent()){
            page.get().fill(passwordButton.get(),ssoUser.password);
        }else {
            Assert.fail("Password button is not shown for sso vendor: "+ vendorName.get());
        }

        if(submitButton.isPresent()){
            page.get().click(submitButton.get());
        }else {
            Assert.fail("Submit button is not shown for sso vendor: "+ vendorName.get());
        }

        loginPage.get().waitForPage();

    }




    default void checkLoginPageAfterSSOLogin(SSOUser ssoUser,boolean isRCommerce ,boolean isPWA,boolean deleteERCookie,boolean ssoUIShouldBeFlushed) {
        if(deleteERCookie){
            loginPage.get().deleteCookieName("ER");
        }
        loginPage.get().waitForPage();
        page.get().navigate(loginPage.get().logoutUrl);
        if(isRCommerce){
            page.get().navigate(loginPage.get().buyOnlineUrl);
            String xpathForBuyNowCTA = isPWA ? buyNowPWACta :buyNowCta;
            page.get().waitForLoadState();
            page.get().waitForCondition(()-> page.get().isVisible(xpathForBuyNowCTA));
            page.get().click(xpathForBuyNowCTA);
            page.get().waitForCondition(()-> !page.get().isVisible(xpathForBuyNowCTA));
            loginPage.get().waitForPage();
            loginPage.get().clickOnLoginViaEmailViaRCommerce();
        }
        page.get().waitForLoadState();
        if(isPWA && !isRCommerce){
            loginPage.get();
            page.get().click(LoginPage.pwaRloginLoginButton);
        }
        checkAllUIForSSO(ssoUser,isRCommerce,isPWA,false,ssoUIShouldBeFlushed);

    }


    default void navigateToSSOPage(SSOUser ssoUser, boolean checkAllUI, boolean isRCommerce, boolean isPWA, String... additionalInfo) {
        String username = ssoUser.username;
        String password = ssoUser.password;
        if(additionalInfo.length!=0 && !additionalInfo[0].equals("submit")){
            String customLoginUrl = prop.get().getProperty(additionalInfo[0]);
            page.get().navigate(customLoginUrl);
        }else if(isRCommerce){
            page.get().navigate(loginPage.get().buyOnlineUrl);
        }else{
            page.get().navigate(loginPage.get().rloginWebUrl);
        }


        Consumer<Void> checkIfLoginIntoAnotherAccountIsShown = nullParam->{
            Optional<String> loginInToAnotherAccount
                    = (isPWA ? ssoSelectorsPWA : ssoSelectors).get()
                    .stream()
                    .filter(data->data.contains("loginWithAnotherAccount"))
                    .findFirst();
            if(loginInToAnotherAccount.isPresent() && page.get().isVisible(loginInToAnotherAccount.get().split(":")[1])){
                page.get().click(loginInToAnotherAccount.get().split(":")[1]);
            }
        };
        if(!isPWA){
            if(!isRCommerce){
                loginPage.get().login(RLoginSSO,username,password,checkIfLoginIntoAnotherAccountIsShown);
            }else {
                page.get().click(buyNowCta);
                page.get().waitForCondition(()-> !page.get().isVisible(buyNowCta));
                checkIfLoginIntoAnotherAccountIsShown.accept(null);
                loginPage.get().login(RCommSSO,username,password,checkIfLoginIntoAnotherAccountIsShown);
            }
        }else{
            if(!isRCommerce){
                checkIfLoginIntoAnotherAccountIsShown.accept(null);
                loginPage.get().login(RLoginSSOPWA,username,password,checkIfLoginIntoAnotherAccountIsShown);
            }else {
                page.get().click(buyNowPWACta);
                page.get().waitForCondition(()-> !page.get().isVisible(buyNowPWACta));
                checkIfLoginIntoAnotherAccountIsShown.accept(null);
                loginPage.get().login(RCommSSOPWA,username,password,checkIfLoginIntoAnotherAccountIsShown);
            }
        }
        if(checkAllUI){
            checkAllUIForSSO(ssoUser,isRCommerce,isPWA,true,false );
        }

        if(additionalInfo.length!=0 && additionalInfo[0].equalsIgnoreCase("submit")){
            String xpathForSubmitButtonOnRecruiterLogin = isPWA ?
                    ssoSelectorsPWA.get().get(0).split(":")[1] :
                    ssoSelectors.get().get(0).split(":")[1];
            page.get().click(xpathForSubmitButtonOnRecruiterLogin);
            loginPage.get().waitForPage();
        }

    }


    default void checkAllUIForSSO(SSOUser ssoUser, boolean isRCommerce, boolean isPwa, boolean beforeLogin, boolean reverse) {
        List<String> listBeforeLogin  = isPwa ? ssoSelectorsPWA.get() : ssoSelectors.get();
        List<String> listAfterLogin  = isPwa  ? ssoSelectorsPWAAfterLogin.get():ssoSelectorsAfterLogin.get();
        List<String> finalList = beforeLogin ? listBeforeLogin : listAfterLogin;

        for (String ssoData : finalList){
            String key = ssoData.split(":")[0];
            String value = ssoData.split(":")[1];
            if(value.contains("%s")){
                value =  String.format(value, ssoUser.username);
            }
            if(reverse){
                softAssert.get().assertTrue(
                        !page.get().isVisible(value)
                        ,"Following element is shown for non SSO user: " + key
                );
            }else{
                softAssert.get().assertTrue(
                        page.get().isVisible(value)
                        ,"Following element is not shown correctly: " + key
                );
            }

        }
    }



    default boolean completeMobileVerification(SSOUser ssoUser, boolean isRCommerce, boolean isPWA, boolean isAlternateUser) {
        if(isAlternateUser){
            return deLinkPhoneNumberForSSOUser(ssoUser,isRCommerce,isPWA);
        }
        loginPage.get().setWeb(!isPWA);
        loginOnSSOPage(ssoUser,isRCommerce,isPWA);
        if(!loginPage.get().checkIfMobileVerificationLightBoxIsShown()){
            return false;
        }
        String mobileVerificationPhoneNumberInputBox;
        if (!isPWA) {
            mobileVerificationPhoneNumberInputBox = LoginPage.mobileVerificationPhoneNumberInputWeb;
        } else {
            loginPage.get();
            mobileVerificationPhoneNumberInputBox = LoginPage.mobileVerificationPhoneNumberInputPwa;
        }
        String mobileVerificationSendVerificationButton;
        if (!isPWA) {
            mobileVerificationSendVerificationButton = LoginPage.mobileVerificationSendVerificationButtonWeb;
        } else {
            loginPage.get();
            mobileVerificationSendVerificationButton = LoginPage.mobileVerificationSendVerificationButtonPwa;
        }
        String enterOtpScreenOnMobileVerification;
        if (!isPWA) {
            enterOtpScreenOnMobileVerification = LoginPage.mobileVerificationOTPScreenIdentifierWeb;
        } else {
            loginPage.get();
            enterOtpScreenOnMobileVerification = LoginPage.mobileVerificationOTPScreenIdentifierPwa;
        }
        String otpFiledForMobileVerification;
        if (!isPWA) {
            otpFiledForMobileVerification = LoginPage.mobileVerificationOTPFieldWeb;
        } else {
            loginPage.get();
            otpFiledForMobileVerification = LoginPage.mobileVerificationOTPFieldPWA;
        }
        String verifyOTPButton;
        if (!isPWA) {
            verifyOTPButton = LoginPage.mobileVerificationOtpVerifyOTPButtonWeb;
        } else {
            loginPage.get();
            verifyOTPButton = LoginPage.mobileVerificationOtpVerifyOTPButtonPwa;
        }


        page.get().fill(mobileVerificationPhoneNumberInputBox, ssoUser.phoneNumber);
        page.get().click(mobileVerificationSendVerificationButton);
        loginPage.get().waitForPage();
//        try{
//            String otp = loginPage.get().naukriReadOTP.fetchMobileOTPForRecruiterForMobileVerification(ssoUser.companyId,ssoUser.userId);
//            AtomicInteger currentIndex = new AtomicInteger();
//            assertTrue(page.get().isVisible(enterOtpScreenOnMobileVerification)
//                    ,"Enter OTP Screen not shown for mobile verification");
//            otp.chars().forEach(value->{
//                page.get().fill(String.format(otpFiledForMobileVerification,currentIndex),Character.toString((char) value));
//                currentIndex.getAndIncrement();
//            });
//            page.get().click(verifyOTPButton);
//            loginPage.get().waitForPage();
//        }catch (Exception e){
//            return false;
//        }
        return true;
    }


    default void isMandatoryPOPIsShownForSSOUser(boolean isPWA) {
        boolean isLauncherPopUpIsShown = launcherEnabledPopForRlogin.stream().anyMatch(value-> page.get().isVisible(value));
        boolean isUserNotLoggedIn = !loginPage.get().checkIfLoggedIn();
        softAssert.get().assertTrue(isLauncherPopUpIsShown,"Launcher Mandatory pop up is not shown on rlogin for SSO user vendor name : "+ vendorName.get()+ "isPwa: " + isPWA);
        softAssert.get().assertTrue(isUserNotLoggedIn,"Launcher && SSO user is able to login via RCommerce vendor name : "+ vendorName.get() + "isPwa: " + isPWA);


    }

    @SuppressWarnings("ConstantValue")

    default void checkByEnteringPasswordFirst(SSOUser ssoUser, boolean isRCommerce, boolean isPWA) {
        String xpathForButton = (isPWA ? ssoSelectorsPWA:ssoSelectors).get().get(1).split(":")[1];
        if(isRCommerce){
            String buyNowButton =  isPWA ? buyNowPWACta : buyNowCta;
            page.get().navigate(loginPage.get().buyOnlineUrl);
            page.get().waitForCondition(()->page.get().isVisible(buyNowButton));
            page.get().click(buyNowButton);
            page.get().waitForCondition(()-> !page.get().isVisible(buyNowButton));
        }else{
            page.get().navigate(loginPage.get().rloginWebUrl);
        }
        if(!isPWA && !isRCommerce){
            loginPage.get().login(RLoginSSOPasswordFirst,ssoUser.username,ssoUser.originalPassword);
        }else if (!isPWA && isRCommerce){
            loginPage.get().login(RCommSSOPasswordFirst,ssoUser.username,ssoUser.originalPassword);
        }else if(isPWA && !isRCommerce){
            loginPage.get().login(RLoginSSOPWAPasswordFirst,ssoUser.username,ssoUser.originalPassword);
        }else{
            loginPage.get().login(RCommSSOPWAPasswordFirst,ssoUser.username,ssoUser.originalPassword);
        }
        loginPage.get().waitForPage();
        softAssert.get().assertTrue(page.get().isVisible(xpathForButton),"SSO login button is not shown by entering password first");
        softAssert.get().assertFalse(loginPage.get().checkIfLoggedIn(),"Able to login in by entering password first and username");
    }



    default void rCommerceByPassSubUser() {
        boolean isErrorShown = errorForSubUserIfLauncherIsEnabled.stream().anyMatch(value->page.get().isVisible(value));
        softAssert.get().assertTrue(isErrorShown && !loginPage.get().checkIfLoggedIn(),
                "Error is not shown or user is able logged in in case of sub user RCommerce by pass by sub user for vendor name: "+vendorName.get());

    }


    default void rCommerceByPassSuperUser() {
        page.get().navigate(resdexUrl.get());
        loginPage.get().waitForPage();
        softAssert.get().assertTrue(!loginPage.get().checkIfLoggedIn()
                ,"RCommerce byPass Super User is not logged out after navigating to Resdex page");
    }


    default void blockedMessageIsShownForSSO(boolean isRCommerce,boolean isPWA) {
        boolean isErrorMessageIsShown =
                errorMessagesXpathForSSOUser
                        .stream()
                        .anyMatch(
                                value->value!=null && page.get().isVisible(value)
                        );

        softAssert.get().assertTrue(isErrorMessageIsShown
                ,"Blocked error Message is not shown for the user");

        checkIfLoginPreferenceCookieIsRemoved();
        softAssert.get().assertTrue(!loginPage.get().checkIfLoggedIn()
                ,"Blocked user able to login for SSO vendor: "
                        + vendorName.get()
                        + "isRCommerce: "
                        + isRCommerce
                        + "isPWA: "
                        + isPWA
        );


    }


    default SSOUser getSSOUSer(String id) {
        JSONObject jsonObject;
        org.json.JSONObject genericJsonObject;
        try {
            jsonObject = (JSONObject) new JSONParser().parse(new FileReader(filePath));
            genericJsonObject = new org.json.JSONObject(jsonObject.toJSONString());
        } catch (Exception e) {
            UrlProviderPage.logMessage("SSO Error Log -- " + e);
            try {
                jsonObject = (JSONObject) new JSONParser().parse(new FileReader(filePath));
                genericJsonObject = new org.json.JSONObject(jsonObject.toJSONString());
            } catch (Exception exception) {
                UrlProviderPage.logMessage("SSO Error Log -- " + exception);
                return null;
            }
        }
        return new SSOUser(genericJsonObject
                .getJSONObject(vendorId.get()).getJSONObject(id));
    }


    default boolean deLinkPhoneNumberForSSOUser(SSOUser ssoUser, boolean isRCommerce,boolean isPWA) {
        loginPage.get().logout("all");
        boolean isMobileVerificationDone;
        if(isPWA){
            isMobileVerificationDone = (Boolean) loginPage.get().login(RloginWebWithMobileVerificationPWA,ssoUser.alternateUsername,ssoUser.alternatePassword,ssoUser.phoneNumber,ssoUser.alternateCompanyId,ssoUser.alternateUserId);
        }else{
            isMobileVerificationDone =  (Boolean) loginPage.get().login(RloginWebWithMobileVerification,ssoUser.alternateUsername,ssoUser.alternatePassword,ssoUser.phoneNumber,ssoUser.alternateCompanyId,ssoUser.alternateUserId);
        }
        if(isMobileVerificationDone){
            changePassword.get().ChangePasswordToNormal(ssoUser.alternateUsername,ssoUser.alternatePassword);
            loginPage.get().logout("all");
            navigateToSSOPage(ssoUser,false,isRCommerce,isPWA);
        }
        return isMobileVerificationDone;
    }


    default void loginWithNonSSOUser(SSOUser ssoUser, boolean isRCommerce, boolean isPWA) {
        loginPage.get().deleteCookieName("ER");
        ssoUser.username = ssoUser.alternateUsername;
        navigateToSSOPage(ssoUser,false,isRCommerce,isPWA);
        String passwordXpath;
        if (isPWA) {
            passwordXpath = LoginPage.pwaPasswordXpath;
        } else {
            loginPage.get();
            passwordXpath = LoginPage.webPasswordXpath;
        }
        String submitButtonXpath;
        if (isPWA) {
            submitButtonXpath = LoginPage.loginButtonPwa;
        } else {
            loginPage.get();
            submitButtonXpath = LoginPage.loginButtonWeb;
        }
        page.get().fill(passwordXpath,ssoUser.alternatePassword);
        page.get().click(submitButtonXpath);
        loginPage.get().waitForPage();
        loginPage.get().logout();

    }


    default void checkForMobileVerificationError(SSOUser ssoUser,boolean isPWA) {
        String phoneNumber = getSSOUSer(ssoUser.alreadyVerifiedCompanyName).phoneNumber;
        loginPage.get().waitForPage();
        loginPage.get().setWeb(!isPWA);
        assertTrue(loginPage.get().checkIfMobileVerificationLightBoxIsShown(), "Mobile verification lightbox is not shown on SSO transition page fore SSO");
        String mobileVerificationPhoneNumberInputBox;
        if (!isPWA) {
            mobileVerificationPhoneNumberInputBox = LoginPage.mobileVerificationPhoneNumberInputWeb;
        } else {
            loginPage.get();
            mobileVerificationPhoneNumberInputBox = LoginPage.mobileVerificationPhoneNumberInputPwa;
        }
        String mobileVerificationSendVerificationButton;
        if (!isPWA) {
            mobileVerificationSendVerificationButton = LoginPage.mobileVerificationSendVerificationButtonWeb;
        } else {
            loginPage.get();
            mobileVerificationSendVerificationButton = LoginPage.mobileVerificationSendVerificationButtonPwa;
        }
        page.get().fill(mobileVerificationPhoneNumberInputBox, phoneNumber);
        page.get().click(mobileVerificationSendVerificationButton);
        loginPage.get().waitForPage();
        loginPage.get();
        softAssert.get().assertTrue(page.get().isVisible(LoginPage.duplicateNumberForMobileVerificationWeb
        ) , "Error message when using duplicate no. in same company is not correct!");

    }


    default void checkIfLoginPreferenceCookieIsRemoved() {
        boolean isLoginPreferenceCookiePresent = page.get().context().cookies().stream()
                .anyMatch(cookie -> cookie.name.equals("loginPreference") && cookie.value.equals(loginPreferenceCookieName.get()));
        softAssert.get().assertTrue(!isLoginPreferenceCookiePresent,"Login preference not reset for the SSO vendor: " + vendorName.get());
    }


    default void checkForLoginPreferenceCookie() {

        boolean isLoginPreferenceCookiePresent = page.get().context().cookies().stream()
                .anyMatch(cookie -> cookie.name.equals("loginPreference") && cookie.value.equals(loginPreferenceCookieName.get()));
        softAssert.get().assertTrue(isLoginPreferenceCookiePresent,"Login preference not set for the SSO vendor: " + vendorName.get());

    }


    default void checkIfUserIsLoggedIn(boolean isRCommerce, boolean isPWA,String... customRedirection) {
        loginPage.get().waitForPage();
        if(!isRCommerce){
            if(customRedirection.length!=0){
                softAssert.get().assertTrue(page.get().url().replace("recruit","").replace("enterprise","")
                                .equals(prop.get().getProperty(customRedirection[0]).replace("recruit","").replace("enterprise",""))
                        ,"Not proper redirection after login from rlogin && isPWA: " + isPWA + " " + page.get().url());
                softAssert.get().assertTrue(loginPage.get().checkIfLoggedIn(),"Not Logged in after Rlogin SSO vendor name: "+ vendorName.get());
                return;
            }
            softAssert.get().assertTrue(loginPage.get().checkIfLoggedIn(),"Not Logged in after Rlogin SSO vendor name: "+ vendorName.get());
            boolean isER =  false;
                try{
                    isER =  isPWA?
                            (boolean) page.get().evaluate("baseGnbData.productFeaturesList.includes(\"enterpriseResdex\")"):
                            page.get().evaluate("gnb_variables.erCommercialFlag").toString().contains("1");
                }catch (Exception e){
                    UrlProviderPage.logMessage(e.getMessage());
                }
            String currentHomePageUrl = isER ? erUrl.get() : nonERUrl.get();
            softAssert.get().assertTrue(page.get().url()
                            .equals(currentHomePageUrl)
                    ,"Not proper redirection after login from rlogin && isPWA: " + isPWA);
        }else{
            softAssert.get().assertTrue(loginPage.get().checkIfLoggedInRCommerce(),"Not Logged in after RCommerce SSO vendor name: "+ vendorName.get());
            if (Boolean.TRUE.equals(isStaging.get())) {
                String currencyMismatchXpath =  !isPWA ? currencyMisMatchButtonOnRCommerce : currencyMisMatchButtonOnRCommercePWA;
                softAssert.get().assertTrue(page.get().isVisible(currencyMismatchXpath),"After logging in from RCommerce not shown currency mismatch error for vendor: "+ vendorName.get());
            } else {
                String subTotalXpath = isPWA ? subTotalOnCheckoutPagePWA : subTotalOnCheckoutPage;
                softAssert.get().assertTrue(page.get().isVisible(subTotalXpath),"Not proper redirection logging in from RCommerce not shown subtotal");
            }
        }

    }

    default void breachVerificationLimit(SSOUser ssoUser,boolean isRCommerce,boolean isPWA){
        loginOnSSOPage(ssoUser,isRCommerce,isPWA);
        LoginPage.LoginFlow flowId = !isPWA?
                MobileVerificationVerificationLimitBreachWeb:
                MobileVerificationVerificationLimitBreachPWA;
        loginPage.get().login(flowId,ssoUser.username,ssoUser.password,ssoUser.phoneNumber);
    }

    default void breachSendLimit(SSOUser ssoUser,boolean isRCommerce,boolean isPWA){
        loginOnSSOPage(ssoUser,isRCommerce,isPWA);
        LoginPage.LoginFlow flowId = !isPWA?
                MobileVerificationVerificationLimitBreachWeb:
                MobileVerificationVerificationLimitBreachPWA;
        loginPage.get().login(flowId,ssoUser.username,ssoUser.password,ssoUser.phoneNumber);
    }

    default void checkForLockerUser(SSOUser ssoUser,boolean isRCommerce,boolean isPWA) {
        loginOnSSOPage(ssoUser, isRCommerce, isPWA);
        String lockerUserXpath;
        if (!isPWA) {
            lockerUserXpath = LoginPage.lockerUserErrorWeb;
        } else {
            lockerUserXpath = LoginPage.lockerUserErrorPWA;
        }
        softAssert.get().assertTrue(
                page.get().isVisible(lockerUserXpath)
                , "Error for locker user is not shown for isPWA:" + isPWA + " isRCommerce: " + isRCommerce);
        boolean notLoggedIn = isRCommerce ?
                !loginPage.get().checkIfLoggedInRCommerce() :
                !loginPage.get().checkIfLoggedIn();
        softAssert.get().assertTrue(notLoggedIn, "Locked user is able to login via sso for vendor: " + vendorName.get());

    }


    default void checkForPartialRegistrationError(SSOUser ssoUser,boolean isRCommerce,boolean isPWA) {

        loginOnSSOPage(ssoUser, isRCommerce, isPWA);
        boolean isErrorShown = (Boolean) loginPage.get().login(PartialRegistrationErrorWeb,ssoUser.username,ssoUser.password,ssoUser.phoneNumber,ssoUser.companyId,ssoUser.userId);
        loginPage.get().waitForPage();
        softAssert.get().assertTrue(
                isErrorShown
                , "Error for Partial Registration user is not shown for isPWA:" + isPWA + " isRCommerce: " + isRCommerce);
        boolean notLoggedIn = isRCommerce ?
                !loginPage.get().checkIfLoggedInRCommerce() :
                !loginPage.get().checkIfLoggedIn();
        softAssert.get().assertTrue(notLoggedIn, "Phone number of partial registered user is able to login via sso for vendor: " + vendorName.get());

    }




}
