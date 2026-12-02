package com.lawfirm.manager.alarm

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class AlarmBackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val sessionId = inputData.getLong(AlarmScheduler.EXTRA_SESSION_ID, -1L)
        if (sessionId == -1L) return Result.failure()

        val clientName = inputData.getString(AlarmScheduler.EXTRA_CLIENT_NAME) ?: "موكل"
        val courtName = inputData.getString(AlarmScheduler.EXTRA_COURT_NAME) ?: "المحكمة"
        val caseNumber = inputData.getString(AlarmScheduler.EXTRA_CASE_NUMBER) ?: ""
        val requiredNext = inputData.getString(AlarmScheduler.EXTRA_REQUIRED_NEXT) ?: ""
        val sessionTime = inputData.getLong(AlarmScheduler.EXTRA_SESSION_TIME, System.currentTimeMillis())

        SessionAlarmReceiver().triggerFullScreenAlarm(
            applicationContext,
            sessionId,
            clientName,
            courtName,
            caseNumber,
            requiredNext,
            sessionTime
        )
        return Result.success()
    }
}
