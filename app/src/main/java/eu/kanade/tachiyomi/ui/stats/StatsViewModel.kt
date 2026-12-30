package eu.kanade.tachiyomi.ui.stats

import androidx.compose.ui.util.fastDistinctBy
import androidx.compose.ui.util.fastFilter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.core.util.fastCountNot
import eu.kanade.presentation.more.stats.StatsScreenState
import eu.kanade.presentation.more.stats.data.StatsData
import eu.kanade.tachiyomi.data.download.DownloadManager
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.source.model.SManga
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tachiyomi.domain.history.interactor.GetTotalReadDuration
import tachiyomi.domain.history.repository.HistoryRepository
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.library.service.LibraryPreferences
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MANGA_HAS_UNREAD
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MANGA_NON_COMPLETED
import tachiyomi.domain.library.service.LibraryPreferences.Companion.MANGA_NON_READ
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.track.interactor.GetTracksPerManga
import tachiyomi.domain.track.model.Track
import tachiyomi.source.local.isLocal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class StatsViewModel(
    private val downloadManager: DownloadManager,
    private val getLibraryManga: GetLibraryManga,
    private val getTotalReadDuration: GetTotalReadDuration,
    private val historyRepository: HistoryRepository,
    private val getTracksPerManga: GetTracksPerManga,
    private val preferences: LibraryPreferences,
    private val trackerManager: TrackerManager,
) : ViewModel() {

    val state: StateFlow<StatsScreenState>
        field = MutableStateFlow<StatsScreenState>(StatsScreenState.Loading)

    private val loggedInTrackers by lazy { trackerManager.loggedInTrackers() }

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val libraryManga = getLibraryManga.await()

            val distinctLibraryManga = libraryManga.fastDistinctBy { it.id }

            val mangaTrackMap = getMangaTrackMap(distinctLibraryManga)
            val scoredMangaTrackerMap = getScoredMangaTrackMap(mangaTrackMap)

            val meanScore = getTrackMeanScore(scoredMangaTrackerMap)
            val totalReadDuration = getTotalReadDuration.await()
            val totalChapterCount = distinctLibraryManga.sumOf { it.totalChapters }.toInt()
            val readChapterCount = distinctLibraryManga.sumOf { it.readCount }.toInt()

            val overviewStatData = StatsData.Overview(
                libraryMangaCount = distinctLibraryManga.size,
                completedMangaCount = distinctLibraryManga.count {
                    it.totalChapters > 0 && it.manga.status.toInt() == SManga.COMPLETED && it.unreadCount == 0L
                },
                totalReadDuration = totalReadDuration,
            )

            val activityStatData = computeActivityStats(
                totalReadDuration = totalReadDuration,
                totalChapterCount = totalChapterCount,
                readChapterCount = readChapterCount,
            )

            val titlesStatData = StatsData.Titles(
                globalUpdateItemCount = getGlobalUpdateItemCount(libraryManga),
                startedMangaCount = distinctLibraryManga.count { it.hasStarted },
                localMangaCount = distinctLibraryManga.count { it.manga.isLocal() },
            )

            val chaptersStatData = StatsData.Chapters(
                totalChapterCount = totalChapterCount,
                readChapterCount = readChapterCount,
                downloadCount = downloadManager.getDownloadCount(),
            )

            val trackersStatData = StatsData.Trackers(
                trackedTitleCount = mangaTrackMap.count { it.value.isNotEmpty() },
                meanScore = meanScore,
                trackerCount = loggedInTrackers.size,
            )

            state.update {
                StatsScreenState.Success(
                    overview = overviewStatData,
                    activity = activityStatData,
                    titles = titlesStatData,
                    chapters = chaptersStatData,
                    trackers = trackersStatData,
                )
            }
        }
    }

    private suspend fun computeActivityStats(
        totalReadDuration: Long,
        totalChapterCount: Int,
        readChapterCount: Int,
    ): StatsData.Activity {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val countsByDay = HashMap<LocalDate, Int>()

        val sinceMillis = today.minusDays(365).atStartOfDay(zone).toInstant().toEpochMilli()
        val timestamps = try {
            historyRepository.getReadTimestampsSince(sinceMillis)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }

        timestamps.forEach { readAt ->
            if (readAt <= 0L) return@forEach
            val day = Instant.ofEpochMilli(readAt).atZone(zone).toLocalDate()
            countsByDay[day] = (countsByDay[day] ?: 0) + 1
        }

        // Keep streak alive if user read yesterday and hasn't opened a chapter yet today
        var streak = 0
        var cursor = if ((countsByDay[today] ?: 0) > 0) today else today.minusDays(1)
        while ((countsByDay[cursor] ?: 0) > 0) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val last7Days = (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            StatsData.Activity.DayCount(
                label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                count = countsByDay[date] ?: 0,
                isToday = daysAgo == 0,
            )
        }

        val unreadChapters = (totalChapterCount - readChapterCount).coerceAtLeast(0)
        val avgMsPerChapter = if (readChapterCount > 0 && totalReadDuration > 0L) {
            (totalReadDuration / readChapterCount).coerceIn(MIN_AVG_MS_PER_CHAPTER, MAX_AVG_MS_PER_CHAPTER)
        } else {
            DEFAULT_AVG_MS_PER_CHAPTER
        }
        val estimatedBacklogHours = (unreadChapters * avgMsPerChapter) / 3_600_000.0

        return StatsData.Activity(
            streakDays = streak,
            last7Days = last7Days,
            estimatedBacklogHours = estimatedBacklogHours,
        )
    }

    private fun getGlobalUpdateItemCount(libraryManga: List<LibraryManga>): Int {
        val includedCategories = preferences.updateCategories.get().map { it.toLong() }
        val excludedCategories = preferences.updateCategoriesExclude.get().map { it.toLong() }
        val updateRestrictions = preferences.autoUpdateMangaRestrictions.get()

        return libraryManga.filter {
            val included = includedCategories.isEmpty() || it.categories.intersect(includedCategories).isNotEmpty()
            val excluded = it.categories.intersect(excludedCategories).isNotEmpty()
            included && !excluded
        }
            .fastCountNot {
                (MANGA_NON_COMPLETED in updateRestrictions && it.manga.status.toInt() == SManga.COMPLETED) ||
                    (MANGA_HAS_UNREAD in updateRestrictions && it.unreadCount != 0L) ||
                    (MANGA_NON_READ in updateRestrictions && it.totalChapters > 0 && !it.hasStarted)
            }
    }

    private suspend fun getMangaTrackMap(libraryManga: List<LibraryManga>): Map<Long, List<Track>> {
        val loggedInTrackerIds = loggedInTrackers.map { it.id }.toHashSet()
        if (loggedInTrackerIds.isEmpty()) return emptyMap()

        val tracksPerManga = getTracksPerManga.await()
        return libraryManga.associate { manga ->
            val tracks = tracksPerManga[manga.id].orEmpty()
                .fastFilter { it.trackerId in loggedInTrackerIds }

            manga.id to tracks
        }
    }

    private fun getScoredMangaTrackMap(mangaTrackMap: Map<Long, List<Track>>): Map<Long, List<Track>> {
        return mangaTrackMap.mapNotNull { (mangaId, tracks) ->
            val trackList = tracks.mapNotNull { track ->
                track.takeIf { it.score > 0.0 }
            }
            if (trackList.isEmpty()) return@mapNotNull null
            mangaId to trackList
        }.toMap()
    }

    private fun getTrackMeanScore(scoredMangaTrackMap: Map<Long, List<Track>>): Double {
        return scoredMangaTrackMap
            .mapNotNull { (_, tracks) ->
                tracks.mapNotNull(::get10PointScore).takeIf { it.isNotEmpty() }?.average()
            }
            .fastFilter { !it.isNaN() }
            .average()
    }

    private fun get10PointScore(track: Track): Double? {
        val service = trackerManager.get(track.trackerId) ?: return null
        return service.get10PointScore(track)
    }

    companion object {
        private const val MIN_AVG_MS_PER_CHAPTER = 60_000L // 1 min
        private const val MAX_AVG_MS_PER_CHAPTER = 1_800_000L // 30 min
        private const val DEFAULT_AVG_MS_PER_CHAPTER = 300_000L // 5 min fallback
    }
}
