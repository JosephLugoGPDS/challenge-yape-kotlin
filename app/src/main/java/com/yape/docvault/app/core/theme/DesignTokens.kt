package com.yape.docvault.app.core.theme

import androidx.compose.ui.graphics.Color

data class DocVaultColors(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val onPrimaryContainer: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val success: Color,
) {
    companion object {
        private fun parseHex(hex: String): Color {
            val clean = hex.removePrefix("#")
            val value = when (clean.length) {
                6 -> 0xFF000000 or clean.toLong(16)
                8 -> clean.toLong(16) and 0xFFFFFFFFL
                else -> 0xFF000000
            }
            return Color(value.toInt())
        }
        val Light = DocVaultColors(
            primary = parseHex("#6A3EA1"),
            primaryContainer = parseHex("#F0E6FF"),
            onPrimary = parseHex("#FFFFFF"),
            onPrimaryContainer = parseHex("#2A0F4A"),
            surface = parseHex("#FFFFFF"),
            surfaceVariant = parseHex("#F8F7FA"),
            surfaceContainerHighest = parseHex("#EFEDF2"),
            onSurface = parseHex("#1E1B2A"),
            onSurfaceVariant = parseHex("#4A4459"),
            outline = parseHex("#CAC4D0"),
            outlineVariant = parseHex("#E5E0E9"),
            error = parseHex("#D32F2F"),
            onError = parseHex("#FFFFFF"),
            errorContainer = parseHex("#FFDAD6"),
            onErrorContainer = parseHex("#410002"),
            success = parseHex("#2E7D32"),
        )
        val Dark = DocVaultColors(
            primary = parseHex("#C68BFF"),
            primaryContainer = parseHex("#3F2670"),
            onPrimary = parseHex("#2A0F4A"),
            onPrimaryContainer = parseHex("#F0E6FF"),
            surface = parseHex("#12101A"),
            surfaceVariant = parseHex("#26232F"),
            surfaceContainerHighest = parseHex("#332F3C"),
            onSurface = parseHex("#F5EFF9"),
            onSurfaceVariant = parseHex("#CBC4D4"),
            outline = parseHex("#938F99"),
            outlineVariant = parseHex("#4A4459"),
            error = parseHex("#F88078"),
            onError = parseHex("#601410"),
            errorContainer = parseHex("#93000A"),
            onErrorContainer = parseHex("#FFDAD6"),
            success = parseHex("#81C784"),
        )
    }
}

data class DocVaultSpacing(
    val xs: Float = 4f,
    val s: Float = 8f,
    val m: Float = 12f,
    val l: Float = 16f,
    val xl: Float = 20f,
    val xxl: Float = 24f,
    val xxxl: Float = 32f,
    val xxxxl: Float = 40f,
    val xxxxxl: Float = 48f,
) {
    companion object {
        val Default = DocVaultSpacing()
    }
}

data class DocVaultShape(
    val medium: Float = 12f,
    val large: Float = 16f,
    val extraLarge: Float = 24f,
    val bottomSheet: Float = 24f,
) {
    companion object {
        val Default = DocVaultShape()
    }
}
