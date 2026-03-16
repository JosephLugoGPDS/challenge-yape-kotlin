package com.yape.docvault.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.yape.docvault.app.data.datasource.BiometricAuthenticatorHolder
import com.yape.docvault.app.presentation.di.LocalBiometricHolder
import com.yape.docvault.app.presentation.navigation.DocVaultNavHost
import com.yape.docvault.app.presentation.theme.DocVaultAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var biometricHolder: BiometricAuthenticatorHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalBiometricHolder provides biometricHolder) {
                DocVaultAppTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        DocVaultNavHost()
                    }
                }
            }
        }
    }
}
