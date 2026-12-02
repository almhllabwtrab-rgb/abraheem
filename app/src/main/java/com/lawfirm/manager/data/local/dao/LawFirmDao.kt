package com.lawfirm.manager.data.local.dao

import androidx.room.*
import com.lawfirm.manager.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LawFirmDao {
    // Cases
    @Query("SELECT * FROM cases ORDER BY createdAt DESC")
    fun getAllCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    fun getCaseById(caseId: Long): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    suspend fun getCaseByIdSync(caseId: Long): CaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: CaseEntity): Long

    @Update
    suspend fun updateCase(caseEntity: CaseEntity)

    @Delete
    suspend fun deleteCase(caseEntity: CaseEntity)

    // Sessions
    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY sessionDateMillis DESC")
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE sessionDateMillis >= :fromMillis AND isCompleted = 0 ORDER BY sessionDateMillis ASC")
    fun getUpcomingSessions(fromMillis: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE sessionDateMillis >= :fromMillis AND isCompleted = 0 AND alarmEnabled = 1")
    suspend fun getFutureAlarmSessionsSync(fromMillis: Long): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionByIdSync(sessionId: Long): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Delete
    suspend fun deleteSession(session: SessionEntity)

    // Payments
    @Query("SELECT * FROM payments WHERE caseId = :caseId ORDER BY paymentDateMillis DESC")
    fun getPaymentsForCase(caseId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    // Documents
    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY addedAt DESC")
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity): Long

    @Delete
    suspend fun deleteDocument(doc: DocumentEntity)
}
