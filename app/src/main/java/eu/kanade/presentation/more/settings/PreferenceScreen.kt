package eu.kanade.presentation.more.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.more.settings.screen.SearchableSettings
import eu.kanade.presentation.more.settings.widget.PreferenceGroupHeader
import kotlinx.coroutines.delay
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.expressive.ExpressiveGroupGap
import tachiyomi.presentation.core.components.expressive.ExpressiveGroupItem
import kotlin.time.Duration.Companion.seconds

/**
 * Preference Screen composable styled with Material 3 Expressive grouped card stacks.
 */
@Composable
fun PreferenceScreen(
    items: List<Preference>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val state = rememberLazyListState()
    val highlightKey = SearchableSettings.highlightKey
    if (highlightKey != null) {
        LaunchedEffect(Unit) {
            val i = items.findHighlightedIndex(highlightKey)
            if (i >= 0) {
                delay(0.5.seconds)
                state.animateScrollToItem(i)
            }
            SearchableSettings.highlightKey = null
        }
    }

    ScrollbarLazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        items.fastForEachIndexed { i, preference ->
            when (preference) {
                is Preference.PreferenceGroup -> {
                    if (!preference.visible) return@fastForEachIndexed

                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                        ) {
                            PreferenceGroupHeader(title = preference.title)
                            Spacer(modifier = Modifier.height(4.dp))
                            Column(
                                verticalArrangement = Arrangement.spacedBy(ExpressiveGroupGap),
                            ) {
                                val visibleItems = preference.preferenceItems.filter { it.visible }
                                visibleItems.fastForEachIndexed { idx, preferenceItem ->
                                    ExpressiveGroupItem(
                                        index = idx,
                                        count = visibleItems.size,
                                    ) {
                                        PreferenceItem(
                                            item = preferenceItem,
                                            highlightKey = highlightKey,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        if (i < items.lastIndex) {
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }
                }

                is Preference.PreferenceItem<*, *> -> item {
                    ExpressiveGroupItem(
                        index = 0,
                        count = 1,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                    ) {
                        PreferenceItem(
                            item = preference,
                            highlightKey = highlightKey,
                        )
                    }
                }
            }
        }
    }
}

private fun List<Preference>.findHighlightedIndex(highlightKey: String): Int {
    return flatMap {
        if (it is Preference.PreferenceGroup) {
            buildList<String?> {
                add(null)
                addAll(it.preferenceItems.map { groupItem -> groupItem.title })
                add(null)
            }
        } else {
            listOf(it.title)
        }
    }.indexOfFirst { it == highlightKey }
}
