package com.yape.docvault.app.presentation.documentdetail

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ButtonDefaults
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.yape.docvault.app.domain.entity.DocumentEntity
import com.yape.docvault.app.domain.entity.DocumentType
import com.yape.docvault.app.domain.entity.DocumentAccessLog
import com.yape.docvault.app.presentation.biometric.BiometricPromptAuthenticator
import com.yape.docvault.app.presentation.di.LocalBiometricHolder
import com.yape.docvault.app.presentation.theme.DocVaultTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.fragment.app.FragmentActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailScreen(
    onBack: () -> Unit,
    onDocumentRemoved: () -> Unit,
    viewModelStoreOwner: ViewModelStoreOwner,
    viewModel: DocumentDetailViewModel = hiltViewModel(viewModelStoreOwner),
) {
    val state by viewModel.state.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    val holder = LocalBiometricHolder.current
    val context = LocalContext.current

    DisposableEffect(holder, context) {
        val activity = context as? FragmentActivity
        if (holder != null && activity != null) {
            holder.current = BiometricPromptAuthenticator(activity)
        }
        onDispose { holder?.current = null }
    }

    val showSecureContent = state is DocumentDetailUiState.ContentLoaded
    DisposableEffect(showSecureContent) {
        val activity = context as? FragmentActivity
        if (activity != null) {
            if (showSecureContent) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    LaunchedEffect(state) {
        if (state is DocumentDetailUiState.DocumentRemoved) onDocumentRemoved()
    }

    val documentTitle = when (val s = state) {
        is DocumentDetailUiState.MetadataLoaded -> s.document.name
        is DocumentDetailUiState.ContentLoaded -> s.document.name
        else -> "Documento"
    }
    val showHistoryAndDelete = state is DocumentDetailUiState.ContentLoaded
    val contentLoadedDocument = (state as? DocumentDetailUiState.ContentLoaded)?.document

    Scaffold(
        topBar = {
            DocumentDetailTopBar(
                title = documentTitle,
                onBack = onBack,
                onHistory = if (showHistoryAndDelete && contentLoadedDocument != null) {
                    { showHistorySheet = true }
                } else null,
                onDelete = if (showHistoryAndDelete) {
                    { showDeleteDialog = true }
                } else null,
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                is DocumentDetailUiState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
                is DocumentDetailUiState.Error -> ErrorContent(
                    message = s.message,
                    onRetry = { viewModel.loadMetadata() },
                )
                is DocumentDetailUiState.MetadataLoaded -> AuthGateContent(
                    document = s.document,
                    biometricAvailable = s.biometricAvailable,
                    onAuthenticate = { viewModel.authenticateAndLoadContent() },
                )
                is DocumentDetailUiState.BiometricFailed -> ErrorContent(
                    message = s.message,
                    onRetry = { viewModel.loadMetadata() },
                )
                is DocumentDetailUiState.ContentLoaded -> DocumentContentView(
                    document = s.document,
                    contentBytes = s.content.contentBytes,
                    isImage = s.document.type == DocumentType.IMAGE,
                )
                DocumentDetailUiState.Initial -> Unit
                is DocumentDetailUiState.DocumentRemoved -> Unit
            }
        }
    }

    if (showDeleteDialog) {
        DeleteConfirmDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                viewModel.removeDocument()
            },
        )
    }

    if (showHistorySheet && contentLoadedDocument != null) {
        val historySheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = historySheetState,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(
                topStart = DocVaultTheme.shape.extraLarge.toInt().dp,
                topEnd = DocVaultTheme.shape.extraLarge.toInt().dp,
            ),
        ) {
            AccessHistorySheetContent(
                accessLogs = contentLoadedDocument.accessLogs,
                onDismiss = { showHistorySheet = false },
            )
        }
    }
}

@Composable
private fun AccessHistorySheetContent(
    accessLogs: List<DocumentAccessLog>,
    onDismiss: () -> Unit,
) {
    val spacing = DocVaultTheme.spacing
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.m.toInt().dp, bottom = spacing.l.toInt().dp),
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
            modifier = Modifier.padding(horizontal = spacing.l.toInt().dp),
        )
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.l.toInt().dp, vertical = spacing.m.toInt().dp),
        ) {
            accessLogs.reversed().forEachIndexed { index, log ->
                if (index > 0) {
                    Divider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = spacing.s.toInt().dp),
                    )
                }
                Text(
                    text = formatAccessLogDate(log.accessedAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = spacing.s.toInt().dp),
                )
            }
        }
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().padding(spacing.l.toInt().dp),
        ) {
            Text("Cerrar", style = MaterialTheme.typography.labelLarge)
        }
    }
}

