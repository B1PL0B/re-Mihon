package eu.kanade.tachiyomi.data.backup.restore.restorers

import dev.zacsweers.metro.Inject
import eu.kanade.tachiyomi.data.backup.models.BackupCategory
import eu.kanade.tachiyomi.data.backup.models.BackupManga
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import tachiyomi.domain.backup.model.RestoredHistory
import tachiyomi.domain.backup.model.RestoredManga
import tachiyomi.domain.backup.repository.RestoreRepository
import tachiyomi.domain.category.interactor.GetCategories
import tachiyomi.domain.manga.interactor.FetchInterval
import kotlin.time.Clock

@Inject
class MangaRestorer(
    private val restoreRepository: RestoreRepository,
    private val getCategories: GetCategories,
    private val fetchInterval: FetchInterval,
) {

    private val timeZone = TimeZone.currentSystemDefault()
    private val now = Clock.System.now().toLocalDateTime(timeZone)
    private val currentFetchWindow = fetchInterval.getWindow(now.date, timeZone)

    /**
     * Precomputes category lookup maps once for a restore run so batches don't re-query the DB.
     */
    suspend fun prepareCategoryLookup(backupCategories: List<BackupCategory>): CategoryLookup {
        val dbCategoriesByName = getCategories.await().associateBy { it.name }
        val backupCategoriesByOrder = backupCategories.associateBy { it.order }
        return CategoryLookup(
            dbCategoriesByName = dbCategoriesByName.mapValues { it.value.id },
            backupCategoriesByOrder = backupCategoriesByOrder.mapValues { it.value.name },
        )
    }

    /**
     * Restores [backupMangas] all together, so either every one of them is restored or none is.
     */
    suspend fun restore(
        backupMangas: List<BackupManga>,
        backupCategories: List<BackupCategory>,
    ) {
        restore(backupMangas, prepareCategoryLookup(backupCategories))
    }

    /**
     * Restores [backupMangas] all together using a precomputed [categoryLookup].
     */
    suspend fun restore(
        backupMangas: List<BackupManga>,
        categoryLookup: CategoryLookup,
    ) {
        val entries = backupMangas.map { backupManga ->
            RestoredManga(
                manga = backupManga.getMangaImpl(),
                chapters = backupManga.chapters.map { it.toChapterImpl() },
                categoryIds = backupManga.categories.mapNotNull { backupCategoryOrder ->
                    categoryLookup.backupCategoriesByOrder[backupCategoryOrder]?.let { name ->
                        categoryLookup.dbCategoriesByName[name]
                    }
                },
                history = backupManga.history.map {
                    val history = it.getHistoryImpl()
                    RestoredHistory(it.url, history.readAt, history.readDuration)
                },
                tracks = backupManga.tracking.map { it.getTrackImpl() },
                excludedScanlators = backupManga.excludedScanlators,
            )
        }

        restoreRepository.restoreManga(entries) { manga, effectiveChapters ->
            fetchInterval.withFetchInterval(
                manga = manga,
                dateTime = now,
                timeZone = timeZone,
                window = currentFetchWindow,
                chapters = effectiveChapters,
            ).apply {
                // A next update still ahead was worked out with the chapters the backup came from
                manga.nextUpdate
                    ?.takeIf { it >= currentFetchWindow.start }
                    ?.let { nextUpdate = it }
            }
        }
    }

    class CategoryLookup(
        val dbCategoriesByName: Map<String, Long>,
        val backupCategoriesByOrder: Map<Long, String>,
    )
}
