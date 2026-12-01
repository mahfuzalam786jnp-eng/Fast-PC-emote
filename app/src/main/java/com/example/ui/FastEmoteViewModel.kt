package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultEmoteCatalog
import com.example.data.EmoteRepository
import com.example.model.AppLinksConfig
import com.example.model.Emote
import com.example.model.EmoteCategory
import com.example.model.FavoriteEmote
import com.example.model.RecentEmote
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EmoteFeedPayload(
    val emotes: List<Emote>,
    val customCategories: List<EmoteCategory>,
    val allCategoryNames: List<String>,
    val favorites: List<FavoriteEmote>,
    val favoriteIds: Set<String>,
    val recentlyViewed: List<RecentEmote>,
    val appLinks: AppLinksConfig
)

@OptIn(ExperimentalCoroutinesApi::class)
class FastEmoteViewModel(
    private val repository: EmoteRepository,
    val currentUserId: String,
    val userEmail: String,
    private val isEmailVerified: Boolean,
    val userDisplayName: String,
    val userPhotoUrl: String
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedEmoteId = MutableStateFlow(DefaultEmoteCatalog.starterEmotes.first().id)
    val selectedEmoteId: StateFlow<String> = _selectedEmoteId.asStateFlow()

    private val _isPlaying = MutableStateFlow(true)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLooping = MutableStateFlow(true)
    val isLooping: StateFlow<Boolean> = _isLooping.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _isFullscreenOpen = MutableStateFlow(false)
    val isFullscreenOpen: StateFlow<Boolean> = _isFullscreenOpen.asStateFlow()

    private val _isAdminActionBusy = MutableStateFlow(false)
    val isAdminActionBusy: StateFlow<Boolean> = _isAdminActionBusy.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val statusMessage = _statusMessage.asSharedFlow()

    val isAdmin: StateFlow<Boolean> = repository
        .observeIsAdmin(currentUserId, userEmail, isEmailVerified)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = userEmail.equals(EmoteRepository.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) && isEmailVerified
        )

    val feedState: StateFlow<UiState<EmoteFeedPayload>> = refreshTrigger
        .flatMapLatest {
            combine(
                repository.observePublicEmotes(),
                repository.observeCategories(),
                repository.observeFavorites(currentUserId),
                repository.observeRecentlyViewed(currentUserId),
                repository.observeAppLinks()
            ) { cloudEmotes, customCategories, favorites, recents, appLinks ->
                val mergedEmotes = mergeEmotes(cloudEmotes)
                val mergedCategoryNames = buildCategoryList(customCategories)
                EmoteFeedPayload(
                    emotes = mergedEmotes,
                    customCategories = customCategories,
                    allCategoryNames = mergedCategoryNames,
                    favorites = favorites,
                    favoriteIds = favorites.map { it.emoteId }.toSet(),
                    recentlyViewed = recents,
                    appLinks = appLinks
                )
            }
                .map<EmoteFeedPayload, UiState<EmoteFeedPayload>> { UiState.Success(it) }
                .onStart { emit(UiState.Loading) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(UiState.Error(rootError.localizedMessage ?: "Unable to sync FAST EMOTE arena"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                userId = currentUserId,
                displayName = userDisplayName,
                email = userEmail,
                photoUrl = userPhotoUrl
            )
        }
    }

    private fun mergeEmotes(cloudEmotes: List<Emote>): List<Emote> {
        val cloudById = cloudEmotes.associateBy { it.id }
        val result = mutableListOf<Emote>()
        for (starter in DefaultEmoteCatalog.starterEmotes) {
            val override = cloudById[starter.id]
            if (override == null) {
                result.add(starter)
            } else if (!override.archived) {
                result.add(override.copy(starterOnly = false))
            }
        }
        val starterIds = DefaultEmoteCatalog.starterEmotes.map { it.id }.toSet()
        cloudEmotes
            .filter { it.id !in starterIds && !it.archived }
            .sortedByDescending { it.updatedAt ?: it.createdAt }
            .forEach { result.add(it.copy(starterOnly = false)) }
        return result
    }

    private fun buildCategoryList(customCategories: List<EmoteCategory>): List<String> {
        val list = DefaultEmoteCatalog.builtInCategories.toMutableList()
        customCategories.forEach { cat ->
            if (list.none { it.equals(cat.name, ignoreCase = true) }) {
                list.add(cat.name)
            }
        }
        return list
    }

    fun matchesCategory(emote: Emote, category: String): Boolean {
        return when {
            category.equals("All", ignoreCase = true) -> true
            category.equals("Popular", ignoreCase = true) -> emote.popularFlag
            category.equals("Trending", ignoreCase = true) -> emote.trendingFlag
            category.equals("New", ignoreCase = true) -> emote.newFlag
            category.equals("Legendary", ignoreCase = true) ->
                emote.rarity.equals("LEGENDARY", ignoreCase = true) ||
                    emote.category.equals("Legendary", ignoreCase = true)
            category.equals("Epic", ignoreCase = true) ->
                emote.rarity.equals("EPIC", ignoreCase = true) ||
                    emote.category.equals("Epic", ignoreCase = true)
            category.equals("Rare", ignoreCase = true) ->
                emote.rarity.equals("RARE", ignoreCase = true) ||
                    emote.category.equals("Rare", ignoreCase = true)
            category.equals("Common", ignoreCase = true) ->
                emote.rarity.equals("COMMON", ignoreCase = true) ||
                    emote.category.equals("Common", ignoreCase = true)
            else -> emote.category.equals(category, ignoreCase = true)
        }
    }

    fun retrySync() {
        refreshTrigger.value += 1
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectEmote(emote: Emote, recordView: Boolean = true) {
        _selectedEmoteId.value = emote.id
        _isPlaying.value = true
        if (recordView) {
            viewModelScope.launch {
                repository.recordRecentlyViewed(currentUserId, emote)
            }
        }
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun toggleLoop() {
        _isLooping.value = !_isLooping.value
    }

    fun cyclePlaybackSpeed() {
        _playbackSpeed.value = when (_playbackSpeed.value) {
            1.0f -> 1.5f
            1.5f -> 0.5f
            else -> 1.0f
        }
    }

    fun openFullscreen() {
        _isFullscreenOpen.value = true
    }

    fun closeFullscreen() {
        _isFullscreenOpen.value = false
    }

    fun toggleFavorite(emote: Emote, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(currentUserId, emote, currentlyFavorite)
            result.onSuccess {
                _statusMessage.tryEmit(
                    if (currentlyFavorite) "Removed ${emote.name} from Favorites"
                    else "Added ${emote.name} to Favorites"
                )
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to update favorites")
            }
        }
    }

    fun saveEmoteAdmin(emote: Emote, isEdit: Boolean, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            val result = repository.saveEmote(emote, isEdit)
            _isAdminActionBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit(if (isEdit) "Updated ${emote.name}" else "Published ${emote.name}")
                onDone(true)
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to save emote")
                onDone(false)
            }
        }
    }

    fun deleteEmoteAdmin(emote: Emote) {
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            val result = repository.deleteEmote(emote)
            _isAdminActionBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("Removed ${emote.name}")
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to delete emote")
            }
        }
    }

    fun syncStarterPackAdmin() {
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            val result = repository.syncStarterCatalogToCloud()
            _isAdminActionBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("Starter emote catalog synced to cloud")
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to sync starter catalog")
            }
        }
    }

    fun addCategoryAdmin(name: String, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            val result = repository.addCategory(name)
            _isAdminActionBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("Category \"$name\" added")
                onDone(true)
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to add category")
                onDone(false)
            }
        }
    }

    fun deleteCategoryAdmin(categoryId: String, categoryName: String) {
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            val result = repository.deleteCategory(categoryId)
            _isAdminActionBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("Removed category \"$categoryName\"")
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to delete category")
            }
        }
    }

    fun updateAppLinksAdmin(telegramUrl: String, youtubeUrl: String) {
        viewModelScope.launch {
            _isAdminActionBusy.value = true
            val result = repository.updateAppLinks(telegramUrl, youtubeUrl)
            _isAdminActionBusy.value = false
            result.onSuccess {
                _statusMessage.tryEmit("Community links updated")
            }.onFailure { err ->
                _statusMessage.tryEmit(err.localizedMessage ?: "Failed to update community links")
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
