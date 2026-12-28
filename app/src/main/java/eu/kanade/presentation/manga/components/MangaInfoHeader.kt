package eu.kanade.presentation.manga.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mikepenz.markdown.model.markdownAnnotator
import com.mikepenz.markdown.model.markdownAnnotatorConfig
import com.mikepenz.markdown.utils.getUnescapedTextInNode
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.source.Source
import eu.kanade.tachiyomi.source.getNameForMangaInfo
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.AttachMoney
import mihon.icons.materialsymbols.rounded.Block
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.DoneAll
import mihon.icons.materialsymbols.rounded.Favorite
import mihon.icons.materialsymbols.rounded.HourglassEmpty
import mihon.icons.materialsymbols.rounded.Person
import mihon.icons.materialsymbols.rounded.Public
import mihon.icons.materialsymbols.rounded.Schedule
import mihon.icons.materialsymbols.rounded.Share
import mihon.icons.materialsymbols.rounded.Sync
import mihon.icons.materialsymbols.roundedfilled.Brush
import mihon.icons.materialsymbols.roundedfilled.Favorite
import mihon.icons.materialsymbols.roundedfilled.Pause
import mihon.icons.materialsymbols.roundedfilled.Warning
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.findChildOfType
import tachiyomi.domain.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.expressive.ExpressiveChevron
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalExpressivePalette
import tachiyomi.presentation.core.util.clickableNoIndication
import tachiyomi.presentation.core.util.secondaryItemAlpha
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun MangaInfoBox(
    isTabletUi: Boolean,
    appBarPadding: Dp,
    manga: Manga,
    source: Source,
    isStubSource: Boolean,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val primaryGlow = palette.primaryAccent.copy(alpha = if (palette.isDark) 0.24f else 0.18f)
    val secondaryGlow = palette.pink.copy(alpha = if (palette.isDark) 0.11f else 0.14f)

    Box(modifier = modifier) {
        // Ambient dual-radial hero glow (zero GPU blur cost)
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryGlow, Color.Transparent),
                            center = Offset(size.width * 0.24f, size.height * 0.35f),
                            radius = size.maxDimension * 0.85f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(secondaryGlow, Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.14f),
                            radius = size.maxDimension * 0.58f,
                        ),
                    )
                    drawContent()
                },
        )

        // Manga & source info
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            if (!isTabletUi) {
                MangaAndSourceTitlesSmall(
                    appBarPadding = appBarPadding,
                    manga = manga,
                    source = source,
                    isStubSource = isStubSource,
                    onCoverClick = onCoverClick,
                    doSearch = doSearch,
                )
            } else {
                MangaAndSourceTitlesLarge(
                    appBarPadding = appBarPadding,
                    manga = manga,
                    source = source,
                    isStubSource = isStubSource,
                    onCoverClick = onCoverClick,
                    doSearch = doSearch,
                )
            }
        }
    }
}