private fun formatAccessLogDate(epochMillis: Long): String {
    val sdf = java.text.SimpleDateFormat("d MMMM yyyy • HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(epochMillis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DocumentDetailTopBar(
    title: String,
    onBack: () -> Unit,
    onHistory: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
            }
        },
        actions = {
            if (onHistory != null) {
                IconButton(onClick = onHistory) {
                    Icon(Icons.Filled.History, contentDescription = "Historial de accesos")
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                }
            }
        },
    )
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(16.dp))
        FilledTonalButton(onClick = onRetry) { Text("Reintentar") }
    }
}

@Composable
private fun AuthGateContent(
    document: DocumentEntity,
    biometricAvailable: Boolean,
    onAuthenticate: () -> Unit,
) {
    val spacing = DocVaultTheme.spacing
    var isAuthenticating by remember { mutableStateOf(false) }
    val iconScale by animateFloatAsState(
        targetValue = if (isAuthenticating) 1.05f else 1f,
        label = "icon_scale",
    )

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                if (biometricAvailable) Icons.Default.Fingerprint else Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .graphicsLayer { scaleX = iconScale; scaleY = iconScale },
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(spacing.xxl.toInt().dp))
            Text(
                text = "Autenticación requerida",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Usa tu huella digital para ver el documento",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = spacing.s.toInt().dp),
            )
            Text(
                text = document.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = spacing.l.toInt().dp),
            )
            Spacer(Modifier.height(spacing.xxxl.toInt().dp))
            if (biometricAvailable) {
                Button(
                    onClick = {
                        isAuthenticating = true
                        onAuthenticate()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Desbloquear con huella o rostro")
                }
                TextButton(
                    onClick = { },
                    modifier = Modifier.padding(top = spacing.m.toInt().dp),
                ) {
                    Text(
                        "Usar contraseña",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            } else {
                Text(
                    "Biometría no disponible en este dispositivo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun DocumentContentView(
    document: DocumentEntity,
    contentBytes: ByteArray,
    isImage: Boolean,
) {
    val spacing = DocVaultTheme.spacing
    var scale by remember { mutableStateOf(1f) }

    Column(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(DocVaultTheme.colors.surfaceContainerHighest),
        ) {
            if (isImage) {
                ZoomableImage(contentBytes = contentBytes, scale = scale, onScaleChange = { scale = it })
            } else {
                PdfFirstPageView(contentBytes = contentBytes)
            }
            document.locationStreet?.let { street ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = street,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier
                            .graphicsLayer { rotationZ = -25f },
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(spacing.m.toInt().dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { scale = (scale - 0.25f).coerceIn(0.5f, 5f) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom out")
                }
                Text(
                    text = "${(scale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = spacing.l.toInt().dp),
                )
                IconButton(onClick = { scale = (scale + 0.25f).coerceIn(0.5f, 5f) }) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom in")
                }
            }
        }
    }
}

@Composable
private fun ZoomableImage(
    contentBytes: ByteArray,
    scale: Float,
    onScaleChange: (Float) -> Unit,
) {
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offset.x,
                translationY = offset.y,
            )
            .pointerInput(scale) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onScaleChange((scale * zoom).coerceIn(0.5f, 5f))
                    offset += pan
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(contentBytes)
                .crossfade(true)
                .build(),
            contentDescription = "Contenido del documento",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun PdfFirstPageView(contentBytes: ByteArray) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current

    LaunchedEffect(contentBytes) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(context.cacheDir, "doc_preview_${System.currentTimeMillis()}.pdf")
                file.writeBytes(contentBytes)
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                val page = renderer.openPage(0)
                val width = page.width * 2
                val height = page.height * 2
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                }
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                renderer.close()
                pfd.close()
                file.delete()
                bmp
            }.getOrNull()
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        bitmap?.asImageBitmap()?.let { imageBitmap ->
            Image(
                bitmap = imageBitmap,
                contentDescription = "Vista previa PDF",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } ?: run {
            CircularProgressIndicator()
        }
    }
}
