package com.yape.docvault.app.core.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import java.io.InputStreamReader

private fun parseColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    val value = when (clean.length) {
        6 -> 0xFF000000 or clean.toLong(16)
        8 -> clean.toLong(16) and 0xFFFFFFFFL
        else -> 0xFF000000
    }
    return Color(value.toInt())
}

object ThemeLoader {
    private const val ASSET_PATH = "design_system/docvault_theme.json"

    fun loadFromAssets(context: Context): DocVaultThemeConfig? {
        return try {
            context.assets.open(ASSET_PATH).use { stream ->
                val json = Gson().fromJson(InputStreamReader(stream), JsonObject::class.java)
                DocVaultThemeConfig.fromJson(json)
            }
        } catch (_: Exception) {
            null
        }
    }
}

data class DocVaultThemeConfig(
    val lightColors: DocVaultColors,
    val darkColors: DocVaultColors,
    val spacing: DocVaultSpacing,
    val shape: DocVaultShape = DocVaultShape.Default,
) {
    companion object {
        fun fromJson(json: JsonObject): DocVaultThemeConfig {
            val colors = json.getAsJsonObject("Colors")
            val lightColors = colors?.getAsJsonObject("Light")?.let { parseColors(it) } ?: DocVaultColors.Light
            val darkColors = colors?.getAsJsonObject("Dark")?.let { parseColors(it) } ?: DocVaultColors.Dark
            val spacing = json.getAsJsonObject("spacing")?.let { parseSpacing(it) } ?: DocVaultSpacing.Default
            val shape = json.getAsJsonObject("shape")?.let { parseShape(it) } ?: DocVaultShape.Default
            return DocVaultThemeConfig(lightColors = lightColors, darkColors = darkColors, spacing = spacing, shape = shape)
        }
        private fun parseColors(json: JsonObject): DocVaultColors {
            fun s(key: String, default: String) = json.get(key)?.asString ?: default
            return DocVaultColors(
                primary = parseColor(s("primary", "#6A3EA1")),
                primaryContainer = parseColor(s("primaryContainer", "#F0E6FF")),
                onPrimary = parseColor(s("onPrimary", "#FFFFFF")),
                onPrimaryContainer = parseColor(s("onPrimaryContainer", "#2A0F4A")),
                surface = parseColor(s("surface", "#FFFFFF")),
                surfaceVariant = parseColor(s("surfaceVariant", "#F8F7FA")),
                surfaceContainerHighest = parseColor(s("surfaceContainerHighest", "#EFEDF2")),
                onSurface = parseColor(s("onSurface", "#1E1B2A")),
                onSurfaceVariant = parseColor(s("onSurfaceVariant", "#4A4459")),
                outline = parseColor(s("outline", "#CAC4D0")),
                outlineVariant = parseColor(s("outlineVariant", "#E5E0E9")),
                error = parseColor(s("error", "#D32F2F")),
                onError = parseColor(s("onError", "#FFFFFF")),
                errorContainer = parseColor(s("errorContainer", "#FFDAD6")),
                onErrorContainer = parseColor(s("onErrorContainer", "#410002")),
                success = parseColor(s("success", "#2E7D32")),
            )
        }
        private fun parseSpacing(json: JsonObject): DocVaultSpacing {
            fun f(key: String, default: Float): Float {
                val el = json.get(key) as? JsonPrimitive ?: return default
                return el.asNumber.toFloat()
            }
            return DocVaultSpacing(
                xs = f("xs", 4f), s = f("s", 8f), m = f("m", 12f), l = f("l", 16f),
                xl = f("xl", 20f), xxl = f("2xl", 24f), xxxl = f("3xl", 32f),
                xxxxl = f("4xl", 40f), xxxxxl = f("5xl", 48f),
            )
        }
        private fun parseShape(json: JsonObject): DocVaultShape {
            fun f(key: String, default: Float): Float {
                val el = json.get(key) as? JsonPrimitive ?: return default
                return el.asNumber.toFloat()
            }
            return DocVaultShape(
                medium = f("medium", 12f), large = f("large", 16f),
                extraLarge = f("extraLarge", 24f), bottomSheet = f("bottomSheet", 24f),
            )
        }
    }
}