@Composable
fun MangaActionRow(
    favorite: Boolean,
    trackingCount: Int,
    nextUpdate: Instant?,
    isUserIntervalMode: Boolean,
    onAddToLibraryClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,
    onEditIntervalClicked: (() -> Unit)?,
    onEditCategory: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onShareClicked: (() -> Unit)? = null,
) {
    val palette = LocalExpressivePalette.current
    val nextUpdateDays = remember(nextUpdate) {
        if (nextUpdate != null) {
            val now = Clock.System.now()
            now.daysUntil(nextUpdate, TimeZone.currentSystemDefault()).coerceAtLeast(0)
        } else {
            null
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Primary Add / In library pill
        val pillBg = if (favorite) palette.primaryAccent else palette.iconButton
        val pillFg = if (favorite) palette.onPrimaryAccent else MaterialTheme.colorScheme.onSurface
        val pillBorder = if (favorite) {
            null
        } else {
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f),
            )
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = CircleShape,
            color = pillBg,
            contentColor = pillFg,
            border = pillBorder,
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = onAddToLibraryClicked,
                        onLongClick = onEditCategory,
                    )
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (favorite) {
                        MaterialSymbols.RoundedFilled.Favorite
                    } else {
                        MaterialSymbols.Rounded.Favorite
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (favorite) {
                        stringResource(MR.strings.in_library)
                    } else {
                        stringResource(MR.strings.add_to_library)
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Secondary circular icon actions matching manga-view-page-design.html
        val actionCount = 1 +
            (if (onEditIntervalClicked != null) 1 else 0) +
            (if (onWebViewClicked != null) 1 else 0) +
            (if (onShareClicked != null) 1 else 0)
        val circleSize = if (actionCount >= 4) 38.dp else 42.dp
        val circleGap = if (actionCount >= 4) 6.dp else 8.dp
        Row(
            horizontalArrangement = Arrangement.spacedBy(circleGap),
            verticalAlignment = Alignment.Top,
        ) {
            if (onEditIntervalClicked != null) {
                MangaCircleAction(
                    label = when (nextUpdateDays) {
                        null -> stringResource(MR.strings.not_applicable)
                        0 -> stringResource(MR.strings.manga_interval_expected_update_soon)
                        else -> "${nextUpdateDays}d"
                    },
                    icon = MaterialSymbols.Rounded.HourglassEmpty,
                    active = isUserIntervalMode,
                    size = circleSize,
                    onClick = onEditIntervalClicked,
                )
            }
            MangaCircleAction(
                label = if (trackingCount == 0) {
                    stringResource(MR.strings.manga_tracking_tab)
                } else {
                    pluralStringResource(MR.plurals.num_trackers, count = trackingCount, trackingCount)
                },
                icon = if (trackingCount == 0) MaterialSymbols.Rounded.Sync else MaterialSymbols.Rounded.Check,
                active = trackingCount > 0,
                size = circleSize,
                onClick = onTrackingClicked,
            )
            if (onWebViewClicked != null) {
                MangaCircleAction(
                    label = stringResource(MR.strings.action_web_view),
                    icon = MaterialSymbols.Rounded.Public,
                    active = false,
                    size = circleSize,
                    onClick = onWebViewClicked,
                    onLongClick = onWebViewLongClicked,
                )
            }
            if (onShareClicked != null) {
                MangaCircleAction(
                    label = stringResource(MR.strings.action_share),
                    icon = MaterialSymbols.Rounded.Share,
                    active = false,
                    size = circleSize,
                    onClick = onShareClicked,
                )
            }
        }
    }
}

@Composable
private fun MangaCircleAction(
    label: String,
    icon: ImageVector,
    active: Boolean,
    size: Dp = 42.dp,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val palette = LocalExpressivePalette.current
    val circleBg = if (active) palette.primaryAccent else palette.iconButton
    val circleFg = if (active) palette.onPrimaryAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
    val border = if (active) null else BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            modifier = Modifier.size(size),
            shape = CircleShape,
            color = circleBg,
            contentColor = circleFg,
            border = border,
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) palette.primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 54.dp),
        )
    }
}

