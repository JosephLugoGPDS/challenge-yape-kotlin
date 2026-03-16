package com.yape.docvault.app.data.repository

import com.yape.docvault.app.core.errors.Failure
import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.data.datasource.BiometricAuthenticatorProvider
import com.yape.docvault.app.data.datasource.BiometricDatasource
import com.yape.docvault.app.data.datasource.EncryptionDatasource
import com.yape.docvault.app.data.datasource.SecureDocumentLocalDatasource
import com.yape.docvault.app.data.model.DocumentModel
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.domain.entity.DocumentWithContent
import com.yape.docvault.app.domain.repository.DocumentRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val local: SecureDocumentLocalDatasource,
    private val encryption: EncryptionDatasource,
    private val biometric: BiometricDatasource,
    private val biometricAuth: BiometricAuthenticatorProvider,
) : DocumentRepository {

    override suspend fun getDocuments(typeFilter: DocumentType?): Result<List<DocumentEntity>> {
        return runCatching {
            var list = local.getDocumentList()
            if (typeFilter != null) list = list.filter { it.type == typeFilter }
            list.sortedByDescending { it.createdAt }.map { it.toEntity() }
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { Result.Error(Failure.Storage(it.message)) },
        )
    }

    override suspend fun getDocumentById(id: String): Result<DocumentEntity> {
        return try {
            val model = local.getDocumentList().find { it.id == id } ?: return Result.Error(Failure.DocumentNotFound())
            Result.Success(model.toEntity())
        } catch (e: Exception) {
            Result.Error(Failure.Storage(e.message))
        }
    }

    override suspend fun addDocument(name: String, type: DocumentType, bytes: ByteArray, locationStreet: String?): Result<DocumentEntity> {
        return runCatching {
            val id = "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
            val encrypted = encryption.encrypt(bytes)
            local.writeEncryptedContent(id, encrypted)
            val model = DocumentModel(
                id = id, name = name, type = type,
                createdAt = java.time.Instant.now().toString(),
                locationStreet = locationStreet, accessLogs = emptyList(),
            )
            val list = local.getDocumentList().toMutableList()
            list.add(model)
            local.saveDocumentList(list)
            Result.Success(model.toEntity())
        }.getOrElse {
            Result.Error(if (it is SecurityException) Failure.Encryption(it.message) else Failure.Storage(it.message))
        }
    }

    override suspend fun getDocumentContent(id: String): Result<DocumentWithContent> {
        val docResult = getDocumentById(id)
        val doc = (docResult as? Result.Success)?.data ?: return when (docResult) {
            is Result.Error -> docResult
            else -> Result.Error(Failure.DocumentNotFound())
        }
        return runCatching {
            val encrypted = local.readEncryptedContent(id) ?: return@runCatching Result.Error(Failure.Storage("Content not found"))
            val decrypted = encryption.decrypt(encrypted)
            Result.Success(DocumentWithContent(document = doc, contentBytes = decrypted))
        }.getOrElse { Result.Error(Failure.Encryption(it.message)) }
    }

    override suspend fun logAccess(id: String): Result<Boolean> {
        return runCatching {
            val list = local.getDocumentList().toMutableList()
            val idx = list.indexOfFirst { it.id == id }
            if (idx < 0) return@runCatching Result.Error(Failure.DocumentNotFound())
            val model = list[idx]
            list[idx] = model.copy(accessLogs = model.accessLogs + java.time.Instant.now().toString())
            local.saveDocumentList(list)
            Result.Success(true)
        }.getOrElse { Result.Error(Failure.Storage(it.message)) }
    }

    override suspend fun removeDocument(id: String): Result<Boolean> {
        return runCatching {
            val list = local.getDocumentList().filter { it.id != id }
            if (list.size == local.getDocumentList().size) return@runCatching Result.Error(Failure.DocumentNotFound())
            local.saveDocumentList(list)
            local.deleteContentFile(id)
            Result.Success(true)
        }.getOrElse { Result.Error(Failure.Storage(it.message)) }
    }

    override suspend fun canCheckBiometrics(): Result<Boolean> {
        return try {
            Result.Success(biometric.canAuthenticate())
        } catch (e: Exception) {
            Result.Error(Failure.Biometric(e.message))
        }
    }

    override suspend fun authenticateWithBiometrics(): Result<Boolean> {
        return try {
            val authenticator = biometricAuth.get() ?: return Result.Error(Failure.Biometric("UI not ready"))
            val ok = authenticator.authenticate("Autentícate para acceder al documento")
            if (ok) Result.Success(true) else Result.Error(Failure.Biometric("Autenticación cancelada"))
        } catch (e: Exception) {
            Result.Error(Failure.Biometric(e.message))
        }
    }
}
