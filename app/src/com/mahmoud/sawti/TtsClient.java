package com.mahmoud.sawti;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.UUID;

/**
 * Talks to a free Coqui XTTS server (a public Gradio space) that clones a voice
 * from a short reference recording and reads any text in it.
 */
public final class TtsClient {

    public static final String DEFAULT_HOST = "applore-xtts-voice-cloning-demo.hf.space";
    public static final String[] FALLBACK_HOSTS = {"eagien-xtts.hf.space"};

    public interface Progress { void onStep(String message); }

    public static String textParam(String host) {
        return host != null && host.startsWith("eagien") ? "input_text" : "text";
    }

    public static boolean ping(String host) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://" + host + "/gradio_api/info").openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            int code = c.getResponseCode();
            InputStream in = code < 400 ? c.getInputStream() : c.getErrorStream();
            if (in == null) return false;
            byte[] b = readAll(in);
            return code < 400 && new String(b, "UTF-8").contains("named_endpoints");
        } catch (Exception e) {
            return false;
        }
    }

    /** Full generation over one server; throws with an Arabic message on failure. */
    public static byte[] generate(String host, String text, File ref, String lang, float temp, Progress p) throws IOException {
        if (p != null) p.onStep("جاري رفع عينة الصوت…");
        String serverPath = upload(host, ref);
        if (p != null) p.onStep("جاري التوليد…");
        String url = call(host, text, serverPath, lang, temp, p);
        if (p != null) p.onStep("جاري تحميل الصوت…");
        return download(url);
    }

    private static String upload(String host, File ref) throws IOException {
        String boundary = "----sawti" + UUID.randomUUID().toString().replace("-", "");
        String uploadId = UUID.randomUUID().toString().replace("-", "");
        HttpURLConnection c = (HttpURLConnection) new URL("https://" + host + "/gradio_api/upload?upload_id=" + uploadId).openConnection();
        c.setDoOutput(true);
        c.setRequestMethod("POST");
        c.setConnectTimeout(20000);
        c.setReadTimeout(120000);
        c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        OutputStream os = c.getOutputStream();
        StringBuilder head = new StringBuilder();
        head.append("--").append(boundary).append("\r\n");
        head.append("Content-Disposition: form-data; name=\"files\"; filename=\"reference.wav\"\r\n");
        head.append("Content-Type: audio/wav\r\n\r\n");
        os.write(head.toString().getBytes("UTF-8"));
        FileInputStream fis = new FileInputStream(ref);
        byte[] buf = new byte[16384];
        int n;
        while ((n = fis.read(buf)) > 0) os.write(buf, 0, n);
        fis.close();
        os.write(("\r\n--" + boundary + "--\r\n").getBytes("UTF-8"));
        os.flush();
        os.close();
        int code = c.getResponseCode();
        String body = readBody(c, code);
        if (code >= 400) throw new IOException("السيرفر رفض رفع العينة (" + code + ")");
        try {
            JSONArray arr = new JSONArray(body);
            return arr.getString(0);
        } catch (Exception e) {
            throw new IOException("السيرفر مارجعش مسار للعينة");
        }
    }

    private static String call(String host, String text, String serverPath, String lang, float temp, Progress p) throws IOException {
        JSONObject fileData = new JSONObject();
        try {
            fileData.put("path", serverPath);
            fileData.put("orig_name", "reference.wav");
            fileData.put("mime_type", "audio/wav");
            JSONObject meta = new JSONObject();
            meta.put("_type", "gradio.FileData");
            fileData.put("meta", meta);
        } catch (Exception e) {
            throw new IOException("خطأ داخلي");
        }
        JSONArray data = new JSONArray();
        data.put(text);
        data.put(fileData);
        data.put(lang == null || lang.isEmpty() ? "ar" : lang);

        JSONObject payload = new JSONObject();
        try { payload.put("data", data); } catch (Exception ignored) {}

        HttpURLConnection c = (HttpURLConnection) new URL("https://" + host + "/gradio_api/call/predict").openConnection();
        c.setDoOutput(true);
        c.setRequestMethod("POST");
        c.setConnectTimeout(20000);
        c.setReadTimeout(60000);
        c.setRequestProperty("Content-Type", "application/json");
        OutputStream os = c.getOutputStream();
        os.write(payload.toString().getBytes("UTF-8"));
        os.flush();
        os.close();
        int code = c.getResponseCode();
        String body = readBody(c, code);
        if (code >= 400) throw new IOException(shortError(body, code));
        String eventId;
        try {
            eventId = new JSONObject(body).getString("event_id");
        } catch (Exception e) {
            throw new IOException("السيرفر مارجعش نتيجة");
        }

        HttpURLConnection s = (HttpURLConnection) new URL("https://" + host + "/gradio_api/call/predict/" + eventId).openConnection();
        s.setConnectTimeout(20000);
        s.setReadTimeout(240000);
        s.setRequestProperty("Accept", "text/event-stream");
        int scode = s.getResponseCode();
        if (scode >= 400) throw new IOException("السيرفر مشغول (" + scode + ")");
        BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
        String line;
        String lastEvent = "";
        while ((line = r.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("event:")) {
                lastEvent = line.substring(6).trim();
            } else if (line.startsWith("data:")) {
                String payloadStr = line.substring(5).trim();
                if ("complete".equals(lastEvent)) {
                    try {
                        r.close();
                    } catch (IOException ignored) {}
                    return extractUrl(payloadStr, host);
                }
                if ("error".equals(lastEvent)) {
                    try { r.close(); } catch (IOException ignored) {}
                    throw new IOException(shortError(payloadStr, 500));
                }
            }
        }
        try { r.close(); } catch (IOException ignored) {}
        throw new IOException("التوليد وقف من غير نتيجة");
    }

    private static String extractUrl(String json, String host) throws IOException {
        try {
            JSONArray arr = new JSONArray(json);
            JSONObject first = arr.getJSONObject(0);
            if (first.has("url") && !first.isNull("url")) return first.getString("url");
            String path = first.getString("path");
            return "https://" + host + "/gradio_api/file=" + path;
        } catch (Exception e) {
            throw new IOException("مش قادر أقرا نتيجة السيرفر");
        }
    }

    private static byte[] download(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(20000);
        c.setReadTimeout(180000);
        c.setRequestProperty("User-Agent", "Sawti/1.0");
        int code = c.getResponseCode();
        if (code >= 400) throw new IOException("تحميل الصوت فشل (" + code + ")");
        return readAll(c.getInputStream());
    }

    private static String shortError(String body, int code) {
        if (body == null) return "السيرفر رجع خطأ (" + code + ")";
        String b = body.trim();
        if (b.length() > 220) b = b.substring(0, 220);
        if (b.isEmpty()) return "السيرفر رجع خطأ (" + code + ")";
        return "السيرفر: " + b;
    }

    private static String readBody(HttpURLConnection c, int code) throws IOException {
        InputStream in = code < 400 ? c.getInputStream() : c.getErrorStream();
        if (in == null) return "";
        return new String(readAll(in), "UTF-8");
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        try { in.close(); } catch (IOException ignored) {}
        return bos.toByteArray();
    }
}
