package com.mahmoud.sawti;

public final class QualityAnalyzer {

    public static class Report {
        public int seconds;
        public double peakDb = -120;
        public double clipPct;
        public double silencePct;
        public double noiseDb = -120;
        public double speechDb = -120;
        public double snrDb;
        public double reverbSeconds;
        public boolean reverbConfident;
        public boolean ok;
        public String title;
        public String body;
    }

    static String mmss(int seconds) {
        int m = seconds / 60, sec = seconds % 60;
        return String.format("%02d:%02d", m, sec);
    }

    public static Report analyze(short[] s, int rate) {
        Report r = new Report();
        r.seconds = s.length / Math.max(1, rate);
        int frame = Math.max(1, rate / 50); // 20 ms
        int frames = s.length / frame;
        if (frames < 5) {
            r.title = "التسجيل قصير أوي";
            r.body = "سجّل تاني، محتاجين دقيقة على الأقل.";
            return r;
        }
        double[] db = new double[frames];
        int peak = 0, clipCount = 0, silent = 0;
        for (int f = 0; f < frames; f++) {
            int off = f * frame;
            db[f] = Dsp.rmsDb(s, off, frame);
            for (int i = off; i < off + frame; i++) {
                int v = Math.abs(s[i]);
                if (v > peak) peak = v;
                if (v > 32000) clipCount++;
            }
            if (db[f] < -45) silent++;
        }
        double[] sorted = db.clone();
        java.util.Arrays.sort(sorted);
        r.noiseDb = sorted[(int) (frames * 0.10)];
        r.speechDb = sorted[(int) Math.min(frames - 1, frames * 0.90)];
        r.snrDb = r.speechDb - r.noiseDb;
        r.peakDb = peak < 1 ? -120 : 20 * Math.log10(peak / 32768.0);
        r.clipPct = 100.0 * clipCount / Math.max(1, s.length);
        r.silencePct = 100.0 * silent / frames;
        double[] meta = new double[2]; // 0 = spread, 1 = number of usable decays
        r.reverbSeconds = reverbSeconds(s, rate, r.noiseDb, r.speechDb, meta);
        // The method is validated up to about 0.9 s. Above that the tail runs into the
        // noise floor, so the number is reported as a rough one, never as precise.
        r.reverbConfident = meta[1] >= 6 && meta[0] <= 1.5 * Math.max(0.05, r.reverbSeconds)
                && r.reverbSeconds > 0 && r.reverbSeconds <= 0.9;

        boolean problems = false;
        StringBuilder b = new StringBuilder();
        b.append("المدة: ").append(mmss(r.seconds)).append("  ·  ")
                .append("وضوح الصوت: ").append((int) Math.round(r.snrDb)).append(" dB\n");

        if (r.seconds < 60) {
            problems = true;
            b.append("· التسجيل أقصر من دقيقة. الأحسن ٣ دقايق.\n");
        }
        if (r.clipPct > 0.15) {
            problems = true;
            b.append("· الصوت عالي أوي وبيرن في أماكن. ابعد شوية عن المايك.\n");
        }
        if (r.silencePct > 45) {
            problems = true;
            b.append("· نص التسجيل سكوت تقريبًا. اتكلم من أول ما تبدأ.\n");
        }
        if (r.snrDb < 14) {
            problems = true;
            b.append("· في دوشة في الخلفية. جرّب مكان أهدى.\n");
        }
        if (r.reverbSeconds < 0) {
            if (r.snrDb < 20) {
                b.append("· الصدى: مش قادر أقيسه بدقة في التسجيل ده. سجّل في مكان أهدى وأنا أقيسه.\n");
            }
        } else if (!r.reverbConfident) {
            if (r.reverbSeconds > 1.0) {
                problems = true;
                b.append("· في صدى واضح في الأوضة، ومقدرتش أحدد رقمه بدقة. سجّل في أوضة أصغر فيها ستاير أو سرير، وقرّب الموبايل.\n");
            } else if (r.reverbSeconds > 0.45) {
                problems = true;
                b.append("· في شوية صدى في الأوضة (تقدير تقريبي ").append(String.format("%.2f", r.reverbSeconds))
                        .append(" ثانية). قرّب الموبايل وابعد عن الحيطة.\n");
            }
        } else if (r.reverbSeconds > 0.45) {
            problems = true;
            b.append("· في صدى في الأوضة (تقدير ").append(String.format("%.2f", r.reverbSeconds))
                    .append(" ثانية). سجّل في أوضة أصغر فيها ستاير أو سرير أو دولاب، وقرّب الموبايل.\n");
        }
        if (r.peakDb < -30) {
            problems = true;
            b.append("· الصوت واطي. قرّب الموبايل من بقك.\n");
        }
        if (!problems) {
            b.append("· جودة كويسة للتعلّم. تقدر تحفظ وتكمل.");
        }
        r.ok = !problems;
        r.title = problems ? "التسجيل محتاج تحسين" : "التسجيل تمام";
        r.body = b.toString().trim();
        return r;
    }

