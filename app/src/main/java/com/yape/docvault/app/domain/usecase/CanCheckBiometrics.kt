package com.yape.docvault.app.domain.usecase

import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.repository.DocumentRepository
import javax.inject.Inject

class CanCheckBiometrics @Inject constructor(private val repository: DocumentRepository) {
    suspend operator fun invoke(): Result<Boolean> = repository.canCheckBiometrics()
}
