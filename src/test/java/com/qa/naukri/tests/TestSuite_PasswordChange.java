package com.qa.naukri.tests;

import com.qa.naukri.Errors.AssertErrorMessages;
import com.qa.naukri.Utility.ChangePassword;
import com.qa.naukri.modals.LoginUser;
import com.qa.naukri.pages.LoginPage;
import com.qa.naukri.pages.UrlProviderPage;
import com.qa.naukri.xray.Xray;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.util.*;

public class TestSuite_PasswordChange {
    ChangePassword changePassword;
    List<LoginUser> failedUser = new ArrayList<>();
    String environment;
    String username;
    String password;

    @BeforeMethod
    public void beforeTest() {
       try{
           Properties prop = UrlProviderPage.loadPropertiesFile();
           changePassword = new ChangePassword();
           username = prop.getProperty("mainOtpUser");
           password = prop.getProperty("mainOtpPassword");
           environment = prop.getProperty("TestorLive");
       }catch (Exception e){
           UrlProviderPage.printReasonForFailure(e);
       }
    }


    @Xray(test = "")
    @Test
    public void TestSuite_PasswordChange_changePassword_ATS_Login() {
        try {
            List<LoginUser> users = LoginPage.getAllLoginUserDataForPasswordChange(environment, LoginPage.LoginPageName.ATSLogin);
            Map<String,String>cookies = LoginPage.loginViaApiAndReturnCookiesProd(username,password);
            if(cookies.isEmpty()){
               cookies =  LoginPage.loginViaApiAndReturnCookiesProd(username,password);
            }
            Assert.assertFalse(cookies.isEmpty(),String.format(AssertErrorMessages.NOT_ABLE_TO_LOGIN_EXCEPTION.getValue(),username));
            StringBuilder errorMessage = new StringBuilder();
            failedUser = changePassword.changePasswordForSubUsers(users,cookies);
            for (LoginUser user : failedUser) {
                errorMessage.append(String.format("Failed to change password for user: %s and password %s %n", user.getUsername(), user.getPassword()));
            }
            UrlProviderPage.logMessage(String.format("Users details for which unable to change password are: %s %n",errorMessage));

        } catch (Exception e) {
            UrlProviderPage.printReasonForFailureTestcase(e);
        }

    }
}
