package com.yape.docvault.app.presentation.documentdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yape.docvault.app.domain.entity.DocumentAccessLog
import com.yape.docvault.app.presentation.theme.DocVaultTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun Float.toDp() = this.toInt().dp

@Composable
fun AccessHistorySheet(
    accessLogs: List<DocumentAccessLog>,
    onDismiss: () -> Unit,
) {
    val spacing = DocVaultTheme.spacing

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.m.toDp(), bottom = spacing.l.toDp()),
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
            text = "Últimos accesos",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = spacing.l.toDp()),
        )

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.l.toDp(), vertical = spacing.m.toDp()),
        ) {
            accessLogs.reversed().forEachIndexed { index, log ->
                if (index > 0) {
                    Divider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = spacing.s.toDp()),
                    )
                }
                Text(
                    text = formatAccessDate(log.accessedAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = spacing.s.toDp()),
                )
            }
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.l.toDp()),
        ) {
            Text("Cerrar", style = MaterialTheme.typography.labelLarge)
        }
    }
}

private fun formatAccessDate(epochMillis: Long): String {
    val sdf = SimpleDateFormat("d MMMM yyyy • HH:mm", Locale.getDefault())
    return sdf.format(Date(epochMillis))
}
