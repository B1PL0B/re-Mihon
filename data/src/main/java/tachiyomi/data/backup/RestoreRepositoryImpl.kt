package tachiyomi.data.backup

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.JsonObject
import tachiyomi.data.Database
import tachiyomi.domain.backup.model.RestoredHistory
import tachiyomi.domain.backup.model.RestoredManga
import tachiyomi.domain.backup.repository.RestoreRepository
import tachiyomi.domain.chapter.model.Chapter
import tachiyomi.domain.chapter.repository.ChapterRepository
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.MangaUpdate
import tachiyomi.domain.manga.repository.MangaRepository
import tachiyomi.domain.track.model.Track
import kotlin.math.max

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class RestoreRepositoryImpl(
    private val database: Database,
    private val mangaRepository: MangaRepository,
    private val chapterRepository: ChapterRepository,
) : RestoreRepository {

    override suspend fun restoreManga(
        entries: List<RestoredManga>,
        update: suspend (Manga, List<Chapter>) -> MangaUpdate,
    ) {
        database.transaction {
            entries.forEach { entry ->
                // A cancelled restore stops between entries and rolls the whole batch back
                currentCoroutineContext().ensureActive()
                val (manga, effectiveChapters) = restore(entry)
                applyMangaUpdate(update(manga, effectiveChapters))
            }
        }
    }

    private suspend fun restore(entry: RestoredManga): Pair<Manga, List<Chapter>> {
        val dbManga = mangaRepository.getMangaByUrlAndSourceId(entry.manga.url, entry.manga.source)
        val isNewManga = dbManga == null
        val manga = if (dbManga == null) {
            entry.manga.copy(id = insertManga(entry.manga))
        } else {
            updateManga(mergeManga(entry.manga, dbManga))
        }

        if (entry.categoryIds.isNotEmpty()) {
            if (!isNewManga) {
                database.manga_categoryQueries.deleteMangaCategoryByMangaId(manga.id)
            }
            entry.categoryIds.forEach { categoryId ->
                database.manga_categoryQueries.insert(mangaId = manga.id, categoryId = categoryId)
            }
        }

        val needChaptersForInterval = manga.fetchInterval >= 0
        val excludedScanlators = restoreExcludedScanlators(
            manga = manga,
            excludedScanlators = entry.excludedScanlators,
            isNewManga = isNewManga,
            needList = needChaptersForInterval,
        )

        val historyUrls = if (entry.history.isEmpty()) {
            emptySet()
        } else {
            entry.history.mapTo(HashSet(entry.history.size)) { it.chapterUrl }
        }

        val (chapterIdsByUrl, effectiveChapters) = restoreChapters(
            manga = manga,
            restoredChapters = entry.chapters,
            isNewManga = isNewManga,
            historyUrls = historyUrls,
            excludedScanlators = excludedScanlators,
            needEffectiveChapters = needChaptersForInterval,
        )

        if (entry.tracks.isNotEmpty()) {
            restoreTracking(manga, entry.tracks, isNewManga)
        }
        if (entry.history.isNotEmpty() && chapterIdsByUrl.isNotEmpty()) {
            restoreHistory(manga, entry.history, chapterIdsByUrl, isNewManga)
        }
        return manga to effectiveChapters
    }

    private suspend fun applyMangaUpdate(value: MangaUpdate) {
        with(value) {
            database.mangaQueries.update(
                userFavoriteAtSet = isSet(::favoriteAt),
                userFavoriteAt = favoriteAt,
                stateChapterLastUpdate = lastUpdate,
                stateChapterNextUpdate = nextUpdate,
                stateChapterFetchInterval = fetchInterval?.toLong(),
                userReaderFlags = viewerFlags,
                userChapterFlags = chapterFlags,
                stateCoverLastModified = coverLastModified,
                id = id,
                userNotes = notes,
            )
        }
    }

    private fun mergeManga(manga: Manga, dbManga: Manga): Manga {
        val details = if (dbManga.initialized || !manga.initialized) dbManga else manga
        return dbManga.copy(
            favoriteAt = if (dbManga.favorite || manga.favorite) {
                listOfNotNull(dbManga.favoriteAt, manga.favoriteAt)
                    .filter { it > Manga.UNKNOWN_FAVORITE_AT }
                    .minOrNull()
                    ?: Manga.UNKNOWN_FAVORITE_AT
            } else {
                null
            },
            title = details.title,
            artist = details.artist,
            author = details.author,
            description = details.description,
            genre = details.genre,
            status = details.status,
            thumbnailUrl = details.thumbnailUrl,
            updateStrategy = details.updateStrategy,
            initialized = dbManga.initialized || manga.initialized,
            // Merge both backup and local data with local winning
            memo = JsonObject(manga.memo + dbManga.memo),
            nextUpdate = dbManga.nextUpdate ?: manga.nextUpdate,
        )
    }

    private suspend fun updateManga(manga: Manga): Manga {
        database.mangaQueries.updateFromBackup(
            userFavoriteAt = manga.favoriteAt,
            remoteArtist = manga.artist,
            remoteAuthor = manga.author,
            remoteDescription = manga.description,
            remoteGenre = manga.genre,
            remoteTitle = manga.title,
            remoteStatus = manga.status,
            remoteCover = manga.thumbnailUrl,
            stateChapterLastUpdate = manga.lastUpdate,
            stateInitialized = manga.initialized,
            userReaderFlags = manga.viewerFlags,
            userChapterFlags = manga.chapterFlags,
            stateCoverLastModified = manga.coverLastModified,
            id = manga.id,
            remoteUpdateStrategy = manga.updateStrategy,
            userNotes = manga.notes,
            remoteMemo = manga.memo,
        )
        return manga
    }

    private suspend fun insertManga(manga: Manga): Long {
        return database.mangaQueries.insertReturningId(
            userFavoriteAt = manga.favoriteAt,
            sourceId = manga.source,
            remoteUrl = manga.url,
            remoteArtist = manga.artist,
            remoteAuthor = manga.author,
            remoteDescription = manga.description,
            remoteGenre = manga.genre,
            remoteTitle = manga.title,
            remoteStatus = manga.status,
            remoteCover = manga.thumbnailUrl,
            stateChapterLastUpdate = manga.lastUpdate,
            stateChapterNextUpdate = null,
            stateChapterFetchInterval = 0L,
            stateInitialized = manga.initialized,
            userReaderFlags = manga.viewerFlags,
            userChapterFlags = manga.chapterFlags,
            stateCoverLastModified = manga.coverLastModified,
            remoteUpdateStrategy = manga.updateStrategy,
            userNotes = manga.notes,
            remoteMemo = manga.memo,
        )
            .awaitAsOne()
    }

    private suspend fun restoreChapters(
        manga: Manga,
        restoredChapters: List<Chapter>,
        isNewManga: Boolean,
        historyUrls: Set<String>,
        excludedScanlators: Set<String>,
        needEffectiveChapters: Boolean,
    ): Pair<Map<String, Long>, List<Chapter>> {
        if (isNewManga && restoredChapters.isEmpty()) {
            return emptyMap<String, Long>() to emptyList()
        }

        val dbChapters = if (isNewManga) emptyList() else chapterRepository.getChapterByMangaId(manga.id)
        val dbChaptersByUrl = if (dbChapters.isEmpty()) {
            emptyMap()
        } else {
            HashMap<String, Chapter>(dbChapters.size).apply {
                for (ch in dbChapters) put(ch.url, ch)
            }
        }

        val chapterIdsByUrl = if (historyUrls.isEmpty()) {
            emptyMap()
        } else {
            HashMap<String, Long>(minOf(historyUrls.size, dbChapters.size + restoredChapters.size))
        }
        if (chapterIdsByUrl is MutableMap && dbChapters.isNotEmpty()) {
            for (ch in dbChapters) {
                if (ch.url in historyUrls) chapterIdsByUrl[ch.url] = ch.id
            }
        }

        val dedupedByUrl = if (restoredChapters.isEmpty()) {
            emptyMap()
        } else {
            LinkedHashMap<String, Chapter>(restoredChapters.size).apply {
                for (ch in restoredChapters) {
                    val existing = this[ch.url]
                    this[ch.url] = if (existing == null) {
                        ch
                    } else {
                        existing.copy(
                            read = existing.read || ch.read,
                            bookmark = existing.bookmark || ch.bookmark,
                            lastPageRead = max(existing.lastPageRead, ch.lastPageRead),
                        )
                    }
                }
            }
        }

        val effectiveChapters = if (needEffectiveChapters) {
            ArrayList<Chapter>(dbChapters.size + dedupedByUrl.size)
        } else {
            null
        }
        if (effectiveChapters != null && dbChapters.isNotEmpty()) {
            for (ch in dbChapters) {
                if (ch.url !in dedupedByUrl && isIncludedByScanlator(ch, excludedScanlators)) {
                    effectiveChapters.add(ch)
                }
            }
        }

        val mutableIds = chapterIdsByUrl as? MutableMap<String, Long>

        for (rawChapter in dedupedByUrl.values) {
            val dbChapter = dbChaptersByUrl[rawChapter.url]
            if (dbChapter == null) {
                // New chapter
                val chapter = rawChapter.copy(mangaId = manga.id)
                if (mutableIds != null && chapter.url in historyUrls) {
                    database.chapterQueries.insertReturningId(
                        mangaId = chapter.mangaId,
                        remoteUrl = chapter.url,
                        remoteName = chapter.name,
                        remoteScanlator = chapter.scanlator,
                        userRead = chapter.read,
                        userBookmark = chapter.bookmark,
                        userLastPageRead = chapter.lastPageRead,
                        remoteChapterNumber = chapter.chapterNumber,
                        remoteOrder = chapter.sourceOrder,
                        stateDateFetch = chapter.dateFetch,
                        remoteDateUpload = chapter.dateUpload,
                        remoteMemo = chapter.memo,
                    )
                        .awaitAsOneOrNull()
                        ?.let { mutableIds[chapter.url] = it }
                } else {
                    database.chapterQueries.insertIgnoringConflict(
                        mangaId = chapter.mangaId,
                        remoteUrl = chapter.url,
                        remoteName = chapter.name,
                        remoteScanlator = chapter.scanlator,
                        userRead = chapter.read,
                        userBookmark = chapter.bookmark,
                        userLastPageRead = chapter.lastPageRead,
                        remoteChapterNumber = chapter.chapterNumber,
                        remoteOrder = chapter.sourceOrder,
                        stateDateFetch = chapter.dateFetch,
                        remoteDateUpload = chapter.dateUpload,
                        remoteMemo = chapter.memo,
                    )
                }
                if (effectiveChapters != null && isIncludedByScanlator(chapter, excludedScanlators)) {
                    effectiveChapters.add(chapter)
                }
            } else if (hasSameBackupState(rawChapter, dbChapter)) {
                // Same state; skip DB write
                if (effectiveChapters != null && isIncludedByScanlator(dbChapter, excludedScanlators)) {
                    effectiveChapters.add(dbChapter)
                }
            } else {
                val merged = rawChapter
                    .copyFrom(dbChapter)
                    .copy(
                        id = dbChapter.id,
                        mangaId = manga.id,
                        read = rawChapter.read || dbChapter.read,
                        bookmark = rawChapter.bookmark || dbChapter.bookmark,
                        lastPageRead = max(rawChapter.lastPageRead, dbChapter.lastPageRead),
                        dateFetch = dbChapter.dateFetch,
                        sourceOrder = dbChapter.sourceOrder,
                        // Merge both backup and local data with local winning
                        memo = JsonObject(rawChapter.memo + dbChapter.memo),
                    )
                database.chapterQueries.updateFromBackup(
                    userRead = merged.read,
                    userBookmark = merged.bookmark,
                    userLastPageRead = merged.lastPageRead,
                    id = merged.id,
                    remoteMemo = merged.memo,
                )
                if (effectiveChapters != null && isIncludedByScanlator(merged, excludedScanlators)) {
                    effectiveChapters.add(merged)
                }
            }
        }

        return chapterIdsByUrl to (effectiveChapters ?: emptyList())
    }

    private fun isIncludedByScanlator(chapter: Chapter, excludedScanlators: Set<String>): Boolean {
        return excludedScanlators.isEmpty() || chapter.scanlator == null || chapter.scanlator !in excludedScanlators
    }

    private fun hasSameBackupState(a: Chapter, b: Chapter): Boolean {
        return a.read == b.read &&
            a.bookmark == b.bookmark &&
            a.lastPageRead == b.lastPageRead &&
            a.sourceOrder == b.sourceOrder &&
            a.url == b.url &&
            a.name == b.name &&
            a.chapterNumber == b.chapterNumber &&
            a.scanlator == b.scanlator &&
            a.memo == b.memo
    }

    private suspend fun restoreHistory(
        manga: Manga,
        restoredHistory: List<RestoredHistory>,
        chapterIdsByUrl: Map<String, Long>,
        isNewManga: Boolean,
    ) {
        val dbHistoryByChapterId = if (isNewManga) {
            emptyMap()
        } else {
            database.historyQueries
                .getHistoryByMangaId(manga.id)
                .awaitAsList()
                .associateBy { it.chapter_id }
        }

        val toUpdate = restoredHistory
            // Chapter doesn't exist; skip
            .filter { it.chapterUrl in chapterIdsByUrl }
            // A backup of a library that still had duplicate chapters carries a history entry for
            // each copy; they are one chapter now, read as late as any copy and for as long as all
            .groupBy { chapterIdsByUrl.getValue(it.chapterUrl) }
            .map { (chapterId, copies) ->
                val readAt = copies.mapNotNull { it.readAt }.maxOrNull()
                val readDuration = copies.sumOf { it.readDuration }
                val dbHistory = dbHistoryByChapterId[chapterId]
                    // New history entry
                    ?: return@map Triple(chapterId, readAt, readDuration)

                // Update history entry
                Triple(
                    chapterId,
                    listOfNotNull(readAt, dbHistory.read_at).maxOrNull(),
                    max(readDuration, dbHistory.read_duration) - dbHistory.read_duration,
                )
            }

        toUpdate.forEach { (chapterId, readAt, readDuration) ->
            database.historyQueries.upsertDirect(
                mangaId = manga.id,
                chapterId = chapterId,
                readAt = readAt,
                readDuration = readDuration,
            )
        }
    }

    private suspend fun restoreTracking(manga: Manga, restoredTracks: List<Track>, isNewManga: Boolean) {
        val dbTrackByTrackerId = if (isNewManga) {
            emptyMap()
        } else {
            database.manga_trackQueries
                .getTracksByMangaId(manga.id)
                .awaitAsList()
                .associateBy { it.tracker_id }
        }

        restoredTracks.forEach { track ->
            val dbTrack = dbTrackByTrackerId[track.trackerId]
            if (dbTrack == null) {
                database.manga_trackQueries.upsert(
                    mangaId = manga.id,
                    trackerId = track.trackerId,
                    remoteId = track.remoteId,
                    remoteUrl = track.remoteUrl,
                    libraryId = track.libraryId,
                    title = track.title,
                    lastChapterRead = track.lastChapterRead,
                    totalChapters = track.totalChapters,
                    status = track.status,
                    score = track.score,
                    startDate = track.startDate,
                    finishDate = track.finishDate,
                    private = track.private,
                )
            } else if (track.lastChapterRead > dbTrack.last_chapter_read) {
                database.manga_trackQueries.update(
                    mangaId = dbTrack.manga_id,
                    trackerId = dbTrack.tracker_id,
                    remoteId = dbTrack.remote_id,
                    libraryId = dbTrack.library_id,
                    title = dbTrack.title,
                    lastChapterRead = track.lastChapterRead,
                    totalChapters = dbTrack.total_chapters,
                    status = dbTrack.status,
                    score = dbTrack.score,
                    remoteUrl = dbTrack.remote_url,
                    startDate = dbTrack.start_date,
                    finishDate = dbTrack.finish_date,
                    `private` = dbTrack.private_,
                    id = dbTrack.id,
                )
            }
        }
    }

    private suspend fun restoreExcludedScanlators(
        manga: Manga,
        excludedScanlators: List<String>,
        isNewManga: Boolean,
        needList: Boolean,
    ): Set<String> {
        excludedScanlators.forEach { database.excluded_scanlatorQueries.insert(manga.id, it) }
        if (!needList) return emptySet()
        val existing = if (isNewManga) {
            emptyList()
        } else {
            database.excluded_scanlatorQueries
                .getExcludedScanlatorsByMangaId(manga.id)
                .awaitAsList()
        }
        if (existing.isEmpty() && excludedScanlators.isEmpty()) return emptySet()
        return HashSet<String>(existing.size + excludedScanlators.size).apply {
            addAll(existing)
            addAll(excludedScanlators)
        }
    }
}
