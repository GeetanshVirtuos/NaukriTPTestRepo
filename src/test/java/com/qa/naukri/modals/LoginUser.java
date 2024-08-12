package com.qa.naukri.modals;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginUser {
    String username;
    String password;
    String companyId;
    String userId;
    String phoneNumber;
    boolean resetPassword;
}
