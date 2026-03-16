package com.yape.docvault.app.core.errors

sealed class Failure(val message: String? = null) {
    class Storage(message: String? = null) : Failure(message)
    class Encryption(message: String? = null) : Failure(message)
    class Biometric(message: String? = null) : Failure(message)
    class Location(message: String? = null) : Failure(message)
    class DocumentNotFound(message: String? = null) : Failure(message)
    class Permission(message: String? = null) : Failure(message)
}
