package com.qa.naukri.pages;
import com.microsoft.playwright.Page;
import com.qa.naukri.Utility.ChangePassword;
import com.qa.naukri.interfaceModal.SSO;
import org.testng.asserts.SoftAssert;
import java.util.List;
import static com.qa.naukri.interfaceModal.SSO.SSOType.MICROSOFT_OPENID;

public class MicrosoftOpenIdPage implements SSO {




    public MicrosoftOpenIdPage(GenericFunctionsLibrary generic, Page page, SoftAssert softAssert) throws Exception {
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

        vendorId.set(MICROSOFT_OPENID.getId());
        vendorName.set(MICROSOFT_OPENID.getName());
        loginPreferenceCookieName.set(MICROSOFT_OPENID.getCookieName());
        ssoPageUrl.set(MICROSOFT_OPENID.getRedirectUrl());
        usernameXpathList.set(List.of("//input[@type='email']"));
        nextButtonXpathList.set(List.of("//input[@type='submit']"));
        passwordXpathList.set(List.of("//input[@type='password']"));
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
                "loginWithAnotherAccount://div[text()='Log in with another account']"
        ));


        ssoSelectorsPWA.set(List.of(
                "button://button[@type='submit']",
                "buttonText://span[@class='sso_vendor' and text()='"+vendorName.get().toLowerCase()+"']",
                "loginWithAnotherAccount://div[text()='Log in with another account']"
        ));

        ssoSelectorsPWAAfterLogin.set(List.of(
                        "buttonText://span[@class='sso_vendor' and text()='"+vendorName.get().toLowerCase()+"']",
                "loginWithAnotherAccount://div[text()='Log in with another account']"
        ));

    }


}
