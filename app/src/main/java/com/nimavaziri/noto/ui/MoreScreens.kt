package com.nimavaziri.noto.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimavaziri.noto.BuildConfig
import com.nimavaziri.noto.R
import com.nimavaziri.noto.data.preferences.ThemePreference
import com.nimavaziri.noto.online.ExternalLinkLauncher
import com.nimavaziri.noto.online.ExternalLinkResult
import com.nimavaziri.noto.online.OnlineGateway
import kotlinx.coroutines.launch

enum class MoreDestination {
    AI_HUB,
    PODCAST,
    ONLINE_TOOLS,
    BACKUP_RESTORE,
    SETTINGS,
    ABOUT
}

private data class AiHubEntry(
    val id: String,
    val icon: ImageVector,
    @StringRes val nameRes: Int,
    @StringRes val descRes: Int,
    @StringRes val hostRes: Int,
    @StringRes val urlRes: Int
)

private val AI_HUB_ENTRIES = listOf(
    AiHubEntry(
        id = "chatgpt",
        icon = Icons.Rounded.ChatBubbleOutline,
        nameRes = R.string.ai_hub_chatgpt_name,
        descRes = R.string.ai_hub_open_official_desc,
        hostRes = R.string.ai_hub_chatgpt_host,
        urlRes = R.string.chatgpt_official_url
    ),
    AiHubEntry(
        id = "gemini",
        icon = Icons.Rounded.AutoAwesome,
        nameRes = R.string.ai_hub_gemini_name,
        descRes = R.string.ai_hub_open_official_desc,
        hostRes = R.string.ai_hub_gemini_host,
        urlRes = R.string.ai_hub_gemini_url
    ),
    AiHubEntry(
        id = "claude",
        icon = Icons.Rounded.Psychology,
        nameRes = R.string.ai_hub_claude_name,
        descRes = R.string.ai_hub_open_official_desc,
        hostRes = R.string.ai_hub_claude_host,
        urlRes = R.string.ai_hub_claude_url
    ),
    AiHubEntry(
        id = "perplexity",
        icon = Icons.Rounded.TravelExplore,
        nameRes = R.string.ai_hub_perplexity_name,
        descRes = R.string.ai_hub_open_official_desc,
        hostRes = R.string.ai_hub_perplexity_host,
        urlRes = R.string.ai_hub_perplexity_url
    )
)

@StringRes
private fun ExternalLinkResult.toErrorStringResOrNull(): Int? = when (this) {
    ExternalLinkResult.LAUNCHED -> null
    ExternalLinkResult.INVALID_URL -> R.string.external_link_error_invalid
    ExternalLinkResult.NO_BROWSER_FOUND -> R.string.external_link_error_no_browser
    ExternalLinkResult.LAUNCH_FAILED -> R.string.external_link_error_failed
}

@Composable
fun MoreContainerScreen(
    destination: MoreDestination?,
    onSelectDestination: (MoreDestination?) -> Unit,
    viewModel: NotoViewModel,
    onlineGateway: OnlineGateway
) {
    if (destination != null) {
        BackHandler { onSelectDestination(null) }
    }
    when (destination) {
        null -> MoreRootList(onSelect = onSelectDestination)
        MoreDestination.AI_HUB -> AiHubScreen(
            onBack = { onSelectDestination(null) }
        )
        MoreDestination.PODCAST -> PodcastScreen(
            viewModel = viewModel,
            onlineGateway = onlineGateway,
            onBack = { onSelectDestination(null) }
        )
        MoreDestination.ONLINE_TOOLS -> OnlineToolsScreen(
            onlineGateway = onlineGateway,
            onBack = { onSelectDestination(null) }
        )
        MoreDestination.BACKUP_RESTORE -> BackupRestoreScreen(
            viewModel = viewModel,
            onBack = { onSelectDestination(null) }
        )
        MoreDestination.SETTINGS -> SettingsScreen(
            viewModel = viewModel,
            onBack = { onSelectDestination(null) }
        )
        MoreDestination.ABOUT -> AboutScreen(
            onBack = { onSelectDestination(null) }
        )
    }
}

@Composable
private fun MoreRootList(onSelect: (MoreDestination) -> Unit) {
    val items = listOf(
        Triple(MoreDestination.AI_HUB, Icons.Rounded.AutoAwesome, R.string.more_ai_hub_title to R.string.more_ai_hub_sub),
        Triple(MoreDestination.PODCAST, Icons.Rounded.Headphones, R.string.more_podcast_title to R.string.more_podcast_sub),
        Triple(MoreDestination.ONLINE_TOOLS, Icons.Rounded.OpenInBrowser, R.string.more_online_title to R.string.more_online_sub),
        Triple(MoreDestination.BACKUP_RESTORE, Icons.Rounded.Backup, R.string.more_backup_title to R.string.more_backup_sub),
        Triple(MoreDestination.SETTINGS, Icons.Rounded.Settings, R.string.more_settings_title to R.string.more_settings_sub),
        Triple(MoreDestination.ABOUT, Icons.Rounded.Info, R.string.more_about_title to R.string.more_about_sub)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items) { (dest, icon, resPair) ->
            MoreMenuItem(
                icon = icon,
                title = stringResource(resPair.first),
                subtitle = stringResource(resPair.second),
                onClick = { onSelect(dest) }
            )
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun MoreMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SubScreenHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.action_close))
        }
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun LinkErrorCard(
    @StringRes messageRes: Int,
    onDismiss: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = stringResource(messageRes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.action_close))
            }
        }
    }
}

