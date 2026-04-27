package com.qa.naukri.listeners;


import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.observer.ExtentObserver;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.qa.naukri.factory.PlaywrightFactory;
import com.qa.naukri.pages.GenericFunctionsLibrary;
import com.qa.naukri.utils.ReadWriteFile;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ExtentReportListeners implements ITestListener {
    Playwright playwright;
    Browser browser;
    BrowserContext browserContext;
    Page page;
    private static final String OUTPUT_FOLDER = "./target/";
    private static final String FILE_NAME = "ExtentReports.html";
    private static final String passedTestCasesFilePath = "./passTC.txt";
    private static ThreadLocal<Page> pageLocal = new ThreadLocal<>();
    public static String extentJS = "var div1 = document.createElement(\"div\");\n"
            + "div1.setAttribute(\"class\", \"left panel-name\");\n"
            + "var tooltipText = document.querySelector(\".card-footer small\").dataset.tooltip;\n"
            + "var paraText;\n"
            + "var backgroundColor;\n"
            + "if (tooltipText === \"100%\") {\n"
            + "    paraText = \"Congratulations 100% Passed\";\n"
            + "    backgroundColor = \"green\";\n"
            + "} else if (parseFloat(tooltipText) > 30) {\n"
            + "    paraText = tooltipText + \" Passed\";\n"
            + "    backgroundColor = \"#d06418\";\n"
            + "} else {\n"
            + "    paraText = tooltipText + \" Passed\";\n"
            + "    backgroundColor = \"red\";\n"
            + "}\n"
            + "var para = document.createTextNode(paraText);\n"
            + "div1.appendChild(para);\n"
            + "div1.style.textAlign = \"center\";\n"
            + "div1.style.backgroundColor = backgroundColor;\n"
            + "div1.style.borderRadius = \"10px\";\n"
            + "div1.style.width = \"fit-content\";\n"
            + "div1.style.margin = \"16px auto\";\n"
            + "div1.style.padding = \"4px 16px\";\n"
            + "div1.style.color = \"#f7f2f2\";\n"
            + "div1.style.fontWeight = \"500\";\n"
            + "div1.style.boxShadow = \"rgba(0, 0, 0, 0.16) 0px 1px 4px\";\n"
            + "var cardPanel = document.getElementsByClassName(\"test-list-tools\")[0];\n"
            + "cardPanel.insertAdjacentElement(\"afterend\", div1);";
    private static ExtentReports extent = init();
    public static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private static ExtentReports extentReports;
    GenericFunctionsLibrary generic = new GenericFunctionsLibrary();

    public ExtentReportListeners() {}

    public static void setPage(Page page) {
        pageLocal.set(page);
    }

    public static Page getPage() {
        return pageLocal.get();
    }

    public static List<Page> getPages() {
        return PlaywrightFactory.getBrowserContext().pages();
    }

    public static Page getLastPage() {
        List<Page> pages = getPages();
        return pages != null && !pages.isEmpty() ? pages.get(pages.size() - 1) : null;
    }

    private static ExtentReports init() {
        Path path = Paths.get(OUTPUT_FOLDER);
        if (!Files.exists(path, new LinkOption[0])) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        extentReports = new ExtentReports();
        ExtentSparkReporter reporter = new ExtentSparkReporter(OUTPUT_FOLDER + FILE_NAME);
        System.out.println("report name - " + OUTPUT_FOLDER + FILE_NAME);
        reporter.config().setReportName("Naukri Talent Pulse Automation Test Results");
        reporter.config().setJs(extentJS);
        extentReports.attachReporter(new ExtentObserver[]{reporter});
        extentReports.setSystemInfo("System", "Windows");
        extentReports.setSystemInfo("Author", "Naukri-DS-QA");
        extentReports.setSystemInfo("Build#", "1.1");
        extentReports.setSystemInfo("Team", "Talent Pulse");
        return extentReports;
    }

    public static ExtentTest getTest() {
        return test.get();
    }

    public static void setTest(ExtentTest testInstance) {
        test.set(testInstance);
    }

    public synchronized void onStart(ITestContext context) {
        System.out.println("Test suite started!");
    }

    public synchronized void onFinish(ITestContext context) {
        System.out.println("Test suite is ending!");
        extent.flush();
        test.remove();
    }

    public synchronized void onTestStart(ITestResult result) {
        System.out.print("In onTestStart");
        generic.startTraceViewer();
        String methodName = result.getMethod().getMethodName();
        String qualifiedName = result.getMethod().getQualifiedName();
        int last = qualifiedName.lastIndexOf(".");
        int mid = qualifiedName.substring(0, last).lastIndexOf(".");
        String className = qualifiedName.substring(mid + 1, last);
        System.out.println(methodName + " started!");
        ExtentTest extentTest = extent.createTest(methodName, result.getMethod().getDescription());
        extentTest.assignCategory(className);
        test.set(extentTest);
        test.get().getModel().setStartTime(getTime(result.getStartMillis()));
    }

    public synchronized void onTestSuccess(ITestResult result) {
        ITestContext context = result.getTestContext();
        if (context.getFailedTests().getResults(result.getMethod()).size() <= 0 &&
                context.getSkippedTests().getResults(result.getMethod()).size() <= 0) {
            System.out.println("Test " + result.getMethod().getMethodName() + " was never failed/skipped, no removal needed.");
        } else {
            System.out.println("Test " + result.getMethod().getMethodName() + " was previously failed/skipped, now removing...");
            context.getFailedTests().removeResult(result.getMethod());
            context.getSkippedTests().removeResult(result.getMethod());
        }

        // Skipped writing Jira info
        ReadWriteFile.writeInFile(result.getMethod().getMethodName(), passedTestCasesFilePath);

        try {
            generic.closeTraceViewer(result.getMethod().getMethodName());
        } catch (Exception e) {
            System.out.println("Failed on onTestSuccess >> generic.closeTraceViewer()");
        }

        System.out.println(result.getMethod().getMethodName() + " passed!");
        test.get().pass("Test passed");
        test.get().getModel().setEndTime(getTime(result.getEndMillis()));

        try {
            extent.flush();
        } catch (Exception e) {
            System.out.println("Failed on onTestSuccess extent.flush()");
        }

        try {
            test.remove();
        } catch (Exception e) {
            System.out.println("Failed on onTestSuccess test.remove()");
        }
    }

    public synchronized void onTestFailure(ITestResult result) {
        System.out.print("In onTestFailure");
        Page page = getLastPage();
        pageLocal.set(page);
        if (page == null) {
            System.out.println("No last page found, using page from pageLocal.");
            pageLocal.set(PlaywrightFactory.getPage());
            page = pageLocal.get();
        }

        if (page == null) {
            System.out.println("Page is still null. No action can be taken.");
        } else {
            try {
                generic.closeTraceViewer(result.getMethod().getMethodName());
            } catch (Exception e) {
                System.out.println("Failed on onTestFailure generic.closeTraceViewer()");
            }

            System.out.println(result.getMethod().getMethodName() + " failed!");

            try {
                test.get().fail(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(PlaywrightFactory.Base64Screenshot(page)).build());
            } catch (Exception e) {
                test.get().fail(result.getThrowable());
            }

            try {
                extent.flush();
            } catch (Exception e) {
                System.out.println("Failed onTestFailure extent.flush()");
            }

            test.remove();
        }
    }

    public synchronized void onTestSkipped(ITestResult result) {
        System.out.print("In onTestSkipped");
        Page page = getLastPage();
        if (page == null) {
            System.out.println("No last page found, using page from pageLocal.");
            pageLocal.set(PlaywrightFactory.getPage());
            page = pageLocal.get();
        }

        if (page == null) {
            System.out.println("Page is still null. No action can be taken.");
        } else {
            try {
                generic.closeTraceViewer(result.getMethod().getMethodName());
            } catch (Exception e) {
                System.out.println("Failed on onTestSkipped generic.closeTraceViewer()");
            }

            System.out.println(result.getMethod().getMethodName() + " skipped!");

            try {
                test.get().skip(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(PlaywrightFactory.Base64Screenshot(page)).build());
            } catch (Exception e) {
                test.get().skip(result.getThrowable());
            }

            test.get().getModel().setEndTime(getTime(result.getEndMillis()));

            try {
                extent.flush();
            } catch (Exception e) {
                System.out.println("Failed on onTestSkipped extent.flush()");
            }

            test.remove();
        }
    }

    private Date getTime(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        return calendar.getTime();
    }
}

