package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.repository.DocumentRepository
import javax.inject.Inject

class GetDocumentById @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(id: String): Result<DocumentEntity> = repository.getDocumentById(id)
}
