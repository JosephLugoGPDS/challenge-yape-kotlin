package com.yape.docvault.app.domain.entity

enum class DocumentType(val label: String) {
    PDF("PDF"),
    IMAGE("Imagen");
}

data class DocumentEntity(
    val id: String,
    val name: String,
    val type: DocumentType,
    val createdAt: Long,
    val locationStreet: String? = null,
    val accessLogs: List<DocumentAccessLog> = emptyList(),
)

data class DocumentAccessLog(
    val accessedAt: Long,
)
