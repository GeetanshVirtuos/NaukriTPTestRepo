package com.qa.naukri.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Iterator;
import java.util.Map;

public final class TalentPulseQuotaUtil {
    private static final String ACTIVE_SUBSCRIPTIONS_URL = "https://www.naukri.com/cloudgateway-ds-data-products/dp-tp-insights/subscriptions/active";
    private static final String REPORT_DOWNLOAD_USAGE_TYPE = "TALENT_PULSE_REPORT_DOWNLOAD";
    private static final String REPORT_VIEWS_USAGE_TYPE = "TALENT_PULSE_REPORT_VIEWS";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private TalentPulseQuotaUtil() {
    }

    public static TalentPulseQuota fetchTalentPulseQuota(String did, String unid) throws IOException, InterruptedException {
        String sanitizedDid = sanitizeConfigValue(did);
        String sanitizedUnid = sanitizeConfigValue(unid);
        validateCookieValue("_did", sanitizedDid);
        validateCookieValue("UNID", sanitizedUnid);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ACTIVE_SUBSCRIPTIONS_URL))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .header("Accept", "application/json")
                .header("Accept-Language", "en-GB,en-US;q=0.9,en;q=0.8")
                .header("AppId", "154")
                .header("Content-type", "application/json")
                .header("Origin", "https://recruit.naukri.com")
                .header("Referer", "https://recruit.naukri.com/")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/147.0.0.0 Safari/537.36")
                .header("systemId", "naukriIndia")
                .header("Cookie", buildCookieHeader(sanitizedDid, sanitizedUnid))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Failed to fetch Talent Pulse quota. Status: " + response.statusCode()
                    + ", Response: " + response.body());
        }

        return extractTalentPulseQuota(response.body());
    }

    private static TalentPulseQuota extractTalentPulseQuota(String responseBody) throws IOException {
        JsonNode activeSubscriptions = OBJECT_MAPPER.readTree(responseBody).path("ACTIVE");
        QuotaUsage reportDownload = null;
        QuotaUsage reportViews = null;

        Iterator<Map.Entry<String, JsonNode>> subscriptionGroups = activeSubscriptions.fields();
        while (subscriptionGroups.hasNext() && (reportDownload == null || reportViews == null)) {
            JsonNode subscriptions = subscriptionGroups.next().getValue();
            for (JsonNode subscription : subscriptions) {
                JsonNode usageDetails = subscription.path("subscriptionUsageDetails");
                for (JsonNode usageDetail : usageDetails) {
                    String usageType = usageDetail.path("usageType").asText();
                    if (REPORT_DOWNLOAD_USAGE_TYPE.equals(usageType)) {
                        reportDownload = createQuotaUsage(usageDetail);
                    } else if (REPORT_VIEWS_USAGE_TYPE.equals(usageType)) {
                        reportViews = createQuotaUsage(usageDetail);
                    }
                }
            }
        }

        if (reportDownload == null || reportViews == null) {
            throw new IOException("Talent Pulse quota details were not present in active subscriptions response");
        }

        return new TalentPulseQuota(reportDownload, reportViews);
    }

    private static QuotaUsage createQuotaUsage(JsonNode usageDetail) {
        return new QuotaUsage(
                usageDetail.path("usageType").asText(),
                usageDetail.path("total").asInt(),
                usageDetail.path("creditAvailable").asInt()
        );
    }

    private static String buildCookieHeader(String did, String unid) {
        return "_did=" + did
                + "; UNID=" + unid
                + ";; ACCESS=1777529625707; J=0; UNCC=125002815; UNID=" + unid
                + "; UNPC=124751403; _did=" + did
                + "; _odur=7d2e5e8c6f; _t_ds=; kycEligibleCookie124751403=false; "
                + "lastLoggedInUser=diyasha.bose@naukri.com; loginPreference=null_null";
    }

    private static String sanitizeConfigValue(String value) {
        if (value == null) {
            return null;
        }

        String sanitizedValue = value.trim();
        if (sanitizedValue.length() >= 2 && sanitizedValue.startsWith("\"") && sanitizedValue.endsWith("\"")) {
            return sanitizedValue.substring(1, sanitizedValue.length() - 1);
        }
        return sanitizedValue;
    }

    private static void validateCookieValue(String name, String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(name + " cannot be null or empty");
        }
    }

    public static final class TalentPulseQuota {
        private final QuotaUsage reportDownload;
        private final QuotaUsage reportViews;

        private TalentPulseQuota(QuotaUsage reportDownload, QuotaUsage reportViews) {
            this.reportDownload = reportDownload;
            this.reportViews = reportViews;
        }

        public QuotaUsage getReportDownload() {
            return reportDownload;
        }

        public QuotaUsage getReportViews() {
            return reportViews;
        }
    }

    public static final class QuotaUsage {
        private final String usageType;
        private final int total;
        private final int creditAvailable;

        private QuotaUsage(String usageType, int total, int creditAvailable) {
            this.usageType = usageType;
            this.total = total;
            this.creditAvailable = creditAvailable;
        }

        public String getUsageType() {
            return usageType;
        }

        public int getTotal() {
            return total;
        }

        public int getCreditAvailable() {
            return creditAvailable;
        }
    }
}
