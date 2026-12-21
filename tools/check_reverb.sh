#!/bin/bash
# One reverb metric, checked in both places that use it:
#   the app  -> QualityAnalyzer.reverbSeconds (Java)
#   analysis -> recreport.rt60_estimate      (Python)
# Both must agree with the ground truth in fixtures/expected.json.
# Run this after touching either implementation.
set -e
cd "$(dirname "$0")"
FIX=$PWD/fixtures
JDK=/tmp/jdk-17.0.13+11/bin
SRC=/workspace/sawti/app/src/com/mahmoud/sawti

echo "== python estimator"
python3 - "$FIX" <<'PY'
import json, sys, os
sys.path.insert(0, '/workspace')
from recreport import read, frame_db, rt60_estimate
fix = sys.argv[1]
exp = json.load(open(os.path.join(fix, 'expected.json')))
bad = 0
for f in exp['fixtures']:
    x, sr, ch, bits = read(os.path.join(fix, f['file']))
    dbs, _ = frame_db(x, sr, 20)
    est, n = rt60_estimate(x, sr, float(__import__('numpy').percentile(dbs, 90)), float(__import__('numpy').percentile(dbs, 10)))
    if f['true_rt60'] is None:
        ok = est is None
        print(f"  {f['file']:12s} expect none -> {est}  {'OK' if ok else 'FAIL'}")
    else:
        ok = est is not None and abs(est - f['true_rt60']) <= f['tolerance']
        print(f"  {f['file']:12s} expect {f['true_rt60']:.2f} -> {None if est is None else round(est,2)}  {'OK' if ok else 'FAIL'}")
    bad += 0 if ok else 1
sys.exit(1 if bad else 0)
PY

echo "== java estimator (the code inside the app)"
mkdir -p /tmp/rv && cd /tmp/rv
cat > CheckReverb.java <<'J'
import com.mahmoud.sawti.*;
import java.io.File;

public class CheckReverb {
    public static void main(String[] a) throws Exception {
        String fix = a[0];
        String[][] cases = {{"syn_dry.wav", ""}, {"syn_20.wav", "0.2"}, {"syn_40.wav", "0.4"}, {"syn_80.wav", "0.8"}};
        int bad = 0;
        for (String[] c : cases) {
            WavIO.Audio au = WavIO.read(new File(fix, c[0]));
            QualityAnalyzer.Report r = QualityAnalyzer.analyze(au.data, au.rate);
            boolean ok;
            if (c[1].isEmpty()) ok = r.reverbSeconds < 0;
            else {
                double want = Double.parseDouble(c[1]);
                double tol = want <= 0.2 ? 0.06 : (want <= 0.4 ? 0.08 : 0.12);
                ok = r.reverbSeconds > 0 && Math.abs(r.reverbSeconds - want) <= tol;
            }
            System.out.printf("  %-12s -> %.2f  %s%n", c[0], r.reverbSeconds, ok ? "OK" : "FAIL");
            if (!ok) bad++;
        }
        System.exit(bad == 0 ? 0 : 1);
    }
}
J
$JDK/javac -encoding UTF-8 -nowarn -cp /workspace/sawti/libs/jump3r-min.jar -d /tmp/rv/out \
  $SRC/WavIO.java $SRC/Dsp.java $SRC/QualityAnalyzer.java CheckReverb.java
$JDK/java -cp /tmp/rv/out CheckReverb "$FIX"
echo "BOTH IMPLEMENTATIONS AGREE WITH GROUND TRUTH"
