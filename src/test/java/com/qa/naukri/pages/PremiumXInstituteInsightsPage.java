package com.qa.naukri.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * PremiumX Talent Insights — Institute tab ({@code /v3/premiumx/insights/institute}).
 */
public class PremiumXInstituteInsightsPage {

    GenericFunctionsLibrary generic;
    Page page;

    public PremiumXInstituteInsightsPage(GenericFunctionsLibrary generic, Page page) {
        this.generic = generic;
        this.page = page;
        generic.page = page;
    }

    private final String overviewCount = "//h3[text()=\"Total Candidates\"]/following-sibling::h1";
    private final String totalProfilesAIText = "//span[contains(normalize-space(), \"+ Premium profiles\")]";
    private final String talentInsightsInstituteNav =
            "//nav[@aria-label='Talent insights']//a[contains(@href,'/insights/institute')]";
    private final String instituteDistributionTable =
            "(//ul[contains(@class,'TableComponent')][.//li[contains(@class,'table-header-row')]"
                    + "//*[contains(normalize-space(.),'Institute')]])[1]";
    private final String paginationPage10 = "//button[@data-testid='pagination-10']";

    // Sort-by dropdown
    private final String sortByDropdownBtn =
            "//button[@data-testid='sort-by-menu-dropdown-button']";
    private final String sortByAIRelevanceOption =
            "//div[@role='listbox']//span[normalize-space()='AI-relevance']";

    // Page-size dropdown
    private final String pageSizeDropdownBtn =
            "//button[@data-testid='pagination-menu-dropdown-button']";
    private final String pageSize50Option =
            "//ul//li[normalize-space()='50']";

    // Pagination page 2
    private final String paginationPage2 =
            "//button[@data-testid='pagination-2']";

