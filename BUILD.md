# خط الأساس — إزاي بنحكم إن التغيير سليم

## الأرقام المرجعية (٢ يناير ٢٠٢٧)
| الاختبار | العدد | فين |
| --- | --- | --- |
| تستات الهوست (Robolectric) | **١٨٣** في ٣٦ كلاس | `app/src/test` |
| تستات الجهاز (إيميولاتور API 33) | **١٠٢** في ١١ job | `.github/workflows/ci.yml` |

**١٠٢ تست على الجهاز هي خط الأساس.** أي تغيير بيقلل الرقم ده أو بيفشّل واحد منهم = التغيير مش سليم،
حتى لو الهوست كله أخضر. الرقم بيتحدّث هنا في نفس الكوميت اللي بيغيّره.

## محليًا (من غير إيميولاتور)
```
export JAVA_HOME=<jdk17>; export ANDROID_HOME=<sdk>
gradle -g <gradle-home> :app:testDebugUnitTest
```
**الصندوق المحلي ٢ جيجا رام.** السويت الكاملة بقت بتخلص والجافا بتتقتل بـexit 137 (نفاد ذاكرة) بعد ما
كل الكلاسات تنتج نتائجها — **ده مش فشل تست وبيتقري غلط كأحمر**. لو حصل: راجع إن كل الكلاسات أنتجت XML
وإن `failures=0`، واعتبرها **غير محسومة** لحد ما الـmatrix ترد. لو محتاج حكم محلي كامل، شغّل الكلاسات
على دفعات (`--tests 'com.mahmoud.videoeditor.X*'`).

الصندوق المحلي مفيهوش KVM، فمفيش إيميولاتور. الحكم البصري محليًا = رندر Robolectric بالرسام الحقيقي
(`UIShotTest` / `VisualTest` بيكتبوا `/tmp/proj/visual/*.png`) — دي بكسلات حقيقية للشاشات الحقيقية.

## على الجهاز (GitHub Actions)
الـ`ci` بيتشغّل بـ`workflow_dispatch` مش على الـpush:
```
curl -X POST -H "Authorization: Bearer $GH_TOKEN" \
  https://api.github.com/repos/mahmmudbasha2014-boop/moocut-/actions/workflows/ci.yml/dispatches \
  -d '{"ref":"main"}'
```
١١ job: build-test (هوست + APK + androidTest APK) + ١٠ إيميولاتور بشظايا. ~١٨–٢١ دقيقة.
