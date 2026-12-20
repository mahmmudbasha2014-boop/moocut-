package com.mahmoud.sawti;

/** Simple DSP: resample, WSOLA time-stretch, pitch shift, gain, trim. */
public final class Dsp {

    public static short[] resample(short[] in, double ratio) {
        if (in.length == 0 || ratio <= 0) return new short[0];
        int outLen = Math.max(1, (int) Math.round(in.length / ratio));
        short[] out = new short[outLen];
        for (int i = 0; i < outLen; i++) {
            double pos = i * ratio;
            int i0 = (int) pos;
            int i1 = Math.min(in.length - 1, i0 + 1);
            double f = pos - i0;
            double v = in[Math.min(i0, in.length - 1)] * (1 - f) + in[i1] * f;
            out[i] = (short) Math.max(-32768, Math.min(32767, v));
        }
        return out;
    }

    /** Time-stretch to an exact output length without changing pitch (WSOLA). */
    public static short[] wsolaToLength(short[] in, int outLen) {
        if (in.length < 512 || outLen <= 0) return resample(in, in.length == 0 ? 1 : (double) in.length / Math.max(1, outLen));
        double ratio = (double) outLen / in.length;
        if (Math.abs(ratio - 1.0) < 0.004) return in.clone();
        int N = 1024;
        if (N > in.length / 2) N = Math.max(256, (in.length / 2) & ~1);
        int Hs = N / 2;
        int Ha = Math.max(1, (int) Math.round(Hs / ratio));
        int search = Math.max(16, N / 4);
        double[] win = new double[N];
        for (int i = 0; i < N; i++) win[i] = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / N);

        float[] acc = new float[outLen];
        float[] norm = new float[outLen];
        int inPos = 0, prevSrc = 0, outPos = 0;
        boolean first = true;
        while (outPos < outLen) {
            int src;
            if (first) {
                src = 0;
            } else {
                int target = Math.min(in.length - N, prevSrc + Hs);
                if (target < 0) target = 0;
                int best = Math.max(0, Math.min(in.length - N, inPos));
                double bestScore = -Double.MAX_VALUE;
                for (int d = -search; d <= search; d += 4) {
                    int p = inPos + d;
                    if (p < 0 || p + N > in.length) continue;
                    double s = 0;
                    for (int i = 0; i < N; i += 3) s += (double) in[p + i] * in[target + i];
                    if (s > bestScore) { bestScore = s; best = p; }
                }
                src = best;
            }
            if (src + N > in.length) src = Math.max(0, in.length - N);
            int copy = Math.min(N, outLen - outPos);
            for (int i = 0; i < copy; i++) {
                acc[outPos + i] += (float) (in[src + i] * win[i]);
                norm[outPos + i] += (float) win[i];
            }
            prevSrc = src;
            inPos += Ha;
            outPos += Hs;
            first = false;
            if (inPos >= in.length) break;
        }
        short[] out = new short[outLen];
        for (int i = 0; i < outLen; i++) {
            double v = norm[i] > 0.0001 ? acc[i] / norm[i] : 0;
            out[i] = (short) Math.max(-32768, Math.min(32767, v));
        }
        return out;
    }

    public static short[] changeSpeed(short[] in, double speed) {
        if (speed <= 0) speed = 1;
        if (Math.abs(speed - 1.0) < 0.01) return in;
        return wsolaToLength(in, (int) (in.length / speed));
    }

    public static short[] pitchShift(short[] in, double semitones) {
        if (Math.abs(semitones) < 0.05) return in;
        double r = Math.pow(2.0, semitones / 12.0);
        short[] a = resample(in, r);
        return wsolaToLength(a, in.length);
    }

    public static short[] gain(short[] in, double g) {
        short[] out = new short[in.length];
        for (int i = 0; i < in.length; i++) {
            out[i] = (short) Math.max(-32768, Math.min(32767, in[i] * g));
        }
        return out;
    }

    /** Normalize to a target peak (0..1 of full scale). */
    public static short[] normalize(short[] in, double targetPeak) {
        int peak = 0;
        for (short s : in) peak = Math.max(peak, Math.abs(s));
        if (peak < 100) return in;
        double g = (targetPeak * 32767.0) / peak;
        return gain(in, g);
    }

    public static short[] trimSilence(short[] in, int rate, double threshDb) {
        int frame = Math.max(1, rate / 50);
        int start = 0, end = in.length;
        for (int i = 0; i + frame <= in.length; i += frame) {
            if (rmsDb(in, i, frame) > threshDb) { start = Math.max(0, i - frame); break; }
        }
        for (int i = in.length - frame; i >= 0; i -= frame) {
            if (rmsDb(in, i, frame) > threshDb) { end = Math.min(in.length, i + frame * 2); break; }
        }
        if (end - start < rate / 4) return in;
        short[] out = new short[end - start];
        System.arraycopy(in, start, out, 0, out.length);
        return out;
    }

    public static double rmsDb(short[] s, int off, int len) {
        double sum = 0;
        int n = 0;
        for (int i = off; i < off + len && i < s.length; i++) {
            double v = s[i];
            sum += v * v;
            n++;
        }
        if (n == 0) return -120;
        double rms = Math.sqrt(sum / n);
        return rms < 1 ? -120 : 20 * Math.log10(rms / 32768.0);
    }

    public static short[] fade(short[] in, int rate, int ms) {
        int n = Math.min(in.length / 2, rate * ms / 1000);
        if (n <= 0) return in;
        for (int i = 0; i < n; i++) {
            double g = (double) i / n;
            in[i] = (short) (in[i] * g);
            in[in.length - 1 - i] = (short) (in[in.length - 1 - i] * g);
        }
        return in;
    }
}