    public void clickTalentInsightsInstituteNav() {
        generic.waitForSelector(page, overviewCount);
        generic.waitForSelector(page, talentInsightsInstituteNav);
        generic.click(page, talentInsightsInstituteNav);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    public int getTotalCandidatesFromAIHeader() {
        String text = page.locator(totalProfilesAIText).first().textContent();
        return extractNumber(text);
    }

    private Locator distributionTable() {
        return page.locator("xpath=" + instituteDistributionTable);
    }

    public String getDistributionTableFirstDataRowTitle() {
        Locator row = distributionTable().locator("li.table-data-row").first();
        Locator titled = row.locator("[title]").first();
        String title = titled.getAttribute("title");
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return titled.textContent().trim();
    }

    public double getDistributionTableFirstDataRowCandidatePercentage() {
        Locator row = distributionTable().locator("li.table-data-row").first();
        return extractPercentageFlexible(row.innerText());
    }

    public void clickDistributionTableFirstDataRow() {
        distributionTable().locator("li.table-data-row").first().click();
    }

    public String getDistributionTableLastDataRowTitleOnCurrentPage() {
        Locator row = distributionTable().locator("li.table-data-row").last();
        Locator titled = row.locator("[title]").first();
        String title = titled.getAttribute("title");
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        return titled.textContent().trim();
    }

    public double getDistributionTableLastDataRowCandidatePercentageOnCurrentPage() {
        Locator row = distributionTable().locator("li.table-data-row").last();
        return extractPercentageFlexible(row.innerText());
    }

    public void clickDistributionTableLastDataRowOnCurrentPage() {
        distributionTable().locator("li.table-data-row").last().click();
    }

    public void clickDistributionTableLastPaginationPage() {
        generic.click(page, paginationPage10);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    public int getExpectedCountFromPercentage(int totalCandidates, double percentage) {
        return (int) Math.round((totalCandidates * percentage) / 100.0);
    }

    /**
     * Opens the "Sort by" dropdown and selects the "AI-relevance" option.
     * Waits for the table to re-render after selection.
     */
    public void selectSortByAIRelevance() {
        generic.click(page, sortByDropdownBtn);
        generic.waitForSelector(page, sortByAIRelevanceOption);
        generic.click(page, sortByAIRelevanceOption);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /**
     * Opens the page-size dropdown and selects 50 results per page.
     * Waits for the table to re-render after selection.
     */
    public void selectPageSize50() {
        generic.click(page, pageSizeDropdownBtn);
        generic.waitForSelector(page, pageSize50Option);
        generic.click(page, pageSize50Option);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /**
     * Reads the institute name (from the {@code title} attribute) of every data row
     * currently visible in the table and returns them in display order.
     */
    public List<String> readAllInstituteNamesOnCurrentPage() {
        Locator rows = distributionTable().locator("li.table-data-row");
        rows.first().waitFor();
        int count = rows.count();
        List<String> names = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            Locator titled = rows.nth(i).locator("[title]").first();
            String title = titled.getAttribute("title");
            names.add(title != null && !title.isBlank() ? title.trim() : titled.textContent().trim());
        }
        return names;
    }

    /**
     * Clicks pagination page 2 and waits for the table to load.
     */
    public void clickPaginationPage2() {
        generic.click(page, paginationPage2);
        distributionTable().locator("li.table-data-row").first().waitFor();
    }

    /**
     * Returns the full premium-institute list as a {@link HashSet} for O(1) membership checks.
     */
    public Set<String> getPremiumInstitutesSet() {
        return new HashSet<>(PREMIUM_INSTITUTES);
    }

    static int extractNumber(String text) {
        text = text.trim().toUpperCase();
        text = text.split("\\s+")[0];

        if (text.contains("L")) {
            String numberPart = text.replaceAll("[^0-9.]", "");
            double value = Double.parseDouble(numberPart);
            return (int) (value * 100000);
        }

        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    private double extractPercentageFlexible(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Empty percentage text");
        }
        String text = raw.trim().replace(",", "");
        if (text.contains("<") && text.contains("%")) {
            Matcher lt = Pattern.compile("<\\s*(\\d+(\\.\\d+)?)\\s*%").matcher(text);
            if (lt.find()) {
                return Double.parseDouble(lt.group(1));
            }
            return 0.5;
        }
        Matcher m = Pattern.compile("(\\d+(\\.\\d+)?)\\s*%").matcher(text);
        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        throw new IllegalArgumentException("Could not parse percentage from: " + raw);
    }

    /**
     * Dummy helper — all unique institute names from {@code rough/prem_clg_pg.json} and
     * {@code rough/prem_clg_ug.json} (null and duplicate values excluded).
     */
    public List<String> getAllPremiumInstitutes() {
        return PREMIUM_INSTITUTES;
    }

    private static final List<String> PREMIUM_INSTITUTES = Collections.unmodifiableList(Arrays.asList(
            "AB Shetty Memorial Institute of Dental Sciences, Mangalore",
            "Aligarh Muslim University (AMU)",
            "All India Institute of Medical Sciences (AIIMS), Bathinda",
            "All India Institute of Medical Sciences (AIIMS), Bhopal",
            "All India Institute of Medical Sciences (AIIMS), Bhubaneswar",
            "All India Institute of Medical Sciences (AIIMS), Bibinagar",
            "All India Institute of Medical Sciences (AIIMS), Bilaspur",
            "All India Institute of Medical Sciences (AIIMS), Deoghar",
            "All India Institute of Medical Sciences (AIIMS), Gorakhpur",
            "All India Institute of Medical Sciences (AIIMS), Jodhpur",
            "All India Institute of Medical Sciences (AIIMS), Kalyani",
            "All India Institute of Medical Sciences (AIIMS), Mangalagiri",
            "All India Institute of Medical Sciences (AIIMS), Nagpur",
            "All India Institute of Medical Sciences (AIIMS), Raebareli",
            "All India Institute of Medical Sciences (AIIMS), Raipur",
            "All India Institute of Medical Sciences (AIIMS), Rishikesh",
            "All India Institute of Medical Sciences, Delhi",
            "All India Institute of Medical Sciences, Patna",
            "Allahabad University",
            "Alliance Manchester Business School, UK",
            "Amrita Institute of Medical Sciences & Research Centre, Kochi",
            "Armed Forces Medical College, Pune",
            "Army Institute of Hotel Management and Catering Technology, Bangalore",
            "Atma Ram Sanatan Dharma College, Delhi",
            "Australian Graduate School of Management, Australia",
            "B J Medical College, Pune",
            "Banaras Hindu University, Varanasi",
            "Bangalore Medical College and Research Institute",
            "Birla Institute of Technology and Science, Pilani",
            "Birla Institute of Technology, Ranchi",
            "BMS College of Architecture, Bengaluru",
            "California Institute of Technology, United States",
            "Cambridge Judge Business School, UK",
            "Carnegie Mellon University, United States",
            "Centre For Environmental Planning and Technology, Ahmedabad",
            "Chanakya National Law University, Patna",
            "Chandigarh College of Architecture, Chandigarh",
            "Chicago Booth, US",
            "China Europe International Business School, China",
            "Chinese University of Hong Kong Business School, China",
            "Christ College Institute of Management, Bangalore",
            "Christ University, Bangalore",
            "Christian Dental College, Ludhiana",
            "Christian Medical College & Hospital, Ludhiana",
            "Christian Medical College, Vellore",
            "City University, UK",
            "College of Veterinary and Animal Science, Palampur",
            "College of Veterinary Science and Animal Husbandry, Anand",
            "College of Veterinary Science and Animal Husbandry, Jabalpur",
            "Columbia Business School, US",
            "Columbia University, United States",
            "Cornell University, United States",
            "Cranfield School of Management, UK",
            "Dartmouth College Tuck, US",
            "Daulat Ram College, Delhi",
            "Deen Dayal Upadhyaya College, Delhi",
            "Delft University of Technology, Netherlands",
            "Delhi College of Arts and Commerce, Delhi",
            "Delhi Technological University",
            "Dr BR Ambedkar National Institute of Technology, Jalandhar",
            "Dr. D. Y. Patil Vidyapeeth, Pune",
            "Dr. MGR Educational and Research Institute, Chennai",
            "Dr. Ram Manohar Lohiya National Law University, Lucknow",
            "Duke University, US",
            "Ecole Polytechnique Federale de Lausanne, Switzerland",
            "Emory University, US",
            "Esade Business School, Spain",
            "ETH Zurich - Swiss Federal Institute of Technology Zurich, Switzerland",
            "Faculty of LAW, Delhi University",
            "Faculty Of Management Studies, Delhi",
            "Footwear Design and Development Institute, Noida",
            "Fore School of Management (FSM), Delhi",
            "Gargi College, Delhi",
            "Garware Institute of Career Education & Development, Mumbai",
            "Georgetown University's McDonough School of Business, US",
            "Georgia Institute of Technology, US",
            "Goa Institute of Management, Sattari",
            "Grant Medical College, Mumbai",
            "Great Lakes Institute of Management",
            "Gujarat National Law University, Gandhinagar",
            "Guru Angad Dev Veterinary & Animal Sciences University, Ludhiana",
            "Guru Gobind Singh Indraprastha University (GGSIU)",
            "Hansraj College, DU",
            "Harvard Business School, US",
            "HEC Paris, France",
            "Hindu College, DU",
            "Hong Kong University of Science and Technology, Hong Kong",
            "Hong Kong UST Business School, Hong Kong",
            "IE Business School, Spain",
            "IESE Business School, Spain",
            "IMD, Switzerland",
            "Imperial College Business School, UK",
            "Imperial College London, UK",
            "Indian Institute of Engineering Science and Technology, Shibpur",
            "Indian Institute of Foreign Trade, Delhi",
            "Indian Institute of Hotel Management, Bhopal",
            "Indian Institute of Information Technology (IIIT), Agartala",
            "Indian Institute of Information Technology (IIIT), Bhagalpur",
            "Indian Institute of Information Technology (IIIT), Bhopal",
            "Indian Institute of Information Technology (IIIT), Guwahati",
            "Indian Institute of Information Technology (IIIT), Kalyani",
            "Indian Institute of Information Technology (IIIT), Kota",
            "Indian Institute of Information Technology (IIIT), Kottayam",
            "Indian Institute of Information Technology (IIIT), Lucknow",
            "Indian Institute of Information Technology (IIIT), Manipur",
            "Indian Institute of Information Technology (IIIT), Nagpur",
            "Indian Institute of Information Technology (IIIT), Pune",
            "Indian Institute of Information Technology (IIIT), Raichur",
            "Indian Institute of Information Technology (IIIT), Ranchi",
            "Indian Institute of Information Technology (IIIT), Sri City",
            "Indian Institute of Information Technology (IIIT), Surat",
            "Indian Institute of Information Technology (IIIT), Tiruchirappalli",
            "Indian Institute of Information Technology (IIIT), Una",
            "Indian Institute of Information Technology (IIIT), Vadodara",
            "Indian Institute of Information Technology, Dharwad",
            "Indian Institute of Management (IIM), Amritsar",
            "Indian Institute of Management (IIM), Gaya",
            "Indian Institute of Management (IIM), Nagpur",
            "Indian Institute of Management (IIM), Ranchi",
            "Indian Institute of Management (IIM), Sambalpur",
            "Indian Institute of Management (IIM), Sirmaur",
            "Indian Institute of Management (IIM), Visakhapatnam",
            "Indian Institute of Management, Ahmedabad",
            "Indian Institute of Management, Bangalore",
            "Indian Institute of Management, Indore",
            "Indian Institute of Management, Jammu",
            "Indian Institute of Management, Kashipur",
            "Indian Institute of Management, Kolkata",
            "Indian Institute of Management, Kozhikode",
            "Indian Institute of Management, Lucknow",
            "Indian Institute of Management, Mumbai",
            "Indian Institute of Management, Raipur",
            "Indian Institute of Management, Rohtak",
            "Indian Institute of Management, Shillong",
            "Indian Institute of Management, Tiruchirappalli",
            "Indian Institute of Management, Udaipur",
            "Indian Institute of Science, Bangalore",
            "Indian Institute of Technology - Banaras Hindu University (IIT BHU), Varanasi",
            "Indian Institute of Technology (IIT), Jammu",
            "Indian Institute of Technology (IIT), Palakkad",
            "Indian Institute of Technology (IIT), Tirupati",
            "Indian Institute of Technology Indian School of Mines, Dhanbad",
            "Indian Institute of Technology, Bhuvaneshwar",
            "Indian Institute of Technology, Chennai",
            "Indian Institute of Technology, Delhi",
            "Indian Institute of Technology, Gandhinagar",
            "Indian Institute of Technology, Guwahati",
            "Indian Institute of Technology, Hyderabad",
            "Indian Institute of Technology, Indore",
            "Indian Institute of Technology, Jodhpur",
            "Indian Institute of Technology, Kanpur",
            "Indian Institute of Technology, Kharagpur",
            "Indian Institute of Technology, Mandi",
            "Indian Institute of Technology, Mumbai",
            "Indian Institute of Technology, Patna",
            "Indian Institute of Technology, Roorkee",
            "Indian Institute of Technology, Ropar",
            "Indian Law Society Law College, Pune",
            "Indian School of Business, Hyderabad",
            "Indian Statistical Institute (ISI), Delhi",
            "Indian Veterinary Research Institute, Izatnagar",
            "INSEAD, France",
            "Institute of Chartered Accountants of India",
            "Institute of Hotel Management",
            "Institute of Hotel Management (Catering Technology & Applied Nutrition), Bhuvaneshwar",
            "Institute of Hotel Management Catering & Nutrition, Pusa, Delhi",
            "Institute of Hotel Management Catering Technology and Applied Nutrition, Goa",
            "Institute of Hotel Management, Ahmedabad",
            "Institute of Hotel Management, Aurangabad",
            "Institute of Hotel Management, Bangalore",
            "Institute of Hotel Management, Chandigarh",
            "Institute of Hotel Management, Chennai",
            "Institute of Hotel Management, Dehradun",
            "Institute of Hotel Management, Gurdaspur",
            "Institute of Hotel Management, Hyderabad",
            "Institute of Hotel Management, Kolkata",
            "Institute of Hotel Management, Lucknow",
            "Institute of Hotel Management, Pune",
            "Institute of Hotel Management, Shimla",
            "Institute of Medical Sciences, Varanasi",
            "Institute of Post Graduate Medical Education & Research, Kolkata",
            "International Institute of Information Technology, Allahabad",
            "International Institute of Information Technology, Bangalore",
            "International Institute of Information Technology, Hyderabad",
            "International Institute of Information Technology, Kolkata",
            "International Management Institute, Delhi",
            "Jamia Milia Islamia (JMI)",
            "Jamnalal Bajaj Institute of Management Studies (JBIMS), Mumbai",
            "Jawaharlal Institute of Postgraduate Medical Education and Research, Pondicherry",
            "Jawaharlal Nehru Architecture and Fine Arts University, Hyderabad",
            "JJ Institute of Applied Art, Mumbai",
            "K J Somaiya College of Arts & Commerce, Mumbai",
            "K.J. Somaiya Institute of Management Studies and Research, Mumbai",
            "Karnataka Veterinary Animal and Fisheries Sciences University, Bidar",
            "Kasturba Medical College, Manipal",
            "Kellogg School of Management, US",
            "King Edward Memorial Hospital and Seth Gordhandas Sunderdas Medical College, Mumbai",
            "King George's Medical University",
            "Kirori Mal College, Delhi",
            "Korea Advanced Institute of Science and Technology, South Korea",
            "KTH Royal Institute of Technology, Sweden",
            "KU Leuven, Belgium",
            "Kyoto University, Japan",
            "Lady Hardinge Medical College, DU",
            "Lady Irwin College, Delhi",
            "Lady Shri Ram College For Women, DU",
            "London Business School, UK",
            "Loyola College, Chennai",
            "M S Ramaiah Medical College, Bangalore",
            "M. S. Ramaiah University of Applied Sciences, Faculty of Engineering and Technology",
            "Madras Christian College",
            "Madras Medical College",
            "MAEER's MIT Institute of Design, Pune",
            "Maharashtra National Law University, Nagpur, Nagpur",
            "Malviya National Institute of Technology, Jaipur",
            "Management Development Institute, Gurgaon",
            "Manipal Institute of Communication, Manipal",
            "Manipal School of Architecture and Planning, Udupi",
            "Maryland Smith, US",
            "Massachusetts Institute of Technology, US",
            "Maulana Azad Institute of Dental Sciences, New Delhi",
            "Maulana Azad Medical College, DU",
            "Maulana Azad National Institute of Technology, Bhopal",
            "McCombs School of Business, US",
            "Medical College & Hospital, Kolkata",
            "Melbourne Business School, Australia",
            "Mica, Ahmadabad",
            "Miranda House, DU",
            "MIT Sloan School of Management, US",
            "Mithibai College of Arts, Mumbai",
            "Monash University, Australia",
            "Motilal Nehru National Institute of Technology, Allahabad",
            "Mount Carmel College, Bangalore",
            "Mudra Institute of Communications, Ahmedabad",
            "Nanyang Business School, Singapore",
            "Nanyang Technological University, Singapore",
            "Narsee Monjee Institute Of Management Studies, Mumbai",
            "National Academy of Legal Studies and Research University, Hyderabad",
            "National Institute of Design (NID), Andhra Pradesh",
            "National Institute of Design (NID), Assam",
            "National Institute of Design (NID), Haryana",
            "National Institute of Design (NID), Madhya Pradesh",
            "National Institute of Design, Ahmedabad",
            "National Institute of Design, Bangalore",
            "National Institute of Fashion Technology",
            "National Institute of Mental Health and Neuro Sciences, Bangalore",
            "National Institute of Pharmaceutical Education and Research (NIPER), Guwahati",
            "National Institute of Pharmaceutical Education and Research (NIPER), Hyderabad",
            "National Institute of Pharmaceutical Education and Research, Mohali",
            "National Institute of Technology (NIT), Other",
            "National Institute of Technology, Agartala",
            "National Institute of Technology, Arunachal Pradesh",
            "National Institute of Technology, Calicut",
            "National Institute of Technology, Delhi",
            "National Institute of Technology, Durgapur",
            "National Institute of Technology, Goa",
            "National Institute of Technology, Hamirpur",
            "National Institute of Technology, Jamshedpur",
            "National Institute of Technology, Kurukshetra",
            "National Institute of Technology, Manipur",
            "National Institute of Technology, Meghalaya",
            "National Institute of Technology, Mizoram",
            "National Institute of Technology, Nagaland",
            "National Institute of Technology, Patna",
            "National Institute of Technology, Puducherry, Pondicherry",
            "National Institute of Technology, Raipur",
            "National Institute of Technology, Rourkela",
            "National Institute of Technology, Sikkim",
            "National Institute of Technology, Silchar",
            "National Institute of Technology, Srinagar, Jammu and Kashmir",
            "National Institute of Technology, Srinagar, Uttarakhand",
            "National Institute of Technology, Suratkal",
            "National Institute of Technology, Tiruchirappalli",
            "National Institute of Technology, Warangal",
            "National Law Institute University, Bhopal",
            "National Law School of India University, Bangalore",
            "National Law University, Cuttack, Cuttack",
            "National Law University, Jodhpur",
            "National Law University, New Delhi",
            "National University of Singapore Business School, Singapore",
            "National University of Singapore, Singapore",
            "National University of Study and Research in Law, Ranchi",
            "Netaji Subhas University (NSIBM), Jamshedpur",
            "Netaji Subhas University of Technology",
            "New York University Stern School of Business, US",
            "Nil Ratan Sircar Medical College & Hospital, Kolkata",
            "Nirma University, Ahmedabad",
            "Northwestern University, US",
            "Osmania Medical College, Hyderabad",
            "Peking University, China",
            "Pohang University of Science and Technology, South Korea",
            "Postgraduate Institute of Medical Education and Research, Chandigarh",
            "Presidency College, Chennai",
            "Princeton University, US",
            "PSG College of Arts & Science, Coimbatore",
            "PSGR Krishnammal College for Women, Coimbatore",
            "Purdue University, US",
            "Rajasthan University of Veterinary and Animal Sciences, Bikaner",
            "Rajiv Gandhi National Institute of Youth Development (RGNIYD), Sriperumbudur",
            "Ramakrishna Mission Vivekananda Centenary College, Khardaha",
            "Ramjas College, DU",
            "Rice University, US",
            "Ross School of Business, US",
            "Rotman School of Management, Canada",
            "Rotterdam School of Management, Erasmus University, Netherlands",
            "RV College Of Engineering",
            "RWTH Aachen University, Germany",
            "Sanjay Gandhi Postgraduate Institute of Medical Sciences, Lucknow",
            "Sardar Vallabhbhai National Institute of Technology, Surat",
            "School of Planning and Architecture (SPAV), Vijayawada",
            "School of Planning and Architecture, Bhopal",
            "School Of Planning and Architecture, New Delhi",
            "SDA Bocconi School of Management, Italy",
            "Seoul National University, South Korea",
            "SGS Medical College & KEM Hospital, Mumbai",
            "Shivaji College, Delhi",
            "Shri Ram College of Commerce, DU",
            "SP Jain Institute of Management Research, Mumbai",
            "Sri Ramachandra Institute of Higher Education and Research, Chennai",
            "Sri Venkateswara College, DU",
            "SRM Dental College and Hospital, Chennai",
            "SRM Institute of Hotel Management, Chennai",
            "St. Francis College for Women, Hyderabad",
            "St. John's Medical College, Bangalore",
            "St. Joseph's College, Bangalore",
            "St. Joseph's College, Tiruchirappalli, Tiruchirappalli",
            "St. Stephen's College, DU",
            "St. Xavier's College, Kolkata",
            "St. Xavier's University, Kolkata",
            "Stanford Graduate School of Business, US",
            "Stanford University, US",
            "Stanley Medical College, Chennai",
            "Stella Maris College, Chennai",
            "Sushant School of Art and Architecture, Gurgaon",
            "Symbiosis Centre For Management and HRD, Pune",
            "Symbiosis Institute of Business Management, Pune",
            "Symbiosis Institute of Media and Communication, Pune",
            "Symbiosis Law School, Pune",
            "Symbiosis Society's College of Arts & Commerce, Pune",
            "Tamil Nadu Veterinary and Animal Sciences University, Chennai",
            "Tata Institute of Social Sciences, Mumbai",
            "Technical University of Denmark, Denmark",
            "Technical University of Munich, Germany",
            "Tepper School of Business, US",
            "The Rajiv Gandhi National University of Law, Patiala",
            "The University of British Columbia, Canada",
            "The University of Manchester",
            "The University of Melbourne, Australia",
            "The University of Sydney, Australia",
            "The University of Tokyo, Japan",
            "The Wharton School of the University of Pennsylvania, US",
            "Thiagarajar College of Engineering, Madurai",
            "Tsinghua University, China",
            "UCLA Anderson School of Management, US",
            "UNC Kenan Flagler Business School US",
            "University College of Medical Sciences, Delhi",
            "University College, Thiruvananthapuram, Thiruvananthapuram",
            "University of California, Berkeley",
            "University of California, Davis",
            "University of California, Los Angeles",
            "University of California, San Diego",
            "University of California, Santa Barbara",
            "University of Cambridge, United Kingdom",
            "University of Hong Kong, China",
            "University of Illinois Urbana Champaign, United States",
            "University of Michigan, United States",
            "University of Minnesota Twin Cities, United States",
            "University of Oxford, United Kingdom",
            "University of Queensland, Australia",
            "University of Texas at Austin, United States",
            "University of Toronto, Canada",
            "University of Virginia Darden School of Business, US",
            "University of Washington, United States",
            "University of Wisconsin Madison, United States",
            "Vardhman Mahavir Medical College and Safdarjung Hospital, New Delhi",
            "Vellore Institute of Technology",
            "Visvesvaraya National Institute of Technology, Nagpur",
            "Warwick Business School, UK",
            "WB National University of Juridical Sciences, Kolkata",
            "Welingkar Institute of Management Development and Research",
            "West Bengal University of Animal & Fishery Sciences, Kolkata",
            "Xavier Institute of Social Service, Ranchi",
            "Xavier Labour Relations Institute, Jamshedpur",
            "Xavier's Institute of Management, Bhuvaneshwar",
            "Yale School of Management, US"
    ));
}