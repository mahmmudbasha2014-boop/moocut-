package com.mahmoud.videoeditor;

/**
 * أرقام الواجهة لاتينية دائمًا.
 *
 * الجهاز هنا عربي (ar-EG) وده اللي خلّى التنسيق الافتراضي يطلّع «0:01» بأرقام عربية-هندية
 * جنب «1080p» لاتيني في نفس الشاشة. Locale.setDefault بتحوّل التنسيق بس ومش بتلمس لغة
 * الموارد، فالواجهة تفضل عربية RTL زي ما هي والأرقام تبقى لاتينية.
 */
public class App extends android.app.Application {
 @Override public void onCreate(){
  super.onCreate();
  java.util.Locale.setDefault(java.util.Locale.US);
 }
}
