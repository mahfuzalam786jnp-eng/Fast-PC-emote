package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.Emote
import com.example.ui.EmoteFeedPayload
import com.example.ui.components.EmoteStagePlayer
import com.example.ui.components.EmoteThumbnailArtwork
import com.example.ui.components.MiniStatusChip
import com.example.ui.components.RarityBadge
import com.example.ui.components.TacticalEmptyState
import com.example.ui.components.shareEmoteIntent
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EmoteSelectionScreen(
    payload: EmoteFeedPayload,
    selectedEmoteId: String,
    selectedCategory: String,
    searchQuery: String,
    isPlaying: Boolean,
    isLooping: Boolean,
    playbackSpeed: Float,
    matchesCategory: (Emote, String) -> Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectEmote: (Emote) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleFavorite: (Emote, Boolean) -> Unit,
    onOpenFullscreen: () -> Unit
) {
    val context = LocalContext.current

    val filteredEmotes = remember(payload.emotes, selectedCategory, searchQuery) {
        payload.emotes.filter { emote ->
            val catOk = matchesCategory(emote, selectedCategory)
            val q = searchQuery.trim()
            val queryOk = q.isEmpty() ||
                emote.name.contains(q, ignoreCase = true) ||
                emote.category.contains(q, ignoreCase = true) ||
                emote.rarity.contains(q, ignoreCase = true)
            catOk && queryOk
        }
    }

    val activeEmote = remember(payload.emotes, filteredEmotes, selectedEmoteId) {
        payload.emotes.firstOrNull { it.id == selectedEmoteId }
            ?: filteredEmotes.firstOrNull()
            ?: payload.emotes.firstOrNull()
    }

    val recentEmoteItems = remember(payload.recentlyViewed, payload.emotes) {
        val byId = payload.emotes.associateBy { it.id }
        payload.recentlyViewed.mapNotNull { recent -> byId[recent.emoteId] }.take(8)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val isWidePcLayout = maxWidth >= 700.dp

        if (isWidePcLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left: Emote Selection Grid & Filters (PC Armory Menu)
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EmoteSelectionControls(
                        categories = payload.allCategoryNames,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        recentEmotes = recentEmoteItems,
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectCategory = onSelectCategory,
                        onSelectEmote = onSelectEmote
                    )
                    EmoteSelectionGrid(
                        emotes = filteredEmotes,
                        selectedEmoteId = activeEmote?.id.orEmpty(),
                        columns = 3,
                        onSelectEmote = onSelectEmote,
                        onResetFilters = {
                            onSearchQueryChange("")
                            onSelectCategory("All")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Right: Live Preview Stage Panel
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (activeEmote != null) {
                        EmoteStagePlayer(
                            emote = activeEmote,
                            isPlaying = isPlaying,
                            isLooping = isLooping,
                            playbackSpeed = playbackSpeed,
                            isFavorite = activeEmote.id in payload.favoriteIds,
                            onTogglePlayPause = onTogglePlayPause,
                            onToggleLoop = onToggleLoop,
                            onCycleSpeed = onCycleSpeed,
                            onToggleFavorite = {
                                onToggleFavorite(activeEmote, activeEmote.id in payload.favoriteIds)
                            },
                            onShareEmote = { shareEmoteIntent(context, activeEmote) },
                            onOpenFullscreen = onOpenFullscreen,
                            stageHeight = 380.dp
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeEmote != null) {
                    EmoteStagePlayer(
                        emote = activeEmote,
                        isPlaying = isPlaying,
                        isLooping = isLooping,
                        playbackSpeed = playbackSpeed,
                        isFavorite = activeEmote.id in payload.favoriteIds,
                        onTogglePlayPause = onTogglePlayPause,
                        onToggleLoop = onToggleLoop,
                        onCycleSpeed = onCycleSpeed,
                        onToggleFavorite = {
                            onToggleFavorite(activeEmote, activeEmote.id in payload.favoriteIds)
                        },
                        onShareEmote = { shareEmoteIntent(context, activeEmote) },
                        onOpenFullscreen = onOpenFullscreen,
                        stageHeight = 225.dp
                    )
                }

                EmoteSelectionControls(
                    categories = payload.allCategoryNames,
                    selectedCategory = selectedCategory,
                    searchQuery = searchQuery,
                    recentEmotes = recentEmoteItems,
                    onSearchQueryChange = onSearchQueryChange,
                    onSelectCategory = onSelectCategory,
                    onSelectEmote = onSelectEmote
                )

                EmoteSelectionGrid(
                    emotes = filteredEmotes,
                    selectedEmoteId = activeEmote?.id.orEmpty(),
                    columns = 3,
                    onSelectEmote = onSelectEmote,
                    onResetFilters = {
                        onSearchQueryChange("")
                        onSelectCategory("All")
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EmoteSelectionControls(
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    recentEmotes: List<Emote>,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectEmote: (Emote) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(stringResource(R.string.search_emotes_hint), color = TextMuted)
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = NeonGreen)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonGreen,
                unfocusedBorderColor = TacticalBorder,
                focusedContainerColor = SlatePanel,
                unfocusedContainerColor = SlatePanel,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("emotes_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                val selected = selectedCategory.equals(cat, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(cat) },
                    label = {
                        Text(cat.uppercase(), style = MaterialTheme.typography.labelSmall)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SlatePanel,
                        labelColor = TextSecondary,
                        selectedContainerColor = NeonGreen,
                        selectedLabelColor = ObsidianBlack
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = TacticalBorder,
                        selectedBorderColor = NeonGreen
                    )
                )
            }
        }

        if (recentEmotes.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "RECENT:",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(recentEmotes, key = { it.id }) { emote ->
                        Surface(
                            color = CharcoalSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onSelectEmote(emote) }
                        ) {
                            Text(
                                text = emote.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmoteSelectionGrid(
    emotes: List<Emote>,
    selectedEmoteId: String,
    columns: Int,
    onSelectEmote: (Emote) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (emotes.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TacticalEmptyState(
                title = stringResource(R.string.empty_emotes_title),
                subtitle = stringResource(R.string.empty_emotes_subtitle),
                actionLabel = "Reset Filters",
                onAction = onResetFilters
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(emotes, key = { it.id }) { emote ->
            val isSelected = emote.id == selectedEmoteId
            PcEmoteGridSlot(
                emote = emote,
                isSelected = isSelected,
                onClick = { onSelectEmote(emote) }
            )
        }
    }
}

@Composable
private fun PcEmoteGridSlot(
    emote: Emote,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val rarity = emote.rarityEnum()
    val animatedBorder by animateColorAsState(
        targetValue = if (isSelected) NeonGreen else rarity.accentColor.copy(alpha = 0.4f),
        label = "slot_border"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("pc_slot_${emote.id}"),
        color = if (isSelected) ElevatedCard else SlatePanel,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, animatedBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(ObsidianBlack)
            ) {
                EmoteThumbnailArtwork(
                    emote = emote,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f))
                            )
                        )
                )

                // PC-style glowing corner reticles on selected slot
                if (isSelected) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val len = 12.dp.toPx()
                        val stroke = 2.5.dp.toPx()
                        drawLine(NeonGreen, Offset(4f, 4f), Offset(4f + len, 4f), stroke)
                        drawLine(NeonGreen, Offset(4f, 4f), Offset(4f, 4f + len), stroke)
                        drawLine(NeonGreen, Offset(size.width - 4f, 4f), Offset(size.width - 4f - len, 4f), stroke)
                        drawLine(NeonGreen, Offset(size.width - 4f, 4f), Offset(size.width - 4f, 4f + len), stroke)
                        drawLine(GoldAccent, Offset(4f, size.height - 4f), Offset(4f + len, size.height - 4f), stroke)
                        drawLine(GoldAccent, Offset(4f, size.height - 4f), Offset(4f, size.height - 4f - len), stroke)
                        drawLine(GoldAccent, Offset(size.width - 4f, size.height - 4f), Offset(size.width - 4f - len, size.height - 4f), stroke)
                        drawLine(GoldAccent, Offset(size.width - 4f, size.height - 4f), Offset(size.width - 4f, size.height - 4f - len), stroke)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                ) {
                    RarityBadge(rarity = rarity)
                }

                if (emote.trendingFlag || emote.newFlag) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (emote.trendingFlag) MiniStatusChip("HOT", NeonGreen)
                        if (emote.newFlag) MiniStatusChip("NEW", GoldAccent)
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text(
                    text = emote.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) NeonGreen else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = emote.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FullscreenEmotePreviewDialog(
    emote: Emote,
    isPlaying: Boolean,
    isLooping: Boolean,
    playbackSpeed: Float,
    isFavorite: Boolean,
    onTogglePlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "FULLSCREEN STAGE",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldAccent
                        )
                        Text(
                            text = emote.name.uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SlatePanel)
                            .border(1.dp, TacticalBorder, RoundedCornerShape(8.dp))
                            .testTag("fullscreen_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close fullscreen",
                            tint = Color.White
                        )
                    }
                }

                EmoteStagePlayer(
                    emote = emote,
                    isPlaying = isPlaying,
                    isLooping = isLooping,
                    playbackSpeed = playbackSpeed,
                    isFavorite = isFavorite,
                    onTogglePlayPause = onTogglePlayPause,
                    onToggleLoop = onToggleLoop,
                    onCycleSpeed = onCycleSpeed,
                    onToggleFavorite = onToggleFavorite,
                    onShareEmote = { shareEmoteIntent(context, emote) },
                    onOpenFullscreen = null,
                    stageHeight = 460.dp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
