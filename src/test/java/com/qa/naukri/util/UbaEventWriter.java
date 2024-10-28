package com.qa.naukri.util;


import com.qa.naukri.pages.DataFormatter;

import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.json.JSONObject;
import org.testng.asserts.SoftAssert;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

public class UbaEventWriter {

    public void writeUbaEvents(String UBAFilePath, JSONObject events, String testcaseName) throws IOException {

        FileInputStream fileInputStream = new FileInputStream(UBAFilePath);
        Workbook workbook = new HSSFWorkbook(fileInputStream);

        try {
            Sheet sheet = workbook.createSheet(testcaseName);
            List<String> eventNames = aggregateAllEventNamesPresentInUbaEvent(events);
            sheet = initilizeFirstRow(sheet);
            sheet = writeSubsequentRows(events, eventNames, sheet);
            writeWorkBookDataToAExcelFile(UBAFilePath, workbook, testcaseName);
        } catch (IllegalArgumentException exception) {
            System.err.println("UBA Sheet already exists for testcase: " + testcaseName + " hence will skip writing uba events!");
        }

    }

    private List<String> aggregateAllEventNamesPresentInUbaEvent(JSONObject events) {
        List<String> eventNames = new ArrayList<>();
        for (Object event : events.keySet()) {
            eventNames.add((String) event);
        }
        return eventNames;
    }

    private Sheet initilizeFirstRow(Sheet sheet) {
        Row firstRow = sheet.createRow(0);
        List<String> columnNames = List.of("Page Name", "Event Name", "Computed", "KeyNames", "Mandatory", "Channel", "Description", "Data Type", "Variable", "Values");
        for (int i = 0; i < columnNames.size(); i++) {
            firstRow.createCell(i).setCellValue(columnNames.get(i));
        }
        return sheet;
    }

    private void writeWorkBookDataToAExcelFile(String UBAFilePath, Workbook workbook, String testcaseName) {

        try (FileOutputStream fileOut = new FileOutputStream(UBAFilePath)) {
            workbook.write(fileOut);
            System.out.println("UBA file written successfully for Test case: " + testcaseName);
        } catch (IOException e) {
            e.printStackTrace();
        }
//        try {
//            workbook.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
    }

    private Sheet writeSubsequentRows(JSONObject events, List<String> eventNames, Sheet sheet) throws IOException {
        int rowNo = 1;
        Set<String> staticKeys = staticKeyNames();
        for (int i = 1; i <= eventNames.size() - 1; i++) {
            String eventName = eventNames.get(i);
            String pageName = events.getJSONArray(eventName).getJSONObject(0).get("pageName").toString();
            JSONObject actualEvent = events.getJSONArray(eventName).getJSONObject(0);

            for (Iterator it = actualEvent.keys(); it.hasNext(); ) {
                String key = (String) it.next();
                String eventValue = actualEvent.get(key).toString();
                if (eventValue == null || eventValue.isEmpty() || eventValue.equals("\"\"") || eventValue.equalsIgnoreCase("null"))
                    continue; // if event value is empty skip creating a row for it.
                Row row = sheet.createRow(rowNo++);
                row.createCell(0).setCellValue(pageName); // page name
                row.createCell(1).setCellValue(eventName);
                row.createCell(2).setCellValue(""); // computed
                row.createCell(3).setCellValue(key);
                row.createCell(4).setCellValue("true"); // isMandatory
                row.createCell(5).setCellValue("WEB");
                row.createCell(6).setCellValue(""); // Description
                row.createCell(7).setCellValue(actualEvent.get(key).getClass().getSimpleName()); // Data type
                row.createCell(8).setCellValue(staticKeys.contains(key) ? "no" : "yes"); // variable?
                row.createCell(9).setCellValue(actualEvent.get(key).toString()); // possible value
            }
        }
        return sheet;
    }

    private Set<String> staticKeyNames() throws IOException {
        Properties properties = new Properties();
        FileInputStream inputStream = new FileInputStream("src/test/resources/staticContent/UbaStaticKeys.properties");
        properties.load(inputStream);
        inputStream.close();
        Set<String> keyNameSet = new HashSet<>(properties.stringPropertyNames());
        return keyNameSet;
    }

    public Set<String> readUbaEventNames(String UBAFilePath, String testcaseName) {
        int eventNameIndexInSheets = 1;
        Set<String> eventNames = new HashSet<>();
        if (testcaseName.length() > 31)
            testcaseName = testcaseName.substring(0, 31); // testcaseName == ubaSheetName(can be only 31 char long hence trimmed).

        try {
            FileInputStream fis = new FileInputStream(UBAFilePath);
            HSSFWorkbook workbook = new HSSFWorkbook(fis);
            HSSFSheet sheet = workbook.getSheet(testcaseName);
            for (int i = 1; i < sheet.getPhysicalNumberOfRows(); i++) {
                String eventName = String.valueOf(sheet.getRow(i).getCell(eventNameIndexInSheets));
                eventNames.add(eventName);
            }
            //workbook.close();
            fis.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return eventNames;
    }

    public SoftAssert verifyUBAEvents(JSONObject data, String path, String testcaseName, boolean isStaging) throws Exception {
        SoftAssert softAssert = new SoftAssert();
        UbaEventWriter ubaEventWriter = new UbaEventWriter();
        if (testcaseName.length() > 31)
            testcaseName = testcaseName.substring(0, 31);// testcaseName == ubaSheetName(can be only 31 char long hence trimmed).
        Set<String> eventList = ubaEventWriter.readUbaEventNames(path, testcaseName);
        String message = "";
        for (String event : eventList) {
            if (!verifyUbaEvent(data, path, testcaseName, event, isStaging)) {
                message += event + " uba event for testcase: " + testcaseName + " failing.";
            }
        }
        if (!message.isEmpty()) {
            throw new IllegalStateException(message);
        }
        return softAssert;
    }

    public boolean verifyUbaEvent(JSONObject data, String path, String testcaseName, String eventName, boolean isStaging) throws InterruptedException, IOException {
        DataFormatter dataOps = new DataFormatter();
        JSONObject expectedData = dataOps.createExpectedData(path, testcaseName, eventName);
        String completeResults = dataOps.compareEventData(data, expectedData, testcaseName, path, eventName, "Stage", 0, "MNR_MNR");
        String expected;
        if (isStaging)
            expected = "|| collector service failed with the error message: null";
        else
            expected = "";
        boolean result = completeResults.replace(expected, "").equals("");
        if (!result)
            System.out.println("[UBA ERROR]:" + completeResults); // print failure messages.
        return result;
    }


}