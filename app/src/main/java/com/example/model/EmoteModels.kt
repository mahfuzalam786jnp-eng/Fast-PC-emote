package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RarityCommon
import com.example.ui.theme.RarityEpic
import com.example.ui.theme.RarityLegendary
import com.example.ui.theme.RarityRare
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EmoteRarity(val label: String, val accentColor: Color, val sortWeight: Int) {
    LEGENDARY("LEGENDARY", RarityLegendary, 4),
    EPIC("EPIC", RarityEpic, 3),
    RARE("RARE", RarityRare, 2),
    COMMON("COMMON", RarityCommon, 1);

    companion object {
        fun fromRaw(raw: String?): EmoteRarity {
            return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: RARE
        }
    }
}

enum class PreviewMediaType(val raw: String, val label: String) {
    STAGE("stage", "3D Stage"),
    GIF("gif", "Animated GIF"),
    VIDEO("video", "Video Clip"),
    IMAGE("image", "Poster Art");

    companion object {
        fun fromRaw(raw: String?): PreviewMediaType {
            return entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: STAGE
        }
    }
}

@Keep
@IgnoreExtraProperties
data class Emote(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "Dance",
    val rarity: String = EmoteRarity.RARE.name,
    val previewUrl: String = "",
    val thumbnailUrl: String = "",
    val previewMediaType: String = PreviewMediaType.STAGE.raw,
    val stagePreset: String = "victory_pro",
    val durationSec: Long = 6L,
    val popularFlag: Boolean = false,
    val trendingFlag: Boolean = false,
    val newFlag: Boolean = false,
    val featuredFlag: Boolean = false,
    val archived: Boolean = false,
    val visibility: String = "public",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val starterOnly: Boolean = false
) {
    fun rarityEnum(): EmoteRarity = EmoteRarity.fromRaw(rarity)
    fun mediaTypeEnum(): PreviewMediaType = PreviewMediaType.fromRaw(previewMediaType)
}

@Keep
@IgnoreExtraProperties
data class EmoteCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val active: Boolean = true,
    val sortOrder: Long = 100L,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppLinksConfig(
    @DocumentId val id: String = "",
    val telegramUrl: String = DEFAULT_TELEGRAM_PLACEHOLDER,
    val youtubeUrl: String = DEFAULT_YOUTUBE_PLACEHOLDER,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_TELEGRAM_PLACEHOLDER = "[ADD YOUR TELEGRAM SUPPORT LINK HERE]"
        const val DEFAULT_YOUTUBE_PLACEHOLDER = "[ADD YOUR YOUTUBE CHANNEL LINK HERE]"

        fun isConfiguredUrl(url: String): Boolean {
            val trimmed = url.trim()
            if (trimmed.isEmpty()) return false
            if (trimmed == DEFAULT_TELEGRAM_PLACEHOLDER || trimmed == DEFAULT_YOUTUBE_PLACEHOLDER) return false
            return trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("tg://", ignoreCase = true)
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FavoriteEmote(
    @DocumentId val id: String = "",
    val emoteId: String = "",
    val emoteName: String = "",
    val rarity: String = EmoteRarity.RARE.name,
    val category: String = "Dance",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RecentEmote(
    @DocumentId val id: String = "",
    val emoteId: String = "",
    val emoteName: String = "",
    val rarity: String = EmoteRarity.RARE.name,
    val category: String = "Dance",
    val viewCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
