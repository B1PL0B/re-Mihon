package eu.kanade.presentation.more.settings.screen.data

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hippo.unifile.UniFile
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import eu.kanade.tachiyomi.data.download.DownloadCache
import eu.kanade.tachiyomi.data.download.DownloadManager
import eu.kanade.tachiyomi.data.download.DownloadProvider
import eu.kanade.tachiyomi.source.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import logcat.LogPriority
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.category.interactor.GetCategories
import tachiyomi.domain.category.model.Category
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.source.service.SourceManager
import tachiyomi.domain.storage.service.StorageManager
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class StorageViewModel(
    private val storageManager: StorageManager,
    private val downloadProvider: DownloadProvider,
    private val downloadManager: DownloadManager,
    private val downloadCache: DownloadCache,
    private val getLibraryManga: GetLibraryManga,
    private val getCategories: GetCategories,
    private val sourceManager: SourceManager,
) : ViewModel() {

    val state: StateFlow<State>
        field = MutableStateFlow(State())

    private var scanJob: Job? = null

    init {
        scan()
    }

    fun scan() {
        scanJob?.cancel()
        scanJob = viewModelScope.launch(Dispatchers.IO) {
            state.update {
                it.copy(
                    isScanning = true,
                    scannedCount = 0,
                    totalCount = 0,
                    entries = emptyList(),
                    totalBytes = 0L,
                )
            }

            try {
                val downloadsDir = storageManager.getDownloadsDirectory()
                if (downloadsDir == null) {
                    state.update { it.copy(isScanning = false, hasDownloadsDir = false) }
                    return@launch
                }

                val categories = getCategories.await()
                val libraryMangaList = getLibraryManga.await()
                val libraryByDir = HashMap<Pair<String, String>, Pair<LibraryEntryMeta, Source>>(libraryMangaList.size)
                for (libraryManga in libraryMangaList) {
                    val source = sourceManager.getOrStub(libraryManga.manga.source)
                    val key = downloadProvider.getSourceDirName(source) to
                        downloadProvider.getMangaDirName(libraryManga.manga.title)
                    libraryByDir[key] = LibraryEntryMeta(
                        manga = libraryManga.manga,
                        categoryIds = libraryManga.categories,
                    ) to source
                }

                // Single-pass enumeration of <downloads>/<source>/<manga>
                val mangaDirs = ArrayList<Triple<String, UniFile, Pair<LibraryEntryMeta, Source>?>>()
                for (sourceDir in downloadsDir.listFiles().orEmpty()) {
                    if (!sourceDir.isDirectory) continue
                    val sourceDirName = sourceDir.name ?: continue
                    for (mangaDir in sourceDir.listFiles().orEmpty()) {
                        if (!mangaDir.isDirectory) continue
                        val mangaDirName = mangaDir.name ?: continue
                        val matched = libraryByDir[sourceDirName to mangaDirName]
                        mangaDirs.add(Triple(sourceDirName, mangaDir, matched))
                    }
                }

                val totalDirs = mangaDirs.size
                state.update {
                    it.copy(
                        hasDownloadsDir = true,
                        categories = categories,
                        totalCount = totalDirs,
                    )
                }

                if (totalDirs == 0) {
                    state.update { it.copy(isScanning = false) }
                    return@launch
                }

                val semaphore = Semaphore(MAX_CONCURRENT_SCANS)
                val progress = AtomicInteger(0)

                val scannedEntries = coroutineScope {
                    mangaDirs.map { (sourceDirName, mangaDir, matched) ->
                        async {
                            semaphore.withPermit {
                                val (sizeBytes, chapterCount) = measureDirectory(mangaDir)
                                val done = progress.incrementAndGet()
                                if (done % 10 == 0 || done == totalDirs) {
                                    state.update { s -> s.copy(scannedCount = done) }
                                }
                                if (sizeBytes <= 0L && chapterCount == 0) {
                                    null
                                } else {
                                    val meta = matched?.first
                                    val source = matched?.second
                                    StorageEntry(
                                        id = matched?.first?.manga?.id?.toString()
                                            ?: "$sourceDirName/${mangaDir.name.orEmpty()}",
                                        title = meta?.manga?.title ?: mangaDir.name.orEmpty(),
                                        sourceName = source?.name ?: sourceDirName,
                                        manga = meta?.manga,
                                        source = source,
                                        directory = mangaDir,
                                        categoryIds = meta?.categoryIds.orEmpty(),
                                        chapterCount = chapterCount,
                                        sizeBytes = sizeBytes,
                                        isInLibrary = meta != null,
                                    )
                                }
                            }
                        }
                    }.awaitAll().filterNotNull()
                }

                state.update {
                    it.copy(
                        isScanning = false,
                        scannedCount = totalDirs,
                        entries = scannedEntries,
                        totalBytes = scannedEntries.sumOf { e -> e.sizeBytes },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Failed to scan download storage" }
                state.update { it.copy(isScanning = false) }
            }
        }
    }

    fun selectCategory(categoryFilter: CategoryFilter) {
        state.update { it.copy(selectedCategory = categoryFilter) }
    }

    fun setSortMode(sortMode: SortMode) {
        state.update { it.copy(sortMode = sortMode) }
    }

    fun deleteEntry(entry: StorageEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (entry.manga != null && entry.source != null) {
                    downloadManager.deleteManga(entry.manga, entry.source)
                } else {
                    entry.directory.delete()
                    downloadCache.invalidateCache()
                }
                state.update { current ->
                    val remaining = current.entries.filterNot { it.id == entry.id }
                    current.copy(
                        entries = remaining,
                        totalBytes = remaining.sumOf { it.sizeBytes },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.ERROR, e) { "Failed to delete downloads for ${entry.title}" }
            }
        }
    }

    fun deleteEntriesInCurrentCategory() {
        val toDelete = state.value.filteredEntries
        if (toDelete.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            state.update { it.copy(isDeleting = true) }
            try {
                val deletedIds = HashSet<String>(toDelete.size)
                var invalidatedNeeded = false
                for (entry in toDelete) {
                    try {
                        if (entry.manga != null && entry.source != null) {
                            downloadManager.deleteManga(entry.manga, entry.source)
                        } else {
                            entry.directory.delete()
                            invalidatedNeeded = true
                        }
                        deletedIds.add(entry.id)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        logcat(LogPriority.ERROR, e) { "Failed to delete downloads for ${entry.title}" }
                    }
                }
                if (invalidatedNeeded) {
                    downloadCache.invalidateCache()
                }
                state.update { current ->
                    val remaining = current.entries.filterNot { it.id in deletedIds }
                    current.copy(
                        isDeleting = false,
                        entries = remaining,
                        totalBytes = remaining.sumOf { it.sizeBytes },
                    )
                }
            } finally {
                state.update { it.copy(isDeleting = false) }
            }
        }
    }

    private suspend fun measureDirectory(dir: UniFile): Pair<Long, Int> = withContext(Dispatchers.IO) {
        val uri = dir.uri
        if (uri.scheme == "file") {
            val path = uri.path
            if (path != null) {
                val javaDir = File(path)
                if (javaDir.isDirectory) {
                    var bytes = 0L
                    var chapters = 0
                    val children = javaDir.listFiles() ?: return@withContext 0L to 0
                    for (child in children) {
                        if (child.name.startsWith('.')) continue
                        chapters++
                        bytes += if (child.isFile) {
                            child.length()
                        } else {
                            child.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                        }
                    }
                    return@withContext bytes to chapters
                }
            }
        }

        // SAF / UniFile fallback
        var bytes = 0L
        var chapters = 0
        for (child in dir.listFiles().orEmpty()) {
            if (child.name.orEmpty().startsWith('.')) continue
            chapters++
            bytes += calculateUniFileSize(child)
        }
        bytes to chapters
    }

    private fun calculateUniFileSize(file: UniFile): Long {
        if (!file.isDirectory) return file.length().coerceAtLeast(0L)
        var total = 0L
        for (child in file.listFiles().orEmpty()) {
            total += calculateUniFileSize(child)
        }
        return total
    }

    private data class LibraryEntryMeta(
        val manga: Manga,
        val categoryIds: List<Long>,
    )

    @Immutable
    data class StorageEntry(
        val id: String,
        val title: String,
        val sourceName: String,
        val manga: Manga?,
        val source: Source?,
        val directory: UniFile,
        val categoryIds: List<Long>,
        val chapterCount: Int,
        val sizeBytes: Long,
        val isInLibrary: Boolean,
    )

    sealed interface CategoryFilter {
        data object All : CategoryFilter
        data object Default : CategoryFilter
        data object NotInLibrary : CategoryFilter
        data class User(val categoryId: Long, val name: String) : CategoryFilter
    }

    enum class SortMode {
        SizeDesc,
        SizeAsc,
        Name,
    }

    @Immutable
    data class State(
        val isScanning: Boolean = true,
        val isDeleting: Boolean = false,
        val hasDownloadsDir: Boolean = true,
        val scannedCount: Int = 0,
        val totalCount: Int = 0,
        val categories: List<Category> = emptyList(),
        val entries: List<StorageEntry> = emptyList(),
        val totalBytes: Long = 0L,
        val selectedCategory: CategoryFilter = CategoryFilter.All,
        val sortMode: SortMode = SortMode.SizeDesc,
    ) {
        val filteredEntries: List<StorageEntry>
            get() {
                val filtered = when (val filter = selectedCategory) {
                    CategoryFilter.All -> entries
                    CategoryFilter.Default -> entries.filter { it.isInLibrary && it.categoryIds.isEmpty() }
                    CategoryFilter.NotInLibrary -> entries.filter { !it.isInLibrary }
                    is CategoryFilter.User -> entries.filter { it.isInLibrary && filter.categoryId in it.categoryIds }
                }
                return when (sortMode) {
                    SortMode.SizeDesc -> filtered.sortedByDescending { it.sizeBytes }
                    SortMode.SizeAsc -> filtered.sortedBy { it.sizeBytes }
                    SortMode.Name -> filtered.sortedBy { it.title.lowercase() }
                }
            }

        fun sizeFor(filter: CategoryFilter): Long = when (filter) {
            CategoryFilter.All -> totalBytes
            CategoryFilter.Default -> entries.filter {
                it.isInLibrary && it.categoryIds.isEmpty()
            }.sumOf { it.sizeBytes }
            CategoryFilter.NotInLibrary -> entries.filter { !it.isInLibrary }.sumOf { it.sizeBytes }
            is CategoryFilter.User -> entries.filter { it.isInLibrary && filter.categoryId in it.categoryIds }
                .sumOf { it.sizeBytes }
        }

        val hasNotInLibrary: Boolean
            get() = entries.any { !it.isInLibrary }

        val hasDefault: Boolean
            get() = entries.any { it.isInLibrary && it.categoryIds.isEmpty() }
    }

    companion object {
        private const val MAX_CONCURRENT_SCANS = 4
    }
}
