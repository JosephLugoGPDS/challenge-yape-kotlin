package com.yape.docvault.app.presentation.theme

import android.app.Application
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.yape.docvault.app.core.theme.DocVaultColors
import com.yape.docvault.app.core.theme.DocVaultShape
import com.yape.docvault.app.core.theme.DocVaultSpacing
import com.yape.docvault.app.core.theme.ThemeLoader

private val LocalDocVaultColors = staticCompositionLocalOf { DocVaultColors.Light }
private val LocalDocVaultSpacing = staticCompositionLocalOf { DocVaultSpacing.Default }
private val LocalDocVaultShape = staticCompositionLocalOf { DocVaultShape.Default }

object DocVaultTheme {
    val colors: DocVaultColors
        @Composable get() = LocalDocVaultColors.current
    val spacing: DocVaultSpacing
        @Composable get() = LocalDocVaultSpacing.current
    val shape: DocVaultShape
        @Composable get() = LocalDocVaultShape.current
}

@Composable
fun DocVaultAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current.applicationContext as Application
    val config = ThemeLoader.loadFromAssets(context)
    val colors = if (darkTheme) config?.darkColors ?: DocVaultColors.Dark else config?.lightColors ?: DocVaultColors.Light
    val spacing = config?.spacing ?: DocVaultSpacing.Default
    val shape = config?.shape ?: DocVaultShape.Default
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary, onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer, onPrimaryContainer = colors.onPrimaryContainer,
            surface = colors.surface, onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceVariant, onSurfaceVariant = colors.onSurfaceVariant,
            error = colors.error, onError = colors.onError,
            errorContainer = colors.errorContainer, onErrorContainer = colors.onErrorContainer,
            outline = colors.outline, outlineVariant = colors.outlineVariant,
        )
    } else {
        lightColorScheme(
            primary = colors.primary, onPrimary = colors.onPrimary,
            primaryContainer = colors.primaryContainer, onPrimaryContainer = colors.onPrimaryContainer,
            surface = colors.surface, onSurface = colors.onSurface,
            surfaceVariant = colors.surfaceVariant, onSurfaceVariant = colors.onSurfaceVariant,
            error = colors.error, onError = colors.onError,
            errorContainer = colors.errorContainer, onErrorContainer = colors.onErrorContainer,
            outline = colors.outline, outlineVariant = colors.outlineVariant,
        )
    }
    CompositionLocalProvider(
        LocalDocVaultColors provides colors,
        LocalDocVaultSpacing provides spacing,
        LocalDocVaultShape provides shape,
    ) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
