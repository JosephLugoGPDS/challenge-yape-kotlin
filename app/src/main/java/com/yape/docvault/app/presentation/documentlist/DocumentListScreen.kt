package com.yape.docvault.app.presentation.documentlist

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.presentation.theme.DocVaultTheme
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun Float.toDp() = this.toInt().dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentListScreen(
    onDocumentClick: (String) -> Unit,
    viewModel: DocumentListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val spacing = DocVaultTheme.spacing
    val shape = DocVaultTheme.shape

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.use { stream ->
                val bytes = stream.readBytes()
                val name = it.lastPathSegment ?: "image_${System.currentTimeMillis()}.jpg"
                viewModel.addDocument(name, DocumentType.IMAGE, bytes)
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.use { stream ->
                val bytes = stream.readBytes()
                val name = it.lastPathSegment ?: "document_${System.currentTimeMillis()}.pdf"
                viewModel.addDocument(name, DocumentType.PDF, bytes)
            }
        }
    }

    var cameraCaptureFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        cameraCaptureFile?.let { file ->
            if (success && file.exists()) {
                val bytes = file.readBytes()
                viewModel.addDocument(file.name, DocumentType.IMAGE, bytes)
            }
            file.delete()
            cameraCaptureFile = null
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = shape.extraLarge.toInt().dp, topEnd = shape.extraLarge.toInt().dp),
        ) {
            AddDocumentSheet(
                onPickGallery = { galleryLauncher.launch("image/*") },
                onPickCamera = {
                    val file = File(context.cacheDir, "docvault_capture_${System.currentTimeMillis()}.jpg")
                    file.createNewFile()
                    cameraCaptureFile = file
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file,
                    )
                    cameraLauncher.launch(uri)
                },
                onPickPdf = { pdfLauncher.launch("application/pdf") },
                onDismiss = { scope.launch { sheetState.hide() }; showAddSheet = false },
            )
        }
    }

    Scaffold(
        topBar = {
            DocumentListHeader()
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar documento")
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            FilterChipsRow(
                typeFilter = state.typeFilter,
                onFilterChange = { viewModel.setFilter(it) },
            )
            Spacer(Modifier.height(spacing.s.toDp()))
            when (state.status) {
                DocumentListStatus.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
                DocumentListStatus.Error -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.errorMessage ?: "Error", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { viewModel.loadDocuments(state.typeFilter) }) {
                            Text("Reintentar")
                        }
                    }
                }
                DocumentListStatus.Loaded, DocumentListStatus.Initial -> {
                    if (state.documents.isEmpty()) {
                        EmptyDocumentsState()
                    } else {
                        DocumentGrid(
                            documents = state.documents,
                            onDocumentClick = onDocumentClick,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentListHeader() {
    val spacing = DocVaultTheme.spacing
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.l.toDp(), vertical = spacing.m.toDp()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "DocVault",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Perfil",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChipsRow(
    typeFilter: DocumentType?,
    onFilterChange: (DocumentType?) -> Unit,
) {
    val spacing = DocVaultTheme.spacing
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.l.toDp()),
        horizontalArrangement = Arrangement.spacedBy(spacing.s.toDp()),
    ) {
        FilterChip(
            selected = typeFilter == null,
            onClick = { onFilterChange(null) },
            label = { Text("Todos", style = MaterialTheme.typography.labelMedium) },
        )
        FilterChip(
            selected = typeFilter == DocumentType.PDF,
            onClick = { onFilterChange(DocumentType.PDF) },
            label = { Text(DocumentType.PDF.label, style = MaterialTheme.typography.labelMedium) },
        )
        FilterChip(
            selected = typeFilter == DocumentType.IMAGE,
            onClick = { onFilterChange(DocumentType.IMAGE) },
            label = { Text(DocumentType.IMAGE.label, style = MaterialTheme.typography.labelMedium) },
        )
    }
}

@Composable
private fun EmptyDocumentsState() {
    val spacing = DocVaultTheme.spacing
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.FolderOpen,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.outline,
            )
            Spacer(Modifier.height(spacing.l.toDp()))
            Text(
                "No hay documentos",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "Toca + para agregar desde galería o cámara",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = spacing.xs.toDp()),
            )
        }
    }
}

@Composable
private fun DocumentGrid(
    documents: List<DocumentEntity>,
    onDocumentClick: (String) -> Unit,
) {
    val spacing = DocVaultTheme.spacing
    val shape = DocVaultTheme.shape
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(spacing.l.toDp()),
        horizontalArrangement = Arrangement.spacedBy(spacing.m.toDp()),
        verticalArrangement = Arrangement.spacedBy(spacing.m.toDp()),
    ) {
        items(documents) { doc ->
            DocumentCard(
                document = doc,
                onClick = { onDocumentClick(doc.id) },
                shapeRadius = shape.medium.toInt().dp,
            )
        }
    }
}

@Composable
private fun DocumentCard(
    document: DocumentEntity,
    onClick: () -> Unit,
    shapeRadius: androidx.compose.ui.unit.Dp,
) {
    val spacing = DocVaultTheme.spacing
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(shapeRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            Modifier.padding(spacing.m.toDp()),
        ) {
            Icon(
                imageVector = when (document.type) {
                    DocumentType.PDF -> Icons.Default.PictureAsPdf
                    DocumentType.IMAGE -> Icons.Default.PhotoLibrary
                },
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(spacing.s.toDp()))
            Text(
                text = document.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatDocDate(document.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = spacing.xs.toDp()),
            )
        }
    }
}

private fun formatDocDate(epochMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(epochMillis))
}
