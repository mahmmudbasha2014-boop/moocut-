package com.mahmoud.sawti;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * Fallback voice that needs no engine on the phone: a public text-to-speech
 * endpoint that returns MP3. Used only when the phone has no TTS voice.
 * Needs a connection; it is not offline.
 */
public final class NetTts {

    private static final String BASE = "https://translate.google.com/translate_tts";

    public static byte[] synth(String text) throws IOException {
        String q = URLEncoder.encode(text, "UTF-8").replace("+", "%20");
        String url = BASE + "?ie=UTF-8&client=tw-ob&tl=ar&q=" + q;
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile)");
        int code = c.getResponseCode();
        if (code >= 400) throw new IOException("سيرفر الصوت مش راضي يرد (" + code + ")");
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        in.close();
        byte[] out = bos.toByteArray();
        if (out.length < 1000) throw new IOException("مفيش صوت رجع من السيرفر");
        return out;
    }

    /** One MP3 per piece; concatenated MP3 streams play back in order. */
    public static byte[] synthAll(List<String> chunks) throws IOException {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        for (int i = 0; i < chunks.size(); i++) {
            byte[] part = synth(chunks.get(i));
            all.write(part, 0, part.length);
        }
        return all.toByteArray();
    }
}
