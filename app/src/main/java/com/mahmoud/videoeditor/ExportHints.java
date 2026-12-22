package com.mahmoud.videoeditor;

/**
 * Turns a media3 export error code into one sentence the user can act on.
 *
 * <p>The codes we see on real files: 1001 (a sequence whose tracks do not line up), 7002 (the muxer got no
 * usable frames), 7003 (the output file could not be written), 1003 (the source could not be read).
 */
final class ExportHints {

  private ExportHints() {}

  static String forCode(int code) {
    switch (code) {
      case 1001:
        return "مسار الصوت والموسيقى مش متوافقين مع الفيديو ده. جرّب تصدير من غير موسيقى، أو شيل المقطع اللي مفيهوش صوت.";
      case 7002:
        return "الترميز وقف قبل ما يخلص. جرّب جودة أقل (٧٢٠p)، أو فيديو أقصر، أو من غير سرعة. ولو المقطع طويل، قسّمه لجزئين وصدّر كل جزء لوحده — ده الحل اللي بيشتغل مع المقاطع الطويلة.";
      case 7003:
        return "مش قادر أكتب ملف التصدير. اتأكد إن فيه مساحة فاضية على الموبايل وجرّب تاني.";
      case 1003:
        return "مش قادر أقرا الملف الأصلي. جرّب تختار الفيديو تاني من «التنزيلات» أو «المعرض».";
      default:
        return "جرّب MP4 أقصر أو بجودة أقل.";
    }
  }

  /** The whole sentence shown under the export button when an export fails. */
  static String message(int code) {
    return "التصدير فشل (" + code + "). " + forCode(code);
  }
}
