package eu.kanade.presentation.more.settings.screen.data

import android.text.format.Formatter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.util.Screen
import eu.kanade.tachiyomi.ui.manga.MangaScreen
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Storage
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.expressive.ExpressiveCircleButton
import tachiyomi.presentation.core.components.expressive.expressiveGroupItemShape
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalExpressivePalette
import tachiyomi.presentation.core.util.secondaryItemAlpha

class StorageScreen : Screen() {

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = metroViewModel<StorageViewModel>()
        val state by viewModel.state.collectAsState()
        val palette = LocalExpressivePalette.current

        var entryToDelete by remember { mutableStateOf<StorageViewModel.StorageEntry?>(null) }
        var confirmClearCategory by remember { mutableStateOf(false) }

        val displayedEntries = state.filteredEntries
        val maxEntryBytes = remember(displayedEntries) {
            displayedEntries.maxOfOrNull { it.sizeBytes }?.coerceAtLeast(1L) ?: 1L
        }

        Scaffold(
            containerColor = palette.bg,
            topBar = { scrollBehavior ->
                AppBar(
                    title = stringResource(MR.strings.storage_view_title),
                    navigateUp = navigator::pop,
                    scrollBehavior = scrollBehavior,
                    actions = {
                        AppBarActions(
                            listOf(
                                AppBar.Action(
                                    title = stringResource(MR.strings.storage_refresh),
                                    icon = MaterialSymbols.Rounded.Refresh,
                                    onClick = { viewModel.scan() },
                                    enabled = !state.isScanning && !state.isDeleting,
                                ),
                                AppBar.OverflowAction(
                                    title = stringResource(MR.strings.storage_sort_largest),
                                    onClick = { viewModel.setSortMode(StorageViewModel.SortMode.SizeDesc) },
                                ),
                                AppBar.OverflowAction(
                                    title = stringResource(MR.strings.storage_sort_smallest),
                                    onClick = { viewModel.setSortMode(StorageViewModel.SortMode.SizeAsc) },
                                ),
                                AppBar.OverflowAction(
                                    title = stringResource(MR.strings.storage_sort_name),
                                    onClick = { viewModel.setSortMode(StorageViewModel.SortMode.Name) },
                                ),
                                AppBar.OverflowAction(
                                    title = stringResource(MR.strings.storage_clear_category),
                                    onClick = {
                                        if (displayedEntries.isNotEmpty()) confirmClearCategory = true
                                    },
                                ),
                            ),
                        )
                    },
                )
            },
        ) { contentPadding ->
            val categoryShares =
                remember(state.categories, state.hasDefault, state.hasNotInLibrary, state.entries, state.totalBytes) {
                    if (state.totalBytes <= 0L) {
                        emptyList()
                    } else {
                        buildList {
                            if (state.hasDefault) {
                                add(state.sizeFor(StorageViewModel.CategoryFilter.Default))
                            }
                            state.categories.forEach { cat ->
                                add(state.sizeFor(StorageViewModel.CategoryFilter.User(cat.id, cat.name)))
                            }
                            if (state.hasNotInLibrary) {
                                add(state.sizeFor(StorageViewModel.CategoryFilter.NotInLibrary))
                            }
                        }.filter { it > 0L }
                    }
                }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 8.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
            ) {
                item(key = "storage_hero") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = palette.heroContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(palette.heroButton),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Storage,
                                        contentDescription = null,
                                        tint = palette.onHeroButton,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(MR.strings.label_downloaded),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.onHeroContainer.copy(alpha = 0.72f),
                                    )
                                    Text(
                                        text = Formatter.formatFileSize(context, state.totalBytes),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.onHeroContainer,
                                    )
                                }
                            }

                            // Stacked category breakdown bar (pure Canvas)
                            val totalBytesF = state.totalBytes.coerceAtLeast(1L).toFloat()
                            val barTrack = palette.onHeroContainer.copy(alpha = 0.14f)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                            ) {
                                drawRect(color = barTrack, size = size)
                                if (categoryShares.isNotEmpty()) {
                                    var x = 0f
                                    categoryShares.forEachIndexed { idx, bytes ->
                                        val w = (bytes / totalBytesF) * size.width
                                        val alpha = (0.95f - (idx * 0.16f)).coerceAtLeast(0.32f)
                                        drawRect(
                                            color = palette.heroButton.copy(alpha = alpha),
                                            topLeft = Offset(x, 0f),
                                            size = Size(w, size.height),
                                        )
                                        x += w
                                    }
                                }
                            }

                            if (state.isScanning) {
                                val progress = if (state.totalCount > 0) {
                                    state.scannedCount.toFloat() / state.totalCount.toFloat()
                                } else {
                                    null
                                }
                                if (progress != null) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape),
                                        color = palette.heroButton,
                                        trackColor = palette.onHeroContainer.copy(alpha = 0.14f),
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape),
                                        color = palette.heroButton,
                                        trackColor = palette.onHeroContainer.copy(alpha = 0.14f),
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        MR.strings.storage_scanning_progress,
                                        state.scannedCount,
                                        state.totalCount,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onHeroContainer.copy(alpha = 0.78f),
                                )
                            } else {
                                StorageInfo()
                            }
                        }
                    }
                }

                if (!state.isScanning && state.entries.isNotEmpty()) {
                    item(key = "category_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val filters = buildList {
                                add(StorageViewModel.CategoryFilter.All to stringResource(MR.strings.all))
                                if (state.hasDefault) {
                                    add(
                                        StorageViewModel.CategoryFilter.Default to
                                            stringResource(MR.strings.label_default),
                                    )
                                }
                                state.categories.forEach { cat ->
                                    add(StorageViewModel.CategoryFilter.User(cat.id, cat.name) to cat.name)
                                }
                                if (state.hasNotInLibrary) {
                                    add(
                                        StorageViewModel.CategoryFilter.NotInLibrary to
                                            stringResource(MR.strings.storage_not_in_library),
                                    )
                                }
                            }

                            filters.forEach { (filter, label) ->
                                val selected = state.selectedCategory == filter
                                val sizeLabel = Formatter.formatFileSize(context, state.sizeFor(filter))
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) palette.primaryAccent else palette.surface,
                                    contentColor = if (selected) {
                                        palette.onPrimaryAccent
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    onClick = { viewModel.selectCategory(filter) },
                                ) {
                                    Text(
                                        text = "$label · $sizeLabel",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                if (!state.isScanning && displayedEntries.isEmpty()) {
                    item(key = "empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(
                                    if (!state.hasDownloadsDir) {
                                        MR.strings.no_location_set
                                    } else {
                                        MR.strings.storage_no_downloads
                                    },
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.secondaryItemAlpha(),
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = displayedEntries,
                        key = { _, entry -> entry.id },
                    ) { index, entry ->
                        StorageEntryRow(
                            entry = entry,
                            shape = expressiveGroupItemShape(index, displayedEntries.size),
                            fraction = entry.sizeBytes.toFloat() / maxEntryBytes.toFloat(),
                            onClick = { entry.manga?.let { navigator.push(MangaScreen(it.id)) } },
                            onDelete = { entryToDelete = entry },
                        )
                    }
                }
            }
        }

        entryToDelete?.let { entry ->
            AlertDialog(
                onDismissRequest = { entryToDelete = null },
                title = { Text(text = stringResource(MR.strings.storage_delete_downloads_title)) },
                text = {
                    Text(
                        text = stringResource(
                            MR.strings.storage_delete_downloads_message,
                            entry.title,
                            Formatter.formatFileSize(context, entry.sizeBytes),
                        ),
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteEntry(entry)
                            entryToDelete = null
                        },
                    ) {
                        Text(text = stringResource(MR.strings.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { entryToDelete = null }) {
                        Text(text = stringResource(MR.strings.action_cancel))
                    }
                },
            )
        }

        if (confirmClearCategory) {
            val totalClearSize = Formatter.formatFileSize(context, displayedEntries.sumOf { it.sizeBytes })
            AlertDialog(
                onDismissRequest = { confirmClearCategory = false },
                title = { Text(text = stringResource(MR.strings.storage_clear_category)) },
                text = {
                    Text(
                        text = stringResource(
                            MR.strings.storage_clear_category_message,
                            displayedEntries.size,
                            totalClearSize,
                        ),
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteEntriesInCurrentCategory()
                            confirmClearCategory = false
                        },
                    ) {
                        Text(text = stringResource(MR.strings.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClearCategory = false }) {
                        Text(text = stringResource(MR.strings.action_cancel))
                    }
                },
            )
        }
    }

    @Composable
    private fun StorageEntryRow(
        entry: StorageViewModel.StorageEntry,
        shape: Shape,
        fraction: Float,
        onClick: () -> Unit,
        onDelete: () -> Unit,
    ) {
        val context = LocalContext.current
        val palette = LocalExpressivePalette.current
        val formattedSize = remember(entry.sizeBytes) {
            Formatter.formatFileSize(context, entry.sizeBytes)
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = shape,
            color = palette.surface,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = entry.manga != null, onClick = onClick)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MangaCover.Book(
                    data = entry.manga,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(56.dp),
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append(entry.sourceName)
                            append(" · ")
                            append(
                                pluralStringResource(
                                    MR.plurals.manga_num_chapters,
                                    count = entry.chapterCount,
                                    entry.chapterCount,
                                ),
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = { fraction.coerceIn(0.02f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(CircleShape),
                            color = palette.primaryAccent,
                            trackColor = palette.iconButton,
                        )
                        Text(
                            text = formattedSize,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                ExpressiveCircleButton(
                    onClick = onDelete,
                    size = 38.dp,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.error,
                    contentDescription = stringResource(MR.strings.action_delete),
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
