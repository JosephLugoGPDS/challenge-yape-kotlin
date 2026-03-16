package com.yape.docvault.app.data.datasource

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BiometricDatasource @Inject constructor(private val context: Context) {
    private val biometricManager = BiometricManager.from(context)
    fun canAuthenticate(): Boolean = biometricManager.canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
}