@Composable
fun ExpandableMangaDescription(
    defaultExpandState: Boolean,
    description: String?,
    tagsProvider: () -> List<String>?,
    notes: String,
    onTagSearch: (String) -> Unit,
    onCopyTagToClipboard: (tag: String) -> Unit,
    onEditNotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val context = LocalContext.current
    val preferences = remember { context.appGraph.uiPreferences }
    val loadImages = remember { preferences.imagesInDescription.get() }
    val (expanded, onExpanded) = rememberSaveable {
        mutableStateOf(defaultExpandState)
    }
    val desc =
        description.takeIf { !it.isNullOrBlank() } ?: stringResource(MR.strings.description_placeholder)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 1. Rounded Synopsis Card — independent from tags, zero spring overshoot
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp),
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
        ) {
            Column(
                modifier = Modifier
                    .then(
                        if (!expanded) Modifier.clickableNoIndication { onExpanded(true) } else Modifier,
                    )
                    .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (!expanded) {
                                    Modifier
                                        .sizeIn(maxHeight = if (notes.isBlank()) 80.dp else 136.dp)
                                        .clipToBounds()
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        MangaNotesSection(
                            content = notes,
                            expanded = expanded,
                            onEditNotes = onEditNotes,
                        )
                        SelectionContainer {
                            MarkdownRender(
                                content = desc,
                                modifier = Modifier.secondaryItemAlpha(),
                                annotator = descriptionAnnotator(
                                    loadImages = loadImages,
                                    linkStyle = getMarkdownLinkStyle().toSpanStyle(),
                                ),
                                loadImages = loadImages,
                            )
                        }
                    }

                    // Soft bottom fade when collapsed so truncated text looks intentional
                    if (!expanded) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(26.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, palette.surface),
                                    ),
                                ),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (expanded) 270f else 90f,
                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                        label = "synopsisChevron",
                    )
                    Surface(
                        shape = CircleShape,
                        color = palette.iconButton,
                        onClick = { onExpanded(!expanded) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    if (expanded) MR.strings.manga_info_collapse else MR.strings.manga_info_expand,
                                ),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.primaryAccent,
                            )
                            ExpressiveChevron(
                                modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
                                color = palette.primaryAccent,
                                size = 14.dp,
                            )
                        }
                    }
                }
            }
        }

        // 2. Dedicated, decoupled Genre Tags FlowRow (no LazyRow <-> FlowRow swap, zero layout break)
        val tags = tagsProvider()
        if (!tags.isNullOrEmpty()) {
            MangaGenreTags(
                tags = tags,
                onTagSearch = onTagSearch,
                onCopyTagToClipboard = onCopyTagToClipboard,
            )
        }
    }
}

private const val COLLAPSED_TAG_LIMIT = 6

@Composable
private fun MangaGenreTags(
    tags: List<String>,
    onTagSearch: (String) -> Unit,
    onCopyTagToClipboard: (String) -> Unit,
) {
    val palette = LocalExpressivePalette.current
    var tagsExpanded by rememberSaveable { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var tagSelected by remember { mutableStateOf("") }

    val canCollapse = tags.size > COLLAPSED_TAG_LIMIT
    val visibleTags = remember(tags, tagsExpanded) {
        if (!canCollapse || tagsExpanded) tags else tags.take(COLLAPSED_TAG_LIMIT)
    }
    val hiddenCount = (tags.size - COLLAPSED_TAG_LIMIT).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 4.dp),
    ) {
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(MR.strings.action_search)) },
                onClick = {
                    onTagSearch(tagSelected)
                    showMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(text = stringResource(MR.strings.action_copy_to_clipboard)) },
                onClick = {
                    onCopyTagToClipboard(tagSelected)
                    showMenu = false
                },
            )
        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visibleTags.forEachIndexed { index, tag ->
                TagsChip(
                    text = tag,
                    colorIndex = index,
                    onClick = {
                        tagSelected = tag
                        showMenu = true
                    },
                )
            }

            if (canCollapse) {
                Surface(
                    shape = CircleShape,
                    color = palette.surfaceHover,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                    onClick = { tagsExpanded = !tagsExpanded },
                ) {
                    Text(
                        text = if (tagsExpanded) stringResource(MR.strings.manga_info_collapse) else "+$hiddenCount",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.primaryAccent,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private val OrganicCoverShape = RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 8.dp,
    bottomEnd = 24.dp,
    bottomStart = 24.dp,
)

@Composable
private fun MangaAndSourceTitlesLarge(
    appBarPadding: Dp,
    manga: Manga,
    source: Source,
    isStubSource: Boolean,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
) {
    val palette = LocalExpressivePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = appBarPadding + 14.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MangaCover.Book(
            modifier = Modifier
                .fillMaxWidth(0.62f)
                .shadow(
                    elevation = 14.dp,
                    shape = OrganicCoverShape,
                    ambientColor = palette.primaryAccent,
                    spotColor = palette.primaryAccent,
                )
                .border(1.dp, palette.primaryAccent.copy(alpha = 0.22f), OrganicCoverShape),
            data = ImageRequest.Builder(LocalContext.current)
                .data(manga)
                .crossfade(true)
                .build(),
            shape = OrganicCoverShape,
            contentDescription = stringResource(MR.strings.manga_cover),
            onClick = onCoverClick,
        )
        Spacer(modifier = Modifier.height(16.dp))
        MangaContentInfo(
            title = manga.title,
            author = manga.author,
            artist = manga.artist,
            status = manga.status,
            source = source,
            isStubSource = isStubSource,
            doSearch = doSearch,
            textAlign = TextAlign.Center,
            centered = true,
        )
    }
}

@Composable
private fun MangaAndSourceTitlesSmall(
    appBarPadding: Dp,
    manga: Manga,
    source: Source,
    isStubSource: Boolean,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
) {
    val palette = LocalExpressivePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = appBarPadding + 12.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        MangaCover.Book(
            modifier = Modifier
                .width(120.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = OrganicCoverShape,
                    ambientColor = palette.primaryAccent,
                    spotColor = palette.primaryAccent,
                )
                .border(1.dp, palette.primaryAccent.copy(alpha = 0.22f), OrganicCoverShape),
            data = ImageRequest.Builder(LocalContext.current)
                .data(manga)
                .crossfade(true)
                .build(),
            shape = OrganicCoverShape,
            contentDescription = stringResource(MR.strings.manga_cover),
            onClick = onCoverClick,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MangaContentInfo(
                title = manga.title,
                author = manga.author,
                artist = manga.artist,
                status = manga.status,
                source = source,
                isStubSource = isStubSource,
                doSearch = doSearch,
            )
        }
    }
}

