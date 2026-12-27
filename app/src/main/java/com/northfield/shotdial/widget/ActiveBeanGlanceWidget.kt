package com.northfield.shotdial.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.shotdial.MainActivity
import com.northfield.shotdial.R
import com.northfield.shotdial.data.prefs.UserPreferencesStore
import com.northfield.shotdial.data.prefs.WidgetSnapshot
import java.util.Locale

class ActiveBeanGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = UserPreferencesStore(context).getWidgetSnapshot()
        provideContent {
            ActiveBeanWidgetContent(snapshot)
        }
    }
}

class ActiveBeanGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ActiveBeanGlanceWidget()
}

@Composable
private fun ActiveBeanWidgetContent(snapshot: WidgetSnapshot) {
    val bgDark = Color(0xFF11100F)
    val creamInk = Color(0xFFF5EFE6)
    val mutedInk = Color(0xFFC7BDB0)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgDark)
            .cornerRadius(20.dp)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        WidgetHeaderRow(daysOffRoast = snapshot.daysOffRoast)
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = snapshot.beanName,
            maxLines = 1,
            style = TextStyle(color = ColorProvider(creamInk), fontSize = 16.sp, fontWeight = FontWeight.Bold),
        )
        Text(
            text = snapshot.roaster,
            maxLines = 1,
            style = TextStyle(color = ColorProvider(mutedInk), fontSize = 12.sp),
        )
        Spacer(modifier = GlanceModifier.height(10.dp))
        WidgetGrinderCard(snapshot)
    }
}

@Composable
private fun WidgetHeaderRow(daysOffRoast: Int) {
    val context = LocalContext.current
    val copperAccent = Color(0xFFE89272)
    val mintAccent = Color(0xFF82C2A3)
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = context.getString(R.string.widget_header),
            style = TextStyle(
                color = ColorProvider(copperAccent),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            ),
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        Text(
            text = context.getString(R.string.widget_roast_days_fmt, daysOffRoast),
            style = TextStyle(
                color = ColorProvider(mintAccent),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace,
            ),
        )
    }
}

@Composable
private fun WidgetGrinderCard(snapshot: WidgetSnapshot) {
    val context = LocalContext.current
    val cardDark = Color(0xFF23201D)
    val copperAccent = Color(0xFFE89272)
    val creamInk = Color(0xFFF5EFE6)
    val mutedInk = Color(0xFFC7BDB0)

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(cardDark)
            .cornerRadius(12.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = snapshot.grinderName,
                maxLines = 1,
                style = TextStyle(color = ColorProvider(mutedInk), fontSize = 11.sp),
            )
            Text(
                text = context.getString(
                    R.string.grinder_clicks_fmt,
                    String.format(Locale.US, "%.1f", snapshot.clickValue),
                ),
                style = TextStyle(
                    color = ColorProvider(creamInk),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                ),
            )
        }
        Text(
            text = context.getString(R.string.widget_microns_fmt, snapshot.microns),
            style = TextStyle(
                color = ColorProvider(copperAccent),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            ),
        )
    }
}
