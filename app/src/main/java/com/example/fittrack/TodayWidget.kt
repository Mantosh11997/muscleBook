package com.example.fittrack

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class TodayWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context, manager: AppWidgetManager, ids: IntArray
    ) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, TodayWidget::class.java)
            )
            ids.forEach { updateWidget(context, manager, it) }
        }

        private fun updateWidget(
            context: Context, manager: AppWidgetManager, id: Int
        ) {
            val today = WorkoutStore.load(context)
                .filter { it.dateMillis >= Stats.todayStart() }
            val minutes = today.sumOf { it.durationMin }
            val cals = today.sumOf { it.calories }

            val views = RemoteViews(context.packageName, R.layout.today_widget)
            views.setTextViewText(
                R.id.widget_stats,
                context.getString(R.string.widget_stats, today.size, minutes, cals)
            )
            val intent = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, intent)
            manager.updateAppWidget(id, views)
        }
    }
}
