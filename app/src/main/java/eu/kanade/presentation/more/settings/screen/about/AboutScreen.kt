package eu.kanade.presentation.more.settings.screen.about

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.util.LocalBackPress
import eu.kanade.presentation.util.Screen
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.data.updater.GITHUB_REPO
import eu.kanade.tachiyomi.data.updater.RELEASE_URL
import eu.kanade.tachiyomi.ui.more.NewUpdateScreen
import eu.kanade.tachiyomi.util.lang.toDateTimestampString
import eu.kanade.tachiyomi.util.system.copyToClipboard
import eu.kanade.tachiyomi.util.system.isFossBuildType
import eu.kanade.tachiyomi.util.system.isNightlyBuildType
import eu.kanade.tachiyomi.util.system.toast
import eu.kanade.tachiyomi.util.system.updaterEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.automirroredrounded.OpenInNew
import mihon.icons.materialsymbols.rounded.BugReport
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.ContentCopy
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.Info
import mihon.icons.materialsymbols.rounded.Public
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Security
import mihon.icons.materialsymbols.rounded.Verified
import mihon.icons.materialsymbols.roundedfilled.CheckCircle
import mihon.icons.simpleicons.Github
import mihon.icons.simpleicons.SimpleIcons
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.release.interactor.GetApplicationRelease
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.expressive.ExpressiveChevron
import tachiyomi.presentation.core.components.expressive.ExpressiveCircleButton
import tachiyomi.presentation.core.components.expressive.ExpressiveGroupItem
import tachiyomi.presentation.core.components.expressive.ExpressiveHeader
import tachiyomi.presentation.core.components.expressive.ExpressiveIconAvatar
import tachiyomi.presentation.core.components.expressive.ExpressiveSectionColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.LocalExpressivePalette
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.util.Locale
import kotlin.time.Instant

object AboutScreen : Screen() {

    private sealed interface UpdateStatus {
        data object Idle : UpdateStatus
        data object Checking : UpdateStatus
        data object UpToDate : UpdateStatus
        data class Available(val version: String) : UpdateStatus
        data class Error(val message: String) : UpdateStatus
    }

