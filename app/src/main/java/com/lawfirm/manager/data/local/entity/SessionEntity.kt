package com.lawfirm.manager.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = CaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val sessionDateMillis: Long,
    val whatHappened: String, // ما تم في الجلسة
    val requiredForNext: String, // المطلوب للجلسة القادمة
    val isCompleted: Boolean = false,
    val alarmEnabled: Boolean = true
)
