package com.howzat.cricket.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.howzat.cricket.data.model.WidgetFilter
import com.howzat.cricket.data.repository.CricketRepository

object WidgetActionKeys {
    val FILTER_NAME = ActionParameters.Key<String>("filter_name")
}

class ToggleWidgetFilterAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val filterName = parameters[WidgetActionKeys.FILTER_NAME] ?: WidgetFilter.ALL.name
        val filter = runCatching { WidgetFilter.valueOf(filterName) }.getOrDefault(WidgetFilter.ALL)
        CricketRepository.getInstance(context).setWidgetFilter(filter)
        HowzatScoresWidget().updateAll(context)
    }
}

class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        CricketRepository.getInstance(context).refreshNow()
        HowzatScoresWidget().updateAll(context)
    }
}

object WidgetSync {
    suspend fun updateAll(context: Context) {
        runCatching {
            HowzatScoresWidget().updateAll(context)
        }
    }
}
