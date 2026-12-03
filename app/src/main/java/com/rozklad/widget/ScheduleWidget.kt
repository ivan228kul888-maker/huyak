package com.rozklad.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) = WidgetUpdater.update(ctx)
    override fun onEnabled(ctx: Context) = WidgetUpdater.update(ctx)

    override fun onReceive(ctx: Context, intent: Intent) {
        super.onReceive(ctx, intent)
        when (intent.action) {
            WidgetUpdater.TICK,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> WidgetUpdater.update(ctx)
        }
    }
}

object WidgetUpdater {
    const val TICK = "com.rozklad.widget.TICK"

    fun update(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, ScheduleWidget::class.java))
        if (ids.isEmpty()) return

        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK) - 1
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val secOfDay = hour * 3600 + cal.get(Calendar.MINUTE) * 60 + cal.get(Calendar.SECOND)

        val segs = Schedule.build(dow)
        var idx = segs.indexOfFirst { secOfDay >= it.a * 60 && secOfDay < it.b * 60 }
        if (idx < 0) idx = segs.lastIndex
        val cur = segs[idx]
        val next = segs.getOrNull(idx + 1)
        val msLeft = ((cur.b * 60 - secOfDay) * 1000L - cal.get(Calendar.MILLISECOND)).coerceAtLeast(1000L)

        val mood = when {
            cur.l == "Сон" -> "sleep"
            hour < 10 -> "sleepy"
            hour < 18 -> "happy"
            else -> "cozy"
        }
        val girl = ctx.resources.getIdentifier("girl_${dow}_$mood", "drawable", ctx.packageName)

        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val rv = RemoteViews(ctx.packageName, R.layout.widget)
        rv.setImageViewResource(R.id.girl, girl)
        rv.setTextViewText(R.id.label, cur.l)
        rv.setTextViewText(
            R.id.next,
            if (next != null) "Далі ${Schedule.fmt(next.a)}: ${next.l}" else "Далі: новий день"
        )
        rv.setChronometerCountDown(R.id.timer, true)
        rv.setChronometer(R.id.timer, SystemClock.elapsedRealtime() + msLeft, null, true)
        rv.setOnClickPendingIntent(R.id.root, open)
        mgr.updateAppWidget(ids, rv)

        // wake up exactly when this segment ends
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            ctx, 1, Intent(ctx, ScheduleWidget::class.java).setAction(TICK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val at = System.currentTimeMillis() + msLeft + 300
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }
}
