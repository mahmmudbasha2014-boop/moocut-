package shot

import android.content.Context
import app.mahmoud.downloader.Main
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Opening the app with a subscriptions list already saved must not cast it to a boolean. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-w393dp-h873dp-xxhdpi")
class SettingsCrashTest {
  @Test fun settingsPageOpensWithAnOldStringUnderTheSubtitleKey() {
    val ctx = RuntimeEnvironment.getApplication()
    ctx.getSharedPreferences("matube", Context.MODE_PRIVATE).edit()
      .putString("subs", "[{\"id\":\"c1\",\"name\":\"channel\"}]")
      .apply()
    val a = Robolectric.buildActivity(Main::class.java).setup().get()
    assertNotNull("the activity builds its settings page without a ClassCastException", a)
  }
}
