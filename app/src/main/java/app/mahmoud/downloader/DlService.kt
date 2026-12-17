package app.mahmoud.downloader

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager

class DlService : Service() {
  private var wl: PowerManager.WakeLock? = null
  private val nid = 1

  private fun build(text: String, pct: Int): Notification {
    val pi = PendingIntent.getActivity(this, 0, Intent(this, Main::class.java).putExtra("tab", 1), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, Core.CH) else Notification.Builder(this)
    b.setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle("matube بيحمّل").setContentText(text).setContentIntent(pi).setOngoing(true)
    if (pct >= 0) b.setProgress(100, pct, false) else b.setProgress(0, 0, true)
    val stop = PendingIntent.getService(this, 7, Intent(this, DlService::class.java).setAction("matube.STOP"), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    b.addAction(Notification.Action.Builder(null, "إيقاف مؤقت", stop).build())
    return b.build()
  }

  override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
    Core.load(this)
    if (i?.action == "matube.STOP") { Core.pauseAll(); stopForeground(true); stopSelf(); return START_NOT_STICKY }
    startForeground(nid, build("بدأ...", -1))
    if (wl == null) { wl = (getSystemService(Context.POWER_SERVICE) as PowerManager).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "matube:dl").apply { acquire(3 * 3600 * 1000L) } }
    val prev = Core.listener
    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    Thread {
      while (true) {
        Thread.sleep(1000)
        val s = Core.summary()
        val t = s.first; val p = s.second; val d = s.third
        if (p == -1 && Core.activeCount() == 0) break
        nm.notify(nid, build(if (d.isEmpty()) t else d, p))
      }
      stopForeground(true); stopSelf()
    }.start()
    return START_NOT_STICKY
  }

  override fun onDestroy() { try { wl?.release() } catch (_: Throwable) {}; super.onDestroy() }
  override fun onBind(i: Intent?): IBinder? = null
}
