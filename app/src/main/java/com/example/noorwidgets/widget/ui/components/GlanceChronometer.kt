package com.example.noorwidgets.widget.ui.components

import android.os.SystemClock
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.annotation.ColorInt
import androidx.compose.runtime.Composable
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.appwidget.AndroidRemoteViews
import com.example.noorwidgets.R

@Composable
fun GlanceChronometer(
    nextPrayerEpochMillis: Long,
    @ColorInt textColorInt: Int,
    textSizeSp: Float = 14f,
    modifier: GlanceModifier = GlanceModifier
) {
    val context = LocalContext.current
    val deltaMillis = (nextPrayerEpochMillis - System.currentTimeMillis()).coerceAtLeast(0L)
    val baseElapsed = SystemClock.elapsedRealtime() + deltaMillis

    val remoteViews = RemoteViews(context.packageName, R.layout.widget_chronometer).apply {
        setChronometer(R.id.widget_chronometer, baseElapsed, null, true)
        setChronometerCountDown(R.id.widget_chronometer, true)
        setTextColor(R.id.widget_chronometer, textColorInt)
        setTextViewTextSize(R.id.widget_chronometer, TypedValue.COMPLEX_UNIT_SP, textSizeSp)
    }

    AndroidRemoteViews(
        remoteViews = remoteViews,
        modifier = modifier
    )
}
