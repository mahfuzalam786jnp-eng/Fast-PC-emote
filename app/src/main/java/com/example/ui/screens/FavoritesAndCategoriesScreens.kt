package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Emote
import com.example.ui.EmoteFeedPayload
import com.example.ui.components.EmoteThumbnailArtwork
import com.example.ui.components.RarityBadge
import com.example.ui.components.TacticalEmptyState
import com.example.ui.components.shareEmoteIntent
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityRare
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FavoritesScreen(
    payload: EmoteFeedPayload,
    onOpenEmoteInStage: (Emote) -> Unit,
    onRemoveFavorite: (Emote) -> Unit,
    onExploreEmotes: () -> Unit
) {
    val context = LocalContext.current
    val favoriteEmotes = remember(payload.favorites, payload.emotes) {
        val byId = payload.emotes.associateBy { it.id }
        payload.favorites.mapNotNull { fav -> byId[fav.emoteId] }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "FAVORITE LOADOUT",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${favoriteEmotes.size} saved tactical emotes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        if (favoriteEmotes.isEmpty()) {
            item {
                TacticalEmptyState(
                    title = stringResource(R.string.empty_favorites_title),
                    subtitle = stringResource(R.string.empty_favorites_subtitle),
                    actionLabel = "Explore Emotes",
                    onAction = onExploreEmotes
                )
            }
        } else {
            items(favoriteEmotes, key = { it.id }) { emote ->
                val rarity = emote.rarityEnum()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenEmoteInStage(emote) }
                        .testTag("favorite_row_${emote.id}"),
                    color = SlatePanel,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, rarity.accentColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EmoteThumbnailArtwork(
                            emote = emote,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ObsidianBlack)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RarityBadge(rarity = rarity)
                            Text(
                                text = emote.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = emote.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Row {
                            IconButton(onClick = { onOpenEmoteInStage(emote) }) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.action_play),
                                    tint = NeonGreen
                                )
                            }
                            IconButton(onClick = { shareEmoteIntent(context, emote) }) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.action_share_emote),
                                    tint = TextSecondary
                                )
                            }
                            IconButton(onClick = { onRemoveFavorite(emote) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Remove favorite",
                                    tint = CrimsonError
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoriesScreen(
    payload: EmoteFeedPayload,
    selectedCategory: String,
    matchesCategory: (Emote, String) -> Boolean,
    onSelectCategoryAndOpenEmotes: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = "EMOTE CATEGORIES",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Text(
                text = "Tap any category to open its filtered PC emote grid",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(payload.allCategoryNames) { category ->
                val count = remember(payload.emotes, category) {
                    payload.emotes.count { matchesCategory(it, category) }
                }
                val isSelected = selectedCategory.equals(category, ignoreCase = true)
                val accent = categoryAccentColor(category)
                val icon = categoryIcon(category)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectCategoryAndOpenEmotes(category) }
                        .testTag("category_card_$category"),
                    color = SlatePanel,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) NeonGreen else accent.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = category,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Surface(
                                color = ObsidianBlack,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, TacticalBorder)
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = category.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (count == 1) "1 emote ready" else "$count emotes ready",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

private fun categoryAccentColor(category: String): Color {
    return when (category.lowercase()) {
        "legendary", "victory", "popular" -> GoldAccent
        "epic" -> RarityEpic
        "rare" -> RarityRare
        "trending", "new", "all" -> NeonGreen
        else -> NeonGreen
    }
}

private fun categoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "dance" -> Icons.Filled.MusicNote
        "funny" -> Icons.Filled.SentimentVerySatisfied
        "victory" -> Icons.Filled.EmojiEvents
        "legendary" -> Icons.Filled.AutoAwesome
        "epic" -> Icons.Filled.Star
        "rare" -> Icons.Filled.Star
        "popular" -> Icons.Filled.Star
        "trending" -> Icons.Filled.LocalFireDepartment
        "new" -> Icons.Filled.NewReleases
        else -> Icons.Filled.Category
    }
}
