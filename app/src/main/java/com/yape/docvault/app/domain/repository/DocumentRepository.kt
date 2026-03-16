package com.yape.docvault.app.domain.repository

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.domain.entity.DocumentWithContent

interface DocumentRepository {
    suspend fun getDocuments(typeFilter: DocumentType? = null): Result<List<DocumentEntity>>
    suspend fun getDocumentById(id: String): Result<DocumentEntity>
    suspend fun addDocument(name: String, type: DocumentType, bytes: ByteArray, locationStreet: String? = null): Result<DocumentEntity>
    suspend fun getDocumentContent(id: String): Result<DocumentWithContent>
    suspend fun logAccess(id: String): Result<Boolean>
    suspend fun removeDocument(id: String): Result<Boolean>
    suspend fun canCheckBiometrics(): Result<Boolean>
    suspend fun authenticateWithBiometrics(): Result<Boolean>
}