@Composable
private fun AiHubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var linkError by rememberSaveable { mutableStateOf<ExternalLinkResult?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(stringResource(R.string.more_ai_hub_title), onBack) }
        item {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = stringResource(R.string.ai_hub_intro_notice),
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        linkError?.toErrorStringResOrNull()?.let { errRes ->
            item {
                LinkErrorCard(
                    messageRes = errRes,
                    onDismiss = { linkError = null }
                )
            }
        }
        items(AI_HUB_ENTRIES, key = { it.id }) { service ->
            val targetUrl = stringResource(service.urlRes)
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 68.dp)
                    .clickable {
                        val result = ExternalLinkLauncher.openInExternalBrowser(context, targetUrl)
                        linkError = result.takeIf { it != ExternalLinkResult.LAUNCHED }
                    },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = service.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = stringResource(service.nameRes),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = stringResource(service.descRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = stringResource(service.hostRes),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PodcastScreen(
    viewModel: NotoViewModel,
    onlineGateway: OnlineGateway,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val castboxUrl = stringResource(R.string.castbox_official_url)
    val episodes by viewModel.podcastEpisodes.collectAsStateWithLifecycle()
    val playingSource by onlineGateway.currentlyPlayingSource.collectAsStateWithLifecycle()
    var rssUrl by rememberSaveable { mutableStateOf("") }
    var linkError by rememberSaveable { mutableStateOf<ExternalLinkResult?>(null) }
    val totalBytes = episodes.sumOf { it.localBytes }
    val storageFormatted = "%.2f MB".format(totalBytes / (1024.0 * 1024.0))
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader(stringResource(R.string.more_podcast_title), onBack) }
        linkError?.toErrorStringResOrNull()?.let { errRes ->
            item {
                LinkErrorCard(
                    messageRes = errRes,
                    onDismiss = { linkError = null }
                )
            }
        }
        // Primary Castbox external-browser action (available in both offline and online flavors)
        item {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.podcast_castbox_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = castboxUrl,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val result = ExternalLinkLauncher.openInExternalBrowser(context, castboxUrl)
                            linkError = result.takeIf { it != ExternalLinkResult.LAUNCHED }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.podcast_castbox_open_btn))
                    }
                    Text(
                        text = stringResource(R.string.podcast_castbox_external_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // Preserved RSS section
        if (!onlineGateway.isOnlineFlavor) {
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = stringResource(R.string.podcast_rss_offline_notice),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = rssUrl,
                            onValueChange = { rssUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.podcast_rss_label)) },
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = { viewModel.fetchPodcastRss(rssUrl) },
                            enabled = rssUrl.isNotBlank(),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.podcast_add_rss))
                        }
                        Text(
                            text = stringResource(R.string.podcast_data_note),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.podcast_storage_used, storageFormatted),
                style = MaterialTheme.typography.labelLarge
            )
        }
        items(episodes, key = { it.id }) { ep ->
            val targetSource = ep.localFilePath ?: ep.audioUrl
            val isPlaying = playingSource == targetSource
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(ep.title, style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onlineGateway.isOnlineFlavor && (ep.localFilePath != null || ep.audioUrl.isNotBlank())) {
                            Button(
                                onClick = {
                                    if (isPlaying) onlineGateway.stopAudio()
                                    else onlineGateway.playAudio(context, targetSource)
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(
                                    stringResource(
                                        when {
                                            isPlaying -> R.string.podcast_stop
                                            ep.localFilePath != null -> R.string.podcast_play_offline
                                            else -> R.string.podcast_stream
                                        }
                                    )
                                )
                            }
                        }
                        if (onlineGateway.isOnlineFlavor && ep.localFilePath == null) {
                            OutlinedButton(
                                onClick = { viewModel.downloadEpisode(ep) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(stringResource(R.string.podcast_download))
                            }
                        }
                        if (ep.localFilePath != null) {
                            OutlinedButton(
                                onClick = { viewModel.deleteDownloadedEpisode(ep) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(
                                    stringResource(R.string.podcast_delete_file),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineToolsScreen(
    onlineGateway: OnlineGateway,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var customUrl by rememberSaveable { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader(stringResource(R.string.more_online_title), onBack) }
        if (!onlineGateway.isOnlineFlavor) {
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Text(
                        text = stringResource(R.string.online_offline_flavor_notice),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                onlineGateway.openExternalCustomTab(
                                    context,
                                    context.getString(R.string.chatgpt_official_url)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(stringResource(R.string.online_open_chatgpt))
                        }
                        Text(
                            text = stringResource(R.string.online_honest_notice),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customUrl,
                            onValueChange = { customUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.online_custom_url_label)) },
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedButton(
                            onClick = { onlineGateway.openExternalCustomTab(context, customUrl) },
                            enabled = customUrl.isNotBlank(),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.online_open_url))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupRestoreScreen(
    viewModel: NotoViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preview by viewModel.backupPreview.collectAsStateWithLifecycle()
    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val jsonText = viewModel.buildJsonBackup()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(jsonText.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }
    val exportMdLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val mdText = viewModel.buildMarkdownExport()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(mdText.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }
    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!raw.isNullOrBlank()) {
                viewModel.inspectBackupJson(raw)
            }
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader(stringResource(R.string.more_backup_title), onBack) }
        item {
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Text(
                    text = stringResource(R.string.backup_safety_note),
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Button(
                onClick = { exportJsonLauncher.launch("noto_backup_v1.json") },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.backup_export_json))
            }
        }
        item {
            OutlinedButton(
                onClick = { importJsonLauncher.launch(arrayOf("application/json", "text/*")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.backup_import_json))
            }
        }
        item {
            OutlinedButton(
                onClick = { exportMdLauncher.launch("noto_export.md") },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.backup_export_md))
            }
        }
        preview?.let { p ->
            item {
                OutlinedCard(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            stringResource(R.string.backup_preview_title, p.schemaVersion),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            stringResource(
                                R.string.backup_preview_counts,
                                p.projectCount,
                                p.noteCount,
                                p.taskCount,
                                p.linkedTaskNotePairs
                            )
                        )
                        Button(
                            onClick = { viewModel.confirmRestoreBackup(replaceExisting = false) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(stringResource(R.string.backup_confirm_merge))
                        }
                        OutlinedButton(
                            onClick = { viewModel.confirmRestoreBackup(replaceExisting = true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                stringResource(R.string.backup_confirm_replace),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        TextButton(onClick = viewModel::dismissBackupPreview) {
                            Text(stringResource(R.string.action_cancel))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsScreen(
    viewModel: NotoViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubScreenHeader(stringResource(R.string.more_settings_title), onBack) }
        item {
            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = prefs.languageTag.startsWith("fa"),
                    onClick = { viewModel.setLanguage("fa") },
                    label = { Text(stringResource(R.string.lang_persian)) }
                )
                FilterChip(
                    selected = prefs.languageTag.startsWith("en"),
                    onClick = { viewModel.setLanguage("en") },
                    label = { Text(stringResource(R.string.lang_english)) }
                )
            }
        }
        item {
            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = prefs.theme == ThemePreference.SYSTEM,
                    onClick = { viewModel.setTheme(ThemePreference.SYSTEM) },
                    label = { Text(stringResource(R.string.theme_system)) }
                )
                FilterChip(
                    selected = prefs.theme == ThemePreference.LIGHT,
                    onClick = { viewModel.setTheme(ThemePreference.LIGHT) },
                    label = { Text(stringResource(R.string.theme_light)) }
                )
                FilterChip(
                    selected = prefs.theme == ThemePreference.DARK,
                    onClick = { viewModel.setTheme(ThemePreference.DARK) },
                    label = { Text(stringResource(R.string.theme_dark)) }
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.settings_pin_podcast),
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = prefs.showPodcastShortcutOnToday,
                    onCheckedChange = viewModel::setPinPodcast
                )
            }
        }
        item {
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        stringResource(R.string.settings_battery_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        stringResource(R.string.settings_battery_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            viewModel.sendTestNotification(
                                if (prefs.languageTag.startsWith("fa")) "اعلان یادآور کارهای NOTO روی گوشی شما فعال و آماده است!"
                                else "NOTO local task reminder notifications are active!"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            if (prefs.languageTag.startsWith("fa")) "ارسال نوتیفیکیشن آزمایشی همین الان"
                            else "Send Test Notification Now"
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(stringResource(R.string.settings_open_app_info))
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutScreen(onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader(stringResource(R.string.more_about_title), onBack) }
        item {
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_noto_lockup),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier.height(36.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.about_version_format,
                            BuildConfig.VERSION_NAME,
                            stringResource(R.string.flavor_label)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.about_privacy_summary),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        // Required offline credit in BOTH English and Persian with exact name "Nima Vaziri"
        item {
            OutlinedCard(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_credit_header_en),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.about_credit_en),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.about_credit_fa),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
        item {
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_licenses_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.about_licenses_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
