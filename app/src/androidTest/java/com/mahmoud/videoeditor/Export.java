package com.mahmoud.videoeditor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * تست بيصدّر ملف كامل عبر media3 — أبطأ من غيره بكتير (٧٠–١١٠ ثانية للتست).
 * الشظايا بتستثنيه بـ{@code -e notAnnotation}، وبيتشغّل لوحده في خطوة بسقف أطول،
 * وأي تست جديد عليه التعليق ده بيتشال من الشظايا لوحده من غير قايمة أسماء يدوية.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface Export {
}
