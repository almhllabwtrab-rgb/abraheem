package com.lawfirm.manager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseNumber: String,
    val caseType: String, // مدني، جنائي، تجاري، أحوال شخصية، إداري، عمالي
    val courtName: String,
    val circuit: String,
    val clientName: String,
    val clientRole: String, // مدعي / مدعى عليه / مستأنف / مستأنف ضده
    val opponentName: String,
    val subject: String,
    val totalFees: Double = 0.0,
    val status: String = "جارية", // جارية، محجوزة للحكم، منتهية
    val createdAt: Long = System.currentTimeMillis()
)
