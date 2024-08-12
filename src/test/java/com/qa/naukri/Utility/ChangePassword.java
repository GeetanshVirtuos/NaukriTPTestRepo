package com.qa.naukri.Utility;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import com.qa.naukri.modals.LoginUser;
import com.qa.naukri.pages.UrlProviderPage;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ChangePassword{
    Page page;
    public RequestSpecification Request;
    public ChangePassword(Page page){
        Request = RestAssured.given();
        this.page = page;

    }

    public ChangePassword(){

    }
    /*
     * The Method is to change the password by directly hitting the change password api
     * Author : Sumant Kumar Choudhary
     */
    public boolean changePassword(String password,String newPassword){
        Optional<Cookie> didCookie = page
                .context()
                .cookies()
                .stream()
                .filter(cookie -> cookie.name.equals("_did")).findFirst();
        Optional<Cookie> UNIDCookie = page
                .context()
                .cookies()
                .stream()
                .filter(cookie -> cookie.name.equals("UNID")).findFirst();


        String did = didCookie.isPresent() ?  didCookie.get().value : "";
        String UNID = UNIDCookie.isPresent() ?  UNIDCookie.get().value : "";
        String userAgentOfDevice = page.evaluate("navigator.userAgent").toString();
        Response res = Request
                .baseUri("https://recruit.naukri.com/")
                .header("User-Agent", "user-agent: "+userAgentOfDevice)
                .header("referer", "https://recruit.naukri.com/company/password")
                .header("authority","https://recruit.naukri.com")
                .header("cookie", "_did=" + did + ";UNID=" + UNID + ";")
                .header("content-type","application/x-www-form-urlencoded")
                .contentType(ContentType.URLENC)
                .accept("*/*")
                .formParam("oldPass",password)
                .formParam("newPass",newPassword)
                .formParam("conPass",newPassword)
                .post("company/savepass");


        if(res == null)
            return false;
        UrlProviderPage.logMessage("Change Password Status code is "  + res.getStatusCode());
        UrlProviderPage.logMessage("Change Password Request body is "  + res.getBody().asString());
        UrlProviderPage.logMessage("UNID : " + UNID);
        UrlProviderPage.logMessage("did : " + did);
        return res.getStatusCode() == 302
                && res.getBody().asString().contains("url=https://recruit.naukri.com/?isUpdated=true");
    }

    /*
     * The Method is to change the password by directly hitting the change password api 4 times and set it back to normal
     * Author : Sumant Kumar Choudhary
     */
    public void ChangePasswordToNormal(String username, String password){
        for(int cycle = 1 ; cycle <= 3 ; cycle++){
            String oldPassword = getOldPassword(password,cycle);
            String newCyclePassword = password+"_"+cycle;
            UrlProviderPage.logMessage("Changing password for " + username + ":" + cycle);
            boolean isPasswordChanged = changePassword(oldPassword,newCyclePassword);
            if(!isPasswordChanged) isPasswordChanged = changePassword(password,newCyclePassword);

            if(!isPasswordChanged) {
                UrlProviderPage.logMessage("Failed to change password for :" + username + " old password : " + oldPassword + " Failed to change it to:"+newCyclePassword);
                return;
            }
        }
        UrlProviderPage.logMessage("Changing password for " + username + "back to original");
        boolean isPasswordChanged = changePassword(password+"_3",password);
        if(!isPasswordChanged) isPasswordChanged = changePassword(password+"_3",password);
        if(!isPasswordChanged){
            UrlProviderPage.logMessage("Failed to change password for :" + username + " old password : " + password+"_3" + " Failed to change it to:"+password);
        }
    }

    String getOldPassword(String password,int cycle){
        String resultPassword = "";
        switch (cycle){
            case 1 : resultPassword = password; break;
            case 2 : resultPassword =  password+"_1"; break;
            case 3 : resultPassword =  password+"_2"; break;
            default:
                Assert.fail("Invalid input");
        }
        return resultPassword;
    }

    public boolean rawChangePasswordForSubUser(String id,String password, Map<String,String>cookies){
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            String baseUrl = "https://recruit.naukri.com/company/changepass";
            String body = String.format("id=%s&userId=%s&changepassword=%s&changeconfpass=%s",id,id,URLEncoder.encode(password),URLEncoder.encode(password));
            Map<String,String>headers = objectMapper.readValue("{\n" +
                    "    \"content-type\":\"application/x-www-form-urlencoded; charset=UTF-8\",\n" +
                    "    \"user-agent\":\"PostmanRuntime/7.40.0\"\n" +
                    "}", new TypeReference<Map<String, String>>() {});
            Response response = RestAssured
                    .given()
                    .headers(headers)
                    .body(body)
                    .cookies(cookies)
                    .when()
                    .post(baseUrl);
            return response.getStatusCode() == 200 && response.getBody().asString().equals("{\"statusCode\":1,\"msg\":\"password changed successfully\"}");
        }catch (Exception e){
            return false;
        }
    }

    public boolean changePasswordForUser(LoginUser user,Map<String,String>cookies){
        try{
            boolean passwordChanged = true;
            if(!user.getUserId().isEmpty() && !user.getPassword().isEmpty()){
                for(int count=1;count<=4;count++){
                    String id = user.getUserId();
                    String password = user.getPassword() + (count!=4 ? "_" + count : "");
                    passwordChanged = rawChangePasswordForSubUser(id,password,cookies);
                    if(!passwordChanged){
                        UrlProviderPage.logMessage(String.format("Failed to change password for the username: %s password: %s oldPassword: %s %n",user.getUserId(),password,user.getPassword()));
                        return passwordChanged;
                    }else{
                        UrlProviderPage.logMessage(String.format("Changed password for the username: %s in count %s",user.getUserId(),count));
                    }

                }
                return passwordChanged;
            }else{
                return false;
            }
        }catch (Exception e){
            UrlProviderPage.printReasonForFailure(e);
            return false;
        }
    }

    public List<LoginUser> changePasswordForSubUsers(List<LoginUser>loginUsers, Map<String,String>cookies){
        List<LoginUser> failedUserList = new ArrayList<>();
        loginUsers.forEach(user->{
            if (user.isResetPassword()){
                boolean isFailed = !changePasswordForUser(user,cookies);
                if(isFailed){
                    failedUserList.add(user);
                }
            }
        });
        return failedUserList;
    }



}