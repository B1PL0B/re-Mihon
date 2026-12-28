package eu.kanade.presentation.more.settings.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.more.settings.screen.about.AboutScreen
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.automirroredrounded.ChromeReaderMode
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.Palette
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.rounded.Security
import mihon.icons.materialsymbols.rounded.Storage
import mihon.icons.materialsymbols.rounded.Sync
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.expressive.ExpressiveChevron
import tachiyomi.presentation.core.components.expressive.ExpressiveCircleButton
import tachiyomi.presentation.core.components.expressive.ExpressiveGroupGap
import tachiyomi.presentation.core.components.expressive.ExpressiveGroupItem
import tachiyomi.presentation.core.components.expressive.ExpressiveHeader
import tachiyomi.presentation.core.components.expressive.ExpressiveIconAvatar
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalExpressivePalette
import cafe.adriel.voyager.core.screen.Screen as VoyagerScreen

object SettingsMainScreen : Screen() {

    @Composable
    override fun Content() {
        Content(twoPane = false)
    }

    @Composable
    fun Content(twoPane: Boolean) {
        val navigator = LocalNavigator.currentOrThrow
        val backPress = LocalBackPress.currentOrThrow
        val palette = LocalExpressivePalette.current
        val containerColor = if (twoPane) palette.surface else palette.bg
        val rows = remember { flattenedRows }

        Scaffold(
            containerColor = containerColor,
            topBar = {
                ExpressiveHeader(
                    title = stringResource(MR.strings.label_settings),
                    applyStatusBarPadding = true,
                    backgroundColor = containerColor,
                    leading = {
                        ExpressiveCircleButton(
                            onClick = backPress::invoke,
                            contentDescription = stringResource(MR.strings.action_bar_up_description),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.AutoMirroredRounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    actions = {
                        ExpressiveCircleButton(
                            onClick = { navigator.navigate(SettingsSearchScreen(), twoPane) },
                            contentDescription = stringResource(MR.strings.action_search),
                        ) {
                            Icon(
                                imageVector = MaterialSymbols.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                )
            },
            content = { contentPadding ->
                val state = rememberLazyListState()
                LazyColumn(
                    state = state,
                    contentPadding = PaddingValues(
                        top = contentPadding.calculateTopPadding() + 4.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp,
                        start = 16.dp,
                        end = 16.dp,
                    ),
                ) {
                    itemsIndexed(
                        items = rows,
                        key = { _, row -> row.key },
                        contentType = { _, row ->
                            when (row) {
                                is RowModel.Spacer -> "spacer"
                                is RowModel.Entry -> "entry"
                            }
                        },
                    ) { _, row ->
                        when (row) {
                            is RowModel.Spacer -> Spacer(Modifier.height(12.dp))
                            is RowModel.Entry -> {
                                val item = row.item
                                val selected =
                                    twoPane &&
                                        navigator.items.firstOrNull()?.let { it::class == item.screen::class } == true
                                val itemBg = if (selected) palette.navDockPill else palette.surface
                                ExpressiveGroupItem(
                                    index = row.indexInGroup,
                                    count = row.groupSize,
                                    containerColor = itemBg,
                                    modifier = Modifier.padding(
                                        bottom = if (row.indexInGroup < row.groupSize - 1) ExpressiveGroupGap else 0.dp,
                                    ),
                                    onClick = { navigator.navigate(item.screen, twoPane) },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        val iconBg = if (palette.isDark) {
                                            palette.primaryAccent.copy(alpha = 0.16f)
                                        } else {
                                            palette.heroContainer
                                        }
                                        val iconFg = if (palette.isDark) {
                                            palette.primaryAccent
                                        } else {
                                            palette.onHeroContainer
                                        }
                                        ExpressiveIconAvatar(
                                            color = iconBg,
                                            contentColor = iconFg,
                                            size = 42.dp,
                                            circle = item.circle,
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(21.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(item.titleRes),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            val sub = item.formatSubtitle()
                                            if (!sub.isNullOrBlank()) {
                                                Text(
                                                    text = sub,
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
                        }
                    }
                }
            },
        )
    }

    private fun Navigator.navigate(screen: VoyagerScreen, twoPane: Boolean) {
        if (twoPane) replaceAll(screen) else push(screen)
    }

    private sealed interface RowModel {
        val key: String

        data class Entry(
            override val key: String,
            val item: Item,
            val indexInGroup: Int,
            val groupSize: Int,
        ) : RowModel

        data class Spacer(override val key: String) : RowModel
    }

    private data class Item(
        val titleRes: StringResource,
        val subtitleRes: StringResource? = null,
        val formatSubtitle: @Composable () -> String? = { subtitleRes?.let { stringResource(it) } },
        val icon: ImageVector,
        val accentIndex: Int,
        val circle: Boolean = false,
        val screen: VoyagerScreen,
    )

    private val groupedItems = listOf(
        listOf(
            Item(
                titleRes = MR.strings.pref_category_appearance,
                subtitleRes = MR.strings.pref_appearance_summary,
                icon = MaterialSymbols.Rounded.Palette,
                accentIndex = 0,
                screen = SettingsAppearanceScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_library,
                subtitleRes = MR.strings.pref_library_summary,
                icon = MaterialSymbols.Rounded.CollectionsBookmark,
                accentIndex = 1,
                screen = SettingsLibraryScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_reader,
                subtitleRes = MR.strings.pref_reader_summary,
                icon = MaterialSymbols.AutoMirroredRounded.ChromeReaderMode,
                accentIndex = 2,
                screen = SettingsReaderScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.pref_category_downloads,
                subtitleRes = MR.strings.pref_downloads_summary,
                icon = MaterialSymbols.Rounded.Download,
                accentIndex = 0,
                screen = SettingsDownloadScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_tracking,
                subtitleRes = MR.strings.pref_tracking_summary,
                icon = MaterialSymbols.Rounded.Sync,
                accentIndex = 1,
                circle = true,
                screen = SettingsTrackingScreen,
            ),
            Item(
                titleRes = MR.strings.browse,
                subtitleRes = MR.strings.pref_browse_summary,
                icon = MaterialSymbols.Rounded.Explore,
                accentIndex = 2,
                screen = SettingsBrowseScreen,
            ),
        ),
        listOf(
            Item(
                titleRes = MR.strings.label_data_storage,
                subtitleRes = MR.strings.pref_backup_summary,
                icon = MaterialSymbols.Rounded.Storage,
                accentIndex = 0,
                screen = SettingsDataScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_security,
                subtitleRes = MR.strings.pref_security_summary,
                icon = MaterialSymbols.Rounded.Security,
                accentIndex = 1,
                circle = true,
                screen = SettingsSecurityScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_advanced,
                subtitleRes = MR.strings.pref_advanced_summary,
                icon = MaterialSymbols.Rounded.Code,
                accentIndex = 2,
                screen = SettingsAdvancedScreen,
            ),
            Item(
                titleRes = MR.strings.pref_category_about,
                formatSubtitle = {
                    val version = AboutScreen.getVersionName(withBuildDate = false)
                        .removeSuffix(" unknown")
                        .trim()
                    "${stringResource(MR.strings.app_name)} $version"
                },
                icon = MaterialSymbols.Rounded.Info,
                accentIndex = 3,
                circle = true,
                screen = AboutScreen,
            ),
        ),
    )

    private val flattenedRows: List<RowModel> = buildList {
        groupedItems.forEachIndexed { groupIdx, group ->
            group.forEachIndexed { idx, item ->
                add(
                    RowModel.Entry(
                        key = "entry_${groupIdx}_$idx",
                        item = item,
                        indexInGroup = idx,
                        groupSize = group.size,
                    ),
                )
            }
            if (groupIdx < groupedItems.lastIndex) {
                add(RowModel.Spacer("spacer_$groupIdx"))
            }
        }
    }
}
