package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentWithContent
import com.yape.docvault.app.domain.repository.DocumentRepository
import javax.inject.Inject

class GetDocumentContent @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(id: String): Result<DocumentWithContent> = repository.getDocumentContent(id)
}
