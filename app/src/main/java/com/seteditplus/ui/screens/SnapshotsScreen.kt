package com.seteditplus.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.seteditplus.R
import com.seteditplus.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SnapshotsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val resolver = context.contentResolver
    val scope = rememberCoroutineScope()
    val snackbarHost = remember { SnackbarHostState() }
    val message by viewModel.operationMessage
    val busy by viewModel.isLoading
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var importText by remember { mutableStateOf("") }
    val preview = remember(importText) {
        if (importText.isBlank()) null
        else runCatching { viewModel.preferences.parseSnapshotJson(importText) }.getOrNull()
    }

    LaunchedEffect(message) {
        message?.let {
            snackbarHost.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    fun saveDocument(uri: Uri, content: String) {
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                try {
                    resolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(content) } != null
                } catch (_: IOException) {
                    false
                } catch (_: SecurityException) {
                    false
                }
            }
            viewModel.operationMessage.value = context.getString(
                if (saved) R.string.snapshot_file_saved else R.string.snapshot_file_save_failed
            )
        }
    }

    val saveJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) saveDocument(uri, viewModel.exportSnapshotJson())
    }
    val saveScript = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-sh")) { uri ->
        if (uri != null) saveDocument(uri, viewModel.exportShellScript())
    }

    val loadJson = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    try {
                        resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    } catch (_: IOException) {
                        null
                    } catch (_: SecurityException) {
                        null
                    }
                }
                if (text != null) {
                    importText = text
                } else {
                    viewModel.operationMessage.value = context.getString(R.string.snapshot_file_read_failed)
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            Column {
                MediumFlexibleTopAppBar(
                    title = { Text(stringResource(R.string.cd_backup)) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                        }
                    }
                )
                PrimaryTabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = {
                        Text(stringResource(R.string.snapshot_tab_export))
                    })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = {
                        Text(stringResource(R.string.snapshot_tab_import))
                    })
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        val effects = MaterialTheme.motionScheme
        AnimatedContent(
            targetState = tab,
            modifier = Modifier.fillMaxSize().padding(padding),
            transitionSpec = {
                fadeIn(effects.defaultEffectsSpec()) togetherWith fadeOut(effects.fastEffectsSpec())
            },
            label = "snapshotTabs"
        ) { activeTab ->
            Box(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (activeTab == 0) {
                        ExportCard(
                            icon = Icons.Rounded.Description,
                            title = stringResource(R.string.snapshot_json_title),
                            description = stringResource(
                                R.string.snapshot_summary,
                                viewModel.modifiedSettingsMap.size,
                                viewModel.favoriteIds.value.size
                            ),
                            saveLabel = stringResource(R.string.snapshot_save_json),
                            copyLabel = stringResource(R.string.snapshot_copy_json),
                            enabled = !busy,
                            onSave = { saveJson.launch("seteditplus-snapshot.json") },
                            onCopy = {
                                copyToClipboard(context, context.getString(R.string.snapshot_json_title), viewModel.exportSnapshotJson())
                                viewModel.operationMessage.value = context.getString(R.string.snapshot_copied)
                            }
                        )
                        ExportCard(
                            icon = Icons.Rounded.Code,
                            title = stringResource(R.string.snapshot_script_title),
                            description = stringResource(R.string.snapshot_script_description),
                            saveLabel = stringResource(R.string.snapshot_save_script),
                            copyLabel = stringResource(R.string.snapshot_copy_script),
                            enabled = !busy,
                            onSave = { saveScript.launch("seteditplus-settings.sh") },
                            onCopy = {
                                copyToClipboard(context, context.getString(R.string.snapshot_script_title), viewModel.exportShellScript())
                                viewModel.operationMessage.value = context.getString(R.string.snapshot_copied)
                            }
                        )
                    } else {
                        FilledTonalButton(
                            onClick = { loadJson.launch(arrayOf("application/json", "text/*")) },
                            enabled = !busy
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(stringResource(R.string.snapshot_load_json))
                            }
                        }
                        OutlinedTextField(
                            value = importText,
                            onValueChange = { importText = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.snapshot_paste_json)) },
                            minLines = 5,
                            maxLines = 10,
                            enabled = !busy,
                            isError = importText.isNotBlank() && preview == null,
                            supportingText = if (importText.isNotBlank() && preview == null) {
                                { Text(stringResource(R.string.snapshot_invalid_json)) }
                            } else null
                        )
                        val hasEntries = preview != null &&
                            (preview.modifiedSettings.isNotEmpty() || preview.favorites.isNotEmpty())
                        if (preview != null) {
                            Text(
                                text = if (hasEntries) {
                                    stringResource(R.string.snapshot_summary, preview.modifiedSettings.size, preview.favorites.size)
                                } else {
                                    stringResource(R.string.snapshot_empty)
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Button(
                            onClick = { viewModel.importSnapshotJson(importText) },
                            enabled = hasEntries && !busy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(if (busy) R.string.snapshot_applying else R.string.snapshot_apply))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportCard(
    icon: ImageVector,
    title: String,
    description: String,
    saveLabel: String,
    copyLabel: String,
    enabled: Boolean,
    onSave: () -> Unit,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(icon, contentDescription = null, modifier = Modifier.padding(12.dp).size(24.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onSave, enabled = enabled) { Text(saveLabel) }
                TextButton(onClick = onCopy, enabled = enabled) { Text(copyLabel) }
            }
        }
    }
}
