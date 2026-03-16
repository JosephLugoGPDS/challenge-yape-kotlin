package com.yape.docvault.app.data.model

import com.yape.docvault.app.domain.entity.DocumentAccessLog
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.google.gson.annotations.SerializedName

data class DocumentModel(
    val id: String,
    val name: String,
    val type: DocumentType,
    @SerializedName("createdAt") val createdAt: String,
    val locationStreet: String? = null,
    val accessLogs: List<String> = emptyList(),
) {
    fun toEntity(): DocumentEntity = DocumentEntity(
        id = id,
        name = name,
        type = type,
        createdAt = java.time.Instant.parse(createdAt).toEpochMilli(),
        locationStreet = locationStreet,
        accessLogs = accessLogs.map { DocumentAccessLog(accessedAt = java.time.Instant.parse(it).toEpochMilli()) },
    )
    companion object {
        fun fromEntity(entity: DocumentEntity): DocumentModel = DocumentModel(
            id = entity.id,
            name = entity.name,
            type = entity.type,
            createdAt = java.time.Instant.ofEpochMilli(entity.createdAt).toString(),
            locationStreet = entity.locationStreet,
            accessLogs = entity.accessLogs.map { java.time.Instant.ofEpochMilli(it.accessedAt).toString() },
        )
    }
}
