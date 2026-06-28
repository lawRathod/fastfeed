package com.lawrathod.fastfeed.util

import com.lawrathod.fastfeed.data.model.FeedConfig
import java.time.LocalTime

object TimeOfDayResolver {
    fun resolve(time: LocalTime, configs: List<FeedConfig>): FeedConfig? {
        val minutes = time.hour * 60 + time.minute
        return configs.firstOrNull { config ->
            config.timeRanges.any { range ->
                val start = range.startHour * 60 + range.startMinute
                val end = range.endHour * 60 + range.endMinute
                if (start <= end) minutes in start..end else minutes >= start || minutes <= end
            }
        }
    }
}
