package com.yape.docvault.app.data.datasource

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricAuthenticatorHolder @Inject constructor() : BiometricAuthenticatorProvider {
    var current: BiometricAuthenticator? = null
    override fun get(): BiometricAuthenticator? = current
}
