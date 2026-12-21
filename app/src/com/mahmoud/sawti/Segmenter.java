package com.mahmoud.sawti;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a recording into speech segments on the silences between them, and finds
 * the quiet parts so they can be trimmed or removed.
 */
public final class Segmenter {

    public static class Segment {
        public int start;   // sample index
        public int end;     // exclusive
        public Segment(int s, int e) { start = s; end = e; }
        public int seconds(int rate) { return (end - start) / Math.max(1, rate); }
    }

    /** Silence gaps shorter than this do not split; longer ones do. */
    public static final double MIN_GAP_S = 0.35;
    public static final double MIN_SEGMENT_S = 0.6;

    public static List<Segment> split(short[] s, int rate) {
        List<Segment> out = new ArrayList<Segment>();
        int frame = Math.max(1, rate / 100); // 10 ms
        int frames = s.length / frame;
        if (frames < 3) return out;

        double[] db = new double[frames];
        for (int f = 0; f < frames; f++) db[f] = Dsp.rmsDb(s, f * frame, frame);
        double[] sorted = db.clone();
        java.util.Arrays.sort(sorted);
        double noise = sorted[(int) (frames * 0.10)];
        double speech = sorted[(int) Math.min(frames - 1, frames * 0.90)];
        double threshold = Math.max(noise + 6, speech - 22);

        int minGap = (int) (MIN_GAP_S * 100);
        int minSeg = (int) (MIN_SEGMENT_S * 100);

        int start = -1;
        int silenceRun = 0;
        for (int f = 0; f < frames; f++) {
            boolean voiced = db[f] > threshold;
            if (voiced) {
                if (start < 0) start = f;
                silenceRun = 0;
            } else if (start >= 0) {
                silenceRun++;
                if (silenceRun >= minGap) {
                    int endFrame = f - silenceRun + 1;
                    if (endFrame - start >= minSeg) {
                        out.add(new Segment(start * frame, Math.min(s.length, endFrame * frame)));
                    }
                    start = -1;
                    silenceRun = 0;
                }
            }
        }
        if (start >= 0 && frames - start >= minSeg) {
            out.add(new Segment(start * frame, s.length));
        }
        return out;
    }

    public static short[] slice(short[] s, Segment seg) {
        int a = Math.max(0, seg.start);
        int b = Math.min(s.length, seg.end);
        short[] out = new short[Math.max(0, b - a)];
        if (b > a) System.arraycopy(s, a, out, 0, out.length);
        return out;
    }
}
