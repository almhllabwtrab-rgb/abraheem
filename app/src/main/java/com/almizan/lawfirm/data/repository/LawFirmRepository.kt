package com.almizan.lawfirm.data.repository

import com.almizan.lawfirm.data.local.AppDatabase
import com.almizan.lawfirm.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class LawFirmRepository(private val db: AppDatabase) {
    // Cases
    fun getAllCases(): Flow<List<CaseEntity>> = db.caseDao().getAllCases()
    fun getCaseById(id: Long): Flow<CaseEntity?> = db.caseDao().getCaseById(id)
    suspend fun getCaseByIdSync(id: Long): CaseEntity? = db.caseDao().getCaseByIdSync(id)
    suspend fun saveCase(caseEntity: CaseEntity): Long = db.caseDao().insertCase(caseEntity)
    suspend fun updateCase(caseEntity: CaseEntity) = db.caseDao().updateCase(caseEntity)
    suspend fun deleteCase(caseEntity: CaseEntity) = db.caseDao().deleteCase(caseEntity)
    fun getActiveCasesCount(): Flow<Int> = db.caseDao().getActiveCasesCount()

    // Sessions
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> = db.sessionDao().getSessionsForCase(caseId)
    fun getUpcomingSessions(fromMillis: Long): Flow<List<SessionEntity>> = db.sessionDao().getUpcomingSessions(fromMillis)
    suspend fun getAllScheduledAlarmSessions(nowMillis: Long): List<SessionEntity> =
        db.sessionDao().getAllScheduledAlarmSessions(nowMillis)
    suspend fun saveSession(session: SessionEntity): Long = db.sessionDao().insertSession(session)
    suspend fun updateSession(session: SessionEntity) = db.sessionDao().updateSession(session)
    suspend fun deleteSession(session: SessionEntity) = db.sessionDao().deleteSession(session)

    // Documents
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> = db.documentDao().getDocumentsForCase(caseId)
    suspend fun saveDocument(doc: DocumentEntity): Long = db.documentDao().insertDocument(doc)
    suspend fun deleteDocument(doc: DocumentEntity) = db.documentDao().deleteDocument(doc)

    // Fees
    fun getPaymentsForCase(caseId: Long): Flow<List<FeePaymentEntity>> = db.feePaymentDao().getPaymentsForCase(caseId)
    fun getTotalCollectedFees(): Flow<Double> = db.feePaymentDao().getTotalCollectedFees()
    fun getTotalAgreedFees(): Flow<Double> = db.feePaymentDao().getTotalAgreedFees()
    suspend fun savePayment(payment: FeePaymentEntity): Long = db.feePaymentDao().insertPayment(payment)
    suspend fun deletePayment(payment: FeePaymentEntity) = db.feePaymentDao().deletePayment(payment)

    // Legal Deadlines
    fun getAllDeadlines(): Flow<List<LegalDeadlineEntity>> = db.legalDeadlineDao().getAllDeadlines()
    suspend fun saveDeadline(deadline: LegalDeadlineEntity): Long = db.legalDeadlineDao().insertDeadline(deadline)
    suspend fun deleteDeadline(deadline: LegalDeadlineEntity) = db.legalDeadlineDao().deleteDeadline(deadline)
}
