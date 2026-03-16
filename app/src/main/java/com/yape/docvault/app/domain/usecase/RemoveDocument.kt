package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.repository.DocumentRepository
import javax.inject.Inject

class RemoveDocument @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(id: String): Result<Boolean> = repository.removeDocument(id)
}
