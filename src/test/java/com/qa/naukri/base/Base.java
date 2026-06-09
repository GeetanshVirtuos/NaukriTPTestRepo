package com.qa.naukri.base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.SameSiteAttribute;

import org.json.JSONArray;
import org.json.JSONObject;

import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.pages.UrlProviderPage;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Base {
    protected Page page;
    Browser.NewContextOptions newContextOptions;
    protected PlaywrightFactory playwrightFactory;
    static Properties prop;
    protected Boolean fastLogin = false; // Skips normal login and uses premium cookie

    public Base(){
        newContextOptions = new Browser.NewContextOptions();
        playwrightFactory = new PlaywrightFactory();
    }
    @BeforeSuite
    public void createConfigFile() {
        String seleniumExecution = System.getenv("seleniumExecution");
        String username = System.getProperty("user.name");
        System.out.println("Logged-in username: " + username);
        System.out.println("seleniumExecution is " + seleniumExecution);
        if (seleniumExecution == null) {
            Properties prop = new Properties();
            try {
                Properties configProp = UrlProviderPage.loadPropertiesFile();
                String testorLive = configProp.getProperty("TestorLive");
                try (FileOutputStream output = new FileOutputStream("env.properties")) {
                    prop.setProperty("TestorLive", testorLive);
                    prop.setProperty("username", username);
                    prop.store(output, "Test Configuration Properties");
                    System.out.println("env.properties file created successfully.");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    protected static Properties initProp()
    {
        try {
            FileInputStream ip = new FileInputStream("./Config.properties");
            prop = new Properties();
            prop.load(ip);
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }catch(Exception e) {
            e.printStackTrace();
        }
        return prop;
    }

    protected void addCookiesFromJson(String cookieJson, Page page) {
        if (cookieJson == null || cookieJson.trim().isEmpty()) {
            throw new IllegalArgumentException("premiumCookie is not configured in Config.properties");
        }

        // Properties file stores the value as "[{...}]" with wrapping quotes — strip them
        String json = cookieJson.trim();
        if (json.startsWith("\"") && json.endsWith("\"")) {
            json = json.substring(1, json.length() - 1);
        }

        JSONArray arr = new JSONArray(json);
        List<Cookie> cookies = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject c = arr.getJSONObject(i);
            Cookie cookie = new Cookie(c.getString("name"), c.optString("value", ""))
                    .setDomain(c.optString("domain", ".naukri.com"))
                    .setPath(c.optString("path", "/"))
                    .setExpires(c.optDouble("expirationDate", -1))
                    .setHttpOnly(c.optBoolean("httpOnly", false))
                    .setSecure(c.optBoolean("secure", false));

            if (!c.isNull("sameSite")) {
                try {
                    cookie.setSameSite(SameSiteAttribute.valueOf(c.getString("sameSite").toUpperCase(Locale.ENGLISH)));
                } catch (IllegalArgumentException ignored) {
                    // Unknown sameSite value from Chrome (e.g. "no_restriction") — skip it
                }
            }

            cookies.add(cookie);
        }

        try{
            page.context().addCookies(cookies);
            cookies.forEach(c -> System.out.println("  " + c.name + "=" + c.value + " [domain=" + c.domain + "]"));
            System.out.println("Cookies added successfully: " + cookies.size() + " cookies");
        } catch (Exception e){
            System.out.println("Error adding cookies: " + e);
        }
    }    
}