@Composable
private fun ColumnScope.MangaContentInfo(
    title: String,
    author: String?,
    artist: String?,
    status: Long,
    source: Source,
    isStubSource: Boolean,
    doSearch: (query: String, global: Boolean) -> Unit,
    textAlign: TextAlign? = LocalTextStyle.current.textAlign,
    centered: Boolean = false,
) {
    val context = LocalContext.current
    val palette = LocalExpressivePalette.current

    // Pastel Status Pill + Source Chip
    val statusBg = when (status) {
        SManga.COMPLETED.toLong(), SManga.PUBLISHING_FINISHED.toLong() -> palette.mint
        SManga.ONGOING.toLong() -> palette.primaryAccent
        SManga.ON_HIATUS.toLong(), SManga.LICENSED.toLong() -> palette.amber
        SManga.CANCELLED.toLong() -> palette.pink
        else -> palette.iconButton
    }
    val statusFg = when (status) {
        SManga.ONGOING.toLong() -> palette.onPrimaryAccent
        SManga.COMPLETED.toLong(),
        SManga.PUBLISHING_FINISHED.toLong(),
        SManga.ON_HIATUS.toLong(),
        SManga.LICENSED.toLong(),
        SManga.CANCELLED.toLong(),
        -> palette.onAccent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(
            6.dp,
            if (centered) Alignment.CenterHorizontally else Alignment.Start,
        ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = statusBg,
        ) {
            Text(
                text = when (status) {
                    SManga.ONGOING.toLong() -> stringResource(MR.strings.ongoing)
                    SManga.COMPLETED.toLong() -> stringResource(MR.strings.completed)
                    SManga.LICENSED.toLong() -> stringResource(MR.strings.licensed)
                    SManga.PUBLISHING_FINISHED.toLong() -> stringResource(MR.strings.publishing_finished)
                    SManga.CANCELLED.toLong() -> stringResource(MR.strings.cancelled)
                    SManga.ON_HIATUS.toLong() -> stringResource(MR.strings.on_hiatus)
                    else -> stringResource(MR.strings.unknown)
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = statusFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Surface(
            shape = CircleShape,
            color = palette.iconButton,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)),
            modifier = Modifier.clickableNoIndication {
                doSearch(source.query(), false)
            },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isStubSource) {
                    Icon(
                        imageVector = MaterialSymbols.RoundedFilled.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
                Text(
                    text = source.getNameForMangaInfo(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    // Crisp Display Title
    Text(
        text = title.ifBlank { stringResource(MR.strings.unknown_title) },
        fontSize = 25.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.4).sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.clickableNoIndication(
            onLongClick = {
                if (title.isNotBlank()) {
                    context.copyToClipboard(title, title)
                }
            },
            onClick = { if (title.isNotBlank()) doSearch(title, true) },
        ),
        textAlign = textAlign,
    )

    // Author Row
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Person,
            contentDescription = null,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(16.dp),
            tint = palette.primaryAccent,
        )
        Text(
            text = author?.takeIf { it.isNotBlank() }
                ?: stringResource(MR.strings.unknown_author),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickableNoIndication(
                onLongClick = {
                    if (!author.isNullOrBlank()) {
                        context.copyToClipboard(author, author)
                    }
                },
                onClick = { if (!author.isNullOrBlank()) doSearch(author, true) },
            ),
            textAlign = textAlign,
        )
    }

    if (!artist.isNullOrBlank() && author != artist) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = MaterialSymbols.RoundedFilled.Brush,
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(15.dp),
                tint = palette.primaryAccent,
            )
            Text(
                text = artist,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickableNoIndication(
                    onLongClick = { context.copyToClipboard(artist, artist) },
                    onClick = { doSearch(artist, true) },
                ),
                textAlign = textAlign,
            )
        }
    }
}

