package com.palone.paloneapp.utils.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.palone.paloneapp.R

object NotificationChannels {
    const val SUBSTITUTIONS = "substitutions"
    const val TIMETABLE_CHANGES = "timetable_changes"
    const val CURRENT_LESSON = "current_lesson"

    fun create(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        manager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    SUBSTITUTIONS,
                    context.getString(R.string.notif_channel_substitutions),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notif_channel_substitutions_desc)
                },
                NotificationChannel(
                    TIMETABLE_CHANGES,
                    context.getString(R.string.notif_channel_timetable_changes),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.notif_channel_timetable_changes_desc)
                },
                NotificationChannel(
                    CURRENT_LESSON,
                    context.getString(R.string.notif_channel_current_lesson),
                    NotificationManager.IMPORTANCE_LOW 
                ).apply {
                    description = context.getString(R.string.notif_channel_current_lesson_desc)
                }
            )
        )
    }
}