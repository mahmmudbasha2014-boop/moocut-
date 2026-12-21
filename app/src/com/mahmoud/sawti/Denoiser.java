package com.mahmoud.sawti;

/**
 * Spectral-gate denoiser: learns the steady noise floor of the recording, then
 * subtracts it frequency by frequency, leaving speech untouched where it sits
 * well above the floor.
 *
 * Pure Java and streaming: it keeps a handful of 1024-sample frames in memory,
 * not the whole take, so a five-minute recording cleans up on a phone without
 * running out of memory.
 */
public final class Denoiser {

    private static final int N = 1024;
    private static final int HOP = 256;
    private static final int NOISE_PROBES = 240;

    /** @param strength 1.0 = gentle, 2.0 = aggressive. 1.2 is a good default for speech. */
    public static short[] denoise(short[] in, int rate, double strength) {
        if (in.length < N * 2) return in;
        int bins = N / 2 + 1;

        double[] win = new double[N];
        for (int i = 0; i < N; i++) win[i] = 0.5 - 0.5 * Math.cos(2 * Math.PI * i / N);

        double[] noise = estimateNoise(in, win, bins);

        // ---- streaming overlap-add gate ----
        float[] ola = new float[N + HOP];
        float[] olaNorm = new float[N + HOP];
        short[] res = new short[in.length];
        int written = 0;

        double[] re = new double[N];
        double[] im = new double[N];
        int frames = (in.length - N) / HOP + 1;

        for (int f = 0; f < frames; f++) {
            int off = f * HOP;
            java.util.Arrays.fill(re, 0);
            java.util.Arrays.fill(im, 0);
            for (int i = 0; i < N; i++) {
                int idx = off + i;
                re[i] = (idx < in.length ? in[idx] : 0) * win[i];
            }
            fft(re, im, false);

            for (int b = 0; b < bins; b++) {
                double m = Math.hypot(re[b], im[b]);
                double clean = m - strength * noise[b];
                double g = m < 1e-9 ? 0.0 : Math.max(0.08, Math.min(1.0, clean / m));
                double ang = Math.atan2(im[b], re[b]);
                double nr = m * g * Math.cos(ang);
                double ni = m * g * Math.sin(ang);
                re[b] = nr;
                im[b] = ni;
                if (b > 0 && b < N / 2) {
                    re[N - b] = nr;
                    im[N - b] = -ni;
                }
            }
            fft(re, im, true);

            for (int i = 0; i < N; i++) {
                ola[i] += (float) (re[i] * win[i]);
                olaNorm[i] += (float) (win[i] * win[i]);
            }

            for (int i = 0; i < HOP; i++) {
                if (written >= res.length) break;
                double v = olaNorm[i] > 1e-6 ? ola[i] / olaNorm[i] : 0;
                res[written++] = (short) Math.max(-32768, Math.min(32767, v));
            }
            System.arraycopy(ola, HOP, ola, 0, N);
            System.arraycopy(olaNorm, HOP, olaNorm, 0, N);
            java.util.Arrays.fill(ola, N, N + HOP, 0f);
            java.util.Arrays.fill(olaNorm, N, N + HOP, 0f);
        }

        // tail frames beyond the last full hop
        while (written < res.length) {
            double v = olaNorm[0] > 1e-6 ? ola[0] / olaNorm[0] : 0;
            res[written++] = (short) Math.max(-32768, Math.min(32767, v));
            System.arraycopy(ola, 1, ola, 0, N + HOP - 1);
            System.arraycopy(olaNorm, 1, olaNorm, 0, N + HOP - 1);
            ola[N + HOP - 1] = 0f;
            olaNorm[N + HOP - 1] = 0f;
        }
        return res;
    }

    /** Per-bin noise floor: the 20th percentile of magnitude over frames spread across the take. */
    private static double[] estimateNoise(short[] in, double[] win, int bins) {
        int frames = (in.length - N) / HOP + 1;
        int probes = Math.min(NOISE_PROBES, Math.max(1, frames));
        double[][] mags = new double[probes][bins];
        double[] re = new double[N];
        double[] im = new double[N];
        for (int p = 0; p < probes; p++) {
            int f = probes == 1 ? 0 : (int) ((long) p * (frames - 1) / (probes - 1));
            int off = f * HOP;
            java.util.Arrays.fill(re, 0);
            java.util.Arrays.fill(im, 0);
            for (int i = 0; i < N; i++) {
                int idx = off + i;
                re[i] = (idx < in.length ? in[idx] : 0) * win[i];
            }
            fft(re, im, false);
            for (int b = 0; b < bins; b++) mags[p][b] = Math.hypot(re[b], im[b]);
        }
        double[] noise = new double[bins];
        double[] col = new double[probes];
        for (int b = 0; b < bins; b++) {
            for (int p = 0; p < probes; p++) col[p] = mags[p][b];
            java.util.Arrays.sort(col);
            noise[b] = col[(int) (probes * 0.20)];
        }
        return noise;
    }

    /** In-place iterative radix-2 FFT. */
    private static void fft(double[] re, double[] im, boolean inverse) {
        int n = re.length;
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) {
                double t = re[i]; re[i] = re[j]; re[j] = t;
                t = im[i]; im[i] = im[j]; im[j] = t;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            double ang = 2 * Math.PI / len * (inverse ? 1 : -1);
            double wr = Math.cos(ang), wi = Math.sin(ang);
            for (int i = 0; i < n; i += len) {
                double cr = 1, ci = 0;
                for (int j = 0; j < len / 2; j++) {
                    double ur = re[i + j], ui = im[i + j];
                    double vr = re[i + j + len / 2] * cr - im[i + j + len / 2] * ci;
                    double vi = re[i + j + len / 2] * ci + im[i + j + len / 2] * cr;
                    re[i + j] = ur + vr;
                    im[i + j] = ui + vi;
                    re[i + j + len / 2] = ur - vr;
                    im[i + j + len / 2] = ui - vi;
                    double ncr = cr * wr - ci * wi;
                    ci = cr * wi + ci * wr;
                    cr = ncr;
                }
            }
        }
        if (inverse) {
            for (int i = 0; i < n; i++) { re[i] /= n; im[i] /= n; }
        }
    }
}
