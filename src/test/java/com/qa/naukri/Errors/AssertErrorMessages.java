package com.qa.naukri.Errors;


import lombok.Getter;

@Getter
public enum AssertErrorMessages {
    PHONE_NUMBER_NOT_PASSED_IN_PARAMETER("Please pass phone number in additional parameters"),
    GENERAL_EXCEPTION_PREFIX("Exception occurred due to : %s"),
    NOT_ABLE_TO_LOGIN_EXCEPTION("Error in login on MNR homepage for username: %s"),
    JSON_MAPPING_ERROR("Failed to MAP Json data due to : %s"),
    NOT_LOGGED_IN_ERROR("User not logged in after valid login in flow : %s"),
    LOGGED_IN_ERROR("User is able to logged  in after invalid login in flow : %s"),
    PASSWORD_EXPIRED_MESSAGE_NOT_SHOWN_ERROR("Password Expired Message and page is not shown for the flow : %s"),
    PASS_COMPANY_ID_USER_ID_IN_PARAMETERS_ERROR("Password companyId and userId in additional parameters in java"),
    RESEND_LIMIT_BREACH_ERROR_IS_SHOWN("Resend Limit breach error is shown after try count of : %s"),
    RESEND_LIMIT_BREACH_ERROR_NOT_SHOWN("Resend Limit breach error is not shown after breaching resend count of %s"),
    RESEND_VERIFICATION_BREACH_ERROR_NOT_SHOWN("Verification Limit breach error is not shown after breaching resend count of %s"),
    OTP_SEND_SUCCESS_MESSAGE_NOT_SHOWN_ERROR("OTP Successfully sent error not shown to the user for resend count : %s"),
    INCORRECT_OTP_ERROR_NOT_SHOWN("Incorrect OTP error not shown on retry count : %s"),
    USER_LEVEL_BLOCKER_ERROR_NOT_SHOWN("User level blocker error is not shown on the ui"),
    COMPANY_LEVEL_BLOCKER_ERROR_NOT_SHOWN("Company level blocker error is not shown on the ui"),
    INCORRECT_PASSWORD_ERROR_NOT_SHOWN("Incorrect password error is not shown on the ui");

    final String value;
    AssertErrorMessages(String value){
        this.value = value;
    }
}
