package com.example.yuvalhwwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL

class HwWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        Thread {
            val baseUrl = "https://raw.githubusercontent.com/nivo84/yuval-hw-widget-data/main/latest_kid_hw.json"
            val url = "$baseUrl?ts=${System.currentTimeMillis() / 60000}"
            val (title, updated, itemsText) = try {
                val raw = URL(url).readText(Charsets.UTF_8)
                val obj = JSONObject(raw)
                val arr = obj.optJSONArray("items") ?: JSONArray()
                val lines = (0 until arr.length()).joinToString("\n") { "• ${arr.getString(it)}" }
                    .ifEmpty { "אין שיעורי בית למחר" }
                Triple(
                    obj.optString("title", "שיעורי בית למחר"),
                    obj.optString("updated_at", ""),
                    lines
                )
            } catch (_: Exception) {
                Triple("שיעורי בית למחר", "", "שגיאה בטעינת הנתונים")
            }
            Handler(Looper.getMainLooper()).post {
                ids.forEach { id ->
                    val views = RemoteViews(context.packageName, R.layout.hw_widget).apply {
                        setTextViewText(R.id.widget_title, title)
                        setTextViewText(R.id.widget_items, itemsText)
                        setTextViewText(R.id.widget_updated, if (updated.isNotEmpty()) "עודכן: $updated" else "")
                    }
                    mgr.updateAppWidget(id, views)
                }
            }
        }.start()
    }
}