private fun Source.query(): String = """src:"$name" lang:$lang""".takeIf { name.isNotBlank() } ?: "srcid:$id"

@Composable
private fun descriptionAnnotator(loadImages: Boolean, linkStyle: SpanStyle) = remember(loadImages, linkStyle) {
    markdownAnnotator(
        annotate = { content, child ->
            if (!loadImages && child.type == MarkdownElementTypes.IMAGE) {
                val inlineLink = child.findChildOfType(MarkdownElementTypes.INLINE_LINK)

                val url = inlineLink?.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)
                    ?.getUnescapedTextInNode(content)
                    ?: inlineLink?.findChildOfType(MarkdownElementTypes.AUTOLINK)
                        ?.findChildOfType(MarkdownTokenTypes.AUTOLINK)
                        ?.getUnescapedTextInNode(content)
                    ?: return@markdownAnnotator false

                val textNode = inlineLink?.findChildOfType(MarkdownElementTypes.LINK_TITLE)
                    ?: inlineLink?.findChildOfType(MarkdownElementTypes.LINK_TEXT)
                val altText = textNode?.findChildOfType(MarkdownTokenTypes.TEXT)
                    ?.getUnescapedTextInNode(content).orEmpty()

                withLink(LinkAnnotation.Url(url = url)) {
                    pushStyle(linkStyle)
                    appendInlineContent(MARKDOWN_INLINE_IMAGE_TAG)
                    append(altText)
                    pop()
                }

                return@markdownAnnotator true
            }

            if (child.type in DISALLOWED_MARKDOWN_TYPES) {
                append(content.substring(child.startOffset, child.endOffset))
                return@markdownAnnotator true
            }

            false
        },
        config = markdownAnnotatorConfig(
            eolAsNewLine = true,
        ),
    )
}

@Composable
private fun TagsChip(
    text: String,
    colorIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val accent = when (colorIndex % 5) {
        0 -> palette.lavender
        1 -> palette.amber
        2 -> palette.pink
        3 -> palette.mint
        else -> null
    }
    val bg = when {
        accent == null -> palette.iconButton
        palette.isDark -> accent.copy(alpha = 0.15f)
        else -> accent
    }
    val border = when {
        accent == null -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
        palette.isDark -> accent.copy(alpha = 0.25f)
        else -> accent.copy(alpha = 0.50f)
    }
    val fg = when {
        accent == null -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        palette.isDark -> accent
        else -> palette.onAccent
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, border),
        onClick = onClick,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
        )
    }
}
