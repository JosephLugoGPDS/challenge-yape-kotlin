package com.yape.docvault.app.presentation.documentdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentWithContent
import com.yape.docvault.app.domain.usecase.AuthenticateWithBiometrics
import com.yape.docvault.app.domain.usecase.CanCheckBiometrics
import com.yape.docvault.app.domain.usecase.GetDocumentById
import com.yape.docvault.app.domain.usecase.GetDocumentContent
import com.yape.docvault.app.domain.usecase.LogAccess
import com.yape.docvault.app.domain.usecase.RemoveDocument
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DocumentDetailUiState {
    data object Initial : DocumentDetailUiState()
    data object Loading : DocumentDetailUiState()
    data class MetadataLoaded(val document: DocumentEntity, val biometricAvailable: Boolean) : DocumentDetailUiState()
    data class Error(val message: String) : DocumentDetailUiState()
    data class BiometricFailed(val message: String) : DocumentDetailUiState()
    data class ContentLoaded(val document: DocumentEntity, val content: DocumentWithContent) : DocumentDetailUiState()
    data object DocumentRemoved : DocumentDetailUiState()
}

@HiltViewModel
class DocumentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDocumentById: GetDocumentById,
    private val canCheckBiometrics: CanCheckBiometrics,
    private val authenticateWithBiometrics: AuthenticateWithBiometrics,
    private val getDocumentContent: GetDocumentContent,
    private val logAccess: LogAccess,
    private val removeDocument: RemoveDocument,
) : ViewModel() {

    private val documentId: String = savedStateHandle.get<String>("documentId") ?: ""
    private val _state = MutableStateFlow<DocumentDetailUiState>(DocumentDetailUiState.Initial)
    val state: StateFlow<DocumentDetailUiState> = _state.asStateFlow()

    init {
        loadMetadata()
    }

    fun loadMetadata() {
        viewModelScope.launch {
            _state.value = DocumentDetailUiState.Loading
            when (val result = getDocumentById(documentId)) {
                is Result.Success -> {
                    val bio = (canCheckBiometrics() as? Result.Success)?.data == true
                    _state.value = DocumentDetailUiState.MetadataLoaded(result.data, bio)
                }
                is Result.Error -> _state.value = DocumentDetailUiState.Error(result.failure.message ?: "Error")
            }
        }
    }

    fun authenticateAndLoadContent() {
        viewModelScope.launch {
            when (val auth = authenticateWithBiometrics()) {
                is Result.Success -> if (auth.data == true) loadContent() else _state.value = DocumentDetailUiState.BiometricFailed("Autenticación fallida")
                is Result.Error -> _state.value = DocumentDetailUiState.BiometricFailed(auth.failure.message ?: "Biometría no disponible")
            }
        }
    }

    private suspend fun loadContent() {
        logAccess(documentId)
        when (val result = getDocumentContent(documentId)) {
            is Result.Success -> _state.value = DocumentDetailUiState.ContentLoaded(result.data.document, result.data)
            is Result.Error -> _state.value = DocumentDetailUiState.Error(result.failure.message ?: "Error")
        }
    }

    fun removeDocument() {
        viewModelScope.launch {
            when (val auth = authenticateWithBiometrics()) {
                is Result.Success -> if (auth.data == true) {
                    when (removeDocument(documentId)) {
                        is Result.Success -> _state.value = DocumentDetailUiState.DocumentRemoved
                        is Result.Error -> _state.value = DocumentDetailUiState.Error("No se pudo eliminar")
                    }
                } else Unit
                is Result.Error -> _state.value = DocumentDetailUiState.BiometricFailed(auth.failure.message ?: "Error")
            }
        }
    }
}
