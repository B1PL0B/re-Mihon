package eu.kanade.tachiyomi.data.backup

import android.content.Context
import android.net.Uri
import dev.zacsweers.metro.Inject
import eu.kanade.tachiyomi.data.backup.models.BackupTracking
import eu.kanade.tachiyomi.data.track.TrackerManager
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import tachiyomi.domain.source.service.SourceManager
import java.io.InputStream

@Inject
class BackupFileValidator(
    private val context: Context,
    private val sourceManager: SourceManager,
    private val trackerManager: TrackerManager,
    private val backupDecoder: BackupDecoder,
) {

    /**
     * Checks for critical backup file data.
     *
     * @return List of missing sources or missing trackers.
     */
    suspend fun validate(uri: Uri): Results {
        verifyGzipHeader(uri)

        val trackerIds = mutableSetOf<Int>()
        val backup = try {
            backupDecoder.decodeMetadata(uri, TrackedManga.serializer()) { manga ->
                manga.tracking.mapTo(trackerIds) { it.syncId }
            }.backup
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException("This backup file is corrupted or incomplete.", e)
        }

        val sources = backup.backupSources.associate { it.sourceId to it.name }
        val missingSources = sources
            .filterKeys { sourceManager.get(it) == null }
            .map { (id, name) ->
                // Some backups store the id as the name, and sources without a stub were backed up with no name
                if (name.isBlank() || name.toLongOrNull() != null) {
                    sourceManager.getOrStub(id).toString()
                } else {
                    name
                }
            }
            .distinct()
            .sorted()

        val missingTrackers = trackerIds
            .mapNotNull { trackerManager.get(it.toLong()) }
            .filter { !it.isLoggedIn }
            .map { it.name }
            .sorted()

        return Results(missingSources, missingTrackers)
    }

    private fun verifyGzipHeader(uri: Uri) {
        val stream = try {
            context.contentResolver.openInputStream(uri)
        } catch (e: Exception) {
            throw IllegalStateException("Unable to open the selected backup file.", e)
        } ?: throw IllegalStateException("Unable to open the selected backup file.")

        stream.use { input ->
            val header = readHeaderBytes(input, 2)
            if (header == null) {
                throw IllegalStateException("This backup file is empty (0 bytes).")
            }
            val isGzip = header[0] == GZIP_MAGIC_BYTE_0 && header[1] == GZIP_MAGIC_BYTE_1
            if (!isGzip) {
                throw IllegalStateException("This file is not a valid Mihon/re:Mihon backup (.tachibk).")
            }
        }
    }

    data class Results(
        val missingSources: List<String>,
        val missingTrackers: List<String>,
    )

    // Only the field validation reads, so decoding skips the rest of each entry
    @Serializable
    private class TrackedManga(
        @ProtoNumber(18) val tracking: List<BackupTracking> = emptyList(),
    )

    companion object {
        private const val GZIP_MAGIC_BYTE_0: Byte = 0x1F
        private const val GZIP_MAGIC_BYTE_1: Byte = 0x8B.toByte()

        private fun readHeaderBytes(input: InputStream, count: Int): ByteArray? {
            val header = ByteArray(count)
            var total = 0
            while (total < count) {
                val read = input.read(header, total, count - total)
                if (read == -1) return null
                total += read
            }
            return header
        }

        fun isValidGzipBackup(context: Context, uri: Uri): Boolean {
            return try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val header = readHeaderBytes(input, 2) ?: return@use false
                    header[0] == GZIP_MAGIC_BYTE_0 && header[1] == GZIP_MAGIC_BYTE_1
                } ?: false
            } catch (_: Exception) {
                false
            }
        }
    }
}
