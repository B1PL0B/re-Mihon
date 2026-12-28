package eu.kanade.presentation.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.more.DownloadQueueState
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Help
import mihon.icons.materialsymbols.automirroredrounded.Label
import mihon.icons.materialsymbols.rounded.CloudOff
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Eyeglasses2
import mihon.icons.materialsymbols.rounded.Folder
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.QueryStats
import mihon.icons.materialsymbols.rounded.Settings
import mihon.icons.materialsymbols.rounded.Storage
import tachiyomi.core.common.Constants
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.expressive.ExpressiveChevron
import tachiyomi.presentation.core.components.expressive.ExpressiveGroupItem
import tachiyomi.presentation.core.components.expressive.ExpressiveHeader
import tachiyomi.presentation.core.components.expressive.ExpressiveIconAvatar
import tachiyomi.presentation.core.components.expressive.ExpressiveSectionColumn
import tachiyomi.presentation.core.components.expressive.ExpressiveSwitch
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalExpressivePalette

@Composable
fun MoreScreen(
    downloadQueueStateProvider: () -> DownloadQueueState,
    downloadedOnly: Boolean,
    onDownloadedOnlyChange: (Boolean) -> Unit,
    incognitoMode: Boolean,
    onIncognitoModeChange: (Boolean) -> Unit,
    onClickDownloadQueue: () -> Unit,
    onClickCategories: () -> Unit,
    onClickStats: () -> Unit,
    onClickDataAndStorage: () -> Unit,
    onClickStorageBreakdown: () -> Unit,
    onClickSettings: () -> Unit,
    onClickAbout: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val palette = LocalExpressivePalette.current

    Scaffold(
        containerColor = palette.bg,
    ) { contentPadding ->
        ScrollbarLazyColumn(
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 4.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item(key = "header") {
                ExpressiveHeader(title = stringResource(MR.strings.label_more))
            }

            item(key = "toggles_group") {
                val iconBg = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer
                val iconFg = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer
                ExpressiveSectionColumn(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ExpressiveToggleRow(
                        index = 0,
                        count = 2,
                        title = stringResource(MR.strings.label_downloaded_only),
                        subtitle = stringResource(MR.strings.downloaded_only_summary),
                        icon = MaterialSymbols.Rounded.CloudOff,
                        accent = iconBg,
                        iconTint = iconFg,
                        checked = downloadedOnly,
                        onCheckedChange = onDownloadedOnlyChange,
                    )
                    ExpressiveToggleRow(
                        index = 1,
                        count = 2,
                        title = stringResource(MR.strings.pref_incognito_mode),
                        subtitle = stringResource(MR.strings.pref_incognito_mode_summary),
                        icon = MaterialSymbols.Rounded.Eyeglasses2,
                        accent = iconBg,
                        iconTint = iconFg,
                        checked = incognitoMode,
                        onCheckedChange = onIncognitoModeChange,
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            item(key = "tools_group") {
                val iconBg = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer
                val iconFg = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer
                val downloadQueueState = downloadQueueStateProvider()
                val queueSubtitle = when (downloadQueueState) {
                    DownloadQueueState.Stopped -> null
                    is DownloadQueueState.Paused -> {
                        val pending = downloadQueueState.pending
                        if (pending == 0) {
                            stringResource(MR.strings.paused)
                        } else {
                            "${stringResource(MR.strings.paused)} • ${
                                pluralStringResource(
                                    MR.plurals.download_queue_summary,
                                    count = pending,
                                    pending,
                                )
                            }"
                        }
                    }
                    is DownloadQueueState.Downloading -> {
                        val pending = downloadQueueState.pending
                        pluralStringResource(MR.plurals.download_queue_summary, count = pending, pending)
                    }
                }
                ExpressiveSectionColumn(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ExpressiveLinkRow(
                        index = 0,
                        count = 5,
                        title = stringResource(MR.strings.label_download_queue),
                        subtitle = queueSubtitle,
                        icon = MaterialSymbols.Rounded.Download,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickDownloadQueue,
                    )
                    ExpressiveLinkRow(
                        index = 1,
                        count = 5,
                        title = stringResource(MR.strings.categories),
                        icon = MaterialSymbols.AutoMirroredRounded.Label,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickCategories,
                    )
                    ExpressiveLinkRow(
                        index = 2,
                        count = 5,
                        title = stringResource(MR.strings.label_stats),
                        icon = MaterialSymbols.Rounded.QueryStats,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickStats,
                    )
                    ExpressiveLinkRow(
                        index = 3,
                        count = 5,
                        title = stringResource(MR.strings.storage_view_title),
                        subtitle = stringResource(MR.strings.storage_view_summary),
                        icon = MaterialSymbols.Rounded.Folder,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickStorageBreakdown,
                    )
                    ExpressiveLinkRow(
                        index = 4,
                        count = 5,
                        title = stringResource(MR.strings.label_data_storage),
                        icon = MaterialSymbols.Rounded.Storage,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickDataAndStorage,
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            item(key = "settings_group") {
                val iconBg = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer
                val iconFg = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer
                ExpressiveSectionColumn(modifier = Modifier.padding(horizontal = 20.dp)) {
                    ExpressiveLinkRow(
                        index = 0,
                        count = 3,
                        title = stringResource(MR.strings.label_settings),
                        icon = MaterialSymbols.Rounded.Settings,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickSettings,
                    )
                    ExpressiveLinkRow(
                        index = 1,
                        count = 3,
                        title = stringResource(MR.strings.pref_category_about),
                        icon = MaterialSymbols.Rounded.Info,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = onClickAbout,
                    )
                    ExpressiveLinkRow(
                        index = 2,
                        count = 3,
                        title = stringResource(MR.strings.label_help),
                        icon = MaterialSymbols.AutoMirroredRounded.Help,
                        accent = iconBg,
                        iconTint = iconFg,
                        onClick = { uriHandler.openUri(Constants.URL_HELP) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveToggleRow(
    index: Int,
    count: Int,
    title: String,
    subtitle: String?,
    icon: ImageVector,
    accent: Color,
    iconTint: Color = LocalExpressivePalette.current.onAccent,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ExpressiveGroupItem(
        index = index,
        count = count,
        modifier = Modifier.semantics(mergeDescendants = true) {},
        onClick = { onCheckedChange(!checked) },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpressiveIconAvatar(color = accent, contentColor = iconTint, size = 42.dp) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            ExpressiveSwitch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun ExpressiveLinkRow(
    index: Int,
    count: Int,
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    accent: Color,
    iconTint: Color = LocalExpressivePalette.current.onAccent,
    onClick: () -> Unit,
) {
    ExpressiveGroupItem(
        index = index,
        count = count,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveIconAvatar(color = accent, contentColor = iconTint, size = 42.dp) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            ExpressiveChevron()
        }
    }
}
