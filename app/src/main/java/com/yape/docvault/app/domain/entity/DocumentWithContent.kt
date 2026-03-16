package com.yape.docvault.app.domain.entity

data class DocumentWithContent(
    val document: DocumentEntity,
    val contentBytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as DocumentWithContent
        if (!document.equals(other.document)) return false
        if (!contentBytes.contentEquals(other.contentBytes)) return false
        return true
    }
    override fun hashCode(): Int {
        var result = document.hashCode()
        result = 31 * result + contentBytes.contentHashCode()
        return result
    }
}
