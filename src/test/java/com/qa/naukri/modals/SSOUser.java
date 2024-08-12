package com.qa.naukri.modals;

import org.json.simple.JSONObject;

public class SSOUser {
    public String username;
    public String password;
    public String phoneNumber;
    public String companyId;
    public String userId;
    public String originalPassword;
    public String alternateUsername;
    public String alternatePassword;
    public String alternateCompanyId;
    public String alternateUserId;
    public String alreadyVerifiedCompanyName;

    public SSOUser(org.json.JSONObject jsonObject){
        username = jsonObject.getString("username");
        password = jsonObject.getString("password");
        companyId = jsonObject.getString("companyId");
        userId = jsonObject.getString("userId");
        phoneNumber = jsonObject.getString("phoneNumber");
        originalPassword = jsonObject.getString("originalPassword");
        alternateUsername = jsonObject.getString("alternateUsername");
        alternatePassword = jsonObject.getString("alternatePassword");
        alternateCompanyId = jsonObject.getString("alternateCompanyId");
        alternateUserId = jsonObject.getString("alternateUserId");
        alreadyVerifiedCompanyName = jsonObject.getString("alreadyVerifiedCompanyName");
    }
}
