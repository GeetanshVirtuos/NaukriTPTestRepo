package com.qa.naukri.pages;
import com.microsoft.playwright.Page;
import com.qa.naukri.Utility.ChangePassword;
import com.qa.naukri.interfaceModal.SSO;
import com.qa.naukri.modals.SSOUser;
import org.testng.asserts.SoftAssert;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static com.qa.naukri.interfaceModal.SSO.SSOType.OKTA_OPENID;
import static com.qa.naukri.pages.LoginPage.LoginFlow.*;
import static com.qa.naukri.pages.LoginPage.LoginFlow.RCommSSOPWA;

public class OktaOpenIdPage implements SSO {
    public OktaOpenIdPage(GenericFunctionsLibrary generic, Page page, SoftAssert softAssert) throws Exception {
        this.loginPage.set(new LoginPage(generic, page));
        this.generic.set(generic);
        this.page.set(page);
        this.softAssert.set(softAssert);
        this.changePassword.set(new ChangePassword(page));
        prop.set(UrlProviderPage.loadPropertiesFile());
        nonERUrl.set(prop.get().getProperty("MNRHomePageURL"));
        erUrl.set(prop.get().getProperty("MNRERHomePageURL"));
        resdexUrl.set(prop.get().getProperty("ResdexURL"));
        isStaging.set(prop.get().getProperty("TestorLive").equalsIgnoreCase("staging"));

        vendorId.set(OKTA_OPENID.getId());
        vendorName.set(OKTA_OPENID.getName());
        loginPreferenceCookieName.set(OKTA_OPENID.getCookieName());
        ssoPageUrl.set(OKTA_OPENID.getRedirectUrl());
        usernameXpathList.set(List.of("//input[@autocomplete='username']"));
        nextButtonXpathList.set(List.of());
        passwordXpathList.set(List.of("//input[@autocomplete='current-password']"));
        submitButtonXpathList.set(List.of("//input[@type='submit']"));

        ssoSelectors.set(List.of(
                "button://button[@type='submit']",
                "subText://div[text()='This email ID is associated with "
                        + ("aeiou".contains(vendorName.get().toLowerCase().substring(0, 1)) ?"an":"a")
                        +" "+vendorName.get()+" account']",
                "buttonText://span[@class='sso_vendor' and text()='"+vendorName.get().toLowerCase()+"']",
                "loginWithAnotherAccount://div[text()='Log in with another account']",
                "prefilledUsername://input[@value='%s']"
        ));

        ssoSelectorsAfterLogin.set(List.of(
                "buttonText://span[@class='sso_vendor' and text()='"+vendorName.get().toLowerCase()+"']",
                "loginWithAnotherAccount://div[text()='Log in with another account']",
                "prefilledUsername://input[@value='%s']"
        ));


        ssoSelectorsPWA.set(List.of(
                "button://button[@type='submit']",
                "buttonText://span[@class='sso_vendor' and text()='"+vendorName.get().toLowerCase()+"']",
                "loginWithAnotherAccount://div[text()='Log in with another account']",
                "prefilledUsername://input[@value='%s']"
        ));

        ssoSelectorsPWAAfterLogin.set(List.of(
                "buttonText://span[@class='sso_vendor' and text()='"+vendorName.get().toLowerCase()+"']",
                "loginWithAnotherAccount://div[text()='Log in with another account']",
                "prefilledUsername://input[@value='%s']"
        ));
    }


    @Override
    public void navigateToSSOPage(SSOUser ssoUser, boolean checkAllUI, boolean isRCommerce, boolean isPWA, String... additionalInfo) {
        String path = "**/login/sso/platform/okta/openid/callback*";
        String headerKey = "origin";
        String headerValue = "https://dev-66251825.okta.com";
        UrlProviderPage.setHeader(page.get(), path, headerKey, headerValue);
        String username = ssoUser.username;
        String password = ssoUser.password;
        if (additionalInfo.length != 0 && !additionalInfo[0].equals("submit")) {
            String customLoginUrl = prop.get().getProperty(additionalInfo[0]);
            page.get().navigate(customLoginUrl);
        } else if (isRCommerce) {
            page.get().navigate(loginPage.get().buyOnlineUrl);
        } else {
            page.get().navigate(loginPage.get().rloginWebUrl);
        }

        Consumer<Void> checkIfLoginIntoAnotherAccountIsShown = (nullParam) -> {
            Optional<String> loginInToAnotherAccount
                    = (isPWA ? ssoSelectorsPWA : ssoSelectors).get()
                    .stream()
                    .filter((data) -> data.contains("loginWithAnotherAccount"))
                    .findFirst();
            if (loginInToAnotherAccount.isPresent() && page.get().isVisible(loginInToAnotherAccount.get().split(":")[1])) {
                page.get().click(loginInToAnotherAccount.get().split(":")[1]);
            }
        };
        if (!isPWA) {
            if (!isRCommerce) {
                loginPage.get().login(RLoginSSO, username, password, checkIfLoginIntoAnotherAccountIsShown);
            } else {
                page.get().click(buyNowCta);
                page.get().waitForCondition(() -> !page.get().isVisible(buyNowCta));
                checkIfLoginIntoAnotherAccountIsShown.accept(null);
                loginPage.get().login(RCommSSO, username, password, checkIfLoginIntoAnotherAccountIsShown);
            }
        } else {
            if (!isRCommerce) {
                checkIfLoginIntoAnotherAccountIsShown.accept(null);
                loginPage.get().login(RLoginSSOPWA, username, password, checkIfLoginIntoAnotherAccountIsShown);
            } else {
                page.get().click(buyNowPWACta);
                page.get().waitForCondition(() -> !page.get().isVisible(buyNowPWACta));
                checkIfLoginIntoAnotherAccountIsShown.accept(null);
                loginPage.get().login(RCommSSOPWA, username, password, checkIfLoginIntoAnotherAccountIsShown);
            }
        }
        if (checkAllUI) {
            checkAllUIForSSO(ssoUser, isRCommerce, isPWA, true, false);
        }

        if (additionalInfo.length != 0 && additionalInfo[0].equalsIgnoreCase("submit")) {
            String xpathForSubmitButtonOnRecruiterLogin = isPWA ?
                    ssoSelectorsPWA.get().get(0).split(":")[1] :
                    ssoSelectors.get().get(0).split(":")[1];
            page.get().click(xpathForSubmitButtonOnRecruiterLogin);
            loginPage.get().waitForPage();
        }
    }



    }
