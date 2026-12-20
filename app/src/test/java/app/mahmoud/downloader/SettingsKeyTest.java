package app.mahmoud.downloader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** The subtitle toggle and the local subscriptions list must never share a preferences key again. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SettingsKeyTest {

  private SharedPreferences prefs() {
    return RuntimeEnvironment.getApplication().getSharedPreferences("matube", Context.MODE_PRIVATE);
  }

  @Test public void anOldBooleanUnderSubsMovesToItsOwnKey() {
    prefs().edit().putBoolean("subs", true).apply();
    Core.INSTANCE.migrateKeys(RuntimeEnvironment.getApplication());
    assertTrue("the toggle keeps its value under the new key", prefs().getBoolean("subsdl", false));
    assertFalse("the old key is gone", prefs().contains("subs"));
  }

  @Test public void aSubscriptionsListIsLeftAloneAndNeverReadAsABoolean() {
    String json = "[{\"id\":\"c1\",\"name\":\"قناة\"}]";
    prefs().edit().putString("subs", json).apply();
    Core.INSTANCE.migrateKeys(RuntimeEnvironment.getApplication());
    assertEquals("the subscriptions list stays where it is", json, prefs().getString("subs", "[]"));
    assertFalse("and the toggle has its own default, not a cast of that string", prefs().getBoolean("subsdl", false));
  }
}
