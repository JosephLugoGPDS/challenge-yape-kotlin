package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.domain.repository.DocumentRepository
import javax.inject.Inject

class AddDocument @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(name: String, type: DocumentType, bytes: ByteArray, locationStreet: String? = null): Result<DocumentEntity> =
        repository.addDocument(name, type, bytes, locationStreet)
}
