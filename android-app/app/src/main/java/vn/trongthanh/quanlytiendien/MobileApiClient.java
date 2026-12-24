package vn.trongthanh.quanlytiendien;

import android.webkit.CookieManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class MobileApiClient {
    private static final int TIMEOUT_MILLIS = 10000;

    static final class ApiException extends IOException {
        private final int statusCode;

        ApiException(String message, int statusCode) {
            super(message);
            this.statusCode = statusCode;
        }

        boolean isUnauthorized() {
            return statusCode == HttpURLConnection.HTTP_UNAUTHORIZED;
        }
    }

    private final String baseUrl;
    private final CookieManager cookieManager;

    MobileApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
    }

    CustomerSession login(String customerCode, String password) throws IOException {
        String form = "username=" + encode(customerCode) + "&password=" + encode(password);
        JSONObject response = request("POST", "login", null, form);
        JSONObject customer = response.optJSONObject("customer");
        if (customer == null) {
            throw new IOException("Máy chủ không trả về thông tin tài khoản.");
        }

        return new CustomerSession(
                customer.optString("maKH"),
                customer.optString("hovaten"),
                customer.optString("email"),
                customer.optString("sodienthoai"),
                customer.optString("quyen"));
    }

    CustomerSession getCurrentSession() throws IOException {
        JSONObject response = request("GET", "session", null, null);
        JSONObject customer = response.optJSONObject("customer");
        if (customer == null) {
            throw new IOException("Máy chủ không trả về thông tin phiên đăng nhập.");
        }

        return new CustomerSession(
                customer.optString("maKH"),
                customer.optString("hovaten"),
                customer.optString("email"),
                customer.optString("sodienthoai"),
                customer.optString("quyen"));
    }

    InvoiceSummary getInvoice(InvoicePeriod period) throws IOException {
        JSONObject response = request("GET", "invoice", period.toQueryString(), null);
        JSONObject invoice = response.optJSONObject("invoice");
        if (invoice == null) {
            throw new IOException("Máy chủ không trả về thông tin hóa đơn.");
        }

        return new InvoiceSummary(
                invoice.optString("period"),
                invoice.optInt("chisocu"),
                invoice.optInt("chisomoi"),
                invoice.optInt("kwh"),
                invoice.optDouble("tongtien"),
                invoice.optString("trangthai"));
    }

    void logout() throws IOException {
        try {
            request("POST", "logout", null, "");
        } finally {
            cookieManager.setCookie(baseUrl, "PHPSESSID=; Max-Age=0; Path=/");
            cookieManager.flush();
        }
    }

    private JSONObject request(String method, String action, String query, String form) throws IOException {
        String endpoint = baseUrl + "mobile-api.php?action=" + action;
        if (query != null && !query.isEmpty()) {
            endpoint += "&" + query;
        }

        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(endpoint).openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(TIMEOUT_MILLIS);
            connection.setReadTimeout(TIMEOUT_MILLIS);
            connection.setRequestProperty("Accept", "application/json");

            String cookie = cookieManager.getCookie(baseUrl);
            if (cookie != null && !cookie.isEmpty()) {
                connection.setRequestProperty("Cookie", cookie);
            }

            if ("POST".equals(method)) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(form.getBytes(StandardCharsets.UTF_8));
                }
            }

            int statusCode = connection.getResponseCode();
            String setCookie = connection.getHeaderField("Set-Cookie");
            if (setCookie != null && !setCookie.isEmpty()) {
                cookieManager.setCookie(baseUrl, setCookie);
                cookieManager.flush();
            }

            InputStream responseStream = statusCode >= HttpURLConnection.HTTP_BAD_REQUEST
                    ? connection.getErrorStream()
                    : connection.getInputStream();
            String responseBody = readBody(responseStream);
            JSONObject response;
            try {
                response = new JSONObject(responseBody);
            } catch (JSONException exception) {
                throw new IOException("Máy chủ trả về dữ liệu không hợp lệ.", exception);
            }

            if (statusCode < HttpURLConnection.HTTP_OK
                    || statusCode >= HttpURLConnection.HTTP_MULT_CHOICE
                    || !response.optBoolean("success")) {
                throw new ApiException(
                        response.optString("error", "Không thể hoàn tất yêu cầu."),
                        statusCode);
            }
            return response;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String readBody(InputStream input) throws IOException {
        if (input == null) {
            return "";
        }
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = stream.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String encode(String value) throws IOException {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    }
}