    @Composable
    override fun Content() {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val uriHandler = LocalUriHandler.current
        val handleBack = LocalBackPress.current
        val navigator = LocalNavigator.currentOrThrow
        val palette = LocalExpressivePalette.current
        val crashLogUtil = remember { context.appGraph.crashLogUtil }
        val is24HourSystem = rememberIs24HourSystem()
        var updateStatus by remember { mutableStateOf<UpdateStatus>(UpdateStatus.Idle) }

        val iconBg = if (palette.isDark) palette.primaryAccent.copy(alpha = 0.16f) else palette.heroContainer
        val iconFg = if (palette.isDark) palette.primaryAccent else palette.onHeroContainer

        val copyDebugInfo = {
            val deviceInfo = crashLogUtil.getDebugInfo()
            context.copyToClipboard("Debug information", deviceInfo)
        }

        val repoUrl = "https://github.com/$GITHUB_REPO"
        val releasesUrl = "$repoUrl/releases"
        val issuesUrl = "$repoUrl/issues"
        val upstreamUrl = "https://github.com/mihonapp/mihon"

        Scaffold(
            containerColor = palette.bg,
            topBar = {
                ExpressiveHeader(
                    title = stringResource(MR.strings.pref_category_about),
                    applyStatusBarPadding = true,
                    backgroundColor = palette.bg,
                    leading = if (handleBack != null) {
                        {
                            ExpressiveCircleButton(
                                onClick = handleBack::invoke,
                                contentDescription = stringResource(MR.strings.action_bar_up_description),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.AutoMirroredRounded.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                )
            },
        ) { contentPadding ->
            ScrollbarLazyColumn(
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 4.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp,
                ),
            ) {
                item(key = "hero_card") {
                    AboutHeroCard(
                        versionLabel = "v${BuildConfig.VERSION_NAME}",
                        channelLabel = getChannelLabel(),
                        packageName = context.packageName,
                        onClickCopyDebug = copyDebugInfo,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                }

                item(key = "updates_group") {
                    val rowCount = 1 + (if (updaterEnabled) 1 else 0) + (if (!BuildConfig.DEBUG) 1 else 0)
                    var rowIndex = 0
                    ExpressiveSectionColumn(modifier = Modifier.padding(horizontal = 20.dp)) {
                        AboutActionRow(
                            index = rowIndex++,
                            count = rowCount,
                            title = stringResource(MR.strings.version),
                            subtitle = remember(is24HourSystem) { getVersionName(withBuildDate = true) },
                            icon = MaterialSymbols.Rounded.Info,
                            accent = iconBg,
                            iconTint = iconFg,
                            onClick = copyDebugInfo,
                            trailing = {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )

                        if (updaterEnabled) {
                            val statusSubtitle = when (val status = updateStatus) {
                                UpdateStatus.Idle -> "Check GitHub Releases ($GITHUB_REPO)"
                                UpdateStatus.Checking -> "Checking for updates..."
                                UpdateStatus.UpToDate -> "You're on the latest version"
                                is UpdateStatus.Available -> "Update available: ${status.version}"
                                is UpdateStatus.Error -> status.message
                            }
                            val subtitleColor = when (updateStatus) {
                                UpdateStatus.UpToDate -> palette.mint
                                is UpdateStatus.Available -> palette.primaryAccent
                                is UpdateStatus.Error -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            AboutActionRow(
                                index = rowIndex++,
                                count = rowCount,
                                title = stringResource(MR.strings.check_for_updates),
                                subtitle = statusSubtitle,
                                subtitleColor = subtitleColor,
                                icon = MaterialSymbols.Rounded.Refresh,
                                accent = iconBg,
                                iconTint = iconFg,
                                onClick = {
                                    if (updateStatus != UpdateStatus.Checking) {
                                        scope.launch {
                                            updateStatus = UpdateStatus.Checking
                                            checkVersion(
                                                context = context,
                                                onAvailableUpdate = { result ->
                                                    updateStatus = UpdateStatus.Available(result.release.version)
                                                    val updateScreen = NewUpdateScreen(
                                                        versionName = result.release.version,
                                                        changelogInfo = result.release.info,
                                                        releaseLink = result.release.releaseLink,
                                                        downloadLink = result.release.downloadLink,
                                                    )
                                                    navigator.push(updateScreen)
                                                },
                                                onNoUpdate = {
                                                    updateStatus = UpdateStatus.UpToDate
                                                },
                                                onError = { message ->
                                                    updateStatus = UpdateStatus.Error(message)
                                                },
                                            )
                                        }
                                    }
                                },
                                trailing = {
                                    when (updateStatus) {
                                        UpdateStatus.Checking -> {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.5.dp,
                                                color = palette.primaryAccent,
                                            )
                                        }
                                        UpdateStatus.UpToDate -> {
                                            Icon(
                                                imageVector = MaterialSymbols.RoundedFilled.CheckCircle,
                                                contentDescription = null,
                                                tint = palette.mint,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                        else -> {
                                            ExpressiveChevron()
                                        }
                                    }
                                },
                            )
                        }

                        if (!BuildConfig.DEBUG) {
                            AboutActionRow(
                                index = rowIndex,
                                count = rowCount,
                                title = stringResource(MR.strings.whats_new),
                                subtitle = "Release notes for v${BuildConfig.VERSION_NAME}",
                                icon = MaterialSymbols.Rounded.Verified,
                                accent = iconBg,
                                iconTint = iconFg,
                                onClick = { uriHandler.openUri(RELEASE_URL) },
                                trailing = {
                                    Icon(
                                        imageVector = MaterialSymbols.AutoMirroredRounded.OpenInNew,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                item(key = "legal_group") {
                    ExpressiveSectionColumn(modifier = Modifier.padding(horizontal = 20.dp)) {
                        AboutActionRow(
                            index = 0,
                            count = 3,
                            title = stringResource(MR.strings.licenses),
                            subtitle = "Libraries and open source notices",
                            icon = MaterialSymbols.Rounded.Code,
                            accent = iconBg,
                            iconTint = iconFg,
                            onClick = { navigator.push(OpenSourceLicensesScreen()) },
                        )
                        AboutActionRow(
                            index = 1,
                            count = 3,
                            title = "Upstream Mihon",
                            subtitle = "Based on mihonapp/mihon v0.21.0",
                            icon = MaterialSymbols.Rounded.Public,
                            accent = iconBg,
                            iconTint = iconFg,
                            onClick = { uriHandler.openUri(upstreamUrl) },
                            trailing = {
                                Icon(
                                    imageVector = MaterialSymbols.AutoMirroredRounded.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                        AboutActionRow(
                            index = 2,
                            count = 3,
                            title = stringResource(MR.strings.privacy_policy),
                            subtitle = "mihon.app/privacy",
                            icon = MaterialSymbols.Rounded.Security,
                            accent = iconBg,
                            iconTint = iconFg,
                            onClick = { uriHandler.openUri("https://mihon.app/privacy/") },
                            trailing = {
                                Icon(
                                    imageVector = MaterialSymbols.AutoMirroredRounded.OpenInNew,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }

                item(key = "links_card") {
                    AboutLinksCard(
                        repoUrl = repoUrl,
                        releasesUrl = releasesUrl,
                        issuesUrl = issuesUrl,
                        websiteUrl = "https://mihon.app",
                        onOpenUrl = { uriHandler.openUri(it) },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }

    /**
     * Checks version and reports the outcome cleanly to both toast and inline card subtitle.
     */
    private suspend fun checkVersion(
        context: Context,
        onAvailableUpdate: (GetApplicationRelease.Result.NewUpdate) -> Unit,
        onNoUpdate: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val updateChecker = context.appGraph.updateChecker
        withContext(Dispatchers.Main) {
            try {
                when (val result = updateChecker.checkForUpdate(forceCheck = true)) {
                    is GetApplicationRelease.Result.NewUpdate -> {
                        onAvailableUpdate(result)
                    }
                    is GetApplicationRelease.Result.NoNewUpdate -> {
                        onNoUpdate()
                        context.toast(MR.strings.update_check_no_new_updates)
                    }
                    is GetApplicationRelease.Result.OsTooOld -> {
                        onError("Android version not supported")
                        context.toast(MR.strings.update_check_eol)
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val friendly = e.message?.takeIf { it.isNotBlank() }
                    ?: "Couldn't check for updates. Please try again."
                onError(friendly)
                context.toast(friendly)
                logcat(LogPriority.ERROR, e)
            }
        }
    }

    private fun getChannelLabel(): String = when {
        BuildConfig.DEBUG -> "Debug"
        isNightlyBuildType -> "Nightly"
        isFossBuildType -> "FOSS"
        else -> "Stable"
    }

    fun getVersionName(withBuildDate: Boolean): String {
        return when {
            BuildConfig.DEBUG -> {
                "Debug ${BuildConfig.COMMIT_SHA}".let {
                    if (withBuildDate) {
                        "$it (${getFormattedBuildTime()})"
                    } else {
                        it
                    }
                }
            }
            isNightlyBuildType -> {
                "Nightly r${BuildConfig.COMMIT_COUNT}".let {
                    if (withBuildDate) {
                        "$it (${BuildConfig.COMMIT_SHA}, ${getFormattedBuildTime()})"
                    } else {
                        "$it (${BuildConfig.COMMIT_SHA})"
                    }
                }
            }
            else -> {
                val channel = if (isFossBuildType) "FOSS" else "Stable"
                "$channel v${BuildConfig.VERSION_NAME}".let {
                    if (withBuildDate) {
                        "$it (${getFormattedBuildTime()})"
                    } else {
                        it
                    }
                }
            }
        }
    }

    internal fun getFormattedBuildTime(): String {
        return try {
            val context = Injekt.get<Context>()
            val uiPreferences = context.appGraph.uiPreferences
            Instant.parse(BuildConfig.BUILD_TIME)
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .toDateTimestampString(
                    UiPreferences.dateTimeFormat(
                        uiPreferences.dateFormat.get(),
                        uiPreferences.timeFormat.get(),
                        Locale.getDefault(),
                        DateFormat.is24HourFormat(context),
                    ),
                )
        } catch (_: Exception) {
            BuildConfig.BUILD_TIME
        }
    }
}

@Composable
private fun AboutHeroCard(
    versionLabel: String,
    channelLabel: String,
    packageName: String,
    onClickCopyDebug: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val glowPrimary = palette.primaryAccent.copy(alpha = if (palette.isDark) 0.16f else 0.14f)
    val glowSecondary = palette.lavender.copy(alpha = if (palette.isDark) 0.12f else 0.10f)
    val borderColor = if (palette.isDark) {
        palette.primaryAccent.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClickCopyDebug),
        shape = RoundedCornerShape(28.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowPrimary, Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.1f),
                            radius = size.maxDimension * 0.85f,
                        ),
                        radius = size.maxDimension * 0.85f,
                        center = Offset(size.width * 0.2f, size.height * 0.1f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowSecondary, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.85f),
                            radius = size.maxDimension * 0.7f,
                        ),
                        radius = size.maxDimension * 0.7f,
                        center = Offset(size.width * 0.85f, size.height * 0.85f),
                    )
                }
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(palette.primaryAccent.copy(alpha = if (palette.isDark) 0.18f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mihon),
                    contentDescription = null,
                    tint = if (palette.isDark) palette.primaryAccent else palette.onAccent,
                    modifier = Modifier.size(40.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "re:Mihon",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Refined, expressive & fast",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AboutPillBadge(
                    label = versionLabel,
                    containerColor = palette.primaryAccent,
                    contentColor = palette.onPrimaryAccent,
                )
                AboutPillBadge(
                    label = channelLabel,
                    containerColor = palette.iconButton,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
                AboutPillBadge(
                    label = packageName,
                    containerColor = palette.iconButton,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Based on Mihon v0.21.0 · Tap to copy debug info",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AboutPillBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AboutActionRow(
    index: Int,
    count: Int,
    title: String,
    subtitle: String?,
    icon: ImageVector,
    accent: Color,
    iconTint: Color,
    onClick: () -> Unit,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailing: @Composable () -> Unit = { ExpressiveChevron() },
) {
    ExpressiveGroupItem(
        index = index,
        count = count,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ExpressiveIconAvatar(color = accent, contentColor = iconTint, size = 42.dp) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            trailing()
        }
    }
}

@Composable
private fun AboutLinksCard(
    repoUrl: String,
    releasesUrl: String,
    issuesUrl: String,
    websiteUrl: String,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable { onOpenUrl(repoUrl) },
                shape = CircleShape,
                color = palette.primaryAccent,
                contentColor = palette.onPrimaryAccent,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = SimpleIcons.Github,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "GitHub · $GITHUB_REPO",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AboutLinkChip(
                    label = "Releases",
                    icon = MaterialSymbols.Rounded.Download,
                    onClick = { onOpenUrl(releasesUrl) },
                    modifier = Modifier.weight(1f),
                )
                AboutLinkChip(
                    label = "Issues",
                    icon = MaterialSymbols.Rounded.BugReport,
                    onClick = { onOpenUrl(issuesUrl) },
                    modifier = Modifier.weight(1f),
                )
                AboutLinkChip(
                    label = "Mihon",
                    icon = MaterialSymbols.Rounded.Public,
                    onClick = { onOpenUrl(websiteUrl) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AboutLinkChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = palette.iconButton,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
