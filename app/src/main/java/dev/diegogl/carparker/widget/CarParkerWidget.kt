package dev.diegogl.carparker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.diegogl.carparker.MainActivity
import dev.diegogl.carparker.ParkActivity
import dev.diegogl.carparker.data.ParkingRepository
import dev.diegogl.carparker.data.ParkingState
import dev.diegogl.carparker.ui.Directions
import dev.diegogl.carparker.ui.Format

class CarParkerWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = ParkingRepository.current(context)
        provideContent {
            val flow = remember { ParkingRepository.state(context) }
            val state by flow.collectAsState(initial)
            GlanceTheme { WidgetContent(state) }
        }
    }
}

class CarParkerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CarParkerWidget()
}

@Composable
private fun WidgetContent(state: ParkingState) {
    val spot = state.spot
    val roomy = LocalSize.current.height >= 150.dp

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(20.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        if (roomy) {
            Text(
                text = "Car Parking",
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(4.dp))
        }
        Text(
            text = Format.title(spot),
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = if (roomy) 2 else 1,
        )
        Text(
            text = Format.subtitle(state),
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
            maxLines = 1,
        )
        Spacer(GlanceModifier.defaultWeight())

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Button(
                text = "Aparcar",
                onClick = actionStartActivity<ParkActivity>(),
                enabled = !state.busy,
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1,
            )
            Spacer(GlanceModifier.width(8.dp))
            Button(
                text = "Cómo llegar",
                onClick = if (spot != null) {
                    actionStartActivity(Directions.intent(spot))
                } else {
                    actionStartActivity<MainActivity>()
                },
                enabled = spot != null,
                modifier = GlanceModifier.defaultWeight(),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = GlanceTheme.colors.secondaryContainer,
                    contentColor = GlanceTheme.colors.onSecondaryContainer,
                ),
                maxLines = 1,
            )
        }
    }
}
