package com.yape.docvault.app.presentation.di

import androidx.compose.runtime.compositionLocalOf
import com.yape.docvault.app.data.datasource.BiometricAuthenticatorHolder

val LocalBiometricHolder = compositionLocalOf<BiometricAuthenticatorHolder?> { null }
