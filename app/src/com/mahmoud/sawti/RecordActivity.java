package com.mahmoud.sawti;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;

public class RecordActivity extends Activity {

    private static final int REQ_MIC = 41;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private Recorder recorder;
    private boolean recording;
    private short[] last;

    private TextView timer, hint, reportTitle, reportBody;
    private ImageButton btnRec;
    private LevelMeterView level;
    private LinearLayout reportCard;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        Ui.setupBar(this);
        setContentView(R.layout.activity_record);
        Ui.font(getWindow().getDecorView());

        timer = (TextView) findViewById(R.id.timer);
        hint = (TextView) findViewById(R.id.hint);
        btnRec = (ImageButton) findViewById(R.id.btn_rec);
        level = (LevelMeterView) findViewById(R.id.level);
        reportCard = (LinearLayout) findViewById(R.id.report_card);
        reportTitle = (TextView) findViewById(R.id.report_title);
        reportBody = (TextView) findViewById(R.id.report_body);
        TextView prompt = (TextView) findViewById(R.id.prompt_text);
        prompt.setText(loadPrompt());

        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        btnRec.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (recording) stopRecording(); else askAndStart();
            }
        });
        findViewById(R.id.btn_save).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        findViewById(R.id.btn_redo).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { resetUi(); }
        });
    }

    private String loadPrompt() {
        try {
            InputStream in = getAssets().open("prompt_ar.txt");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
            in.close();
            return new String(bos.toByteArray(), "UTF-8");
        } catch (Exception e) {
            return "اقرا أي كلام بصوتك الطبيعي لمدة 3 دقايق.";
        }
    }

    private void askAndStart() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        startRecording();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        if (code == REQ_MIC) {
            if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) startRecording();
            else Ui.toast(this, getString(R.string.mic_denied));
        }
    }

    private void startRecording() {
        reportCard.setVisibility(View.GONE);
        recorder = new Recorder();
        try {
            recorder.start(new Recorder.Listener() {
                public void onLevel(final float l) {
                    ui.post(new Runnable() { public void run() { level.push(l); } });
                }
                public void onTime(final int sec) {
                    ui.post(new Runnable() {
                        public void run() {
                            timer.setText(Ui.mmss(sec));
                            if (sec == 60) hint.setText("قربنا نخلص، كمّل شوية كمان…");
                        }
                    });
                }
                public void onAutoStop() {
                    ui.post(new Runnable() { public void run() { if (recording) stopRecording(); } });
                }
            });
            recording = true;
            btnRec.setBackgroundResource(R.drawable.rec_button);
            btnRec.setImageResource(R.drawable.ic_stop);
            hint.setText(R.string.record_keep_quiet);
        } catch (Exception e) {
            Ui.toast(this, "مش قادر أشغّل المايك");
        }
    }

    private void stopRecording() {
        recording = false;
        if (recorder == null) return;
        last = recorder.stop();
        recorder = null;
        btnRec.setBackgroundResource(R.drawable.rec_button_idle);
        btnRec.setImageResource(R.drawable.ic_mic);
        level.reset();

        QualityAnalyzer.Report rep = QualityAnalyzer.analyze(last, Recorder.RATE);
        timer.setText(Ui.mmss(rep.seconds));
        reportTitle.setText(rep.title);
        reportBody.setText(rep.body);
        reportCard.setVisibility(View.VISIBLE);
        findViewById(R.id.btn_save).setEnabled(rep.seconds >= 20);
    }

    private void resetUi() {
        reportCard.setVisibility(View.GONE);
        last = null;
        timer.setText("00:00");
        hint.setText(R.string.record_keep_quiet);
        level.reset();
    }

    private void save() {
        if (last == null || last.length == 0) return;
        try {
            short[] best = QualityAnalyzer.bestWindow(last, Recorder.RATE, 45);
            best = Dsp.trimSilence(best, Recorder.RATE, -45);
            VoiceLibrary.saveMine(this, best, Recorder.RATE);
            File raw = new File(getFilesDir(), "raw");
            if (!raw.exists()) raw.mkdirs();
            WavIO.write(new File(raw, "me_full.wav"), last, Recorder.RATE);
            new Prefs(this).setActiveVoice("me");
            Ui.toast(this, getString(R.string.record_saved));
            finish();
        } catch (Exception e) {
            Ui.toast(this, "الحفظ فشل: " + e.getMessage());
        }
    }
}
