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
