package com.yape.docvault.app.data.datasource

interface BiometricAuthenticator {
    suspend fun authenticate(reason: String): Boolean
}

interface BiometricAuthenticatorProvider {
    fun get(): BiometricAuthenticator?
}
