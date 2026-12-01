package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Emote
import com.example.ui.EmoteFeedPayload
import com.example.ui.components.EmoteCompactCard
import com.example.ui.components.EmoteThumbnailArtwork
import com.example.ui.components.RarityBadge
import com.example.ui.components.TacticalEmptyState
import com.example.ui.components.TelegramSupportButton
import com.example.ui.components.WatchOnYouTubeButton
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
fun HomeScreen(
    payload: EmoteFeedPayload,
    selectedCategory: String,
    searchQuery: String,
    isAdmin: Boolean,
    matchesCategory: (Emote, String) -> Boolean,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenEmoteInStage: (Emote) -> Unit,
    onToggleFavorite: (Emote, Boolean) -> Unit,
    onOpenYouTube: () -> Unit,
    onOpenTelegram: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSeeAllEmotes: () -> Unit
) {
    var showSearchBar by remember { mutableStateOf(false) }

    val featuredEmotes = remember(payload.emotes) {
        payload.emotes.filter { it.featuredFlag }.ifEmpty { payload.emotes.take(3) }
    }
    val popularEmotes = remember(payload.emotes) {
        payload.emotes.filter { it.popularFlag }
    }
    val trendingEmotes = remember(payload.emotes) {
        payload.emotes.filter { it.trendingFlag }
    }
    val newEmotes = remember(payload.emotes) {
        payload.emotes.filter { it.newFlag }
    }

    val galleryEmotes = remember(payload.emotes, selectedCategory, searchQuery) {
        payload.emotes.filter { emote ->
            val catMatch = matchesCategory(emote, selectedCategory)
            val q = searchQuery.trim()
            val searchMatch = q.isEmpty() ||
                emote.name.contains(q, ignoreCase = true) ||
                emote.category.contains(q, ignoreCase = true) ||
                emote.rarity.contains(q, ignoreCase = true)
            catMatch && searchMatch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Branded FAST EMOTE Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_fast_emote_emblem),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.5.dp, GoldAccent, RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.brand_tagline),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonGreen
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isAdmin) {
                        IconButton(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldAccent.copy(alpha = 0.14f))
                                .border(1.dp, GoldAccent, RoundedCornerShape(8.dp))
                                .testTag("home_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = stringResource(R.string.admin_panel_title),
                                tint = GoldAccent
                            )
                        }
                    }

                    IconButton(
                        onClick = { showSearchBar = !showSearchBar },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (showSearchBar) NeonGreen.copy(alpha = 0.2f) else SlatePanel)
                            .border(1.dp, if (showSearchBar) NeonGreen else TacticalBorder, RoundedCornerShape(8.dp))
                            .testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = if (showSearchBar) NeonGreen else TextPrimary
                        )
                    }
                }
            }
        }

        // Expandable Live Search Field
        if (showSearchBar || searchQuery.isNotBlank()) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_emotes_hint),
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = NeonGreen)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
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
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_search_input")
                )
            }
        }

        // Featured Emote Hero Section
        if (featuredEmotes.isNotEmpty()) {
            item {
                val heroEmote = featuredEmotes.first()
                FeaturedHeroBanner(
                    emote = heroEmote,
                    featuredCount = featuredEmotes.size,
                    onPlayNow = { onOpenEmoteInStage(heroEmote) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Visible YouTube & Telegram Community Buttons on Home Screen
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WatchOnYouTubeButton(
                    onClick = onOpenYouTube,
                    modifier = Modifier.weight(1f)
                )
                TelegramSupportButton(
                    onClick = onOpenTelegram,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Category Selection Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "CATEGORIES",
                    actionText = "PC MENU",
                    onAction = onSeeAllEmotes
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(payload.allCategoryNames) { category ->
                        val selected = selectedCategory.equals(category, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.uppercase(),
                                    style = MaterialTheme.typography.labelMedium
                                )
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
                            ),
                            modifier = Modifier.testTag("home_category_$category")
                        )
                    }
                }
            }
        }

        // Popular Emotes Carousel
        if (popularEmotes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "POPULAR EMOTES",
                        icon = Icons.Filled.Star,
                        iconTint = GoldAccent,
                        actionText = "VIEW ALL",
                        onAction = {
                            onSelectCategory("Popular")
                            onSeeAllEmotes()
                        }
                    )
                    HorizontalEmoteStrip(
                        emotes = popularEmotes,
                        favoriteIds = payload.favoriteIds,
                        onOpenEmote = onOpenEmoteInStage,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }

        // Trending Emotes Carousel
        if (trendingEmotes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "TRENDING EMOTES",
                        icon = Icons.Filled.LocalFireDepartment,
                        iconTint = NeonGreen,
                        actionText = "VIEW ALL",
                        onAction = {
                            onSelectCategory("Trending")
                            onSeeAllEmotes()
                        }
                    )
                    HorizontalEmoteStrip(
                        emotes = trendingEmotes,
                        favoriteIds = payload.favoriteIds,
                        onOpenEmote = onOpenEmoteInStage,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }

        // New Emotes Carousel
        if (newEmotes.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "NEW EMOTES",
                        icon = Icons.Filled.NewReleases,
                        iconTint = GoldAccent,
                        actionText = "VIEW ALL",
                        onAction = {
                            onSelectCategory("New")
                            onSeeAllEmotes()
                        }
                    )
                    HorizontalEmoteStrip(
                        emotes = newEmotes,
                        favoriteIds = payload.favoriteIds,
                        onOpenEmote = onOpenEmoteInStage,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }

        // Emote Gallery (Filtered by selected category & search query)
        item {
            SectionHeader(
                title = "EMOTE GALLERY (${galleryEmotes.size})",
                actionText = "OPEN STAGE",
                onAction = onSeeAllEmotes
            )
        }

        if (galleryEmotes.isEmpty()) {
            item {
                TacticalEmptyState(
                    title = stringResource(R.string.empty_emotes_title),
                    subtitle = stringResource(R.string.empty_emotes_subtitle),
                    actionLabel = "Reset Filters",
                    onAction = {
                        onSearchQueryChange("")
                        onSelectCategory("All")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            val chunked = galleryEmotes.chunked(2)
            items(chunked) { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (emote in rowItems) {
                        EmoteCompactCard(
                            emote = emote,
                            isFavorite = emote.id in payload.favoriteIds,
                            onClick = { onOpenEmoteInStage(emote) },
                            onToggleFavorite = { onToggleFavorite(emote, emote.id in payload.favoriteIds) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroBanner(
    emote: Emote,
    featuredCount: Int,
    onPlayNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rarity = emote.rarityEnum()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPlayNow)
            .testTag("featured_hero_card"),
        color = ElevatedCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_hero_stage_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.62f)
            )

            EmoteThumbnailArtwork(
                emote = emote,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(190.dp)
                    .padding(end = 6.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBlack.copy(alpha = 0.94f),
                                ObsidianBlack.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = GoldAccent,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "FEATURED ($featuredCount)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBlack,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    RarityBadge(rarity = rarity)
                }

                Column(modifier = Modifier.fillMaxWidth(0.65f)) {
                    Text(
                        text = emote.name.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = emote.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onPlayNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PREVIEW EMOTE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconTint: Color = NeonGreen,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            } else {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(16.dp)
                        .background(NeonGreen, RoundedCornerShape(2.dp))
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium,
                color = NeonGreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun HorizontalEmoteStrip(
    emotes: List<Emote>,
    favoriteIds: Set<String>,
    onOpenEmote: (Emote) -> Unit,
    onToggleFavorite: (Emote, Boolean) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(emotes, key = { it.id }) { emote ->
            EmoteCompactCard(
                emote = emote,
                isFavorite = emote.id in favoriteIds,
                onClick = { onOpenEmote(emote) },
                onToggleFavorite = { onToggleFavorite(emote, emote.id in favoriteIds) },
                modifier = Modifier.width(156.dp)
            )
        }
    }
}
