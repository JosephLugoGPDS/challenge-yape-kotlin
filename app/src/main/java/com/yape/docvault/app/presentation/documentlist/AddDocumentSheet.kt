package com.yape.docvault.app.presentation.documentlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yape.docvault.app.presentation.theme.DocVaultTheme

private fun Float.toDp() = this.toInt().dp

@Composable
fun AddDocumentSheet(
    onPickGallery: () -> Unit,
    onPickCamera: () -> Unit,
    onPickPdf: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = DocVaultTheme.spacing
    val padH = spacing.l.toDp()
    val padV = spacing.m.toDp()
    val optionPadding = spacing.xl.toDp()

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = padV, bottom = spacing.l.toDp()),
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.size(32.dp, 4.dp)) {
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 2.dp,
                )
            }
        }

        Text(
            text = "Agregar documento",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = padH),
        )
        Text(
            text = "Elige una fuente para tu documento",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier
                .padding(horizontal = padH)
                .padding(top = spacing.xs.toDp(), bottom = spacing.l.toDp()),
        )

        Divider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            modifier = Modifier.padding(vertical = spacing.s.toDp()),
        )

        AddSheetOption(
            icon = Icons.Default.PhotoLibrary,
            label = "Desde galería",
            contentDescription = "Seleccionar desde galería",
            onClick = { onPickGallery(); onDismiss() },
            modifier = Modifier.padding(horizontal = padH, vertical = optionPadding),
        )
        AddSheetOption(
            icon = Icons.Default.CameraAlt,
            label = "Tomar foto",
            contentDescription = "Capturar con cámara",
            onClick = { onPickCamera(); onDismiss() },
            modifier = Modifier.padding(horizontal = padH, vertical = optionPadding),
        )
        AddSheetOption(
            icon = Icons.Default.PictureAsPdf,
            label = "Archivo PDF",
            contentDescription = "Seleccionar archivo PDF",
            onClick = { onPickPdf(); onDismiss() },
            modifier = Modifier.padding(horizontal = padH, vertical = optionPadding),
        )

        Spacer(modifier = Modifier.height(spacing.l.toDp()))

        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = padH, vertical = spacing.m.toDp()),
        ) {
            Text("Cancelar", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AddSheetOption(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { this.contentDescription = contentDescription }
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DocVaultTheme.spacing.m.toDp()),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
