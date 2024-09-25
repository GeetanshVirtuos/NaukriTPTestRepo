package com.qa.naukri.pages;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.LoadState;
import org.testng.Assert;

import javax.ws.rs.NotFoundException;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.logging.Logger;

public class UrlProviderPage {



    static final int minWaitTime = 2000;
    static final Page.WaitForLoadStateOptions wait = new Page.WaitForLoadStateOptions().setTimeout((double) 10000 * 5);
    private static final Logger logger =
            Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    public static Properties loadPropertiesFile() throws FileNotFoundException{
        InputStream input = null;
        try {
            input = Files.newInputStream(Paths.get("Config.properties"));
            Properties prop = new Properties();
            prop.load(input);
            return prop;
        } catch (IOException e) {
            throw new FileNotFoundException("Failed to read Config file");
        }
    }

    public static GenericFunctionsLibrary returnGenericFunctionWithPage(Page page){
        GenericFunctionsLibrary generic = new GenericFunctionsLibrary();
        generic.page = page;
        return  generic;
    }

    public static String printReasonForFailure(Exception e){
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String message  =  "Failed due to start/stop the driver due to : "
                + e.getMessage()
                + "Complete Stack Trace is : \n"
                + sw;
        logger.info(message);
        return message;
    }


     public static String printReasonForFailureTestcase(Exception e){
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String message =  "Failed test case due to : "
                + e.getMessage()
                + "Complete Stack Trace is : \n"
                + sw;
        logger.info(message);
        return message;
    }




   public static void logMessage(String message){
       logger.info(message);
    }

    public static void setHeader(Page page,String path,String headerKey,String headerValue){
        page.route(path,route -> {
            Map<String, String> headers = new HashMap<>(route.request().headers());
            if(headers.containsKey(headerKey)){
                if(headers.get(headerKey)==null||headers.get(headerKey).equals("null")){
                    headers.remove(headerKey);
                    headers.put(headerKey, headerValue);
                }
            }else{
                headers.put(headerKey, headerValue);
            }
            route.fallback(new Route.FallbackOptions().setHeaders(headers));
        });
    }

    public static void exactMatchUrl(Page page,String url){
        Assert.assertEquals(page.url(),url, "Expected url: " + url + "\nActual Url: "+page.url());
    }

    public static void checkIfCookieExists(Page page,String cookieName) throws NotFoundException {
        boolean isCookiePresent = page.context().cookies().stream().anyMatch((cookie -> Objects.equals(cookie.name, cookieName)));
        if(!isCookiePresent){
            throw new NotFoundException("Cookie name: "+cookieName+" is not present");
        }

    }

    public static void waitForPage(Page page) {
        page.waitForTimeout(minWaitTime);
        page.waitForLoadState(LoadState.NETWORKIDLE, wait);

    }
}
