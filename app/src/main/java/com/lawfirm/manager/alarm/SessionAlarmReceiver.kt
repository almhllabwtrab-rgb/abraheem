package com.lawfirm.manager.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.lawfirm.manager.R

class SessionAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "law_firm_session_alarm_channel"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val sessionId = intent.getLongExtra(AlarmScheduler.EXTRA_SESSION_ID, -1L)
        val clientName = intent.getStringExtra(AlarmScheduler.EXTRA_CLIENT_NAME) ?: "موكل"
        val courtName = intent.getStringExtra(AlarmScheduler.EXTRA_COURT_NAME) ?: "المحكمة"
        val caseNumber = intent.getStringExtra(AlarmScheduler.EXTRA_CASE_NUMBER) ?: ""
        val requiredNext = intent.getStringExtra(AlarmScheduler.EXTRA_REQUIRED_NEXT) ?: ""
        val sessionTime = intent.getLongExtra(AlarmScheduler.EXTRA_SESSION_TIME, System.currentTimeMillis())

        triggerFullScreenAlarm(context, sessionId, clientName, courtName, caseNumber, requiredNext, sessionTime)
    }

    fun triggerFullScreenAlarm(
        context: Context,
        sessionId: Long,
        clientName: String,
        courtName: String,
        caseNumber: String,
        requiredNext: String,
        sessionTime: Long
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تنبيهات الجلسات القضائية العاجلة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيه كامل الشاشة قبل موعد الجلسة بيوم واحد"
                enableVibration(true)
                setBypassDnd(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmScheduler.EXTRA_SESSION_ID, sessionId)
            putExtra(AlarmScheduler.EXTRA_CLIENT_NAME, clientName)
            putExtra(AlarmScheduler.EXTRA_COURT_NAME, courtName)
            putExtra(AlarmScheduler.EXTRA_CASE_NUMBER, caseNumber)
            putExtra(AlarmScheduler.EXTRA_REQUIRED_NEXT, requiredNext)
            putExtra(AlarmScheduler.EXTRA_SESSION_TIME, sessionTime)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            sessionId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_justice_scale)
            .setContentTitle("تذكير جلسة غداً - قضية رقم $caseNumber")
            .setContentText("الموكل: $clientName | $courtName")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .setOngoing(true)
            .build()

        notificationManager.notify(sessionId.toInt(), notification)

        try {
            context.startActivity(fullScreenIntent)
        } catch (_: Exception) {
            // Relies on FullScreenIntent notification when background start is restricted
        }
    }
}
