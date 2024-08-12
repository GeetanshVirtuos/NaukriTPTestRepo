package com.qa.naukri.Errors;

import lombok.Getter;

@Getter
public enum UIErrors {
   USER_LEVEL_BLOCKER_ERROR("Your login has been blocked, please contact compliance@naukri.com or call us at 0120-7102166"),
   COMPANY_LEVEL_BLOCKER_ERROR("Your login has been blocked, please contact compliance@naukri.com or call us at 0120-7102166"),
   INCORRECT_PASSWORD_ERROR("Incorrect username or password. If you are a Jobseeker, click here.");

    final String value;
    UIErrors(String value){
        this.value = value;
    }
}
