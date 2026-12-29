package eu.kanade.presentation.more.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.more.stats.data.StatsData
import eu.kanade.presentation.util.toDurationString
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.CollectionsBookmark
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.LocalLibrary
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Schedule
import mihon.icons.materialsymbols.rounded.Sync
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.expressive.ExpressiveIconAvatar
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalExpressivePalette
import java.util.Locale
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun StatsScreenContent(
    state: StatsScreenState.Success,
    paddingValues: PaddingValues,
) {
    val palette = LocalExpressivePalette.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg),
        contentPadding = PaddingValues(
            top = paddingValues.calculateTopPadding() + 8.dp,
            bottom = paddingValues.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "overview_hero") {
            OverviewHeroCard(state.overview)
        }
        item(key = "reading_activity") {
            ReadingActivityCard(state.activity)
        }
        item(key = "chapter_progress") {
            ChapterProgressCard(state.chapters)
        }
        item(key = "titles_grid") {
            TitlesBreakdownSection(state.titles)
        }
        item(key = "trackers_card") {
            TrackersCard(state.trackers)
        }
    }
}

@Composable
private fun OverviewHeroCard(data: StatsData.Overview) {
    val palette = LocalExpressivePalette.current
    val none = stringResource(MR.strings.none)
    val context = LocalContext.current
    val readDurationString = remember(data.totalReadDuration) {
        data.totalReadDuration
            .toDuration(DurationUnit.MILLISECONDS)
            .toDurationString(context, fallback = none)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = palette.heroContainer,
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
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
                        imageVector = MaterialSymbols.Rounded.Schedule,
                        contentDescription = null,
                        tint = palette.onHeroButton,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(MR.strings.label_read_duration),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onHeroContainer.copy(alpha = 0.72f),
                    )
                    Text(
                        text = readDurationString,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.onHeroContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeroStatPill(
                    value = data.libraryMangaCount.toString(),
                    label = stringResource(MR.strings.in_library),
                    icon = MaterialSymbols.Rounded.CollectionsBookmark,
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    value = data.completedMangaCount.toString(),
                    label = stringResource(MR.strings.label_completed_titles),
                    icon = MaterialSymbols.Rounded.LocalLibrary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = palette.onHeroContainer.copy(alpha = 0.08f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.onHeroContainer.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.onHeroContainer,
                    maxLines = 1,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onHeroContainer.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReadingActivityCard(data: StatsData.Activity) {
    val palette = LocalExpressivePalette.current
    val maxCount = remember(data.last7Days) {
        data.last7Days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    }
    val weeklyTotal = remember(data.last7Days) {
        data.last7Days.sumOf { it.count }
    }
    val streakLabel = if (data.streakDays > 0) {
        "${data.streakDays}d streak"
    } else {
        "No streak yet"
    }
    val backlogLabel = remember(data.estimatedBacklogHours) {
        when {
            data.estimatedBacklogHours < 1.0 -> "<1h backlog"
            data.estimatedBacklogHours >= 100.0 -> "~${data.estimatedBacklogHours.toInt()}h backlog"
            else -> "~%.1fh backlog".format(Locale.ENGLISH, data.estimatedBacklogHours)
        }
    }
    val todayColor = palette.primaryAccent
    val pastBarColor = if (palette.isDark) {
        palette.primaryAccent.copy(alpha = 0.35f)
    } else {
        palette.primaryAccent.copy(alpha = 0.28f)
    }
    val emptyBarColor = palette.iconButton

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Last 7 days",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$weeklyTotal entries read · $backlogLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (data.streakDays > 0) {
                        palette.primaryAccent
                    } else {
                        palette.iconButton
                    },
                ) {
                    Text(
                        text = streakLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (data.streakDays > 0) {
                            palette.onPrimaryAccent
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                    )
                }
            }

            // Lightweight Canvas 7-day bar chart (zero charting library overhead)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
            ) {
                val count = data.last7Days.size.coerceAtLeast(1)
                val slotWidth = size.width / count
                val barWidth = (slotWidth * 0.48f).coerceAtLeast(12f)
                val minBarHeight = 8f
                val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

                data.last7Days.forEachIndexed { index, day ->
                    val fraction = day.count.toFloat() / maxCount.toFloat()
                    val barHeight = if (day.count > 0) {
                        (size.height * fraction).coerceAtLeast(minBarHeight * 2f)
                    } else {
                        minBarHeight
                    }
                    val left = slotWidth * index + (slotWidth - barWidth) / 2f
                    val top = size.height - barHeight
                    val color = when {
                        day.count == 0 -> emptyBarColor
                        day.isToday -> todayColor
                        else -> pastBarColor
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = corner,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                data.last7Days.forEach { day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = if (day.count > 0) day.count.toString() else "·",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (day.isToday) {
                                palette.primaryAccent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                        Text(
                            text = day.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day.isToday) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterProgressCard(data: StatsData.Chapters) {
    val palette = LocalExpressivePalette.current
    val ratio = if (data.totalChapterCount > 0) {
        (data.readChapterCount.toFloat() / data.totalChapterCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val percent = (ratio * 100f).toInt()
    val trackColor = palette.iconButton
    val fillColor = palette.primaryAccent

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(MR.strings.chapters),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer,
                ) {
                    Text(
                        text = "$percent%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer,
                    )
                }
            }

            // Lightweight rounded Canvas bar (zero chart library overhead)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
            ) {
                drawRoundRect(
                    color = trackColor,
                    size = size,
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                )
                if (ratio > 0f) {
                    drawRoundRect(
                        color = fillColor,
                        size = Size(width = size.width * ratio, height = size.height),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CompactStatMetric(
                    value = data.totalChapterCount.toString(),
                    label = stringResource(MR.strings.label_total_chapters),
                    modifier = Modifier.weight(1f),
                )
                CompactStatMetric(
                    value = data.readChapterCount.toString(),
                    label = stringResource(MR.strings.label_read_chapters),
                    modifier = Modifier.weight(1f),
                )
                CompactStatMetric(
                    value = data.downloadCount.toString(),
                    label = stringResource(MR.strings.label_downloaded),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TitlesBreakdownSection(data: StatsData.Titles) {
    val palette = LocalExpressivePalette.current
    val iconBg = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer
    val iconFg = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(MR.strings.label_titles_section),
            style = MaterialTheme.typography.titleSmall,
            color = palette.primaryAccent,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TitleTile(
                value = data.globalUpdateItemCount.toString(),
                label = stringResource(MR.strings.label_titles_in_global_update),
                icon = MaterialSymbols.Rounded.Refresh,
                iconBg = iconBg,
                iconFg = iconFg,
                modifier = Modifier.weight(1f),
            )
            TitleTile(
                value = data.startedMangaCount.toString(),
                label = stringResource(MR.strings.label_started),
                icon = MaterialSymbols.Rounded.LocalLibrary,
                iconBg = iconBg,
                iconFg = iconFg,
                modifier = Modifier.weight(1f),
            )
            TitleTile(
                value = data.localMangaCount.toString(),
                label = stringResource(MR.strings.label_local),
                icon = MaterialSymbols.Rounded.Download,
                iconBg = iconBg,
                iconFg = iconFg,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TitleTile(
    value: String,
    label: String,
    icon: ImageVector,
    iconBg: androidx.compose.ui.graphics.Color,
    iconFg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ExpressiveIconAvatar(color = iconBg, contentColor = iconFg, size = 34.dp, circle = true) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(17.dp))
            }
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TrackersCard(data: StatsData.Trackers) {
    val palette = LocalExpressivePalette.current
    val notApplicable = stringResource(MR.strings.not_applicable)
    val meanScoreStr = remember(data.trackedTitleCount, data.meanScore) {
        if (data.trackedTitleCount > 0 && !data.meanScore.isNaN()) {
            "%.2f ★".format(Locale.ENGLISH, data.meanScore)
        } else {
            notApplicable
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = palette.surface,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ExpressiveIconAvatar(
                    color = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer,
                    contentColor = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer,
                    size = 36.dp,
                    circle = true,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = stringResource(MR.strings.label_tracker_section),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CompactStatMetric(
                    value = data.trackedTitleCount.toString(),
                    label = stringResource(MR.strings.label_tracked_titles),
                    modifier = Modifier.weight(1f),
                )
                CompactStatMetric(
                    value = meanScoreStr,
                    label = stringResource(MR.strings.label_mean_score),
                    modifier = Modifier.weight(1f),
                )
                CompactStatMetric(
                    value = data.trackerCount.toString(),
                    label = stringResource(MR.strings.label_used),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CompactStatMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
