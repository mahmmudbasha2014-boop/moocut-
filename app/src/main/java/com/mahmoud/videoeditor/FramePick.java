package com.mahmoud.videoeditor;

/** لافتة الفريم بتتولد من مكان الطلب، مش من مكان النتيجة.
 *
 *  العيب اللي الملف ده بيقفله: الكود كان بيسمّي الفريم من `exact` بعد ما الطلب خلص، فطلب
 *  `OPTION_CLOSEST_SYNC` كان بيتكتب في اللوج `used=CLOSEST`. يعني اللوج اللي المفروض يبقى
 *  دليل كان بيبقى رواية، ومحدش يقدر يفرّق من قراءته بين طلب مضبوط وطلب keyframe.
 *
 *  المحاولات بالترتيب: 1 المسحوب المضبوط (getScaledFrameAtTime) · 2 طلب مضبوط أو keyframe
 *  حسب `exact` · 3 الرجوع للـkeyframe بعد ما المضبوط يفشل.
 */
public final class FramePick {
  public static final String SCALED_CLOSEST = "SCALED_CLOSEST";
  public static final String CLOSEST = "CLOSEST";
  public static final String SYNC = "SYNC";
  public static final String SYNC_FALLBACK = "SYNC(fallback)";
  public static final String CLOSEST_FALLBACK = "CLOSEST(fallback)";
  public static final String DEFAULT = "default";
  public static final String NONE = "none";

  private FramePick() { }

  /** اللافتة اللي بتتكتب عند الطلب نفسه. `forced` هو مفتاح التست اللي بيخلّي المضبوط يفشل. */
  public static String label(int attempt, boolean exact, boolean forced) {
    boolean wantsExact = exact && !forced;
    if (attempt == 1) return wantsExact ? SCALED_CLOSEST : NONE;
    if (attempt == 2) return wantsExact ? CLOSEST : SYNC;
    if (attempt == 3) return exact ? SYNC_FALLBACK : NONE;
    return NONE;
  }
}
