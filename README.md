# moocut (محرر فيديو أندرويد تجريبي)

هذه نسخة أولية وليست بديلًا كاملًا لـ CapCut، وليست منشورة في متجر Google Play.

## إصدار 0.4 المرشح محليًا
عنوان يدوي واحد بتوقيت نسبي للجزء المقصوص، 180 حرفًا، خط مختار من المكتبة، ثلاثة أحجام وألوان، أعلى/وسط/أسفل وخلفية داكنة اختيارية. يظهر في التصدير فقط، لا في معاينة القص. يتراكب فوق الكابشن لو اختير نفس المكان. لا تحريك أو كي فريم أو طبقات عناوين متعددة. يظل التصدير على الهاتف غير مختبر.

## الحالة
- الشفرة تتضمن فتح فيديو واحد وقصه ومعاينته، وتصدير MP4 مع فلاتر أبيض وأسود وعكس الألوان والتباين.
- كابشن عربي تلقائي محلي باستخدام whisper.cpp ونموذج tiny متعدد اللغات، حتى 60 ثانية في التجربة الأولى. يلزم مراجعة النص يدويًا. الكلام القرآني لا يعتمد على التفريغ الآلي دون مراجعة.
- 18 عائلة خطوط مرفقة. بعض الخطوط لاتينية ويستخدم أندرويد بديلًا للعربية.
- المعاينة للقص فقط، وليست معاينة الكابشن والفلاتر. الملف المصدر يستخدم ارتفاع 720 بكسل مع الحفاظ على نسبة الأبعاد.
- الماسك وإزالة الخلفية والطبقات والتايملاين غير منفذة.
- تم فحص البناء وAndroid lint، واختبارات رسم الواجهة والخطوط والكابشن واختبارات التوقيت. لم يتم تشغيل استيراد الفيديو أو الصوت أو المحرك الأصلي أو التصدير على هاتف أو محاكي.
- التطبيق تجريبي وقد يتوقف أو يستهلك وقتًا وذاكرة. لا تستخدم ملفًا مهمًا في أول اختبار. الأصل لا يعدل في الشفرة؛ الحفظ يطلب إنشاء ملف جديد.

## متطلبات البناء
JDK 17، Android SDK 35، Build tools 35، NDK 27.2.12479018، CMake 3.22.1. Gradle wrapper مرفق. ضع مسار SDK في local.properties أو ANDROID_HOME. استخدم ./gradlew assembleDebug lintDebug testDebugUnitTest.

الحزمة الحالية ARM64 فقط. الحد الأدنى المعلن Android 6، ولم يتم التحقق من التوافق على Redmi Note 11 أو إصدار نظامه.

إصدار 0.3 لا يضم نموذج الصوت داخل APK. نزّله مرة واحدة من:
https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin
ثم اختره من زر استيراد النموذج داخل التطبيق. يتحقق التطبيق من الحجم والبصمة قبل حفظه داخليًا، وبعد ذلك يعمل الكابشن دون إنترنت. لا يوجد إذن INTERNET داخل التطبيق؛ التنزيل يتم بمتصفح المستخدم. الملف الأصلي 77,691,713 بايت.
SHA256: be07e048e1e599ad46341c8d2a135645097a538221678b7acdd1b1919c6e1b21

لا تضع النموذج في assets عند البناء، وإلا تكبر الحزمة مرة أخرى. لاختبار استيراد الملف الكامل محليًا اضبط متغير البيئة MODEL_TEST_FILE لمسار النموذج ثم شغّل اختبارات Gradle. الاختبار الكبير يتخطى التنفيذ بدون هذا الملف؛ اختبارات رفض الملف الناقص والبصمة الخاطئة لا تحتاجه.

## التوقيع

- **التطبيق مش منشور في أي متجر**، وكل بناء اتعمل لحد دلوقتي **موقّع بمفتاح debug** (`./gradlew assembleDebug` في الـCI). مفتاح الـdebug بيتولّد لكل جهاز/تشغيل، فمفيش APK اتبنى لحد دلوقتي يمكن يحدّث APK تاني.
- **مفتاح إصدار موجود ومستعملش**: Drive `moocut-signing.enc` (مشفّر)، وكلمة السر في الـvault باسم «moocut: كلمة سر مفتاح توقيع التطبيق (Drive moocut-signing.enc)».
- **بصمة الشهادة (SHA-256) لسه مش مقيسة** — لأن مفيش حاجة اتوقّعت بالمفتاح ده. أول بناء إصدار لازم يطبع البصمة بـ`apksigner verify --print-certs` وتتكتب هنا قبل أي تسليم؛ وبعد كده أي APK بشهادة تانية مش هيركب فوق اللي قبله.

تراخيص الخطوط والمحرك والنموذج داخل assets/licenses، ويمكن فتحها من التطبيق. الشفرة الخارجية whisper.cpp مرفقة بموجب MIT. AndroidX Media3 بموجب Apache 2.0.

## المعاينة على الإمولاتور (٢٨ ديسمبر ٢٠٢٦)

**الفريم الدقيق في المعاينة بيتعرض على الأجهزة الحقيقية، وبيقع لـkeyframe على الإمولاتور** — لأن الكودك بيرجّع `null` لـ`OPTION_CLOSEST` (وكذلك `getScaledFrameAtTime`). مُقاس بالسطر:

```
decoded at 23869 ms exact=true used=SYNC(fallback) null=false
```

يعني التطبيق طلب الفريم الدقيق، الكودك رفض، والتطبيق نزل للـkeyframe — سلوك سليم، بس الصورة اللي المستخدم شايفها بتكون من أقرب keyframe (GOP عشر ثواني في ملف الاختبار: 0 · 10 · 20 ثانية). **مقارنة بكسل على اللقطة:** `ref_key` فرق ٠٫٩٣ · `ref_exact` فرق ٢٤٫٤٢.

**قاعدة:** الحكم على ميزة معاينة بإمولاتور بكودك برمجي مش حكم — الجهاز الحقيقي هو المرجع. الرقم اللي على الشاشة لازم يتقارن بمرجع من `ffmpeg` على نفس الملف، مش بالعين.

## One instant, one second (29 Dec 2026)

The clock, the bar's position chip and the burned-in timecode of the frame must read the same second for the same
moment. Three separate formatters broke this in one day, each caught only by looking at a screenshot after the
test had gone green:

1. `clock(ms)` floored while the selection printed `%.1f` rounded: 17960 ms read `00:17` next to `18.0`.
2. The playhead sat 300 ms inside the end of the selection while dragging, so the chip lagged the handle.
3. `TrimBar.bubbleText()` floored while `clockSel(ms)` rounds: 19987 ms read `0:19` next to `00:20`.

Rule: any number that describes the same moment is formatted from one rounding. A screenshot for delivery must
have every number agree with no explanation attached; if it needs a caption to explain a mismatch, it is not
ready to send. The emulator decodes to the nearest keyframe (`used=SYNC`), so a still frame is not evidence of
codec accuracy; photograph at a keyframe instant when the burned number has to match.
