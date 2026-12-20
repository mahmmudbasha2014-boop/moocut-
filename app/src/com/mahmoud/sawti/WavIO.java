package com.mahmoud.sawti;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

public final class WavIO {

    public static class Audio {
        public short[] data = new short[0];
        public int rate = 24000;
        public Audio() {}
        public Audio(short[] d, int r) { data = d; rate = r; }
        public int seconds() { return rate > 0 ? data.length / rate : 0; }
    }

    public static void write(File f, short[] data, int rate) throws IOException {
        File parent = f.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        FileOutputStream out = new FileOutputStream(f);
        try {
            write(out, data, rate);
        } finally {
            try { out.close(); } catch (IOException ignored) {}
        }
    }

    public static void write(OutputStream out, short[] data, int rate) throws IOException {
        int dataLen = data.length * 2;
        ByteBuffer h = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        h.put("RIFF".getBytes("US-ASCII"));
        h.putInt(36 + dataLen);
        h.put("WAVE".getBytes("US-ASCII"));
        h.put("fmt ".getBytes("US-ASCII"));
        h.putInt(16);
        h.putShort((short) 1);
        h.putShort((short) 1);
        h.putInt(rate);
        h.putInt(rate * 2);
        h.putShort((short) 2);
        h.putShort((short) 16);
        h.put("data".getBytes("US-ASCII"));
        h.putInt(dataLen);
        out.write(h.array());
        byte[] b = new byte[data.length * 2];
        for (int i = 0; i < data.length; i++) {
            b[i * 2] = (byte) (data[i] & 0xFF);
            b[i * 2 + 1] = (byte) ((data[i] >> 8) & 0xFF);
        }
        out.write(b);
    }

    public static Audio read(File f) throws IOException {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            return read(bos.toByteArray());
        } finally {
            try { in.close(); } catch (IOException ignored) {}
        }
    }

    public static Audio read(byte[] bytes) throws IOException {
        if (bytes.length < 44) throw new IOException("ملف صوت غير صالح");
        ByteBuffer b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        if (bytes[0] != 'R' || bytes[1] != 'I' || bytes[2] != 'F' || bytes[3] != 'F') throw new IOException("مش ملف WAV");
        int pos = 12;
        int fmt = 1, channels = 1, rate = 24000, bits = 16, dataOff = -1, dataLen = 0;
        while (pos + 8 <= bytes.length) {
            String id = new String(bytes, pos, 4, "US-ASCII");
            int size = b.getInt(pos + 4);
            int body = pos + 8;
            if ("fmt ".equals(id)) {
                fmt = b.getShort(body) & 0xFFFF;
                channels = b.getShort(body + 2) & 0xFFFF;
                rate = b.getInt(body + 4);
                bits = b.getShort(body + 14) & 0xFFFF;
            } else if ("data".equals(id)) {
                dataOff = body;
                dataLen = Math.min(size, bytes.length - body);
            }
            pos = body + size + (size & 1);
            if (size <= 0) break;
        }
        if (dataOff < 0) throw new IOException("مفيش بيانات صوت");
        if (channels < 1) channels = 1;
        int bytesPer = Math.max(1, bits / 8);
        int frames = dataLen / (bytesPer * channels);
        short[] out = new short[frames];
        for (int i = 0; i < frames; i++) {
            int off = dataOff + i * bytesPer * channels;
            double sum = 0;
            for (int c = 0; c < channels; c++) {
                int o = off + c * bytesPer;
                if (bits == 16) sum += b.getShort(o);
                else if (bits == 8) sum += ((bytes[o] & 0xFF) - 128) << 8;
                else if (bits == 24) {
                    int v = (bytes[o] & 0xFF) | ((bytes[o + 1] & 0xFF) << 8) | ((bytes[o + 2] & 0xFF) << 16);
                    if ((v & 0x800000) != 0) v |= 0xFF000000;
                    sum += v >> 8;
                } else if (bits == 32) {
                    if (fmt == 3) sum += (short) (b.getFloat(o) * 32767f);
                    else sum += b.getInt(o) >> 16;
                }
            }
            double v = sum / channels;
            if (v > 32767) v = 32767;
            if (v < -32768) v = -32768;
            out[i] = (short) v;
        }
        return new Audio(out, rate);
    }

    public static short[] concat(List<short[]> parts) {
        int total = 0;
        for (short[] p : parts) total += p.length;
        short[] out = new short[total];
        int at = 0;
        for (short[] p : parts) {
            System.arraycopy(p, 0, out, at, p.length);
            at += p.length;
        }
        return out;
    }

    public static short[] silence(int samples) { return new short[Math.max(0, samples)]; }

    public static void copyFile(InputStream in, File out) throws IOException {
        File parent = out.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        FileOutputStream os = new FileOutputStream(out);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        } finally {
            try { os.close(); } catch (IOException ignored) {}
        }
    }
}
