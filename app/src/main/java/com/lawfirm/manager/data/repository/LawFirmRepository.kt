package com.lawfirm.manager.data.repository

import com.lawfirm.manager.data.local.dao.LawFirmDao
import com.lawfirm.manager.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class LawFirmRepository(private val dao: LawFirmDao) {
    val allCases: Flow<List<CaseEntity>> = dao.getAllCases()
    val allPayments: Flow<List<PaymentEntity>> = dao.getAllPayments()

    fun getCaseById(id: Long): Flow<CaseEntity?> = dao.getCaseById(id)
    suspend fun getCaseByIdSync(id: Long): CaseEntity? = dao.getCaseByIdSync(id)
    suspend fun insertCase(caseEntity: CaseEntity): Long = dao.insertCase(caseEntity)
    suspend fun updateCase(caseEntity: CaseEntity) = dao.updateCase(caseEntity)
    suspend fun deleteCase(caseEntity: CaseEntity) = dao.deleteCase(caseEntity)

    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> = dao.getSessionsForCase(caseId)
    fun getUpcomingSessions(fromMillis: Long): Flow<List<SessionEntity>> = dao.getUpcomingSessions(fromMillis)
    suspend fun getFutureAlarmSessionsSync(fromMillis: Long): List<SessionEntity> = dao.getFutureAlarmSessionsSync(fromMillis)
    suspend fun getSessionByIdSync(sessionId: Long): SessionEntity? = dao.getSessionByIdSync(sessionId)
    suspend fun insertSession(session: SessionEntity): Long = dao.insertSession(session)
    suspend fun updateSession(session: SessionEntity) = dao.updateSession(session)
    suspend fun deleteSession(session: SessionEntity) = dao.deleteSession(session)

    fun getPaymentsForCase(caseId: Long): Flow<List<PaymentEntity>> = dao.getPaymentsForCase(caseId)
    suspend fun insertPayment(payment: PaymentEntity): Long = dao.insertPayment(payment)
    suspend fun deletePayment(payment: PaymentEntity) = dao.deletePayment(payment)

    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> = dao.getDocumentsForCase(caseId)
    suspend fun insertDocument(doc: DocumentEntity): Long = dao.insertDocument(doc)
    suspend fun deleteDocument(doc: DocumentEntity) = dao.deleteDocument(doc)
}
