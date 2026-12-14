package com.example.abwatertrackingapp.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.abwatertrackingapp.WaterTrackingApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WaterWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetContent(context)
            }
        }
    }

    @Composable
    private fun WidgetContent(context: Context) {
        val repository = WaterTrackingApp.instance.repository
        val consumed by repository.todayConsumedMlFlow.collectAsState(initial = 0)
        val target by repository.dailyGoalMlFlow.collectAsState(initial = 2000)

        val percentage = if (target > 0) ((consumed.toFloat() / target.toFloat()) * 100).toInt().coerceAtMost(100) else 0

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AquaBuddy 💧",
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Text(
                text = "$consumed / $target ml ($percentage%)",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            )

            Spacer(modifier = GlanceModifier.height(8.dp))

            Button(
                text = "+250ml",
                onClick = actionRunCallback<QuickLogWaterActionCallback>(
                    actionParametersOf(QuickLogWaterActionCallback.KEY_AMOUNT to 250)
                )
            )
        }
    }
}

class QuickLogWaterActionCallback : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val amount = parameters[KEY_AMOUNT] ?: 250
        val repository = WaterTrackingApp.instance.repository
        CoroutineScope(Dispatchers.IO).launch {
            repository.logWater(amount, "Widget Quick Log")
        }
    }

    companion object {
        val KEY_AMOUNT = ActionParameters.Key<Int>("key_amount")
    }
}
