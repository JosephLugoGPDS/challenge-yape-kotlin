package com.yape.docvault.app.presentation.documentlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yape.docvault.app.core.result.Result
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.domain.usecase.AddDocument
import com.yape.docvault.app.domain.usecase.GetDocuments
import com.yape.docvault.app.data.datasource.LocationDatasource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DocumentListUiState(
    val status: DocumentListStatus = DocumentListStatus.Initial,
    val documents: List<DocumentEntity> = emptyList(),
    val typeFilter: DocumentType? = null,
    val errorMessage: String? = null,
)

enum class DocumentListStatus { Initial, Loading, Loaded, Error }

@HiltViewModel
class DocumentListViewModel @Inject constructor(
    private val getDocuments: GetDocuments,
    private val addDocumentUseCase: AddDocument,
    private val locationDatasource: LocationDatasource,
) : ViewModel() {

    private val _state = MutableStateFlow(DocumentListUiState())
    val state: StateFlow<DocumentListUiState> = _state.asStateFlow()

    init {
        loadDocuments()
    }

    fun loadDocuments(typeFilter: DocumentType? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(status = DocumentListStatus.Loading, typeFilter = typeFilter)
            when (val result = getDocuments(typeFilter)) {
                is Result.Success -> _state.value = _state.value.copy(
                    status = DocumentListStatus.Loaded,
                    documents = result.data,
                    errorMessage = null,
                )
                is Result.Error -> _state.value = _state.value.copy(
                    status = DocumentListStatus.Error,
                    errorMessage = result.failure.message ?: "Error al cargar",
                )
            }
        }
    }

    fun setFilter(type: DocumentType?) {
        loadDocuments(typeFilter = type)
    }

    fun addDocument(name: String, type: DocumentType, bytes: ByteArray) {
        viewModelScope.launch {
            val locationStreet = locationDatasource.getCurrentStreetAddress()
            when (val result = addDocumentUseCase(name, type, bytes, locationStreet)) {
                is Result.Success -> loadDocuments(_state.value.typeFilter)
                is Result.Error -> _state.value = _state.value.copy(
                    status = DocumentListStatus.Error,
                    errorMessage = result.failure.message ?: "Error al agregar",
                )
            }
        }
    }
}
