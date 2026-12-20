package com.mahmoud.sawti;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;

import java.io.ByteArrayOutputStream;

public class Recorder {
    public static final int RATE = 24000;
    public static final int MAX_SECONDS = 200;

    public interface Listener {
        void onLevel(float level01);
        void onTime(int seconds);
        void onAutoStop();
    }

    private AudioRecord ar;
    private Thread thread;
    private volatile boolean running;
    private final ByteArrayOutputStream bos = new ByteArrayOutputStream();
    private int totalSamples;

    public boolean isRunning() { return running; }

    public void start(Listener listener) throws Exception {
        int minBuf = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        if (minBuf < 0) minBuf = 4096;
        ar = new AudioRecord(MediaRecorder.AudioSource.MIC, RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT, Math.max(minBuf * 4, 16384));
        if (ar.getState() != AudioRecord.STATE_INITIALIZED) throw new Exception("المايك مش شغال");
        bos.reset();
        totalSamples = 0;
        running = true;
        ar.startRecording();
        final Listener l = listener;
        thread = new Thread(new Runnable() {
            public void run() {
                short[] buf = new short[2048];
                byte[] bytes = new byte[4096];
                int lastSec = -1;
                while (running) {
                    int n = ar.read(buf, 0, buf.length);
                    if (n <= 0) continue;
                    for (int i = 0; i < n; i++) {
                        bytes[i * 2] = (byte) (buf[i] & 0xFF);
                        bytes[i * 2 + 1] = (byte) ((buf[i] >> 8) & 0xFF);
                    }
                    bos.write(bytes, 0, n * 2);
                    totalSamples += n;
                    double sum = 0;
                    for (int i = 0; i < n; i++) sum += (double) buf[i] * buf[i];
                    double rms = Math.sqrt(sum / Math.max(1, n));
                    double db = rms < 1 ? -70 : 20 * Math.log10(rms / 32768.0);
                    float level = (float) Math.max(0, Math.min(1, (db + 60) / 60.0));
                    if (l != null) l.onLevel(level);
                    int sec = totalSamples / RATE;
                    if (sec != lastSec) {
                        lastSec = sec;
                        if (l != null) l.onTime(sec);
                    }
                    if (sec >= MAX_SECONDS) {
                        running = false;
                        if (l != null) l.onAutoStop();
                    }
                }
            }
        }, "rec");
        thread.start();
    }

    public short[] stop() {
        running = false;
        try { if (thread != null) thread.join(2000); } catch (InterruptedException ignored) {}
        try {
            if (ar != null) {
                ar.stop();
                ar.release();
            }
        } catch (Exception ignored) {}
        ar = null;
        byte[] all = bos.toByteArray();
        short[] out = new short[all.length / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (short) (((all[i * 2] & 0xFF)) | ((all[i * 2 + 1] & 0xFF) << 8));
        }
        return out;
    }
}
