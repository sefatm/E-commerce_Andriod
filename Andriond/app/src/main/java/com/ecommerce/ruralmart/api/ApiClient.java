// Rural Mart API Client
package com.ecommerce.ruralmart.api;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {
    public interface Callback {
        void onSuccess(String body);
        void onError(String message);
    }

    private static final ExecutorService IO = Executors.newFixedThreadPool(4);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final Context context;

    public ApiClient(Context context) {
        this.context = context.getApplicationContext();
    }

    public void get(String path, Callback cb) {
        request("GET", path, null, cb);
    }

    public void post(String path, JSONObject body, Callback cb) {
        request("POST", path, body, cb);
    }

    public void put(String path, JSONObject body, Callback cb) {
        request("PUT", path, body, cb);
    }

    public void patch(String path, JSONObject body, Callback cb) {
        request("PATCH", path, body, cb);
    }

    public void delete(String path, Callback cb) {
        request("DELETE", path, null, cb);
    }

    private void request(String method, String path, JSONObject body, Callback cb) {
        IO.execute(() -> {
            HttpURLConnection con = null;
            try {
                String baseUrl = com.ecommerce.ruralmart.BuildConfig.API_BASE_URL;
                String fullPath = path.startsWith("/") ? path.substring(1) : path;
                URL url = new URL(baseUrl + fullPath);
                
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod(method);
                con.setConnectTimeout(12000);
                con.setReadTimeout(15000);
                con.setRequestProperty("Accept", "application/json");
                con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                
                com.ecommerce.ruralmart.util.SessionManager session = new com.ecommerce.ruralmart.util.SessionManager(context);
                String token = session.token();
                if (token != null && !token.isEmpty()) {
                    con.setRequestProperty("Authorization", "Bearer " + token);
                }
                
                if (body != null) {
                    con.setDoOutput(true);
                    try (OutputStream os = con.getOutputStream()) {
                        os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }
                
                int code = con.getResponseCode();
                InputStream in = (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream();
                String text = read(in);
                
                if (code >= 200 && code < 300) {
                    MAIN.post(() -> cb.onSuccess(text));
                } else {
                    MAIN.post(() -> cb.onError(extractMessage(text, "HTTP " + code)));
                }
            } catch (Exception e) {
                MAIN.post(() -> cb.onError(e.getMessage() == null ? "Cannot connect to server" : e.getMessage()));
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) return "";
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder b = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) {
            b.append(line);
        }
        return b.toString();
    }

    private static String extractMessage(String text, String fallback) {
        try {
            JSONObject o = new JSONObject(text);
            return o.optString("message", fallback);
        } catch (Exception e) {
            return (text == null || text.trim().isEmpty()) ? fallback : text;
        }
    }

    public void postMultipart(String path, Map<String, String> fields, Callback cb) {
        multipart("POST", path, fields, cb);
    }

    public void putMultipart(String path, Map<String, String> fields, Callback cb) {
        multipart("PUT", path, fields, cb);
    }

    private void multipart(String method, String path, Map<String, String> fields, Callback cb) {
        IO.execute(() -> {
            HttpURLConnection con = null;
            String boundary = "----RuralMart" + System.currentTimeMillis();
            try {
                String baseUrl = com.ecommerce.ruralmart.BuildConfig.API_BASE_URL;
                String fullPath = path.startsWith("/") ? path.substring(1) : path;
                URL url = new URL(baseUrl + fullPath);
                
                con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod(method);
                con.setConnectTimeout(12000);
                con.setReadTimeout(15000);
                con.setDoOutput(true);
                con.setRequestProperty("Accept", "application/json");
                con.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                
                com.ecommerce.ruralmart.util.SessionManager session = new com.ecommerce.ruralmart.util.SessionManager(context);
                String token = session.token();
                if (token != null && !token.isEmpty()) {
                    con.setRequestProperty("Authorization", "Bearer " + token);
                }
                
                try (DataOutputStream out = new DataOutputStream(con.getOutputStream())) {
                    for (Map.Entry<String, String> e : fields.entrySet()) {
                        out.writeBytes("--" + boundary + "\r\n");
                        out.writeBytes("Content-Disposition: form-data; name=\"" + e.getKey() + "\"\r\n\r\n");
                        out.write(e.getValue().getBytes(StandardCharsets.UTF_8));
                        out.writeBytes("\r\n");
                    }
                    out.writeBytes("--" + boundary + "--\r\n");
                }
                
                int code = con.getResponseCode();
                InputStream in = (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream();
                String text = read(in);
                
                if (code >= 200 && code < 300) {
                    MAIN.post(() -> cb.onSuccess(text));
                } else {
                    MAIN.post(() -> cb.onError(extractMessage(text, "HTTP " + code)));
                }
            } catch (Exception e) {
                MAIN.post(() -> cb.onError(e.getMessage() == null ? "Cannot connect to server" : e.getMessage()));
            } finally {
                if (con != null) con.disconnect();
            }
        });
    }

    public static String imageUrl(String file) {
        if (file == null || file.trim().isEmpty()) return "";
        String value = file.trim().replace("\\", "/");
        if (value.startsWith("http://") || value.startsWith("https://")) return value;
        while (value.startsWith("/")) value = value.substring(1);
        if (value.startsWith("uploads/")) {
            return com.ecommerce.ruralmart.BuildConfig.API_BASE_URL + value;
        }
        return com.ecommerce.ruralmart.BuildConfig.API_BASE_URL + "uploads/" + value;
    }
}