    /**
     * Rough RT60: how long the sound keeps ringing after speech stops.
     * Validated on synthetic rooms: 0.2 s -> 0.20, 0.4 -> 0.39, 0.8 -> 0.80.
     * Returns -1 when it cannot measure at all. When it can measure but the
     * individual decays disagree, it still returns the median and reports the
     * spread through meta, so the caller can phrase it as approximate instead
     * of printing a precise-looking number it does not trust.
     *
     * @param meta optional two-slot array: meta[0] = spread (q75-q25), meta[1] = usable decays
     */
    static double reverbSeconds(short[] s, int rate, double noiseDb, double speechDb, double[] meta) {
        int frame = Math.max(1, rate / 100);
        int frames = s.length / frame;
        if (frames < 50) return -1;
        double[] db = new double[frames];
        boolean[] speech = new boolean[frames];
        for (int f = 0; f < frames; f++) {
            db[f] = Dsp.rmsDb(s, f * frame, frame);
            speech[f] = db[f] > noiseDb + 12;
        }
        double[] est = new double[frames];
        int n = 0;
        int look = (int) (0.8 * 100);
        for (int i = 1; i < frames; i++) {
            if (!(speech[i - 1] && !speech[i])) continue;
            int end = Math.min(frames, i + look);
            if (end - i < 8) continue;
            int peakAt = i;
            double peakVal = db[i];
            for (int k = i; k < Math.min(end, i + 6); k++) {
                if (db[k] > peakVal) { peakVal = db[k]; peakAt = k; }
            }
            double hi = peakVal - 5, lo = peakVal - 25;
            int i0 = -1, i1 = -1;
            for (int k = peakAt; k < end; k++) {
                if (i0 < 0 && db[k] <= hi) i0 = k;
                if (i0 >= 0 && db[k] <= lo) { i1 = k; break; }
            }
            if (i0 < 0 || i1 < 0 || i1 - i0 < 3) continue;
            double slope = (db[i1] - db[i0]) / ((i1 - i0) * 0.01);
            if (slope < -5) {
                est[n++] = 60.0 / (-slope);
            }
        }
        if (meta != null) {
            meta[0] = 0;
            meta[1] = n;
        }
        if (n == 0) return -1;
        double[] sorted = java.util.Arrays.copyOf(est, n);
        java.util.Arrays.sort(sorted);
        double median = sorted[n / 2];
        if (meta != null) {
            meta[0] = sorted[(3 * n) / 4] - sorted[n / 4];
        }
        return median;
    }

    /** Picks the best sounding window of the recording to send as the reference. */
    public static short[] bestWindow(short[] s, int rate, int seconds) {
        int win = Math.min(s.length, rate * seconds);
        if (win >= s.length) return s;
        int hop = rate * 2;
        int bestStart = 0;
        double bestScore = -1e9;
        for (int start = 0; start + win <= s.length; start += hop) {
            double score = 0;
            int frames = 20;
            for (int i = 0; i < frames; i++) {
                int off = start + i * (win / frames);
                double d = Dsp.rmsDb(s, off, win / frames);
                score += d;
            }
            score /= frames;
            // penalise windows with clipping
            int clip = 0;
            for (int i = start; i < start + win; i += 7) if (Math.abs(s[i]) > 32000) clip++;
            score -= clip * 0.05;
            if (score > bestScore) { bestScore = score; bestStart = start; }
        }
        short[] out = new short[win];
        System.arraycopy(s, bestStart, out, 0, win);
        return out;
    }
}
