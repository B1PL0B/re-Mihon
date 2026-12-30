package tachiyomi.domain.release.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.release.model.Release
import tachiyomi.domain.release.service.ReleaseService

@Inject
class GetApplicationRelease(
    private val service: ReleaseService,
) {
    suspend fun await(arguments: Arguments): Result {
        val release = service.latest(arguments) ?: return Result.NoNewUpdate

        // Check if latest version is different from current version
        val isNewVersion = isNewVersion(
            arguments.isNightly,
            arguments.commitCount,
            arguments.versionName,
            release.version,
        )
        return when {
            isNewVersion -> Result.NewUpdate(release)
            else -> Result.NoNewUpdate
        }
    }

    private fun isNewVersion(
        isNightly: Boolean,
        commitCount: Int,
        versionName: String,
        versionTag: String,
    ): Boolean {
        return if (isNightly) {
            // Nightly builds: based on releases tagged as something like "r1234"
            val newBuild = versionTag.replace("[^\\d]".toRegex(), "").toIntOrNull() ?: return false
            newBuild > commitCount
        } else {
            // Strip prerelease suffixes (e.g. "v1.0.0-beta.2" -> "1.0.0") so prereleases never beat stable
            val cleanNew = versionTag.trim().removePrefix("v").substringBefore('-').substringBefore('+')
            val cleanOld = versionName.trim().removePrefix("v").substringBefore('-').substringBefore('+')

            val newSemVer = cleanNew.split(".").map { it.toIntOrNull() ?: return false }
            val oldSemVer = cleanOld.split(".").map { it.toIntOrNull() ?: return false }
            if (newSemVer.isEmpty() || oldSemVer.isEmpty()) return false

            val maxLen = maxOf(newSemVer.size, oldSemVer.size)
            for (index in 0 until maxLen) {
                val newPart = newSemVer.getOrElse(index) { 0 }
                val oldPart = oldSemVer.getOrElse(index) { 0 }
                if (newPart > oldPart) return true
                if (newPart < oldPart) return false
            }

            false
        }
    }

    data class Arguments(
        val isFoss: Boolean,
        val isNightly: Boolean,
        val commitCount: Int,
        val versionName: String,
        val repository: String,
        val forceCheck: Boolean = false,
    )

    sealed interface Result {
        data class NewUpdate(val release: Release) : Result
        data object NoNewUpdate : Result
        data object OsTooOld : Result
    }
}
