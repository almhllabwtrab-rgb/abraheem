package com.lawfirm.manager.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lawfirm.manager.data.local.AppDatabase
import com.lawfirm.manager.data.preferences.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)
                    val settings = SettingsManager(context).settingsFlow.first()
                    val futureSessions = db.lawFirmDao().getFutureAlarmSessionsSync(System.currentTimeMillis())
                    for (session in futureSessions) {
                        val caseEntity = db.lawFirmDao().getCaseByIdSync(session.caseId)
                        if (caseEntity != null) {
                            AlarmScheduler.scheduleSessionAlarm(
                                context,
                                session,
                                caseEntity,
                                settings.alarmHour,
                                settings.alarmMinute
                            )
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
