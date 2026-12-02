package com.lawfirm.manager.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import com.lawfirm.manager.data.local.entity.CaseEntity
import com.lawfirm.manager.data.local.entity.SessionEntity
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AlarmScheduler {

    const val EXTRA_SESSION_ID = "extra_session_id"
    const val EXTRA_CLIENT_NAME = "extra_client_name"
    const val EXTRA_COURT_NAME = "extra_court_name"
    const val EXTRA_CASE_NUMBER = "extra_case_number"
    const val EXTRA_REQUIRED_NEXT = "extra_required_next"
    const val EXTRA_SESSION_TIME = "extra_session_time"

    fun scheduleSessionAlarm(
        context: Context,
        session: SessionEntity,
        caseEntity: CaseEntity,
        alarmHour: Int,
        alarmMinute: Int
    ) {
        if (!session.alarmEnabled || session.isCompleted) return

        // Calculate 1 day before sessionDateMillis at alarmHour:alarmMinute
        val triggerCal = Calendar.getInstance().apply {
            timeInMillis = session.sessionDateMillis
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, alarmHour)
            set(Calendar.MINUTE, alarmMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val triggerMillis = triggerCal.timeInMillis
        if (triggerMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SessionAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SESSION_ID, session.id)
            putExtra(EXTRA_CLIENT_NAME, caseEntity.clientName)
            putExtra(EXTRA_COURT_NAME, "${caseEntity.courtName} - ${caseEntity.circuit}")
            putExtra(EXTRA_CASE_NUMBER, caseEntity.caseNumber)
            putExtra(EXTRA_REQUIRED_NEXT, session.requiredForNext.ifBlank { "مراجعة ملف القضية والاستعداد للجلسة" })
            putExtra(EXTRA_SESSION_TIME, session.sessionDateMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            session.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerMillis, pendingIntent),
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } else {
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerMillis, pendingIntent),
                pendingIntent
            )
        }

        // Backup WorkManager task for guaranteed reliability
        val delay = triggerMillis - System.currentTimeMillis()
        val data = workDataOf(
            EXTRA_SESSION_ID to session.id,
            EXTRA_CLIENT_NAME to caseEntity.clientName,
            EXTRA_COURT_NAME to "${caseEntity.courtName} - ${caseEntity.circuit}",
            EXTRA_CASE_NUMBER to caseEntity.caseNumber,
            EXTRA_REQUIRED_NEXT to session.requiredForNext,
            EXTRA_SESSION_TIME to session.sessionDateMillis
        )
        val workRequest = OneTimeWorkRequestBuilder<AlarmBackupWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("session_alarm_${session.id}")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "session_alarm_${session.id}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelSessionAlarm(context: Context, sessionId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SessionAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            sessionId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        WorkManager.getInstance(context).cancelUniqueWork("session_alarm_$sessionId")
    }
}
