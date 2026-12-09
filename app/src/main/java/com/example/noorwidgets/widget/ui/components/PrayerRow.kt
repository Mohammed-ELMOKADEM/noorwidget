package com.example.noorwidgets.widget.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.appwidget.cornerRadius
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.noorwidgets.data.model.PrayerItem

@Composable
fun GlancePrayerRow(
    item: PrayerItem,
    palette: WidgetPalette,
    compactLabel: Boolean = false,
    modifier: GlanceModifier = GlanceModifier
) {
    val isHighlighted = item.isNext
    val rowModifier = modifier
        .fillMaxWidth()
        .then(
            if (isHighlighted) {
                GlanceModifier
                    .background(palette.highlightSurface)
                    .cornerRadius(10.dp)
            } else {
                GlanceModifier
            }
        )
        .padding(horizontal = 8.dp, vertical = 4.dp)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (compactLabel) item.type.shortName else item.type.displayName,
            style = TextStyle(
                color = if (isHighlighted) palette.accent else palette.primaryText,
                fontSize = if (compactLabel) 11.sp else 13.sp,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        Text(
            text = item.formattedTime,
            style = TextStyle(
                color = if (isHighlighted) palette.accent else palette.secondaryText,
                fontSize = if (compactLabel) 11.sp else 13.sp,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
            )
        )
    }
}

@Composable
fun GlancePrayerColumn(
    item: PrayerItem,
    palette: WidgetPalette,
    modifier: GlanceModifier = GlanceModifier
) {
    val isHighlighted = item.isNext
    Column(
        modifier = modifier
            .then(
                if (isHighlighted) {
                    GlanceModifier
                        .background(palette.highlightSurface)
                        .cornerRadius(10.dp)
                } else {
                    GlanceModifier
                }
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = item.type.shortName,
            style = TextStyle(
                color = if (isHighlighted) palette.accent else palette.secondaryText,
                fontSize = 11.sp,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.width(2.dp))
        Text(
            text = item.formattedTime,
            style = TextStyle(
                color = if (isHighlighted) palette.accent else palette.primaryText,
                fontSize = 12.sp,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}
