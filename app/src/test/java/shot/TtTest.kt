package shot
import app.mahmoud.downloader.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TtTest {
  @Test fun photo() {
    val c = Core
    val cands = c.tiktokCandidates("https://vt.tiktok.com/ZSsh5RQk5/")
    File("/tmp/tt_out.txt").writeText("resolved=" + c.lastResolved + "\ncands=" + cands.joinToString("\n  "))
    val it = Item("t1", "https://vt.tiktok.com/ZSsh5RQk5/", 0, false)
    val d = File("/tmp/tt").apply { deleteRecursively(); mkdirs() }
    val m = Core::class.java.getDeclaredMethod("tiktokPhoto", Item::class.java, String::class.java, File::class.java); m.isAccessible = true
    val r = m.invoke(c, it, c.lastResolved, d)
    File("/tmp/tt_out.txt").appendText("\nresult=$r title=${it.title}\nfiles=" + d.listFiles()!!.joinToString { f -> f.name + ":" + f.length() })
  }
}
